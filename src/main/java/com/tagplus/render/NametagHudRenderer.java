package com.tagplus.render;

import com.tagplus.config.NametagEffect;
import com.tagplus.config.TagPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Renders the HD glossy metallic/glass nametag plate, 3D-shaded heart icon,
 * crisp signal-bar ping icon, and animated 3D local-player nametag effects (Minecraft 1.21.11).
 */
public final class NametagHudRenderer {
    public static final Identifier HUD_FRAME = Identifier.of("tagplus", "textures/hud/hud_frame.png");
    public static final Identifier HEART_FULL = Identifier.of("tagplus", "textures/hud/heart_full.png");
    public static final Identifier HEART_HALF = Identifier.of("tagplus", "textures/hud/heart_half.png");
    public static final Identifier HEART_EMPTY = Identifier.of("tagplus", "textures/hud/heart_empty.png");
    public static final Identifier[] PING_ICONS = new Identifier[] {
        Identifier.of("tagplus", "textures/hud/ping_1.png"),
        Identifier.of("tagplus", "textures/hud/ping_2.png"),
        Identifier.of("tagplus", "textures/hud/ping_3.png"),
        Identifier.of("tagplus", "textures/hud/ping_4.png"),
        Identifier.of("tagplus", "textures/hud/ping_5.png")
    };

    private NametagHudRenderer() {}

    public static boolean renderPlayerNametag(
            PlayerEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState
    ) {
        TagPlusConfig cfg = TagPlusConfig.get();
        if (!cfg.hdNametagEnabled) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return false;
        Entity entity = client.world.getEntityById(state.id);
        if (!(entity instanceof PlayerEntity player)) {
            return false;
        }

        Text displayName = state.displayName != null ? state.displayName : player.getDisplayName();
        if (displayName == null) return false;

        TextRenderer textRenderer = client.textRenderer;
        boolean isLocalPlayer = (player == client.player);
        int light = state.light;

        matrices.push();
        matrices.translate(0.0, state.height + 0.56, 0.0);
        matrices.multiply(cameraState.orientation);
        matrices.scale(0.025f, -0.025f, 0.025f);

        String nameStr = displayName.getString();
        int nameW = textRenderer.getWidth(nameStr);
        int hp = MathHelper.ceil(player.getHealth());
        int maxHp = MathHelper.ceil(player.getMaxHealth());
        String hpText = hp + "/" + maxHp;
        int hpW = cfg.showHealthAndPing ? textRenderer.getWidth(hpText) + 14 : 0;
        int pingW = cfg.showHealthAndPing ? 14 : 0;

        float padX = 8.0f;
        float totalW = nameW + hpW + pingW + padX * 2.0f + (cfg.showHealthAndPing ? 8.0f : 0.0f);
        float halfW = totalW / 2.0f;
        float topY = -8.5f;
        float botY = 10.5f;

        // 1. Local Player 3D Nametag Effects
        if (isLocalPlayer && cfg.nametagEffect != NametagEffect.NONE && cfg.nametagEffect.getTexture() != null) {
            render3dEffectSprites(cfg.nametagEffect, matrices, queue, halfW);
        }

        // 2. Glossy Metallic/Glass HUD Frame
        submitTexturedQuad(matrices, queue, HUD_FRAME, -halfW, topY, halfW, botY, 0.01f, 0xFFFFFFFF, light);

        // 3. Player Name
        float cursorX = -halfW + padX;
        queue.submitText(
                matrices,
                cursorX,
                -3.0f,
                displayName.asOrderedText(),
                true,
                TextRenderer.TextLayerType.NORMAL,
                light,
                0xFFF5F8FF,
                0,
                0
        );
        cursorX += nameW + 6.0f;

        // 4. 3D-Shaded Heart Icon + HP + Signal-Bar Ping Icon
        if (cfg.showHealthAndPing) {
            float hpRatio = maxHp > 0 ? (float) hp / (float) maxHp : 0.0f;
            Identifier heartTex = hpRatio <= 0.15f ? HEART_EMPTY : (hpRatio < 0.6f ? HEART_HALF : HEART_FULL);
            submitTexturedQuad(matrices, queue, heartTex, cursorX, -4.5f, cursorX + 10.0f, 5.5f, -0.01f, 0xFFFFFFFF, light);
            cursorX += 11.5f;

            queue.submitText(
                    matrices,
                    cursorX,
                    -3.0f,
                    Text.literal(hpText).asOrderedText(),
                    true,
                    TextRenderer.TextLayerType.NORMAL,
                    light,
                    hpRatio < 0.35f ? 0xFFFF6666 : 0xFFE6F2FF,
                    0,
                    0
            );
            cursorX += textRenderer.getWidth(hpText) + 5.0f;

            int pingMs = resolvePingMs(client, player);
            Identifier pingTex = PING_ICONS[pingToBarIndex(pingMs)];
            submitTexturedQuad(matrices, queue, pingTex, cursorX, -5.0f, cursorX + 10.0f, 5.0f, -0.01f, 0xFFFFFFFF, light);
        }

        matrices.pop();
        return true;
    }

    private static void render3dEffectSprites(
            NametagEffect effect,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            float halfW
    ) {
        Identifier tex = effect.getTexture();
        float time = (System.currentTimeMillis() % 60000L) / 1000.0f;
        int spriteCount = 5;

        for (int i = 0; i < spriteCount; i++) {
            float phase = (i / (float) spriteCount) * MathHelper.TAU;
            float x = MathHelper.lerp(i / (float) (spriteCount - 1), -halfW - 6.0f, halfW + 6.0f);
            float yOff = MathHelper.sin(time * 3.2f + phase) * 3.5f - 6.0f;
            float zOff = 0.04f + MathHelper.cos(time * 2.4f + phase) * 0.02f;
            float size = (effect == NametagEffect.MAGIC ? 14.0f : 13.0f) + MathHelper.sin(time * 4.0f + i) * 1.6f;

            matrices.push();
            matrices.translate(x, yOff, zOff);
            if (effect == NametagEffect.MAGIC) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation(time * 1.4f + phase));
            } else if (effect == NametagEffect.LIGHTNING) {
                float jitter = MathHelper.sin(time * 28.0f + i * 7.0f) * 0.18f;
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation(jitter));
            }
            submitTexturedQuad(matrices, queue, tex, -size * 0.5f, -size * 0.5f, size * 0.5f, size * 0.5f, 0.0f, 0xEEFFFFFF, 0xF000F0);
            matrices.pop();
        }
    }

    private static void submitTexturedQuad(
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            Identifier texture,
            float x0, float y0, float x1, float y1, float z,
            int argb, int light
    ) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        queue.submitCustom(matrices, RenderLayer.getEntityTranslucent(texture), (entry, vc) -> {
            Matrix4f m = entry.getPositionMatrix();
            vc.vertex(m, x0, y1, z).color(r, g, b, a).texture(0.0f, 1.0f).overlay(0).light(light).normal(entry, 0, 0, 1);
            vc.vertex(m, x1, y1, z).color(r, g, b, a).texture(1.0f, 1.0f).overlay(0).light(light).normal(entry, 0, 0, 1);
            vc.vertex(m, x1, y0, z).color(r, g, b, a).texture(1.0f, 0.0f).overlay(0).light(light).normal(entry, 0, 0, 1);
            vc.vertex(m, x0, y0, z).color(r, g, b, a).texture(0.0f, 0.0f).overlay(0).light(light).normal(entry, 0, 0, 1);
        });
    }

    private static int resolvePingMs(MinecraftClient client, PlayerEntity player) {
        if (client.getNetworkHandler() == null) return 24;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
        return entry != null ? Math.max(0, entry.getLatency()) : 24;
    }

    private static int pingToBarIndex(int pingMs) {
        if (pingMs < 60) return 4;
        if (pingMs < 120) return 3;
        if (pingMs < 200) return 2;
        if (pingMs < 350) return 1;
        return 0;
    }
}

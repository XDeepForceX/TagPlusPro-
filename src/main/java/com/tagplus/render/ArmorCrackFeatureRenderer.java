package com.tagplus.render;

import com.tagplus.config.TagPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * 10-Stage Armor Durability Cracks overlay (stage 0 undamaged, stages 1..9 progressive metallic fractures)
 * for Minecraft 1.21.11.
 */
public class ArmorCrackFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier[] CRACK_TEXTURES = new Identifier[9];

    static {
        for (int i = 0; i < 9; i++) {
            CRACK_TEXTURES[i] = Identifier.of("tagplus", "textures/armor/armor_crack_" + (i + 1) + ".png");
        }
    }

    public ArmorCrackFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public static int computeCrackStage(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageable()) {
            return 0;
        }
        int max = stack.getMaxDamage();
        if (max <= 0) return 0;
        float damageRatio = (float) stack.getDamage() / (float) max;
        if (damageRatio <= 0.05f) return 0;
        return MathHelper.clamp((int) Math.ceil(damageRatio * 9.0f), 1, 9);
    }

    @Override
    public void render(
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        if (!TagPlusConfig.get().armorCracksEnabled) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        PlayerEntity player = null;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p.getId() == state.id) {
                player = p;
                break;
            }
        }
        if (player == null) return;

        renderSlotCrack(player.getEquippedStack(EquipmentSlot.HEAD), matrices, queue, light, 1.07f, SlotPart.HEAD);
        renderSlotCrack(player.getEquippedStack(EquipmentSlot.CHEST), matrices, queue, light, 1.07f, SlotPart.CHEST);
        renderSlotCrack(player.getEquippedStack(EquipmentSlot.LEGS), matrices, queue, light, 1.06f, SlotPart.LEGS);
        renderSlotCrack(player.getEquippedStack(EquipmentSlot.FEET), matrices, queue, light, 1.08f, SlotPart.FEET);
    }

    private enum SlotPart { HEAD, CHEST, LEGS, FEET }

    private void renderSlotCrack(
            ItemStack stack,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            float inflate,
            SlotPart part
    ) {
        int stage = computeCrackStage(stack);
        if (stage <= 0) return;

        Identifier tex = CRACK_TEXTURES[stage - 1];
        PlayerEntityModel model = getContextModel();

        matrices.push();
        matrices.scale(inflate, inflate, inflate);
        queue.submitCustom(matrices, RenderLayer.getEntityTranslucent(tex), (entry, vc) -> {
            MatrixStack local = new MatrixStack();
            local.peek().getPositionMatrix().set(entry.getPositionMatrix());
            local.peek().getNormalMatrix().set(entry.getNormalMatrix());
            switch (part) {
                case HEAD -> model.head.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                case CHEST -> {
                    model.body.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                    model.leftArm.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                    model.rightArm.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                }
                case LEGS, FEET -> {
                    model.leftLeg.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                    model.rightLeg.render(local, vc, light, OverlayTexture.DEFAULT_UV);
                }
            }
        });
        matrices.pop();
    }
}

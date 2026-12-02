package com.tagplus.render;

import com.tagplus.config.TagPlusConfig;
import com.tagplus.pet.PetType;
import com.tagplus.pet.ShoulderPetModel;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Renders the selected 3D HD shoulder pet on the player's left shoulder (Minecraft 1.21.11).
 */
public class ShoulderPetFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private final ShoulderPetModel petModel = new ShoulderPetModel();

    public ShoulderPetFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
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
        PetType pet = TagPlusConfig.get().shoulderPet;
        if (pet == PetType.NONE || pet.getTexture() == null) {
            return;
        }

        RenderLayer layer = pet.isTranslucent()
                ? RenderLayer.getEntityTranslucent(pet.getTexture())
                : RenderLayer.getEntityCutoutNoCull(pet.getTexture());

        matrices.push();
        matrices.translate(0.42f, state.isInSneakingPose ? -0.95f : -1.12f, 0.0f);
        matrices.scale(0.55f, 0.55f, 0.55f);

        float age = state.age;
        queue.submitCustom(matrices, layer, (entry, vc) -> {
            MatrixStack local = new MatrixStack();
            local.peek().getPositionMatrix().set(entry.getPositionMatrix());
            local.peek().getNormalMatrix().set(entry.getNormalMatrix());
            petModel.animateAndRender(pet, age, local, vc, light, OverlayTexture.DEFAULT_UV);
        });
        matrices.pop();
    }
}

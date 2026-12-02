package com.tagplus.pet;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * 3D UV-mapped shoulder pet model aligned to the 128x128 HD pet texture atlas (Minecraft 1.21.11).
 */
public class ShoulderPetModel {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart tail;

    public ShoulderPetModel() {
        ModelData data = new ModelData();
        ModelPartData rootData = data.getRoot();

        rootData.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                ModelTransform.origin(0.0f, -4.0f, 0.0f));

        rootData.addChild("body",
                ModelPartBuilder.create()
                        .uv(0, 48)
                        .cuboid(-3.5f, 0.0f, -3.0f, 7.0f, 6.0f, 6.0f),
                ModelTransform.origin(0.0f, -4.0f, 0.0f));

        rootData.addChild("left_wing",
                ModelPartBuilder.create()
                        .uv(64, 0)
                        .cuboid(0.0f, -2.0f, -1.0f, 6.0f, 4.0f, 1.0f),
                ModelTransform.origin(3.5f, -2.5f, 1.0f));

        rootData.addChild("right_wing",
                ModelPartBuilder.create()
                        .uv(64, 0)
                        .cuboid(-6.0f, -2.0f, -1.0f, 6.0f, 4.0f, 1.0f),
                ModelTransform.origin(-3.5f, -2.5f, 1.0f));

        rootData.addChild("tail",
                ModelPartBuilder.create()
                        .uv(64, 64)
                        .cuboid(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 6.0f),
                ModelTransform.origin(0.0f, 0.5f, 3.0f));

        TexturedModelData textured = TexturedModelData.of(data, 128, 128);
        this.root = textured.createModel();
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.tail = root.getChild("tail");
    }

    public void animateAndRender(
            PetType petType,
            float ageInTicks,
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay
    ) {
        float bob = petType.isHovering()
                ? MathHelper.sin(ageInTicks * 0.16f) * 1.4f
                : MathHelper.sin(ageInTicks * 0.10f) * 0.35f;

        head.yaw = MathHelper.sin(ageInTicks * 0.06f) * 0.24f;
        head.pitch = MathHelper.cos(ageInTicks * 0.08f) * 0.08f;

        boolean showWings = petType.isWinged() || petType == PetType.AXOLOTL;
        leftWing.visible = showWings;
        rightWing.visible = showWings;
        if (showWings) {
            float flap = MathHelper.sin(ageInTicks * 0.55f) * 0.65f;
            leftWing.yaw = -0.35f + flap;
            rightWing.yaw = 0.35f - flap;
        }

        tail.visible = (petType == PetType.CAT || petType == PetType.DOG || petType == PetType.FOX
                || petType == PetType.MINI_DRAGON || petType == PetType.AXOLOTL);
        if (tail.visible) {
            tail.yaw = MathHelper.sin(ageInTicks * 0.22f) * 0.35f;
        }

        matrices.push();
        matrices.translate(0.0f, bob * 0.04f, 0.0f);
        root.render(matrices, vertices, light, overlay);
        matrices.pop();
    }
}

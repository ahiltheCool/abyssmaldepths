package io.github.ahiltheCool.abyssmaldepths;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class SharkRenderer extends MobRenderer<
        SharkEntity,
        LivingEntityRenderState,
        Shark
        > {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(
                    Main.MOD_ID,
                    "textures/entity/shark.png"
            );

    public SharkRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new Shark(context.bakeLayer(Shark.LAYER_LOCATION)),
                0.75F
        );
    }

    @Override
    protected int getBlockLightLevel(SharkEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 7);
    }

    @Override
    protected void scale(
            LivingEntityRenderState state,
            PoseStack poseStack
    ) {
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    protected void setupRotations(
            LivingEntityRenderState state,
            PoseStack poseStack,
            float bodyRot,
            float scale
    ) {
        super.setupRotations(state, poseStack, bodyRot, scale);

        poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}


package io.github.ahiltheCool.abyssmaldepths;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

public class AnglerfishRenderer extends MobRenderer<
        AnglerfishEntity,
        LivingEntityRenderState,
        Anglerfish
        > {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(
                    Main.MOD_ID,
                    "textures/entity/anglerfish.png"
            );

    public AnglerfishRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new Anglerfish(context.bakeLayer(Anglerfish.LAYER_LOCATION)),
                0.4F
        );
    }

    @Override
    protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }
    @Override
    protected void setupRotations(
            LivingEntityRenderState state,
            PoseStack poseStack,
            float bodyRot,
            float scale
    ) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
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

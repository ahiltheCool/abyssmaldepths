package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class SwordfishRenderer extends MobRenderer<
        SwordfishEntity,
        LivingEntityRenderState,
        Swordfish
        > {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(
                    Main.MOD_ID,
                    "textures/entity/swordfish.png"
            );

    public SwordfishRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new Swordfish(context.bakeLayer(Swordfish.LAYER_LOCATION)),
                0.5F
        );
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
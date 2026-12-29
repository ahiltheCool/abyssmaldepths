
package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class ModEntityClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ModelLayerRegistry.registerModelLayer(
                Swordfish.LAYER_LOCATION,
                Swordfish::createBodyLayer
        );
        ModelLayerRegistry.registerModelLayer(
                Shark.LAYER_LOCATION,
                Shark::createBodyLayer
        );

        EntityRenderers.register(
                ModEntityTypes.SWORDFISH,
                SwordfishRenderer::new
        );
        EntityRenderers.register(
                ModEntityTypes.SHARK,
                SharkRenderer::new
        );
        ModelLayerRegistry.registerModelLayer(
                Anglerfish.LAYER_LOCATION,
                Anglerfish::createBodyLayer
        );

        EntityRenderers.register(
                ModEntityTypes.ANGLERFISH,
                AnglerfishRenderer::new
        );
    }
}

package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;

public class PoseidonClient implements ClientModInitializer {
	public static final ModelLayerLocation LAYER =
			new ModelLayerLocation(Identifier.fromNamespaceAndPath("abyssmaldepths", "poseidon"), "main");

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(LAYER, PoseidonModel::createLayer);
		EntityRenderers.register(ModEntities.POSEIDON, PoseidonRenderer::new);

	}
}

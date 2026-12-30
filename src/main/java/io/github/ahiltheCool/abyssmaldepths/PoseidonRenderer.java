package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PoseidonRenderer extends MobRenderer<PoseidonEntity, PoseidonRenderState, PoseidonModel> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath("abyssmaldepths", "textures/entity/poseidon.png");

	public PoseidonRenderer(EntityRendererProvider.Context context) {
		super(context, new PoseidonModel(context.bakeLayer(PoseidonClient.LAYER)), 1.5F);
	}

	@Override
	public PoseidonRenderState createRenderState() {
		return new PoseidonRenderState();
	}

	@Override
	public void extractRenderState(PoseidonEntity entity, PoseidonRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.stab.copyFrom(entity.stab);
		state.slam.copyFrom(entity.slam);
		state.roar.copyFrom(entity.roar);
		state.swim.copyFrom(entity.swim);
		state.hover.copyFrom(entity.hover);
	}

	@Override
	public Identifier getTextureLocation(PoseidonRenderState state) {
		return TEXTURE;
	}
}
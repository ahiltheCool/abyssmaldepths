package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class PoseidonRenderState extends LivingEntityRenderState {
	public final AnimationState stab = new AnimationState();
	public final AnimationState slam = new AnimationState();
	public final AnimationState roar = new AnimationState();
	public final AnimationState swim = new AnimationState();
	public final AnimationState hover = new AnimationState();
}

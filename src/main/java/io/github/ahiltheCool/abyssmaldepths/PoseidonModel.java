package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PoseidonModel extends EntityModel<PoseidonRenderState> {
	private final KeyframeAnimation stab, slam, roar, swim, hover;

	public PoseidonModel(ModelPart modelRoot) {
		super(modelRoot);
		this.stab = PoseidonAnimations.TRIDENT_STAB.bake(modelRoot);
		this.slam = PoseidonAnimations.GROUND_SLAM.bake(modelRoot);
		this.roar = PoseidonAnimations.TIDAL_ROAR.bake(modelRoot);
		this.swim = PoseidonAnimations.SWIM.bake(modelRoot);
		this.hover = PoseidonAnimations.HOVER.bake(modelRoot);
	}

	@Override
	public void setupAnim(PoseidonRenderState state) {
		super.setupAnim(state);
		this.stab.apply(state.stab, state.ageInTicks);
		this.slam.apply(state.slam, state.ageInTicks);
		this.roar.apply(state.roar, state.ageInTicks);
		this.swim.apply(state.swim, state.ageInTicks);
		this.hover.apply(state.hover, state.ageInTicks);
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition poseidon_rootPart = root.addOrReplaceChild("poseidon_root", CubeListBuilder.create(),
				PartPose.offset(0.0F, -32.0F, 0.0F));

		PartDefinition bodyPart = poseidon_rootPart.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(130, 0).addBox(-13.0F, 0.44F, -8.0F, 26.0F, 30.0F, 13.0F)
				.texOffs(166, 154).addBox(0.0F, 2.44F, -8.0F, 10.0F, 10.0F, 2.0F)
				.texOffs(190, 154).addBox(-5.0F, 10.44F, -8.0F, 10.0F, 10.0F, 2.0F)
				.texOffs(128, 130).addBox(-13.0F, 25.44F, -8.0F, 26.0F, 5.0F, 16.0F)
				.texOffs(336, 154).addBox(-3.0F, 25.44F, -13.0F, 6.0F, 8.0F, 3.0F)
				.texOffs(0, 182).addBox(-10.0F, 10.44F, -9.0F, 7.0F, 2.0F, 3.0F)
				.texOffs(154, 154).addBox(-8.0F, 7.44F, -9.0F, 3.0F, 10.0F, 3.0F),
				PartPose.offset(-0.0F, -5.44F, 0.0F));

		PartDefinition headPart = poseidon_rootPart.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(208, 0).addBox(-10.0F, -20.56F, -10.0F, 20.0F, 21.0F, 20.0F)
				.texOffs(460, 172).addBox(3.0F, -12.56F, -13.0F, 5.0F, 2.0F, 3.0F)
				.texOffs(476, 172).addBox(-8.0F, -12.56F, -13.0F, 5.0F, 2.0F, 3.0F)
				.texOffs(64, 172).addBox(-3.0F, -10.56F, -13.0F, 6.0F, 5.0F, 3.0F)
				.texOffs(82, 172).addBox(-8.0F, -5.56F, -15.0F, 16.0F, 3.0F, 5.0F)
				.texOffs(74, 154).addBox(-10.0F, -2.56F, -13.0F, 20.0F, 8.0F, 5.0F)
				.texOffs(214, 154).addBox(-8.0F, 5.44F, -13.0F, 16.0F, 7.0F, 5.0F)
				.texOffs(388, 154).addBox(-3.0F, 12.44F, -13.0F, 6.0F, 5.0F, 5.0F)
				.texOffs(356, 92).addBox(-13.0F, -22.56F, -10.0F, 26.0F, 2.0F, 23.0F)
				.texOffs(178, 92).addBox(-13.0F, -20.56F, 10.0F, 26.0F, 28.0F, 3.0F)
				.texOffs(448, 0).addBox(10.0F, -20.56F, -5.0F, 3.0F, 23.0F, 15.0F)
				.texOffs(0, 92).addBox(-13.0F, -20.56F, -5.0F, 3.0F, 23.0F, 15.0F)
				.texOffs(124, 172).addBox(-13.0F, -22.56F, -13.0F, 26.0F, 5.0F, 3.0F)
				.texOffs(268, 172).addBox(-13.0F, -25.56F, 13.0F, 26.0F, 5.0F, 2.0F)
				.texOffs(58, 92).addBox(13.0F, -22.56F, -13.0F, 2.0F, 5.0F, 28.0F)
				.texOffs(118, 92).addBox(-15.0F, -22.56F, -13.0F, 2.0F, 5.0F, 28.0F)
				.texOffs(40, 172).addBox(10.0F, -28.56F, -13.0F, 3.0F, 6.0F, 3.0F)
				.texOffs(354, 154).addBox(5.0F, -30.56F, -13.0F, 3.0F, 8.0F, 3.0F)
				.texOffs(8, 154).addBox(-3.0F, -35.56F, -13.0F, 6.0F, 13.0F, 3.0F)
				.texOffs(366, 154).addBox(-8.0F, -30.56F, -13.0F, 3.0F, 8.0F, 3.0F)
				.texOffs(52, 172).addBox(-13.0F, -28.56F, -13.0F, 3.0F, 6.0F, 3.0F)
				.texOffs(324, 172).addBox(-3.0F, -22.56F, -15.0F, 6.0F, 5.0F, 2.0F)
				.texOffs(340, 172).addBox(8.0F, -17.56F, -14.0F, 2.0F, 2.0F, 5.0F)
				.texOffs(354, 172).addBox(5.0F, -16.56F, -14.0F, 3.0F, 2.0F, 5.0F)
				.texOffs(200, 172).addBox(3.0F, -15.56F, -14.0F, 2.0F, 3.0F, 5.0F)
				.texOffs(214, 172).addBox(-5.0F, -15.56F, -14.0F, 2.0F, 3.0F, 5.0F)
				.texOffs(370, 172).addBox(-8.0F, -16.56F, -14.0F, 3.0F, 2.0F, 5.0F)
				.texOffs(386, 172).addBox(-10.0F, -17.56F, -14.0F, 2.0F, 2.0F, 5.0F)
				.texOffs(124, 154).addBox(8.0F, 5.44F, -13.0F, 2.0F, 10.0F, 3.0F)
				.texOffs(134, 154).addBox(3.0F, 15.44F, -13.0F, 2.0F, 10.0F, 3.0F)
				.texOffs(378, 154).addBox(-5.0F, 15.44F, -13.0F, 2.0F, 8.0F, 3.0F)
				.texOffs(144, 154).addBox(-10.0F, 5.44F, -13.0F, 2.0F, 10.0F, 3.0F)
				.texOffs(212, 130).addBox(13.0F, -40.56F, -3.0F, 2.0F, 18.0F, 3.0F)
				.texOffs(440, 172).addBox(13.0F, -43.56F, -3.0F, 2.0F, 3.0F, 3.0F)
				.texOffs(222, 130).addBox(-15.0F, -40.56F, -3.0F, 2.0F, 18.0F, 3.0F)
				.texOffs(450, 172).addBox(-15.0F, -43.56F, -3.0F, 2.0F, 3.0F, 3.0F)
				.texOffs(58, 154).addBox(13.0F, -35.56F, 8.0F, 2.0F, 13.0F, 2.0F)
				.texOffs(492, 172).addBox(13.0F, -38.56F, 8.0F, 2.0F, 3.0F, 2.0F)
				.texOffs(66, 154).addBox(-15.0F, -35.56F, 8.0F, 2.0F, 13.0F, 2.0F)
				.texOffs(500, 172).addBox(-15.0F, -38.56F, 8.0F, 2.0F, 3.0F, 2.0F)
				.texOffs(498, 130).addBox(8.0F, -38.56F, 13.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(20, 182).addBox(8.0F, -40.56F, 13.0F, 2.0F, 2.0F, 2.0F)
				.texOffs(0, 154).addBox(-10.0F, -38.56F, 13.0F, 2.0F, 16.0F, 2.0F)
				.texOffs(28, 182).addBox(-10.0F, -40.56F, 13.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(-0.0F, -5.44F, 0.0F));

		PartDefinition right_armPart = poseidon_rootPart.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(368, 0).addBox(-2.36F, -4.68F, -5.0F, 10.0F, 30.0F, 10.0F)
				.texOffs(268, 130).addBox(-2.36F, 15.32F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.77F))
				.texOffs(64, 130).addBox(-5.36F, -7.68F, -8.0F, 16.0F, 8.0F, 16.0F)
				.texOffs(232, 130).addBox(7.64F, -22.68F, -3.0F, 3.0F, 15.0F, 6.0F)
				.texOffs(26, 154).addBox(2.64F, -17.68F, -3.0F, 2.0F, 10.0F, 6.0F),
				PartPose.offset(15.36F, -0.32F, 0.0F));

		PartDefinition tridentPart = right_armPart.addOrReplaceChild("trident", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.04F, -53.72F, -2.32F, 6.0F, 87.0F, 5.0F)
				.texOffs(410, 154).addBox(-13.04F, -58.72F, -2.32F, 26.0F, 5.0F, 5.0F)
				.texOffs(36, 92).addBox(-3.04F, -89.72F, -2.32F, 6.0F, 31.0F, 5.0F)
				.texOffs(472, 154).addBox(-3.04F, -94.72F, -2.32F, 6.0F, 5.0F, 5.0F)
				.texOffs(236, 92).addBox(7.96F, -81.72F, -2.32F, 5.0F, 23.0F, 5.0F)
				.texOffs(0, 172).addBox(7.96F, -86.72F, -2.32F, 5.0F, 5.0F, 5.0F)
				.texOffs(256, 92).addBox(-13.04F, -81.72F, -2.32F, 5.0F, 23.0F, 5.0F)
				.texOffs(20, 172).addBox(-13.04F, -86.72F, -2.32F, 5.0F, 5.0F, 5.0F)
				.texOffs(182, 172).addBox(-3.04F, -58.72F, -5.32F, 6.0F, 5.0F, 3.0F)
				.texOffs(228, 172).addBox(9.96F, -74.72F, -2.32F, 5.0F, 3.0F, 5.0F)
				.texOffs(248, 172).addBox(-15.04F, -74.72F, -2.32F, 5.0F, 3.0F, 5.0F)
				.texOffs(400, 172).addBox(4.96F, -81.72F, -2.32F, 5.0F, 2.0F, 5.0F)
				.texOffs(420, 172).addBox(-10.04F, -81.72F, -2.32F, 5.0F, 2.0F, 5.0F),
				PartPose.offset(7.68F, 23.04F, -7.68F));

		PartDefinition left_armPart = poseidon_rootPart.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(408, 0).addBox(-7.64F, -4.68F, -5.0F, 10.0F, 30.0F, 10.0F)
				.texOffs(308, 130).addBox(-7.64F, 15.32F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.77F))
				.texOffs(0, 130).addBox(-10.64F, -7.68F, -8.0F, 16.0F, 8.0F, 16.0F)
				.texOffs(348, 130).addBox(-10.64F, 0.32F, -8.0F, 13.0F, 2.0F, 16.0F)
				.texOffs(42, 154).addBox(-4.64F, -17.68F, -3.0F, 2.0F, 10.0F, 6.0F)
				.texOffs(250, 130).addBox(-10.64F, -22.68F, -3.0F, 3.0F, 15.0F, 6.0F),
				PartPose.offset(-15.36F, -0.32F, 0.0F));

		PartDefinition right_legPart = poseidon_rootPart.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(288, 0).addBox(-5.12F, -0.28F, -5.0F, 10.0F, 31.0F, 10.0F)
				.texOffs(276, 92).addBox(-5.12F, -0.28F, -5.0F, 10.0F, 16.0F, 10.0F, new CubeDeformation(1.28F))
				.texOffs(256, 154).addBox(-5.12F, 15.72F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(1.41F))
				.texOffs(406, 130).addBox(-5.12F, 25.72F, -8.0F, 10.0F, 5.0F, 13.0F, new CubeDeformation(0.38F)),
				PartPose.offset(5.12F, 25.28F, 0.0F));

		PartDefinition left_legPart = poseidon_rootPart.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(328, 0).addBox(-4.88F, -0.28F, -5.0F, 10.0F, 31.0F, 10.0F)
				.texOffs(316, 92).addBox(-4.88F, -0.28F, -5.0F, 10.0F, 16.0F, 10.0F, new CubeDeformation(1.28F))
				.texOffs(296, 154).addBox(-4.88F, 15.72F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(1.41F))
				.texOffs(452, 130).addBox(-4.88F, 25.72F, -8.0F, 10.0F, 5.0F, 13.0F, new CubeDeformation(0.38F)),
				PartPose.offset(-5.12F, 25.28F, 0.0F));

		PartDefinition capePart = poseidon_rootPart.addOrReplaceChild("cape", CubeListBuilder.create()
				.texOffs(66, 0).addBox(13.0F, 0.44F, 4.88F, 5.0F, 51.0F, 3.0F)
				.texOffs(22, 0).addBox(8.0F, 0.44F, 6.88F, 5.0F, 58.0F, 2.0F)
				.texOffs(98, 0).addBox(3.0F, 0.44F, 4.88F, 5.0F, 46.0F, 3.0F)
				.texOffs(50, 0).addBox(-3.0F, 0.44F, 6.88F, 6.0F, 56.0F, 2.0F)
				.texOffs(82, 0).addBox(-8.0F, 0.44F, 4.88F, 5.0F, 48.0F, 3.0F)
				.texOffs(36, 0).addBox(-13.0F, 0.44F, 6.88F, 5.0F, 58.0F, 2.0F)
				.texOffs(114, 0).addBox(-18.0F, 0.44F, 4.88F, 5.0F, 43.0F, 3.0F),
				PartPose.offsetAndRotation(-0.0F, -5.44F, 5.12F, 0.24F, 0.0F, 0.0F));

		return LayerDefinition.create(mesh, 512, 256);
	}
}

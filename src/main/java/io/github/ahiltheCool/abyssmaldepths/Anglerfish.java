
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public class Anglerfish extends EntityModel<EntityRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(
					Identifier.fromNamespaceAndPath(Main.MOD_ID, "angler_fish"),
					"main"
			);

	private final ModelPart bb_main;

	public Anglerfish(ModelPart root) {
		super(root);
		this.bb_main = root.getChild("bb_main");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bb_main = partdefinition.addOrReplaceChild(
				"bb_main",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.0F, -15.0F, -1.0F, 8.0F, 8.0F, 8.0F)
						.texOffs(12, 27).addBox(-3.0F, -14.0F, 7.0F, 6.0F, 6.0F, 1.0F)
						.texOffs(26, 27).addBox(-1.0F, -14.0F, -5.0F, 2.0F, 6.0F, 2.0F)
						.texOffs(0, 16).addBox(-3.0F, -14.0F, -3.0F, 6.0F, 6.0F, 2.0F)
						.texOffs(28, 16).addBox(0.0F, -19.0F, 5.0F, 1.0F, 4.0F, 1.0F)
						.texOffs(28, 21).addBox(0.0F, -21.0F, 6.0F, 1.0F, 4.0F, 1.0F)
						.texOffs(32, 0).addBox(0.0F, -22.0F, 7.0F, 1.0F, 3.0F, 1.0F)
						.texOffs(12, 24).addBox(0.0F, -23.0F, 8.0F, 1.0F, 2.0F, 1.0F)
						.texOffs(32, 8).addBox(0.0F, -22.0F, 9.0F, 1.0F, 2.0F, 1.0F)
						.texOffs(32, 4).addBox(0.0F, -21.0F, 10.0F, 1.0F, 3.0F, 1.0F),
				PartPose.offset(0.0F, 28.0F, 0.0F)
		);

		bb_main.addOrReplaceChild(
				"cube_r1",
				CubeListBuilder.create()
						.texOffs(0, 24).addBox(-1.0F, 1.0F, -6.0F, 1.0F, 6.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, -3.0F, 0.0F, -0.5672F, 0.0F)
		);

		bb_main.addOrReplaceChild(
				"cube_r2",
				CubeListBuilder.create()
						.texOffs(16, 16).addBox(0.0F, -7.0F, -1.0F, 1.0F, 6.0F, 5.0F),
				PartPose.offsetAndRotation(-3.0F, -7.0F, -8.0F, 0.0F, 0.5672F, 0.0F)
		);

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(EntityRenderState state) {
		super.setupAnim(state);
	}
}

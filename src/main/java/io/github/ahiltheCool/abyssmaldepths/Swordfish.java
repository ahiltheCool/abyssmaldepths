
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public class Swordfish extends EntityModel<EntityRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(
					Identifier.fromNamespaceAndPath(Main.MOD_ID, "swordfish"),
					"main"
			);

	private final ModelPart top;
	private final ModelPart body;
	private final ModelPart fins;
	private final ModelPart fins2;
	private final ModelPart back;

	public Swordfish(ModelPart root) {
		super(root);

		this.top = root.getChild("top");
		this.body = root.getChild("body");
		this.fins = root.getChild("fins");
		this.fins2 = root.getChild("fins2");
		this.back = root.getChild("back");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		partdefinition.addOrReplaceChild("top",
				CubeListBuilder.create()
						.texOffs(48, 45).addBox(-1.0F, -5.0F, 5.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(38, 32).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 12.0F)
						.texOffs(0, 40).addBox(-1.0F, -2.0F, 1.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(40, 0).addBox(-1.0F, -3.0F, 3.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(24, 45).addBox(-1.0F, -4.0F, 4.0F, 1.0F, 1.0F, 11.0F),
				PartPose.offset(0.0F, 15.0F, -6.0F));

		partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(48, 69).addBox(-3.0F, 1.0F, -7.0F, 5.0F, 5.0F, 5.0F)
						.texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 7.0F, 6.0F, 13.0F)
						.texOffs(0, 19).addBox(-2.0F, 1.0F, 11.0F, 3.0F, 5.0F, 16.0F)
						.texOffs(38, 19).addBox(-1.0F, 3.0F, -19.0F, 1.0F, 1.0F, 12.0F),
				PartPose.offset(0.0F, 15.0F, -6.0F));

		partdefinition.addOrReplaceChild("fins",
				CubeListBuilder.create()
						.texOffs(0, 52).addBox(-1.0F, -5.0F, 5.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(24, 57).addBox(-1.0F, -4.0F, 4.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(48, 57).addBox(-1.0F, -3.0F, 3.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(0, 64).addBox(-1.0F, -2.0F, 2.0F, 1.0F, 1.0F, 11.0F),
				PartPose.offset(4.0F, 21.0F, -7.0F));

		partdefinition.addOrReplaceChild("fins2",
				CubeListBuilder.create()
						.texOffs(64, 0).addBox(-1.0F, -5.0F, 5.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(64, 12).addBox(-1.0F, -4.0F, 4.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(64, 24).addBox(-1.0F, -3.0F, 3.0F, 1.0F, 1.0F, 11.0F)
						.texOffs(24, 69).addBox(-1.0F, -2.0F, 2.0F, 1.0F, 1.0F, 11.0F),
				PartPose.offset(-4.0F, 21.0F, -7.0F));

		PartDefinition back = partdefinition.addOrReplaceChild("back",
				CubeListBuilder.create(),
				PartPose.offset(12.0F, 24.0F, 27.0F));

		back.addOrReplaceChild("cube_r1",
				CubeListBuilder.create()
						.texOffs(10, 12).addBox(-2.0F, -7.0F, 15.0F, 11.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -21.0F, 0.0F, -0.9163F, 0.0F));

		back.addOrReplaceChild("cube_r2",
				CubeListBuilder.create()
						.texOffs(64, 36).addBox(-1.0F, -7.0F, 15.0F, 10.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, -2.2253F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(EntityRenderState state) {
		super.setupAnim(state);
	}
}

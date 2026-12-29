
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public class Shark extends EntityModel<EntityRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath(Main.MOD_ID, "shark"),
                    "main"
            );

    private final ModelPart top2;
    private final ModelPart bb_main;

    public Shark(ModelPart root) {
        super(root);

        this.top2 = root.getChild("top2");
        this.bb_main = root.getChild("bb_main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition top2 = partdefinition.addOrReplaceChild(
                "top2",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(
                        -5.0F, 18.0F, 10.0F,
                        0.0F, -1.5708F, 0.0F
                )
        );

        PartDefinition bb_main = partdefinition.addOrReplaceChild(
                "bb_main",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -16.0F, -8.0F, 30.0F, 16.0F, 16.0F)
                        .texOffs(0, 32)
                        .addBox(-18.0F, -14.0F, -6.0F, 10.0F, 12.0F, 12.0F)
                        .texOffs(0, 56)
                        .addBox(-30.0F, -12.0F, -4.0F, 12.0F, 8.0F, 8.0F)
                        .texOffs(44, 32)
                        .addBox(22.0F, -14.0F, -6.0F, 10.0F, 12.0F, 12.0F)
                        .texOffs(76, 72)
                        .addBox(1.0F, -18.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                        .texOffs(76, 78)
                        .addBox(-2.0F, -19.0F, -1.0F, 13.0F, 1.0F, 2.0F)
                        .texOffs(76, 81)
                        .addBox(-3.0F, -20.0F, -1.0F, 12.0F, 1.0F, 2.0F)
                        .texOffs(0, 83)
                        .addBox(-4.0F, -21.0F, -1.0F, 11.0F, 1.0F, 2.0F)
                        .texOffs(26, 83)
                        .addBox(-3.0F, -22.0F, -1.0F, 9.0F, 1.0F, 2.0F)
                        .texOffs(48, 83)
                        .addBox(-2.0F, -23.0F, -1.0F, 6.0F, 1.0F, 2.0F)
                        .texOffs(64, 83)
                        .addBox(0.0F, -24.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        bb_main.addOrReplaceChild(
                "cube_r1",
                CubeListBuilder.create()
                        .texOffs(40, 64)
                        .addBox(-23.0F, -6.0F, 18.0F, 20.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(
                        14.0F, -15.0F, 22.0F,
                        -3.0409F, 0.4025F, -0.7074F
                )
        );

        bb_main.addOrReplaceChild(
                "cube_r2",
                CubeListBuilder.create()
                        .texOffs(40, 56)
                        .addBox(-16.0F, -6.0F, -1.0F, 20.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(
                        9.0F, 0.0F, -7.0F,
                        0.1089F, -0.5529F, -0.8043F
                )
        );

        bb_main.addOrReplaceChild(
                "cube_r3",
                CubeListBuilder.create()
                        .texOffs(38, 72)
                        .addBox(-13.0F, -12.0F, 1.0F, 16.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(
                        -31.0F, -4.0F, 8.0F,
                        1.5708F, 0.0F, -0.4363F
                )
        );

        bb_main.addOrReplaceChild(
                "cube_r4",
                CubeListBuilder.create()
                        .texOffs(0, 72)
                        .addBox(-13.0F, -12.0F, 1.0F, 16.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(
                        -33.0F, -7.0F, 8.0F,
                        1.5708F, 0.0F, 0.3927F
                )
        );

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        // Shark animation will go here later.
    }
}

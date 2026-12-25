package com.alienxmod.client.model;

import com.alienxmod.AlienXMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class AlienXModel<T extends LivingEntity> extends HumanoidModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "alien_x"), "main"
    );

    private final ModelPart centerHorn;
    private final ModelPart leftHorn;
    private final ModelPart rightHorn;

    public AlienXModel(ModelPart root) {
        super(root);
        this.hat.visible = false;
        this.centerHorn = this.head.getChild("center_horn");
        this.leftHorn = this.head.getChild("left_horn");
        this.rightHorn = this.head.getChild("right_horn");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = meshDefinition.getRoot();
        PartDefinition head = root.getChild("head");

        PartDefinition centerHorn = head.addOrReplaceChild(
                "center_horn",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -7.8F, -0.5F, -0.22F, 0.0F, 0.0F)
        );
        centerHorn.addOrReplaceChild(
                "center_horn_tip",
                CubeListBuilder.create()
                        .texOffs(40, 0)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -4.6F, 0.0F, -0.18F, 0.0F, 0.0F)
        );

        PartDefinition leftHorn = head.addOrReplaceChild(
                "left_horn",
                CubeListBuilder.create()
                        .texOffs(32, 8)
                        .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.7F, -7.6F, -0.3F, -0.20F, 0.0F, 0.48F)
        );
        leftHorn.addOrReplaceChild(
                "left_horn_tip",
                CubeListBuilder.create()
                        .texOffs(40, 8)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -3.7F, 0.0F, -0.14F, 0.0F, 0.20F)
        );

        PartDefinition rightHorn = head.addOrReplaceChild(
                "right_horn",
                CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.7F, -7.6F, -0.3F, -0.20F, 0.0F, -0.48F)
        );
        rightHorn.addOrReplaceChild(
                "right_horn_tip",
                CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -3.7F, 0.0F, -0.14F, 0.0F, -0.20F)
        );

        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    @Override
    public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.centerHorn.xRot = -0.22F;
        this.leftHorn.zRot = 0.48F;
        this.rightHorn.zRot = -0.48F;
    }
}

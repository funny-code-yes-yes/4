package com.reactivemobs;

import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;

public class CrouchingWitherSkeletonModel extends SkeletonModel<SkeletonRenderState> {
    public CrouchingWitherSkeletonModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(SkeletonRenderState state) {
        super.setupAnim(state);
        if (!state.isCrouching) return;
        body.xRot = 0.5F;
        body.y += 2.5F;
        rightArm.xRot += 0.35F;
        leftArm.xRot += 0.35F;
        head.y += 2.5F;
        rightLeg.xRot -= 0.35F;
        leftLeg.xRot -= 0.35F;
        rightLeg.z = 2.0F;
        leftLeg.z = 2.0F;
    }
}

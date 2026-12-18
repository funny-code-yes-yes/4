package com.reactivemobs;

import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;

/** Re-applies humanoid crouching offsets after EndermanModel resets its tall-limb pose. */
public class CrouchingEndermanModel extends EndermanModel<EndermanRenderState> {
    public CrouchingEndermanModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(EndermanRenderState state) {
        super.setupAnim(state);
        if (!state.isCrouching) return;

        body.xRot = 0.5F;
        body.y += 3.2F;
        rightArm.xRot += 0.4F;
        leftArm.xRot += 0.4F;
        head.y += 4.2F;
        rightLeg.y += 0.2F;
        leftLeg.y += 0.2F;
        rightLeg.z = 4.0F;
        leftLeg.z = 4.0F;
    }
}

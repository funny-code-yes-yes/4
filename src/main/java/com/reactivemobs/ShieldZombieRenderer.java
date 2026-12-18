package com.reactivemobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Zombie;

/** Renders zombies and husks with {@link ShieldZombieModel} so a raised shield is posed like a player's. */
public class ShieldZombieRenderer extends AbstractZombieRenderer<Zombie, ZombieRenderState,
        ShieldZombieModel<ZombieRenderState>> {
    private final Identifier texture;
    private final float modelScale;

    public ShieldZombieRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer,
                                ModelLayerLocation innerArmor, ModelLayerLocation outerArmor,
                                Identifier texture, float modelScale) {
        super(context,
                new ShieldZombieModel<>(context.bakeLayer(layer)),
                new ShieldZombieModel<>(context.bakeLayer(innerArmor)),
                new ShieldZombieModel<>(context.bakeLayer(outerArmor)));
        this.texture = texture;
        this.modelScale = modelScale;
    }

    @Override
    protected void scale(ZombieRenderState state, PoseStack poseStack) {
        poseStack.scale(modelScale, modelScale, modelScale);
        super.scale(state, poseStack);
    }

    @Override
    protected void setupRotations(ZombieRenderState state, PoseStack poseStack,
                                  float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (!state.hasPose(net.minecraft.world.entity.Pose.SWIMMING)) return;

        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.translate(0.0F, -1.0F, 0.3F);
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return texture;
    }
}

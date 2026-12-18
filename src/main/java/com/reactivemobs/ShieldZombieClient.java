package com.reactivemobs;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** Client-only: swaps the zombie and husk renderers for ones that can pose a raised shield. */
@EventBusSubscriber(modid = ReactiveMobs.MODID, value = Dist.CLIENT)
public final class ShieldZombieClient {
    private ShieldZombieClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.ZOMBIE, context -> new ShieldZombieRenderer(context,
                ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_BABY,
                ModelLayers.ZOMBIE_ARMOR, ModelLayers.ZOMBIE_BABY_ARMOR,
                Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png"), 1.0F));
        event.registerEntityRenderer(EntityType.HUSK, context -> new ShieldZombieRenderer(context,
                ModelLayers.HUSK, ModelLayers.HUSK_BABY,
                ModelLayers.HUSK_ARMOR, ModelLayers.HUSK_BABY_ARMOR,
                Identifier.withDefaultNamespace("textures/entity/zombie/husk.png"), 1.0625F));
        event.registerEntityRenderer(EntityType.ENDERMAN, CrouchingEndermanRenderer::new);
        event.registerEntityRenderer(EntityType.WITHER_SKELETON, CrouchingWitherSkeletonRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SWEAT.get(), SweatParticle.Provider::new);
    }
}

package com.reactivemobs;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public final class SweatParticle extends SingleQuadParticle {
    private SweatParticle(ClientLevel level, double x, double y, double z,
                          double xd, double yd, double zd, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, xd, yd, zd, sprites.get(random));
        this.setSpriteFromAge(sprites);
        this.quadSize = 0.22f;
        this.lifetime = 12;
        this.gravity = 0.025f;
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        super.tick();
        this.alpha = Math.max(0.0f, 1.0f - this.age / (float) this.lifetime);
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd, RandomSource random) {
            return new SweatParticle(level, x, y, z, xd, yd, zd, sprites, random);
        }
    }
}

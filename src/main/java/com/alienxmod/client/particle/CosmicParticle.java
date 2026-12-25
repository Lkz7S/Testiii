package com.alienxmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;

public class CosmicParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseSize;
    private final float sizeGrowth;
    private final float rotSpeed;

    protected CosmicParticle(
            ClientLevel level, double x, double y, double z,
            double xd, double yd, double zd,
            SpriteSet sprites,
            int lifetime,
            float baseSize,
            float sizeGrowth,
            float gravity,
            float rotSpeed,
            float r, float g, float b
    ) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites;
        this.lifetime = lifetime;
        this.baseSize = baseSize;
        this.sizeGrowth = sizeGrowth;
        this.quadSize = baseSize;
        this.gravity = gravity;
        this.rotSpeed = rotSpeed;
        this.setColor(r, g, b);
        this.roll = this.random.nextFloat() * ((float) Math.PI * 2.0F);
        this.oRoll = this.roll;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) this.age / (float) this.lifetime;
        this.quadSize = this.baseSize + this.sizeGrowth * progress;
        this.alpha = Math.max(0.0F, 1.0F - progress * progress);
        this.oRoll = this.roll;
        this.roll += this.rotSpeed;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class StarSparkProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public StarSparkProvider(SpriteSet sprites) { this.sprites = sprites; }

        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double xd, double yd, double zd) {
            return new CosmicParticle(l, x, y, z, xd, yd, zd, sprites, 20 + l.random.nextInt(12), 0.18F, 0.08F, -0.015F, 0.06F, 1.0F, 1.0F, 1.0F);
        }
    }

    public static class GreenRingProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public GreenRingProvider(SpriteSet sprites) { this.sprites = sprites; }

        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double xd, double yd, double zd) {
            return new CosmicParticle(l, x, y, z, xd, yd, zd, sprites, 22, 0.35F, 1.85F, 0.0F, 0.02F, 0.9F, 1.0F, 0.95F);
        }
    }

    public static class ClockShardProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public ClockShardProvider(SpriteSet sprites) { this.sprites = sprites; }

        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double xd, double yd, double zd) {
            return new CosmicParticle(l, x, y, z, xd, yd, zd, sprites, 24 + l.random.nextInt(10), 0.22F, -0.06F, -0.04F, -0.14F, 1.0F, 1.0F, 1.0F);
        }
    }

    public static class RiftShardProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public RiftShardProvider(SpriteSet sprites) { this.sprites = sprites; }

        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double xd, double yd, double zd) {
            return new CosmicParticle(l, x, y, z, xd, yd, zd, sprites, 18 + l.random.nextInt(10), 0.24F, -0.08F, 0.01F, 0.16F, 1.0F, 1.0F, 1.0F);
        }
    }

    public static class AccretionSparkProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public AccretionSparkProvider(SpriteSet sprites) { this.sprites = sprites; }

        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double xd, double yd, double zd) {
            return new CosmicParticle(l, x, y, z, xd, yd, zd, sprites, 16 + l.random.nextInt(10), 0.26F, -0.10F, 0.0F, 0.05F, 1.0F, 1.0F, 1.0F);
        }
    }
}

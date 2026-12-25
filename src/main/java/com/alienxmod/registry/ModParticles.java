package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, AlienXMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STAR_MOTE =
            PARTICLES.register("star_mote", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VOID_RING =
            PARTICLES.register("void_ring", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STAR_SPARK =
            PARTICLES.register("star_spark", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GREEN_RING =
            PARTICLES.register("green_ring", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CLOCK_SHARD =
            PARTICLES.register("clock_shard", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RIFT_SHARD =
            PARTICLES.register("rift_shard", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACCRETION_SPARK =
            PARTICLES.register("accretion_spark", () -> new SimpleParticleType(true));

    private ModParticles() {}
}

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

    private ModParticles() {}
}

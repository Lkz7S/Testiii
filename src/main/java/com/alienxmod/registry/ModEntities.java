package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import com.alienxmod.entity.AlienXCloneEntity;
import com.alienxmod.entity.DimensionalRiftEntity;
import com.alienxmod.entity.GravityVortexEntity;
import com.alienxmod.entity.TemporalPulseEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, AlienXMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<AlienXCloneEntity>> ALIEN_X_CLONE =
            ENTITIES.register(
                    "alien_x_clone",
                    () -> EntityType.Builder.<AlienXCloneEntity>of(AlienXCloneEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .clientTrackingRange(8)
                            .build("alien_x_clone")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<GravityVortexEntity>> GRAVITY_VORTEX =
            ENTITIES.register(
                    "gravity_vortex",
                    () -> EntityType.Builder.<GravityVortexEntity>of(GravityVortexEntity::new, MobCategory.MISC)
                            .sized(0.9F, 0.9F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build("gravity_vortex")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<DimensionalRiftEntity>> DIMENSIONAL_RIFT =
            ENTITIES.register(
                    "dimensional_rift",
                    () -> EntityType.Builder.<DimensionalRiftEntity>of(DimensionalRiftEntity::new, MobCategory.MISC)
                            .sized(1.0F, 2.2F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build("dimensional_rift")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<TemporalPulseEntity>> TEMPORAL_PULSE =
            ENTITIES.register(
                    "temporal_pulse",
                    () -> EntityType.Builder.<TemporalPulseEntity>of(TemporalPulseEntity::new, MobCategory.MISC)
                            .sized(0.8F, 0.8F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build("temporal_pulse")
            );

    private ModEntities() {}
}

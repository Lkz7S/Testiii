package com.alienxmod.entity;

import com.alienxmod.registry.ModParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class TemporalPulseEntity extends Entity {
    public static final int MAX_LIFE_TICKS = 40;
    private int ageTicks;

    public TemporalPulseEntity(EntityType<? extends TemporalPulseEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        ageTicks++;
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        if (ageTicks % 5 == 0) {
            double r = 1.0 + (ageTicks / (double) MAX_LIFE_TICKS) * 5.0;
            for (int i = 0; i < 4; i++) {
                double a = (ageTicks * 0.35) + i * (Math.PI * 0.5);
                serverLevel.sendParticles(
                        ModParticles.CLOCK_SHARD.get(),
                        this.getX() + Math.cos(a) * r,
                        this.getY() + 0.6,
                        this.getZ() + Math.sin(a) * r,
                        1, 0.1, 0.15, 0.1, 0.02
                );
            }
        }
        if (ageTicks >= MAX_LIFE_TICKS) {
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ageTicks = tag.getInt("AgeTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("AgeTicks", ageTicks);
    }
}

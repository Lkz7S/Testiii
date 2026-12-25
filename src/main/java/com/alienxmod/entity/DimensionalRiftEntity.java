package com.alienxmod.entity;

import com.alienxmod.registry.ModParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class DimensionalRiftEntity extends Entity {
    public static final int MAX_LIFE_TICKS = 36;
    private int ageTicks;

    public DimensionalRiftEntity(EntityType<? extends DimensionalRiftEntity> type, Level level) {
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
        if (ageTicks % 4 == 0 && ageTicks < MAX_LIFE_TICKS - 4) {
            serverLevel.sendParticles(
                    ModParticles.RIFT_SHARD.get(),
                    this.getX(), this.getY() + 1.1, this.getZ(),
                    2, 0.35, 0.7, 0.35, 0.04
            );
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

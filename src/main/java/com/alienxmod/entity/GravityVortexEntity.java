package com.alienxmod.entity;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.registry.ModDamageTypes;
import com.alienxmod.registry.ModParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class GravityVortexEntity extends Entity {
    private static final int MAX_LIFE_TICKS = 100; // 5 segundos
    private static final int MAX_ENTITIES_PER_TICK = 40;

    @Nullable
    private UUID ownerUuid;
    private int ageTicks;

    public GravityVortexEntity(EntityType<? extends GravityVortexEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(@Nullable Player owner) {
        this.ownerUuid = owner != null ? owner.getUUID() : null;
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
        int radius = AlienXConfig.VORTEX_RADIUS.get();
        Vec3 center = this.position();

        if (ageTicks % 2 == 0) {
            for (int i = 0; i < 3; i++) {
                double ang = (ageTicks * 0.45) + i * (Math.PI * 2.0 / 3.0);
                double r = 1.6 + (i * 0.45);
                serverLevel.sendParticles(
                        ModParticles.ACCRETION_SPARK.get(),
                        center.x + Math.cos(ang) * r,
                        center.y + 0.35 + Math.sin(ang * 0.5) * 0.2,
                        center.z + Math.sin(ang) * r,
                        1, 0.08, 0.05, 0.08, 0.02
                );
            }
        }
        if (ageTicks % 4 == 0) {
            serverLevel.sendParticles(ModParticles.STAR_SPARK.get(), center.x, center.y + 0.4, center.z, 3, 2.0, 1.5, 2.0, 0.06);
        }

        AABB box = new AABB(center, center).inflate(radius);
        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (!e.isAlive()) {
                return false;
            }
            if (ownerUuid != null && ownerUuid.equals(e.getUUID())) {
                return false;
            }
            if (e instanceof AlienXCloneEntity clone && ownerUuid != null && ownerUuid.equals(clone.getOwnerUuid())) {
                return false;
            }
            if (e instanceof Player p) {
                return AlienXConfig.ALLOW_PVP_ABILITIES.get() && !p.isCreative() && !p.isSpectator();
            }
            return !(e instanceof EnderDragon);
        });

        Entity attacker = ownerUuid != null ? serverLevel.getPlayerByUUID(ownerUuid) : null;
        boolean pulseDamage = ageTicks % 15 == 0;
        boolean finalBurst = ageTicks >= MAX_LIFE_TICKS;

        int count = 0;
        for (LivingEntity target : entities) {
            if (++count > MAX_ENTITIES_PER_TICK) {
                break;
            }
            Vec3 toCenter = center.subtract(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
            double dist = toCenter.length();
            if (dist > radius || dist < 0.05) {
                continue;
            }
            if (finalBurst) {
                Vec3 push = toCenter.normalize().scale(-1.25).add(0.0, 0.45, 0.0);
                target.setDeltaMovement(push);
                target.hurtMarked = true;
            } else {
                double strength = 0.08 + 0.16 * (1.0 - dist / radius);
                target.setDeltaMovement(target.getDeltaMovement().add(toCenter.normalize().scale(strength)));
                target.hurtMarked = true;
                target.fallDistance = 0.0F;
                if (pulseDamage && dist < radius * 0.7) {
                    target.hurt(ModDamageTypes.cosmic(serverLevel, attacker), 3.0F);
                }
            }
        }

        if (finalBurst) {
            serverLevel.sendParticles(ModParticles.VOID_RING.get(), center.x, center.y + 0.4, center.z, 10, 0.8, 0.8, 0.8, 0.14);
            serverLevel.sendParticles(ModParticles.ACCRETION_SPARK.get(), center.x, center.y + 0.4, center.z, 20, 1.0, 0.6, 1.0, 0.18);
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ageTicks = tag.getInt("AgeTicks");
        ownerUuid = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("AgeTicks", ageTicks);
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
    }
}

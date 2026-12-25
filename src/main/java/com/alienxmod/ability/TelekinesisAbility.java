package com.alienxmod.ability;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TelekinesisAbility {
    private static final double RANGE = 18.0;
    private static final int HOLD_TICKS = 60;

    private record HoldState(List<UUID> targets, double distance, long expireTick) {}

    private static final Map<UUID, HoldState> HELD = new ConcurrentHashMap<>();

    /** Returns true if a cooldown should be started (on grab or throw). */
    public static boolean toggleOrCast(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        HoldState current = HELD.remove(player.getUUID());

        if (current != null && now < current.expireTick()) {
            Vec3 throwVec = player.getLookAngle().normalize().scale(2.1).add(0.0, 0.45, 0.0);
            for (UUID id : current.targets()) {
                Entity entity = level.getEntity(id);
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    if (isBoss(living)) {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                    } else {
                        living.setDeltaMovement(throwVec);
                        living.hurtMarked = true;
                        living.fallDistance = 0.0F;
                    }
                }
            }
            level.playSound(null, player.blockPosition(), ModSounds.TELEKINESIS_CAST.get(), SoundSource.PLAYERS, 0.85F, 1.25F);
            return true;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB box = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(3.0);

        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (e == player || !e.isAlive()) {
                return false;
            }
            if (e instanceof Player && !AlienXConfig.ALLOW_PVP_ABILITIES.get()) {
                return false;
            }
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double dist = to.length();
            return dist <= RANGE && dist > 0.5 && to.normalize().dot(look) > 0.82;
        });

        if (candidates.isEmpty()) {
            return false;
        }

        List<UUID> grabbed = new ArrayList<>();
        double avgDist = 0.0;
        for (int i = 0; i < Math.min(3, candidates.size()); i++) {
            LivingEntity target = candidates.get(i);
            grabbed.add(target.getUUID());
            avgDist += target.position().distanceTo(player.position());
            if (isBoss(target)) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            }
            level.sendParticles(ModParticles.STAR_MOTE.get(), target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.35, 0.4, 0.35, 0.03);
        }

        avgDist = Math.max(4.0, Math.min(12.0, avgDist / grabbed.size()));
        HELD.put(player.getUUID(), new HoldState(grabbed, avgDist, now + HOLD_TICKS));
        level.playSound(null, player.blockPosition(), ModSounds.TELEKINESIS_CAST.get(), SoundSource.PLAYERS, 0.85F, 0.8F);
        return true;
    }

    public static void tickPlayer(ServerPlayer player) {
        HoldState state = HELD.get(player.getUUID());
        if (state == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (level.getGameTime() >= state.expireTick() || !player.isAlive()) {
            HELD.remove(player.getUUID());
            return;
        }

        Vec3 anchor = player.getEyePosition().add(player.getLookAngle().normalize().scale(state.distance()));
        for (UUID id : state.targets()) {
            Entity entity = level.getEntity(id);
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (isBoss(living)) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
                continue;
            }
            Vec3 delta = anchor.subtract(living.position().add(0.0, living.getBbHeight() * 0.5, 0.0)).scale(0.35);
            living.setDeltaMovement(delta);
            living.hurtMarked = true;
            living.fallDistance = 0.0F;
            if (level.getGameTime() % 4 == 0) {
                level.sendParticles(ModParticles.STAR_MOTE.get(), living.getX(), living.getY() + 0.2, living.getZ(), 2, 0.25, 0.05, 0.25, 0.01);
            }
        }
    }

    public static boolean isHolding(UUID playerId) {
        return HELD.containsKey(playerId);
    }

    public static void release(UUID playerId) {
        HELD.remove(playerId);
    }

    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof EnderDragon || entity instanceof WitherBoss;
    }

    private TelekinesisAbility() {}
}

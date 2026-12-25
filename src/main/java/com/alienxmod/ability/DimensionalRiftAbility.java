package com.alienxmod.ability;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.entity.DimensionalRiftEntity;
import com.alienxmod.registry.ModDamageTypes;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class DimensionalRiftAbility {
    private static final double MAX_DISTANCE = 24.0;

    public static boolean execute(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.position();
        Vec3 dir = player.getLookAngle().normalize();

        Vec3 safeDest = start;
        for (double d = 1.0; d <= MAX_DISTANCE; d += 1.0) {
            Vec3 candidate = start.add(dir.scale(d));
            if (level.dimension() == Level.NETHER && candidate.y >= 126.0) {
                break;
            }
            BlockPos feet = BlockPos.containing(candidate);
            BlockPos head = feet.above();
            if (!level.isLoaded(feet) || !level.isLoaded(head)) {
                break;
            }
            if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    || !level.getBlockState(head).getCollisionShape(level, head).isEmpty()) {
                break;
            }
            safeDest = candidate;
            if (((int) d) % 2 == 0) {
                level.sendParticles(ModParticles.STAR_SPARK.get(), candidate.x, candidate.y + 1.0, candidate.z, 2, 0.15, 0.2, 0.15, 0.02);
            }
        }

        if (safeDest.distanceToSqr(start) < 0.8) {
            return false;
        }

        spawnRift(level, start);
        player.teleportTo(level, safeDest.x, safeDest.y, safeDest.z, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;
        spawnRift(level, safeDest);

        float damage = AlienXConfig.RIFT_DAMAGE.get().floatValue();
        AABB slashBox = player.getBoundingBox().inflate(4.0, 2.0, 4.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, slashBox, e -> {
            if (e == player || !e.isAlive()) {
                return false;
            }
            if (e instanceof Player p) {
                return AlienXConfig.ALLOW_PVP_ABILITIES.get() && !p.isCreative() && !p.isSpectator();
            }
            return true;
        });

        for (LivingEntity target : targets) {
            target.hurt(ModDamageTypes.cosmic(level, player), damage);
            level.sendParticles(ModParticles.RIFT_SHARD.get(), target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.4, 0.3, 0.08);
        }

        level.sendParticles(ModParticles.RIFT_SHARD.get(), safeDest.x, safeDest.y + 1.0, safeDest.z, 12, 0.5, 0.7, 0.5, 0.09);
        level.playSound(null, player.blockPosition(), ModSounds.RIFT_SLASH.get(), SoundSource.PLAYERS, 0.65F, 1.45F);
        return true;
    }

    private static void spawnRift(ServerLevel level, Vec3 pos) {
        DimensionalRiftEntity rift = ModEntities.DIMENSIONAL_RIFT.get().create(level);
        if (rift != null) {
            rift.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
            level.addFreshEntity(rift);
        }
    }

    private DimensionalRiftAbility() {}
}

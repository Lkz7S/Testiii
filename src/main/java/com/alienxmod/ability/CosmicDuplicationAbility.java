package com.alienxmod.ability;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.entity.AlienXCloneEntity;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CosmicDuplicationAbility {
    private static final int SUMMON_COUNT = 3;
    private static final Map<UUID, Deque<UUID>> ACTIVE_CLONES = new ConcurrentHashMap<>();

    public static boolean execute(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Deque<UUID> deque = ACTIVE_CLONES.computeIfAbsent(player.getUUID(), k -> new ArrayDeque<>());

        // Limpa referencias de clones mortos/removidos
        deque.removeIf(id -> {
            Entity e = level.getEntity(id);
            return e == null || !e.isAlive();
        });

        int cap = AlienXConfig.MAX_CLONES_PER_PLAYER.get();
        while (deque.size() + SUMMON_COUNT > cap && !deque.isEmpty()) {
            UUID oldestId = deque.pollFirst();
            Entity old = level.getEntity(oldestId);
            if (old != null) {
                old.discard();
            }
        }

        double baseYaw = Math.toRadians(player.getYRot());
        int spawned = 0;

        for (int i = 0; i < SUMMON_COUNT; i++) {
            double angle = baseYaw + (i - 1) * (Math.PI * 0.55);
            Vec3 pos = player.position().add(-Math.sin(angle) * 2.2, 0.2, Math.cos(angle) * 2.2);
            BlockPos bp = BlockPos.containing(pos);
            if (!level.isLoaded(bp)) {
                continue;
            }
            AlienXCloneEntity clone = ModEntities.ALIEN_X_CLONE.get().create(level);
            if (clone == null) {
                continue;
            }
            clone.setOwnerUuid(player.getUUID());
            clone.setLifeTicks(15 * 20);
            clone.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
            level.addFreshEntity(clone);

            level.sendParticles(ModParticles.STAR_MOTE.get(), pos.x, pos.y + 1.0, pos.z, 12, 0.35, 0.6, 0.35, 0.04);
            deque.addLast(clone.getUUID());
            spawned++;
        }

        if (spawned > 0) {
            level.playSound(null, player.blockPosition(), ModSounds.CLONE_SUMMON.get(), SoundSource.PLAYERS, 0.85F, 1.25F);
            return true;
        }
        return false;
    }

    public static void clearPlayer(UUID playerId) {
        ACTIVE_CLONES.remove(playerId);
    }

    private CosmicDuplicationAbility() {}
}

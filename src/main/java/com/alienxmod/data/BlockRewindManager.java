package com.alienxmod.data;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class BlockRewindManager {
    private record Snapshot(BlockPos pos, BlockState state, long gameTime) {}

    private static final Map<ResourceKey<Level>, Deque<Snapshot>> BUFFERS = new HashMap<>();

    public static void recordBreak(ServerLevel level, BlockPos pos, BlockState state) {
        if (!isRewindSafe(state)) {
            return;
        }
        Deque<Snapshot> deque = BUFFERS.computeIfAbsent(level.dimension(), k -> new ArrayDeque<>());
        pruneExpired(deque, level.getGameTime());

        int limit = AlienXConfig.REWIND_BUFFER_LIMIT.get();
        while (deque.size() >= limit) {
            deque.pollFirst();
        }
        deque.addLast(new Snapshot(pos.immutable(), state, level.getGameTime()));
    }

    public static int rewindAround(ServerLevel level, BlockPos center, int radius) {
        Deque<Snapshot> deque = BUFFERS.get(level.dimension());
        if (deque == null || deque.isEmpty()) {
            return 0;
        }
        pruneExpired(deque, level.getGameTime());

        double maxDistSq = radius * radius;
        int restored = 0;

        Iterator<Snapshot> it = deque.descendingIterator();
        while (it.hasNext()) {
            Snapshot snap = it.next();
            if (snap.pos().distSqr(center) > maxDistSq) {
                continue;
            }
            if (!level.isLoaded(snap.pos())) {
                continue;
            }
            BlockState current = level.getBlockState(snap.pos());
            if (!current.canBeReplaced() && !current.isAir()) {
                continue;
            }
            level.setBlock(snap.pos(), snap.state(), 3);
            level.sendParticles(
                    ModParticles.CLOCK_SHARD.get(),
                    snap.pos().getX() + 0.5,
                    snap.pos().getY() + 0.5,
                    snap.pos().getZ() + 0.5,
                    4, 0.25, 0.25, 0.25, 0.03
            );
            it.remove();
            restored++;
        }
        return restored;
    }

    public static void clearAll() {
        BUFFERS.clear();
    }

    private static void pruneExpired(Deque<Snapshot> deque, long now) {
        long maxAgeTicks = AlienXConfig.REWIND_MAX_AGE_SECONDS.get() * 20L;
        while (!deque.isEmpty() && now - deque.peekFirst().gameTime() > maxAgeTicks) {
            deque.pollFirst();
        }
    }

    private static boolean isRewindSafe(BlockState state) {
        if (state.isAir() || state.hasBlockEntity()) {
            return false;
        }
        return !state.is(Blocks.BEDROCK)
                && !state.is(Blocks.COMMAND_BLOCK)
                && !state.is(Blocks.CHAIN_COMMAND_BLOCK)
                && !state.is(Blocks.REPEATING_COMMAND_BLOCK)
                && !state.is(Blocks.BARRIER)
                && !state.is(Blocks.END_PORTAL)
                && !state.is(Blocks.END_PORTAL_FRAME)
                && !state.is(Blocks.NETHER_PORTAL)
                && !state.is(Blocks.END_GATEWAY)
                && !state.is(Blocks.SPAWNER)
                && !state.is(Blocks.REINFORCED_DEEPSLATE);
    }

    private BlockRewindManager() {}
}

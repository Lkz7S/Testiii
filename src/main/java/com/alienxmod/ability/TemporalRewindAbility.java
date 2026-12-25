package com.alienxmod.ability;

import com.alienxmod.data.BlockRewindManager;
import com.alienxmod.entity.TemporalPulseEntity;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public final class TemporalRewindAbility {
    private static final int RADIUS = 8;

    public static boolean execute(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int restored = BlockRewindManager.rewindAround(level, player.blockPosition(), RADIUS);

        TemporalPulseEntity pulse = ModEntities.TEMPORAL_PULSE.get().create(level);
        if (pulse != null) {
            pulse.moveTo(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
            level.addFreshEntity(pulse);
        }

        player.heal(12.0F);
        level.sendParticles(ModParticles.GREEN_RING.get(), player.getX(), player.getY() + 1.0, player.getZ(), 5, 0.6, 0.4, 0.6, 0.04);
        level.sendParticles(ModParticles.CLOCK_SHARD.get(), player.getX(), player.getY() + 1.1, player.getZ(), 14, 1.4, 0.6, 1.4, 0.05);
        level.playSound(null, player.blockPosition(), ModSounds.REWIND_CAST.get(), SoundSource.PLAYERS, 0.9F, 1.15F);

        if (restored > 0) {
            player.displayClientMessage(Component.literal("Tempo reconstruido: " + restored + " blocos restaurados."), true);
        } else {
            player.displayClientMessage(Component.literal("Vitalidade restaurada (+6 coracoes)."), true);
        }
        return true;
    }

    private TemporalRewindAbility() {}
}

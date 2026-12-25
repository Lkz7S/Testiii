package com.alienxmod.ability;

import com.alienxmod.data.BlockRewindManager;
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

        // Cura 6 coracoes mesmo se nao houver blocos quebrados recentes
        player.heal(12.0F);
        level.sendParticles(ModParticles.VOID_RING.get(), player.getX(), player.getY() + 1.0, player.getZ(), 10, 1.5, 0.5, 1.5, 0.05);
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

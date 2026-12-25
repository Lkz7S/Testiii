package com.alienxmod.ability;

import com.alienxmod.config.AlienXConfig;
import com.alienxmod.data.AlienXData;
import com.alienxmod.data.AlienXState;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.registry.ModAttachments;
import com.alienxmod.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public final class AbilityManager {
    private static final long MIN_PACKET_INTERVAL_TICKS = 4L;

    public static void tryTriggerAbility(ServerPlayer player, AbilityType type) {
        if (type == null || !player.isAlive()) {
            return;
        }
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        long now = player.serverLevel().getGameTime();
        if (now - data.getLastAbilityPacketTick() < MIN_PACKET_INTERVAL_TICKS) {
            return;
        }
        data.setLastAbilityPacketTick(now);

        if (!data.hasControl()) {
            return;
        }

        // Telecinese pode ser re-pressionada para arremessar enquanto segura um alvo
        if (type == AbilityType.TELEKINESIS && TelekinesisAbility.isHolding(player.getUUID())) {
            TelekinesisAbility.toggleOrCast(player);
            data.setCooldown(type, type.getCooldownTicks());
            ModNetwork.syncToTrackingAndSelf(player, data);
            return;
        }

        if (data.getCooldown(type) > 0) {
            return;
        }

        boolean fired = switch (type) {
            case VORTEX -> GalacticVortexAbility.execute(player);
            case TELEKINESIS -> TelekinesisAbility.toggleOrCast(player);
            case REWIND -> TemporalRewindAbility.execute(player);
            case DUPLICATION -> CosmicDuplicationAbility.execute(player);
            case RIFT -> DimensionalRiftAbility.execute(player);
        };

        if (fired) {
            if (type == AbilityType.TELEKINESIS && TelekinesisAbility.isHolding(player.getUUID())) {
                // Cooldown cheio inicia ao soltar/arremessar; aplica micro-cooldown de segurança
                data.setCooldown(type, 10);
            } else {
                data.setCooldown(type, type.getCooldownTicks());
            }
            ModNetwork.syncToTrackingAndSelf(player, data);
        }
    }

    public static void startTransformation(ServerPlayer player, boolean forceUnlock) {
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        if (data.getState() == AlienXState.CONTROL_GRANTED) {
            revertTransformation(player, true);
            return;
        }
        if (data.getState() == AlienXState.DEBATING) {
            ModNetwork.openDebateScreen(player, data);
            return;
        }
        if (!forceUnlock && data.getTransformCooldownTicks() > 0) {
            int sec = Math.max(1, data.getTransformCooldownTicks() / 20);
            player.displayClientMessage(Component.literal("Núcleo Celestial recarregando: " + sec + "s"), true);
            return;
        }

        if (forceUnlock || data.isConsensusUnlocked()) {
            grantControl(player, data);
        } else {
            data.resetDebate();
            data.setState(AlienXState.DEBATING);
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.hurtMarked = true;
            player.serverLevel().playSound(null, player.blockPosition(), ModSounds.TRANSFORM_START.get(), SoundSource.PLAYERS, 0.9F, 0.65F);
            ModNetwork.syncToTrackingAndSelf(player, data);
            ModNetwork.openDebateScreen(player, data);
        }
    }

    public static void handleDebateVote(ServerPlayer player, int optionIndex) {
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        if (data.getState() != AlienXState.DEBATING) {
            return;
        }

        // -1: Intervenção de emergência (destransformar)
        if (optionIndex < 0) {
            revertTransformation(player, false);
            data.setTransformCooldownTicks(5 * 20);
            ModNetwork.syncToTrackingAndSelf(player, data);
            return;
        }

        // 0: Favorece Serena | 1: Equilibrado (racional) | 2: Favorece Bellicus
        switch (optionIndex) {
            case 0 -> {
                data.setSerenaTrust(data.getSerenaTrust() + 30);
                data.setBellicusTrust(data.getBellicusTrust() + 10);
            }
            case 1 -> {
                data.setSerenaTrust(data.getSerenaTrust() + 24);
                data.setBellicusTrust(data.getBellicusTrust() + 24);
            }
            case 2 -> {
                data.setSerenaTrust(data.getSerenaTrust() + 10);
                data.setBellicusTrust(data.getBellicusTrust() + 30);
            }
            default -> {
                return;
            }
        }

        data.setDebateRound(data.getDebateRound() + 1);
        if (data.getDebateRound() >= 3 || (data.getSerenaTrust() >= 100 && data.getBellicusTrust() >= 100)) {
            if (data.getSerenaTrust() >= 65 && data.getBellicusTrust() >= 65) {
                grantControl(player, data);
            } else {
                // Recomeça com leve bônus para não frustrar o jogador
                data.setDebateRound(0);
                data.setSerenaTrust(Math.max(45, data.getSerenaTrust()));
                data.setBellicusTrust(Math.max(45, data.getBellicusTrust()));
                player.displayClientMessage(Component.literal("Consenso negado! Tente equilibrar compaixão e firmeza."), true);
                ModNetwork.syncToTrackingAndSelf(player, data);
                ModNetwork.openDebateScreen(player, data);
            }
        } else {
            ModNetwork.syncToTrackingAndSelf(player, data);
            ModNetwork.openDebateScreen(player, data);
        }
    }

    public static void grantControl(ServerPlayer player, AlienXData data) {
        data.setState(AlienXState.CONTROL_GRANTED);
        data.setConsensusUnlocked(true);
        data.setUnlockTicksRemaining(AlienXConfig.CONSENSUS_UNLOCK_MINUTES.get() * 60 * 20);
        data.setTransformTicksRemaining(AlienXConfig.TRANSFORM_DURATION_SECONDS.get() * 20);
        data.setTransformCooldownTicks(0);

        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            data.setGrantedFlight(true);
        }

        player.serverLevel().playSound(null, player.blockPosition(), ModSounds.CONSENSUS_GRANTED.get(), SoundSource.PLAYERS, 1.0F, 0.85F);
        player.displayClientMessage(Component.literal("Serena e Bellicus aprovaram. Controle pleno concedido!"), true);
        ModNetwork.syncToTrackingAndSelf(player, data);
    }

    public static void revertTransformation(ServerPlayer player, boolean applyCooldown) {
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        if (data.getState() == AlienXState.NONE) {
            return;
        }
        data.setState(AlienXState.NONE);
        data.setTransformTicksRemaining(0);
        if (applyCooldown) {
            data.setTransformCooldownTicks(AlienXConfig.TRANSFORM_COOLDOWN_SECONDS.get() * 20);
        }
        if (data.isGrantedFlight() && !player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            data.setGrantedFlight(false);
        }
        TelekinesisAbility.release(player.getUUID());
        player.serverLevel().playSound(null, player.blockPosition(), ModSounds.TRANSFORM_END.get(), SoundSource.PLAYERS, 0.85F, 0.8F);
        ModNetwork.syncToTrackingAndSelf(player, data);
    }

    private AbilityManager() {}
}

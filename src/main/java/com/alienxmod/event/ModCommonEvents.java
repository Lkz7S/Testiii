package com.alienxmod.event;

import com.alienxmod.ability.AbilityManager;
import com.alienxmod.ability.CosmicDuplicationAbility;
import com.alienxmod.ability.TelekinesisAbility;
import com.alienxmod.command.AlienXCommand;
import com.alienxmod.data.AlienXData;
import com.alienxmod.data.AlienXState;
import com.alienxmod.data.BlockRewindManager;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.registry.ModAttachments;
import com.alienxmod.registry.ModDamageTypes;
import com.alienxmod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ModCommonEvents {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AlienXCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        boolean changed = data.tickServer();

        if (data.getState() == AlienXState.DEBATING) {
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.fallDistance = 0.0F;
            if (player.tickCount % 8 == 0) {
                player.serverLevel().sendParticles(
                        ModParticles.STAR_MOTE.get(),
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        4, 0.5, 0.7, 0.5, 0.02
                );
            }
        } else if (data.getState() == AlienXState.CONTROL_GRANTED) {
            player.fallDistance = 0.0F;
            player.setAirSupply(player.getMaxAirSupply());
            TelekinesisAbility.tickPlayer(player);
            if (data.getTransformTicksRemaining() <= 0) {
                AbilityManager.revertTransformation(player, true);
                return;
            }
        }

        if (changed) {
            ModNetwork.syncToTrackingAndSelf(player, data);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        if (data.getState() == AlienXState.NONE) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL) || event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
        }

        if (data.getState() == AlienXState.DEBATING) {
            event.setAmount(event.getAmount() * 0.1F);
            return;
        }

        // Controle Pleno: imune a queda, fogo e afogamento
        if (event.getSource().is(DamageTypeTags.IS_FALL)
                || event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getSource().is(DamageTypeTags.IS_DROWNING)) {
            event.setCanceled(true);
            return;
        }

        // Dano cosmico ignora metade da reducao
        float multiplier = event.getSource().is(ModDamageTypes.COSMIC_DAMAGE) ? 0.625F : 0.25F;
        event.setAmount(event.getAmount() * multiplier);
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            BlockRewindManager.recordBreak(serverLevel, event.getPos(), event.getState());
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            for (BlockPos pos : event.getAffectedBlocks()) {
                BlockRewindManager.recordBreak(serverLevel, pos, serverLevel.getBlockState(pos));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
            ModNetwork.syncToTrackingAndSelf(player, data);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
            ModNetwork.syncToTrackingAndSelf(player, data);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer target) {
            AlienXData data = target.getData(ModAttachments.ALIEN_X_DATA.get());
            ModNetwork.syncToObserver(observer, target, data);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TelekinesisAbility.release(event.getEntity().getUUID());
        CosmicDuplicationAbility.clearPlayer(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        BlockRewindManager.clearAll();
    }

    private ModCommonEvents() {}
}

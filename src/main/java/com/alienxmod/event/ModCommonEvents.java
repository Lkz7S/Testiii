package com.alienxmod.event;

import com.alienxmod.ability.AbilityManager;
import com.alienxmod.ability.CosmicDuplicationAbility;
import com.alienxmod.ability.TelekinesisAbility;
import com.alienxmod.command.AlienXCommand;
import com.alienxmod.config.AlienXConfig;
import com.alienxmod.data.AlienXData;
import com.alienxmod.data.AlienXState;
import com.alienxmod.data.BlockRewindManager;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.registry.ModAttachments;
import com.alienxmod.registry.ModDamageTypes;
import com.alienxmod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

public final class ModCommonEvents {
    private static boolean isImmortalAlienX(ServerPlayer player) {
        if (!AlienXConfig.ABSOLUTE_IMMORTALITY.get()) {
            return false;
        }
        AlienXData data = player.getData(ModAttachments.ALIEN_X_DATA.get());
        return data.isTransformed();
    }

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

        boolean configImmortal = AlienXConfig.ABSOLUTE_IMMORTALITY.get();
        if (data.isImmortal() != configImmortal) {
            data.setImmortal(configImmortal);
            changed = true;
        }

        if (data.isTransformed() && configImmortal) {
            if (player.getHealth() < player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
            if (player.isOnFire()) {
                player.clearFire();
            }
            player.setAirSupply(player.getMaxAirSupply());
            if (player.getFoodData().getFoodLevel() < 20) {
                player.getFoodData().setFoodLevel(20);
            }
            // Limpa quaisquer efeitos negativos aplicados por fontes externas
            if (player.tickCount % 5 == 0) {
                List<Holder<MobEffect>> bad = null;
                for (MobEffectInstance inst : player.getActiveEffects()) {
                    if (!inst.getEffect().value().isBeneficial()) {
                        if (bad == null) {
                            bad = new ArrayList<>();
                        }
                        bad.add(inst.getEffect());
                    }
                }
                if (bad != null) {
                    for (Holder<MobEffect> eff : bad) {
                        player.removeEffect(eff);
                    }
                }
            }
            // Resgate automatico contra o Void
            ServerLevel level = player.serverLevel();
            if (player.getY() < level.getMinBuildHeight() - 16) {
                double safeY = Math.max(80.0, level.getMinBuildHeight() + 144.0);
                player.teleportTo(level, player.getX(), safeY, player.getZ(), player.getYRot(), player.getXRot());
                player.setDeltaMovement(0.0, 0.2, 0.0);
                player.hurtMarked = true;
                player.fallDistance = 0.0F;
                level.sendParticles(ModParticles.GREEN_RING.get(), player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.4, 0.2, 0.4, 0.04);
            }
        }

        if (data.getState() == AlienXState.DEBATING) {
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.fallDistance = 0.0F;
            if (player.tickCount % 8 == 0) {
                player.serverLevel().sendParticles(
                        ModParticles.STAR_SPARK.get(),
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        4, 0.5, 0.7, 0.5, 0.02
                );
            }
        } else if (data.getState() == AlienXState.CONTROL_GRANTED) {
            player.fallDistance = 0.0F;
            player.setAirSupply(player.getMaxAirSupply());
            TelekinesisAbility.tickPlayer(player);
            if (player.getAbilities().flying && player.tickCount % 4 == 0) {
                player.serverLevel().sendParticles(
                        ModParticles.STAR_SPARK.get(),
                        player.getX(), player.getY() + 0.4, player.getZ(),
                        2, 0.3, 0.15, 0.3, 0.015
                );
            }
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
    public static void onEntityInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isImmortalAlienX(player)) {
            event.setInvulnerable(true);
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
        if (AlienXConfig.ABSOLUTE_IMMORTALITY.get()) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL) || event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
        }
        if (data.getState() == AlienXState.DEBATING) {
            event.setAmount(event.getAmount() * 0.1F);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_FALL)
                || event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getSource().is(DamageTypeTags.IS_DROWNING)) {
            event.setCanceled(true);
            return;
        }
        float multiplier = event.getSource().is(ModDamageTypes.COSMIC_DAMAGE) ? 0.625F : 0.25F;
        event.setAmount(event.getAmount() * multiplier);
    }

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player && isImmortalAlienX(player)) {
            event.setNewDamage(0.0F);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isImmortalAlienX(player)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
            player.clearFire();
        }
    }

    @SubscribeEvent
    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof ServerPlayer player && isImmortalAlienX(player)) {
            MobEffectInstance inst = event.getEffectInstance();
            if (inst != null && !inst.getEffect().value().isBeneficial()) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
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

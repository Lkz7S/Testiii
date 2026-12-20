package com.arcanevortex;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.ArrayList;

public class ModEvents {
    public static boolean fullSet(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.VAN_SH_HELMET.get())
            && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.VAN_SH_CHESTPLATE.get())
            && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.VAN_SH_LEGGINGS.get())
            && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.VAN_SH_BOOTS.get());
    }

    /** Conjunto Van Sh completo: imune a todo dano, inclusive /kill e void. */
    @SubscribeEvent public static void onDamage(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof Player p && fullSet(p)) e.setCanceled(true);
    }

    @SubscribeEvent public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof Player p && fullSet(p)) { e.setCanceled(true); p.setHealth(p.getMaxHealth()); }
    }

    @SubscribeEvent public static void onPlayerTick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide || !fullSet(p)) return;
        for (MobEffectInstance i : new ArrayList<>(p.getActiveEffects()))
            if (i.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) p.removeEffect(i.getEffect());
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.clearFire();
        p.setAirSupply(p.getMaxAirSupply());
        if (p.getY() < p.level().getMinBuildHeight() - 10 && p instanceof ServerPlayer sp) { sp.teleportTo(sp.getX(), sp.level().getMaxBuildHeight(), sp.getZ()); sp.fallDistance = 0; }
    }

    /** Picareta Van Sh: quebra em area (1/3/5/7/9). */
    @SubscribeEvent public static void onBreak(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        ItemStack s = p.getMainHandItem();
        if (s.getItem() instanceof VanShPickaxe && p.level() instanceof ServerLevel lvl) VanShPickaxe.breakArea(lvl, e.getPos(), p, s);
    }

    @SubscribeEvent public static void onServerTick(ServerTickEvent.Post e) { BlackHole.tickAll(); }

    /** Flechas do Van Sh Bow: matam ao acertar; modos raio e explosao. */
    @SubscribeEvent public static void onImpact(ProjectileImpactEvent e) {
        Projectile proj = e.getProjectile();
        Level level = proj.level();
        if (level.isClientSide || !proj.getTags().contains("av_kill")) return;
        HitResult r = e.getRayTraceResult();
        if (r instanceof EntityHitResult ehr) Util.kill(ehr.getEntity(), proj.getOwner());
        if (proj.getTags().contains("av_lightning")) Util.bolt(level, r.getLocation());
        if (proj.getTags().contains("av_explosion")) level.explode(proj.getOwner(), r.getLocation().x, r.getLocation().y, r.getLocation().z, 6f, Level.ExplosionInteraction.NONE);
    }
}

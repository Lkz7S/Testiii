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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
        if (e.getEntity() instanceof Player p) {
            if (fullSet(p)) { e.setCanceled(true); return; }
            // defesa estilo 1.8: segurando o botao direito com a espada, leva metade do dano
            if (p.isUsingItem() && (p.getUseItem().getItem() instanceof VanShSword || p.getUseItem().getItem() instanceof BlackMeteorSword))
                e.setAmount(e.getAmount() * 0.5f);
        }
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

    @SubscribeEvent public static void onServerTick(ServerTickEvent.Post e) { BlackHole.tickAll(); Zones.tickAll(); }

    private static void rain(ServerLevel level, Vec3 at, LivingEntity owner, int count, double dmg) {
        for (int i = 0; i < count; i++) {
            AbstractArrow a = ((ArrowItem) Items.ARROW).createArrow(level, new ItemStack(Items.ARROW), owner, null);
            a.setPos(at.x + (level.random.nextDouble() - 0.5) * 14, at.y + 22 + level.random.nextDouble() * 8, at.z + (level.random.nextDouble() - 0.5) * 14);
            a.shoot(0, -1, 0, 2.5f, 3f);
            a.setBaseDamage(dmg);
            a.setCritArrow(true);
            a.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(a);
        }
    }
    private static void aoe(ServerLevel l, Vec3 at, double r, float dmg, Entity owner) {
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r), z -> z != owner && z.isAlive())) {
            x.invulnerableTime = 0;
            x.hurt(l.damageSources().genericKill(), dmg);
        }
    }

    /** Poderes dos arcos, aplicados quando a flecha marcada acerta algo. */
    @SubscribeEvent public static void onImpact(ProjectileImpactEvent e) {
        Projectile proj = e.getProjectile();
        if (!(proj.level() instanceof ServerLevel sl) || proj.getTags().isEmpty()) return;
        var tags = proj.getTags();
        HitResult r = e.getRayTraceResult();
        Vec3 at = r.getLocation();
        Entity owner = proj.getOwner();
        LivingEntity lo = owner instanceof LivingEntity l ? l : null;

        if (tags.contains("av_kill")) {                                   // Van Sh Bow
            if (r instanceof EntityHitResult ehr) Util.kill(ehr.getEntity(), owner);
            if (tags.contains("av_lightning")) Util.bolt(sl, at);
            if (tags.contains("av_explosion")) sl.explode(owner, at.x, at.y, at.z, 6f, Level.ExplosionInteraction.NONE);
            return;
        }
        boolean used = true;
        if (tags.contains("av_nebula") && lo != null) { sl.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 1, at.z, 60, 1, 1, 1, 0.3); rain(sl, at, lo, 20 + sl.random.nextInt(21), 600); }
        else if (tags.contains("av_nebula_big")) Zones.add(sl, at, 23, 100, 5, 1500f, owner);
        else if (tags.contains("av_octa")) aoe(sl, at, 4, 6000f, owner);
        else if (tags.contains("av_hyper")) aoe(sl, at, 16, 18000f, owner);
        else if (tags.contains("av_annih")) { if (r instanceof EntityHitResult ehr && ehr.getEntity() != owner) { ehr.getEntity().invulnerableTime = 0; ehr.getEntity().hurt(sl.damageSources().genericKill(), 1200f); } }
        else if (tags.contains("av_annih_big")) Zones.add(sl, at, 5, 100, 4, 1200f, owner);
        else used = false;
        if (used) proj.discard();
    }
}

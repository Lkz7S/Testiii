package com.arcanevortex;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class Util {
    /** Mata de forma garantida (ignora invulnerabilidade, armadura e vida). */
    public static void kill(Entity e, Entity attacker) {
        if (e == null || e == attacker || !(e instanceof LivingEntity le) || !le.isAlive()) return;
        DamageSource ds = le.damageSources().genericKill();
        le.invulnerableTime = 0;
        le.hurt(ds, Float.MAX_VALUE);
        if (le.isAlive()) { le.setHealth(0f); le.die(ds); }
        if (le.isAlive() && !(le instanceof Player)) le.discard();
    }
    public static int killAround(Player p, double radius) {
        int n = 0;
        AABB box = p.getBoundingBox().inflate(radius);
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, box, x -> x != p && !(x instanceof Player))) { kill(e, p); n++; }
        return n;
    }
    public static Entity target(Player p, double range) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f), end = eye.add(look.scale(range));
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1);
        EntityHitResult r = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, box, e -> !e.isSpectator() && e.isPickable() && e != p);
        return r == null ? null : r.getEntity();
    }
    public static void bolt(Level lvl, Vec3 pos) {
        if (lvl.isClientSide) return;
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(lvl);
        if (b != null) { b.moveTo(pos); b.setVisualOnly(true); lvl.addFreshEntity(b); }
    }
    public static int getInt(ItemStack s, String k) { return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(k); }
    public static void setInt(ItemStack s, String k, int v) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt(k, v)); }
}

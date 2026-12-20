package com.arcanevortex;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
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
    public static int hsvRgb(float h, float sat, float v) {
        h = (h - (float) Math.floor(h)) * 6f; int i = (int) h; float f = h - i;
        float p = v * (1 - sat), q = v * (1 - sat * f), t = v * (1 - sat * (1 - f)), r, g, b;
        switch (i % 6) { case 0 -> { r = v; g = t; b = p; } case 1 -> { r = q; g = v; b = p; } case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; } case 4 -> { r = t; g = p; b = v; } default -> { r = v; g = p; b = q; } }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
    public static int randomBoltColor() { return hsvRgb((float) Math.random(), 0.85f, 1f); }

    /** Raio colorido feito de particulas (o raio de vanilla nao muda de cor). stars = estrelinhas ("singularidades") ao longo dele. */
    public static void coloredBolt(ServerLevel l, Vec3 target, int rgb, boolean stars) {
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), 1.8f);
        var rnd = l.random;
        Vec3 p = new Vec3(target.x + (rnd.nextDouble() - 0.5) * 3, target.y + 28, target.z + (rnd.nextDouble() - 0.5) * 3);
        int segs = 22;
        for (int i = 1; i <= segs; i++) {
            double t = i / (double) segs, j = (i == segs) ? 0 : 2.4;
            Vec3 q = new Vec3(p.x + (target.x - p.x) * t + (rnd.nextDouble() - 0.5) * j, p.y + (target.y - p.y) * t, p.z + (target.z - p.z) * t + (rnd.nextDouble() - 0.5) * j);
            for (int k = 0; k < 4; k++) { double f = k / 4.0; l.sendParticles(dust, p.x + (q.x - p.x) * f, p.y + (q.y - p.y) * f, p.z + (q.z - p.z) * f, 1, 0, 0, 0, 0); }
            if (stars && i % 3 == 0) l.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 2, 0.15, 0.15, 0.15, 0.02);
            p = q;
        }
        l.sendParticles(dust, target.x, target.y + 0.5, target.z, 25, 0.5, 0.6, 0.5, 0.0);
        l.playSound(null, target.x, target.y, target.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.2f, 1.3f);
    }
    /** Shift + botao direito da Van Sh: varios raios roxo-rosados com estrelas. */
    public static void purpleStorm(ServerLevel l, Player p, List<Vec3> spots) {
        var rnd = l.random;
        List<Vec3> pts = new ArrayList<>(spots.subList(0, Math.min(8, spots.size())));
        for (int i = 0; i < 12; i++) pts.add(new Vec3(p.getX() + (rnd.nextDouble() - 0.5) * 50, p.getY(), p.getZ() + (rnd.nextDouble() - 0.5) * 50));
        for (Vec3 v : pts) coloredBolt(l, v, hsvRgb(0.74f + rnd.nextFloat() * 0.18f, 0.7f, 1f), true);
    }
    /** Mata sem animacao de morte: o mob some na hora, mas o XP e os drops saem normalmente (Radiant Sun). */
    public static void killSilent(Entity e, Entity attacker) {
        if (!(e instanceof LivingEntity le) || e == attacker || e instanceof Player || !le.isAlive()) return;
        DamageSource ds = attacker instanceof Player p ? p.damageSources().playerAttack(p) : le.damageSources().genericKill();
        le.invulnerableTime = 0;
        le.hurt(ds, Float.MAX_VALUE);
        if (le.isAlive()) { le.setHealth(0f); le.die(ds); }
        le.discard();
    }
    public static List<Vec3> killAroundList(Player p, double radius, boolean silent) {
        List<Vec3> out = new ArrayList<>();
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius), x -> x != p && !(x instanceof Player))) {
            out.add(e.position());
            if (silent) killSilent(e, p); else kill(e, p);
        }
        return out;
    }
    public static int getInt(ItemStack s, String k) { return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(k); }
    public static void setInt(ItemStack s, String k, int v) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt(k, v)); }
}

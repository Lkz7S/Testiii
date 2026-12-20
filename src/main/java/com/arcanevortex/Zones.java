package com.arcanevortex;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Zona que causa dano verdadeiro periodico (flechas cheias do Nebula Bow e do Annihilation). */
public class Zones {
    private static final List<Zones> ALL = new ArrayList<>();
    private final ServerLevel level; private final Vec3 c; private final double radius;
    private final int total, interval; private final float dmg; private final Entity owner; private int ticks;

    private Zones(ServerLevel l, Vec3 c, double r, int ticks, int interval, float dmg, Entity owner) {
        level = l; this.c = c; radius = r; total = ticks; this.ticks = ticks; this.interval = interval; this.dmg = dmg; this.owner = owner;
    }
    public static void add(ServerLevel l, Vec3 c, double r, int ticks, int interval, float dmg, Entity owner) { ALL.add(new Zones(l, c, r, ticks, interval, dmg, owner)); }
    public static void tickAll() { ALL.removeIf(z -> !z.tick()); }

    private boolean tick() {
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 1, c.z, 14, radius * 0.25, 0.7, radius * 0.25, 0.02);
        if ((total - ticks) % interval == 0)
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius), x -> x != owner && x.isAlive())) {
                e.invulnerableTime = 0;
                e.hurt(level.damageSources().genericKill(), dmg);
            }
        return --ticks > 0;
    }
}

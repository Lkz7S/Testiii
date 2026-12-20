package com.arcanevortex;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

public class BlackHole {
    private static final List<BlackHole> ALL = new ArrayList<>();
    private final ServerLevel level; private final Vec3 c; private final LivingEntity owner; private int ticks = 100;

    private BlackHole(ServerLevel l, Vec3 c, LivingEntity o) { level = l; this.c = c; owner = o; }
    public static void spawn(LivingEntity owner, Vec3 pos) { if (owner.level() instanceof ServerLevel l) ALL.add(new BlackHole(l, pos.add(0, 1, 0), owner)); }

    public static void tickAll() { ALL.removeIf(h -> !h.tick()); }

    private boolean tick() {
        level.sendParticles(ParticleTypes.PORTAL, c.x, c.y, c.z, 30, 1.2, 1.2, 1.2, 0.2);
        level.sendParticles(ParticleTypes.SMOKE, c.x, c.y, c.z, 10, 0.5, 0.5, 0.5, 0.05);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(10), x -> x != owner)) {
            e.setDeltaMovement(c.subtract(e.position()).normalize().scale(0.4));
            e.hurtMarked = true;
            if (ticks % 10 == 0) { e.invulnerableTime = 0; e.hurt(level.damageSources().genericKill(), 20f); }
        }
        return --ticks > 0;
    }
}

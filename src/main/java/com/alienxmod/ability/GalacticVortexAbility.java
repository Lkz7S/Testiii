package com.alienxmod.ability;

import com.alienxmod.entity.GravityVortexEntity;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class GalacticVortexAbility {
    private static final double MAX_RANGE = 20.0;

    public static boolean execute(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(MAX_RANGE));

        HitResult hit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player
        ));
        Vec3 target = hit.getType() == HitResult.Type.MISS
                ? eye.add(look.scale(14.0))
                : hit.getLocation().add(0.0, 1.2, 0.0);

        BlockPos pos = BlockPos.containing(target);
        if (!level.isLoaded(pos)) {
            return false;
        }

        GravityVortexEntity vortex = ModEntities.GRAVITY_VORTEX.get().create(level);
        if (vortex == null) {
            return false;
        }
        vortex.setOwner(player);
        vortex.moveTo(target.x, target.y, target.z, 0.0F, 0.0F);
        level.addFreshEntity(vortex);

        level.sendParticles(ModParticles.VOID_RING.get(), target.x, target.y, target.z, 6, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, pos, ModSounds.VORTEX_CAST.get(), SoundSource.PLAYERS, 0.9F, 0.65F);
        return true;
    }

    private GalacticVortexAbility() {}
}

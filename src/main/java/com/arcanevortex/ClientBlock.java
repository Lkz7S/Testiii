package com.arcanevortex;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Pose de defesa da espada em primeira pessoa, estilo 1.8. */
@EventBusSubscriber(modid = ArcaneVortex.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientBlock {
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent e) {
        e.registerItem(new IClientItemExtensions() {
            @Override public boolean applyForgeHandTransform(PoseStack ps, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                if (!(player.isUsingItem() && player.getUseItem() == stack)) return false;
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                ps.translate(side * 0.56f, -0.52f + equipProcess * -0.6f, -0.72f);
                ps.translate(side * -0.15f, 0.1f, 0.0f);
                ps.mulPose(Axis.YP.rotationDegrees(side * 30f));
                ps.mulPose(Axis.XP.rotationDegrees(-80f));
                ps.mulPose(Axis.YP.rotationDegrees(side * 60f));
                return true;
            }
        }, ModItems.VAN_SH.get(), ModItems.VAN_SH_RADIANT_SUN.get(), ModItems.BLACK_METEOR_RAINBOW_TRACE.get());
    }
}

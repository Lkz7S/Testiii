package com.alienxmod.command;

import com.alienxmod.ability.AbilityManager;
import com.alienxmod.data.AlienXData;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.registry.ModAttachments;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class AlienXCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("alienx")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("transform")
                        .executes(ctx -> {
                            AbilityManager.startTransformation(ctx.getSource().getPlayerOrException(), false);
                            return 1;
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    AbilityManager.startTransformation(EntityArgument.getPlayer(ctx, "player"), false);
                                    return 1;
                                })))
                .then(Commands.literal("unlock")
                        .executes(ctx -> {
                            AbilityManager.startTransformation(ctx.getSource().getPlayerOrException(), true);
                            return 1;
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    AbilityManager.startTransformation(EntityArgument.getPlayer(ctx, "player"), true);
                                    return 1;
                                })))
                .then(Commands.literal("revert")
                        .executes(ctx -> {
                            AbilityManager.revertTransformation(ctx.getSource().getPlayerOrException(), false);
                            return 1;
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    AbilityManager.revertTransformation(EntityArgument.getPlayer(ctx, "player"), false);
                                    return 1;
                                })))
                .then(Commands.literal("reset")
                        .executes(ctx -> resetPlayer(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> resetPlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("status")
                        .executes(ctx -> statusPlayer(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> statusPlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
        );
    }

    private static int resetPlayer(CommandSourceStack source, ServerPlayer target) {
        AlienXData data = target.getData(ModAttachments.ALIEN_X_DATA.get());
        AbilityManager.revertTransformation(target, false);
        data.resetAll();
        ModNetwork.syncToTrackingAndSelf(target, data);
        source.sendSuccess(() -> Component.literal("Estado Alien X resetado para " + target.getName().getString()), true);
        return 1;
    }

    private static int statusPlayer(CommandSourceStack source, ServerPlayer target) {
        AlienXData d = target.getData(ModAttachments.ALIEN_X_DATA.get());
        source.sendSuccess(() -> Component.literal(
                target.getName().getString()
                        + " | Estado=" + d.getState()
                        + " | TempoRestante=" + (d.getTransformTicksRemaining() / 20) + "s"
                        + " | CD=" + (d.getTransformCooldownTicks() / 20) + "s"
                        + " | Desbloqueado=" + d.isConsensusUnlocked()
        ), false);
        return 1;
    }

    private AlienXCommand() {}
}

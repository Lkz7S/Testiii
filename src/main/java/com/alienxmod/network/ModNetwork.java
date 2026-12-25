package com.alienxmod.network;

import com.alienxmod.ability.AbilityManager;
import com.alienxmod.ability.AbilityType;
import com.alienxmod.config.AlienXConfig;
import com.alienxmod.data.AlienXData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.function.Consumer;

public final class ModNetwork {
    private static Consumer<SyncAlienXDataPayload> clientSyncHandler = p -> {};
    private static Consumer<OpenDebateScreenPayload> clientDebateHandler = p -> {};

    public static void setClientHandlers(
            Consumer<SyncAlienXDataPayload> syncHandler,
            Consumer<OpenDebateScreenPayload> debateHandler
    ) {
        clientSyncHandler = syncHandler;
        clientDebateHandler = debateHandler;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(
                SyncAlienXDataPayload.TYPE,
                SyncAlienXDataPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> clientSyncHandler.accept(payload))
        );

        registrar.playToClient(
                OpenDebateScreenPayload.TYPE,
                OpenDebateScreenPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> clientDebateHandler.accept(payload))
        );

        registrar.playToServer(
                TriggerAbilityPayload.TYPE,
                TriggerAbilityPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        AbilityManager.tryTriggerAbility(player, AbilityType.byOrdinal(payload.abilityOrdinal()));
                    }
                })
        );

        registrar.playToServer(
                DebateVotePayload.TYPE,
                DebateVotePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        AbilityManager.handleDebateVote(player, payload.optionIndex());
                    }
                })
        );

        registrar.playToServer(
                RevertTransformPayload.TYPE,
                RevertTransformPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        AbilityManager.revertTransformation(player, true);
                    }
                })
        );
    }

    public static void syncToTrackingAndSelf(ServerPlayer player, AlienXData data) {
        data.setImmortal(AlienXConfig.ABSOLUTE_IMMORTALITY.get());
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player, new SyncAlienXDataPayload(player.getUUID(), data.copy())
        );
    }

    public static void syncToObserver(ServerPlayer observer, ServerPlayer target, AlienXData data) {
        data.setImmortal(AlienXConfig.ABSOLUTE_IMMORTALITY.get());
        PacketDistributor.sendToPlayer(observer, new SyncAlienXDataPayload(target.getUUID(), data.copy()));
    }

    public static void openDebateScreen(ServerPlayer player, AlienXData data) {
        PacketDistributor.sendToPlayer(
                player,
                new OpenDebateScreenPayload(data.getDebateRound(), data.getSerenaTrust(), data.getBellicusTrust())
        );
    }

    private ModNetwork() {}
}

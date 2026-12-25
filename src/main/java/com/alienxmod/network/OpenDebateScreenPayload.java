package com.alienxmod.network;

import com.alienxmod.AlienXMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenDebateScreenPayload(int round, int serenaTrust, int bellicusTrust) implements CustomPacketPayload {
    public static final Type<OpenDebateScreenPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "open_debate_screen")
    );

    public static final StreamCodec<ByteBuf, OpenDebateScreenPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenDebateScreenPayload::round,
            ByteBufCodecs.VAR_INT, OpenDebateScreenPayload::serenaTrust,
            ByteBufCodecs.VAR_INT, OpenDebateScreenPayload::bellicusTrust,
            OpenDebateScreenPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.alienxmod.network;

import com.alienxmod.AlienXMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DebateVotePayload(int optionIndex) implements CustomPacketPayload {
    public static final Type<DebateVotePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "debate_vote")
    );

    public static final StreamCodec<ByteBuf, DebateVotePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DebateVotePayload::optionIndex,
            DebateVotePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.alienxmod.network;

import com.alienxmod.AlienXMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public enum RevertTransformPayload implements CustomPacketPayload {
    INSTANCE;

    public static final Type<RevertTransformPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "revert_transform")
    );

    public static final StreamCodec<ByteBuf, RevertTransformPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

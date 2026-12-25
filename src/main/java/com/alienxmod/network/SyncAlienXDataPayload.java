package com.alienxmod.network;

import com.alienxmod.AlienXMod;
import com.alienxmod.data.AlienXData;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SyncAlienXDataPayload(UUID playerUuid, AlienXData data) implements CustomPacketPayload {
    public static final Type<SyncAlienXDataPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "sync_alien_x_data")
    );

    public static final StreamCodec<ByteBuf, SyncAlienXDataPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SyncAlienXDataPayload::playerUuid,
            AlienXData.STREAM_CODEC, SyncAlienXDataPayload::data,
            SyncAlienXDataPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.alienxmod.network;

import com.alienxmod.AlienXMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TriggerAbilityPayload(int abilityOrdinal) implements CustomPacketPayload {
    public static final Type<TriggerAbilityPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "trigger_ability")
    );

    public static final StreamCodec<ByteBuf, TriggerAbilityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TriggerAbilityPayload::abilityOrdinal,
            TriggerAbilityPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

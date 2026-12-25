package com.alienxmod.data;

import com.mojang.serialization.Codec;

public enum AlienXState {
    NONE,
    DEBATING,
    CONTROL_GRANTED;

    public static final Codec<AlienXState> CODEC =
            Codec.INT.xmap(AlienXState::byOrdinal, Enum::ordinal);

    public static AlienXState byOrdinal(int ord) {
        AlienXState[] vals = values();
        if (ord < 0 || ord >= vals.length) {
            return NONE;
        }
        return vals[ord];
    }
}

package com.alienxmod.data;

import com.alienxmod.ability.AbilityType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class AlienXData {
    public static final Codec<AlienXData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            AlienXState.CODEC.optionalFieldOf("state", AlienXState.NONE).forGetter(d -> d.state),
            Codec.INT.optionalFieldOf("transformTicksRemaining", 0).forGetter(d -> d.transformTicksRemaining),
            Codec.INT.optionalFieldOf("transformCooldownTicks", 0).forGetter(d -> d.transformCooldownTicks),
            Codec.INT.optionalFieldOf("debateRound", 0).forGetter(d -> d.debateRound),
            Codec.INT.optionalFieldOf("serenaTrust", 35).forGetter(d -> d.serenaTrust),
            Codec.INT.optionalFieldOf("bellicusTrust", 35).forGetter(d -> d.bellicusTrust),
            Codec.BOOL.optionalFieldOf("consensusUnlocked", false).forGetter(d -> d.consensusUnlocked),
            Codec.INT.optionalFieldOf("unlockTicksRemaining", 0).forGetter(d -> d.unlockTicksRemaining),
            Codec.INT.optionalFieldOf("cdVortex", 0).forGetter(d -> d.cdVortex),
            Codec.INT.optionalFieldOf("cdTelekinesis", 0).forGetter(d -> d.cdTelekinesis),
            Codec.INT.optionalFieldOf("cdRewind", 0).forGetter(d -> d.cdRewind),
            Codec.INT.optionalFieldOf("cdDuplication", 0).forGetter(d -> d.cdDuplication),
            Codec.INT.optionalFieldOf("cdRift", 0).forGetter(d -> d.cdRift),
            Codec.BOOL.optionalFieldOf("grantedFlight", false).forGetter(d -> d.grantedFlight),
            Codec.BOOL.optionalFieldOf("immortal", true).forGetter(d -> d.immortal)
    ).apply(instance, AlienXData::new));

    public static final StreamCodec<ByteBuf, AlienXData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public AlienXData decode(ByteBuf buf) {
            return new AlienXData(
                    AlienXState.byOrdinal(buf.readByte()),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }

        @Override
        public void encode(ByteBuf buf, AlienXData d) {
            buf.writeByte(d.state.ordinal());
            buf.writeInt(d.transformTicksRemaining);
            buf.writeInt(d.transformCooldownTicks);
            buf.writeInt(d.debateRound);
            buf.writeInt(d.serenaTrust);
            buf.writeInt(d.bellicusTrust);
            buf.writeBoolean(d.consensusUnlocked);
            buf.writeInt(d.unlockTicksRemaining);
            buf.writeInt(d.cdVortex);
            buf.writeInt(d.cdTelekinesis);
            buf.writeInt(d.cdRewind);
            buf.writeInt(d.cdDuplication);
            buf.writeInt(d.cdRift);
            buf.writeBoolean(d.grantedFlight);
            buf.writeBoolean(d.immortal);
        }
    };

    private AlienXState state = AlienXState.NONE;
    private int transformTicksRemaining;
    private int transformCooldownTicks;
    private int debateRound;
    private int serenaTrust = 35;
    private int bellicusTrust = 35;
    private boolean consensusUnlocked;
    private int unlockTicksRemaining;
    private int cdVortex;
    private int cdTelekinesis;
    private int cdRewind;
    private int cdDuplication;
    private int cdRift;
    private boolean grantedFlight;
    private boolean immortal = true;
    private long lastAbilityPacketTick = -100L;

    public AlienXData() {}

    public AlienXData(
            AlienXState state,
            int transformTicksRemaining,
            int transformCooldownTicks,
            int debateRound,
            int serenaTrust,
            int bellicusTrust,
            boolean consensusUnlocked,
            int unlockTicksRemaining,
            int cdVortex,
            int cdTelekinesis,
            int cdRewind,
            int cdDuplication,
            int cdRift,
            boolean grantedFlight,
            boolean immortal
    ) {
        this.state = state;
        this.transformTicksRemaining = transformTicksRemaining;
        this.transformCooldownTicks = transformCooldownTicks;
        this.debateRound = debateRound;
        this.serenaTrust = serenaTrust;
        this.bellicusTrust = bellicusTrust;
        this.consensusUnlocked = consensusUnlocked;
        this.unlockTicksRemaining = unlockTicksRemaining;
        this.cdVortex = cdVortex;
        this.cdTelekinesis = cdTelekinesis;
        this.cdRewind = cdRewind;
        this.cdDuplication = cdDuplication;
        this.cdRift = cdRift;
        this.grantedFlight = grantedFlight;
        this.immortal = immortal;
    }

    public AlienXData copy() {
        return new AlienXData(
                state, transformTicksRemaining, transformCooldownTicks,
                debateRound, serenaTrust, bellicusTrust,
                consensusUnlocked, unlockTicksRemaining,
                cdVortex, cdTelekinesis, cdRewind, cdDuplication, cdRift,
                grantedFlight, immortal
        );
    }

    public void copyFrom(AlienXData other) {
        this.state = other.state;
        this.transformTicksRemaining = other.transformTicksRemaining;
        this.transformCooldownTicks = other.transformCooldownTicks;
        this.debateRound = other.debateRound;
        this.serenaTrust = other.serenaTrust;
        this.bellicusTrust = other.bellicusTrust;
        this.consensusUnlocked = other.consensusUnlocked;
        this.unlockTicksRemaining = other.unlockTicksRemaining;
        this.cdVortex = other.cdVortex;
        this.cdTelekinesis = other.cdTelekinesis;
        this.cdRewind = other.cdRewind;
        this.cdDuplication = other.cdDuplication;
        this.cdRift = other.cdRift;
        this.grantedFlight = other.grantedFlight;
        this.immortal = other.immortal;
    }

    public AlienXState getState() { return state; }
    public void setState(AlienXState state) { this.state = state; }

    public boolean isTransformed() { return state != AlienXState.NONE; }
    public boolean hasControl() { return state == AlienXState.CONTROL_GRANTED; }

    public int getTransformTicksRemaining() { return transformTicksRemaining; }
    public void setTransformTicksRemaining(int ticks) { this.transformTicksRemaining = Math.max(0, ticks); }

    public int getTransformCooldownTicks() { return transformCooldownTicks; }
    public void setTransformCooldownTicks(int ticks) { this.transformCooldownTicks = Math.max(0, ticks); }

    public int getDebateRound() { return debateRound; }
    public void setDebateRound(int debateRound) { this.debateRound = Math.max(0, Math.min(3, debateRound)); }

    public int getSerenaTrust() { return serenaTrust; }
    public void setSerenaTrust(int val) { this.serenaTrust = Math.max(0, Math.min(100, val)); }

    public int getBellicusTrust() { return bellicusTrust; }
    public void setBellicusTrust(int val) { this.bellicusTrust = Math.max(0, Math.min(100, val)); }

    public boolean isConsensusUnlocked() { return consensusUnlocked; }
    public void setConsensusUnlocked(boolean unlocked) { this.consensusUnlocked = unlocked; }

    public int getUnlockTicksRemaining() { return unlockTicksRemaining; }
    public void setUnlockTicksRemaining(int ticks) { this.unlockTicksRemaining = Math.max(0, ticks); }

    public boolean isGrantedFlight() { return grantedFlight; }
    public void setGrantedFlight(boolean grantedFlight) { this.grantedFlight = grantedFlight; }

    public boolean isImmortal() { return immortal; }
    public void setImmortal(boolean immortal) { this.immortal = immortal; }

    public long getLastAbilityPacketTick() { return lastAbilityPacketTick; }
    public void setLastAbilityPacketTick(long tick) { this.lastAbilityPacketTick = tick; }

    public int getCooldown(AbilityType type) {
        return switch (type) {
            case VORTEX -> cdVortex;
            case TELEKINESIS -> cdTelekinesis;
            case REWIND -> cdRewind;
            case DUPLICATION -> cdDuplication;
            case RIFT -> cdRift;
        };
    }

    public void setCooldown(AbilityType type, int ticks) {
        int safe = Math.max(0, ticks);
        switch (type) {
            case VORTEX -> cdVortex = safe;
            case TELEKINESIS -> cdTelekinesis = safe;
            case REWIND -> cdRewind = safe;
            case DUPLICATION -> cdDuplication = safe;
            case RIFT -> cdRift = safe;
        }
    }

    public void resetDebate() {
        this.debateRound = 0;
        this.serenaTrust = 35;
        this.bellicusTrust = 35;
    }

    public void resetAll() {
        this.state = AlienXState.NONE;
        this.transformTicksRemaining = 0;
        this.transformCooldownTicks = 0;
        this.consensusUnlocked = false;
        this.unlockTicksRemaining = 0;
        this.cdVortex = 0;
        this.cdTelekinesis = 0;
        this.cdRewind = 0;
        this.cdDuplication = 0;
        this.cdRift = 0;
        this.grantedFlight = false;
        this.immortal = true;
        resetDebate();
    }

    /** Returns true if any significant state changed and requires sync. */
    public boolean tickServer() {
        boolean changed = false;

        if (transformCooldownTicks > 0) {
            transformCooldownTicks--;
            changed = changed || transformCooldownTicks == 0 || transformCooldownTicks % 20 == 0;
        }
        if (unlockTicksRemaining > 0) {
            unlockTicksRemaining--;
            if (unlockTicksRemaining == 0) {
                consensusUnlocked = false;
                changed = true;
            }
        }
        if (cdVortex > 0) { cdVortex--; changed = changed || cdVortex == 0 || cdVortex % 10 == 0; }
        if (cdTelekinesis > 0) { cdTelekinesis--; changed = changed || cdTelekinesis == 0 || cdTelekinesis % 10 == 0; }
        if (cdRewind > 0) { cdRewind--; changed = changed || cdRewind == 0 || cdRewind % 10 == 0; }
        if (cdDuplication > 0) { cdDuplication--; changed = changed || cdDuplication == 0 || cdDuplication % 10 == 0; }
        if (cdRift > 0) { cdRift--; changed = changed || cdRift == 0 || cdRift % 10 == 0; }

        if (state == AlienXState.CONTROL_GRANTED && transformTicksRemaining > 0) {
            transformTicksRemaining--;
            changed = changed || transformTicksRemaining == 0 || transformTicksRemaining % 20 == 0;
        }
        return changed;
    }
}

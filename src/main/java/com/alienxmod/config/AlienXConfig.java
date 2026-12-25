package com.alienxmod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AlienXConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue TRANSFORM_DURATION_SECONDS;
    public static final ModConfigSpec.IntValue TRANSFORM_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue CONSENSUS_UNLOCK_MINUTES;
    public static final ModConfigSpec.BooleanValue ABSOLUTE_IMMORTALITY;
    public static final ModConfigSpec.BooleanValue ALLOW_PVP_ABILITIES;
    public static final ModConfigSpec.IntValue MAX_CLONES_PER_PLAYER;
    public static final ModConfigSpec.IntValue REWIND_BUFFER_LIMIT;
    public static final ModConfigSpec.IntValue REWIND_MAX_AGE_SECONDS;
    public static final ModConfigSpec.IntValue VORTEX_RADIUS;
    public static final ModConfigSpec.DoubleValue RIFT_DAMAGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("transformation");
        TRANSFORM_DURATION_SECONDS = b.comment("Duration of Alien X active form in seconds.")
                .defineInRange("transformDurationSeconds", 300, 30, 3600);
        TRANSFORM_COOLDOWN_SECONDS = b.comment("Cooldown after reverting before transforming again.")
                .defineInRange("transformCooldownSeconds", 60, 0, 600);
        CONSENSUS_UNLOCK_MINUTES = b.comment("Minutes Serena & Bellicus consensus stays unlocked.")
                .defineInRange("consensusUnlockMinutes", 30, 1, 1440);
        ABSOLUTE_IMMORTALITY = b.comment("When true (default), transforming into Alien X grants absolute immortality, blocking all damage including /kill, void, and negative effects.")
                .define("absoluteImmortality", true);
        b.pop();

        b.push("balance_and_safety");
        ALLOW_PVP_ABILITIES = b.comment("Whether cosmic abilities affect other players.")
                .define("allowPvpAbilities", true);
        MAX_CLONES_PER_PLAYER = b.comment("Hard cap of active clones per player.")
                .defineInRange("maxClonesPerPlayer", 4, 1, 8);
        REWIND_BUFFER_LIMIT = b.comment("Max destroyed block snapshots kept in RAM per dimension.")
                .defineInRange("rewindBufferLimit", 512, 64, 2048);
        REWIND_MAX_AGE_SECONDS = b.comment("Max age in seconds for blocks eligible for Temporal Rewind.")
                .defineInRange("rewindMaxAgeSeconds", 30, 5, 120);
        VORTEX_RADIUS = b.comment("Max pull radius for Galactic Vortex.")
                .defineInRange("vortexRadius", 12, 4, 20);
        RIFT_DAMAGE = b.comment("Base cosmic damage of Dimensional Rift slash.")
                .defineInRange("riftDamage", 14.0, 2.0, 50.0);
        b.pop();

        SPEC = b.build();
    }

    private AlienXConfig() {}
}

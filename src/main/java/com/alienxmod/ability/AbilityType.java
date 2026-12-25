package com.alienxmod.ability;

public enum AbilityType {
    VORTEX("R", 25 * 20, "key.alienxmod.vortex"),
    TELEKINESIS("G", 12 * 20, "key.alienxmod.telekinesis"),
    REWIND("V", 40 * 20, "key.alienxmod.rewind"),
    DUPLICATION("C", 35 * 20, "key.alienxmod.duplication"),
    RIFT("X", 10 * 20, "key.alienxmod.rift");

    private final String defaultKeyLabel;
    private final int cooldownTicks;
    private final String translationKey;

    AbilityType(String defaultKeyLabel, int cooldownTicks, String translationKey) {
        this.defaultKeyLabel = defaultKeyLabel;
        this.cooldownTicks = cooldownTicks;
        this.translationKey = translationKey;
    }

    public String getDefaultKeyLabel() { return defaultKeyLabel; }
    public int getCooldownTicks() { return cooldownTicks; }
    public String getTranslationKey() { return translationKey; }

    public static AbilityType byOrdinal(int ord) {
        AbilityType[] vals = values();
        if (ord < 0 || ord >= vals.length) {
            return null;
        }
        return vals[ord];
    }
}

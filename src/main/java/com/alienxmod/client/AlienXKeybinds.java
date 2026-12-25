package com.alienxmod.client;

import com.alienxmod.ability.AbilityType;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class AlienXKeybinds {
    public static final String CATEGORY = "key.categories.alienxmod";

    public static final KeyMapping VORTEX = create("key.alienxmod.vortex", GLFW.GLFW_KEY_R);
    public static final KeyMapping TELEKINESIS = create("key.alienxmod.telekinesis", GLFW.GLFW_KEY_G);
    public static final KeyMapping REWIND = create("key.alienxmod.rewind", GLFW.GLFW_KEY_V);
    public static final KeyMapping DUPLICATION = create("key.alienxmod.duplication", GLFW.GLFW_KEY_C);
    public static final KeyMapping RIFT = create("key.alienxmod.rift", GLFW.GLFW_KEY_X);
    public static final KeyMapping RADIAL_MENU = create("key.alienxmod.radial_menu", GLFW.GLFW_KEY_K);

    public static final KeyMapping[] ALL = {VORTEX, TELEKINESIS, REWIND, DUPLICATION, RIFT, RADIAL_MENU};

    public static KeyMapping forAbility(AbilityType type) {
        return switch (type) {
            case VORTEX -> VORTEX;
            case TELEKINESIS -> TELEKINESIS;
            case REWIND -> REWIND;
            case DUPLICATION -> DUPLICATION;
            case RIFT -> RIFT;
        };
    }

    private static KeyMapping create(String key, int glfwKey) {
        return new KeyMapping(key, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, glfwKey, CATEGORY);
    }

    private AlienXKeybinds() {}
}

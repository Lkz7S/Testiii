package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, AlienXMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSFORM_START = register("transform_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSFORM_END = register("transform_end");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONSENSUS_GRANTED = register("consensus_granted");
    public static final DeferredHolder<SoundEvent, SoundEvent> VORTEX_CAST = register("vortex_cast");
    public static final DeferredHolder<SoundEvent, SoundEvent> TELEKINESIS_CAST = register("telekinesis_cast");
    public static final DeferredHolder<SoundEvent, SoundEvent> REWIND_CAST = register("rewind_cast");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLONE_SUMMON = register("clone_summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> RIFT_SLASH = register("rift_slash");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, name)
        ));
    }

    private ModSounds() {}
}

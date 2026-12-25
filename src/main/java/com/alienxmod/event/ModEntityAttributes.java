package com.alienxmod.event;

import com.alienxmod.entity.AlienXCloneEntity;
import com.alienxmod.registry.ModEntities;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public final class ModEntityAttributes {
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.ALIEN_X_CLONE.get(), AlienXCloneEntity.createAttributes().build());
    }

    private ModEntityAttributes() {}
}

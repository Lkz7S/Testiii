package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import com.alienxmod.data.AlienXData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AlienXMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AlienXData>> ALIEN_X_DATA =
            ATTACHMENTS.register(
                    "alien_x_data",
                    () -> AttachmentType.builder(AlienXData::new)
                            .serialize(AlienXData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    private ModAttachments() {}
}

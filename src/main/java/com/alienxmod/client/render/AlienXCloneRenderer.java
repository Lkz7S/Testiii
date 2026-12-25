package com.alienxmod.client.render;

import com.alienxmod.client.model.AlienXModel;
import com.alienxmod.entity.AlienXCloneEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AlienXCloneRenderer extends MobRenderer<AlienXCloneEntity, AlienXModel<AlienXCloneEntity>> {
    public AlienXCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new AlienXModel<>(context.bakeLayer(AlienXModel.LAYER_LOCATION)), 0.45F);
        this.addLayer(new AlienXEmissiveLayer<>(this, AlienXEmissiveLayer.CLONE_EMISSIVE_TEXTURE));
    }

    @Override
    public ResourceLocation getTextureLocation(AlienXCloneEntity entity) {
        return AlienXEmissiveLayer.BASE_TEXTURE;
    }
}

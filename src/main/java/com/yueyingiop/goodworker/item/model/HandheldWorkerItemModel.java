package com.yueyingiop.goodworker.item.model;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.item.HandheldWorkerItem;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HandheldWorkerItemModel extends GeoModel<HandheldWorkerItem> {

    @Override
    public ResourceLocation getModelResource(HandheldWorkerItem animatable) {
        String itemId = animatable.getItemId();
        return ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "geo/"+itemId+".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(HandheldWorkerItem animatable) {
        String itemId = animatable.getItemId();
        return ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "textures/item/"+itemId+".png");
    }

    @Override
    public ResourceLocation getAnimationResource(HandheldWorkerItem animatable) {
        String itemId = animatable.getItemId();
        return ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "animations/"+itemId+".animation.json");
    }
}

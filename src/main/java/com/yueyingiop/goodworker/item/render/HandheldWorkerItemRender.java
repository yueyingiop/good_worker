package com.yueyingiop.goodworker.item.render;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yueyingiop.goodworker.item.HandheldWorkerItem;
import com.yueyingiop.goodworker.item.model.HandheldWorkerItemModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class HandheldWorkerItemRender extends GeoItemRenderer<HandheldWorkerItem> {

    public HandheldWorkerItemRender() {
        super(new HandheldWorkerItemModel());
        addRenderLayer(new GlowLayer<HandheldWorkerItem>(this));
    }
    

    @Override
    public void renderByItem(
        ItemStack stack, 
        ItemDisplayContext transformType, 
        PoseStack poseStack,
        MultiBufferSource bufferSource, 
        int packedLight, 
        int packedOverlay
    ) {
        super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    public RenderType getRenderType(
            HandheldWorkerItem animatable,
            ResourceLocation texture,
            @Nullable MultiBufferSource bufferSource,
            float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
}

package com.yueyingiop.goodworker.item.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class GlowLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
    public GlowLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(
        PoseStack poseStack, 
        T animatable, 
        BakedGeoModel model,
        RenderType renderType, 
        MultiBufferSource bufferSource, 
        VertexConsumer buffer,
        float partialTick, 
        int packedLight, 
        int packedOverlay
    ) {
        // 获取发光纹理
        ResourceLocation glowTexture = getGlowTexture(animatable);
        if (glowTexture == null) return;

        RenderType glowRenderType = RenderType.entityTranslucentEmissive(glowTexture);
        VertexConsumer glowBuffer = bufferSource.getBuffer(glowRenderType);

        // 重新渲染整个模型，使用发光纹理
        this.getRenderer().reRender(
            model, 
            poseStack, 
            bufferSource, 
            animatable, 
            glowRenderType,
            glowBuffer, 
            partialTick, 
            packedLight, 
            packedOverlay,
            1.0f, 1.0f, 1.0f, 1f
        );
    }

    private ResourceLocation getGlowTexture(T item) {
        ResourceLocation normalTexture = this.getRenderer().getGeoModel().getTextureResource(item);
        String normalPath = normalTexture.getPath();
        String glowPath = normalPath.replace(".png", "_glow.png");
        return ResourceLocation.fromNamespaceAndPath(normalTexture.getNamespace(), glowPath);
    }
}

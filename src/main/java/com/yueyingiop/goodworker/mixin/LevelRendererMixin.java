package com.yueyingiop.goodworker.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.yueyingiop.goodworker.Config;
import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.handler.SunEventHandler;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    private static final ResourceLocation NORMAL_SUN = ResourceLocation.parse("textures/environment/sun.png");
    private static final ResourceLocation THUNDER_SUN = ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "textures/environment/thunder_sun.png");
    @Redirect(
        method = "renderSky",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;SUN_LOCATION:Lnet/minecraft/resources/ResourceLocation;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private ResourceLocation getSunLocation() {

        if (SunEventHandler.isThunderSun && Config.FLARE.get()) {
            return THUNDER_SUN;
        }

        return NORMAL_SUN;
    }

    @ModifyVariable(
        method = "renderSky",
        at = @At(value = "STORE", ordinal = 0),
        name = "f12"
    )
    private float modifySunSize(float original) {
        if (SunEventHandler.isThunderSun && Config.FLARE.get()) {
            return original * 0.5f;
        }
        return original;
    }
}

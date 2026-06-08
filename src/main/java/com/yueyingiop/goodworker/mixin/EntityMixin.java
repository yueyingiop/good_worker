package com.yueyingiop.goodworker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.yueyingiop.goodworker.item.RegistryItems;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "distanceToSqr(DDD)D", at = @At("HEAD"), cancellable = true)
    private void onDistanceToSqr1(
        double x, double y, double z,
        CallbackInfoReturnable<Double> cir
    ) {
        if ((Object) this instanceof Player player && isHoldingHandheldTable(player)) {
            cir.setReturnValue(0.0D);
        }
    }

    @Inject(method = "distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D", at = @At("HEAD"), cancellable = true)
    private void onDistanceToSqr2(
        Vec3 vec3,
        CallbackInfoReturnable<Double> cir
    ) {
        if ((Object) this instanceof Player player && isHoldingHandheldTable(player)) {
            cir.setReturnValue(0.0D);
        }
    }

    private boolean isHoldingHandheldTable(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        return mainHand.getItem() == RegistryItems.HANDHELD_TABLE.get() ||
               offHand.getItem() == RegistryItems.HANDHELD_TABLE.get();
    }
}

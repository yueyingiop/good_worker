package com.yueyingiop.goodworker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.yueyingiop.goodworker.item.RegistryItems;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractFurnaceMenu.class)
public class AbstractFurnaceMenuMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void onStillValid(
        Player player,
        CallbackInfoReturnable<Boolean> cir
    ) {
        // 检查玩家主手或副手是否持有 HANDHELD_TABLE
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        if (mainHand.getItem() == RegistryItems.HANDHELD_TABLE.get() ||
            offHand.getItem() == RegistryItems.HANDHELD_TABLE.get()) {
            cir.setReturnValue(true);
        }
    }
}

package com.yueyingiop.goodworker.client.screen;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public interface IChestAccessoryScreen {
    void addChestPopup(ItemStack[] items, BlockPos chestPos);
    void onNearbyChestsData(List<ItemStack[]> chestsContents, List<BlockPos> positions);
    void updateChestSlot(BlockPos chestPos, int slotIndex, ItemStack newStack);
}

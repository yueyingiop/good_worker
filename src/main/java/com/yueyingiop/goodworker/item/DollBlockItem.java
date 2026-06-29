package com.yueyingiop.goodworker.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class DollBlockItem extends BlockItem {

    public DollBlockItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }


    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            player.setItemSlot(EquipmentSlot.HEAD, itemStack.copy());
            itemStack.shrink(1);
            return InteractionResultHolder.success(itemStack);
        }
        return super.use(level, player, hand);
    }
}

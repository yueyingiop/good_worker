package com.yueyingiop.goodworker.network;

import java.util.function.Supplier;

import com.yueyingiop.goodworker.client.screen.IChestAccessoryScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public class ChestPopupSyncPacket {
    private final BlockPos chestPos;
    private final int slotIndex;
    private final ItemStack newStack;
    private final ItemStack carriedStack;

    public ChestPopupSyncPacket(BlockPos chestPos, int slotIndex, ItemStack newStack, ItemStack carriedStack) {
        this.chestPos = chestPos;
        this.slotIndex = slotIndex;
        this.newStack = newStack.copy();
        this.carriedStack = carriedStack.copy();
    }

    public static ChestPopupSyncPacket decode(FriendlyByteBuf buf) {
        return new ChestPopupSyncPacket(buf.readBlockPos(), buf.readInt(), buf.readItem(), buf.readItem());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(chestPos);
        buf.writeInt(slotIndex);
        buf.writeItem(newStack);
        buf.writeItem(carriedStack);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 更新本地鼠标物品
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.containerMenu.setCarried(carriedStack);
            }
            // 更新弹窗槽位
            if (Minecraft.getInstance().screen instanceof IChestAccessoryScreen screen) {
                screen.updateChestSlot(chestPos, slotIndex, newStack);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

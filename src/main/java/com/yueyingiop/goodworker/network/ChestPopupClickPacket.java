package com.yueyingiop.goodworker.network;

import java.util.function.Supplier;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class ChestPopupClickPacket {
    private final BlockPos chestPos;
    private final int slotIndex;       // 箱子中的槽位索引 0~107
    private final int mouseButton;     // 0:左键 1:右键
    private final boolean shiftDown;   // 是否按住Shift

    public ChestPopupClickPacket(BlockPos chestPos, int slotIndex, int mouseButton, boolean shiftDown) {
        this.chestPos = chestPos;
        this.slotIndex = slotIndex;
        this.mouseButton = mouseButton;
        this.shiftDown = shiftDown;
    }

    public static ChestPopupClickPacket decode(FriendlyByteBuf buf) {
        return new ChestPopupClickPacket(buf.readBlockPos(), buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(chestPos);
        buf.writeInt(slotIndex);
        buf.writeInt(mouseButton);
        buf.writeBoolean(shiftDown);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                Level level = player.level();
                if (level.getBlockEntity(chestPos) instanceof TemplateChestEntity chest) {
                    ItemStack clickedStack = chest.getItem(slotIndex);
                    if (mouseButton == 0) { // 左键
                        if (shiftDown) {
                            // 快速转移：将整组物品移动到玩家背包
                            ItemStack remaining = tryMoveToPlayerInventory(player, clickedStack);
                            chest.setItem(slotIndex, remaining);
                        } else {
                            // 取出物品到鼠标
                            ItemStack mouseStack = player.containerMenu.getCarried();
                            if (mouseStack.isEmpty()) {
                                // 鼠标为空，取出一半或整组？
                                // 简化：整组取出（原版左键点击整组）
                                player.containerMenu.setCarried(clickedStack.copy());
                                chest.setItem(slotIndex, ItemStack.EMPTY);
                            } else {
                                // 鼠标有物品，尝试交换或合并
                                if (ItemStack.isSameItemSameTags(mouseStack, clickedStack)) {
                                    // 可合并
                                    int transfer = Math.min(mouseStack.getMaxStackSize() - mouseStack.getCount(), clickedStack.getCount());
                                    if (transfer > 0) {
                                        mouseStack.grow(transfer);
                                        clickedStack.shrink(transfer);
                                        chest.setItem(slotIndex, clickedStack);
                                        player.containerMenu.setCarried(mouseStack);
                                    }
                                } else {
                                    // 交换
                                    player.containerMenu.setCarried(clickedStack.copy());
                                    chest.setItem(slotIndex, mouseStack);
                                }
                            }
                        }
                    } else if (mouseButton == 1) { // 右键
                        ItemStack mouseStack = player.containerMenu.getCarried();
                        if (!mouseStack.isEmpty()) {
                            // 将鼠标物品放入箱子
                            if (clickedStack.isEmpty()) {
                                // 槽位为空，放入鼠标物品（整组）
                                chest.setItem(slotIndex, mouseStack.copy());
                                player.containerMenu.setCarried(ItemStack.EMPTY);
                            } else if (ItemStack.isSameItemSameTags(mouseStack, clickedStack)) {
                                // 同类物品，合并
                                int space = clickedStack.getMaxStackSize() - clickedStack.getCount();
                                if (space > 0) {
                                    int transfer = Math.min(space, mouseStack.getCount());
                                    clickedStack.grow(transfer);
                                    mouseStack.shrink(transfer);
                                    chest.setItem(slotIndex, clickedStack);
                                    player.containerMenu.setCarried(mouseStack.isEmpty() ? ItemStack.EMPTY : mouseStack);
                                }
                            }
                        } else {
                            // 鼠标为空，右键取一半
                            if (!clickedStack.isEmpty()) {
                                int half = (clickedStack.getCount() + 1) / 2;
                                ItemStack splitStack = clickedStack.copy();
                                splitStack.setCount(half);
                                clickedStack.shrink(half);
                                chest.setItem(slotIndex, clickedStack);
                                player.containerMenu.setCarried(splitStack);
                            }
                        }
                    }
                    // 同步更新客户端
                    ItemStack finalCarried = player.containerMenu.getCarried();
                    RegistryNetwork.CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> player),
                        new ChestPopupSyncPacket(
                            chestPos, 
                            slotIndex, 
                            chest.getItem(slotIndex), 
                            finalCarried
                        )
                    );
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

    private ItemStack tryMoveToPlayerInventory(ServerPlayer player, ItemStack stack) {
        // 尝试添加到玩家背包，返回剩余物品
        ItemStack remaining = stack.copy();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (remaining.isEmpty()) break;
            ItemStack slotStack = player.getInventory().getItem(i);
            if (slotStack.isEmpty()) {
                player.getInventory().setItem(i, remaining.copy());
                remaining = ItemStack.EMPTY;
            } else if (ItemStack.isSameItemSameTags(slotStack, remaining)) {
                int space = slotStack.getMaxStackSize() - slotStack.getCount();
                int transfer = Math.min(space, remaining.getCount());
                slotStack.grow(transfer);
                remaining.shrink(transfer);
                player.getInventory().setItem(i, slotStack);
            }
        }
        return remaining;
    }
}

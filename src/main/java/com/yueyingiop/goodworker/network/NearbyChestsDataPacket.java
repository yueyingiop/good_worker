package com.yueyingiop.goodworker.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;
import com.yueyingiop.goodworker.client.screen.IChestAccessoryScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public class NearbyChestsDataPacket {
    private final BlockPos workbenchPos;
    private final List<ItemStack[]> chestContents;
    private final List<BlockPos> chestPositions;

    public NearbyChestsDataPacket(BlockPos workbenchPos, List<TemplateChestEntity> chests) {
        this.workbenchPos = workbenchPos;
        this.chestContents = new ArrayList<>();
        this.chestPositions = new ArrayList<>();
        for (TemplateChestEntity chest : chests) {
            ItemStack[] items = new ItemStack[chest.getContainerSize()];
            for (int i = 0; i < items.length; i++) {
                items[i] = chest.getItem(i).copy();
            }
            chestContents.add(items);
            chestPositions.add(chest.getBlockPos());
        }
    }

    public NearbyChestsDataPacket(FriendlyByteBuf buf) {
        workbenchPos = buf.readBlockPos();
        int chestCount = buf.readInt();
        chestContents = new ArrayList<>();
        chestPositions = new ArrayList<>();
        for (int i = 0; i < chestCount; i++) {
            BlockPos pos = buf.readBlockPos();
            chestPositions.add(pos);
            ItemStack[] items = new ItemStack[108];
            for (int j = 0; j < 108; j++) {
                items[j] = buf.readItem();
            }
            chestContents.add(items);
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(workbenchPos);
        buf.writeInt(chestContents.size());
        for (int i = 0; i < chestContents.size(); i++) {
            buf.writeBlockPos(chestPositions.get(i));
            ItemStack[] items = chestContents.get(i);
            for (ItemStack stack : items) {
                buf.writeItem(stack);
            }
        }
    }

    public static NearbyChestsDataPacket decode(FriendlyByteBuf buf) {
        return new NearbyChestsDataPacket(buf);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 在客户端处理，将数据传递给当前打开的 GUI
            Minecraft.getInstance().execute(() -> {
                if (Minecraft.getInstance().screen instanceof IChestAccessoryScreen) {
                    ((IChestAccessoryScreen) Minecraft.getInstance().screen).onNearbyChestsData(chestContents, chestPositions);
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }
}

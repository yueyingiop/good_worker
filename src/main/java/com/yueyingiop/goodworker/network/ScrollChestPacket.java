package com.yueyingiop.goodworker.network;

import java.util.function.Supplier;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

public class ScrollChestPacket {
    private final int scrollOffset;
    private final BlockPos pos;

    public ScrollChestPacket(int scrollOffset, BlockPos pos) {
        this.scrollOffset = scrollOffset;
        this.pos = pos;
    }

    public static ScrollChestPacket decode(FriendlyByteBuf buf) {
        return new ScrollChestPacket(buf.readInt(), buf.readBlockPos());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(scrollOffset);
        buf.writeBlockPos(pos);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BlockEntity be = player.level().getBlockEntity(pos);
                if (be instanceof TemplateChestEntity chest) {
                    chest.setScrollOffsetFromPacket(scrollOffset, player);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

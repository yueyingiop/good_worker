package com.yueyingiop.goodworker.network;

import java.util.List;
import java.util.function.Supplier;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class RequestNearbyChestsPacket {
    private final BlockPos playerPos;

    public RequestNearbyChestsPacket(BlockPos playerPos) {
        this.playerPos = playerPos;
    }

    public static RequestNearbyChestsPacket decode(FriendlyByteBuf buf) {
        return new RequestNearbyChestsPacket(buf.readBlockPos());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(playerPos);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                Level level = player.level();
                // 直接使用客户端传来的位置作为工作台位置
                BlockPos workbenchPos = this.playerPos;
                if (level.getBlockState(workbenchPos).getBlock() == Blocks.CRAFTING_TABLE || level.getBlockState(workbenchPos).getBlock() == Blocks.SMITHING_TABLE) {
                    List<TemplateChestEntity> chests = TemplateChestEntity.getNearbyChests(level, workbenchPos, 2);
                    NearbyChestsDataPacket response = new NearbyChestsDataPacket(workbenchPos, chests);
                    RegistryNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), response);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

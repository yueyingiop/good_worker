package com.yueyingiop.goodworker.block;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class TemplateChestBlock extends BarrelBlock {

    public TemplateChestBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(
        BlockState state, 
        Level level, 
        BlockPos pos, 
        Player player,
        InteractionHand hand, 
        BlockHitResult hitResult
    ) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TemplateChestEntity chest) {
                NetworkHooks.openScreen((ServerPlayer) player, chest, buf -> {
                    buf.writeBlockPos(pos);
                    buf.writeInt(chest.getScrollOffset());
                });
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TemplateChestEntity(pos, state);
    }
}

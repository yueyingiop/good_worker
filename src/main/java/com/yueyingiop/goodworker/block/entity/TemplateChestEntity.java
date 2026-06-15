package com.yueyingiop.goodworker.block.entity;

import java.util.ArrayList;
import java.util.List;

import com.yueyingiop.goodworker.client.menu.TemplateChestMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;

public class TemplateChestEntity extends RandomizableContainerBlockEntity {
    private int scrollOffset = 0;
    private NonNullList<ItemStack> items = NonNullList.withSize(108, ItemStack.EMPTY);
    
    public TemplateChestEntity(BlockPos pos, BlockState state) {
        super(RegistryBlockEntities.TEMPLATE_CHEST.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("ScrollOffset", this.scrollOffset);
        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.scrollOffset = tag.getInt("ScrollOffset");
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items);
        }
    }

    @Override
    public int getContainerSize() {
        return 108;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.goodworker.template_chest");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new TemplateChestMenu(id, inv, this, this, this.scrollOffset);
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.level != null && this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return player.distanceToSqr((double) this.worldPosition.getX() + 0.5D,
                    (double) this.worldPosition.getY() + 0.5D,
                    (double) this.worldPosition.getZ() + 0.5D) <= 64.0D;
        }
    }

    @Override
    public void startOpen(Player player) {
        super.startOpen(player);
    }

    @Override
    public void stopOpen(Player player) {
        super.stopOpen(player);
    }

    public void setScrollOffset(int offset, Player player) {
        final int TOTAL_ROWS = 12;
        final int VISIBLE_ROWS = 6;
        int newOffset = Math.max(0, Math.min(TOTAL_ROWS - VISIBLE_ROWS, offset));
        if (this.scrollOffset != newOffset) {
            this.scrollOffset = newOffset;
            setChanged();   // 标记方块实体数据已修改，会保存到 NBT 并同步到客户端
            if (player != null && !player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                // 服务端：重新打开菜单，将新的偏移量传递到客户端（触发界面刷新）
                NetworkHooks.openScreen(serverPlayer, this, buf -> {
                    buf.writeBlockPos(this.worldPosition);
                    buf.writeInt(this.scrollOffset);
                });
            }
        }
    }

    

    public void setScrollOffsetFromPacket(int offset, ServerPlayer player) {
        final int TOTAL_ROWS = 12;
        final int VISIBLE_ROWS = 6;
        int newOffset = Math.max(0, Math.min(TOTAL_ROWS - VISIBLE_ROWS, offset));
        if (this.scrollOffset != newOffset) {
            this.scrollOffset = newOffset;
            setChanged();
            // 重新打开菜单，同步到客户端
            NetworkHooks.openScreen(player, this, buf -> {
                buf.writeBlockPos(this.worldPosition);
                buf.writeInt(this.scrollOffset);
            });
        }
    }

    public int getScrollOffset() {
        return this.scrollOffset;
    }

    public static List<TemplateChestEntity> getNearbyChests(Level level, BlockPos centerPos, int maxCount) {
        List<TemplateChestEntity> chests = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = centerPos.relative(direction);
            BlockEntity be = level.getBlockEntity(neighborPos);
            if (be instanceof TemplateChestEntity chest) {
                chests.add(chest);
                if (chests.size() >= maxCount) break;
            }
        }
        return chests;
    }

    public static BlockPos findNearestWorkbench(Level level, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                if (level.getBlockState(pos).getBlock() == Blocks.CRAFTING_TABLE || level.getBlockState(pos).getBlock() == Blocks.SMITHING_TABLE) {
                    return pos;
                }
            }
        }
        return null;
    }
}

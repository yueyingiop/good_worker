package com.yueyingiop.goodworker.client.menu;

import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TemplateChestMenu extends AbstractContainerMenu {
   private final Container container;
   private final TemplateChestEntity blockEntity;
   private final int totalRows = 12;
   private final int visibleRows = 6;
   private final int cols = 9;
   private final int slotSize = 18;
   private final int scrollOffset;

   // 槽位数量常量
    private final int containerSlotCount = visibleRows * cols;     // 54
    private final int playerInventoryStart = containerSlotCount;   // 54
    private final int playerInventoryEnd = playerInventoryStart + 27; // 81
    private final int hotbarStart = playerInventoryEnd;            // 81
    private final int hotbarEnd = hotbarStart + 9;                 // 90

   public TemplateChestMenu(int id, Inventory inv) {
      this(id, inv, new SimpleContainer(108), null, 0);
   }

   // 客户端构造器（从网络数据包读取）
   public TemplateChestMenu(int id, Inventory inv, FriendlyByteBuf data) {
      super(RegistryMenuTypes.TEMPLATE_CHEST.get(), id);
      BlockPos pos = data.readBlockPos();
      int offset = data.readInt();
      if (inv.player.level().getBlockEntity(pos) instanceof TemplateChestEntity be) {
         this.blockEntity = be;
         this.container = be;
      } else {
         this.blockEntity = null;
         this.container = new SimpleContainer(108);
      }
      this.scrollOffset = offset;
      initSlots(inv, container, offset);
   }

   public TemplateChestMenu(int id, Inventory inv, Container container, TemplateChestEntity blockEntity, int scrollOffset) {
      super(RegistryMenuTypes.TEMPLATE_CHEST.get(), id);
      this.container = container;
      this.scrollOffset = scrollOffset;
      this.blockEntity = blockEntity;
      checkContainerSize(container, totalRows * cols);
      container.startOpen(inv.player);

      int startX = 8;
      int startY = 18;

      // 容器槽位
      for (int row = 0; row < visibleRows; row++) {
         int actualRow = scrollOffset + row;
         for (int col = 0; col < cols; col++) {
               int slotIndex = actualRow * cols + col;
               this.addSlot(new Slot(container, slotIndex,
                     startX + col * slotSize,
                     startY + row * slotSize));
         }
      }

      // 容器底部Y坐标
      int containerBottomY = startY + visibleRows  * slotSize;

      // 玩家背包区域（3行 x 9列）起始Y = 容器底部 + 14像素间距
      int bagStartY = containerBottomY + 14;
      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
               this.addSlot(new Slot(inv, col + row * 9 + 9,
                     startX + col * slotSize,
                     bagStartY + row * slotSize));
         }
      }

      // 快捷栏（1行 x 9列）
      int hotbarY = bagStartY + 3 * slotSize + 4;
      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col,
                  startX + col * slotSize,
                  hotbarY));
      }
   }

   @Override
   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   @Override
   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack originalStack = ItemStack.EMPTY;
      Slot slot = this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack stackInSlot = slot.getItem();
         originalStack = stackInSlot.copy();

         // 情况1：点击的是容器槽位（0 到 containerSlotCount-1）
         if (index < containerSlotCount) {
               // 获取该槽位在容器中的真实索引（考虑滚动偏移）
               int col = index % cols;
               int rowInMenu = index / cols;          // 0 ~ 5
               int actualRow = scrollOffset + rowInMenu;
               int actualSlotIndex = actualRow * cols + col;

               // 从容器中取出物品（确保从真实位置取）
               ItemStack stackInContainer = container.getItem(actualSlotIndex);
               if (!stackInContainer.isEmpty()) {
                  // 尝试移动到玩家背包/快捷栏
                  if (!mergeItemStackToPlayer(stackInContainer)) {
                     return ItemStack.EMPTY;
                  }
                  // 更新容器中的物品（可能完全移走或减少）
                  container.setItem(actualSlotIndex, stackInContainer.isEmpty() ? ItemStack.EMPTY : stackInContainer);
                  slot.set(stackInContainer.isEmpty() ? ItemStack.EMPTY : stackInContainer);
               }
         }
         // 情况2：点击的是玩家背包或快捷栏
         else {
               // 尝试移动到容器（全部108个槽位）
               ItemStack copy = stackInSlot.copy();
               if (mergeItemStackToContainer(copy)) {
                  stackInSlot.shrink(originalStack.getCount() - copy.getCount());
                  slot.set(stackInSlot);
               } else {
                  return ItemStack.EMPTY;
               }
         }

         if (stackInSlot.isEmpty()) {
               slot.set(ItemStack.EMPTY);
         } else {
               slot.setChanged();
         }

         if (stackInSlot.getCount() == originalStack.getCount()) {
               return ItemStack.EMPTY;
         }
         slot.onTake(player, stackInSlot);
      }
      return originalStack;
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   public Container getContainer() {
      return this.container;
   }

   public int getScrollOffset() { return scrollOffset; }
   public int getTotalRows() { return totalRows; }
   public int getVisibleRows() { return visibleRows; }
   public TemplateChestEntity getBlockEntity() { return blockEntity; }

   //#region 辅助方法
   // ========== 辅助方法：将物品移动到玩家背包/快捷栏 ==========
   private boolean mergeItemStackToPlayer(ItemStack stack) {
      // 先尝试合并到已有的同类物品（先背包，后快捷栏）
      if (!mergeStackToSlots(stack, playerInventoryStart, hotbarEnd, false)) {
         return false;
      }
      // 若还有剩余，尝试放入空槽位（同样顺序）
      if (stack.isEmpty()) return true;
      return mergeStackToSlots(stack, playerInventoryStart, hotbarEnd, true);
   }

   // ========== 辅助方法：将物品移动到容器（全部108个槽位） ==========
   private boolean mergeItemStackToContainer(ItemStack stack) {
      // 直接操作 container 对象，遍历所有槽位（0 ~ 107）
      for (int i = 0; i < container.getContainerSize(); i++) {
         ItemStack slotStack = container.getItem(i);
         if (slotStack.isEmpty()) {
               container.setItem(i, stack.copy());
               stack.setCount(0);
               return true;
         } else if (ItemStack.isSameItemSameTags(slotStack, stack)) {
               int space = slotStack.getMaxStackSize() - slotStack.getCount();
               if (space > 0) {
                  int move = Math.min(space, stack.getCount());
                  slotStack.grow(move);
                  stack.shrink(move);
                  if (stack.isEmpty()) return true;
               }
         }
      }
      return false;
   }

   // 通用合并/放入方法，针对 slots 列表中的一段范围
   private boolean mergeStackToSlots(ItemStack stack, int start, int end, boolean emptySlotOnly) {
      // boolean success = false;
      // 如果是合并模式（emptySlotOnly = false），先遍历合并同类物品
      if (!emptySlotOnly) {
         for (int i = start; i < end; i++) {
               Slot slot = this.slots.get(i);
               ItemStack slotStack = slot.getItem();
               if (!slotStack.isEmpty() && ItemStack.isSameItemSameTags(slotStack, stack)) {
                  int space = slotStack.getMaxStackSize() - slotStack.getCount();
                  if (space > 0) {
                     int move = Math.min(space, stack.getCount());
                     slotStack.grow(move);
                     stack.shrink(move);
                     slot.setChanged();
                     if (stack.isEmpty()) return true;
                  }
               }
         }
      }
      // 再遍历找空槽位
      for (int i = start; i < end; i++) {
         Slot slot = this.slots.get(i);
         if (slot.getItem().isEmpty()) {
               slot.set(stack.copy());
               stack.setCount(0);
               slot.setChanged();
               return true;
         }
      }
      return false;
   }

   private void initSlots(Inventory inv, Container container, int scrollOffset) {
      checkContainerSize(container, totalRows * cols);
      container.startOpen(inv.player);
      int startX = 8, startY = 18;
      // 容器槽位
      for (int row = 0; row < visibleRows; row++) {
         int actualRow = scrollOffset + row;
         for (int col = 0; col < cols; col++) {
               int slotIndex = actualRow * cols + col;
               this.addSlot(new Slot(container, slotIndex,
                     startX + col * slotSize,
                     startY + row * slotSize));
         }
      }

      // 容器底部Y坐标
      int containerBottomY = startY + visibleRows  * slotSize;

      // 玩家背包区域（3行 x 9列）起始Y = 容器底部 + 13像素间距
      int bagStartY = containerBottomY + 13;
      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
               this.addSlot(new Slot(inv, col + row * 9 + 9,
                     startX + col * slotSize,
                     bagStartY + row * slotSize));
         }
      }

      // 快捷栏（1行 x 9列）
      int hotbarY = bagStartY + 3 * slotSize + 4;
      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inv, col,
                  startX + col * slotSize,
                  hotbarY));
      }

    }
   //#endregion
}

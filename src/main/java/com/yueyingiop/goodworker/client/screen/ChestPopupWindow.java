package com.yueyingiop.goodworker.client.screen;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.network.ChestPopupClickPacket;
import com.yueyingiop.goodworker.network.RegistryNetwork;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class ChestPopupWindow {
    private int x, y;
    private static final int WIDTH = 82;      // 3列*18 + 滚动条宽度(12) + 边距(4)
    private static final int HEIGHT = 76;     // 3行*18 + 标题栏(12)
    private static final int TITLE_HEIGHT = 15;
    private static final int VISIBLE_ROWS = 3;
    private static final int VISIBLE_COLS = 3;
    private static final int SLOT_SIZE = 18;
    private static final int TOTAL_ROWS = 12;  // 箱子总行数（108槽 / 9列）

    private int initialMouseX, initialMouseY;
    private boolean dragging = false;
    private boolean scrollbarDragging = false;
    private float scrollRatio = 0.0f;          // 滚动比例 0~1      
    private int currentRow = 0;                // 实际行偏移

    private ItemStack[] chestItems;
    private BlockPos chestPos;
    private boolean visible = false;
    private static final ResourceLocation WIDGETS_TEXTURE = ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID,"textures/gui/chest_popup_window.png");

    public ChestPopupWindow(ItemStack[] items, BlockPos chestPos, int startX, int startY) {
        this.chestItems = items;
        this.chestPos = chestPos;
        this.x = startX;
        this.y = startY;
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        // 背景
        graphics.blit(WIDGETS_TEXTURE, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        // 标题栏
        graphics.drawString(Minecraft.getInstance().font, "Chest", x + 8, y + 5, 0xFFFFFF);

        // 物品槽位
        int startX = x + 8;
        int startY = y + TITLE_HEIGHT + 3;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            for (int col = 0; col < VISIBLE_COLS; col++) {
                // 计算箱子槽位索引：当前行 (currentRow) 的 (row*3 + col) 位置
                int slotIndex = currentRow * 9 + (row * 3 + col);
                if (slotIndex >= chestItems.length) continue;
                ItemStack stack = chestItems[slotIndex];
                int slotX = startX + col * SLOT_SIZE;
                int slotY = startY + row * SLOT_SIZE;
                // 绘制物品
                if (!stack.isEmpty()) {
                    graphics.renderItem(stack, slotX, slotY);
                    graphics.renderItemDecorations(Minecraft.getInstance().font, stack, slotX, slotY);
                }
            }
        }

        // 滚动条
        int scrollbarX = x + WIDTH - 18;
        int scrollbarY = y + TITLE_HEIGHT + 2;
        int trackHeight = VISIBLE_ROWS * SLOT_SIZE;
        graphics.fill(scrollbarX, scrollbarY, scrollbarX + 12, scrollbarY + trackHeight, 0xFF888888);
        int maxRow = TOTAL_ROWS - 1;  // 最大行号11
        if (maxRow > 0) {
            int thumbHeight = Math.max(15, (int)(trackHeight / (float)TOTAL_ROWS));
            int thumbY = scrollbarY + (int)((float)currentRow / maxRow * (trackHeight - thumbHeight));
            graphics.fill(scrollbarX, thumbY, scrollbarX + 12, thumbY + thumbHeight, 0xFFDDDDDD);
            graphics.fill(scrollbarX, thumbY, scrollbarX + 1, thumbY + thumbHeight, 0xFF000000);
            graphics.fill(scrollbarX + 11, thumbY, scrollbarX + 12, thumbY + thumbHeight, 0xFF000000);
        }
    }

    public void updatePosition(int btnX, int btnY) {
        int newX = btnX - WIDTH;
        int newY = btnY - HEIGHT;
        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        newX = Mth.clamp(newX, 0, screenW - WIDTH);
        newY = Mth.clamp(newY, 0, screenH - HEIGHT);
        this.x = newX;
        this.y = newY;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible) return false;

        // 标题栏拖拽
        if (mouseX >= x && mouseX <= x + WIDTH && mouseY >= y && mouseY <= y + TITLE_HEIGHT) {
            dragging = true;
            initialMouseX = (int) mouseX - x;
            initialMouseY = (int) mouseY - y;
            return true;
        }

        // 滚动条区域
        int scrollbarX = x + WIDTH - 18;
        int scrollbarY = y + TITLE_HEIGHT + 2;
        int trackHeight = VISIBLE_ROWS * SLOT_SIZE;
        if (mouseX >= scrollbarX && mouseX <= scrollbarX + 12 && mouseY >= scrollbarY && mouseY <= scrollbarY + trackHeight) {
            scrollbarDragging = true;
            updateScrollFromMouse(mouseY);
            return true;
        }

        // 物品槽位点击检测
        int startX = x + 8;
        int startY = y + TITLE_HEIGHT + 2;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            for (int col = 0; col < VISIBLE_COLS; col++) {
                int slotX = startX + col * SLOT_SIZE;
                int slotY = startY + row * SLOT_SIZE;
                if (mouseX >= slotX && mouseX <= slotX + SLOT_SIZE && mouseY >= slotY && mouseY <= slotY + SLOT_SIZE) {
                    int slotIndex = currentRow * 9 + (row * 3 + col);
                    if (slotIndex < chestItems.length) {
                        // 发送网络包
                        boolean shiftDown = Screen.hasShiftDown();
                        RegistryNetwork.CHANNEL.sendToServer(new ChestPopupClickPacket(chestPos, slotIndex, button, shiftDown));
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            int newX = (int) mouseX - initialMouseX;
            int newY = (int) mouseY - initialMouseY;
            Minecraft mc = Minecraft.getInstance();
            int screenW = mc.getWindow().getGuiScaledWidth();
            int screenH = mc.getWindow().getGuiScaledHeight();
            newX = Mth.clamp(newX, 0, screenW - WIDTH);
            newY = Mth.clamp(newY, 0, screenH - HEIGHT);
            this.x = newX;
            this.y = newY;
            return true;
        }

        if (scrollbarDragging) {
            updateScrollFromMouse(mouseY);
            return true;
        }

        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        scrollbarDragging = false;
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!visible) return false;
        if (mouseX >= x && mouseX <= x + WIDTH && mouseY >= y && mouseY <= y + HEIGHT) {
            int newRow = currentRow - (int)delta;
            newRow = Mth.clamp(newRow, 0, TOTAL_ROWS - 1);
            if (newRow != currentRow) {
                currentRow = newRow;
            }
            return true;
        }
        return false;
    }

    private void updateScrollFromMouse(double mouseY) {
        int scrollbarY = y + TITLE_HEIGHT + 2;
        int trackHeight = VISIBLE_ROWS * SLOT_SIZE;
        int maxOffset = TOTAL_ROWS - 1;
        if (maxOffset <= 0) return;

        int thumbHeight = Math.max(15, (int) (trackHeight * VISIBLE_ROWS / (float) TOTAL_ROWS));
        int dragAreaHeight = trackHeight - thumbHeight;
        if (dragAreaHeight <= 0) return;

        float relative = (float) (mouseY - scrollbarY - thumbHeight / 2.0) / dragAreaHeight;
        scrollRatio = Mth.clamp(relative, 0.0f, 1.0f);
        currentRow = Math.round(scrollRatio * maxOffset);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public boolean isVisible() { return visible; }
    public void setChestItems(ItemStack[] items) { this.chestItems = items; }

    public void setChestItem(int slotIndex, ItemStack stack) {
        if (slotIndex >= 0 && slotIndex < chestItems.length) {
            chestItems[slotIndex] = stack.copy();
        }
    }
}

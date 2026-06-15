package com.yueyingiop.goodworker.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.block.entity.TemplateChestEntity;
import com.yueyingiop.goodworker.client.menu.TemplateChestMenu;
import com.yueyingiop.goodworker.network.RegistryNetwork;
import com.yueyingiop.goodworker.network.ScrollChestPacket;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class TemplateChestScreen extends AbstractContainerScreen<TemplateChestMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "textures/gui/template_chest.png");

    private final int visibleRows = 6;
    private final int totalRows = 12;
    private int currentOffset;
    private boolean scrolling;
    private int scrollbarX, scrollbarY, scrollbarTrackHeight;
    private int thumbHeight;
    private int dragStartMouseY;
    private float dragStartProgress;

    public TemplateChestScreen(TemplateChestMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.currentOffset = menu.getScrollOffset();
        // 标准箱子 GUI 宽度 176，高度根据内容计算
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.inventoryLabelY = this.imageHeight - 94;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        // 滑块区域：位于GUI右侧，高度与可见槽位区域相同
        int slotsStartY = topPos + 18;
        int slotsHeight = visibleRows * 18; // 108
        scrollbarX = leftPos + imageWidth; // 176
        scrollbarY = slotsStartY;
        scrollbarTrackHeight = slotsHeight;
        thumbHeight = Math.max(15, (int)((float)scrollbarTrackHeight * visibleRows / totalRows));
        thumbHeight = Mth.clamp(thumbHeight, 15, scrollbarTrackHeight);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    
        // 绘制滑块轨道背景
        graphics.fill(scrollbarX, scrollbarY, scrollbarX + 12, scrollbarY + scrollbarTrackHeight, 0xFF888888);
        // 绘制滑块按钮
        int maxOffset = totalRows - visibleRows;
        float progress = maxOffset == 0 ? 0 : (float) currentOffset / maxOffset;
        int thumbY = scrollbarY + (int)(progress * (scrollbarTrackHeight - thumbHeight));
        graphics.fill(scrollbarX, thumbY, scrollbarX + 12, thumbY + thumbHeight, 0xFFDDDDDD);
        // 边框
        graphics.fill(scrollbarX, thumbY, scrollbarX + 1, thumbY + thumbHeight, 0xFF000000);
        graphics.fill(scrollbarX + 11, thumbY, scrollbarX + 12, thumbY + thumbHeight, 0xFF000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, delta);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (mouseX >= scrollbarX && mouseX < scrollbarX + 12 && mouseY >= scrollbarY && mouseY < scrollbarY + scrollbarTrackHeight) {
            this.scrolling = true;
            this.dragStartMouseY = (int) mouseY;
            int maxOffset = totalRows - visibleRows;
            if (maxOffset > 0) {
                // 记录当前进度
                this.dragStartProgress = (float) currentOffset / maxOffset;
                // 点击轨道直接跳转（可选）
                float relative = (float) (mouseY - scrollbarY - thumbHeight / 2.0) / (scrollbarTrackHeight - thumbHeight);
                relative = Mth.clamp(relative, 0, 1);
                int newOffset = Math.round(relative * maxOffset);
                if (newOffset != currentOffset) {
                    currentOffset = newOffset;
                    sendScrollPacket(currentOffset);
                }
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling) {
            int deltaY = (int) mouseY - this.dragStartMouseY;
            int maxOffset = totalRows - visibleRows;
            if (maxOffset > 0) {
                float progress = this.dragStartProgress + (float) deltaY / (scrollbarTrackHeight - thumbHeight);
                progress = Mth.clamp(progress, 0, 1);
                int newOffset = Math.round(progress * maxOffset);
                if (newOffset != currentOffset) {
                    currentOffset = newOffset;
                    sendScrollPacket(currentOffset);
                }
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
    if (this.isHovering(0, 0, this.imageWidth, this.imageHeight, mouseX, mouseY)) {
        int newOffset = currentOffset - (int) scrollDelta;
        newOffset = Math.max(0, Math.min(totalRows - visibleRows, newOffset));
            if (newOffset != currentOffset) {
                currentOffset = newOffset;
                TemplateChestEntity be = menu.getBlockEntity();
                if (be != null) {
                    RegistryNetwork.CHANNEL.sendToServer(new ScrollChestPacket(newOffset, be.getBlockPos()));
                }
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollDelta);
    }

    private void sendScrollPacket(int newOffset) {
        TemplateChestEntity be = menu.getBlockEntity();
        if (be != null) {
            RegistryNetwork.CHANNEL.sendToServer(new ScrollChestPacket(newOffset, be.getBlockPos()));
        }
    }
}

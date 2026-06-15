package com.yueyingiop.goodworker.mixin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.yueyingiop.goodworker.client.screen.ChestPopupWindow;
import com.yueyingiop.goodworker.client.screen.IChestAccessoryScreen;
import com.yueyingiop.goodworker.network.RegistryNetwork;
import com.yueyingiop.goodworker.network.RequestNearbyChestsPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(SmithingScreen.class)
public class SmithingScreenMixin extends ItemCombinerScreen<SmithingMenu>  implements IChestAccessoryScreen {
    @Shadow
    @Nullable
    private ArmorStand armorStandPreview;
    
    private static final ResourceLocation SMITHING_LOCATION = ResourceLocation.parse("textures/gui/container/smithing.png");
    public SmithingScreenMixin(SmithingMenu p_99290_, Inventory p_99291_, Component p_99292_) {
        super(p_99290_, p_99291_, p_99292_, SMITHING_LOCATION);
    }

    @Unique
    private final Map<BlockPos, Boolean> popupVisibilityMap = new HashMap<>();
    @Unique
    public List<ChestPopupWindow> popups = new ArrayList<>();
    @Unique
    private List<Button> chestButtons = new ArrayList<>();
    @Unique
    private BlockPos workbenchPos = null;
    @Unique
    private List<BlockPos> chestPositions = new ArrayList<>();


    // @Inject(method = "init", at = @At("TAIL"))
    // private void onInit(CallbackInfo ci) 
    @Override
    protected void init() {
        popupVisibilityMap.clear();
        for (int i = 0; i < popups.size() && i < chestPositions.size(); i++) {
            popupVisibilityMap.put(chestPositions.get(i), popups.get(i).isVisible());
        }
        clearAllPopupsAndButtons();

        if (Minecraft.getInstance().player == null) return;
        // 获取锻造台位置
        BlockPos workbenchPos = null;
        var hitResult = Minecraft.getInstance().hitResult;
        if (hitResult instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = Minecraft.getInstance().level.getBlockState(pos);
            if (state.getBlock() == Blocks.SMITHING_TABLE) {
                workbenchPos = pos;
            }
        }
        if (workbenchPos == null) {
            workbenchPos = Minecraft.getInstance().player.blockPosition();
        }
        RegistryNetwork.CHANNEL.sendToServer(new RequestNearbyChestsPacket(workbenchPos));
        super.init();
    }

    /**
     * 在所有渲染之后绘制弹出窗口
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void onRender(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        for (ChestPopupWindow popup : popups) {
            popup.render(graphics, mouseX, mouseY, delta);
        }
    }

    //#region 鼠标处理
    /**
     * 处理鼠标点击（优先处理弹出窗口和按钮）
     */
    // @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    // private void onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
    //     for (ChestPopupWindow popup : popups) {
    //         if (popup.mouseClicked(mouseX, mouseY, button)) {
    //             cir.setReturnValue(true);
    //             cir.cancel();
    //             return;
    //         }
    //     }
    // }
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (ChestPopupWindow popup : popups) {
            if (popup.isVisible() && popup.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * 处理鼠标拖拽
     */
    // @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    // private void onMouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY, CallbackInfoReturnable<Boolean> cir) {
    //     GoodWorker.LOGGER.info("popups is null?" + (popups == null) + " popups size:" + popups.size());
    //     for (ChestPopupWindow popup : popups) {
    //         if (popup.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
    //             cir.setReturnValue(true);
    //             cir.cancel();
    //             return;
    //         }
    //     }
    // }
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        for (ChestPopupWindow popup : popups) {
            if (popup.isVisible() && popup.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    /**
     * 处理鼠标释放
     */
    // @Inject(method = "mouseReleased", at = @At("HEAD"))
    // private void onMouseReleased(double mouseX, double mouseY, int button, CallbackInfo ci) {
    //     for (ChestPopupWindow popup : popups) {
    //         popup.mouseReleased(mouseX, mouseY, button);
    //     }
    // }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean inPopup = false;
        for (ChestPopupWindow popup : popups) {
            popup.mouseReleased(mouseX, mouseY, button);
            if (popup.isVisible() && mouseX >= popup.getX() && mouseX <= popup.getX() + 82 && mouseY >= popup.getY() && mouseY <= popup.getY() + 76) {
                inPopup = true;
            }
        }
        if (inPopup) {
            return true; // 阻止原版处理
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    /**
     * 处理鼠标滚轮
     */
    // @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    // private void onMouseScrolled(double mouseX, double mouseY, double delta, CallbackInfoReturnable<Boolean> cir) {
    //     for (ChestPopupWindow popup : popups) {
    //         if (popup.mouseScrolled(mouseX, mouseY, delta)) {
    //             cir.setReturnValue(true);
    //             cir.cancel();
    //             return;
    //         }
    //     }
    // }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        for (ChestPopupWindow popup : popups) {
            if (popup.mouseScrolled(mouseX, mouseY, delta)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }
    //#endregion

    //#region 辅助函数
    @Override
    public void addChestPopup(ItemStack[] items, BlockPos chestPos) {
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
        int leftPos = accessor.getLeftPos();
        int topPos = accessor.getTopPos();
        int imageWidth = accessor.getImageWidth();
        int imageHeight = accessor.getImageHeight();

        // 动态计算按钮位置（右下角往左排列，每个按钮间隔 22 像素）
        int btnX = leftPos + imageWidth - 20 - (chestButtons.size() * 22);
        int btnY = topPos + imageHeight;

        // 创建按钮
        Button btn = new Button.Builder(Component.literal("C"), b -> {
        int idx = chestButtons.indexOf(b);
        if (idx >= 0 && idx < popups.size()) {
            ChestPopupWindow popup = popups.get(idx);
            // 更新弹窗位置到按钮旁边
            popup.updatePosition(b.getX(), b.getY());
            // 切换可见性
            boolean newVisible = !popup.isVisible();
            popup.setVisible(newVisible);
        }
    }).bounds(btnX, btnY, 18, 18).build();
        ((IScreenInvoker) this).invokeAddRenderableWidget(btn);
        chestButtons.add(btn);

        // 创建弹窗，默认隐藏
        int popupX = btnX - 82;
        int popupY = btnY - 76;

        // 边界检查：确保弹窗完全在屏幕内
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        popupX = Math.max(0, Math.min(popupX, screenWidth - 82));
        popupY = Math.max(0, Math.min(popupY, screenHeight - 76));

        ChestPopupWindow popup = new ChestPopupWindow(items, chestPos, popupX, popupY);
        popup.setVisible(false);
        popups.add(popup);
    }

    @Override
    public void onNearbyChestsData(List<ItemStack[]> chestsContents, List<BlockPos> positions) {
        this.chestPositions = positions; // 缓存位置
        // 清空所有弹窗和按钮
        clearAllPopupsAndButtons();
        for (int i = 0; i < chestsContents.size(); i++) {
            addChestPopup(chestsContents.get(i), positions.get(i));
        }

        // 恢复可见性
        for (int i = 0; i < popups.size() && i < positions.size(); i++) {
            BlockPos pos = positions.get(i);
            Boolean wasVisible = popupVisibilityMap.get(pos);
            if (wasVisible != null && wasVisible) {
                popups.get(i).setVisible(true);
                // 同时更新位置到对应按钮
                Button btn = chestButtons.get(i);
                popups.get(i).updatePosition(btn.getX(), btn.getY());
            }
        }
    }

    @Override
    public void updateChestSlot(BlockPos chestPos, int slotIndex, ItemStack newStack) {
        // 找到对应的弹窗并更新物品
        for (int i = 0; i < chestPositions.size(); i++) {
            if (chestPositions.get(i).equals(chestPos)) {
                if (i < popups.size()) {
                    popups.get(i).setChestItem(slotIndex, newStack);
                }
                break;
            }
        }
    }

    @Unique
    private void clearAllPopupsAndButtons() {
        // 从屏幕中移除所有按钮
        for (Button btn : chestButtons) {
            ((IScreenInvoker) this).invokeRemoveWidget(btn);
        }
        chestButtons.clear();
        popups.clear();
    }
    //#endregion

    @Shadow
    private final CyclingSlotBackground templateIcon = new CyclingSlotBackground(0);
    @Shadow
    private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(1);
    @Shadow
    private final CyclingSlotBackground additionalIcon = new CyclingSlotBackground(2);
    @Shadow
    public static final Quaternionf ARMOR_STAND_ANGLE = (new Quaternionf()).rotationXYZ(0.43633232F, 0.0F, (float)Math.PI);
    @Override
    protected void renderBg(GuiGraphics p_283264_, float p_267158_, int p_267266_, int p_266722_) {
      super.renderBg(p_283264_, p_267158_, p_267266_, p_266722_);
      this.templateIcon.render(this.menu, p_283264_, p_267158_, this.leftPos, this.topPos);
      this.baseIcon.render(this.menu, p_283264_, p_267158_, this.leftPos, this.topPos);
      this.additionalIcon.render(this.menu, p_283264_, p_267158_, this.leftPos, this.topPos);
      InventoryScreen.renderEntityInInventory(
        p_283264_, 
        this.leftPos + 141, 
        this.topPos + 75, 
        25, 
        ARMOR_STAND_ANGLE, 
        (Quaternionf)null, 
        this.armorStandPreview
    );
   }

    @Override
    protected void renderErrorIcon(GuiGraphics p_281835_, int p_283389_, int p_282634_) {
        if (this.hasRecipeError()) {
         p_281835_.blit(SMITHING_LOCATION, p_283389_ + 65, p_282634_ + 46, this.imageWidth, 0, 28, 21);
      }
    }

    private boolean hasRecipeError() {
        return this.menu.getSlot(0).hasItem() && this.menu.getSlot(1).hasItem() && this.menu.getSlot(2).hasItem() && !this.menu.getSlot(this.menu.getResultSlot()).hasItem();
    }
}

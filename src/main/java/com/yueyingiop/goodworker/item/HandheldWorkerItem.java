package com.yueyingiop.goodworker.item;

import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.yueyingiop.goodworker.item.render.HandheldWorkerItemRender;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

@SuppressWarnings("deprecation")
public class HandheldWorkerItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final String itemId;
    public static final String TAG_BLOCK_ID = "HandheldBlockId";
    private static final String TAG_BLOCK_X = "HandheldBlockX";
    private static final String TAG_BLOCK_Y = "HandheldBlockY";
    private static final String TAG_BLOCK_Z = "HandheldBlockZ";
    private static final String TAG_DIMENSION = "HandheldDimension";
    private static final String TAG_IS_VIRTUAL = "HandheldVirtual";

    @Nullable
    private MenuConstructor menuConstructor;

    public HandheldWorkerItem(String itemId, Properties properties, @Nullable MenuConstructor menuConstructor) {
        super(properties);
        this.menuConstructor = menuConstructor;
        this.itemId = itemId;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        
        if (stack.getTag() != null && stack.getTag().contains(TAG_BLOCK_ID)) {
            tooltip.add(Component.translatable(
                "tooltip.item.handheld_table.bound_block",
                ForgeRegistries.BLOCKS.getValue(ResourceLocation.tryParse(stack.getTag().getString(TAG_BLOCK_ID))).getName()
        ));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        // ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(itemStack.getItem());
        // System.out.println("当前物品:" +registryName.getNamespace() + ":" + registryName.getPath());

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            // 打开固定菜单
            if (this.menuConstructor != null && itemStack.getItem() != RegistryItems.HANDHELD_TABLE.get()) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                    this.menuConstructor,
                    itemStack.getHoverName()
                ));
            }
            
            CompoundTag tag = itemStack.getTag();

            // 潜行时：覆盖绑定
            if (player.isCrouching()) {
                bindBlock(player, level, itemStack);
                return InteractionResultHolder.consume(itemStack); // 阻止方块交互
            } 
            // 尝试打开绑定的方块菜单
            else if (tag != null && tag.contains(TAG_BLOCK_ID)) {
                return openBlockMenu(player, level, tag, itemStack, hand);
            }
        }
        return InteractionResultHolder.pass(itemStack);
    }

    //#region 交互处理
    /**
     * 绑定方块
     * @param player 玩家
     * @param level 世界
     * @param itemStack 玩家物品
     * @return
    */
    @Nullable
    private void bindBlock(Player player, Level level, ItemStack itemStack) { 
        HitResult hitResult = player.pick(5.0D, 0.0F, false);
        if (!(hitResult instanceof BlockHitResult blockHit) || hitResult.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.translatable("tooltip.item.handheld_table.click_detection"), true);
            return;
        }

        BlockPos pos = blockHit.getBlockPos();
        Block block = level.getBlockState(pos).getBlock();
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
        if (blockId == null) {
            player.displayClientMessage(Component.translatable("tooltip.item.handheld_table.register_detection"), true);
            return;
        }

        // 判断是否为“有实体菜单”的方块
        boolean hasEntityMenu = false;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) { // 旧方法 be instanceof MenuProvider
            hasEntityMenu = true;
        }

        CompoundTag tag = itemStack.getOrCreateTag();
        tag.putString(TAG_BLOCK_ID, blockId.toString());
        
        if (hasEntityMenu || block == Blocks.ENCHANTING_TABLE || block == Blocks.ENDER_CHEST) {
            // 存储坐标和维度，用于打开真实实体
            tag.putInt(TAG_BLOCK_X, pos.getX());
            tag.putInt(TAG_BLOCK_Y, pos.getY());
            tag.putInt(TAG_BLOCK_Z, pos.getZ());
            tag.putString(TAG_DIMENSION, level.dimension().location().toString());
            tag.putBoolean(TAG_IS_VIRTUAL, false);
            // player.displayClientMessage(Component.literal("已绑定 " + block.getName().getString() + " 于 [" + pos.toShortString() + "]"), true);
            player.displayClientMessage(
                Component.translatable(
                    "tooltip.item.handheld_table.bind", 
                    block.getName().getString(), 
                    pos.toShortString()
                ), 
                true
            );
        } else {
            // 仅存储注册名，虚拟菜单
            tag.remove(TAG_BLOCK_X);
            tag.remove(TAG_BLOCK_Y);
            tag.remove(TAG_BLOCK_Z);
            tag.remove(TAG_DIMENSION);
            tag.putBoolean(TAG_IS_VIRTUAL, true);
            // player.displayClientMessage(Component.literal("已学习 " + block.getName().getString()), true);
            player.displayClientMessage(
                Component.translatable(
                    "tooltip.item.handheld_table.learn", 
                    block.getName().getString()
                ), 
                true
            );
        }
    }

    /**
     * 尝试打开绑定的方块菜单
     * @param player 玩家
     * @param level 世界
     * @param tag 标签
     * @param itemStack 物品栈
     * @return 交互结果
    */
    @Nullable
    private InteractionResultHolder<ItemStack> openBlockMenu(
        Player player, 
        Level level, 
        CompoundTag tag, 
        ItemStack itemStack, 
        InteractionHand hand
    ) { 
        boolean isVirtual = tag.getBoolean(TAG_IS_VIRTUAL);
        String blockIdStr = tag.getString(TAG_BLOCK_ID);
        ResourceLocation blockId = ResourceLocation.tryParse(blockIdStr);
        if (blockId == null) {
            return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.invalid"));
        }

        Block block = ForgeRegistries.BLOCKS.getValue(blockId);
        if (block == null) {
            return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.not_exist"));
        }

        MenuProvider provider = null;

        if (!isVirtual) {
            // 真实实体模式：需要坐标和维度匹配
            if (!tag.contains(TAG_BLOCK_X) || !tag.contains(TAG_DIMENSION)) {
                return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.incomplete"));
            }
            ResourceLocation dimId = ResourceLocation.tryParse(tag.getString(TAG_DIMENSION));
            if (dimId == null || !level.dimension().location().equals(dimId)) {
                return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.cross_dimension"));
            }
            int x = tag.getInt(TAG_BLOCK_X);
            int y = tag.getInt(TAG_BLOCK_Y);
            int z = tag.getInt(TAG_BLOCK_Z);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isLoaded(pos)) {
                return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.not_loaded"));
            }
            
            
            BlockState state = level.getBlockState(pos);
            // 构造一个命中结果（方向用 UP 即可，位置取方块中心）
            BlockHitResult hitResult = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
            InteractionResult result = state.use(level, player, hand, hitResult);
            if (result.consumesAction()) {
                return InteractionResultHolder.consume(itemStack);
            } else {
                return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.no_menu"));
            }
        } else {
            // 虚拟模式：创建虚拟菜单（使用ContainerLevelAccess.NULL）
            provider = createVirtualMenuProvider(block, level);
            if (provider == null) {
                return clearBinding(player, itemStack, Component.translatable("tooltip.item.handheld_table.unbind.not_supported"));
            }
        }

        player.openMenu(provider);
        return InteractionResultHolder.consume(itemStack);
    }

    /**
     * 获取方块对应的MenuProvider
     * @param level 世界
     * @param pos 方块坐标
     * @return MenuProvider
     */
    @Nullable
    private MenuProvider getMenuProviderFromWorld(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof MenuProvider provider) return provider;
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        return block.getMenuProvider(state, level, pos);
    }

    /**
     * 为无实体菜单的方块创建虚拟 MenuProvider（使用 ContainerLevelAccess.NULL）
     * 支持原版工作台、锻造台、切石机、制图台、织布机、砂轮、附魔台、铁砧等
     */
    @Nullable
    private MenuProvider createVirtualMenuProvider(Block block, Level level) {
        return block.getMenuProvider(block.defaultBlockState(), level, BlockPos.ZERO);
    }

    /**
     * 清除绑定数据并提示
     */
    @Nullable
    private InteractionResultHolder<ItemStack> clearBinding(Player player, ItemStack stack, MutableComponent message) {
        // ((ServerPlayer) player).displayClientMessage(Component.literal(message + "，已清除nbt"), true);
        ((ServerPlayer) player).displayClientMessage(
            Component.translatable("tooltip.item.handheld_table.unbind", message),
             true
        );
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(TAG_BLOCK_ID);
            tag.remove(TAG_BLOCK_X);
            tag.remove(TAG_BLOCK_Y);
            tag.remove(TAG_BLOCK_Z);
            tag.remove(TAG_DIMENSION);
            tag.remove(TAG_IS_VIRTUAL);
        }
        return InteractionResultHolder.consume(stack);
    }
    //#endregion

    //#region geckolib
    /**
     * 核心动画逻辑：定义动画状态机
     * - 来自于geckolib
     * @param controllers - 动画控制器注册器 
    */ 
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::handleAnimations));
    }

    // 创建一个RawAnimation对象，用于定义物品的闲置动画
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation");

    /**
     * 处理动画状态
     * - 来自于geckolib
     * @param state - 动画状态
     * @return - 播放状态
    */
    private <T extends GeoItem> PlayState handleAnimations(AnimationState<T> state) {
        if (state.getController().getAnimationState() == AnimationController.State.STOPPED) {
            state.getController().setAnimation(IDLE);
        }
        return PlayState.CONTINUE;
    }
    
    @Override
    /**
     * 获取动画实例缓存
     * - 来自于geckolib
     * @return - 动画实例缓存
    */
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    } 

    /**
     * 获取当前tick
     * - 来自于geckolib
     * @param ItemStack - 物品栈
     * @return - 当前tick
    */ 
    @Override
    public double getTick(Object ItemStack) {
        return RenderUtils.getCurrentTick();
    }
    
    /**
     * 初始化客户端扩展
     * - 来自于geckolib
     * @param consumer - 客户端扩展消费者
     * @return - 无返回值
    */
    @Override
    public void initializeClient(@Nonnull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HandheldWorkerItemRender renderer;
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new HandheldWorkerItemRender();
                }
                return this.renderer;
            }

        });
    }
    //#endregion

    /**
     * 获取物品ID
     * - 自定义
     * @return - 物品ID字符串
    */
    public String getItemId(){
        return itemId;
    }
}
package com.yueyingiop.goodworker.jei;

import java.util.ArrayList;
import java.util.List;

import com.yueyingiop.goodworker.GoodWorker;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

@SuppressWarnings({"deprecation"})
@JeiPlugin
public class JeiTooltipPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "jei_tooltip");
    
    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }
    
    @Override
    public void registerRecipes(IRecipeRegistration registration) {

        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            ItemStack stack = new ItemStack(item);
            List<Component> tooltipLines = new ArrayList<>();
            
            // 添加物品本身的描述 (tooltip.item.*)
            addItemTooltip(stack, tooltipLines);

            // 如果该物品对应一个方块，添加方块的描述 (tooltip.block.*)
            addBlockTooltip(stack, tooltipLines);
            // GoodWorker.LOGGER.info("[GoodWorker DEBUG] Adding tooltip for item: " + stack.getItem().getDescription());
            // GoodWorker.LOGGER.info("[GoodWorker DEBUG] tooltipLines: " + tooltipLines);

            if (!tooltipLines.isEmpty()) {
                // 将多行文本添加到 JEI 信息区域
                registration.addIngredientInfo(
                    stack, 
                    VanillaTypes.ITEM_STACK, 
                    tooltipLines.toArray(new Component[0])
                );
            }
        }
    }

    private void addItemTooltip(ItemStack stack, List<Component> tooltip) {
        ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (registryName == null) return;

        String baseKey = "tooltip.item." + registryName.getNamespace() + "." + registryName.getPath();
        collectTooltipLines(baseKey, tooltip);
    }

    private void addBlockTooltip(ItemStack stack, List<Component> tooltip) {
        Item item = stack.getItem();
        Block block = BuiltInRegistries.BLOCK.get(ForgeRegistries.ITEMS.getKey(item));
        if (block == null || block == Blocks.AIR) return;

        ResourceLocation blockRegistryName = ForgeRegistries.BLOCKS.getKey(block);
        if (blockRegistryName == null) return;

        String baseKey = "tooltip.block." + blockRegistryName.getNamespace() + "." + blockRegistryName.getPath();
        collectTooltipLines(baseKey, tooltip);
    }

    private void collectTooltipLines(String baseKey, List<Component> tooltip) {
        int line = 1;
        while (true) {
            String key = baseKey + ".line" + line;
            Component lineComponent = Component.translatable(key);
            if (lineComponent.getString().equals(key)) {
                break;
            }
            tooltip.add(lineComponent);
            line++;
        }
    }
}

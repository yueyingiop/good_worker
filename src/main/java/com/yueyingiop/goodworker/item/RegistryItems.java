package com.yueyingiop.goodworker.item;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.block.RegistryBlocks;

import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryItems {
    public static final DeferredRegister<Item> ITEMS = 
        DeferredRegister.create(ForgeRegistries.ITEMS, GoodWorker.MODID);


    public static final RegistryObject<Item> HANDHELD_CRAFTING_TABLE = 
        ITEMS.register("handheld_crafting_table", () -> new HandheldWorkerItem(
            "handheld_crafting_table",
            new Item.Properties().stacksTo(1),
            (id, inv, p) -> {
                return new CraftingMenu(id, inv);
            }
        ));

    public static final RegistryObject<Item> HANDHELD_SMITHING_TABLE = 
        ITEMS.register("handheld_smithing_table", () -> new HandheldWorkerItem(
            "handheld_smithing_table",
            new Item.Properties().stacksTo(1),
            (id, inv, p) -> {
                return new SmithingMenu(id, inv);
            }
        ));
    public static final RegistryObject<Item> HANDHELD_TABLE = 
        ITEMS.register("handheld_table", () -> new HandheldWorkerItem(
            "handheld_table",
            new Item.Properties().stacksTo(1),
            null
        ));

    public static final RegistryObject<Item> TEMPLATE_CHEST = 
        ITEMS.register("template_chest", () -> new BlockItem(
            RegistryBlocks.TEMPLATE_CHEST.get(),
            new Item.Properties()
        ));

    public static final RegistryObject<Item> NON_COFFEE = 
        ITEMS.register("non_coffee", () -> new DollBlockItem(
            RegistryBlocks.NON_COFFEE_DOLL.get(),
            new Item.Properties()
        ));
}

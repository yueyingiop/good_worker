package com.yueyingiop.goodworker.client.menu;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, GoodWorker.MODID);

    public static final RegistryObject<MenuType<TemplateChestMenu>> TEMPLATE_CHEST =
        MENU_TYPES.register(
            "template_chest", 
            () -> IForgeMenuType.create((windowId, inv, data) -> new TemplateChestMenu(windowId, inv, data))
        );
}

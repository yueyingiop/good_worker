package com.yueyingiop.goodworker.handler;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.item.RegistryItems;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoodWorker.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TabEventHandler {

    @SubscribeEvent
    public static void onTabInit(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(RegistryItems.HANDHELD_TABLE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(RegistryItems.TEMPLATE_CHEST.get());
        }
    }
}

package com.yueyingiop.goodworker.datagen;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoodWorker.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var existingFileHelper = event.getExistingFileHelper();
        var pack = generator.getPackOutput();

        generator.addProvider(event.includeClient(), new BlockModelGenerator(pack, existingFileHelper));
        generator.addProvider(event.includeClient(), new BlockStateGenerator(pack, existingFileHelper));
    }
}

package com.yueyingiop.goodworker;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.yueyingiop.goodworker.block.RegistryBlocks;
import com.yueyingiop.goodworker.block.entity.RegistryBlockEntities;
import com.yueyingiop.goodworker.client.menu.RegistryMenuTypes;
import com.yueyingiop.goodworker.item.RegistryItems;
import com.yueyingiop.goodworker.network.RegistryNetwork;
import com.yueyingiop.goodworker.recipes.RegistryRecipe;
import com.yueyingiop.goodworker.sound.RegistrySounds;

@Mod(GoodWorker.MODID)
public class GoodWorker
{
    public static final String MODID = "goodworker";
    public static final Logger LOGGER = LogManager.getLogger(GoodWorker.MODID);

    // 创造物品栏
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    // public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("material_tab", () -> CreativeModeTab.builder()
    //     .withTabsBefore(CreativeModeTabs.COMBAT)
    //     .title(Component.translatable("itemGroup.uf_ms"))
    //     .icon(() -> )
    //     .displayItems((parameters, output) -> {

    //     })
    //     .build()
    // );

    public GoodWorker(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        CREATIVE_MODE_TABS.register(modEventBus);
        RegistryMenuTypes.MENU_TYPES.register(modEventBus);
        RegistryBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        RegistryBlocks.BLOCKS.register(modEventBus);
        RegistryItems.ITEMS.register(modEventBus);
        RegistryRecipe.RECIPE_SERIALIZERS.register(modEventBus);
        RegistrySounds.SOUND_EVENTS.register(modEventBus);

        
        RegistryNetwork.registerNetwork();
        MinecraftForge.EVENT_BUS.register(this);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

}

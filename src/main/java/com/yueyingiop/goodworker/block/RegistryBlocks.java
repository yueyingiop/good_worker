package com.yueyingiop.goodworker.block;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.sound.RegistrySounds;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryBlocks {
    public static final DeferredRegister<Block> BLOCKS = 
        DeferredRegister.create(ForgeRegistries.BLOCKS, GoodWorker.MODID);

    public static final RegistryObject<Block> TEMPLATE_CHEST = 
        BLOCKS.register(
            "template_chest", 
            () -> new TemplateChestBlock(Block.Properties.of().strength(2.5F))
        );

    public static final RegistryObject<Block> NON_COFFEE_DOLL = 
        BLOCKS.register(
            "non_coffee", 
            () -> new DollBlock(RegistrySounds.MIAO.get())
        );
}

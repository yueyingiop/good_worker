package com.yueyingiop.goodworker.block.entity;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.block.RegistryBlocks;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GoodWorker.MODID);

    public static final RegistryObject<BlockEntityType<TemplateChestEntity>> TEMPLATE_CHEST =
        BLOCK_ENTITIES.register("template_chest", () -> BlockEntityType.Builder.of(
            TemplateChestEntity::new,
            RegistryBlocks.TEMPLATE_CHEST.get()
        ).build(null));
}

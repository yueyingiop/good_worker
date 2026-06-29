package com.yueyingiop.goodworker.datagen;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.block.DollBlock;
import com.yueyingiop.goodworker.block.RegistryBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockStateGenerator extends BlockStateProvider {
    public BlockStateGenerator(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, GoodWorker.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (var block : RegistryBlocks.BLOCKS.getEntries()) {
            if (block.get() instanceof DollBlock dollBlock) {
                generateDollVariants(dollBlock);
            }
        }
    }

    /**
     * 为拥有 ROTATION_16 属性的方块生成完整的 variants
     * @param block 必须含有 BlockStateProperties.ROTATION_16
     */
    private void generateDollVariants(Block block) {
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
        if (key == null) return;

        this.getVariantBuilder(block).forAllStates(state -> {
            int rotation = state.getValue(BlockStateProperties.ROTATION_16);
            ModelFile model = models().getExistingFile(modLoc("doll/%s/dool_%d".formatted(key.getPath(), rotation)));
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .build();
        });
    }
}

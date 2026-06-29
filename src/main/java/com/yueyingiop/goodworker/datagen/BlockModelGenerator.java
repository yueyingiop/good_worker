package com.yueyingiop.goodworker.datagen;

import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.block.DollBlock;
import com.yueyingiop.goodworker.block.RegistryBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraftforge.client.model.generators.BlockModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.util.TransformationHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockModelGenerator extends BlockModelProvider {

    public BlockModelGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, GoodWorker.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (var block : RegistryBlocks.BLOCKS.getEntries()) {
            if (block.get() instanceof DollBlock dollBlock) {
                doll(dollBlock);
            }
        }
    }

    private void doll(Block block) {
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
        ResourceLocation parent = modLoc("block/%s".formatted(key.getPath()));
        int max = RotationSegment.getMaxSegmentIndex();

        for (int i = 0; i <= max; i++) {
            ResourceLocation file = modLoc("doll/%s/dool_%d".formatted(key.getPath(), i));
            withExistingParent(file.toString(), parent)
                    .rootTransforms()
                    .origin(TransformationHelper.TransformOrigin.CENTER)
                    .rotation(0, -i * 22.5f, 0, true)
                    .end();
        }
    }
}

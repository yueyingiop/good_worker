package com.yueyingiop.goodworker.recipes;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = 
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GoodWorker.MODID);

    public static final RegistryObject<RecipeSerializer<?>> CUSTOM_SHAPED =
        RECIPE_SERIALIZERS.register(
            "custom_shaped",
            CustomShapedRecipe.Serializer::new
        );
}

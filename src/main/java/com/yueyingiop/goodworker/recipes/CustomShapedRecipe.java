package com.yueyingiop.goodworker.recipes;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

@SuppressWarnings({"unused"})
public class CustomShapedRecipe extends ShapedRecipe {

    private final NonNullList<Ingredient> ingredients;
    private final NonNullList<CompoundTag> nbtRequirements;

    public CustomShapedRecipe(
        ResourceLocation id, 
        String group, 
        CraftingBookCategory category,
        int width, 
        int height, 
        NonNullList<Ingredient> ingredients, 
        ItemStack result,
        NonNullList<CompoundTag> nbtRequirements
    ) {
        super(id, group, category, width, height, ingredients, result);
        this.ingredients = ingredients;
        this.nbtRequirements = nbtRequirements;
    }

    @Override
    public boolean matches(@Nonnull CraftingContainer container, @Nonnull Level level) {
        if (!super.matches(container, level)) return false;
        
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stackInSlot  = container.getItem(i);
            CompoundTag requiredNbt = i < nbtRequirements.size() ? nbtRequirements.get(i) : null;

            // 如果这个位置有NBT要求
            if (requiredNbt != null && !requiredNbt.isEmpty()) {
                CompoundTag stackNbt = stackInSlot.getTag();
                // 检查每个必需的NBT标签
                for (String key : requiredNbt.getAllKeys()) {
                    if (stackNbt == null || !stackNbt.contains(key)) {
                        return false; // 缺少必需的NBT标签
                    }
                    
                    // 比较NBT值
                    if (!nbtTagsEqual(requiredNbt.get(key), stackNbt.get(key))) {
                        return false; // NBT值不匹配
                    }
                }
            }
        }

        return true;
    }

    private boolean nbtTagsEqual(Tag tag1, Tag tag2) {
        if (tag1 == null && tag2 == null) return true;
        if (tag1 == null || tag2 == null) return false;
        return tag1.equals(tag2);
    }


    public static class Serializer implements RecipeSerializer<CustomShapedRecipe> {

        @Override
        public @NotNull CustomShapedRecipe fromJson(@Nonnull ResourceLocation recipeId, @Nonnull JsonObject json) {
            String group = GsonHelper.getAsString(json, "group", "");

            CraftingBookCategory category = CraftingBookCategory.CODEC.byName(GsonHelper.getAsString(json, "category", null), CraftingBookCategory.MISC);
            JsonArray patternArray = GsonHelper.getAsJsonArray(json, "pattern");
            if (patternArray.size() == 0) {
                throw new JsonParseException("Invalid pattern: empty pattern not allowed");
            }

            String[] pattern = new String[patternArray.size()];
            for(int i = 0; i < patternArray.size(); ++i) {
                String line = GsonHelper.convertToString(patternArray.get(i), "pattern[" + i + "]");
                if (i > 0 && pattern[0].length() != line.length()) {
                    throw new JsonParseException("Invalid pattern: each row must be the same width");
                }
                pattern[i] = line;
            }

            int width = pattern[0].length();
            int height = pattern.length;

            JsonObject key = GsonHelper.getAsJsonObject(json, "key");
            NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
            NonNullList<CompoundTag> nbtRequirements = NonNullList.withSize(width * height, new CompoundTag());

            for(String keyChar : key.keySet()) {
                if (keyChar.length() != 1) {
                    throw new JsonParseException("Invalid key entry: '" + keyChar + "' is an invalid symbol (must be 1 character only).");
                }
                
                JsonObject ingredientJson = GsonHelper.getAsJsonObject(key, keyChar);
                Ingredient ingredient;
                if (ingredientJson.has("nbt")) {
                    try {
                        // 创建包含 NBT 的 ItemStack 来构建 Ingredient
                        ItemStack stack = ShapedRecipe.itemStackFromJson(ingredientJson);
                        ingredient = Ingredient.of(stack);
                    } catch (Exception e) {
                        // 如果失败，回退到普通 Ingredient
                        ingredient = Ingredient.fromJson(ingredientJson, false);
                    }
                } else {
                    ingredient = Ingredient.fromJson(ingredientJson, false);
                }
                
                // 解析NBT（如果存在）
                CompoundTag nbt = new CompoundTag();
                if (ingredientJson.has("nbt")) {
                    try {
                        String nbtString = ingredientJson.get("nbt").getAsString();
                        nbt = TagParser.parseTag(nbtString);
                    } catch (CommandSyntaxException e) {
                        throw new JsonParseException("Invalid NBT data for key '" + keyChar + "': " + e.getMessage());
                    }
                }
                
                // 将符号映射到配方网格
                for(int i = 0; i < height; ++i) {
                    for(int j = 0; j < width; ++j) {
                        if (pattern[i].charAt(j) == keyChar.charAt(0)) {
                            int index = j + i * width;
                            ingredients.set(index, ingredient);
                            nbtRequirements.set(index, nbt);
                        }
                    }
                }
            }

            JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
            ItemStack result = ShapedRecipe.itemStackFromJson(resultJson);
            return new CustomShapedRecipe(recipeId, group, category, width, height, ingredients, result, nbtRequirements);
        }

        @Override
        public CustomShapedRecipe fromNetwork(@Nonnull ResourceLocation recipeId, @Nonnull FriendlyByteBuf buffer) {
            // 网络序列化
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int width = buffer.readVarInt();
            int height = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
            
            for(int i = 0; i < ingredients.size(); ++i) {
                ingredients.set(i, Ingredient.fromNetwork(buffer));
            }

            NonNullList<CompoundTag> nbtRequirements = NonNullList.withSize(width * height, new CompoundTag());
            for(int i = 0; i < nbtRequirements.size(); ++i) {
                nbtRequirements.set(i, buffer.readNbt());
            }
            
            ItemStack result = buffer.readItem();
            return new CustomShapedRecipe(recipeId, group, category, width, height, ingredients, result, nbtRequirements);
        }

        @Override
        public void toNetwork(@Nonnull FriendlyByteBuf buffer, @Nonnull CustomShapedRecipe recipe) {
            // 网络反序列化
            buffer.writeUtf(recipe.getGroup());
            buffer.writeEnum(recipe.category());
            buffer.writeVarInt(recipe.getWidth());
            buffer.writeVarInt(recipe.getHeight());
            
            for(Ingredient ingredient : recipe.getIngredients()) {
                ingredient.toNetwork(buffer);
            }

            for(CompoundTag nbt : recipe.nbtRequirements) {
                buffer.writeNbt(nbt);
            }
            
            buffer.writeItem(recipe.getResultItem(null));
        }
    }

}

package com.yueyingiop.goodworker.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

@SuppressWarnings({"deprecation"})
public class LootReplacementParser {
    // 匹配器接口：判断物品是否匹配规则中的 dropItem
    public interface ItemMatcher {
        boolean matches(Item item);
    }

    // 匹配单个物品
    public static class SingleItemMatcher implements ItemMatcher {
        private final Item item;

        public SingleItemMatcher(Item item) {
            this.item = item;
        }

        @Override
        public boolean matches(Item other) {
            return this.item == other;
        }

        public Item getItem() {
            return item;
        }
    }

    // 匹配一个标签
    public static class TagMatcher implements ItemMatcher {
        private final TagKey<Item> tag;
        private List<Item> cachedItems = null; // 缓存标签中的物品列表

        public TagMatcher(TagKey<Item> tag) {
            this.tag = tag;
        }

        @Override
        public boolean matches(Item item) {
            return item.builtInRegistryHolder().is(tag);
        }

        public List<Item> getItems() {
            if (cachedItems == null) {
                // 从标签中收集所有物品
                cachedItems = ForgeRegistries.ITEMS.tags().getTag(tag).stream()
                        .collect(Collectors.toList());
            }
            return cachedItems;
        }

        public Item getRandomItem(Random random) {
            List<Item> items = getItems();
            if (items.isEmpty()) return null;
            return items.get(random.nextInt(items.size()));
        }
    }

    public static class ReplacementRule {
        public final List<ItemMatcher> dropMatchers;
        public final List<ItemMatcher> replacementMatchers;

        public ReplacementRule(List<ItemMatcher> dropMatchers, List<ItemMatcher> replacementMatchers) {
            this.dropMatchers = dropMatchers;
            this.replacementMatchers = replacementMatchers;
        }

        public boolean isValid() {
            return !dropMatchers.isEmpty() && replacementMatchers != null;
        }
    }

    public final List<ReplacementRule> rules = new ArrayList<>();

    public LootReplacementParser(List<? extends String> rawRules) {
        for (String raw : rawRules) {
            ReplacementRule rule = parseSingleRule(raw);
            if (rule != null && rule.isValid()) {
                rules.add(rule);
            }
        }
    }

    private ReplacementRule parseSingleRule(String raw) {
        String[] parts = raw.split("\\|");
        if (parts.length != 2) {
            GoodWorker.LOGGER.warn("Invalid loot replacement rule (must contain '|'): {}", raw);
            return null;
        }

        String dropPart = parts[0].trim();
        String replacePart = parts[1].trim();

        if (!dropPart.startsWith("dropItem=")) {
            GoodWorker.LOGGER.warn("Invalid drop part (must start with 'dropItem='): {}", raw);
            return null;
        }
        if (!replacePart.startsWith("replacementItem=")) {
            GoodWorker.LOGGER.warn("Invalid replacement part (must start with 'replacementItem='): {}", raw);
            return null;
        }

        String dropValue = dropPart.substring("dropItem=".length()).trim();
        String replaceValue = replacePart.substring("replacementItem=".length()).trim();

        List<ItemMatcher> dropMatchers = parseItemMatchers(dropValue, true);
        if (dropMatchers.isEmpty()) {
            GoodWorker.LOGGER.warn("No valid drop items in: {}", raw);
            return null;
        }

        List<ItemMatcher> replacementMatchers = parseItemMatchers(replaceValue, false);
        // 允许 replacementMatchers 为空（表示移除）

        return new ReplacementRule(dropMatchers, replacementMatchers);
    }

    /**
     * 解析物品列表（支持物品 ID 和标签）
     * @param value 原始字符串，如 "minecraft:stick,#minecraft:planks"
     * @param isDrop 是否为掉落匹配（true）还是替换匹配（false），仅用于日志区分
     * @return 匹配器列表
     */
    private List<ItemMatcher> parseItemMatchers(String value, boolean isDrop) {
        List<ItemMatcher> matchers = new ArrayList<>();
        String[] items = value.split(",");
        for (String itemStr : items) {
            itemStr = itemStr.trim();
            if (itemStr.isEmpty()) continue;

            if (itemStr.startsWith("#")) {
                // 标签
                String tagName = itemStr.substring(1);
                ResourceLocation tagId = ResourceLocation.tryParse(tagName);
                if (tagId == null) {
                    GoodWorker.LOGGER.warn("Invalid tag name: {}", tagName);
                    continue;
                }
                TagKey<Item> tag = TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), tagId);
                matchers.add(new TagMatcher(tag));
            } else {
                // 单个物品
                ResourceLocation itemId = ResourceLocation.tryParse(itemStr);
                if (itemId == null) {
                    GoodWorker.LOGGER.warn("Invalid item ID: {}", itemStr);
                    continue;
                }
                Item item = ForgeRegistries.ITEMS.getValue(itemId);
                if (item == null) {
                    GoodWorker.LOGGER.warn("Unknown item: {}", itemStr);
                    continue;
                }
                matchers.add(new SingleItemMatcher(item));
            }
        }
        return matchers;
    }

    /**
     * 根据掉落物品获取对应的替换物品匹配器列表
     * @param dropItem 要检查的物品
     * @return 替换物品匹配器列表（可能为空），如果没有匹配则返回 null
     */
    public List<ItemMatcher> getReplacementForItem(Item dropItem) {
        for (ReplacementRule rule : rules) {
            for (ItemMatcher matcher : rule.dropMatchers) {
                if (matcher.matches(dropItem)) {
                    return rule.replacementMatchers;
                }
            }
        }
        return null;
    }

    /**
     * 从匹配器中获取一个具体的物品（用于替换掉落）
     * @param matcher 匹配器（可能是 SingleItemMatcher 或 TagMatcher）
     * @param random 随机数源
     * @return 物品实例，如果无法获取则返回 null
     */
    public static Item getRandomItemFromMatcher(ItemMatcher matcher, Random random) {
        if (matcher instanceof SingleItemMatcher) {
            return ((SingleItemMatcher) matcher).getItem();
        } else if (matcher instanceof TagMatcher) {
            return ((TagMatcher) matcher).getRandomItem(random);
        }
        return null;
    }

    public List<ReplacementRule> getAllRules() {
        return rules;
    }
}

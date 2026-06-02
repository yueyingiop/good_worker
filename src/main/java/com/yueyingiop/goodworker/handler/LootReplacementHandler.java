package com.yueyingiop.goodworker.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.yueyingiop.goodworker.Config;
import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.util.LootReplacementParser;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoodWorker.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LootReplacementHandler {
    private static final Random RANDOM = new Random();

    // 每次事件重新解析配置（确保修改配置文件后即时生效）
    private static LootReplacementParser getParser() {
        return new LootReplacementParser(Config.LOOTS.get());
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!Config.DROP_CONVERT.get()) return;

        
        LootReplacementParser parser = getParser();
        List<ItemEntity> newDrops = new ArrayList<>();

        for (ItemEntity entity : event.getDrops()) {
            ItemStack stack = entity.getItem();
            Item dropItem = stack.getItem();

            List<LootReplacementParser.ItemMatcher> replacementMatchers = parser.getReplacementForItem(dropItem);
            if (replacementMatchers == null) {
                // 不匹配规则，保留原掉落物
                newDrops.add(entity);
                continue;
            }

            // 匹配成功，原掉落物不加入 newDrops（即移除）
            if (replacementMatchers.isEmpty()) {
                // 替换列表为空 -> 不掉落任何东西
                continue;
            }

            // 从替换列表中随机选择一个匹配器
            LootReplacementParser.ItemMatcher chosenMatcher = replacementMatchers.get(RANDOM.nextInt(replacementMatchers.size()));
            Item replacementItem = LootReplacementParser.getRandomItemFromMatcher(chosenMatcher, RANDOM);
            if (replacementItem == null || replacementItem.getDefaultInstance().isEmpty()) {
                continue;
            }

            ItemStack newStack = new ItemStack(replacementItem, stack.getCount());
            ItemEntity newEntity = new ItemEntity(
                    event.getEntity().level(),
                    entity.getX(), entity.getY(), entity.getZ(),
                    newStack
            );
            newEntity.setDefaultPickUpDelay();
            newDrops.add(newEntity);
        }

        // 清空原掉落列表并替换为新列表
        event.getDrops().clear();
        event.getDrops().addAll(newDrops);
    }
}

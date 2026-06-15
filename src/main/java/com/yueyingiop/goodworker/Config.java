package com.yueyingiop.goodworker;

import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber(modid = GoodWorker.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final IntValue BASIN_TANK_FLUID_COUNT;
    public static final IntValue BASIN_TANK_CAPACITY;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DROP_CONVERT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> LOOTS;
    public static final BooleanValue FLARE;

    static { 
        //#region Basin
        BUILDER.push("Basin");
        BASIN_TANK_FLUID_COUNT = BUILDER
            .comment("工作盆可以装载几种流体")
            .comment("How many types of fluid can the basin hold")
            .defineInRange("basin_tank_fluid_count", 4, 1, 32);

        BASIN_TANK_CAPACITY = BUILDER
            .comment("工作盆的每种流体容量(mB)")
            .comment("Capacity of each fluid in the basin")
            .defineInRange("basin_tank_capacity", 1000, 1, Integer.MAX_VALUE);
        
        BUILDER.pop();

        //#endregion

        //#region Loot
        BUILDER.push("Loot");

        DROP_CONVERT = BUILDER
            .comment("是否开启掉落替换")
            .comment("Whether to enable drop replacement")
            .define("drop_convert", true);

        LOOTS = BUILDER
            .comment("敌对生物掉落替换")
            .comment("示例：\"dropItem=minecraft:water|replacementItem=minecraft:lava\"")
            .comment("多个物品用逗号分隔，如 \"dropItem=minecraft:water,minecraft:stick|replacementItem=minecraft:lava,minecraft:iron_ingot\"")
            .comment("支持tag, 如\"dropItem=#c:aabb|replacementItem=#c:bbcc\"")
            .comment("Hostile mob drop replacement")
            .comment("Example: \"dropItem=minecraft:water|replacementItem=minecraft:lava\"")
            .comment("Separate multiple items with commas, e.g. \"dropItem=minecraft:water,minecraft:water|replacementItem=minecraft:lava,minecraft:lava\"")
            .comment("Supports tags, e.g. \"dropItem=#c:aabb|replacementItem=#c:bbcc\"")
            .defineList(
                "loots",
                    List.of(
                        "dropItem=#good_worker:equipment/material/leather|replacementItem=minecraft:leather", // 皮革
                        "dropItem=#good_worker:equipment/material/wood|replacementItem=minecraft:stick,#minecraft:planks", // 木
                        "dropItem=#good_worker:equipment/material/stone|replacementItem=minecraft:stick,#minecraft:stone_tool_materials", // 石
                        "dropItem=#good_worker:equipment/material/iron|replacementItem=minecraft:iron_ingot", // 铁
                        "dropItem=#good_worker:equipment/material/gold|replacementItem=minecraft:gold_ingot", //金
                        "dropItem=#good_worker:equipment/material/diamond|replacementItem=minecraft:diamond", // 钻石
                        "dropItem=#good_worker:equipment/material/netherite|replacementItem=minecraft:netherite_ingot" // 下届合金
                    ),
                    obj -> obj instanceof String && ((String)obj).contains("|")
                );
        BUILDER.pop();

        //#endregion
        BUILDER.push("Other");
        FLARE = BUILDER
            .comment("是否启用'isolation'彩蛋")
            .comment("Enable the 'isolation' easter egg")
            .define("Isolation", true);
        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}

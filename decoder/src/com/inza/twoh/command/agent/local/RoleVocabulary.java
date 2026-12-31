package com.inza.twoh.command.agent.local;

import java.util.HashMap;
import java.util.Map;

/**
 * Additional dictionary spellings supplied by the language teachers.
 * No verb phrases or output commands. Every value must resolve to an
 * existing 1.16.5 registry entry, including the material of a kit.
 */
final class RoleVocabulary {
    private static final Map<String, String> NAMES = new HashMap<>();
    private static int longest;

    private static void bind(String spelling, String id) {
        NAMES.put(spelling, id);
        longest = Math.max(longest, spelling.length());
    }

    private static void material(String id, String... spellings) {
        for (String s : spellings) {
            for (String suffix : new String[]{"甲", "盔甲", "铠甲", "护甲", "套装", "套"}) {
                bind(s + suffix, id + "_chestplate");
            }
        }
    }

    static {
        bind("羊毛", "white_wool");
        bind("火箭", "firework_rocket");
        bind("西瓜片", "melon_slice");
        bind("僵尸头", "zombie_head");
        bind("僵尸头颅", "zombie_head");
        bind("僵尸村民生成蛋", "zombie_villager_spawn_egg");
        bind("僵尸猪灵生成蛋", "zombified_piglin_spawn_egg");
        bind("僵尸生成蛋", "zombie_spawn_egg");
        bind("僵尸疣猪兽生成蛋", "zoglin_spawn_egg");
        bind("僵尸马生成蛋", "zombie_horse_spawn_egg");
        bind("兔子生成蛋", "rabbit_spawn_egg");
        bind("兔皮", "rabbit_hide");
        bind("冰块", "ice");
        bind("凋灵骷髅头", "wither_skeleton_skull");
        bind("凋灵骷髅生成蛋", "wither_skeleton_spawn_egg");
        bind("劫掠兽生成蛋", "ravager_spawn_egg");
        bind("北极熊生成蛋", "polar_bear_spawn_egg");
        bind("卫道士生成蛋", "vindicator_spawn_egg");
        bind("发酵蜘蛛眼", "fermented_spider_eye");
        bind("史莱姆生成蛋", "slime_spawn_egg");
        bind("哞菇生成蛋", "mooshroom_spawn_egg");
        bind("哭泣黑曜石", "crying_obsidian");
        bind("唤魔者生成蛋", "evoker_spawn_egg");
        bind("地狱幽灵", "ghast");
        bind("女巫生成蛋", "witch_spawn_egg");
        bind("守卫者生成蛋", "guardian_spawn_egg");
        bind("家猪", "pig");
        bind("尸壳生成蛋", "husk_spawn_egg");
        bind("岩浆怪生成蛋", "magma_cube_spawn_egg");
        bind("幻翼生成蛋", "phantom_spawn_egg");
        bind("恶魂生成蛋", "ghast_spawn_egg");
        bind("恼鬼生成蛋", "vex_spawn_egg");
        bind("掠夺者生成蛋", "pillager_spawn_egg");
        bind("普通僵尸", "zombie");
        bind("普通箭", "arrow");
        bind("普通铁轨", "rail");
        bind("普通马", "horse");
        bind("木棒", "stick");
        bind("末地石头", "end_stone");
        bind("末影人生成蛋", "enderman_spawn_egg");
        bind("末影使者", "enderman");
        bind("末影螨生成蛋", "endermite_spawn_egg");
        bind("村民生成蛋", "villager_spawn_egg");
        bind("水鬼", "drowned");
        bind("沙", "sand");
        bind("泥土方块", "dirt");
        bind("洞穴蜘蛛生成蛋", "cave_spider_spawn_egg");
        bind("活鸡", "chicken");
        bind("流浪商人生成蛋", "wandering_trader_spawn_egg");
        bind("流浪商人的羊驼", "trader_llama");
        bind("流髑", "stray");
        bind("流髑刷怪蛋", "stray_spawn_egg");
        bind("流髑生成蛋", "stray_spawn_egg");
        bind("海豚生成蛋", "dolphin_spawn_egg");
        bind("海龟生成蛋", "turtle_spawn_egg");
        bind("溺尸生成蛋", "drowned_spawn_egg");
        bind("潜影贝生成蛋", "shulker_spawn_egg");
        bind("炽足兽生成蛋", "strider_spawn_egg");
        bind("烈焰人生成蛋", "blaze_spawn_egg");
        bind("烤兔肉", "cooked_rabbit");
        bind("烤羊肉", "cooked_mutton");
        bind("烤鸡", "cooked_chicken");
        bind("煤", "coal");
        bind("熊猫生成蛋", "panda_spawn_egg");
        bind("熟猪肉", "cooked_porkchop");
        bind("牛奶", "milk_bucket");
        bind("牛奶桶", "milk_bucket");
        bind("牛生成蛋", "cow_spawn_egg");
        bind("牛皮", "leather");
        bind("牵引绳", "lead");
        bind("狐狸生成蛋", "fox_spawn_egg");
        bind("狱髓剑", "netherite_sword");
        bind("狱髓锭", "netherite_ingot");
        bind("狼生成蛋", "wolf_spawn_egg");
        bind("猪灵生成蛋", "piglin_spawn_egg");
        bind("猪灵蛮兵生成蛋", "piglin_brute_spawn_egg");
        bind("猪生成蛋", "pig_spawn_egg");
        bind("猫生成蛋", "cat_spawn_egg");
        bind("玻璃块", "glass");
        bind("生猪肉", "porkchop");
        bind("疣猪兽生成蛋", "hoglin_spawn_egg");
        bind("白熊", "polar_bear");
        bind("盾", "shield");
        bind("石块", "stone");
        bind("石英", "quartz");
        bind("矿洞蜘蛛", "cave_spider");
        bind("砂砾", "gravel");
        bind("空桶", "bucket");
        bind("箭矢", "arrow");
        bind("红石", "redstone");
        bind("羊刷怪蛋", "sheep_spawn_egg");
        bind("羊生成蛋", "sheep_spawn_egg");
        bind("羊驼生成蛋", "llama_spawn_egg");
        bind("美洲驼", "llama");
        bind("苦力帕", "creeper");
        bind("苦力怕头颅", "creeper_head");
        bind("苦力怕生成蛋", "creeper_spawn_egg");
        bind("蜂蜜", "honey_bottle");
        bind("蜘蛛生成蛋", "spider_spawn_egg");
        bind("蜘蛛眼睛", "spider_eye");
        bind("蜜蜂生成蛋", "bee_spawn_egg");
        bind("蝙蝠生成蛋", "bat_spawn_egg");
        bind("蠹虫生成蛋", "silverfish_spawn_egg");
        bind("行商羊驼生成蛋", "trader_llama_spawn_egg");
        bind("装了水的桶", "water_bucket");
        bind("豹猫生成蛋", "ocelot_spawn_egg");
        bind("远古守卫者生成蛋", "elder_guardian_spawn_egg");
        bind("野狼", "wolf");
        bind("金矿", "gold_ore");
        bind("钻石斧头", "diamond_axe");
        bind("钻石矿", "diamond_ore");
        bind("钻石马甲", "diamond_horse_armor");
        bind("铁斧头", "iron_axe");
        bind("铁桶", "bucket");
        bind("铁矿", "iron_ore");
        bind("马生成蛋", "horse_spawn_egg");
        bind("驴子", "donkey");
        bind("驴生成蛋", "donkey_spawn_egg");
        bind("骡子", "mule");
        bind("骡子刷怪蛋", "mule_spawn_egg");
        bind("骡子生成蛋", "mule_spawn_egg");
        bind("骨头棒子", "bone");
        bind("骷髅头", "skeleton_skull");
        bind("骷髅生成蛋", "skeleton_spawn_egg");
        bind("骷髅马生成蛋", "skeleton_horse_spawn_egg");
        bind("鱿鱼生成蛋", "squid_spawn_egg");
        bind("鸡生成蛋", "chicken_spawn_egg");
        bind("鹦鹉生成蛋", "parrot_spawn_egg");
        material("diamond", "钻石", "钻", "钻石制");
        material("iron", "铁", "铁制", "铁质");
        material("golden", "金", "黄金", "金制", "金质");
        material("leather", "皮革", "皮", "皮制", "皮质");
        material("chainmail", "锁链", "链锁", "链", "锁子");
        material("netherite", "下界合金", "合金", "狱髓");
    }

    static int end(String text, int start, int original) {
        for (int i = Math.min(text.length(), start + longest); i > original; i--) {
            if (NAMES.containsKey(text.substring(start, i))) return i;
        }
        return original;
    }

    static String id(String spelling) {
        return NAMES.get(spelling);
    }
}

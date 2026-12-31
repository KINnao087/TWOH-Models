package com.inza.twoh.command.agent.local;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * EN: Typed 1.16.5 registry names. An alias can have different meanings in different commands.
 * 中文：一份 1.16.5 带类型的词表。同一个名字在不同命令里可以指不同对象，例如力量和水下呼吸。
 */
final class SlotLexicon {
    private static final Pattern PATH = Pattern.compile("[a-z0-9_]+");
    static final class Entry {
        String item, mob, effect, enchant;
        int stack, level;

        char marker() {
            if (item != null) return 'I';
            if (mob != null) return 'M';
            if (effect != null) return 'S';
            return 'H';
        }
    }

    // A synonym borrows the complete typed registry entry. No new IDs, caps
    // or commands are introduced when loading an older or reduced lexicon.
    private void alias(String id, String... synonyms) {
        Entry registered = words.get(id);
        if (registered == null) return;
        for (String alias : synonyms) {
            words.putIfAbsent(alias, registered);
            maxLength = Math.max(maxLength, alias.length());
        }
    }

    private void spokenNames() {
        alias("target", "箭靶", "靶子");
        alias("crossbow", "弩弓");
        alias("smite", "亡灵克星", "亡灵杀伤");
        alias("bane_of_arthropods", "节肢动物克星", "节肢克星");
        alias("skeleton", "骷髅射手");
        alias("trident", "三叉矛");
        alias("cookie","饼干");
        alias("rabbit","白兔","野兔","兔");
        alias("regeneration","生命回复");
        alias("quartz","地狱石英");
        alias("ghast_tear", "恶魂泪", "恶魂眼泪");
        alias("nether_star", "地狱之星");
        alias("baked_potato","烤土豆");
        alias("potato","土豆");
        alias("poisonous_potato","毒土豆");
        alias("chest","木箱", "木箱子");
        alias("powered_rail","充能铁轨","加速铁轨");
        alias("activator_rail","激活铁轨");
        alias("observer","方块观察者","观察者方块");
        alias("saddle","马鞍");
        alias("elytra","滑翔翅");
        alias("armor_stand","铠甲架");
        alias("magma_cream","熔岩膏");
        alias("campfire","篝火");
        alias("totem_of_undying","不死者图腾");
        alias("trapped_chest","陷阱箱子");
        alias("golden_apple","金苹果");
        alias("enchanted_golden_apple","附魔金苹果");
        alias("sugar_cane","甘蔗");
        alias("fishing_rod","鱼竿");
        alias("rabbit_foot","兔脚");
        alias("cobblestone","圆石块");
        alias("shulker_shell","潜影壳");
        alias("experience_bottle","经验瓶");
        alias("slime_ball","粘液球");
        alias("slime_block","粘液块");
        alias("piston","普通活塞");
        alias("sticky_piston","粘性活塞");
        // Common alternate colour names apply to all registered variants,
        // not only wool. Longest matching alias wins before the bare hue.
        String[][] variants={{"light_blue","浅蓝","天蓝"},{"light_gray","浅灰","银灰"},{"lime","浅绿","淡绿"},{"pink","粉"},{"magenta","洋红"}};
        String[][] blocks={{"wool","羊毛"},{"bed","床"},{"carpet","地毯"},{"dye","染料"},
                {"concrete","混凝土"},{"concrete_powder","混凝土粉末"},{"stained_glass","玻璃"},
                {"stained_glass_pane","玻璃板"},{"banner","旗帜"},{"shulker_box","潜影盒"},
                {"terracotta","陶瓦"},{"glazed_terracotta","带釉陶瓦"}};
        for (String[] color:variants) for (String[] block:blocks) {
            for (int j=1;j<color.length;j++) alias(color[0]+"_"+block[0],color[j]+block[1],color[j]+"色"+block[1]);
        }
        String[] colors={"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};
        String[] names={"白","橙","品红","淡蓝","黄","黄绿","粉红","灰","淡灰","青","紫","蓝","棕","绿","红","黑"};
        for (int i=0;i<colors.length;i++) {
            alias(colors[i]+"_wool",names[i]+"羊毛");
            alias(colors[i]+"_bed",names[i]+"床");
            alias(colors[i]+"_carpet",names[i]+"地毯");
            alias(colors[i]+"_concrete",names[i]+"混凝土");
            alias(colors[i]+"_dye",names[i]+"染料");
        }
        alias("leather_leggings", "皮革护腿", "皮裤");
        alias("leather_chestplate", "皮革胸甲", "皮胸甲");
        alias("leather_helmet", "皮革头盔", "皮头盔");
        alias("leather_boots", "皮靴");
        alias("diamond_boots", "钻石靴");
        alias("iron_boots", "铁靴");
        alias("golden_boots", "金靴", "黄金靴");
        alias("chainmail_boots", "锁链靴");
        alias("netherite_boots", "下界合金靴");
        alias("bricks", "红砖块");
        alias("sweeping", "横扫", "横扫刀锋");
        alias("fire_protection", "火保护", "防火保护");
        alias("projectile_protection", "投射物保护", "远程保护");
        alias("blast_protection", "防爆保护", "爆破保护");
        alias("feather_falling", "跌落保护", "落地保护");
        alias("fire_aspect", "火附", "火焰附魔");
        alias("depth_strider", "深海漫游", "深海行者");
        alias("fortune", "幸运采矿");
        alias("luck_of_the_sea", "海洋眷顾", "海之眷佑", "海之幸运");
        alias("mending", "经验修复");
        alias("silk_touch", "丝绸之触", "精准采掘");
        alias("soul_speed", "灵魂速度");
        alias("aqua_affinity", "水下挖掘");
        alias("quick_charge", "快速充能", "快速装填器");
        alias("multishot", "多重箭", "多重发射");
        alias("binding_curse", "绑定诅咒附魔");
        alias("squid", "墨鱼");
        alias("trader_llama", "流浪商人羊驼", "商人羊驼");
        alias("magma_cube", "熔岩怪", "岩浆史莱姆");
        alias("slime", "史来姆", "黏液怪", "粘液怪");
        alias("salmon", "三文鱼");
        alias("husk", "沙漠僵尸");
        alias("stray", "冰原骷髅");
        alias("wither_skeleton", "凋零骷髅");
        alias("zombified_piglin", "猪人僵尸");
        alias("zombie_villager", "村民僵尸");
        alias("cave_spider", "洞蛛");
        alias("blaze", "烈焰使者");
        alias("silverfish", "蠹鱼");
        alias("drowned", "溺水僵尸");
        alias("guardian", "海底守卫者");
        alias("elder_guardian", "远古守卫", "远古守护者");
        alias("hoglin","疣猪");
        alias("piglin_brute","蛮兵猪灵","猪灵蛮族");
        alias("zoglin","僵尸疣猪");
        alias("evoker","唤魔师");
        alias("phantom","夜魅");
        alias("illusioner","幻术者");
        alias("wandering_trader","游商","行商");
        alias("cow","奶牛");
        alias("cave_spider","毒蜘蛛");
        alias("giant","巨型僵尸","巨人僵尸");
        alias("looting","掠夺");
        alias("cat","猫咪");
        alias("panda","大熊猫");
        alias("strider","熔岩行者");
        alias("dirt","土块");
        alias("beetroot","甜菜");
        alias("beetroot_seeds","甜菜种子");
        alias("beetroot_soup","甜菜汤");
        alias("lure","诱饵");
        alias("feather_falling","摔落缓冲");
        alias("ocelot","野生豹猫");
        alias("wither","凋零boss","凋灵boss");
        alias("pillager","掠夺者村民","劫掠者");
        alias("suspicious_stew","谜之炖菜","迷之炖菜");
        alias("frost_walker","冰霜行走","冰霜行者");
        alias("diamond_shovel","钻石铲子","钻石铲","钻铲");
        alias("wooden_shovel","木铲子","木铲");
        alias("stone_shovel","石铲子","石铲");
        alias("iron_shovel","铁铲子","铁铲");
        alias("golden_shovel","金铲子","金铲");
        alias("netherite_shovel","下界合金铲子","下界合金铲");
        alias("string","蜘蛛丝");
        alias("blaze","火焰人");
        alias("oak_sapling","橡树苗");
        alias("repeater","中继器");
        alias("chest_minecart","运输矿车");
        alias("infinity","无限箭");
        alias("mushroom_stew","蘑菇汤");
        alias("rabbit_stew","兔肉汤");
        alias("zombie_pigman","僵尸猪人");
    }

    private final Map<String, Entry> words = new HashMap<>();
    private int maxLength;

    SlotLexicon(DataInputStream in) throws IOException {
        int rows = in.readUnsignedShort();
        if (rows < 1 || rows > 4096) throw new IOException("registry size");
        for (int i = 0; i < rows; i++) {
            char kind = (char) in.readUnsignedByte();
            String id = in.readUTF();
            int cap = in.readUnsignedByte();
            if (!PATH.matcher(id).matches() || cap < 1) throw new IOException("registry entry");
            add(id, kind, id, cap);
            for (int n = in.readUnsignedByte(); n > 0; n--) {
                add(in.readUTF().toLowerCase(Locale.ROOT), kind, id, cap);
            }
        }
        spokenNames();
    }

    private void add(String name, char kind, String id, int cap) throws IOException {
        if (name.isEmpty() || name.length() > 64) throw new IOException("spelling");
        Entry e = words.computeIfAbsent(name, key -> new Entry());
        switch (kind) {
            case 'I': e.item = id; e.stack = cap; break;
            case 'M': e.mob = id; break;
            case 'S': e.effect = id; break;
            case 'H': e.enchant = id; e.level = cap; break;
            default: throw new IOException("slot type");
        }
        if (name.charAt(0) > 127) maxLength = Math.max(maxLength, name.length());
    }

    Entry byId(String id) {
        return words.get(id.toLowerCase(Locale.ROOT));
    }

    int longest(String text, int offset) {
        int limit = Math.min(text.length(), offset + maxLength);
        for (int end = limit; end > offset; end--) {
            if (words.containsKey(text.substring(offset, end))) return end;
        }
        return offset;
    }
}

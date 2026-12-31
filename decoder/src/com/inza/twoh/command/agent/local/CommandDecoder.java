package com.inza.twoh.command.agent.local;

import com.inza.twoh.command.agent.local.Utterance.Amount;
import java.util.Locale;

import static com.inza.twoh.command.agent.local.LocalPlan.notice;
import static com.inza.twoh.command.agent.local.LocalPlan.single;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * EN: The selected action owns its slots. Refuse to discard a player, position, object or quantity.
 * Only fixed Java 1.16.5 command shapes and typed, validated arguments reach the dispatcher.
 * 中文：动作必须用完原句的玩家、位置、对象和数量，绝不把多余参数静默丢掉。
 */
final class CommandDecoder {
    // The quantity scanner is unsigned. Only an explicit relative subtraction can
    // negate it. “降到十级” is an absolute target, not “降十级”.
    private static final java.util.regex.Pattern SUBTRACT_XP = java.util.regex.Pattern.compile(
            "(?:请|麻烦|现在|直接)?(?:我这里|我这边|帮我|给我|替我|给(?:玩家)?P|把我(?:的)?|我的|把(?:玩家)?P的)?"
            + "(?:经验(?:值|等级)?(?:给我)?)?(?:减|减去|减掉|减少|扣|扣除|扣掉|降|降低|下调)N(?:级|点)(?:经验值?)?(?:吧|呗|谢谢)?"
            + "|(?:(?:请|请你|麻烦|麻烦你|赶紧|快|马上|帮我|现在|直接),?){0,3}(?:让(?:我|(?:玩家)?P)(?:掉|降低|损失)|罚(?:我|(?:玩家)?P)|扣(?:掉|除)?(?:我|(?:玩家)?P)的?|减(?:掉|去)?(?:我|(?:玩家)?P)的?|从我这(?:里)?扣掉?)N(?:级|点)经验值?(?:吧|呗)?");
    private final Utterance u;
    private final OperandModel roles;
    private final String text, target;
    private final int size, number;

    CommandDecoder(Utterance u, OperandModel roles) {
        this.u = u;
        this.roles = roles;
        this.text = u.text;
        this.target = u.player == null ? "@s" : u.player;
        this.size = u.amounts.size();
        this.number = size == 0 ? 1 : u.amounts.get(0).value;
    }

    LocalPlan decode(String label) {
        if (label.startsWith("SUN_") || label.startsWith("SKY_") || label.startsWith("KEEP_")) {
            LocalPlan explicit = SettingSwitch.decode(u, label);
            if (explicit != null) return explicit;
        }
        switch (label) {
            case "LIGHTNING": return Targeting.lightning(u, roles);
            case "KILL": return Targeting.kill(u);
            case "KILL_MOB": return Targeting.mob(u, roles);
            case "SUMMON":
                if (u.subject == null || u.subject.mob == null || u.player != null || size > 1 || number != 1
                        || !has(text, "召", "刷", "生成", "变出", "叫来", "叫出", "生出", "来只", "来个", "来N", "来M", "造出", "放", "弄N只", "弄N个", "弄N头")
                        || has(text, "N格", "N米", "秒", "群", "成队", "骑", "装备", "穿", "自带", "驯服", "变成",
                            "宝宝", "幼年", "巨大", "巨型", "无敌", "成年", "前方", "正上", "背后", "头顶", "幼崽", "小M")) return null;
                return single("summon minecraft:" + u.subject.mob + " " + (u.position == null ? "~ ~ ~" : u.position));
            case "TP_COORD":
                if (u.position == null || u.subject != null || size != 0 || has(text, "生成", "召唤", "放", "重生", "出生",
                        "安全", "寻找", "附近", "周围", "旁边", "最高", "地面", "上空", "下界", "末地", "维度",
                        "我在C", "现在在C", "当前在C", "P请", "传走", "基地", "我找到", "从C")) return null;
                if (!has(text, "传", "送", "去", "带", "移", "位置改", "闪现") && !text.equals("坐标C")) return null;
                return single("tp " + target + " " + u.position);
            case "SPAWNPOINT":
                if (u.position != null && has(u.position, ".", "^")) return null;
                if (u.subject != null || size != 0 || u.player != null || has(text.replace("世界出生点不变", ""), "世界", "全局", "回到", "返回", "回家")
                        || !has(text, "出生", "重生", "复活", "死后回来")
                        || !has(text, "设", "改", "定", "换", "变成", "当成", "作为", "记成", "存", "更新", "绑", "定为")
                        || has(text, "回到", "朝向", "对着", "面朝", "朝着", "门口", "床边", "附近", "解除", "撤", "取消", "删除", "移动到")) return null;
                return single("spawnpoint @s" + (u.position == null ? "" : " " + u.position));
            default: break;
        }
        if (u.position != null) return null;
        switch (label) {
            case "GIVE": return give();
            case "EFFECT": return effect();
            case "CURE":
                if (u.subject == null || u.subject.effect == null || size != 0 || !removal()) return null;
                return single("effect clear " + target + " minecraft:" + u.subject.effect);
            case "ENCHANT":
                if (u.subject == null || u.subject.enchant == null || size > 1
                        || !has(text, "附", "手中", "手上", "手里", "装备", "拿着", "拿好", "主手", "手持", "武器")
                        || !has(text, "附", "加", "打个", "打上", "上个", "上N", "上H", "强化", "打H", "打N", "来个H")
                        || has(text, "分钟", "秒", "小时", "N把", "HP", "SP", "删除", "去除", "去掉", "移除", "清掉", "清空", "拿掉",
                            "穿", "戴", "身上", "头上", "脚上", "脚下", "所有", "副手", "两手", "背包", "身穿")
                        || size == 1 && !has(text, "N级", "HN", "SN", "等级N", "等级为N", "等级是N")) return null;
                boolean max = has(text, "满级", "拉满");
                if (max && size != 0) return null;
                int rank = max ? u.subject.level : number;
                if (rank < 1 || rank > u.subject.level) return notice("这个附魔的原版等级范围是 1–" + u.subject.level + "。");
                return LocalPlan.enchant("enchant " + target + " minecraft:" + u.subject.enchant + " " + rank, u.heldItem, target);
            default: break;
        }
        if (u.subject != null) return null;
        switch (label) {
            case "XP_SET":
            case "XP_ADD":
                if (size > 1 || !has(text, "经验", "级") || has(text, "秒", "分钟", "负", "少给", "少加", "拿走", "取走", "去掉",
                        "收走", "花掉", "消耗", "移除", "失去", "删", "退还", "调低N", "有N", "剩N", "还差", "差N", "缺N")) return null;
                boolean set = "XP_SET".equals(label);
                boolean subtract = !set && text.contains("经验") && SUBTRACT_XP.matcher(text).matches();
                if (!subtract && has(text.replace("降到", ""), "减", "扣", "降", "下调", "掉N", "掉了N", "损失", "罚")) return null;
                boolean clear = has(text, "清空", "清掉", "重置", "归N", "清N") || number == 0 && has(text, "清到N", "清至N");
                if (size != 0 && number != 0 && has(text, "归N", "清")) return null;
                if (size == 0 && !clear || size != 0 && !has(text, "点", "级", "经验值", "经验条", "N经验")) return null;
                if (set != (clear || has(text.replace("上调N", "").replace("下调N", ""), "设", "调", "改", "变为", "变成", "变到", "升到", "提高到", "降到",
                        "调整到", "加到N", "升至", "直接到", "定在", "定到", "定为", "定成", "目标N", "补到", "压到"))) return null;
                boolean points = !text.contains("级") || has(text, "N点", "本级", "这一级", "经验点数")
                        || text.contains("经验条") && !has(text, "等级", "N级");
                float levels = roles.score(OperandModel.Role.LEVELS, text);
                if (points && levels > .75f || !points && levels < -.75f) return null;
                int value = size == 0 ? 0 : number;
                if (value > 10000) return notice("单次本地经验指令的上限为 10000。");
                if (subtract) value = -value;
                return single("experience " + (set ? "set " : "add ") + target + " " + value + (points ? " points" : " levels"));
            case "TIME_SET":
            case "TIME_ADD":
                if (size != 1 || u.player != null || !has(text, "时间", "刻")
                        || has(text, "分钟", "秒", "N点", "小时", "N天", "级", "倒退", "回退", "倒流", "后退")) return null;
                boolean add = "TIME_ADD".equals(label);
                if (add != has(text, "加", "推进", "快进N", "快进一下", "快进游戏", "快进时间", "跳过N", "过去N",
                        "走N", "推N", "增量", "往前跳N", "向前拨N", "往前拨N")) return null;
                return single("time " + (add ? "add " : "set ") + number);
            case "SUN": case "RAIN": case "THUNDER": return weather(label);
            case "MOVE": return move();
            case "TP_TO": case "TP_HERE": return teleport(label);
            default: break;
        }
        if (size != 0 && !(label.equals("HEAL") && number == 1 && size == 1 && text.contains("N口"))) return null;
        switch (label) {
            case "CREATIVE": case "ADVENTURE": case "SURVIVAL": case "SPECTATOR":
                if (has(text, "关", "取消", "退出", "结束", "难度", "禁止", "禁用", "清除")) return null;
                if (!matchesMode(label)) return null;
                return single("gamemode " + label.toLowerCase(Locale.ROOT) + " " + target);
            case "CLEAR_EFFECTS":
                if (!removal() || !has(text, "状态", "效果") || has(text, "负面", "正面", "有害", "增益", "减益", "坏效果", "好效果", "不好的", "好状态", "坏状态", "有益", "留着", "保留")) return null;
                return single("effect clear " + target);
            case "HEAL":
                if (!has(text, "血", "治疗", "生命", "急救", "奶") || has(text, "减少", "扣", "半血", "锁", "上限", "关", "停", "降低", "移除", "限制")) return null;
                return single("effect give " + target + " minecraft:instant_health 1 5");
            case "FEED":
                if (!has(text, "饥饿", "饱", "肚子") || has(text, "减", "扣", "清", "锁", "吃完", "还差", "饿值满了", "饱食度满了", "饥饿条满了")) return null;
                // Saturation restores amplifier + 1 food points in Java 1.16.5.
                return single("effect give " + target + " minecraft:saturation 1 19");
            default: break;
        }
        if (u.player != null) return null;
        switch (label) {
            case "EASY": case "NORMAL": case "HARD": case "PEACEFUL":
                if (!has(text, "难度", "模式", "调成", "切到", "切换", "档") || !matchesDifficulty(label)) return null;
                return single("difficulty " + label.toLowerCase(Locale.ROOT));
            case "DAY": case "NIGHT": case "NOON": case "MIDNIGHT": case "DAWN": case "DUSK":
                if (has(text, "天气", "雨", "晴", "循环", "交替", "锁", "冻结", "保持", "固定", "停止", "暂停", "模式", "难度")) return null;
                if (!matchesTime(label)) return null;
                String value = "DAWN".equals(label) ? "0" : "DUSK".equals(label) ? "12000" : label.toLowerCase(Locale.ROOT);
                return single("time set " + value);
            case "KEEP_ON": case "KEEP_OFF":
                if (has(text, "摔死", "打死", "被杀", "淹死", "烧死", "掉进", "仅限", "只对", "捡", "拾取", "回收", "收集")) return null;
                if (!has(text, "死", "阵亡", "保留物品栏")) return null;
                // Turning off drops is not the same as disabling keepInventory.
                boolean keep = has(text, "不掉") || text.contains("保留") && !text.contains("掉落");
                boolean off = has(text.replace("开关", ""), "关", "取消", "禁用", "为假", "成假", "停止", "停用", "去掉", "暂停", "解除", "撤掉");
                if (!keep && !has(text, "掉落", "正常掉", "照常掉")) return null;
                // A clipped noun can be shorthand for either rule. Don't guess when items could be lost.
                if (!keep && !off && !has(text, "正常", "照常", "恢复", "物品", "道具", "装备", "还原", "默认", "开启", "启用", "打开")) return null;
                return rule("keepInventory", label, keep != off);
            case "SUN_ON": case "SUN_OFF":
                if (!has(text, "昼夜", "日夜", "时间")) return null;
                // The Stand's time stop is not the daylight-cycle game rule.
                if (!has(text, "昼夜", "日夜", "循环", "自动", "流逝", "流动", "游戏时间", "世界时间", "时间流")
                        && has(text, "停止时间", "时间停止", "暂停时间", "时间暂停", "时停")) return null;
                return cycle("doDaylightCycle", label);
            case "SKY_ON": case "SKY_OFF":
                if (!text.contains("天气")) return null;
                return cycle("doWeatherCycle", label);
            default: return null;
        }
    }

    private boolean matchesMode(String label) {
        boolean creative = text.contains("创造"), survival = text.contains("生存");
        boolean spectator = has(text, "旁观", "观察者"), adventure = text.contains("冒险");
        return "CREATIVE".equals(label) == creative && "SURVIVAL".equals(label) == survival
                && "SPECTATOR".equals(label) == spectator && "ADVENTURE".equals(label) == adventure;
    }

    private boolean matchesDifficulty(String label) {
        return "EASY".equals(label) == text.contains("简单") && "HARD".equals(label) == text.contains("困难")
                && "PEACEFUL".equals(label) == text.contains("和平") && "NORMAL".equals(label) == has(text, "普通", "正常");
    }

    private boolean matchesTime(String label) {
        if (has(text, "跳过白天", "跳过白昼")) return "NIGHT".equals(label);
        if (has(text, "跳过黑夜", "跳过夜晚", "跳过晚上")) return "DAY".equals(label);
        if (text.contains("跳过")) return false;
        if (has(text, "白天", "早上", "白昼", "日间", "天亮") && has(text, "夜", "晚上", "黄昏", "天黑", "日落", "中午")) return false;
        switch (label) {
            case "DAY": return !has(text, "刚亮", "破晓", "日出", "黎明") && has(text, "天亮", "白天", "白昼", "亮", "早上", "日间");
            case "NIGHT": return has(text, "夜", "黑", "暗", "晚") && !has(text, "午夜", "半夜", "子夜", "深夜", "傍晚");
            case "NOON": return has(text, "正午", "中午", "午时", "正中");
            case "MIDNIGHT": return has(text, "午夜", "半夜", "子夜", "深夜");
            case "DAWN": return has(text, "日出", "清晨", "黎明", "破晓", "拂晓", "刚亮", "太阳升", "太阳出", "早晨", "晨曦");
            case "DUSK": return has(text, "黄昏", "日落", "傍晚", "夕阳", "落日", "太阳下山", "太阳落");
            default: return false;
        }
    }

    private LocalPlan teleport(String label) {
        if (u.player == null || size > 0 && !(size == 1 && number == 1 && text.contains("N次"))) return null;
        if (!has(text, "传", "瞬移", "拉", "来", "到", "带", "去", "送", "移", "挪")) return null;
        if (has(text, "交换", "互换", "一起", "安全", "上方", "附近", "前方", "身后", "背后", "上空", "跨维度", "头顶", "家里")) return null;
        boolean here = has(text, "过来", "我这", "我身", "我旁", "我的位置", "我当前", "我所在", "我当落点",
                "我自己这", "终点是我", "传P来", "传玩家P来", "拉P来", "到我", "目标是我", "传来", "我这里", "目的地选我", "目的玩家本人",
                "我的实时位置为目的地", "目标位置为本人", "传送玩家P来");
        boolean there = has(text, "到P", "到玩家P", "找P", "找玩家P", "至P", "至玩家P", "去P", "过去",
                "P身", "P的实时位置", "P的坐标", "P的位置", "P所在", "P那里", "P那儿", "P当落点", "目的地选玩家P", "终点是P", "P当前位置",
                "到队友", "到他那", "到她那", "追上P", "P旁边", "P那边", "队友叫P");
        if (here == there || here != label.equals("TP_HERE")) return null;
        return single(here ? "tp " + u.player + " @s" : "tp @s " + u.player);
    }

    private LocalPlan cycle(String rule, String label) {
        // "关闭天气锁" resumes changes, unlike "关闭天气循环". Never invert twice.
        boolean lock = has(text, "时间锁", "昼夜锁", "天气锁", "日夜锁", "锁定", "固定", "冻结");
        String action = text.replace("开关", "");
        boolean unlock = has(action, "解锁", "取消锁", "取消天气锁", "取消时间锁", "取消固定")
                || lock && has(action, "取消", "停用", "关", "禁用", "去掉", "撤掉", "暂停", "停止", "解除", "不再");
        if (lock && !unlock && has(text, "打开", "开启", "启用")) return rule(rule, label, false);
        boolean enable = unlock || has(action, "开", "恢复", "继续", "启用", "重新", "允许", "为真", "成真", "用真", "正常", "勾上", "勾选");
        boolean disable = !unlock && has(action, "解除", "关", "停", "禁", "固定", "锁", "冻结", "为假", "成假", "取消", "不再", "去掉");
        if (enable == disable) return null;
        return rule(rule, label, enable);
    }

    private LocalPlan rule(String rule, String label, boolean enabled) {
        return label.endsWith("_ON") == enabled ? single("gamerule " + rule + " " + enabled) : null;
    }

    private boolean removal() {
        return has(text, "清", "除", "治好", "治愈", "移除", "去掉", "取消", "关", "解除", "解掉", "解了", "解毒", "消掉", "消了", "停止", "解S", "解个S", "解下S", "撤掉", "撤了");
    }

    private static final java.util.regex.Pattern PLAIN_BUCKET = java.util.regex.Pattern.compile(
            "[^I]*I(?:,?(?:吧|呗|呀|啦|哈|谢谢|给我|给(?:玩家)?P|[来要给发拿送]?N(?:组|个|只)?|就好|就行|就够了|放我背包)){0,3}");

    private LocalPlan give() {
        if (u.subject == null || u.subject.item == null || size > 1
                || "bucket".equals(u.subject.item) && !PLAIN_BUCKET.matcher(text).matches()
                || u.subject.mob != null && !has(text, "给", "送", "发", "背包", "物品", "放进", "组", "份", "拿")
                || has(text, "大堆", "小组", "大组", "够用", "足够", "好多", "超多", "足量", "N批", "N打", "大量", "颗半", "升级到", "N级", "级的", "捐给",
                        "装填", "上好", "带箭", "上弦", "耐久", "自带", "带着", "带个", "带I", "的工具", "的装备", "的武器", "自定义", "召", "I里的", "I中的")
                || size == 0 && has(text.replace("快点", ""), "些", "点", "若干", "几", "堆", "成批")
                || !has(text, "给", "送", "发", "拿", "来", "补", "要", "弄", "奖励", "赐", "获得", "得到", "塞", "加", "装", "整", "放", "添", "领", "生成")
                || has(text, "附魔", "召唤", "变成", "移除", "清空", "所有", "堆满", "扔", "换", "分钟", "秒", "格内",
                        "背包里那", "偷", "拿走", "来自", "手里那", "方块造价", "造价", "做成", "合到", "收起", "含有", "用I给", "捡", "还给",
                        "需要的", "要是", "要花", "我要去", "给过", "拿了", "给了", "摆", "铺", "丢", "着火", "无限", "各N", "半组", "一半",
                        "烧", "制作", "熔", "合成", "修好", "修理", "修复", "换取", "交易", "出售", "买", "用I", "我手里", "我背包里那",
                        "P给我", "P送我", "补到", "凑到", "放满", "把我包里", "从我包里", "把我背包", "带给", "从仓库", "从箱", "从背包",
                        "送到起点", "搭个", "捞出", "桌上", "主手", "副手", "箱子里", "桶里", "水里", "炉里", "装到", "放在地", "我的I给",
                        "那种", "这样的", "这种", "一样的", "类似", "像I", "差不多", "红I", "蓝I", "黄I", "绿I", "紫I", "橙I", "黑I", "白I")) return null;
        boolean grouped = text.contains("组");
        if (size == 1 && u.subject.stack > 1) {
            float signal = roles.score(OperandModel.Role.STACK, text, u.amounts.get(0).index);
            if (grouped && signal < -.65f || !grouped && signal > .65f) return null;
        }
        long amount = (long) number * (grouped ? u.subject.stack : 1);
        if (amount < 1 || amount > 16L * u.subject.stack) return notice("单次发放数量应为 1 个到 16 组。");
        return single("give " + target + " minecraft:" + u.subject.item + " " + amount);
    }

    private LocalPlan effect() {
        if (u.subject == null || u.subject.effect == null || size > 2 || removal()
                || text.contains("满") && ("saturation".equals(u.subject.effect) || "hunger".equals(u.subject.effect))
                || has(text, "斗篷", "卷轴", "保留", "留着", "留住", "维持原", "原封", "保持原", "正在", "损伤", "还剩", "本来就有")
                || has(text, "附魔", "附上", "手中", "手里", "武器", "装备", "S镜", "降N级", "减N级", "升N级",
                        "我的剑", "我的弓", "盔甲", "护甲", "头盔", "胸甲", "靴子", "护腿", "这把", "那把", "延长", "缩短", "剩余", "已有", "叠加", "现有", "瓶", "箭", "药剂")) return null;
        int level = 0, seconds = 0;
        for (Amount n : u.amounts) {
            int multiplier = duration(n);
            float secondsRole = roles.score(OperandModel.Role.DURATION, text, n.index);
            if (multiplier == 0 && secondsRole > .65f || multiplier > 0 && secondsRole < -.65f) return null;
            if (multiplier > 0) {
                if (seconds > 0) return null;
                if (n.value < 1 || n.value > 1000000 / multiplier) return notice("状态时长应为 1–1000000 秒。");
                seconds = n.value * multiplier;
            } else {
                if (level != 0 || !has(text, "N级", "等级N", "等级为N", "等级是N", "SN")) return null;
                if (n.value < 1 || n.value > 256) return notice("状态等级应为 1–256。");
                level = n.value;
            }
        }
        boolean instant = u.subject.effect.startsWith("instant_") || "saturation".equals(u.subject.effect);
        if (seconds == 0) seconds = instant ? 1 : 30;
        return single("effect give " + target + " minecraft:" + u.subject.effect + " " + seconds + " " + Math.max(0, level - 1));
    }

    private int duration(Amount n) {
        int start = n.index + 1;
        if (text.startsWith("秒", start)) return 1;
        if (text.startsWith("分钟", start)) return 60;
        return text.startsWith("小时", start) ? 3600 : 0;
    }

    private LocalPlan weather(String label) {
        // Vanilla weather applies to a world, never a particular piece of it.
        if (has(text, "成天", "老是", "天天", "总是", "太热", "太冷", "晴得", "雨下得", "得要命", "烦死", "无聊", "难受")) return null;
        if (has(text, "局部", "只在", "只让", "只对", "仅在", "仅限", "区域", "地带", "区块",
                "屋顶", "我家", "上方", "范围", "半径", "脚下", "头顶", "附近", "周围", "基地")) return null;
        if ((text.contains("想看") || text.contains("能不能持续") || text.contains("能持续"))
                && !has(text, "调", "改", "换", "切", "下", "让", "来", "安排", "开", "停", "转")) return null;
        if (u.player != null || has(text.replace("持续时间", ""), "循环", "锁", "固定", "时间", "白天", "黑夜", "晚上")) return null;
        if (text.contains("晴") && has(text, "雨", "雷") && !has(text, "停雨", "雨停", "转晴", "放晴", "改成晴", "改为晴", "换成晴", "换晴")) return null;
        String name = "SUN".equals(label) ? "clear" : label.toLowerCase(Locale.ROOT);
        boolean clear = has(text, "停", "别", "关", "清", "结束", "不要", "晴", "放晴", "天气变好", "驱散", "收雨", "收掉", "收了", "歇", "止雨", "雨止", "驱走", "赶走", "雨散", "散去");
        if (clear != name.equals("clear") || !has(text, "晴", "雨", "雷", "天气")) return null;
        if (!clear && (name.equals("thunder") != text.contains("雷") || name.equals("rain") && !text.contains("雨"))) return null;
        int seconds = 0;
        for (Amount n : u.amounts) {
            if (n.value == 1 && (text.startsWith("场", n.index + 1) || text.startsWith("次", n.index + 1))) continue;
            int multiplier = duration(n);
            if (seconds != 0 || multiplier == 0) return null;
            if (n.value < 1 || n.value > 1000000 / multiplier) return notice("天气时长应为 1–1000000 秒。");
            seconds = n.value * multiplier;
        }
        return single("weather " + name + (seconds > 0 ? " " + seconds : ""));
    }

    private LocalPlan move() {
        if (u.player != null || size != 1 || number < 1 || number > 2048
                || has(text, "方块的", "的方块", "目标点", "落点标", "记下", "距我", "盯", "高亮", "着火", "打中", "射击")
                || has(text, "怪物", "敌人", "安全", "旁边", "另一边", "最高", "山顶", "上空", "地面", "找到", "落脚")) return null;
        if (text.contains("轴")) {
            int axis = text.contains("东西轴") ? 0 : text.contains("高度轴") ? 1 : text.contains("南北轴") ? 2 : -1;
            if (axis < 0 || axis < 2 && text.contains("南北轴") || axis == 0 && text.contains("高度轴")) return null;
            boolean plus = has(text, "加", "正方向", "正向", "增大");
            boolean minus = has(text, "减", "负方向", "负向");
            if (plus == minus) return null;
            String[] xyz = {"~", "~", "~"};
            xyz[axis] += Integer.toString(plus ? number : -number);
            return single("tp @s " + String.join(" ", xyz));
        }
        if (!has(text, "N格", "N米", "N个方块")) return null;
        String directions = "前后左右上下东西南北";
        String movement = text.replace("马上", "").replace("一下", "").replace("当前", "")
                .replace("脚下正下", "正下").replace("朝我面朝的方向", "向前");
        int index = -1;
        for (int i = 0; i < directions.length(); i++) {
            if (movement.indexOf(directions.charAt(i)) != -1) {
                if (index != -1) return null;
                index = i;
            }
        }
        if (index < 0) return null;
        int n = (index % 2 == 0 ? 1 : -1) * number;
        String coords;
        switch (index / 2) {
            case 0: coords = "^ ^ ^" + n; break;
            case 1: coords = "^" + n + " ^ ^"; break;
            case 2: coords = "~ ~" + n + " ~"; break;
            case 3: coords = "~" + n + " ~ ~"; break;
            default: coords = "~ ~ ~" + n;
        }
        return single("tp @s " + coords);
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bind one complete action. Names stay literal, and XP units and direction stay separate. */
final class DialoguePlayer {
    private static final String N = TimeExpressions.NUMBER;
    private static final String PLAYER = "(?:玩家 *)?((?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z_0-9]{1,16}+)";
    private static final String XP = "(?:经验(?:等级|值|点数|条)?|等级)";
    private static final String ADD = "增加|再加|加上|加|奖励|多给|涨|升|提升|提高";
    private static final String LOSS = "减少|减掉|扣掉|扣除|扣|减|降|降低|拿走|收走|移除";
    private static final String SET = "设为|调至|调到|改为|设到|调成|提升到|设置成|改成|改到|设置为|变成|降到|升到|提到|涨到|设成|拉到|拉回|降至|改回|调回";
    private static final Pattern EXPERIENCE = Pattern.compile(
            "(?:(?:从|给|把|将|让|替)?我(?:的|这里|这边|身上)?)?(" + XP + ")?(?:给我|帮我|直接|再)?"
                    + "(" + ADD + "|" + LOSS + "|" + SET + ")(?:我|我的)?(?:刚好)? *(" + N + ") *(级|点)(" + XP + ")?(?:整)?");
    private static final String HERE = "(?:这|此处|这里|这儿|身边|这边|面前|旁边|所在的位置|脚下|那儿|那里|那边|边上|身旁|的位置)";
    private static final String TP = "(?:瞬移|传送|传|移|送|带|拉|拽|弄|闪现)(?:过去|过去找|去找|去|到|至|往)";
    private static final Pattern THERE = Pattern.compile(
            "(?:(?:把|将|让|带|送|给)?我" + TP + "|(?:送|传|带|传送|拉)我(?:去|到|过去|去找|去到|到达)) *" + PLAYER + " *(?:的)?" + HERE + "?(?:找他|找她)?");
    private static final Pattern BRING = Pattern.compile(
            "(?:把|将|让)? *" + PLAYER + " *(?:给我|直接)?(?:" + TP + "我(?:的)?" + HERE + "(?:来)?|(?:拉|传送|传|带|拽|弄|送)过来)");
    private static final String HOME = "(?:出生|复活|重生)(?:点|地|坐标|位置|地点)";
    private static final String SITE = "(?:这里|这儿|此地|当前位置|这个位置|这格|脚下|这里的位置|我(?:当前|现在|此刻)?(?:所在的|站的|站着的|的)?(?:地方|位置|坐标|脚下|这格))";
    private static final Pattern SPAWN = Pattern.compile(
            "(?:把|将)?(?:我|我的|我的个人)?" + HOME + "(?:改|定|设|设置|挪|换|放|绑|绑定)(?:在|到|成|为|至)?" + SITE
            + "|(?:把|将|用)?" + SITE + "(?:做|当|当作|改成|设为|设置成|作为|定为|记成|设成)(?:我|我的)?" + HOME);
    private static final String STATE = "([\\p{IsHan}]{1,9}?)";
    private static final String DURATION = "(" + N + "(?:分钟|秒钟|秒|分半钟?|小时))";
    private static final String LEVEL = "(?:(" + N + ")级的?)?";
    private static final String DOSE = "(?:给我|帮我|让我|我想要|我要|我需要|我)?(?:再)?(?:来|加上|开|上|挂|套|施加|加|获得|整|弄|吃|给|要)?(?:个|一个|上)?";
    private static final Pattern STATUS = Pattern.compile(DOSE + LEVEL + STATE + "(?:状态|效果)?(?:, *)?(?:持续|维持|保持|时间|给我|来|要)?(?:为|到)? *" + DURATION);
    private static final Pattern STATUS_FIRST = Pattern.compile(DOSE + DURATION + "(?:的)?" + LEVEL + STATE + "(?:状态|效果)?");
    private static final Pattern CLEAR = Pattern.compile(
            "(?:把|给|将)?(?:我|我身上|我的|我身上的)?(?:当前|现在)?(?:全部|所有|一切)?(?:增益和减益|药水效果|状态效果|药效|负面和正面效果|状态|效果)"
                    + "(?:都|全部|全|全都|统统)(?:给我)?(?:清除|消掉|清空|清理|去掉|移除|清掉|解除|洗掉)");
    private static final Pattern CURE = Pattern.compile(
            "(?:把|给|将)?(?:我身上的|身上的|我的|我)?" + STATE + "(?:状态|效果)?(?:帮我|给我|单独|只)?(?:清掉|解除|消除|解掉|解一下|清除|去除|去掉|清理|移除)");
    private static final Pattern ENCHANT = Pattern.compile(
            "(?:给|为|在)?(?:手里|主手|手上|我手里|我手上|我的主手)?(?:的)?(?:物品|装备|武器)?(?:加个|加|上|打|打上|来个|加上|附上|附魔|附|附个|附加)"
                    + "(?:个|一个)?(?:附魔)? *(" + N + ")?(?:级的?)?" + STATE + "(?:附魔)?(" + N + ")?级?");
    private DialoguePlayer() {}

    static String rewrite(String text, SlotLexicon lexicon) {
        String location = CoordinateFrame.rewrite(text);
        if (location != null) return location;
        Matcher m = EXPERIENCE.matcher(text);
        if (m.matches() && (m.group(1) != null || m.group(5) != null)) {
            String unit = m.group(4);
            if (text.contains("等级") && unit.equals("点") || text.contains("点数") && unit.equals("级")) return null;
            String value = m.group(3) + unit;
            if (m.group(2).matches(LOSS)) return "扣我" + value + "经验";
            if (m.group(2).matches(ADD)) return "给我加" + value + "经验";
            return "把我的经验设为" + value;
        }
        m = THERE.matcher(text);
        if (m.matches()) return "把我传到玩家 " + m.group(1) + " 身边";
        m = BRING.matcher(text);
        if (m.matches()) return "把玩家 " + m.group(1) + " 传到我身边";
        if (SPAWN.matcher(text).matches()) return "设置我的重生点";
        if (CLEAR.matcher(text).matches()) return "清除我身上所有效果";
        m = CURE.matcher(text);
        if (m.matches()) {
            SlotLexicon.Entry type = lexicon.byId(m.group(1));
            if (type != null && type.effect != null) return "清除我的" + m.group(1) + "效果";
        }
        if (Targeting.has(text, "秒", "分钟", "分半", "小时")) {
            m = STATUS_FIRST.matcher(text);
            if (m.matches()) return status(m.group(1), m.group(2), m.group(3), lexicon);
            m = STATUS.matcher(text);
            if (m.matches()) return status(m.group(3), m.group(1), m.group(2), lexicon);
        }
        if (Targeting.has(text, "附", "主手", "手上", "手里")) {
            m = ENCHANT.matcher(text);
            if (!m.matches() || (m.group(1) != null && m.group(3) != null)) return null;
            SlotLexicon.Entry entry = lexicon.byId(m.group(2));
            if (entry == null || entry.enchant == null) return null;
            String level = m.group(1) == null ? m.group(3) : m.group(1);
            if (level != null && (Utterance.integer(level) < 1 || Utterance.integer(level) > entry.level)) return null;
            return "附魔" + m.group(2) + (level == null ? "" : level + "级");
        }
        return null;
    }

    private static String status(String duration, String level, String name, SlotLexicon lexicon) {
        SlotLexicon.Entry entry = lexicon.byId(name);
        if (entry == null || entry.effect == null) return null;
        return "给我" + duration.replace("秒钟", "秒") + (level == null ? "" : level + "级") + name;
    }
}

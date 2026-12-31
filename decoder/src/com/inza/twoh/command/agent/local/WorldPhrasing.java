package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EN: Normalize complete spoken alternatives, not isolated substrings (in particular, do
 * not erase a second task). These rewrites still have to pass both learned classifiers.
 * 中文：只对完整说法消歧，不截取一半执行。此处仅生成规范的自然语言，仍须经过模型和参数校验。
 */
final class WorldPhrasing {
    private static final String PREFIX = "(?:请|请你|请帮我|麻烦|帮忙|帮我|替我|现在|快|快点|马上|直接|赶紧|立刻|给我|我想要|我要)?";
    private static final String END = "(?:一下|就好|就行|了|吧|呗|哈|啊|呀|谢谢|得了){0,2}";
    private static final String SWITCH = "(?:设|调|改|换|切|变|弄|转|切换|跳|更改|调整|设置)(?:一下|下)?(?:成|到|为|回|至)?";
    private static final String MODE = "(?:生存|创造|冒险|旁观|观察者)";
    private static final String NAME = "(?:玩家)?[a-zA-Z0-9_]{1,16}";
    private static final String N = TimeExpressions.NUMBER;
    // “饱食” is also a registered potion alias. A request to fill the bar is not
    // a request for one tick of the default amplifier (nor the hunger debuff).
    private static final String FILL = "(?:拉|回|补|加|填|恢复到|补到|加到)满";
    private static final String FOOD = "(?:饱食度?|饥饿(?:值|条)?)";
    private static final Pattern FULL_FOOD = Pattern.compile(PREFIX
            + "(?:(?:把|给|帮)?(?:我的?)?" + FOOD + "(?:给我|帮我)?" + FILL
            + "|(?:给我|帮我)?" + FILL + "(?:我的)?" + FOOD + "(?:给我)?)" + END);
    private static final Pattern FEED_PLAYER = Pattern.compile("(?:请|麻烦|现在|直接)?(?:给|帮)(" + NAME + ")" + FILL + FOOD + END);
    private static final Pattern FRIEND_TP = Pattern.compile("把小伙伴 *(" + NAME + ") *传到我(?:身边|这里|这儿|这)" + END);
    private static final Pattern SELF_MODE = Pattern.compile(PREFIX
            + "(?:(?:把|给|让)?我?(?:的)?(?:游戏)?模式" + SWITCH + ",?(?:我要|要)?"
            + "|(?:从|关掉我?的?)" + MODE + "(?:模式)?,?" + SWITCH
            + "|(?:我)?(?:想|想要|要)(?:玩|当)?(?=" + MODE + "(?:模式|,)))"
            + "(" + MODE + ")(?:模式)?(?:,(?:给我|帮我)?(?:改|换|切|调)(?:一下|下))?" + END);
    private static final Pattern NAME_MODE = Pattern.compile(PREFIX + "(?:把|改|换|调|切换|更改|调整|设置) *(" + NAME
            + ") *的(?:游戏)?模式(?:改|调|设置|切换)?(?:为|成|到)(" + MODE + ")(?:模式)?" + END);
    private static final Pattern LEVEL = Pattern.compile(PREFIX + "(?:(?:把|将)?(?:世界|游戏|现在的)?难度)?"
            + "(?:" + SWITCH + "|拉到|调至|来玩|开|升到|降到)(?:游戏|世界)?(最难|最高|最高级|困难|普通|简单|和平)"
            + "(?:难度|档|级难度)?(?:吧?,(?:给我|帮我)?(?:改|换|切|调)(?:一下|下)?难度)?" + END);
    private static final Pattern WEATHER_LOCK = Pattern.compile(PREFIX
            + "(?:不让天气(?:自己|自动)(?:变化|切换|变换)|让天气不再(?:自己|自动)(?:变化|切换|变换)|(?:把)?天气(?:锁死|固定住|锁住))" + END);
    private static final Pattern WEATHER_UNLOCK = Pattern.compile(PREFIX
            + "(?:把|将)?(?:天气(?:锁定|锁|固定)(?:取消|解除|去掉)|(?:解除|取消)(?:天气锁定|天气固定|天气锁))" + END);
    private static final Pattern CLEAR = Pattern.compile(PREFIX
            + "(?:清除天气|停止降雨|(?:把雨关掉|停雨|别下了|雨停一下),(?:现在要|给我|换成|调成)?晴天|(?:把|让)?天气(?:换|改|调)成晴朗)" + END);
    private static final Pattern WEATHER = Pattern.compile(PREFIX + "(?:把|将)?" + SWITCH
            + "(?:天气|天候),(?:现在|我要|要|给我|来个|来点|换成|调成)?(下雨|雷雨|雷暴|雷阵雨|晴天|晴朗|雨天)" + END);
    private static final Pattern CLOCK = Pattern.compile(PREFIX
            + "(?:(?:把|将)?(?:游戏|世界)?(?:时间|时刻|时钟|钟|昼夜)?"
            + SWITCH + ",?(?:现在|我要|要|我想|现在要)?|(?:我)?(?:要|想|想要)(?:看|看看)?)"
            + "(正午|中午|白天|夜晚|晚上|半夜|午夜|日落|黄昏|黎明|日出|清晨|太阳(?:刚)?(?:初升|升起|落山))"
            + "(?:那一刻|的时候|那会)?(?:,(?:给我|帮我)?(?:调|换|切)(?:过去|一下|下))?" + END);
    private static final Pattern EXACT_TIME = Pattern.compile(PREFIX
            + "(?:把|将)?(?:游戏|世界)?(?:时间|时钟)?(?:" + SWITCH + "|拨到|定在)(?:一天的|今天的|当天的)?(?:第)?("
            + N + ")(?:个)?(?:游戏)?刻" + END);
    private static final Pattern ADVANCE = Pattern.compile(PREFIX + "(?:让|把|将)?(?:世界|游戏)?(?:时间|时钟|钟)?(?:拨快|走过|流过|快进|多过|推进|往前调|向前拨)"
            + "(" + N + ")个?(?:游戏)?刻" + END);
    private static final Pattern POINT = Pattern.compile(PREFIX
            + "(?:(?:我|让我)?(?:死了|死后|以后|从今以后)?(?:就|直接)?(?:在这儿?|在这里|在原地|在当前位置)(?:重生|复活)"
            + "|(?:我|让我)(?:重生|复活)在(?:我站的地方|这里|这儿|当前位置|原地)"
            + "|(?:把|将)?(?:当前位置|这儿|这里|我脚下|我现在的位置)(?:作为|当|当做|设置成|设为)(?:我的|我)?(?:个人)?(?:重生点|复活点|出生点)"
            + "|(?:给自己|给我)?(?:记|设|设置)(?:个|一个)?(?:我的)?(?:重生点|复活点)在(?:这|这里|这儿|原地))" + END);

    private WorldPhrasing() {}

    private static String mode(String value) {
        return value.replace("观察者", "旁观");
    }

    static String normalize(String s) {
        s = Targeting.disambiguateOnline(s);
        if (s.startsWith("把小伙伴")) {
            Matcher m = FRIEND_TP.matcher(s);
            if (m.matches()) return "把玩家" + m.group(1).replace("玩家", "") + "传到我身边";
        }
        if (s.contains("满") && Targeting.has(s, "饱食", "饥饿")) {
            if (FULL_FOOD.matcher(s).matches()) return "把我的饥饿值补满";
            Matcher m = FEED_PLAYER.matcher(s);
            if (m.matches()) return "把" + m.group(1) + "的饱食度拉满";
        }
        if (Targeting.has(s, "模式", "创造", "生存", "冒险", "旁观", "观察者")) {
            Matcher m = SELF_MODE.matcher(s);
            if (m.matches()) return "切换到" + mode(m.group(1)) + "模式";
            m = NAME_MODE.matcher(s);
            if (m.matches()) return "把玩家" + m.group(1).replace("玩家", "") + "切换到" + mode(m.group(2)) + "模式";
        }
        if (s.contains("难度") || s.contains("最难")) {
            Matcher m = LEVEL.matcher(s);
            if (m.matches()) return "切换到" + (m.group(1).startsWith("最") ? "困难" : m.group(1)) + "难度";
        }
        if (Targeting.has(s, "天气", "雨", "晴天")) {
            if (WEATHER_LOCK.matcher(s).matches()) return "停止天气循环";
            if (WEATHER_UNLOCK.matcher(s).matches()) return "恢复天气循环";
            if (CLEAR.matcher(s).matches()) return "天气改成晴天";
            Matcher m = WEATHER.matcher(s);
            if (m.matches()) return "天气改成" + m.group(1);
        }
        if (s.contains("刻")) {
            Matcher m = EXACT_TIME.matcher(s);
            if (m.matches()) return "把时间调成" + m.group(1) + "刻";
            m = ADVANCE.matcher(s);
            if (m.matches()) return "把时间推进" + m.group(1) + "刻";
        }
        if (Targeting.has(s, "午", "天", "晚", "午夜", "半夜", "清晨", "日落", "日出", "黄昏", "太阳", "黎明")) {
            Matcher m = CLOCK.matcher(s);
            if (m.matches()) {
                String part = m.group(1);
                if (Targeting.has(s, "想看", "要看") && !s.contains(",")) return s;
                if (part.contains("太阳")) part = part.contains("落") ? "日落" : "清晨";
                return "把时间调到" + part;
            }
            s = s.replace("白天十二点", "中午十二点").replace("白天12点", "中午12点");
        }
        if (Targeting.has(s, "复活", "重生", "出生点") && POINT.matcher(s).matches()) return "把这里设为我的重生点";
        return s;
    }
}

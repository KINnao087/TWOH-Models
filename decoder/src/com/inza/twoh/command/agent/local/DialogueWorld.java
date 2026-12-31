package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolve a spoken topic and its requested value before running the normal world/action decoder. */
final class DialogueWorld {
    private static final String N = TimeExpressions.NUMBER;
    private static final String YOU = "(?:帮我|给我|替我|让我|我要|我想要|我想|我选)?";
    private static final String SET = "(?:改|回|换|设|设置|变|调整|调|调节|改动|切|开|开启|切换|拉|转|转变|弄|拨|跳|跳转|快进|快进到|过渡)(?:一下|下)?(?:成|回到|到|为|至|回)?";
    private static final String END = "(?:一下|就好|就行|去|了|回去|过来|吧|呀|呗){0,2}";
    private static final String MODE = "(生存|冒险|创造|旁观|观察者|旁观者)";
    private static final String DIFF = "(困难|和平|普通|简单)";
    private static final String TIME = "(正午|中午|晌午|白天|白日|夜晚|晚上|黑夜|夜里|午夜|半夜|日落|落日|黄昏|傍晚|日出|黎明|拂晓|破晓)";
    private static final String RAIN = "(晴天|放晴|晴朗|大晴天|晴|下雨|降雨|雨天|大雨|小雨|雨水|雨|雷雨天|雷雨|雷暴|雷阵雨|打雷下雨)";
    private static final String DURATION = "(" + N + "(?:秒钟?|分钟|分半钟?|小时))";
    private static final Pattern MODE_TARGET = Pattern.compile(YOU + "(?:把我(?:的)?|我)?(?:游戏)?(?:模式)?"
            + SET + "(?:玩|成)?" + MODE + "(?:模式)?" + END);
    private static final Pattern WANT_MODE = Pattern.compile(
            "(?:我(?:想|想要|要|选)|让我|给我|我想改回)(?:玩|换成|切回|换回|当)?" + MODE
                    + "(?:模式)?" + END + "(?:, *(?:给我|帮我)?" + SET + END + ")?");
    private static final Pattern DIFFICULTY = Pattern.compile(YOU + "(?:(?:把|将)?(?:游戏|世界|服务器|地图)?(?:的)?难度(?:给我|帮我)?)?"
            + "(?:先)?" + SET + "(?:个)?" + DIFF + "(?:难度)?" + END);
    private static final Pattern WANT_DIFF = Pattern.compile(YOU + "(?:玩)?" + DIFF + "(?:难度)?" + END
            + "(?:, *(?:给我|帮我)?(?:" + SET + "难度|难度" + SET + "))" + END);
    private static final Pattern CLOCK = Pattern.compile(YOU + "(?:(?:把|将|从)?(?:游戏|世界|当前)?(?:的)?(?:时间|时辰|时钟|钟|现在|" + TIME + "))?"
            + SET + "(?:个)?" + TIME + "(?:时分|的时候)?" + END);
    private static final Pattern TICKS = Pattern.compile(YOU + "(?:(?:把|将|给)?(?:游戏|世界)?时间)?(?:再|往后)?"
            + "(增加|加上|加|添加|推进|快进|跳过|推后|多走|拨快|设置为|设为|改到|调到|定到|设到|设置成|调成)"
            + "(" + N + ")(?:个)?(?:游戏)?刻(?:游戏时间|时间)?" + END);
    private static final Pattern PRECIPITATION = Pattern.compile(YOU + "(?:(?:把)?天气)?(?:再)?(?:给|开个|来点|来场|来一场|来一阵|来|安排点|安排|整点|整|" + SET + ")?"
            + RAIN + "(?:呗|吧)?(?:, *)?(?:(?:让它|让雨|给我)?(?:持续|维持|下上|来|保持|下)?"
            + DURATION + ")?" + END);
    private static final Pattern DURATION_FIRST = Pattern.compile(YOU + "(?:来|来个|下|安排|给|放|弄|整|让它下|让它|要|持续)"
            + DURATION + "(?:的)?" + RAIN + END);
    private static final Pattern SUN = Pattern.compile(YOU + "(?:(?:把|让)?(?:这场|外面的|现在的)?(?:雨|雷雨|雨水|大雨|雷暴)"
            + "(?:给我)?(?:赶走|停下|停掉|停了|停一停|停下来|赶跑|收起来|收掉|结束|散掉|清掉|停)"
            + "|(?:结束|停掉|赶走|收掉|停|清掉|停止)(?:这场|当前的|现在的)?(?:雨|雷雨|雨水|大雨|雷暴|降雨|下雨))" + END);
    private static final String DOMAIN = "(天气|时间|昼夜|日夜)";
    private static final Pattern UNLOCK = Pattern.compile(YOU + "(?:让" + DOMAIN + "(?:能|可以)?(?:自己|自动|正常|自由)(?:变|变化|流动|切换|更替|走)了?, *)?"
            + "(?:解除|去掉|解开|关闭|取消)" + DOMAIN + "(?:的)?(?:锁|锁定|冻结)" + END);
    private static final Pattern FREEZE = Pattern.compile(YOU + "(?:把|让)?" + DOMAIN + "(?:就)?(?:留在|定在|停在|保持在|维持在)"
            + "(?:现在|当前|这一刻|这个时候|此刻|这一秒|目前的状态)(?:,? *(?:给我)?(?:锁住|锁定|定住|固定住|锁死|冻结))?" + END);
    private static final Pattern RULE = Pattern.compile(YOU + "(?:把|让|将|给我)?" + DOMAIN
            + "(?:的)?(?:变化|循环|轮转|更替|流动)?(?:给我|帮我|可以|能)?(?:自己|自动|正常|继续)?"
            + "(恢复|继续|解锁|变化|流动|走动|转起来|变起来|更替|锁住|暂停|锁死|停下|冻结|定住|固定|保持不变|停下来|锁定)" + END);
    private static final Pattern HEAL = Pattern.compile(YOU + "(?:把|将)?(?:我|我的)?(?:刚掉的|损失的|剩下的?|掉的|那点|这点|差的){0,2}"
            + "(?:血量|生命值|血条|血|生命)(?:给我|帮我)?(?:(?:补|加|回|恢复)(?:上|回来|一下)?,? *)?"
            + "(?:恢复到满|补到满|回满|补满|加满|填满|拉满|回到满|补到满格)" + END);
    private static final Pattern HEIGHT = Pattern.compile(YOU + "(?:把我|我|将我)?(?:竖直|垂直|原地)?(?:往|向)?"
            + "(上移|抬高|升高|上升|提高|上浮|上挪|抬升|上去|下降|下移|降低|下落|下挪|下去)"
            + "(" + N + ")(?:格|个方块|米|方块)" + END);
    // Weather polarity takes priority over surface nouns. Only consume a
    // complete request, never "雨" from a cancellation or a quoted instruction.
    private static final Pattern END_RAIN = Pattern.compile(
            YOU + "(?:把|让)?(?:这场)?(?:雨|雨水|下雨|雷暴|雷雨|大雨)(?:给我)?(?:收|停|结束|收掉|停下|关掉|赶走|散)(?:一下|了|下|掉|起来)?" + END
                    + "(?:, *(?:我这|这里|这边|游戏)?(?:掉帧|卡顿|好卡|太卡|太吵|看不清|要出门|要赶路|得赶路|想截图)" + END + ")?");
    private static final Pattern PLAIN_RAIN = Pattern.compile(YOU
            + "(?:来|下|安排|给我下|来一|开)(?:场|点|个|次)?(?:不打雷|没有雷声|不带雷|不带闪电|没有闪电)的(?:雨|小雨|大雨|雨天)" + END);
    private static final Pattern TEST_LIGHT = Pattern.compile(
            YOU + "(?:把时间|时间)?" + SET + TIME + "(?:我想|我|让我)?(?:看看|看下|试试)(?:亮不亮|黑不黑|暗不暗|够不够亮|光线|效果)" + END);
    private static final Pattern KEEP_ITEMS = Pattern.compile(
            "(?:我|我的)?(?:背包|背包里|物品栏里|包里|身上)(?:的)?(?:物品|东西|道具|装备)?(?:死亡|死了|死后|挂了|重生后)(?:也)?(?:帮我|给我|要)?(?:留着|保留|保留着|留下|别掉)" + END);
    private static final Pattern KEEP_SWITCH = Pattern.compile(
            "(?:(?:这个|这次|本|新)(?:存档|世界|周目|服|地图|局)|开局(?:福利)?)?" + YOU
                    + "(打开|开启|开|来个|开个|启用|关闭|关|取消|关掉|禁用)(?:我的|本服的)?(?:死亡不掉落|死亡保留背包|死亡保留物品)" + END);
    private static final Pattern RULE_VALUE = Pattern.compile(YOU + "(?:把|将)?(天气|昼夜|日夜|时间)(?:的)?(?:自动)?(?:循环|变化|交替)"
            + "(?:设置|改|设|调)(?:成|为|到)? *(是|否|开|关|真|假|true|false|开启|关闭|启用|禁用)" + END, Pattern.CASE_INSENSITIVE);
    private static final Pattern REPLACE_MODE = Pattern.compile(
            "(?:退出|取消|关掉|关闭|不玩)(?:我的?|当前的)?" + MODE + "(?:模式)?" + END + ", *" + YOU + SET + MODE + "(?:模式)?" + END);
    static String explicit(String text) {
        if (END_RAIN.matcher(text).matches()) return "把天气调成晴天";
        if (PLAIN_RAIN.matcher(text).matches()) return "设置天气为下雨";
        Matcher m = TEST_LIGHT.matcher(text);
        if (m.matches()) return "把时间设为" + m.group(1);
        if (KEEP_ITEMS.matcher(text).matches()) return "开启死亡不掉落";
        m = KEEP_SWITCH.matcher(text);
        if (m.matches()) return (m.group(1).matches("关闭|关|取消|关掉|禁用") ? "关闭" : "开启") + "死亡不掉落";
        m = RULE_VALUE.matcher(text);
        if (m.matches()) return cycle(m.group(1), m.group(2).matches("(?i)是|开|真|true|开启|启用"));
        m = REPLACE_MODE.matcher(text);
        if (m.matches() && !m.group(1).equals(m.group(2))) return "切换到" + m.group(2) + "模式";
        return null;
    }

    private static final Pattern PLAY = Pattern.compile(
            "(?:(?:这次|这局|这回|这把|本次)?(?:开局|挑战|比赛|游戏|存档)?(?:我|给我)?(?:选|用|设|要|来|玩|试试|想要))" + DIFF
                    + "(?:难度)?(?:, *(?:帮忙|帮我|给我|麻烦)?" + SET + "(?:游戏)?难度)" + END);
    private static final Pattern RESTORE = Pattern.compile(
            "(?:帮我|给我)?(?:恢复|恢复到|改回|重设为|切回)(?:默认的?|原本的?|之前的?)?" + DIFF + "难度" + END);
    private static final Pattern SWITCH_MODE = Pattern.compile(
            "(?:我(?:也)?(?:参加|要玩|想玩)(?:解谜|生存|游戏|比赛|竞技|挑战|跑酷|冒险), *)?(?:分我去|给我个|切我到|我想切到|切换成|让我玩|把我设成)"
                    + MODE + "(?:模式)?(?:试试|看看)?" + END);
    private static final Pattern CONTRAST_TIME = Pattern.compile(
            "(?:跳过|跳掉|快进过)(今晚|夜晚|黑夜|晚上|白天|今天白天), *(?:直接|换成|快进到|切到|跳到)?" + TIME + END);
    private static final Pattern CLOCK_FACE = Pattern.compile(
            YOU + "(?:把)?(?:游戏|世界)?(?:时钟|时间|钟|钟表)" + SET + "(中午|正午|半夜|午夜|夜里)(?:十二|12)点(?:整)?" + END);
    private static final Pattern LONG_WEATHER = Pattern.compile(
            "(?:我要|我想|给我)?(?:常驻|保留|锁住|固定|保持)(?:这个|现在的|当前的)?天气, *(?:关|关掉|关闭|停|停掉|禁用)(?:自动)?天气(?:循环|变化)" + END);
    private static final Pattern RESTORE_CYCLE = Pattern.compile(
            "(?:把|给我)?(?:解除|解开|取消|关掉)?" + DOMAIN + "(?:的)?(?:锁定|锁|冻结)(?:解除|解开|解了|去掉)?, *(?:恢复|重新|允许|正常)(?:正常|自然|自动)?(?:变化|流动|循环|变天|过白天黑夜|交替)" + END);

    private DialogueWorld() {}

    static String rewrite(String s) {
        Matcher m = PLAY.matcher(s);
        if (!m.matches()) m = RESTORE.matcher(s);
        if (m.matches()) return "把难度调成" + m.group(1);
        m = SWITCH_MODE.matcher(s);
        if (m.matches()) return "切换到" + m.group(1) + "模式";
        m = CONTRAST_TIME.matcher(s);
        if (m.matches() && (m.group(1).contains("白天") ? m.group(2).matches("黑夜|夜晚|晚上|夜里") : m.group(2).matches("白天|白日")))
            return "把时间设为" + m.group(2);
        m = CLOCK_FACE.matcher(s);
        if (m.matches()) return "把时间设为" + (m.group(1).matches("中午|正午") ? "正午" : "午夜");
        if (LONG_WEATHER.matcher(s).matches()) return cycle("天气", false);
        m = RESTORE_CYCLE.matcher(s);
        if (m.matches() && Targeting.has(s, "解除", "解开", "取消", "关掉", "解了", "去掉")) return cycle(m.group(1), true);
        m = CLOCK.matcher(s);
        if (m.matches()) {
            String v = m.group(2);
            if (v.matches("黎明|日出|破晓|拂晓")) v = "黎明";
            else if (v.matches("正午|中午|晌午")) v = "正午";
            else if (v.matches("夜晚|黑夜|晚上|夜里")) v = "夜晚";
            else if (v.matches("午夜|半夜")) v = "午夜";
            else if (v.matches("傍晚|黄昏|日落|落日")) v = "黄昏";
            else v = "白天";
            return "把时间设为" + v;
        }
        m = TICKS.matcher(s);
        if (m.matches()) {
            boolean set = m.group(1).matches("设置为|设为|改到|调到|定到|设到|设置成|调成");
            return (set ? "把时间定在" : "给时间加上") + m.group(2) + "刻";
        }
        m = DIFFICULTY.matcher(s);
        if (!m.matches()) m = WANT_DIFF.matcher(s);
        if (m.matches()) return "把难度调成" + m.group(1);
        m = MODE_TARGET.matcher(s);
        if (!m.matches()) m = WANT_MODE.matcher(s);
        if (m.matches()) return "切换到" + m.group(1).replace("观察者", "旁观").replace("旁观者", "旁观") + "模式";
        m = UNLOCK.matcher(s);
        if (m.matches()) {
            if (m.group(1) != null && !m.group(1).equals(m.group(2))) return null;
            return cycle(m.group(2), true);
        }
        m = FREEZE.matcher(s);
        if (m.matches()) return cycle(m.group(1), false);
        m = RULE.matcher(s);
        if (m.matches() && !s.equals(m.group(1) + m.group(2)))
            return cycle(m.group(1), m.group(2).matches("恢复|继续|解锁|变化|流动|走动|转起来|变起来|更替"));
        if (SUN.matcher(s).matches() || s.equals("放晴")) return "把天气调成晴天";
        m = PRECIPITATION.matcher(s);
        if (m.matches() && !s.equals(m.group(1))) return weather(m.group(1), m.group(2));
        m = DURATION_FIRST.matcher(s);
        if (m.matches()) return weather(m.group(2), m.group(1));
        if (HEAL.matcher(s).matches()) return "给我回满血";
        m = HEIGHT.matcher(s);
        if (m.matches()) return "把我往" + (m.group(1).matches("下降|下移|降低|下落|下挪|下去") ? "下" : "上")
                + "移" + m.group(2) + "格";
        return null;
    }

    private static String cycle(String topic, boolean on) {
        return (on ? "开启" : "关闭") + (topic.equals("天气") ? "天气循环" : "昼夜循环");
    }

    private static String weather(String weather, String duration) {
        String target = weather.contains("雷") ? "雷雨" : weather.contains("晴") ? "晴天" : "下雨";
        return "设置天气为" + target + (duration == null ? "" : duration.replace("秒钟", "秒"));
    }
}

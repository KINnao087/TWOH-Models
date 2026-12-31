package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Joined requests with one explicit topic. Do not drop arbitrary text around a comma.
 * Two independent state directives can merge only when both name the same switch and value.
 */
final class LinkedRequest {
    private static final String PREFIX = "(?:请|帮我|先|给我|麻烦|现在|快|直接|就|再|我这边|我这){0,3}";
    private static final String END = "(?:了|吧|呗|就好|就行|一下|啊|啦|谢谢){0,3}";
    private static final String PLACE = "(?:在我(?:这|这里|旁边|这边|身边|脚下|这儿|站的地方|现在的位置|站的位置|周围|附近)|在这里|在原地|在这儿|在脚下)";
    private static final String TOOL = "(?:镐|镐子|剑|刀|剑鞘|斧头|斧|铲子|铲|锄头|弓|弩|钓鱼竿|工具|武器|装备|三叉戟)";
    private static final String ADV = "(?:先|再|给我|现在|暂时|直接|先给我|帮我|就|继续){0,2}";
    private static final String SKY = "(?:天气|气候|变天)";
    private static final String DAY = "(?:太阳|太阳月亮|时间|日夜|白天黑夜|昼夜)";
    private static final String DOMAIN = "(" + SKY + "|" + DAY + ")";
    private static final String CYCLE = "(?:的)?(?:自动|自然)?(?:循环|切换|交替|轮换|流动|变化|变换|更替|轮转|走动)";
    private static final String ON = "恢复|重开|开|打开|开启|启动|继续|启用|允许";
    private static final String OFF = "关|关闭|关掉|关上|冻结|停掉|暂停|停下|锁住|禁用|停止|固定|关了|锁死";
    private static final String TOGGLE = "(" + ON + "|" + OFF + ")";
    private static final Pattern A = Pattern.compile(PREFIX + TOGGLE + "(?:一下|下|个)?" + DOMAIN + CYCLE + END);
    private static final Pattern B = Pattern.compile(PREFIX + "(?:把|将)?" + DOMAIN + CYCLE + ADV + "(?:按)?" + TOGGLE + END);
    private static final Pattern MOVE = Pattern.compile(PREFIX + "(?:让)?" + DOMAIN + "(?:还是|恢复)?(?:让它)?(?:继续|接着|可以|能|自动|自然|正常|自己|自由){1,3}(?:变|变化|走|动|转|跑|切换|更替|轮转|流动)" + END);
    private static final Pattern STOP = Pattern.compile(PREFIX + "(?:别|不要|不让|别让|不要让)(?:再|让)?" + DOMAIN
            + "(?:再|继续)?(?:自动|自己|自然)?(?:轮换|更替|变化|变|走|流动|交替|循环|切换)" + END);
    private static final Pattern KEEP = Pattern.compile(PREFIX + "(?:把|将)?(?:死后|死亡)?(?:的)?(?:保留物品|保留背包|死亡不掉落|死亡保留物品|死亡保留背包)" + ADV + TOGGLE + END);
    private static final Pattern DROP = Pattern.compile("(?:死了|挂了|死后|死亡后)(?:就|也)?(?:该|应该|要|得|会)?(不?)(?:再)?掉(?:东西|物品|装备|背包)" + END);
    private static final Pattern FREEZE = Pattern.compile(PREFIX + "(?:停|保持|留|固定|定)在(?:现在|当前|这)(?:的)?(?:这个点|这个时间|个点|一刻|这个时刻|这一刻)" + END);
    private static final Pattern SOURCE = Pattern.compile("(?:这边|我这边|这里|我这|这|外面)?(?:(?:怪物|怪|小怪|僵尸|小白|骷髅|苦力怕|蜘蛛|敌人|雨|雷雨|雨水|阳光|人|资源|材料|光线|难度|亮度)(?:太多|太少|太暗|太亮|太强|不够|下得好烦|下得太久|太厉害)"
            + "|还不够(?:难|简单|刺激|安全)|(?:这|我这)?(?:引雷戟|三叉戟|弓|剑|装备|工具|武器|新武器)还没(?:试|测试|做完|玩过|用过)|(?:屋顶|墙|地板|地面|楼顶|房子|桥)还差几块)(?:了|呢|啊|啦)?");
    private static final Pattern NO_ACTION = Pattern.compile("要求|要是|只有|如果|假如|明天|刚才|说|讲|想过|没让|别|不要|拒绝|假装|让你|问|指令|命令|需要|帮忙|执行|给我|查|调成|改成|先|然后|再去|应该|是否|听|假设|教|等到|希望|要不要|之前|取消|还要|以后|记录|当我");
    private static final Pattern PRIOR_DIFF = Pattern.compile("(?:别用|不要用|别开|不想玩|不用)(和平|简单|困难|普通)(?:难度)?" + END);
    private static final Pattern DARK = Pattern.compile("(?:天|天色|时间)(?:给我)?(?:调|弄|变|改)(?:成)?(黑|亮)" + END);
    private static final Pattern PURPOSE = Pattern.compile("(.{2,36}?)(?:,? *(?:拿去|用来|用它|我要去|方便我|好让我|让我|我要|我好|去|继续)?(?:催树|催熟|交易|搭桥|盖房子?|盖完房|挖矿|赶路|造房子|钓鱼|铺路|修房子|种地|照明|合成|打怪|下矿|过河|起飞|练手|试试)(?:用|去|了|吧)?)");
    private static final Pattern HAND = Pattern.compile("(?:这|那)(?:个|把|件)" + TOOL + "我(?:现在|正|正在)?(?:拿着|握着|手上|手里|拿在手里)");
    private static final Pattern REMAINDER = Pattern.compile("(?:我|我这里|我这|我这边)?(?:还)?(?:差|缺|缺少|需要)(.{2,20})");
    private static final Pattern REASON = Pattern.compile("(?:(?:拿去|用来|去)?(?:交易|打怪|赶路|催树|铺路|挖矿|盖房|建房|钓鱼|照明|种地)|就(?:在我(?:这|脚下|身边|旁边|这儿|这里)|在这里))" + END);
    private LinkedRequest() {}

    static boolean isAllocation(String text) {
        // A complete delivery followed by the purpose of the goods; no free-form second action.
        return text.matches(TimeExpressions.NUMBER + "(?:块|个|颗|根|组|条|份|只|把|张|枚|片)[\\p{IsHan}]{1,12}给我[，,](?:拿去|用来)(?:交易|钓鱼|照明|种地|挖矿|赶路|催树|建房|铺路)" + END);
    }

    private static String cycle(String subject, boolean on) {
        return (on ? "开启" : "关闭") + (subject.matches(SKY) ? "天气循环" : "昼夜循环");
    }

    private static String rule(String clause) {
        Matcher m = A.matcher(clause);
        if (m.matches()) return cycle(m.group(2), m.group(1).matches(ON));
        m = B.matcher(clause);
        if (m.matches()) return cycle(m.group(1), m.group(2).matches(ON));
        m = MOVE.matcher(clause);
        if (m.matches()) return cycle(m.group(1), true);
        m = STOP.matcher(clause);
        if (m.matches()) return cycle(m.group(1), false);
        if (clause.matches("(?:别|不要)(?:再)?(?:自己|自动|自然)变天" + END)) return cycle("天气", false);
        m = KEEP.matcher(clause);
        if (m.matches()) return (m.group(1).matches(ON) ? "开启" : "关闭") + "死亡不掉落";
        m = DROP.matcher(clause);
        if (m.matches()) return (m.group(1).isEmpty() ? "关闭" : "开启") + "死亡不掉落";
        return null;
    }

    static String normalize(String text) {
        String[] part = text.split(" *, *", -1);
        if (part.length == 1) {
            String value = rule(text);
            if (value != null && !DROP.matcher(text).matches() && !MOVE.matcher(text).matches()) return value;
            Matcher goal = PURPOSE.matcher(text);
            if (goal.matches() && Targeting.has(goal.group(1), "给", "发", "换", "回", "切", "拿", "领"))
                return goal.group(1).replaceFirst("^先", "");
            return text;
        }
        if (part.length != 2 || part[0].isEmpty() || part[1].isEmpty()) return text;
        String a = part[0], b = part[1], left = rule(a), right = rule(b);
        if (right != null && (right.equals(left) || right.equals("关闭昼夜循环") && FREEZE.matcher(a).matches()))
            return right;
        if (left != null || right != null) return text;
        Matcher prior = PRIOR_DIFF.matcher(a);
        if (prior.matches() && b.contains("难度") && !b.contains(prior.group(1))) return b;
        Matcher dark = DARK.matcher(a);
        if (dark.matches() && (dark.group(1).equals("黑") ? b.matches("(?:换|改|切|调)(?:成|到|回)(?:夜晚|晚上|夜里|黑夜)" + END)
                : b.matches("(?:换|改|切|调)(?:成|到|回)(?:白天|白日)" + END))) return b;
        Matcher missing = REMAINDER.matcher(a);
        if (missing.matches() && b.matches("(?:请)?(?:帮我|给我)(?:补上|补齐|发来|送来|补一下)" + END))
            return "给我" + missing.group(1);
        if (HAND.matcher(a).matches() && b.matches("(?:给它|给这把|帮我)(?:上|附|加|打).{2,10}"))
            return b.replaceFirst("^(?:给它|给这把|帮我)(?:上|附魔|附|加|打)", "主手附魔");
        if (REASON.matcher(b).matches() && !NO_ACTION.matcher(b).find()) return a;
        if (b.matches("(?:高度|纵坐标|Y轴)(?:不变|别变|保持不变|不动)") && a.matches(".{0,6}(?:向|往|朝)[东南西北].{1,10}格")) return a;
        if (b.matches("(?:就)?(?:传送?|送|带)到[他她](?:身边|旁边|那里|的位置)") && a.matches("(?:把|将)?我(?:送|传送|带|传)(?:过去找|去找|到|去) *(?:玩家 *)?[A-Za-z0-9_]{1,16}")) return a;
        if (SOURCE.matcher(a).matches() && !NO_ACTION.matcher(a).find()) return b;
        if (SOURCE.matcher(b).matches() && !NO_ACTION.matcher(b).find()) return a;
        return text;
    }

    static String summon(String text, SlotLexicon lexicon) {
        Matcher m = SPAWN.matcher(text);
        if (!m.matches()) return null;
        String noun = m.group(2);
        if ("骡子".equals(noun)) noun = "骡";
        if ("驴子".equals(noun)) noun = "驴";
        SlotLexicon.Entry entry = lexicon.byId(noun);
        if (entry == null || entry.mob == null) return null;
        return "召唤" + (m.group(1) == null ? "1" : m.group(1)) + "只" + noun;
    }
    private static final Pattern SPAWN = Pattern.compile("(?:就?" + PLACE + ")?(?:给我|帮我)?"
            + "(?:叫来|叫出|叫|放|召来|召唤|刷|刷出|生成|变出|弄出|招来|造出|召出|召唤出) *("
            + TimeExpressions.NUMBER + ")?(?:匹|条|个|头|只|名|位)? *([\\p{IsHan}]{1,16}?)(?:出来|过来|来)?" + END);
}

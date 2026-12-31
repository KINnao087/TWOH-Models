package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Second-pass surface grammar for spoken Chinese. Match every word, including the
 * recipient and any clause boundary. The result is text for the regular classifiers,
 * not an executable command. No arbitrary clause deletion or recursive rewrites.
 */
final class DialogueForm {
    private static final String N = TimeExpressions.NUMBER;
    private static final String USER = "(?:我自己|我|自己|(?:玩家 *)?(?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z0-9_]{1,16}+)";
    private static final String BAG = "(?:的)?(?:背包|物品栏|包裹|包)(?:中|里(?:面)?)?";
    private static final String THING = "([\\p{IsHan}]{1,20})";
    private static final String UNIT = "(?:组半?|个|支|枝|把|块|根|只|瓶|桶|张|枚|件|条|颗|本|片|双|份|顶|辆|朵|柄|碗|面)?";
    private static final String QUANTITY = "(半组|" + N + UNIT + ")";
    private static final String ORDER = QUANTITY + " *" + THING;
    private static final Pattern FILL = Pattern.compile(
            "(?:往|在|给|朝) *(" + USER + ") *" + BAG + "(?:再)?(?:填|塞|发|放|送|补|加|装)(?:进|入|上|点|些|去)? *" + ORDER);
    private static final Pattern RECEIVE = Pattern.compile(
            "(?:让|使)? *(" + USER + ") *(?:这里|这儿|这边|这|那边)?(?:想|要|想要)?(?:再)?(?:领|拿|领到|收|领取|收到|获得|得到|来|收下) *" + ORDER);
    private static final Pattern SEND = Pattern.compile(
            "(?:给|拿给|发给|送给|交给|递给|送|发|奖励|补给|补|赏|塞给|分给) *(" + USER
                    + ") *(?:再)?(?:补|发|加|来|整|送|拿|装|补发|弄|发放)?(?:上|去)? *" + ORDER);
    private static final Pattern POST = Pattern.compile(
            "(?:把|将|拿|来|要|给我来|我要)? *" + ORDER
                    + " *,? *(?:直接)?(?:塞|放|送|交|发|给|装)(?:到|进|入|给)? *(" + USER + ") *" + BAG);
    private static final Pattern TOPIC = Pattern.compile(
            "(?:我)?(?:还缺|缺|还差|需要|想要|想拿|还想要) *" + THING
                    + " *, *(?:给|发给|送给|补给|补|送|发|再给) *(" + USER + ") *(?:补|发|来|拿|再来)? *" + QUANTITY);
    private static final Pattern CATEGORY = Pattern.compile(
            "(?:给我|发我|来|送我|拿|发|给我来|给我发)(?:一点|一批|一些|点|些)(?:物资|材料|补给|吃的|食物|装备|工具|道具)(?:给我)?"
                    + " *, *(?:就|要|就要|拿|来|给我|具体要)?" + ORDER);
    private static final Pattern SIMPLE = Pattern.compile(
            "(?:我想要|我想拿|我还要|我需要|领|来|给我来|再来|给我整|整|拿|我要|再给我|补给我) *" + ORDER);
    private static final Pattern NON_SINGLE = Pattern.compile(
            "如果|当我|要是|假如|每隔|每次|并且|然后|再帮|顺便|接着|否则|别|取消|算了|不要|不想|先不|如何|怎么|指令|命令|解释|说过|告诉|模组|原版|整合包|刷怪笼|自定义|命名|一群|一套|背包里已有|补到|凑齐|至少|最多|随机"
                    + "|停止(?!下雨|降雨|雨|雷暴|雷雨)|禁止|撤销|等我|无需|不许|放弃|不必|想知道|再说|每当|除非|已经|以为|复述|假设|只说|帮我准备|帮忙准备|[?？]");
    private static final Pattern PREFIX = Pattern.compile(
            "^(?:(?:劳驾|请你|请|快点|麻烦你|麻烦|麻烦帮忙|拜托|帮个忙|帮忙|帮我|替我|现在就|现在|赶紧|快(?!进)|立刻|马上|直接|这次|这回|这一把|这局|还是|就现在)(?: *, *)?){1,3}");
    private static final Pattern END = Pattern.compile(
            "(?:[, ]*(?:就可以了|就好|就够了|就行了|就行|就成|就够|谢谢你|谢啦|谢谢|多谢|麻烦了|拜托了|吧|呗|哈|呀|啊|啦|嘛)){1,3}$");
    // Closed first-person reasons; no additional player, number, condition or second imperative.
    private static final String ACTIVITY = "(?:采矿|挖矿|探险|赶路|赶时间|进村|出村|进城|睡一觉|找他|找她|跑图|看风景|起飞|飞|拍照|截图|录视频|开荒|打怪|建房|测试光影|练手|开工|下矿|出发|去下界|睡觉|去采矿|回家|钓鱼)";
    private static final Pattern ASIDE = Pattern.compile(
            "(?:我(?:现在|这里|这边)?(?:得|想|要|想要|先|正|正在|还要|准备|准备去|在|要去|正要|打算|必须)" + ACTIVITY + "(?:了)?"
                    + "|" + ACTIVITY + "(?:要紧|比较重要|的时候到了)|(?:这儿|我这里|这里|外面|现在|这边)?(?:也)?太(?:黑|暗|亮|危险|难|吓人|慢|热|冷|简单|麻烦|晚)了"
                    + "|(?:日出|日落|落日|太阳|末班车|天亮|时间)(?:应该)?还(?:来得及|赶得上)|正合适|现在就下|想睡一觉|(?:找不到|看不见|跟不上)[他她]了|要(?:进村|出发|打怪|下矿)了|(?:挖|采集)(?:矿石|煤|黑曜石|钻石|木头|石头|铁矿石)(?:呢|中)|(?:测下|测试|测一下)(?:空手|武器|近战|远程)伤害|我(?:再|想再)(?:打|玩|来|试)(?:一次|一局|一把|一回))");
    private static final Pattern AGAIN = Pattern.compile("(.{2,40}?)(我(?:想)?再(?:玩|打|试)(?:一次|一回|一局|一把)|让我(?:走|跑|飞|挖|打)完(?:这段路|这次|这一趟|这局|这一段))");

    private DialogueForm() {}

    static String rewrite(String input, SlotLexicon lexicon) {
        String text = Normalizer.normalize(input, Normalizer.Form.NFKC).trim();
        if (text.length() < 2 || text.length() > 80) return null;
        text = text.replaceFirst("[!。]+$", "").trim();
        String joined = LinkedRequest.normalize(text);
        boolean aside = !joined.equals(text);
        if (NON_SINGLE.matcher(joined).find()) return null;
        text = joined;
        text = PREFIX.matcher(END.matcher(text).replaceFirst("")).replaceFirst("").trim();
        int comma = text.indexOf(',');
        if (comma > 0 && comma == text.lastIndexOf(',')) {
            String a = text.substring(0, comma).trim(), b = text.substring(comma + 1).trim();
            if (ASIDE.matcher(a).matches()) {
                text = PREFIX.matcher(b).replaceFirst("");
                aside = true;
            }
            else if (ASIDE.matcher(b).matches()) {
                text = END.matcher(a).replaceFirst("");
                aside = true;
            }
        }
        Matcher again = AGAIN.matcher(text);
        if (again.matches()) text = again.group(1);
        String object = transfer(text, lexicon);
        if (object != null) return object;
        String summon = LinkedRequest.summon(text, lexicon);
        if (summon != null) return summon;
        String world = DialogueWorld.rewrite(text);
        if (world != null) return world;
        String player = DialoguePlayer.rewrite(text, lexicon);
        if (player != null) return player;
        return aside && !text.contains(",") && !RequestIntegrity.reportsAction(text) ? text : null;
    }

    private static String transfer(String s, SlotLexicon lexicon) {
        Matcher m = FILL.matcher(s);
        if (!m.matches()) m = RECEIVE.matcher(s);
        if (!m.matches()) m = SEND.matcher(s);
        if (m.matches()) return deliver(m.group(1), m.group(2), m.group(3), lexicon);
        m = POST.matcher(s);
        if (m.matches()) return deliver(m.group(3), m.group(1), m.group(2), lexicon);
        m = REVERSED.matcher(s);
        if (m.matches()) return deliver(m.group(3), m.group(1), m.group(2), lexicon);
        m = TOPIC.matcher(s);
        if (m.matches()) return deliver(m.group(2), m.group(3), m.group(1), lexicon);
        m = CATEGORY.matcher(s);
        if (!m.matches()) m = SIMPLE.matcher(s);
        return m.matches() ? deliver("我", m.group(1), m.group(2), lexicon) : null;
    }

    private static final Pattern REVERSED = Pattern.compile(ORDER + " *(?:给|发给|送给|交给) *(" + USER + ")");

    private static String deliver(String who, String count, String noun, SlotLexicon lexicon) {
        // Keep the container: "两瓶蜂蜜" means two honey bottles, not honey blocks.
        if (count.endsWith("瓶") || count.endsWith("桶")) {
            String unit = count.substring(count.length() - 1);
            String full = noun + unit;
            if (unit.equals("桶") && "牛奶".equals(noun)) full = "奶桶";
            if (unit.equals("桶") && "岩浆".equals(noun)) full = "熔岩桶";
            if (unit.equals("瓶") && "蜂蜜".equals(noun)) full = "蜂蜜瓶";
            SlotLexicon.Entry type = lexicon.byId(full);
            if (type == null || type.item == null) return null;
            noun = full;
            count = count.substring(0, count.length() - 1) + "个";
        }

        return ItemPhrasing.give(who, count, noun, lexicon);
    }

    static boolean compatible(String request, LocalPlan plan) {
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE || plan.kind == LocalPlan.Kind.LIGHTNING
                || plan.kind == LocalPlan.Kind.ARMOR) return false;
        if (plan.kind == LocalPlan.Kind.SUMMON || plan.value.startsWith("summon "))
            return Targeting.has(request, "召", "招来", "刷", "生成", "叫", "放", "变出", "弄出", "造出");
        return plan.value.startsWith("give ") || plan.value.startsWith("effect ") || plan.value.startsWith("tp ")
                || plan.value.startsWith("experience ") || plan.value.startsWith("spawnpoint ")
                || plan.value.startsWith("enchant ") || plan.value.startsWith("time ")
                || plan.value.startsWith("weather ") || plan.value.startsWith("difficulty ")
                || plan.value.startsWith("gamemode ") || plan.value.startsWith("gamerule ");
    }
}

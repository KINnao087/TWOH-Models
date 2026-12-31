package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EN: Resolve spoken units against a complete registry word before slot extraction. An
 * unknown modifier may never turn "a bucket of something" into an empty bucket.
 * 中文：先解决量词和物品名共用的词（如“一桶水”），再让原模型和解码器判断是否能执行。
 * 这里的输出仍是自然语言，不是命令。玩家名中包含数字时不猜数字边界。
 */
final class ItemPhrasing {
    private static final String N = TimeExpressions.NUMBER;
    private static final String NAME = "(?:玩家 *)?(?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z_0-9]{1,16}+(?![a-zA-Z_0-9])";
    private static final String WHO = "(?:我自己|我|自己|" + NAME + ")";
    private static final String THING = "[\\u4e00-\\u9fff]{1,18}?";
    private static final String POLITE = "(?:请|请你|麻烦|帮我|替我|快|现在|直接|赶紧|能不能)?";
    private static final String END = "(?:吧|呗|啊|呀|就行|就好|谢谢)?";
    private static final String Q = "(?:(?:" + N + ")(?:个|块|颗|把|根|组半?|支|瓶|张|件|枚|本|份|条|只|双|座|片|扇)?|半组|仨|俩)";
    private static final Pattern SQUEEZED = Pattern.compile("[a-zA-Z_][a-zA-Z_0-9]*[0-9]+(?:个|块|颗|把|根|组|瓶|张|件|枚|本(?!人)|份|条|只|双|级|桶)");
    // A complete named delivery may put the amount first. Match the entire
    // object, validate its registry entry and retain the literal addressee.
    private static final String SUM = "(?:" + N + ")组(?:再加|外加|加上|加|零|又|多)(?:" + N
            + ")(?:个|块|颗|根|支|瓶|张|枚|本|条|只|片)?";
    private static final String AMOUNT = "(?:" + SUM + "|" + Q + ")";
    private static final Pattern BAG = Pattern.compile(POLITE + "(?:把|将)? *(" + AMOUNT + ") *(" + THING
            + ") *(?:直接)?(?:放进|放到|发到|塞进|送到|给到|放入|发进) *(" + WHO
            + ") *(?:的)?(?:背包|包|物品栏)(?:里面|里|中)?" + END);
    private static final Pattern RECIPIENT = Pattern.compile(POLITE + "(?:把|将|拿)? *(" + AMOUNT + ") *(" + THING
            + ") *(?:直接)?(?:发给|交给|送给|分给|递给|给到|给) *(" + WHO + ")" + END);
    private static final Pattern EMPHATIC = Pattern.compile(POLITE + "(?:给|发给|送给|奖励给|交给) *(" + NAME
            + ") *本人 *(?:发|送|补发|拿|再发|加|来)? *(" + AMOUNT + ") *(" + THING + ")" + END);
    private static final Pattern BUCKET = Pattern.compile("(" + N + ")?桶(牛奶|奶|熔岩|岩浆|水|热带鱼|鳕鱼|鲑鱼|河豚)(?!桶)");
    // Do not silently substitute an empty bucket for an unknown fluid
    // or a modded container. Both noun edges must survive tokenization.
    private static final Pattern EDGE = Pattern.compile(
            "(?:[ ,，。:：;；!！?？、.\\d]|$|吗|吧|呢|呗|啊|哈|呀|哦|嘛|了|就|谢谢|可以|好吗|行吗|要给|送给|给|交给|发给|发来|发到|发他|留|递给|拿给|来|拿来|拿去|拿着|加到|用用|用来|用完|用着|用(?:$|[,，。!！])|救急|放进|放到|到我|塞给|塞进|塞到|分给|发我|补我|补给|不够|不太够|快没|没了|缺|我想|我现|我只|我缺|我要|直接|这个|去做|都发|麻烦|的话|送我|丢给|还要|我还|放我)");
    private static final String LEAD = "(?:^|[，,。:：;；!！?？a-zA-Z_0-9零一二两三四五六七八九十百千个组仨俩再送我给来要缺发点补拿得是的]|没|没有|想要|需要)";
    private static final Pattern EMPTY = Pattern.compile(LEAD + "(?:铁|空|空铁)?桶");
    private static final Pattern FILLED = Pattern.compile(LEAD + "(?:牛奶|奶|岩浆|熔岩|水|热带鱼|鳕鱼|鲑鱼|河豚|装水的)桶");
    static boolean compatibleBucket(String text, String command) {
        if (text.indexOf('桶')<0 || !command.contains("bucket ")) return true;
        Pattern noun = command.contains(":bucket ") ? EMPTY : FILLED;
        if (!noun.matcher(text).find()) return false;
        for (int i=text.indexOf('桶'); i>=0; i=text.indexOf('桶',i+1)) {
            if (!EDGE.matcher(text).region(i+1,text.length()).lookingAt()) return false;
        }
        return true;
    }
    private static final Pattern TANK_CONTENT = Pattern.compile(
            "(?:(?:半|四分之.|少半|大半|多半|[0-9]点[0-9])桶|桶半|倒[掉入在出进]|[打取舀接灌盛装捞](?!(?:水的桶))" +
            "(?:上|来|满|一下|个|到|进|一|几|半|些|水|牛奶|熔岩|岩浆|桶|" + N + ")|桶(?:水|岩浆|熔岩|牛奶|奶)[的泥果汤草生晶])");
    // Only sum a stack count and loose pieces of *one* complete registry name.
    // In particular, keep "两组钻石再加十个苹果" as two separate actions for the API.
    private static final Pattern STACK_PLUS = Pattern.compile(POLITE + "(?:给|发给|送给|拿给|发|送|补给) *(" + WHO
            + ") *(?:来|拿|发|送|补|再来)? *(" + N + ")组(?:再加|再给|再加上|外加|另加|加上|加|零|又|多) *("
            + N + ")(?:个|块|颗|根|支|瓶|张|枚|本|条|只|片)?(" + THING + ")" + END);
    private static final Pattern GRANT = Pattern.compile(POLITE + "(?:发给|给|拿给|奖励给|送给|补给|送|发|赏|塞给|递给|来|拿|我要|我想要|我需要)"
            + "(" + WHO + ")? *(?:来|整|拿|发|补|再来|再发|再给|再补|补上)?(" + Q + ")(" + THING + ")" + END);
    private static final Pattern TOPIC = Pattern.compile(POLITE + "(" + THING + "),?(?:(?:请|麻烦)?(?:发给|给|送给|送|发|赏))"
            + "(" + WHO + ") *(" + Q + ")" + END);
    private static final Pattern QUANTITY = Pattern.compile(POLITE + "(" + THING + "),?(?:我)?(?:只要|想拿|想要|要|只需|需要|还要|还得领|来)"
            + "(" + Q + ")(?:,?给我)?" + END);
    private static final Pattern HELD = Pattern.compile(POLITE + "(?:(?:给|替|帮|在|把)?(" + WHO + ")?(?:的|拿的|拿着的|手里|手上|手里拿着的|手中|主手)?)"
            + "(?:这把|这件|这个|这双|那把|这)?(" + THING + ")(?:给我|帮我)?(?:上个?|加上|打上|打个|附魔上?|附个|附上?|来个|弄个|要)"
            + "(" + THING + ")(?:附魔)?(" + N + "|[IVX]{1,4})?级?" + END);
    private static final Pattern HEAL_NEGATIVE = Pattern.compile(POLITE + "(?:给|帮|替|为)?(" + WHO + ")?解(?:一下|个|下)?毒" + END);
    private static final Pattern CLEAR = Pattern.compile(POLITE + "(?:替|帮|把|给|为|将)?(" + WHO + ")(?:身上的?|的)?(" + THING + ")"
            + "(?:效果|状态)?(?:给我)?(?:去掉|撤了|删掉|消除|清掉|解除|消掉|移除|清除|取消掉?)" + END);
    private static final Pattern CLEAR_FIRST = Pattern.compile(POLITE + "(?:去除|清理|解除|移除|清除|驱散|删掉|取消|关了|关掉)"
            + "(" + WHO + ")(?:身上的?|的)?(" + THING + ")(?:状态|效果)?" + END);
    private static final Pattern EFFECT_ONE = Pattern.compile(POLITE + "(?:给|帮|替|为)(" + WHO + ")(?:上|来|加|挂|施加)?(?:一个|个)"
            + "(" + THING + ")(?:效果|状态)?((?:" + N + ")级)?" + END);
    private static final Pattern BED = Pattern.compile("(?:白|橙|品红|淡蓝|黄|黄绿|粉红|灰|淡灰|青|紫|蓝|棕|绿|红|黑)床");

    private ItemPhrasing() {}

    // Run before selecting a parser. "两桶水" is one filled item type
    // with quantity two, not a request for two empty buckets.
    static boolean filledContainer(String s) {
        return s.indexOf('桶')>=0 && BUCKET.matcher(s).find();
    }

    static String bucket(String s) {
        if (s.indexOf('桶')<0) return s;
        if (TANK_CONTENT.matcher(s).find()) return null;
        Matcher fluid = BUCKET.matcher(s);
        if (!fluid.find()) return s;
        if (!EDGE.matcher(s).region(fluid.end(),s.length()).lookingAt()) return null;
        String liquid = fluid.group(2);
        String item = liquid.equals("牛奶") ? "奶桶" : liquid + "桶";
        String result = fluid.replaceFirst((fluid.group(1) == null ? "一" : fluid.group(1)) + "个" + item);
        return BUCKET.matcher(result).find() ? null : result;
    }

    private static String player(String who) {
        if (who == null || who.contains("我") || who.equals("自己")) return "我";
        return who.startsWith("玩家") ? who.replace(" ", "") : "玩家" + who;
    }

    static String give(String who, String count, String name, SlotLexicon lexicon) {
        if (BED.matcher(name).matches()) name = name.substring(0, name.length() - 1) + "色床";
        SlotLexicon.Entry item = lexicon.byId(name);
        if (item == null || item.item == null || item.mob != null) return null;
        if (count.endsWith("半") || count.startsWith("半")) {
            if (item.stack % 2 != 0) return null;
            int whole = count.startsWith("半") ? 0 : Utterance.integer(count.substring(0, count.length() - 2));
            if (whole < 0 || whole > 16) return null;
            count = (whole * item.stack + item.stack / 2) + "个";
        }
        return "给" + player(who) + " " + count.replace("仨", "三个").replace("俩", "两个") + name;
    }

    static String normalize(String s, SlotLexicon lexicon) {
        if (SQUEEZED.matcher(s).find()) return null;
        if (s.contains("本人") || s.contains("放") || s.contains("包") || s.contains("物品栏")
                || Targeting.has(s, "送给", "发给", "交给", "分给", "递给", "给到", "组半", "半组")) {
            Matcher owner = EMPHATIC.matcher(s);
            String order = null;
            if (owner.matches()) order = give(owner.group(1), owner.group(2), owner.group(3), lexicon);
            if (order == null) {
                Matcher delivery = BAG.matcher(s);
                if (!delivery.matches()) delivery = RECIPIENT.matcher(s);
                if (delivery.matches()) order = give(delivery.group(3), delivery.group(1), delivery.group(2), lexicon);
            }
            // Continue through the same stack and bucket validation as a
            // canonical request. Do not retry on a shortened noun or quantity.
            if (order != null) s = order;
        }
        if (s.contains("组")) {
            Matcher sum = STACK_PLUS.matcher(s);
            if (sum.matches()) {
                SlotLexicon.Entry item = lexicon.byId(sum.group(4));
                if (item == null || item.item == null || item.mob != null || item.stack <= 1) return null;
                int stacks = Utterance.integer(sum.group(2)), pieces = Utterance.integer(sum.group(3));
                if (stacks < 1 || stacks > 15 || pieces < 1 || pieces >= item.stack) return null;
                return give(sum.group(1), (stacks * item.stack + pieces) + "个", sum.group(4), lexicon);
            }
        }
        if (s.contains("桶")) {
            s = bucket(s);
            if (s == null) return null;
            s = s.replace("空铁桶", "桶").replace("空桶", "桶").replace("铁桶", "桶");
        }
        if (s.contains("仨") || s.contains("俩") || s.contains("半") || s.contains("床") || s.startsWith("送")) {
            Matcher m = GRANT.matcher(s);
            String out = null;
            if (m.matches()) out = give(m.group(1), m.group(2), m.group(3), lexicon);
            if (out != null) return out;
            m = TOPIC.matcher(s);
            if (m.matches()) out = give(m.group(2), m.group(3), m.group(1), lexicon);
            if (out != null) return out;
            m = QUANTITY.matcher(s);
            if (m.matches()) out = give(null, m.group(2), m.group(1), lexicon);
            if (out != null) return out;
        }
        if (s.contains("仨") || s.contains("半组") || s.contains("组半")) return null;
        if (s.contains("毒")) {
            Matcher detox = HEAL_NEGATIVE.matcher(s);
            if (detox.matches()) return "清除" + player(detox.group(1)) + "的中毒效果";
        }
        if (Targeting.has(s, "去", "删", "清", "撤", "解", "除", "取消", "关了", "关掉", "散")) {
            Matcher m = CLEAR.matcher(s);
            if (!m.matches()) m = CLEAR_FIRST.matcher(s);
            if (m.matches()) {
                SlotLexicon.Entry effect = lexicon.byId(m.group(2));
                if (effect != null && effect.effect != null) return "清除" + player(m.group(1)) + "的" + m.group(2) + "效果";
            }
        }
        if (s.contains("个")) {
            Matcher m = EFFECT_ONE.matcher(s);
            if (m.matches()) {
                SlotLexicon.Entry effect = lexicon.byId(m.group(2));
                if (effect != null && effect.effect != null && effect.item == null && (effect.enchant == null || s.contains("效果") || s.contains("状态"))) {
                    return "给" + player(m.group(1)) + (m.group(3) == null ? "" : m.group(3)) + m.group(2) + "效果";
                }
            }
        }
        if (Targeting.has(s, "附", "上", "打", "要", "弄", "来")) {
            Matcher m = HELD.matcher(s);
            if (m.matches()) {
                SlotLexicon.Entry held = lexicon.byId(m.group(2)), enchant = lexicon.byId(m.group(3));
                if (held != null && held.item != null && enchant != null && enchant.enchant != null) {
                    return "给" + player(m.group(1)) + "主手的" + m.group(2) + "附魔" + m.group(3)
                            + (m.group(4) == null ? "" : m.group(4) + "级");
                }
            }
        }
        return s;
    }
}

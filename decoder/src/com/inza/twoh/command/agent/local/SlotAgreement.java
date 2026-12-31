package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * Typed ellipsis: a qualifier, a repeated parameter or a short second clause can
 * fill an existing slot. The network must agree on the action. Never use a
 * predicted number, player name or registry ID. No unrestricted wildcard clauses.
 */
final class SlotAgreement {
    private static final String UNIT = "(?:个|根|支|粒|本|份|张|条|把|件|颗|瓶|片|块|枚|组|只|面|顶|双|辆|扇)";
    private static final String GIVE = "(?:给我|给|我想要|我还要|送我|我要|拿|拿给我|发我|来|发给我|帮我拿|补给我|给我来)";
    private static final String WHERE = "(?:就)?(?:在)?(?:原地|这儿|这里|我这|我这位置|我这里|我这个位置|我的位置|我当前位置|脚下这格|脚下这一格|我脚下|我旁边|我身边|我站的位置)";
    private static final String SUMMON = "(?:在我这)?(?:给我|帮我)?(?:生成|放|刷|刷出|召出|召唤|召|弄出|叫来)(?:N|U)?(?:头|条|个|匹|名|只)?M(?:出来|来)?";
    private static final String PURPOSE = "(?:拿去|我好|我|用来|去|当|拿来)(?:点火|点门|交易|搭桥|钓鱼|摆设|照明|装饰|挖矿|种地|做饭|炼药|建房|盖房|防身|修工具|垫脚|做实验|试试|备用|测试)";
    private static final Pattern ITEMS = Pattern.compile(
            "(?:我还|我|还)?I(?:还缺|缺|差|少)N" + UNIT + "?,(?:给我|帮我|补给我|发给我|给我补|发我|补上|补我)"
            + "|" + GIVE + "(?:N" + UNIT + "?|" + UNIT + ")I(?:,?(?:" + PURPOSE + "|发我|给我|给我来|补给我|送给我|给我发)(?:一下|就好|就行)?)");
    private static final Pattern CONSISTENT = Pattern.compile(GIVE + "N打I,N(?:张|个|支|根|块|片|份|条|瓶|枚|本|件)");
    private static final Pattern NEARBY = Pattern.compile(SUMMON + "," + WHERE + "|" + WHERE + "," + SUMMON);
    private static final Pattern HAND = Pattern.compile(
            "(?:我|我现在)?(?:手上|手里的?|主手的?|正拿着的?|拿的|手持的)(?:这|那)?(?:把|件|个)?(?:弓|弩|剑|镐|镐子|斧|斧子|工具|武器|装备|钓竿|钓鱼竿|铲子)"
            + "(?:上|打|附|来|附魔|加|打上|附上)(?:个|一个)?(?:N级[HS]|[HS]N级?|[HS])");
    private static final Pattern XP_REPEAT = Pattern.compile(
            "(?:我|我这|I|附魔|修理|修装备|这边)(?:还差|就差|只差|差|还缺)N(点|级)(?:经验)?(?:了)?,(?:帮我|给我)?(?:补|加|涨|升|增加|添|给|发)N\\1(?:经验)?");
    private static final Pattern XP_SET = Pattern.compile(
            "(?:给|把|将|让)?(?:我|P)(?:的)?(?:本级|当前|这一等级的|现在的)?经验(?:等级|值|条|点数)?(?:填到|设成|设置为|调到|升至|调成|设为|改为|变为)N(?:点|级)");
    private static final Pattern XP_LEVEL = Pattern.compile(
            "我(?:也)?(?:想|要|按|用|就按)N级(?:开局|开始|进场),?(?:把)?经验等级(?:设置为|设为|改成|设成|调到)N");
    private static final Pattern XP_BONUS = Pattern.compile(
            "(?:奖励|犒劳|表扬)(?:一下|下)?P,(?:给|发给|奖给)(?:他|她)N(?:点|级)经验(?:值)?");
    private static final Pattern XP_DEDUCT = Pattern.compile(
            "(?:我(?:多拿|多领|多得|多收|多加)了N(?:点|级)经验(?:值)?,(?:帮我|给我)?(?:扣|扣掉|减掉|扣回去|扣回来)"
            + "|(?:拿我|扣我|收我)N(?:级|点)经验当(?:路费|惩罚|学费|费用)(?:吧)?,(?:扣|扣掉|减掉)(?:了)?(?:就行|就好)?)");
    private static final Pattern TRIAL = Pattern.compile("(?:我想试试|我想要|需要|给我|给我上个|加个|我需要)S(?:效果)?,(?:给我|来|持续|要|加|保持)N(?:秒|分钟|小时)");
    private static final Pattern SINGLE_EFFECT = Pattern.compile(
            "(?:只|单独)?(?:消掉|去掉|清|清除|清理|解除|移除|去除)(?:我|我的|身上的|我身上的)?S(?:效果|状态)?");
    private static final Pattern CREATIVE_PURPOSE = Pattern.compile(
            "(?:给我(?:开个|个|来个)|让我开|帮我开)创造(?:模式)?(?:我好|我想|方便我)?(?:拿下|试下|试用下|看下|用下|测试下)I");
    private SlotAgreement() {}

    static boolean repeatedUnit(String raw) {
        return raw.contains("打") && raw.matches("(?:发我|我要|给我|来|拿给我)" + TimeExpressions.NUMBER
                + "打[\\p{IsHan}]{1,12}[，,]" + TimeExpressions.NUMBER + UNIT);
    }

    static LocalPlan resolve(String raw, IntentModel model, SemanticModel.Network network) {
        if (raw.length() > 80 || raw.indexOf('?') >= 0 || raw.indexOf('？') >= 0) return null;
        Utterance u = Utterance.scan(SpokenInput.normalize(raw), model.lexicon);
        if (u == null || u.ambiguous || u.position != null || u.subjects.size() > 1 || u.amounts.size() > 2) return null;
        String t = u.text.replaceFirst("(?:谢谢|就好|吧|呗|呀|啊)$", "");
        int count = u.amounts.size(), n = count > 0 ? u.amounts.get(0).value : 1;
        int other = count == 2 ? u.amounts.get(1).value : -1;
        String who = u.player == null ? "@s" : u.player;
        if (n < 0 || n > 10000) return null;
        SemanticModel.Prediction p = network.predict(u.modelInput());
        if (p == null) return null;
        // In this frame the noun indicates the purpose of creative mode, not a second /give.
        // Never absorb a quantity or a separate clause requesting delivery.
        if ("CREATIVE".equals(p.action) && p.probability >= .8f && p.direct >= .8f && u.player == null && count == 0
                && u.subject != null && u.subject.item != null && CREATIVE_PURPOSE.matcher(t).matches())
            return LocalPlan.single("gamemode creative @s");
        if (!p.accepts(.72f)) return null;
        switch (p.action) {
            case "GIVE":
                if (u.player != null || u.subject == null || u.subject.item == null || u.subject.mob != null) return null;
                if (CONSISTENT.matcher(t).matches() && n * 12 == other) n = other;
                else if (!ITEMS.matcher(t).matches()) return null;
                if (t.contains("组")) n *= u.subject.stack;
                if (n <= 0 || n > 16 * u.subject.stack) return null;
                return LocalPlan.single("give @s minecraft:" + u.subject.item + " " + n);
            case "SUMMON":
                if (u.subject == null || u.subject.mob == null || u.player != null || count > 1 || n < 1 || n > 100
                        || !NEARBY.matcher(t).matches()) return null;
                return n == 1 ? LocalPlan.single("summon minecraft:" + u.subject.mob + " ~ ~ ~") : LocalPlan.summon(u.subject.mob, n);
            case "ENCHANT":
                if (u.subject == null || u.subject.enchant == null || u.player != null || count > 1
                        || n < 1 || n > u.subject.level || !HAND.matcher(t).matches()) return null;
                return LocalPlan.enchant("enchant @s minecraft:" + u.subject.enchant + " " + n, u.heldItem, "@s");
            case "XP_SET":
            case "XP_ADD":
                String operation;
                if (p.action.equals("XP_SET") && (XP_SET.matcher(t).matches() || n == other && XP_LEVEL.matcher(t).matches()))
                    operation = "set";
                else if (p.action.equals("XP_ADD") && (n == other && XP_REPEAT.matcher(t).matches()
                        || XP_BONUS.matcher(t).matches())) operation = "add";
                else if (p.action.equals("XP_ADD") && XP_DEDUCT.matcher(t).matches()) {
                    n = -n;
                    operation = "add";
                } else return null;
                if (t.contains("等级") && t.contains("N点")) return null;
                return LocalPlan.single("experience " + operation + " " + who + " " + n + (t.contains("N点") ? " points" : " levels"));
            case "EFFECT":
                if (!TRIAL.matcher(t).matches() || u.subject == null || u.subject.effect == null || count != 1 || n < 1) return null;
                int seconds = n * (t.endsWith("分钟") ? 60 : t.endsWith("小时") ? 3600 : 1);
                return seconds > 1000000 ? null : LocalPlan.single("effect give @s minecraft:" + u.subject.effect + " " + seconds + " 0");
            case "CURE":
                if (t.startsWith("别的留着,") || t.startsWith("其他保留,")) t = t.substring(t.indexOf(',') + 1);
                if (u.subject == null || u.subject.effect == null || !SINGLE_EFFECT.matcher(t).matches()) return null;
                return LocalPlan.single("effect clear @s minecraft:" + u.subject.effect);
            default: return null;
        }
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Exact compositional quantities for a single grant or XP change. */
final class SpokenAmounts {
    private static final String PERSON = "(?:玩家)?P(?:本人)?";
    private static final String ME = "(?:我自己|我|自己|本人)";
    private static final String OWNER = "(?:" + ME + "|" + PERSON + ")";
    private static final String XP = "(?:经验值|经验等级|经验)";
    private static final String MORE = "加上|增加|补回|补上|补|奖励|多加|再加|追加|提高|上调|提升|涨|升|发|加";
    private static final String LESS = "减去|减掉|减少|扣掉|扣除|扣走|下调|降低|罚掉|拿走|收走|收回|收|降|罚|减|扣";
    private static final Pattern NEGATIVE = Pattern.compile(LESS);
    private static final Pattern SIGN = Pattern.compile(MORE + "|" + LESS);
    private static final String VALUE = "N(?:级|点)";
    private static final Pattern DELTA = Pattern.compile(
            "(?:在现有基础上|在原有基础上|额外|从现在的数值)?(?:请|帮我|给我|替我|让我|我这边|我要|我想|我现在想|我想让你|现在|再|多|直接){0,3}"
            + "(?:"
            + "(?:给|让|从|为|帮|替)?" + OWNER + "的?(?:当前|现在|原有)?(?:" + XP + "(?:里|里面|上)?)?"
            + "(?:帮我|给我|直接|请|额外|多|再|另外|还要){0,2}D" + VALUE + XP + "?"
            + "|(?:把|将|从)?" + OWNER + "的?" + XP + "(?:里|里面)?(?:给我|请|再)?D" + VALUE
            + "|D(?:" + OWNER + "的?)?(?:" + VALUE + XP + "?|" + XP + VALUE + ")"
            + "|" + XP + "(?:给|让|帮|替)?" + OWNER + "(?:再|多)?D" + VALUE
            + "|D" + VALUE + XP + "给" + OWNER
            + "|" + VALUE + XP + "(?:给|帮|替)" + OWNER + "D"
            + "|(?:给|为)" + OWNER + "(?:额外|再)?D" + VALUE + XP
            + ")");
    private static final Pattern SET_LEVEL = Pattern.compile(
            "(?:(?:把|将|请|帮我|给我|让我|使|要|想要|我想把){0,2}" + OWNER
            + "?的?(?:现在的?|当前的?)?(?:经验条上?的?|经验)?等级(?:数字|数值)?"
            + "(?:给我|直接|帮我|请)?(?:调|改|拉|设|设置|调节|调整|更改|变|换)(?:到|成|为|至)N级?"
            + "|(?:给|把|将)?" + OWNER + "(?:的?经验等级|的?经验)?(?:直接|帮我)?(?:调整|改|拉|设|设置|调|变)(?:到|成|为|至)N级)");
    private static final String PIECE = "(?:个|条|颗|块|把|只|本|瓶|张|支|根|枚|份|件|双|顶|面|柄|片|卷|朵|盏|扇|辆|发)";
    private static final Pattern QUANTITY = Pattern.compile("(?:N组(?:(?:再加|外加|多加|又加|另外加|加上|加|又|多)N" + PIECE
            + "?|NN" + PIECE + "?|半)?|半组|N" + PIECE + "?)");
    private static final String SUPPLY = "(?:发放|奖励|发给|给|发|送给|送|来|补上|补充|补|拿给|塞给|塞|放|放进|放入|加|丢给|赏给|递给|分给|提供|弄|整|拿|填|多给|再给|扔给|加上|赏|给到|直接给)";
    private static final String BAG = "(?:我(?:的)?|自己的?)?(?:背包|包|物品栏|包裹)(?:里面|里|中)?";
    private static final String SELF = "(?:(?:给我|请|请你|帮我|替我|为我|我这边|再|额外|多|直接|也|还|就|我还|我想|我也|现在)){0,3}";
    private static final Pattern GRANT = Pattern.compile(SELF + "(?:"
            + SUPPLY + "(?:" + OWNER + ")?(?:(?:再|多|直接)?" + SUPPLY + ")?QI(?:给我|给我自己|过来|到" + BAG + ")?"
            + "|(?:给|往|向|在|放到)?" + BAG + "(?:多|再)?(?:给我)?(?:补上|放|放进|加|装|装入|填|发|塞|塞进|放入|添|多放)QI"
            + "|(?:给|向|往|为)" + OWNER + "(?:(?:的)?(?:背包|包|物品栏)(?:里|中)?)?(?:再|多|直接)?" + SUPPLY + "QI"
            + "|(?:把|将|发|拿|送|给|来)?QI(?:都|直接)?(?:拿|送|发|放|放进|塞进|交|发进|丢|发到)?(?:给|到)" + OWNER
            + "|(?:把|将|直接把|发)?QI(?:直接)?(?:送到|塞到|塞进|放进|发到|发进|放到|给到)" + OWNER + "的?(?:背包|包|物品栏)(?:里|中)?"
            + "|(?:本人|我|我还|我想|我也|我要|我就|我这边|我再)?(?:需要|还需要|想要|要|还想要|想拿到|想领|再领|领|想再领|再要|拿到|也要|得要|想得到)QI"
            + "|(?:我要|让我)(?:拿到|获得|得到|领到)QI"
            + "|(?:我|我这边|我还|背包里|我的包里)?(?:还差|差|缺|就差|还缺|差了|还少|就缺|缺少)QI,(?:请)?(?:给我|帮我)(?:补|补齐|补上|发下|发一下|发|补足|这些)"
            + "|I(?:还差|差|还缺|我还差|我就差|还少)Q,(?:请)?(?:给我|帮我)(?:补|补齐|补上|发下|发一下)"
            + "|I(?:给我|我想要|要|发给我|再给我|再发给我|我需要|帮我)(?:再|多)?(?:来|发|给|补|拿)?Q"
            + "|来点I,给我Q|我就要I,给我Q|给我I,?(?:数量|准确数量|就要|给我|要)Q"
            + ")");

    private static LocalPlan experience(Utterance u, String label, String t) {
        if (u.subject != null || u.amounts.size() != 1) return null;
        if (u.player != null && Targeting.has(t, "P给我", "P帮我", "P替我", "P为我", "P让我", "P请", "P来", "P说", "P要")) return null;
        int n = u.amounts.get(0).value;
        if (n < 0 || n > 10000) return null;
        String target = u.player == null ? "@s" : u.player;
        if (label.equals("XP_SET")) {
            if (SET_LEVEL.matcher(t).matches()) return LocalPlan.single("experience set " + target + " " + n + " levels");
            return null;
        }
        if (n == 0 || !t.contains("经验") || !(t.contains("N点") || t.contains("N级"))) return null;
        Matcher op = SIGN.matcher(t);
        if (!op.find()) return null;
        String word = op.group();
        int start = op.start(), end = op.end();
        if (op.find()) return null;
        String statement = t.substring(0, start) + "D" + t.substring(end);
        if (!DELTA.matcher(statement).matches()) return null;
        boolean debit = NEGATIVE.matcher(word).matches();
        if (debit && t.endsWith("给我")) return null;
        return LocalPlan.single("experience add " + target + " " + (debit ? -n : n)
                + (t.contains("N级") ? " levels" : " points"));
    }

    private static LocalPlan give(Utterance u, String t) {
        if (u.subject == null || u.subject.item == null || u.subjects.size() != 1 || u.amounts.size() > 3
                || "bucket".equals(u.subject.item) || t.indexOf('I') < 0 || t.indexOf('I') != t.lastIndexOf('I')) return null;
        // “来一只热带鱼” is a summon, not a request for its item. Require an
        // explicit inventory operation when an alias also names a living entity.
        if (u.subject.mob != null && !Targeting.has(t, "包里", "物品栏", "发给", "发我", "组", "个物品")) return null;
        Matcher q = QUANTITY.matcher(t);
        if (!q.find()) return null;
        String units = q.group();
        String sentence = t.substring(0, q.start()) + "Q" + t.substring(q.end());
        if (q.find() || !GRANT.matcher(sentence).matches()) return null;
        int stack = u.subject.stack;
        int count = u.amounts.size();
        long n;
        if (units.equals("半组")) {
            if (count != 0 || stack % 2 != 0) return null;
            n = stack / 2;
        } else {
            if (count == 0 || u.amounts.get(0).value <= 0) return null;
            n = u.amounts.get(0).value;
            if (units.contains("组")) {
                if (stack < 2) return null;
                n *= stack;
                if (units.endsWith("半")) {
                    if (count != 1 || stack % 2 != 0) return null;
                    n += stack / 2;
                } else if (count > 1) {
                    // In “一组零三个”, 零 may be a separate lexical token.
                    if (count == 3 && (!units.contains("组NN") || u.amounts.get(1).value != 0)) return null;
                    int remainder = u.amounts.get(count-1).value;
                    if (remainder <= 0 || remainder >= stack) return null;
                    n += remainder;
                }
            } else if (count != 1) return null;
        }
        if (n < 1 || n > 16L * stack) return null;
        return LocalPlan.single("give " + (u.player == null ? "@s" : u.player) + " minecraft:" + u.subject.item + " " + n);
    }

    static LocalPlan decode(Utterance u, String label) {
        if (u.position != null || u.heldItem != null || u.ambiguous) return null;
        if (label.equals("GIVE")) return give(u, SpokenEnvelope.trim(u.text));
        if (label.equals("XP_SET") || label.equals("XP_ADD")) return experience(u, label, SpokenEnvelope.trim(u.text));
        return null;
    }

    private SpokenAmounts() {}
}

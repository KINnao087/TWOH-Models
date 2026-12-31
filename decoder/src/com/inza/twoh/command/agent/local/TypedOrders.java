package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Validate the boundary between a known slot and an unknown compound. The
 * complete noun, not an embedded vanilla material, has to license the plan.
 * The fallback below consumes a whole typed frame, not isolated keywords.
 */
final class TypedOrders {
    private static final Pattern TOOL = Pattern.compile(
            "N(?:把|柄|件|双|顶|根|张)(?!(?:新的?|普通的?|原版的?|完整的?|全新的?|附魔的?)I)[\\p{IsHan}]{1,6}I"
            + "|I(?:长剑|剑|镐|锹|锤|刀|战斧|斧|铲|锄|弓|弩|头盔|胸甲|护腿|靴子|套装|盾牌|法杖|匕首|铠甲|碎片|粉末|锭)");
    private static final Pattern MODIFIER = Pattern.compile(
            "(?:单人|多人|双人|[0-9零一二三四五六七八九十]+人|极限|极地|虚空|天空|魔法|无限|超级|强化|变异|特殊|自定义|联机|团队|地狱|职业|随机)(?:的)?(?:创造|冒险|生存|旁观|观察者|和平|简单|普通|困难)"
            + "|(?:酸|毒|火|冰|岩浆|箭|流星|陨石|血|魔法|腐蚀|核辐射)雨|跨(?:服|界|维度|世界)|其他(?:维度|世界|服务器)");
    // A player ID may legitimately end in digits. If the following token is
    // a unit, those digits might instead be a duration or level. Never guess.
    private static final Pattern FUSED_AMOUNT = Pattern.compile(
            "[A-Za-z_][A-Za-z0-9_]*[0-9] *(?:秒|分钟|分半|小时|级|阶|倍)");
    private static final Pattern SPATIAL_DROP = Pattern.compile(
            "(?:原地|脚下|坐标|位置|地上|地面|附近|面前|眼前|周围|空中).{0,9}(?:放|刷|生成)|(?:放|刷|生成).{0,12}(?:地上|地面|脚下|坐标|位置|面前|眼前)");

    static boolean valid(String raw, LocalPlan plan, SlotLexicon names) {
        if (plan == null || plan.kind != LocalPlan.Kind.SINGLE) return true;
        String command = plan.value;
        if (command.startsWith("give ")) {
            if (SPATIAL_DROP.matcher(raw).find() && !has(raw, "包", "物品栏", "快捷栏")) return false;
            Utterance u = Utterance.scan(raw, names);
            if (u != null && TOOL.matcher(u.text).find()) return false;
        } else if (command.startsWith("effect give ")) {
            String text=Normalizer.normalize(raw,Normalizer.Form.NFKC);
            if (FUSED_AMOUNT.matcher(text).find() && !DirectiveSlots.singleMeasureFor(text,command.split(" ",4)[2])) return false;
        } else if (command.startsWith("experience ")) {
            Utterance u = Utterance.scan(raw, names);
            if (u != null && (u.text.contains("H") || u.heldItem != null)) return false;
            if (command.startsWith("experience add ") && has(raw, "填到", "填成", "填为", "设成", "设为", "设置为", "设置成", "直接填")) return false;
        } else if (command.startsWith("gamemode ") || command.startsWith("difficulty ")
                || command.startsWith("weather ") || command.startsWith("spawnpoint ") || command.startsWith("tp ")) {
            return !MODIFIER.matcher(raw.replace(" ", "")).find();
        }
        return true;
    }

    // Strip a small set of politeness particles, never a negative/conditional clause.
    private static final Pattern WRAPPER = Pattern.compile(
            "^(?:(?:能不能帮忙|能不能帮我|能不能|可不可以|麻烦你|麻烦|拜托|劳驾|请你|请|帮忙|现在就|现在|直接|马上|赶紧|立刻|赶快|先),? *){1,5}"
            + "|(?: *,?(?:就可以了|就行了|就好|就行|多谢|谢谢|辛苦了|麻烦了|谢啦|啊|吧|啦|呀|呗|哈|嘛|哦|。|!)){1,4}$");
    private static final Pattern DENY = Pattern.compile(
            "如果|假|万一|的话|等(?!级)|再说|之后|之前|然后|顺便|还要|同时|或者|还有|不|别|取消|作废|撤|算了|暂|禁止|没|等到|应该|他|她|大家|全体|我们|一起|他们|例子|说|教|懂|讲|念|怎么|什么|哪个|为什么|如何|是否|吗|哪|谁|讲解|原话|命令|指令|查|问|想象|预览|示范|显示|已经|刚刚|刚才|执行|延迟|下次|触发|声明|喊|通知|回头|时候|定时|等会|每|随后|只要|就要|再给|再帮|才|步骤|准备好|选中|转交|传话|\\?|[;“”\"‘’/]");
    private static final String HERE = "脚底下|脚下|脚底|原地|此地|此处|这里|这儿|这边|这块地|这格|这个点|这个格子|这一格|格子|地方|站着|站的|所在|当前|位置|坐标点|坐标|就在";
    private static final String COMMON = "麻烦你|麻烦|劳驾|请你|帮忙|帮我|给我|替我|为我|本人|自己|现在|直接|立刻|马上|赶快|赶紧|当前|这次|一下|一下子|这个号|这号|玩家|个人|我这边|这边|先|请|帮|给|替|为|的|你|我|把|将|就|来|啊|吧|呀|呗|P|,";
    private static final Pattern SUMMON = Pattern.compile(
            "(?:" + HERE + "|召唤出|召唤|召出|刷出|刷怪|生成|叫出|放出|变出|弄出|造出|出来|出现|数量|总共|一共|总数|选在|选|是|要|出|刷|召|叫|弄|放|变|这|站|在|只|头|匹|名|个|条|嘛|N|M|" + COMMON + ")++");
    private static final Pattern SUMMON_CUE = Pattern.compile("召|刷|生成|叫出|放出|变出|弄出|造出|(?:放|变|弄).{1,10}出来");
    private static final Pattern COUNT = Pattern.compile("N(?:只|头|匹|条|个|名)");
    private static final Pattern SPAWN = Pattern.compile(
            "(?:重生|复活|出生|地点|坐标点|点位|位置|坐标|点|设置|重新|设定|更新|定为|选定|作为|当作|改成|绑定|记作|设为|改到|改在|设到|设在|记在|固定|挪到|放到|放在|定在|绑在|存成|记录|用作|新的|在|到|成|为|是|选|设|记|定|绑|当|用|拿|让|这个|这|C|" + HERE + "|" + COMMON + ")++");
    private static final Pattern XP = Pattern.compile(
            "(?:经验点数|经验等级|经验条|经验值|经验|等级|正好|级别|数值|目标|级的|这一级|这级|本级|点数|进度|攒的|扣掉|扣去|扣除|扣下|扣|减去|减少|减掉|减|降低|下调|增加|加上|添加|提高|奖励|补发|额外|返还|补给|补|加|升|改|调整|调|设置|设|定|填|固定|变|到|成|为|至|让|还|再|点|级|N|" + COMMON + ")++");
    private static final Pattern XP_SUB = Pattern.compile("减|降低|下调|扣");
    private static final Pattern XP_ADD = Pattern.compile("加|补|奖励|返还|提高|升");
    private static final Pattern XP_SET = Pattern.compile("设|改|调|填|定|变|到|成|至");
    private static final Pattern XP_RELATIVE = Pattern.compile("减少|降低|下调|提高|增加");
    private static final Pattern NAMED = Pattern.compile("^(?:玩家)?P|(?:给|帮|替|为|让|把|将|送|设为|当作|作为|记作|改成|奖励|扣|扣掉|减|加)(?:玩家)?P|P(?:的|这号|这个号|那份|这边)");
    private static final Pattern FROM = Pattern.compile(
            "(?:(?:把|将|帮我|给我|请|世界|游戏|服务器|当前|这个|这局|难度|,))*从(和平|简单|普通|困难)(?:难度)?(?:改|调|切换|切|换|升|降|变)(?:回|成|到|为|至)(和平|简单|普通|困难)(?:难度)?");

    static LocalPlan parse(String raw, IntentModel fast) {
        String original = Normalizer.normalize(raw, Normalizer.Form.NFKC).trim();
        String core = WRAPPER.matcher(original).replaceAll("").trim();
        if (core.isEmpty() || DENY.matcher(core).find() || RequestIntegrity.blocked(core) || RequestIntegrity.reportsAction(core)) return null;
        java.util.regex.Matcher choice = FROM.matcher(core.replace(" ", ""));
        if (choice.matches() && core.contains("难度")) return LocalInterpreter.primary("难度调成" + choice.group(2));
        if (!has(core, "召", "刷", "生成", "叫出", "放", "弄", "变", "复活", "重生", "出生", "经验", "等级")) return null;
        Utterance u = Utterance.scan(core, fast.lexicon);
        if (u == null || u.ambiguous || u.text.length() > 36) return null;
        String s = u.text;
        if (u.player != null && !NAMED.matcher(s).find()) return null;
        String target = u.player == null ? "@s" : u.player;
        if (u.subject != null && u.subject.mob != null && u.subjects.size() == 1 && u.player == null
                && u.position == null && u.amounts.size() == 1 && COUNT.matcher(s).find()
                && SUMMON_CUE.matcher(s).find() && SUMMON.matcher(s).matches()) {
            int n = u.amounts.get(0).value;
            if (n < 1 || n > 128 || "wither".equals(u.subject.mob) || "ender_dragon".equals(u.subject.mob)) return null;
            if (has(s, "只要", "只给", "只在", "先来", "再", "拿", "召唤物", "召唤师", "召唤蛋", "刷怪笼", "变成", "在M", "给M", "变M")) return null;
            return n == 1 ? LocalPlan.single("summon minecraft:" + u.subject.mob + " ~ ~ ~") : LocalPlan.summon(u.subject.mob, n);
        }
        if (!u.subjects.isEmpty() || u.heldItem != null) return null;
        // "出生点" by itself can also denote the global world spawn.
        if (u.player != null && s.contains("出生") && !s.contains("个人")) return null;
        if (u.amounts.isEmpty() && has(s, "重生", "复活", "出生") && SPAWN.matcher(s).matches()
                && has(s, "设", "选定", "当", "定在", "定为", "绑", "放", "改", "记", "作为", "固定", "挪到", "用作")
                && !has(s, "世界", "删除", "清除", "传", "取消", "解除", "全局", "到P", "在P", "P所在", "P站", "P脚下", "P当前", "P的位置", "P的脚下", "P的坐标")) {
            if (u.position != null && has(u.position, ".", "^")) return null;
            // Java 1.16.5 resolves an omitted position against the command source.
            return LocalPlan.single("spawnpoint " + target + (u.position == null ? "" : " " + u.position));
        }
        if (has(s, "让我给", "请你给我给", "P来", "帮P给", "P请", "P为", "P帮", "P要")) return null;
        if (u.amounts.size() != 1 || u.position != null || !has(s, "经验", "等级") || !XP.matcher(s).matches()
                || !has(s, "N级", "N点") || has(s, "给我P", "P给", "P帮", "让P给", "我给P", "再", "还", "级别点", "为我")) return null;
        boolean minus = XP_SUB.matcher(s).find();
        boolean plus = XP_ADD.matcher(s).find();
        boolean absolute = XP_SET.matcher(XP_RELATIVE.matcher(s).replaceAll("")).find();
        if (minus && plus || absolute && (minus || plus) && !has(s,"到N","至N","到正好N","至正好N")
                || !minus && !plus && !absolute) return null;
        int n = u.amounts.get(0).value;
        if (n > 10000 || n == 0 && !absolute) return null;
        return LocalPlan.single("experience " + (absolute ? "set " : "add ") + target + " "
                + (minus && !absolute ? -n : n) + (s.contains("N级") ? " levels" : " points"));
    }

    private TypedOrders() {}
}

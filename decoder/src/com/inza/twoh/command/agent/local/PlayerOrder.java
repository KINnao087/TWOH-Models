package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * A single actor and a single named target. The GRU provides the verb and direction,
 * the grammar independently checks grammatical role, number and object. The only ID
 * ever returned is the original one from the validated Utterance scan.
 */
final class PlayerOrder {
    private static final String ID = "P";
    private static final Pattern ROLE = Pattern.compile(
            "(?:(?:我的)?(?:对面|游戏里|游戏中|服里|服内|咱们服|线上|在线)(?:的)?|我的)?"
            + "(?:这位|那个|这名|那个叫|这个|那位|对面那个)?"
            + "(?:败方玩家|游戏玩家|指定玩家|玩家|朋友|队长|号|账号|游戏角色|队友|测试号|小号|对手|敌人|敌方玩家|人)?"
            + "(?:名叫|名为|叫做|叫|名字叫|名字是|游戏名是|名称为|玩家名叫|玩家名为|玩家名是|名为)?"
            + ID + "(?:(?:这|那)(?:家伙|位|个人|名玩家|玩家|位玩家|个玩家|个号|号|个人物|个角色)|本人|的那个人|的那位玩家|的那位|的玩家|的人)?");
    private static final Pattern LEAD = Pattern.compile(
            "^(?:我点名|我这次|仅仅|这局|这把|在游戏里|在服里|就|仅|只|专门|单独|点名|再|我要你|我只想|我想要|给我|请|请你|"
            + "我要|我想|我需要你|要求|赶紧|帮忙|帮我|替我|替俺|帮|直接|立即|快|麻烦你|麻烦|现在|马上|用命令|用指令|强制|去把|来个|执行),?");
    private static final Pattern SOFT = Pattern.compile(
            ",?(?:搞起|动手|现在动手|给我办了|一下|一次|一遍|一回|就他|就她|这个人|一人|成不|就好|就行|得了|好了|好啦|完事儿?|行吗|好吗|可以吗|好伐|唔该|好嘛|急急急|辛苦了|了吧)$");
    private static final String VERB = "(?:杀|击杀|杀死|杀掉|杀了|杀咗|杀脱|杀喽|干掉|击毙|干死|搞死|整死|弄死|抹杀|消灭|当场处决|处决|处死|秒了|秒掉|秒杀|斩杀|斩了|宰|宰喽|宰掉|宰了|枪毙|处刑|一招秒杀|一刀秒杀|一击必杀|判死|判个死刑)";
    private static final String DIE = "(?:去世|死亡|死掉|死|毙命|阵亡|暴毙|挂掉|没命|去死|归西)";
    private static final String DO = "(?:(?:给我|给|就|直接|帮我|请|帮忙|立即|立刻|赶紧|快|原地|就地|在原地|现在|当场|马上|再|执行|麻烦|来次|用|强制)){0,4}";
    private static final String HIM = "(?:他|她|佢|这人|这个人|这个玩家)";
    private static final String ONLY = "(?:,?(?:马上|现在|立刻|直接)?(?:只杀他|只动他|别动其他人|只杀这一个人|执行|立刻执行|只对他一个人用这一下|让他重生|就他一个人))?";
    private static final Pattern KILL = Pattern.compile(
            "(?:" + VERB + "(?:这次|一下|一次|一个|目标|目标是|目标选|目标玩家|范围只限|指定|指定目标|的玩家是|的是|对象是)?P"
            + "|(?:让|令|使|叫|指定|让玩家)P" + DO + DIE
            + "|(?:送|让|给|使|送走)P" + DO + "(?:离世|去世|归西|毙命|死亡|上死亡画面)"
            + "|P(?:给我|请|直接|马上|立刻|就地|当场)" + DO + "(?:暴毙|阵亡|死亡|去世|死掉)"
            + "|(?:把|将|给)P(?:一击|一招|一刀)(?:毙命|击杀|杀死|干掉|秒杀)"
            + "|(?:给|把|将|对|对着|拿|给我把)P,?" + DO + "(?:来个|来次|来个直接|来一下|一下|执行|用)?" + VERB + "(?:掉|了)?"
            + "|(?:对|给|把|将)P(?:执行|用|发动|来个)(?:即死|死亡|死刑|一次即死)"
            + "|(?:结束|终结|收掉|收走|取走)(?:一下)?P的?(?:性命|生命|这条命)"
            + "|(?:给|把|将)?P(?:给我|就地|就|直接|立即|当场|原地|麻烦|帮我|马上)" + DO + "(?:把|给)?(?:" + HIM + ")?" + VERB + "(?:掉|他|她)?"
            + "|(?:给|把|将)?P(?:的)?(?:性命|生命|这条命)" + DO + "(?:结束|收走|终结|收了)"
            + "|(?:给|把|将)?P(?:给我)?(?:送去|送上|送到)(?:死亡画面|重生界面|死亡界面)"
            + "|(?:给|把|将)?P(?:,|这次|哦,|呀,|就是目标,|是目标,|卡在墙里了,|残血了,|被卡住了,|卡在方块里了,)"
            + DO + "(?:(?:给|将|把)?" + HIM + ")?" + DO + VERB + "(?:" + HIM + ")?"
            + "|(?:轮到|现在轮到|这次轮到|指定|选中|指定目标是|点名|目标|目标是|目标:|杀的人是|杀的人就是|要杀的就是|要你杀的就是|要你杀的是|玩家名为|名字是|名叫|名字叫)P了?,?"
            + DO + "(?:(?:把|给|将)?" + HIM + ")?" + DO + VERB + "(?:" + HIM + ")?"
            + "|" + VERB + "(?:" + HIM + "|一个人|一人|一个玩家)?,?(?:对象|目标|名字|名字是|名字叫|叫|玩家名字|这个玩家的名字是|他的名字是|游戏名为|玩家名为|游戏名是|指定玩家)?[:为是]?P"
            + "|P(?:这条命|生命|性命)直接结束|(?:把|将|让)?P的?(?:血条|生命值|血量|血)(?:直接)?(?:清零|扣到零|归零|降到零|减到零)"
            + "|P,?(?:让|使)" + HIM + DO + DIE
            + "|(?:把|让|给)?P(?:直接)?(?:死亡|去世|毙命|阵亡|暴毙|死|挂掉)一次"
            + ")" + ONLY);
    private static final String BOLT = "(?:(?:一|个|一道|一束|一发|一记|一次|一下|道|束|发|记|个)?(?:天雷|闪电|雷电|雷霆|雷击|落雷|雷劈|雷))";
    private static final String HIT = "(?:打出|降下|召唤|召来|引来|招来|招|来|放|释放|给我来|扔|降|落下|落|出|刷|生成|劈下|劈|召|下|打|引|砸|整|轰|吃)";
    private static final String AIM = "(?:在|朝|朝着|冲着|冲|往|对|对准|正对|向|向着|给|瞄着|瞄准|照着)?";
    private static final String PLACE = "(?:本人|的?位置|站的地方|站的位置|人站的地方|所在的位置|那儿|那里|那个位置|那一格|头顶|的?脚下|身上|的?脚底下|站的那格|脚底|的位置上)?";
    private static final String CONTACT = "(?:劈|劈中|击中|打中|打|命中|轰|砸|劈向|劈落|劈在|打在|落在|落到|劈到|砸在|劈一下|劈下)";
    private static final Pattern STRIKE = Pattern.compile(
            "(?:让|用|使|拿|我想用|我要用)?(?:"
            + AIM + "P" + PLACE + "(?:来|招|引|召|放|给我)?" + HIT + BOLT
            + "|(?:用|来|放|召唤|招|发|使|召来|降下|整|给我来|引来|引|让)?" + BOLT + ",?(?:正好|给我|直接)?" + CONTACT + "P" + PLACE
            + "|(?:对着|让)?P(?:被|吃|挨)" + BOLT + "(?:劈|劈中|打中)?"
            + "|(?:把|将)" + BOLT + "(?:召唤|叫|招|劈|打|放|降|落)(?:到|在)P" + PLACE
            + "|(?:给|对|往|朝|正对|冲着|瞄着)P" + PLACE + "(?:引雷|招雷|放雷|打雷|雷击)"
            + "|(?:劈|劈一下|劈中|轰|砸)P" + BOLT
            + "|(?:用|来个|放个|给我)?" + BOLT + "(?:劈|落在|打在|击中|劈在)?" + HIM + "?,(?:名字是|目标|目标是|玩家叫|他是|对象是|就选):?P"
            + "|P,?" + DO + AIM + HIM + PLACE + HIT + BOLT + ")");
    private static final Pattern SELF = Pattern.compile(
            "(?:就)?(?:在|朝|往|冲|冲着|对|对准|对着|向|瞄准)(?:我自己|我本人|我|这里|我这儿?|我站的地方|我站的这个地方|我站的位置)" + PLACE + HIT + BOLT);
    private static final String WARP = "(?:传送|传|拉|送|带|挪|移动|瞬移|闪现|飞)";
    private static final String HOME = "(?:我这里|我这|我这儿|我这边|我所在的位置|我的位置|我身旁|我身边|我的身边|我旁边|我面前|我当前位置|我当前坐标|我当前的位置|我的坐标|我脚下|我脚底下|我跟前|我跟前儿|这里|这儿|我跟前来)";
    private static final String THERE = "(?:所在的位置|站的位置|那|那里|那儿|那边|的?位置|脚下|的?脚底下|身边|旁边|身旁|那头|跟前|嗰边|的?坐标)?";
    private static final Pattern FETCH = Pattern.compile(
            "(?:我不动,|我就在这里,)?(?:"
            + "(?:把|将|给|让|给我把|你把)?P" + DO + WARP + "(?:送|一下)?(?:来|过来|到|至|回|回到|去)?" + HOME + "来?"
            + "|(?:把|将|给|让)?P" + DO + WARP + "(?:过来|来|过来找我|过来跟我集合|过来和我会合|来跟我碰头)"
            + "|(?:把|将|让)P(?:现在|马上|直接)?(?:出现|到达)在?" + HOME
            + "|" + WARP + "(?:一下)?P(?:到|回到|回|至|来)?" + HOME + "来?"
            + "|P(?:太远了|掉队了|落后了)," + DO + "(?:把他|把她|给我)?" + WARP + "(?:过来|到我身边|回来|过来找我)"
            + ")(?:,用传送|跟我汇合|和我会合|跟我集合)?");
    private static final Pattern VISIT = Pattern.compile(
            "(?:(?:把|将|让|给)?(?:我|我自己|本人|俺)(?:直接|现在|再|想|要|想要)?" + WARP + "(?:到|至|去|往|给|过去找|去找)P" + THERE
            + "|" + WARP + "(?:送)?(?:我|我自己|俺|本人)?(?:到|至|去|往|给|过去找|去找)P" + THERE
            + "|(?:让我|我要|我想|请让我)?(?:去找|去|过去找|跟|和)P(?:会合|集合|碰头|那儿|身边|旁边)?,"
            + DO + "(?:把我|让我|帮我)?" + WARP + "(?:我)?(?:一下|过去|过去找他|到他那)"
            + "|P不动,(?:把|将)?我" + DO + WARP + "过去"
            + "|让我出现在P" + THERE + ")");
    private static final Pattern ORDER_LAST = Pattern.compile("P,?" + VERB + "(?:他|她)?");

    static LocalPlan decode(Utterance u, String action) {
        if (u.subject != null || u.heldItem != null || u.position != null || u.ambiguous || u.amounts.size() > 1) return null;
        if (u.player == null && !"LIGHTNING".equals(action)) return null;
        if (!("KILL".equals(action) || "LIGHTNING".equals(action) || "TP_HERE".equals(action) || "TP_TO".equals(action))) return null;
        String text = u.text;
        if (!u.amounts.isEmpty()) {
            int value = u.amounts.get(0).value;
            if (value != 1 && value != 0) return null;
            text = text.replace('N', value == 0 ? '零' : '一');
        }
        String body = SpokenEnvelope.trim(text);
        if (u.player != null) {
            if (body.indexOf('P') < 0 || body.indexOf('P') != body.lastIndexOf('P')) return null;
            body = ROLE.matcher(body).replaceFirst("P");
        }
        for (int i = 0; i < 3; i++) {
            java.util.regex.Matcher m = LEAD.matcher(body);
            if (!m.find()) break;
            body = body.substring(m.end());
        }
        String inner = SOFT.matcher(body).replaceFirst("");
        if (inner.length() < 2) return null;
        switch (action) {
            case "KILL":
                if (KILL.matcher(inner).matches() || KILL.matcher(body).matches()
                        || (!text.equals(inner) && (text.endsWith("吧") || text.endsWith("呗") || text.endsWith("谢谢")))
                        && ORDER_LAST.matcher(inner).matches())
                    return LocalPlan.single("kill " + u.player);
                return null;
            case "TP_HERE":
                return FETCH.matcher(inner).matches() ? LocalPlan.single("tp " + u.player + " @s") : null;
            case "TP_TO":
                inner = inner.replaceFirst("^(?:我|俺)(?:懒得|不想|跑不动|走不动)(?:再)?(?:跑|走|跑步|走路|跑路|跑过去|走过去)?了?,", "");
                return VISIT.matcher(inner).matches() ? LocalPlan.single("tp @s " + u.player) : null;
            case "LIGHTNING":
                if (u.player == null) return SELF.matcher(inner).matches() ? LocalPlan.single("summon minecraft:lightning_bolt ~ ~ ~") : null;
                return STRIKE.matcher(inner).matches() ? LocalPlan.single("execute at " + u.player + " run summon minecraft:lightning_bolt ~ ~ ~") : null;
            default: return null;
        }
    }

    private PlayerOrder() {}
}

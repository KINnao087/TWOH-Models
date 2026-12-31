package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One completed event or revision followed by a NEW explicit order.
 * There is no continuation from a previous player, hidden slot or previous
 * plan. An unqualified retraction, an unsatisfied condition, or an order
 * followed by a change of mind must stay with the conversation model.
 */
final class ResolvedTurn {
    private ResolvedTurn() {}

    private static final String PRIOR =
            "(?:我)?(?:上一|上|前一|前面|之前|刚刚|刚才|方才|先前|原先|刚|刚才说的|前面说的)"
            + "(?:的|那|的那|我|那一|一|我说的|说的)?(?:句|话|句子|句话|条|个|次|项|个主意|件事|个想法)?"
            + "(?:的|指令|命令|请求|说的|决定|计划|想法|要求|内容|操作|安排|话|建议|选择)?";
    private static final String DISMISS =
            "(?:不要了|算了|先不做|取消|撤销|撤回|取消掉|收回|不要算|不算|不算数|先放放|不作数|不做|作废|说错|说反|搞错|说错话|说的不对|是玩笑|开玩笑的|开玩笑|是开玩笑|是我说错|没想好|没说清|不要执行|别执行|不用做|不用执行|先不管|不执行|不对|先不做了)(?:了|啦|吧)?";
    private static final Pattern REVISE = Pattern.compile(
            "(?:"+PRIOR+"(?:先|都|全部|就|全都)?"+DISMISS
            + "|(?:取消|撤销|撤回|放弃|忽略|先别管|别管|先不管|作废|不执行|收回|忘掉|不要执行|不用管|别执行|不算)"+PRIOR+"(?:了|吧)?"
            + "|(?:我)?(?:改口|改主意|改变主意|重新决定|后悔之前的选择|变卦|反悔|换个想法|改想法|改变想法|换个主意|改决定|说反|说错|说错话|换个要求|改一下|弄错|想了想|又想了想|认真想过|想清楚)(?:了|啦)?"
            + "|(?:还是)?(?:换一个|换一条|换个|改一改|改一下|重新来|重来|重新说|重说|换个要求|换个说法|改口|更正|更正一下|纠正一下|不对|错了|算了|算啦)(?:吧|了|啊)?)");

    // Unlike a mere comma after a retraction, these discourse markers
    // affirmatively introduce the replacement action.
    // Bare "改成…" and the time label "现在" also occur inside cancelled
    // examples. Require an explicit decision/imperative, not just the verb.
    private static final Pattern AFFIRMED = Pattern.compile(
            "^(?:还是|换成|改为|这次|这回|就请|我现在|我要的是|我决定|我真正|我的意思是|这就|现在请|现在麻烦|现在执行|现在我要|现在就|请你|直接|立刻|立即|马上|麻烦马上|接下来请|你还是|请现在|我还是|重新|改执行|我想让你|是要你|最终决定)");
    private static final Pattern NEW_ORDER = Pattern.compile(
            "^(?:(?:我|你|请你|这次|这回|现在我|我现在|这次我|那)?(?:还是|改为|改成|换成|换为|改作|改口为|要的是|要做的是|是要你|要你|想让你|决定|重新决定|决定要|真正要的是|想要的是|的意思是|实际要的是|真正想要的是|最终决定)"
            + "|(?:现在|这就|这次|这回|重新|改成|改为|马上|立即|即刻|直接|接下来|当前)(?:请你|请|就请|要你|麻烦你|麻烦|立刻|直接|按这个来|我要|就|照做|照办|换成|改成|帮我|给我办|执行|做)?"
            + "|(?:请|麻烦|你|我)(?:改成|改为|改作|改口|重新|现在|马上|立刻|直接|还是|照这个来|要改成|改一下)|(?:就|改成|重新)(?=把|将|给|来|让|清|设|附|加|开|切|打|选|转|调|关|传|送|杀|召|换|消|刷|恢|移|解|停|变|天|时|等|经|难|原)|改成这样|改一下|执行这个|执行这条|改执行|换成这个|我的意思是)[:, ]*");

    private static final String ACTOR =
            "(?:我|我们|我这边|我这里|人|人都|所有人|大家|人手|全员|全体|队友|队员|队伍|他|她|朋友|玩家|同伴|对方|一切|东西|材料|装备|物资|条件|准备工作|任务|比赛|游戏|这一局|天|时间|雨|天气|信号|开关|按钮|拉杆|机关|门|箱子|背包|床|怪|怪物|敌人|太阳|月亮|红石|红石灯|灯|队伍里的人|对面)";
    private static final String RESULT =
            "(?:准备(?:就绪|好|完毕)|就绪|到齐|齐|来齐|齐全|集齐|完成|满足|达成|凑齐|通过|集合完毕|就位|结束|开始|到点|上线|下线|进来|到场|到达|到了|到|回来|走完|弄完|搞定|完事|站好|安全着陆"
            + "|天亮|天黑|黑|亮|亮了|暗|白天|黑夜|晚上|下雨|下雪|晴|放晴|停雨|雨停|停|出了|升起|落下|点头|同意|授权|确认|发信号|发出信号|给出信号|收到信号"
            + "|按过|按下|拉下|拉过|打开|开|关好|关闭|触发|放好|摆好|装好|铺好|做好|造好|搭好|修好|建好|摆完|做完|造完|搭完|建完|清完|用完|挖完|处理完|交完|睡醒|睡过|复活|醒来|进服|抵达|到家|拿到|找到|拿好|拿齐|拿起|穿好|穿上|走出|离开|进入|进|站在|站上|踩上|跑到|来到|走到|在|打完|打死|清掉|消灭|死|死掉|死光|清空|满|空|有空|腾出空位)";
    private static final String OBJECT =
            "(?:任务|比赛|准备|准备工作|这一关|这关|测试|测试环境|挑战|条件|要求|所有条件|前置条件|手续|准备过程|事|东西|红石灯|开关|踏板|拉杆|机关|压力板|按钮|信号|装备|盔甲|铁甲|物品|材料|物资|武器|工具|钻石|箱子|背包|门|怪|怪物|所有怪|敌人|房子|房|桥|屋子|平台|通道|场地|设备|机器"
            + "|家|主城|主世界|下界|主世界里|末地|山顶|终点|起点|目的地|指定地点|目标地点|集合点|据点|营地|基地|大厅|城里|安全区|村庄|村子|矿洞|村里|出生点|传送门|地面|战场|地点|位置|房间|赛场|地图|游戏|服务器|这个世界|晚上|白天|夜里|白昼|黑夜|夜晚|时间|中午|清晨|午夜|早上)";
    private static final Pattern DONE = Pattern.compile(
            "(?:现在|目前|这会儿|此刻)?(?:"+ACTOR+")?(?:也|全|都|全都|已经|早已|早就|刚刚|已|刚|刚才|正好|现在){0,3}"
            + RESULT + "(?:(?:了|过|好|了个)?"+OBJECT+"(?:上|下|里|里面|旁边|附近|入口|门口|前面|这边|那里)?)?(?:了|完毕|成功|好了|啦|了啊|了呀|了哦|了呢|了吧)");
    private static final Pattern READY = Pattern.compile(
            "(?:现在|当前|目前)?(?:"+ACTOR+")?(?:都|也|已经|全都|刚刚|已|刚){0,2}(?:准备就绪|准备完毕|条件满足|条件已满足|确认完毕|全员到齐|任务完成|集合完毕|全部就位|就绪|到场|已完成|已到达|达成目标|完成准备|条件达成|信号收到|到齐)");
    private static final Pattern NOW = Pattern.compile(
            "^(?:这下|这会儿|现在|目前|这回|那么|那|请|你|麻烦|赶快|抓紧|可以|快|就|直接|马上|立刻|立即|快点|执行)"
            + "(?:就|请你|请|麻烦你|你|可以|现在|马上|立刻|立即|直接|执行|快点|赶紧){0,3}[:, ]*");

    static String core(String preamble, String order) {
        if (preamble.length() < 2 || preamble.length() > 26 || order.length() < 2) return null;
        Matcher m;
        if (REVISE.matcher(preamble).matches()) {
            if (!AFFIRMED.matcher(order).find()) return null;
            m = NEW_ORDER.matcher(order);
            if (!m.find()) return null;
        } else if (DONE.matcher(preamble).matches() || READY.matcher(preamble).matches()) {
            // A report of completion never licenses a following future or conditional clause.
            if (preamble.endsWith("了吧")) return null;
            m = NOW.matcher(order);
            if (!m.find()) return null;
        } else return null;
        String next = order.substring(m.end()).trim();
        return next.length() >= 2 && !next.startsWith("等") && !next.startsWith("再") ? next : null;
    }
}

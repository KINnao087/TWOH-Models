package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * A player's explanation can include an unrelated task that the player
 * owns. Never treat that task as an instruction or infer a slot from it.
 * In contrast, "I'll operate this myself" invalidates the entire turn.
 */
final class PersonalAside {
    private PersonalAside() {}
    private static final Pattern NARRATION = Pattern.compile(
            "(?:^|[，,。!！:：]) *(?:(?:我|让我|我来|我自己|我现在|现在我)(?:现在|接下来|先|刚才|正|刚刚|打算|准备|要|还得|想|来|已经|得|再|在){0,3}"
            + "(?:我自己|自己|亲自|自行)?(?:已经|会|能|要|正|在|来|去|先|再|已经自己|试着){0,3}"
            + "(?:(?:念|读|背|抄写|复述|转述|模仿|朗读|照读|试试|试一下|练习|演示|试读)(?:一遍|一下|一次|一回|给你听|给他听|这句话|这段|这一句|这句|这条|这个指令|这条命令)?"
            + "|(?:自己|亲自)?(?:做完|弄完|执行完|处理完|完成|操作完|办完|做过|弄过|执行过|做了|执行了)了?(?:这条|这条命令|这条指令|这个|这件事|这个操作))"
            + "|(?:我|让?我自己|我来)(?:现在|还得|要|得|打算|准备|会|能|先|来|去|就|亲自|自己|自行|接着|再){0,5}(?:做|办|弄|搞|执行|操作|动手|处理|完成|解决)(?:一下|这个|这条|这件事|这条命令)?(?:就好|就行|就够了|就可以了|吧|算了|好了)?"
            + "|(?:你|我|咱们|我们)?(?:就|只要|只|只是|先)?(?:想想|想一下|设想一下|想象一下|看看|试想)(?:就好|就行|就行了|而已|就可以了|罢了))"
            + " *(?:$|[，,。!！:：])|(?:^|[，,。!！:：]) *(?:我|你|大家|让我|我们)(?:想象|假装|设想|假设|幻想)(?:一下)?(?:你|我|自己|我们|现在|假如|将来|明天|在|如果|有人)");

    static boolean describesOperation(String raw) {
        if (raw.length() < 3) return false;
        return NARRATION.matcher(raw).find();
    }

    // Keep this a closed topic grammar. No parameters, named actors,
    // conditionals, quoted orders, instructions to the add-on or selectors.
    private static final String PLACE =
            "(?:营地|家|家里|据点|村子|村庄|主城|家门口|终点|起点|安全区|下界|末地|地狱|主世界|地表|洞穴|矿洞|峡谷|地下|山脚|山顶|河边|森林|海边|城堡|基地|战场|沙漠|雪山|山上|海底|末地城|平台|矿区|广场|雪原|外面|城里|山坡|遗迹|农场|跑道|房间|矿井|水里|水下|屋顶|门口)";
    private static final String THING =
            "(?:手上的)?(?:桥|路|屋顶|房子|小屋|城墙|家|农场|栅栏|地板|楼梯|墙|铁轨|屋子|木屋|装备|武器|村庄|村民|矿|矿石|材料|木材|石头|营地|田地|农田|红石机关|我的机关|机关|基地|场地|房顶|城堡|背包|箱子|队伍|村子|平台|床|传送门|塔|围墙|赛道|工地|背包里的东西|任务|成就|这段路|小路|城门|楼顶|房间|手里的活)";
    private static final String OUTING =
            "(?:下(?:矿|洞|海|界)|冒险|钓鱼|探险|跑图|赶路|打怪|刷怪|探路|开荒|找路|开矿|种田|种树|砍树|采矿|挖矿|挖煤|看日出|看日落|拍照|截图|录视频|拍个合影|守城|跑酷|试试跑酷|补给|看风景|看花海|回家|收工|找队友|找遗迹|回城|赶考|赶工|过河|做任务|搬家|建房|搬砖|修路|搭桥|修桥|试跑一下|刷点经验|补充物资|整理背包|练箭|赶去集合|测伤害|找食物|修东西|打龙|整理仓库|试装备|看一看风景|看看风景|守住营地|做成就|下海找遗迹|下洞探险|参加跑酷|给队友带路|给队友当向导|给装备升级|给朋友拍个合影"
            + "|(?:修|建|搭|造|修补|修复|修理|翻修|补|搭建|新建|重建|加固|改建|挖|收集|整理|清理|种|造好|建造|修好|修完|建完|打理|完成|运送|制作|布置|检查|获取|重做|升级|守住|守卫|保护)"+THING
            + "|把"+THING+"(?:盖好|修完|修好|挖完|补上|整理好|修一下|整理一下|重建|补好|修理一下)"
            + "|(?:探索|前往|逛逛|进|进入|回|回到|去|赶到|赶往|离开|走出|到|返回|跑到|抵达|到达)"+PLACE+")";
    private static final Pattern BACKGROUND = Pattern.compile(
            "(?:我|我们)(?:接下来|一会儿|待会儿|下一步|马上|现在|接着|这次|今天|这回|之后)?"
            + "(?:(?:正在|还在|是在|现在在|得|得赶紧|还得|想|想要|需要|还需要|要|要去|是想|也要|还要|来|准备|准备自己|打算|准备好去|自己|是为了|打算自己|得自己|要自己|自己要)(?:马上|先|再)?(?:自己|亲自)?(?:去|来|接着)?"
            + OUTING+"(?:呢|了)?|(?:正|目前|就|刚好|还|是)?(?:在|站在|待在|走在)"+PLACE+"(?:上|旁边|边上|里|中|这边|外|附近|顶上|下面|门口|里面)?(?:呢|了)?)"
            + "|(?:我|我们)(?:刚|已经|刚刚|刚才|早已|总算|终于|自己|才|顺利){1,3}(?:把"+THING+"(?:弄好|完成|交完|修好|做好|修完|建好|铺好|挖完|收好|搭好|补好|放好|清空|清理好|整理好)"
            + "|(?:修完|挖完|修好|建好|铺好|完成|搭好|做好|放好|收起|整理好|补好|清空)"+THING
            + "|收工|回家|回来|弄完|完工|吃完饭|就位|回城|到家|下矿|离开那里|站稳|走出洞穴|准备好|到齐|集合完毕"
            + "|(?:从|到达|抵达|走出|到|进|进入|到过|回到|赶到|跑到|离开|返回|进到|走到|回|来到|站在)"+PLACE+"(?:里|上|门口|附近|这边|外面|旁边|出来|回来)?)了");

    static String core(String a, String b) {
        if (a.length() > 50 || b.length() > 50) return null;
        boolean first = BACKGROUND.matcher(a).matches();
        boolean second = BACKGROUND.matcher(b).matches();
        if (first == second) return null;
        String action = first ? b : a;
        if (action.startsWith("再") || action.startsWith("就") || action.startsWith("才")
                || action.startsWith("后") || action.startsWith("到时")
                || action.endsWith("的话") || action.endsWith("以后") || action.endsWith("之后")) return null;
        return action;
    }
}

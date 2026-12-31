package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.LocalPlan.single;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Closed argument grammars for extra spoken forms. A match licenses only the candidate
 * action passed by the GRU. No substring extraction, generated syntax or defaults for a
 * missing party. P, C, I, M, S, H and N are typed tokens supplied by Utterance.
 */
final class SpokenBindings {
    private static final Pattern LEAD = Pattern.compile(
            "^(?:(?:这次|这回|我现在|现在就|现在|立刻|马上|直接|给我直接|麻烦你|麻烦|拜托|请你|请|帮我|替我|快点|快|赶紧|劳驾|救命|救救|帮个忙|可以帮我|能帮我|能不能|可不可以),?){1,5}");
    private static final Pattern END = Pattern.compile("(?:,?(?:谢谢你|谢谢|谢了|可以吗|行吗|好不好|行不行|就好了|就好|就行|就够了|一下子|吧|呗|呀|呢|啦|啊|哈)){1,3}$");
    private static final String PERSON = "(?:玩家|队友|朋友)?P";
    private static final String HOME = "(?:我这儿|我这里|我这边|我这|我身边|我的身边|我旁边|这里|这儿|我面前|我跟前|我所在的位置|我的位置|我现在的位置|我的坐标|我所在的地方|身边)";
    private static final String WARP = "(?:传送|瞬移|传|拉|送|带|移动|挪|闪现)";
    private static final String THERE = "(?:的?身边|的?旁边|那儿|那边|那里|那|的?位置|的?坐标|所在的地方|所在位置|边上|跟前|身旁)?";
    private static final String DEST = "(?:我的?)?(?:目标(?:玩家|坐标|位置|点)?|落点|目的地|终点|坐标|位置)(?:就)?(?:是|在|选|为|定在|设在|就在)?";
    private static final Pattern TP_TO = Pattern.compile(
            "(?:(?:我也要|我想|我要|让我|给我|把我|将我|我得|我这边|我就|我,|我)?(?:(?:" + WARP + ")(?:我|自己)?(?:一下)?(?:到|去|至|过去|去找|去往)|去找|去|出现(?:在)?|瞬移到)" + PERSON + THERE
            + "(?:去|去会合|找他|找她|会合|集合|汇合|去,?我(?:要|想|去)?(?:跟|和|与)[他她](?:会合|汇合|集合)|,我过去|,我过去找他|,我过去找她|,?传送一下|,?传我过去|,?传送过去|,?送我过去)?"
            + "|(?:给我|把我|我想|我要|让我|这次)?(?:传送|瞬移|传)(?:我|自己|的是我)?(?:一下)?," + DEST + PERSON + THERE
            + "|" + PERSON + "(?:等我好久了|在等我|已经到了|等着我|先到了),(?:请|快|帮我|直接)?" + WARP + "我?过去"
            + "|(?:我去[他她]那(?:里|儿)?|我过去|我去找[他她]|我自己过去|我要过去|从我这传过去),(?:把我|给我|将我|让我)?(?:传|传送|送|瞬移)?(?:去|到|给|去找)" + PERSON + THERE
            + "|" + PERSON + "(?:在那边|在那儿|在那里|刚上岸|已经到了|在等我|等着我|先到了|刚到|就在那边),(?:把我|让我|给我|请把我)?" + WARP + "(?:去|到)?[他她](?:那里|那儿|那|身边)(?:去)?"
            + "|(?:我)?(?:不跑图了|不想跑了|不想走了|走累了|赶路太慢了|不走过去了)," + WARP + "我(?:去|到)" + PERSON + THERE
            + "|" + PERSON + "(?:在哪儿|在哪|在哪里)(?:就把我|我就)(?:传送?到|传送?去|去|到)(?:哪儿|哪|哪里)(?:,传送我过去|,直接传我过去)?"
            + "|(?:把|将)我的位置" + WARP + "(?:到|去)" + PERSON + THERE + "(?:,直接重合|,直接传过去)?"
            + "|(?:传送|瞬移)(?:一下)?," + DEST + PERSON + ",(?:过去的|过去的人|被传送的人)是我"
            + "|以" + PERSON + "(?:的?实时位置)?为(?:落点|目的地|终点),?(?:给我|把我)?(?:传送|传)(?:我|过去|我过去|过去一次)|(?:" + DEST + ")" + PERSON + ",(?:把我|让我|请把我|帮我把我)?" + WARP + "我?过去)");
    private static final Pattern TP_HERE = Pattern.compile(
            "(?:(?:我留在这|我在这里等|我在这儿等|我在这边等|我不动|我等着|我到了|我站好了),)?(?:给我|替我|麻烦|请|帮我)?(?:把|将|让)?"
            + "(?:" + WARP + PERSON + "|" + PERSON + "(?:这人|这个玩家)?(?:给我|帮我|直接|现在|马上)?" + WARP + ")"
            + "(?:过来|回来|来找我|来|(?:到|回|去)" + HOME + "来?)"
            + "(?:跟我|和我|与我)?(?:来|过来|会合|集合|汇合|就行)?(?:,直接传|,我不动|,用传送|,我留在这)?");
    private static final Pattern FETCH = Pattern.compile(
            "(?:请|给我|帮我|快|麻烦|直接|赶紧|马上)?(?:传来|拉来|带来|拉过来|传过来|召过来|传送过来|传送来|叫过来并传送)" + PERSON
            + "|" + PERSON + "(?:还没到|不认路|走丢了|迷路了|没来|跟不上我|还在赶路),(?:直接|现在|帮我|请)?(?:给|把他|把她|给我)?" + WARP + "(?:到" + HOME + "|过来|来我这儿?)");
    private static final Pattern OTHER_COORD = Pattern.compile(
            "(?:(?:请|给我|替我|帮我|直接)?(?:把|让|将)?" + PERSON + "(?:" + WARP + "|扔|丢)(?:到|去|至)(?:坐标点?|位置)?C(?:那儿|那|那里|去)?"
            + "|(?:" + WARP + "|扔|丢)" + PERSON + "(?:到|去|至)(?:坐标点?|位置)?C(?:那儿|那|那里|去)?"
            + "|(?:坐标|目标位置|目的地)?C,(?:把|将)?" + WARP + PERSON + "(?:去那|去那里|过去))");
    private static final String PLACE = "(?:我家|家|家里|老家|基地|旧基地|家门口|仓库|矿洞口|村口|小屋|营地|港口|村庄|山顶|要塞|末地城|地狱门|传送门|沙漠村庄|丛林神庙|出生地|据点)";
    private static final Pattern ABSOLUTE = Pattern.compile(
            "(?:(?:把我|将我|我要|让我|给我|我想)?(?:" + WARP + "我?)?(?:去一趟|去|回到|返回|回|到|至)(?:坐标点?|目标点|这个点|这组坐标|这个坐标|这处坐标|位置)?C(?:那里|此处|这个位置|那个点|这个坐标|去)?"
            + "|(?:让我|我要|我想)(?:出现|到达|降落|落地|落)在(?:坐标|位置)?C"
            + "|(?:我)?(?:回|去|回到|返回)" + PLACE + "," + DEST + "C,(?:请|直接|现在)?(?:把我)?" + WARP + "我?(?:过去|去那里|回去)?"
            + "|(?:直接|请)?(?:传送|位移|瞬移|飞)过去(?:吧|呗)?,(?:传送)?" + DEST + "C"
            + "|(?:我的?)?" + PLACE + "(?:的)?(?:坐标|位置)?(?:是|在|就在|位于)C,(?:直接|帮我|请|快)?(?:把我)?" + WARP + "我?(?:过去|回家|回去|到那儿|到那里|去那里)"
            + "|(?:把我)?" + WARP + "我?(?:去|回|到)" + PLACE + "(?:那边|那里|去)?," + DEST + "C"
            + "|(?:" + DEST + ")?C(?:是我记的" + PLACE + "坐标)?,(?:请|帮我|直接)?(?:把我)?" + WARP + "我?(?:过去|到那里|去那里|去|到那|一下)?"
            + "|(?:我)?(?:太远懒得跑了|太远了|走累了|不想跑了|走不动了|不走过去了|不跑图了),(?:直接|快点)?" + WARP + "我(?:去|到|至)C"
            + "|(?:执行)?传送,对象是我," + DEST + "C)");
    private static final Pattern SPAWN = Pattern.compile(
            "(?:(?:把|将|记录)?(?:这儿|此处|这里|脚下|我(?:当前|现在)?(?:站的(?:位置|地方)|所在的位置|脚下的?位置)|当前位置|这个位置|坐标C|C)(?:记作|记录为|记为|设置为|设为|定为|当成|当作|作为|标为|标成|保存为|存作|绑定为)(?:我|我的|个人的?)?(?:下次)?(?:复活|重生|出生)(?:点|地点|的地方|的位置|位置)"
            + "|(?:把|将)?(?:我(?:自己)?的?)?(?:复活|出生|重生)(?:点|位置|坐标)(?:就)?(?:记|设|设置|定|标|保存|改|换|挪)(?:在|到|成|为)(?:这里|这儿|此处|现在的位置|当前位置|我现在的位置|坐标C|C)(?:,不用传送)?"
            + "|(?:下次复活|下次重生|以后我死了|我死后|我下次死后|我死掉后)(?:我)?(?:想|要|就)?(?:出现|回|重新出生)?在(?:坐标C|C|这里|这儿|此处)(?:复活|重新出生|重生)?,(?:在那|帮我|请)?设(?:置|好)?(?:一下|我的?重生点|重生点|复活点))");
    private static final Pattern XP_MORE = Pattern.compile(
            "(?:(?:让我|把我|使我|给我|我想|我要|我)?(?:现在的?|的)?(?:经验值|经验等级|经验条|经验|等级)?(?:再|多|再多)?(?:加|加上|升|涨|涨上|提高|增加|加多|上调|补|追加)N(?:点|级)(?:经验|经验值)?"
            + "|(?:我|我这里|我还|我这边|我的)?(?:还)?(?:差|缺)N(?:点|级)经验值?,(?:给我|帮我|请)?(?:补上|补齐|补足|补给我|补满|加上)"
            + "|在我现在的经验上(?:追加|再加)N(?:点|级)|(?:再)?往我(?:的)?经验(?:条|等级)?里?(?:再|多)?(?:添|补|加|加上|加多)N(?:点|级)(?:经验值?)?)");
    private static final Pattern XP_LESS = Pattern.compile(
            "(?:从我这(?:里|边)?|我这里|让|给|把|从|帮|替)?(?:我|自己|(?:玩家)?P)?(?:的)?(?:现在的?)?(?:经验值|经验等级|等级|经验)?(?:给我)?"
            + "(?:减少|减去|减掉|减|下调|降低|掉|降|扣掉|扣|损失|罚)(?:我|(?:玩家)?P)?的?N(?:点|级)(?:经验值?)?");
    private static final Pattern DEDUCT = Pattern.compile(
            "(?:从|让|把|给|帮|为|替)?(?:我|自己|(?:玩家)?P)(?:的)?(?:现在的?|当前的?|身上的?)?(?:经验等级|经验级别|等级|经验值|经验|经验条)(?:里|上|中|里面)?(?:往下调|下降|减少|减去|减掉|扣掉|扣|降低|下调|损失|掉)N(?:点|级)"
            + "|从(?:我|(?:玩家)?P)(?:那|那边|那里|身上|这里)?(?:扣掉|扣回|扣|收回|减去|减掉|拿走)N(?:级|点)(?:经验值?)?"
            + "|(?:(?:扣掉|扣|减去|收回|罚)(?:我|(?:玩家)?P)|让(?:我|(?:玩家)?P)(?:掉|损失|少|减少))N(?:级|点)经验值?");
    private static final Pattern XP_FIXED = Pattern.compile(
            "(?:让我|给我|把我|我的?|帮我)?(?:的|现在的)?(?:经验等级|经验值|等级|经验)?(?:直接)?"
            + "(?:升到|归到|调至|设定为|设到|变成|提升到|降到|调到|定在|调成|改为|改成|改到|设成|设为|设置成|设置为|加到|加至|提高到)N(?:点|级)(?:经验值?)?");
    private static final String QUANTITY = "N(?:个|块|颗|把|根|组|支|发|瓶|张|件|枚|本|份|条|只|双|座|片|扇|桶|粒|套装|盒|对|枝|面|套|捆|棵|辆|艘|顶|双|碗|捧|盏|匹|台|箱|罐|张)?";
    private static final Pattern GIVE = Pattern.compile(
            "(?:(?:再|先|多|再多|也)?(?:给我|给自己|发我|发给我|补给我|送我|送给我|塞我|配我|分我|补我|我需要|要|我要|我想要|我想拿|奖励我|我想来|拿给我|我想再要|拿|给|来|往我包里|往我背包里)(?:再|多|先)?"
            + "(?:来|发|补|弄|整|塞|送|加|装|填|备|放|放上|拿|刷|配|上|搞)?" + QUANTITY + "I(?:到我背包|放进我背包|备用)?"
            + "|I" + QUANTITY + "(?:发|给|送|塞|放|放到|放进|送到)我(?:的)?(?:背包|包|物品栏)里?"
            + "|(?:把|将)?" + QUANTITY + "I,?(?:请|麻烦|帮我)?(?:交给我|拿来给我|发到我包里|发到我背包里)"
            + "|" + QUANTITY + "I,?(?:现在|直接|请|请帮我)?(?:发给我|发我|送我|给我|拿给我|塞给我|给我来|放进我|放到我|给我放进)(?:背包里?|包里)?"
            + "|(?:材料|我|身上|包里|我包里)?(?:还)?(?:差|缺)" + QUANTITY + "I,(?:请|帮我|给我)?(?:补齐|补上|补足|发给我|来一份)"
            + "|I,?(?:请|再|帮我|给我)?(?:发给我|给我|我要|我想要|给我来|我需要|来|拿给我|发我)" + QUANTITY + ")");
    // A player name is a recipient only in dative position. "P给我..." is not this production.
    private static final String RECIPIENT = "(?:给|送|送给|发|发给|拿给|交给|分给|配给|奖励给|奖励|补给|赐给|赠给|塞给)(?:玩家)?P";
    private static final Pattern GIVE_OTHER = Pattern.compile(
            "(?:(?:再|也|先|多|再多)?(?:" + RECIPIENT + "|(?:往|向|给)(?:玩家)?P的?(?:背包|包|物品栏)里?)(?:再|也|多|直接)?"
            + "(?:发|送|补|塞|放|放进|加|装|配|分|来|刷|拿)?" + QUANTITY + "I(?:放到背包里|放进背包|放他背包里)?"
            + "|(?:把|将)?" + QUANTITY + "I,?(?:现在|直接|请|帮我|就)?" + RECIPIENT + "(?:的?背包里?)?"
            + "|(?:把|将)?" + QUANTITY + "I,?(?:请|麻烦|帮我)?(?:发到|交到|放入|送到|塞进|放到|放进)(?:玩家)?P的?(?:背包|物品栏|包)里?"
            + "|I,?" + RECIPIENT + "(?:来|发|补|放|拿)?" + QUANTITY
            + "|(?:玩家)?P那(?:边|儿|里),?(?:请|请你|帮我|直接)?(?:发|给|送|补|发给他|给他|送给他|给她)" + QUANTITY + "I)");
    private static final Pattern TIME_ADVANCE = Pattern.compile(
            "(?:让|把)?(?:游戏|世界)?(?:时间|时钟)?(?:向前|往前|往后|直接)?(?:快进|跳过|过掉|跳|推进|增加|加上|加|往前推)N(?:游戏)?刻(?:的时间)?");
    private static final Pattern TIME_DAYS = Pattern.compile(
            "(?:把|给我|按游戏里的天数)?(?:游戏|世界)?(?:时间)?(?:往前|向前)?(?:快进|推进|增加|跳过|加上)N(?:个|整个)?(?:游戏日|天)(?:,保留当前时刻)?");
    private static final Pattern WEATHER = Pattern.compile(
            "(?:(?:接下来|未来)?(?:我想看|我想要|我要|我要看|我想听|持续|弄个|来场|来个|我要全服|给我来场|给我|把天气|天气|让天气|让我这世界|让|全服|这里)?(?:都|改成|调成|调|设|换成|切到|开|来|下|下个|来个|下场|来场|要)?"
            + "(?:N(?:秒|分钟|小时)(?:设成|设为|改成|保持|维持|的|都给我|都来|都要|都下)?)?(?:雷雨|雷阵雨|雷暴|雨|晴天|雨天|晴朗|晴|下雨|打雷下雨)(?:天气|天)?"
            + "(?:,?(?:时间|持续|保持|下个|开|维持|来|下|持续时间)?N(?:秒|分钟|小时))?(?:的天气|就可以|这么久)?)");
    private static final Pattern CURE = Pattern.compile(
            "(?:(?:把)?S(?:效果)?从(?:我|玩家P|P)(?:的?状态栏里?|身上)(?:清掉|解除|清除|移除|消除)"
            + "|(?:P|我|玩家P)的S(?:效果|状态)?(?:现在|现在就|先)?(?:给|给我)?(?:取消|解除|消掉|消除|解了|清掉|移除|去掉|去除|关掉)"
            + "|(?:我(?:现在)?(?:中了|还有|还挂着|身上有)|我身上的?|我的?)S(?:状态|效果)?(?:呢|了|这个效果)?,?(?:帮忙|给我|帮我|请|我想)?(?:清除|关|清|撤|解除|解|消掉|清掉|取消|去掉)(?:一下|一下子|掉|了)?"
            + "|(?:帮我|给我|把我|我)?(?:身上|的)?(?:那个|这个)?S(?:状态|效果)?(?:现在|现在就)?(?:帮我|给我)?(?:提前结束|解了|撤了|撤掉|取消|清除|清掉|移除)"
            + "|(?:我的状态效果里)?(?:清除|清掉|解除|结束|移除|去掉|取消|只清|单清|停止|治好|治愈)(?:我身上的|我的|我)?S(?:这个效果|这个状态|状态|效果)?(?:,其他不用动|,其他不动|,其他别动|,保留其他效果)?"
            + "|(?:给|帮|替|为)(?:玩家)?P(?:解一下|消一下|去掉|清掉|治好|解除|清除|消掉)(?:身上的?|的)?S(?:效果|状态)?"
            + "|(?:给我)?(?:消掉|清掉|去掉|清除|解除|解掉|取消)(?:我身上的|我的|我)?(?:这个|那个)?S(?:效果|状态)?(?:,其他效果留着|,别的效果留着)?"
            + "|(?:我(?:身上)?(?:现在)?(?:有个|有|有一个|有了|的|中了)|我的状态里|我身上的)S(?:状态|效果)?(?:了|呢)?,?(?:快|赶紧)?(?:帮忙|请|帮我|给我)?(?:移除|消一下|清掉|清除|去掉|去了|解一下)"
            + "|(?:给我|帮我)?(?:去掉|解一下|清除|清掉|移除|消除|解除)(?:我身上的|我的|我|那个|这个)?S(?:效果|状态|那项|这一项)?(?:,清我自己的|,只动我的)?"
            + "|(?:把|我身上|身上|这破|这个|我的)?S(?:效果|状态)?(?:给我|帮我|替我)(?:去了|去掉|清了|清掉|消掉|抹掉|解除|解了|解掉)"
            + "|(?:我的状态里|我的效果里|我的状态栏里)(?:移除|清掉|清除|消除)S(?:那项|这个|这一项|那一项)"
            + "|(?:我的状态效果里)?把S(?:效果)?(?:解了|清了|去掉|移除|解除|结束|清掉)"
            + "|(?:玩家)?P(?:看不见了|看不清了|想看天黑|中毒了|行动不便),(?:替|给|帮)[他她](?:清掉|解除|取消|移除|去掉|关掉)S)");
    private static final Pattern ONE_MOB = Pattern.compile(
            "(?:就|给我|我要|请给我)?(?:在|到|往)?(?:我站着的这一格|我站的这一格|我站的地方|我所在的位置|我这个位置|我这边的位置|原地|这里|我脚下|我现在的位置|我这儿|此处|坐标C|C)?"
            + "(?:召唤|放|来|召|刷|叫出|生|生成|召出|变出)(?:U?(?:个|只|头|名|匹|条))?M(?:出来|,直接召唤|,不用挪地方,就在这里)?");

    private static final String DURATION = "(?:N(?:秒|分钟|小时))";
    private static final String TIMED_LEVEL = "(?:N级S|S(?:N级?|(?:效果)?(?:,?等级(?:为|是|设为)?)N级?))";
    private static final String RECOVER = "(?:解除|去掉|移除|解掉|清了|消除|清除|清掉|取消)";
    private static final Pattern EXPLICIT_EFFECT = Pattern.compile(
            "(?:(?:给|发给|赋予|帮|为|替)(?:我|自己|(?:玩家)?P)(?:加|加上|上|挂|挂上|来|施加|获得|添加|设置|赋予|打上|来个|加个)?"
            + "(?:" + DURATION + "的?" + TIMED_LEVEL + "(?:效果|状态)?"
            + "|" + TIMED_LEVEL + "(?:效果|状态)?,?(?:时长|期限|持续|持续时间|时间)?(?:为|是|设为|设置为|设成)?" + DURATION + ")"
            + "|" + TIMED_LEVEL + "(?:状态|效果)?(?:给|帮|为)(?:我|自己|(?:玩家)?P)(?:来|挂上|加上|上|持续|加|施加),?(?:时长|期限|持续|时间)?" + DURATION + ")");
    private static final Pattern NEGATIVE_EFFECT = Pattern.compile(
            "(?:(?:把|将)?(?:我|我身上|玩家P|P)的?S(?:这个)?负面(?:效果|状态)(?:给我|给)?" + RECOVER
            + "|" + RECOVER + "(?:我|我身上|玩家P|P)的?S(?:这个)?负面(?:状态|效果))");
    private static final Pattern HARMFUL = Pattern.compile(
            "blindness|nausea|hunger|wither|poison|slowness|mining_fatigue|weakness|bad_omen|unluck|levitation");
    private static final Pattern CURRENT_XP = Pattern.compile(
            "我(?:现在|目前|这会儿|才|现在才)(?:的)?(?:经验等级|经验|等级)?(?:是|只有|只剩)?N级,(?:请|帮我|给我|让我)?(?:再|再来|再给我|额外|再帮我)?(?:涨|加|升|提高|增加|提升|追加|多加)N级(?:经验值?)?");
    private static final Pattern MODE_FIRST = Pattern.compile(
            "(创造|生存|冒险|旁观者?|观察者)(?:模式)?,(?:现在|直接|立刻)?(?:给我|帮我|把我|替我)(?:切|切换|换|改|调)(?:过去|到这个|成这个|一下|过来)");
    private static final Pattern NUMERAL_GRANT = Pattern.compile(
            "(?:我想要|给我|来|发我|送我|给我来|给我拿|发给我|拿给我)N小?叠I,(?:一共|共|就是|数量(?:就)?是?)?" + QUANTITY);
    // The network decides which action to consider. Where the caller names both
    // a duration and level, bind them by unit, not left-to-right position.
    private static LocalPlan timed(Utterance u, String text) {
        if (u.amounts.size() != 2 || u.subject == null || u.subject.effect == null
                || !EXPLICIT_EFFECT.matcher(text).matches()) return null;
        int level = 0, seconds = 0;
        for (Utterance.Amount a : u.amounts) {
            int index = a.index + 1;
            int unit = u.text.startsWith("秒", index) ? 1 : u.text.startsWith("分钟", index) ? 60 :
                    u.text.startsWith("小时", index) ? 3600 : 0;
            if (a.value < 1) return null;
            if (unit == 0) {
                if (level != 0 || a.value > 256) return null;
                level = a.value;
            }
            else {
                if (seconds != 0 || a.value > 1000000 / unit) return null;
                seconds = a.value * unit;
            }
        }
        if (level == 0 || seconds == 0) return null;
        return single("effect give " + (u.player == null ? "@s" : u.player)
                + " minecraft:" + u.subject.effect + " " + seconds + " " + (level - 1));
    }

    private static final String REMOVE = "(?:取消|解除|移除|去掉|清掉|清空|清除|消掉|消除|解掉|驱散|清理掉|洗掉|撤掉|关掉|去除|消去|清理|清干净|洗了|解了)";
    private static final String POSSESSOR = "(?:(?:我(?:自己)?|本人|自己|(?:玩家)?P)(?:现在|当前)?(?:身上)?的?)";
    private static final String SPECIFIC = "(?:(?:只|单独|只要|就|先|麻烦|帮我|帮|给我|给|替我|把|请|现在|这个)){0,4}";
    private static final Pattern REMOVE_ONE = Pattern.compile(SPECIFIC + "(?:"
            + REMOVE + POSSESSOR + "?(?:现在的|挂的|这个)?S(?:效果|状态|药水效果)?"
            + "|" + POSSESSOR + "?(?:现在的|挂的|这个)?S(?:效果|状态|药水效果)?(?:给我|帮我|单独|现在|直接){0,2}" + REMOVE
            + "|" + POSSESSOR + REMOVE + "(?:这个)?S(?:效果|状态)?"
            + "|S(?:效果|状态)?从" + POSSESSOR + REMOVE
            + "|我S了,(?:快|请|现在|马上)?(?:帮我|给我)?" + REMOVE
            + ")(?:了|掉)?(?:,(?:其他|别的|其它)(?:的)?(?:效果|状态|药效|药水效果)?(?:都)?(?:不动|别动|保留|别碰|留着|不变))?");
    private static final Pattern REMOVE_ALL = Pattern.compile(SPECIFIC + "(?:"
            + REMOVE + POSSESSOR + "?(?:挂的|现在的)?(?:全部|所有|所有的|全部的)?(?:药水效果|状态效果|效果|状态|药效)"
            + "|" + POSSESSOR + "?(?:挂的|现在的)?(?:全部|所有|所有的|全部的)?(?:药水效果|状态效果|效果|状态|药效)(?:一起|全都|全|全部|都|统统|给我|帮我|直接){0,2}" + REMOVE
            + ")");

    static LocalPlan decode(Utterance u, String action, IntentModel model) {
        String t = END.matcher(LEAD.matcher(u.text).replaceFirst("")).replaceFirst("");
        int size = u.amounts.size(), n = size == 1 ? u.amounts.get(0).value : -1;
        if (u.heldItem != null && !"ENCHANT".equals(action)) return null;
        if (action.startsWith("SUN_") || action.startsWith("SKY_") || action.startsWith("KEEP_")) {
            LocalPlan option = SettingSwitch.decode(u, action);
            return option != null ? option : SpokenRule.decode(u, action, t);
        }
        if (size == 0 && u.position == null && u.heldItem == null && ("CURE".equals(action) || "CLEAR_EFFECTS".equals(action))) {
            String body = SpokenEnvelope.trim(u.text);
            String owner = u.player == null ? "@s" : u.player;
            if ("CURE".equals(action) && u.subject != null && u.subject.effect != null && REMOVE_ONE.matcher(body).matches())
                return single("effect clear " + owner + " minecraft:" + u.subject.effect);
            if ("CLEAR_EFFECTS".equals(action) && u.subject == null && REMOVE_ALL.matcher(body).matches())
                return single("effect clear " + owner);
        }
        LocalPlan qualified = SpokenModifiers.apply(u, action, t, model);
        if (qualified != null) return qualified;
        if (u.subject == null && u.player == null && size == 0 && u.position == null && MODE_FIRST.matcher(t).matches()) {
            String mode = t.startsWith("创造") ? "creative" : t.startsWith("生存") ? "survival" :
                    t.startsWith("冒险") ? "adventure" : "spectator";
            if (mode.equalsIgnoreCase(action)) return single("gamemode " + mode + " @s");
        }
        if (u.subject == null && u.player != null && size == 0 && u.position == null) {
            if ("TP_TO".equals(action) && TP_TO.matcher(t).matches()) return single("tp @s " + u.player);
            if ("TP_HERE".equals(action) && (TP_HERE.matcher(t).matches() || FETCH.matcher(t).matches())) return single("tp " + u.player + " @s");
        }
        if (u.subject == null && u.player != null && u.position != null && size == 0
                && "TP_COORD".equals(action) && OTHER_COORD.matcher(t).matches())
            return single("tp " + u.player + " " + u.position);
        if (u.subject == null && u.player == null && size == 0) {
            if ("TP_COORD".equals(action) && u.position != null && ABSOLUTE.matcher(t).matches()) return single("tp @s " + u.position);
            if ("SPAWNPOINT".equals(action) && (u.position == null || !has(u.position, ".", "^"))
                    && SPAWN.matcher(t).matches()) return single("spawnpoint @s" + (u.position == null ? "" : " " + u.position));
        }
        if ("SUMMON".equals(action) && u.player == null && u.subject != null && u.subject.mob != null &&
                (size == 0 || n == 1) && ONE_MOB.matcher(t.replace('N', 'U')).matches()) {
            return single("summon minecraft:" + u.subject.mob + " " + (u.position == null ? "~ ~ ~" : u.position));
        }
        if (u.position != null) return null;
        if ("EFFECT".equals(action) && size == 2) return timed(u, t);
        if ("CURE".equals(action) && u.subject != null && u.subject.effect != null && size == 0
                && (CURE.matcher(t).matches() || NEGATIVE_EFFECT.matcher(t).matches() && HARMFUL.matcher(u.subject.effect).matches())) {
            return single("effect clear " + (u.player == null ? "@s" : u.player) + " minecraft:" + u.subject.effect);
        }
        if ("XP_ADD".equals(action) && size == 2 && u.subject == null && u.player == null && CURRENT_XP.matcher(t).matches()) {
            int delta = u.amounts.get(1).value;
            if (delta > 0 && delta <= 10000) return single("experience add @s " + delta + " levels");
        }
        if ("GIVE".equals(action) && size == 2 && u.player == null && u.subject != null && u.subject.item != null
                && u.amounts.get(0).value == 1 && NUMERAL_GRANT.matcher(t).matches() && !has(t, "组", "套", "捆", "对", "盒", "箱")) {
            int amount = u.amounts.get(1).value;
            if (amount > 0 && amount <= u.subject.stack) return single("give @s minecraft:" + u.subject.item + " " + amount);
        }
        if (action.startsWith("XP_") && size == 1 && u.subject == null && n >= 0 && n <= 10000
                && (t.contains("经验") || t.contains("N级"))) {
            boolean minus = XP_LESS.matcher(t).matches() || DEDUCT.matcher(t).matches();
            if (minus || (u.player == null && ("XP_ADD".equals(action) ? XP_MORE : XP_FIXED).matcher(t).matches())) {
                String unit = t.contains("N级") ? "levels" : "points";
                String target = u.player == null ? "@s" : u.player;
                String op = minus || action.equals("XP_ADD") ? "add" : "set";
                if (op.equals("set") && unit.equals("points")) return null; // respect the server's current level
                return single("experience " + op + " " + target + " " + (minus ? -n : n) + " " + unit);
            }
        }
        if ("GIVE".equals(action) && size == 1 && u.subject != null && u.subject.item != null
                && (u.subject.mob == null || has(t, "给", "送", "发", "拿", "组", "背包", "个I"))
                && !has(t, "捆", "箱", "套", "对", "盒", "罐") && (u.player == null ? GIVE : GIVE_OTHER).matcher(t).matches()) {
            int stack = u.subject.stack;
            long amount = (long) n * (t.contains("组") ? stack : 1);
            if (amount >= 1 && amount <= 16L * stack) return single("give " + (u.player == null ? "@s" : u.player) + " minecraft:" + u.subject.item + " " + amount);
        }
        if (u.player != null || u.subject != null || size != 1 || n <= 0) return null;
        if ("TIME_ADD".equals(action)) {
            if (n <= 1000000 && TIME_ADVANCE.matcher(t).matches()) return single("time add " + n);
            if (n <= 40 && TIME_DAYS.matcher(t).matches()) return single("time add " + (24000 * n));
        }
        if (("SUN".equals(action) || "RAIN".equals(action) || "THUNDER".equals(action)) && WEATHER.matcher(t).matches()) {
            String name = t.contains("雷") ? "thunder" : t.contains("晴") ? "clear" : "rain";
            if (name.equals("thunder") != action.equals("THUNDER") || name.equals("clear") != action.equals("SUN")) return null;
            int multiplier = t.contains("N小时") ? 3600 : t.contains("N分钟") ? 60 : 1;
            if (n <= 1000000 / multiplier) return single("weather " + name + " " + n * multiplier);
        }
        return null;
    }

    private SpokenBindings() {}
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * EN: Separate an immediate request from a completed event/purpose. The discourse classifier
 * never supplies an action or a slot. A candidate boundary must be independently licensed:
 * the cancelled task, a future trigger or a second command must not become a disposable prefix.
 * 中文：逗号不能直接当成截断点。定位非操作性背景后还要检查语气、时间和句子完整性，
 * 再让动作、参数和目标模型重新处理原样保留的请求。
 */
final class ClauseBoundary {
    private static final Pattern RISK = Pattern.compile(
            "如果|假如|假设|万一|要是|若|假装|无法|无权|免得|后悔|取消|作废|拒绝|认错|知道|等|除非|只要|每次|一旦|一会|之后|以后|之前|才[能可以]|下次"
            + "|别|不|未|严禁|禁止|不要|取消|作废|忽略|撤回|收回|再说|停止|继续|先[做去]|还要|然后|顺便|以及|同时|并且|也要"
            + "|怎么|能否|了吗|怎样|是不是|什么|为啥|为什么|问|演示|解释|命令|指令|示例|提到|讲|举[个例]|比方|玩笑|玩梗|梦|讨论|试想"
            + "|教程|文案|攻略|写作|写[出下个]|撰写|编写|在写|台词|说明书|笔记|草稿|草案|备忘|手册|假定|例句|样例|示范|命题|错题|题目|开个玩笑|文字|文档|写法|编程|脚本|聊天框|复制|粘贴"
            + "|要求你|让你|(?<!补)给(?!过了)|请|麻烦|替我|拜托|帮|通知|说|喊|叫[我你]|听|输入|发言|告诉|让我|需要你"
            + "|秒|刻后|分钟|小时|倒计时|明天|昨天|时[候再]|[呆待]会|时候|如果|执行|随后|回头|定时|期间|时就|仍然"
            + "|玩家|队员|那人|他|她|他们|大家|我们|别人|队长|敌人|怪物|目标|朝向|坐标|格[内外]|[两二三四五六七八九十百千万]");
    private static final Pattern COMPLETE = Pattern.compile(
            "(?:我(?:这边)?(?:现在)?(?:已经|刚刚?|刚才|早就).{1,9}|.{0,7}已经.{1,6}了|我(?:这边)?.{1,8}了"
            + "|.{1,7}(?:完|好|站稳|到位|就位|就绪|完毕|结束|搞定|妥当|收工|办妥|备齐|齐了|通过|解决|到[家站]|睡醒|上线|复活|回来|出来|吃饱|落地|着陆|获胜|停了|完成)了)[啦啊呀呢]?");
    private static final Pattern STILL_PENDING = Pattern.compile(
            "到时|下一|时再|时才|就要|没|可能|要.{0,4}了|想.{0,4}了|好像|以为|原话|记录|聊天|提醒|输入|好奇|我看|打算|建议|快.{1,3}了|差点|觉得|如果|又想|会.{0,4}了|试探|怕你");
    private static final Pattern REVISED = Pattern.compile(
            "(?:我)?(?:刚才|之前|现在|刚刚|这次)?(?:又|已经|还)?(?:想清楚|想好|决定好|改[变了]?(?:我的)?(?:主意|想法|计划)"
            + "|改口|说错[了话]?|没说清|变[卦了]|反悔|考虑好|重新决定|想了想|改为|换个打算|重新考虑|改一下|改需求|想明白|犹豫了下)[了啊吧]?");
    private static final String ACTIVITY =
            "(?:测|拍|录|试|修|下矿|挖|钓|探|做|刷|搭|铺|补给|砍|制作|打|过关|收集|练|战斗|跑|出发|截图|赶路|回城|观[看察]|看[看下地风效]|去|下[海水洞]|工作"
            + "|开[荒工]|完成|参加|留[个念]|速通|逃跑|逃命|找|进|布置|建|造|玩|种|渔|游泳|爬|盖|赶|出[海门]|闯|比赛|画|搬|绘|研究|直播|决斗|装[备修]|检查|对战)";
    private static final Pattern PURPOSE = Pattern.compile(
            "(?:我|我自己)?(?:准备用来|准备去?|想要?|要|正在|打算|得|去|接着要|需要|为了|拿来|用来|得去|接下来要|马上要|为了能)"
            + ACTIVITY + ".{0,7}");
    private static final Pattern MODIFIER = Pattern.compile(
            "(?:我|我这边|现在|快|这里|这边|附近)?(?:受伤|肚子饿|迷路|怕掉下去|怕摔死|有点卡|太暗|太黑|卡住|太饿|快饿扁|被困住|被卡住)了?[啊呀呢]?");
    private static final Pattern SECOND_ACTION = Pattern.compile("设为|设置|传送|击杀|清[理除掉]|改成|附魔|解除|切换|生成|召唤|降下|劈|切到|杀死|给我|去掉|关掉|切成|移除|消灭|停下|停掉|开[启关]|切到|发我|打开|增加|修改|锁[定住]");
    private static final Pattern INSIDE = Pattern.compile("^(?:现在|快|赶紧|麻烦|立即|立刻|直接|请|求|先|可以|能不能|帮忙|劳驾|拜托|就|给|把|帮|切|改|设|来|传|拉|送|调|刷|开|关|杀|打|召|放|清|上|让|发|先|加|救|补|从|移|附|对|变|解除|我要|拿)");
    private static final Pattern CORRECTION = Pattern.compile("^(?:(?:现在|这次|接下来|这回|这次就|现在就)?(?:还是|我要的是|我的意思是|改成|改为|改口为|改成了|就要))");
    private static final Pattern HAN = Pattern.compile("[\\u4e00-\\u9fff]{3,19}");
    private static final Pattern PERSONAL = Pattern.compile(
            "^(?:我(?:自己|个人|这边|现在|这会儿|这会|打算|准备|马上|接着|去|得|想|要|在|刚|已经|正|来|负责|亲自|忙着|试|做|演|测|录|拍|出门)|为了|拿来|用来|想去|打算|准备|正在)"
            + "|(?:素材|材料|所用|用的|要用|备用|用得上|急用|之用|着用|方便点)$");
    private static final Pattern SCENE = Pattern.compile(
            "^(?:(?:现在|这次|这回|今天|刚才|这会儿|等下)?我(?:自己|亲自|去|来|负责|正在|打算|准备|忙着)?"
            + "(?:想|要|得|在|刚|刚刚|正在)?(?:出发|做|研究|训练|出门|测试|准备|跑|去|赶|站|演|探|拍|看|听|录|试|骑|采|种|找|打|下|挖|搭|走|练|冲|救|修|盖|刷|造|搬|开荒|爬|砍|收集|观察|当|检查|对付)"
            + "|(?:专门|打算|准备|想去|想试|想拍|想录|缺点|省得|省点|懒得|图个|正要|刚刚?|为了|测一下|测试|试试|顺路|用来|拿来))"
            + "|(?:拍完|站好|做好|完成|齐活|结束|收工)[了啦]|(?:用|备用|好用|合适|正好|刚好|要用|做准备|去的|拍照|拍摄|着呢)$"
            + "|(?:太|实在|好像|老是|有点|总是|一直|真|已经).{1,6}[啦了啊呀呢]|(?:用完|用光|走反|坏|到了|开工|受够|烦死|做完|走错|太慢|断|饿|断粮|快死|摔|用掉|死过|弄丢|耗完|回来了|迷路|累|错过)了");
    private static final Pattern CONFLICT = Pattern.compile(
            "让我|替我|叫人|再|然后|且|把|取消|没说|刚才|前提|能不能|要你|提醒|先[给帮做]|做完|和我|你|我们|命令|命名|写|解释|改[变成]|换[个成]|还缺|获得|领取|来点|拿到|补[满上]|复述|施加|收到|指令|撤|说|清空|变成|(?:打开|关上|切换|设置|恢复|变为|调到|调成|闪现|瞬移|治疗|攻击|伤害|清理|下雨|回血|召唤|加速|解毒|涂|绑定|复活点|建造村庄|村庄|需要你)");
    private static final Pattern BACKDROP = Pattern.compile(
            "(?:卡|困|缺|急|暗|黑|烫|冷|热|饿|晕|迷路|受伤|烧着|危险|好像要|太|封住|掉下去|空了|用光|坏了|跑光|喝完|吃完|淹|着火|摔|没路|不到|不够|不动|看不清|看不见|不太够|快耗完|空着|缺了|还差)");
    private static final Pattern REQUEST_WORD = Pattern.compile(
            "传[到去过我]|[帮请]我|给[我你]|赏我|麻烦|代我|把我|帮忙|一起|复述|话术|写下|举例|别急|暂停|把它|随便|顺带|另外|除此|指令|任务[是为]|想让|想要你"
            + "|见到|一到|一[开来进]|到时候|稍后|过会|未来|下[一周回局]|等会|后来|好再|改主意|提议|示范|讲解|例子|办法|话题|疑问|反例"
            + "|让我|让你|请你|研究|看看能|建议|聊天|叫你|别人|想到|重来|还在想|打个比方|口头|假想|用法|好奇|听说|提醒|认为|打字"
            + "|再[来做弄开用操作打改给发放]|了再|后再|才能|才好|才行|才要|快要|马上要|下[回局把]|这[个种样]|那[个种样]|最近的|然后|或是");
    // A state report ("附近怪太多了") is not an operation ("把附近的怪清了").
    // Match the entire report, not just a symptom word somewhere in the clause.
    private static final Pattern CONDITION = Pattern.compile(
            "(?:(?:我|我现在|我这边|我们这|现在|附近|这儿|这里|这边|周围|洞里|房间里|外面|房子里|矿洞里|路上|这地方|这个房子)?"
            + "(?:的|已经|刚才|出门|刚出门|今天)?(?:有点|好|真|太|非常|实在太|实在|特别|越来越|还是|真的|有些|有点儿)?"
            + "(?:饿|渴|黑|暗|卡|远|危险|慢|冷|热|绕|无聊|没带吃的|没带食物|没带火把|没吃的|没血|要饿死|没蓝|没路|不够亮|看不清|看不到路"
            + "|(?:怪物?|敌人|僵尸|骷髅|苦力怕)(?:太多|好多|好凶|太吵|太烦|太危险)|全是(?:怪物?|敌人|僵尸|骷髅|苦力怕))"
            + "|(?:我)?(?:这次|这会儿|刚刚?|终于|已经|现在|已经快)?(?:开始|完成|准备好|做完|录完|拍好|拍完|做过|试过|准备完)"
            + "(?:了)?(?:录制|录屏|录像|录视频|拍照|拍摄|视频|照片|素材|截图|试验|测试|工作|准备工作|训练|任务))"
            + "(?:了|啦|啊|了啊|了吧|呢|呀|了呀)?");
    private static final Pattern NEGATIVE_STATUS = Pattern.compile(
            "不够用?|不足|看不[清见]楚?|看不到|动不了|走不动|跑不动|打不过|撑不住|上不去|下不来|爬不上去|出不去|没(?:有)?(?:血|力气|吃的|粮食|粮|食物|材料|东西吃|地方站|光|路|有路|体力|时间了)");

    // An operand can change the meaning of the next clause (held bow: Power vs Strength).
    // Never erase it as incidental context, even when the speaker is the player.
    private static final Pattern REQUIREMENT = Pattern.compile(
            "必须|只准|务必|前提|仅限|记得|需要满足|只允许|保证|确保|先决|条件|才算|为准|达到|不得|(?<![记舍跑走觉变省])得(?:能|有|是|淋|让|留|看得|可以|达到)"
            + "|(?:地方|地点|脚下|地面|区域|位置|落点|前方|所在地|站处)(?:还)?(?:得|要|需|有|应该|必须)|满足|生效|才行");
    private static final Pattern BINDING = Pattern.compile(
            "拿着|拿的|握着|握有|装备着|主手|副手|手[里中上持]|穿着|戴着|持有|这把|背包里|我在.{1,7}(?:里|中|上|旁|附近|周围|那边)$|这件"
            + "|[扣减]|相同数|等量|消耗|代价|换取|交换|相应数|捡|召[只条个头匹一出]|刷[只条个头匹一出]"
            + "|一[组箱块颗把只条瓶件套打份袋桶根个]|(?:想要|我要|我需要)(?!去|打|看|做|修|试|测|挖|拍|探|建|造|跑|赶|下|钓|搭|出|开|用)");
    private static final Pattern GAME_REQUEST = Pattern.compile(
            "游戏模式|创造|旁观|生存模式|冒险模式|换生存|难度|规则|落雷|雷击|闪电|时停|清除|重生点|出生点|复活点"
            + "|经验[值条等级]|生命值|饥饿条|饱食度|效果|满血|回满|[改换设切]成|[改换设切]回|[调改]到|清掉|杀死|传送|位移|召唤");
    private static final Pattern FILLER = Pattern.compile(
            "(?:(?:请|帮我|麻烦你?|劳驾|拜托|谢了|谢谢你?|先谢|辛苦了|有劳|帮个忙|帮忙|直接|立刻|马上|赶紧|快点|快|请你|现在|就现在"
            + "|能不能|可不可以|好不好|可以|执行|生效|开始|操作|只要|就好|就行|搞定|照办|走起|动手|弄一下|安排下|这次|就这|急用|我要|我这里|用这个|按这个|我自己|行吗|谢谢)"
            + "[吧啦呀哈呗吗啊哦]?){1,4}");
    private static final Pattern ARGUMENT = Pattern.compile("[PICHSMNU]");
    private static final Pattern GRANT = Pattern.compile(
            "(?:现在|先|再|直接|麻烦|请|快点)?(?:发给我|发我|给我|给自己|塞给我|送我|放我包里|放进我背包|我要|来点|给他|给她)(?:一下|吧|谢谢|就好|就行)?");
    private static final Pattern WORLD_TIME = Pattern.compile("天亮|天黑|白[天昼]|夜[里晚间]|清晨|早[上晨]|晚[上间]|日[出落间]|晨曦|[黑深半午子]夜|傍晚|黄昏|正午|中午|午夜|拂晓|破晓|黎明|夕阳|太阳|落日|时间|时刻|快进");
    private static final Pattern WORLD_RULE = Pattern.compile("流逝|流动|变天|死亡|掉落|保留物品|保包|时间锁|天气锁|锁住|循环|昼夜|日夜|自动[变切]|天气变化");
    private static final Pattern LOCATION = Pattern.compile("圆心|中心|范围|半径|原地|脚[边底下]|位置|我这|此处|这里|坐标|当[前作]|本人|自己|所在地|身边");

    private ClauseBoundary() {}

    // Do not execute a complete first clause followed by a short unsupported second one.
    // A surviving fragment has to carry an operand, express the selected action or be courtesy.
    static boolean accountsFor(String text, String action) {
        if (!text.contains(",")) return true;
        for (String s : text.split(",", -1)) {
            if (s.isEmpty() || ARGUMENT.matcher(s).find() || FILLER.matcher(s).matches()) continue;
            if (!belongs(s, action)) return false;
        }
        return true;
    }

    private static boolean belongs(String s, String action) {
        switch (action) {
            case "TIME_SET": case "TIME_ADD":
            case "DAY": case "NIGHT": case "DAWN": case "DUSK": case "NOON": case "MIDNIGHT":
                return WORLD_TIME.matcher(s).find();
            case "SUN": case "THUNDER": case "RAIN":
                return Targeting.has(s, "降水", "雨", "晴", "雷暴", "打雷", "电闪雷鸣");
            case "SUN_ON": case "SUN_OFF": case "SKY_ON": case "SKY_OFF": case "KEEP_ON": case "KEEP_OFF":
                return WORLD_RULE.matcher(s).find();
            case "CREATIVE": case "SURVIVAL": case "ADVENTURE": case "SPECTATOR":
                return Targeting.has(s, "创造", "生存", "冒险", "旁观", "观察者");
            case "HARD": case "EASY": case "NORMAL": case "PEACEFUL":
                return Targeting.has(s, "难度", "简单", "普通", "困难", "和平");
            case "LIGHTNING":
                return LOCATION.matcher(s).find() || Targeting.has(s, "雷", "劈", "闪电", "落点", "分散", "随机", "均匀", "我周围", "我附近");
            case "KILL_MOB": case "KILL":
                return true; // Targeting accounts for the full input using a stricter closed grammar.
            case "SPAWNPOINT": case "SUMMON":
                return LOCATION.matcher(s).find() || Targeting.has(s, "重生", "复活", "出生", "召唤", "生成", "刷出");
            case "MOVE": case "TP_TO": case "TP_HERE": case "TP_COORD":
                return LOCATION.matcher(s).find() || Targeting.has(s, "传", "瞬移", "移动", "送我", "带我", "拉我", "拉来", "目的地", "终点");
            case "FEED": return Targeting.has(s, "饱", "饥饿", "食物条");
            case "HEAL": return Targeting.has(s, "血", "生命", "治疗");
            case "CLEAR_EFFECTS": case "CURE": case "EFFECT":
                return Targeting.has(s, "药效", "效果", "状态", "药水", "只解除", "其他保留", "其他不动", "解除", "移除", "全清");
            case "GIVE": return GRANT.matcher(s).matches();
            case "XP_ADD": case "XP_SET": return Targeting.has(s, "经验", "等级");
            case "ENCHANT": return Targeting.has(s, "手里", "手上", "主手", "拿着", "附魔");
            default: return false;
        }
    }

    static String separate(String text, OperandModel roles) {
        int split = text.indexOf(',');
        if (split < 1 || split == text.length() - 1) return text;
        String left = text.substring(0, split).trim(), right = text.substring(split + 1).trim();
        if (left.isEmpty() || right.isEmpty()) return text;
        float beforeLimit = limit(left, true);
        float afterLimit = limit(right, false);
        boolean before = Float.isFinite(beforeLimit), after = Float.isFinite(afterLimit);
        // We will not strip both ends of a request or iterate until a program emerges.
        if (before == after) return text;
        String cue = before ? left : right, command = before ? right : left;
        boolean revised = before && REVISED.matcher(cue).matches();
        if (revised) command = CORRECTION.matcher(command).replaceFirst("");
        if (command.length() < 2 || command.contains("还是") || command.contains("或者")) return text;
        if (before && !revised && !COMPLETE.matcher(cue).matches() && !CONDITION.matcher(cue).matches()
                && !INSIDE.matcher(command).find()) return text;
        float confidence = roles.score(OperandModel.Role.FRAME, before ? cue + ",#" : "#," + cue);
        return confidence >= (before ? beforeLimit : afterLimit) ? command : text;
    }

    private static float limit(String cue, boolean before) {
        if (CONDITION.matcher(cue).matches()) return .08f;
        if (!HAN.matcher(cue).matches() || BINDING.matcher(cue).find() || REQUIREMENT.matcher(cue).find()
                || SECOND_ACTION.matcher(cue).find() || GAME_REQUEST.matcher(cue).find()
                || WORLD_RULE.matcher(cue).find() || WORLD_TIME.matcher(cue).find()) return Float.POSITIVE_INFINITY;
        if (before && REVISED.matcher(cue).matches()) return .20f;
        String context = NEGATIVE_STATUS.matcher(cue).replaceAll("缺");
        if (RISK.matcher(context).find() || REQUEST_WORD.matcher(cue).find()) return Float.POSITIVE_INFINITY;
        if ((COMPLETE.matcher(cue).matches() && !STILL_PENDING.matcher(cue).find())
                || PURPOSE.matcher(cue).matches() || MODIFIER.matcher(cue).matches()) return .10f;
        // Unseen personal motives need stronger evidence than a completed event. A bare
        // second verb ("砍树") cannot be treated as the sender's own purpose ("我去砍树").
        if (context.contains("没") || cue.contains("你")) return Float.POSITIVE_INFINITY;
        if (PERSONAL.matcher(cue).find() || BACKDROP.matcher(cue).find()) return .44f;
        if (SCENE.matcher(cue).find() && !CONFLICT.matcher(cue).find()) return .30f;
        return Float.POSITIVE_INFINITY;
    }
}

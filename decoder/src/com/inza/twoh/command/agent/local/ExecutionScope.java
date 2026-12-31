package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Constraints on immediate execution, checked before looking at any span.
 * Future scheduling, availability checks and withdrawn requests are not
 * single commands, even when the prospective action is recognized perfectly.
 */
final class ExecutionScope {
    private ExecutionScope() {}

    private static final String EDGE="(?:^|[,。!;:])";
    private static final String END="(?=$|[,。!;:])";
    private static final String TASK="(?:这|那|刚才这|刚刚这|上|前面这|本|刚才|我刚说的|我刚发的)(?:一|个)?(?:句|件|个|回|条|次|项|步|段)?(?:任务|操作|话|事|指令|命令|要求|请求|安排|委托|事情|决定|消息|念头|想法)?";
    private static final String PLEASE="(?:我|你|麻烦|请|帮我|替我|给我|帮忙|拜托|一下|就|已经|整个|干脆|还是|全部|都|先|直接|马上|暂时|现在|想|要|觉得|决定)";
    private static final String DROP="(?:取消|收回|撤回|放弃|撤销|暂停|忽略|中止|别动|搁置|算了(?!(?:了)?[,。!]还是)|去掉这条|打消|作废|无视|算作没说|先算了|划掉)";
    private static final Pattern CANCEL=Pattern.compile(EDGE+"(?:"+TASK+")?"+PLEASE+"{0,5}"+DROP
            + "(?:的|的是|上面|这|那|上|这个|刚才|刚才的|之前|刚说的|刚说过的|刚刚|一|句|条|件|事|这事|上面这条|次|它|本次|话|要求|安排|请求|操作|命令|委托|任务|消息|指令|一下|掉|掉了|了|吧|啦|哈|啊|哦|罢|就行|就好|谢谢|多谢){0,8}"+END);
    private static final Pattern LATER=Pattern.compile(
            "(?<!不)(?<!别)(?<!不用)(?<!无需)(?<!不想)(?<!不必)(?<!不要)(?<!无须)(?:留|排|搁|等|推|拖|挪|改|缓|延|放|移|换|移到|安排|暂存)(?:着|着等|去)?到?(?:下(?:一|个|一个)?(?:轮|次|场|把|回|关|局|周|个月|版本|环节|阶段|波)|明早|后天|下回|日后|明天|下半场|晚上再|以后再)(?!复活|重生|出生|日出|日落)"
            + "|(?<!不)(?<!别)(?<!不用)(?<!无需)(?:往后|往下|延后|向后)(?:挪|放|延|拖|缓|排|推)(?:一?[挪放延拖缓排推]|一点|一下|一阵|一会儿?|几天|一段时间|一段|一轮|些|下)?(?:再说|再办|了|吧|哈|啊|哦|行吗)?"+END
            + "|(?:等上?|再等|先等|过上?|再过|推迟|缓|稍等|等到)(?:半|[0-9一二两三四五六七八九十百千几]+)(?:个)?(?:小时|钟头|分钟|秒钟?|天|轮|会儿?)(?:后|以后|之后|到了)?(?:再|才|去做|执行|办|处理|弄|动手|开始|来做|起效|给我|帮我|把|等我|确认|生效)"
            + "|(?:许可以后|等通知|等回复|等到时候|改天|得空|下回合|下一轮|以后|过会儿|过一会儿|过一阵子|过阵子|回头|下次上线|晚会儿|一会儿|晚点|一会)(?:再|才)(?:让|把|给|做|执行|帮|去|处理|改|发|弄|来|调|开|关|升|传|刷|召|记得|开始)");
    private static final Pattern WITHDRAWN_DATA=Pattern.compile(
            "(?:不要|不用|别|不能|不许|无需|禁止)(?:采用|按|用|使用|照着|照)(?:我|刚才|前面|刚刚|刚说的|这|那|上面|这个|这些|一组|组|个|些|的){1,6}(?:数字|数据|参数|数值|数量|数目|数|时长|配置)"
            + "|(?:去掉|扣掉|扣除|减去|减掉|刨去|除掉)(?:他|我|她|自己|背包|包里|身上|已经|现在|手里|手头|的){0,4}(?:原有|现有|已有|有的|拿到的)"
            + "|(?:仅|只)(?:改|设置|关掉|关闭|关|隐藏|显示|去掉|移除|清掉|清除)(?:药水|效果|状态|的){0,3}(?:粒子|图标)");
    // A preceding, unfinished action cannot be expressed by an
    // immediate command. A completed observation ("做完了，…") is
    // different from an instruction to wait for completion first.
    private static final Pattern PREREQUISITE=Pattern.compile(
            "(?:完|完成|完成后|完之后|好了以后|好了之后|搞定后|到达后|结束后|结束之后)[^,。!;:了]{0,7}(?:再|才)(?:把|送|发|给|替|帮|让|奖|赏|补|设|改|调|切|传|刷|召|交|拿|弄|加|扣|执行|开始)"
            + "|(?:^|[,。])(?:[A-Za-z0-9_]{1,16}|他|她)(?:来|去|能|要|愿意|完成|到|同意|答应|接受)[^,。!;:了]{1,10}就(?:把|送|发|让|给|替|帮|奖|赏|补|改|调|切|传|交)[^,。!;:]{1,20}(?:他|她)(?:吧|啊|就行|好了|了)?[。!]*$");
    private static final Pattern CONDITIONAL=Pattern.compile(
            "(?:只在|仅当|仅限|只要是|只有在|只适用|仅对|只对|仅在|要求在|只允许在|前提是|满足条件时).{0,20}(?:生效|触发|有效|执行|使用|操作|才行|可以|有用|再动手|才能|才允许|才可以|才给)"
            + "|(?<!不)(?<!无)(?:如果|假如|倘若|(?<!主)要是|一旦|(?<![零〇一二两三四五六七八九十百千0-9])万一)[^,。!;:]{1,22}+"+END
            + "|(?:需要|必须|务必|保证|确保|得是|要是|只有|等到|只有等|等我|等他|等她|要等).{0,24}(?:才给|才能(?!测试|检查|验证|拍|录|观察|看|完成演示)|才准|才执行|才可以|才行|才做|才动手|才生效|再动手|再执行|再操作|再给)"
            + "|(?:满血|白天|晴天|下雨|晚上|地上|地面上|站在.{1,8}|手里有.{1,8}|拿着.{1,8}|在.{1,6}模式|在线|够用|满足|同意|上线|入场|允许|存完|准备就绪)(?:的情况|的状态|了)?(?:才让|才做|才给|才准|才允许|才能|才生效|才行|后再)"
            + "|(?:执行|操作|动手)(?:前|之前)(?:一定|必须|记得|需要|要|还得|先|帮我|你){0,3}(?:看看|问|征求|检查|确认|检测|判断|验证|核对|看下|看一下|备份)"
            + "|(?:脚下|目的地|落脚点|传送点|周围|附近|前面|落点|目标位置)(?:一定|必须|得|要求|需要|要有|不能有)(?:是|有|能|保持|没|为|留|无|在|安全|空间|空气|方块|水|地面)");
    private static final Pattern DIRECT_DENIAL=Pattern.compile(
            EDGE+"(?:啊|我|我说|先|请|你|请你|麻烦|现在|暂时|这次|这回|以后|还是|已经|其实|再|刚才|这条|这句|就|也){0,4}"
            + "(?:不用|不必|不要|不准|不许|别|不需要|无须|无需|禁止|用不着|请勿)(?:再|你|给我|去|替我|马上|立即|真|真的|实际|继续|直接|现在|帮我){0,3}"
            + "(?:沿着?|向着?|往[东西南北上下]|从.{0,18}(?:扣|减|拿|收|抽|移|清|删|剥)|把.{0,18}(?:传|扣|减|加|升|移|去|删|清|换|设)|传送|瞬移|移动|召唤|附魔|生成|奖励|扣除|赠送|发放|派送|增加|减少|添加|补发|给.{0,14}(?:刷|加|扣|发|送|补|升|拿|开|调(?!成|回|为)|设|附)|扣[0-9一二三四五六七八九十]|发给|送给)");
    // A negative alternative followed by an explicit choice is not
    // withdrawal. The actual choice is checked again by the world parser.
    private static final Pattern REJECTED_OPTION=Pattern.compile(
            "^(?:别|不要|不用)(?:再)?(?:给我|帮我)?(?:开|开启|选|调成|调为|设成|切成)(?:和平|简单|容易|普通|正常|困难|创造|生存|冒险|旁观者?)(?:模式|难度)?了?,"
            + "(?=.{0,16}(?:调|换|改|要|设|切|选).{0,9}(?:和平|简单|容易|普通|正常|困难|创造|生存|冒险|旁观))");
    // Voice transcripts often drop every punctuation mark. A deictic
    // withdrawal can still refer to the entire previous imperative. Do not
    // confuse withdrawing the request with removing a potion or XP.
    private static final Pattern VETO=Pattern.compile(
            "(?:我|咱|本人|我们)(?:并|从来|现在|压根|根本|真的|刚才|可|暂时|其实){0,3}(?:还没|没有|没|并未|未曾|不是要|没打算|不打算|不想|不让)(?:再|真的|明确|想要|先|正式|直接)?(?:要求|授权|吩咐|委托|请|允许|让|叫|同意|批准|说过要|通知|拜托)(?:你|您|去|做|给|执行|实际)(?!停|等|再等|撤|取消|推迟|延后|挂起)"
            + "|(?:没有|没)(?:让|授权|叫|命令|要求|允许|吩咐)(?:你|您)(?:来|去|照|动|给|替|处理|做|办|刷|帮|执行|在|召|杀|改|清|调|开|发|把|将|送|弄|传|[。,:!;])"
            + "|(?:这|那|刚才|刚刚|先前|上面|前面|上|我刚才的)?(?:一|个|面这|面那)?(?:句|条|件|次|步)?(?:话|命令|指令|要求|请求|操作|委托)?(?<!给)(?<!帮)(?<!替)(?<!为)(?:由我|我|本人)(?:决定|现在|要|已经|直接|就|还是|想|重新|马上|全部){0,3}(?:撤掉|撤了|收回|撤回|撤销|取消|不要这个|不想办|不办|作废|反悔|不做)(?:了|吧|啦|啊|哈|嘿|一下|掉){0,3}"+END
            + "|(?:收回|撤回|撤销|撤掉|撤了|删除|删掉|取消|别管|作废|无视|不算|忽略|划掉)(?:我|本人|掉|上面|前面|先前|刚刚|刚才|刚|说过|说|提|发|的|那|这|上一|上|本){1,6}(?:一)?(?:句|条|次|件|话|要求|指令|请求|命令|委托)(?:任务|事|要求|请求|操作|命令|指令|了|吧|话|哈|啊){0,3}"+END
            + "|(?<!测试)(?<!比赛)(?<!演示)(?<!实验)到此为止(?=$|[,。!]?$|吧|啦|哈|啊)|说错说错|错了错了|不算不算|别别别|按错了|点错了|打错字|不必费心了|别操心了|不麻烦了|忘了这回事|不用管刚才|作废处理|不要当成真");
    private static final Pattern HOLD=Pattern.compile(
            "(?:先|暂时|暂且|麻烦|请|帮我|给我|就|还是|只|只要)(?:把(?:这|那|上)?(?:个|次|件事|句话|条|句)?|把它|先|这条|这句|先把它|给我|帮我){0,3}(?:挂着|搁着|挂起|留着别做|保存|先存|存一下|存好|等一等|缓办|不要急|别忙|记下来|记住|记下|记录下来|记录一下|暂存|留个记录|放一边|收起来|停一下)"
            + "|(?:往后|往下|推后|向后|延后|延期|往后面)(?:拖延|顺延|挪动(?![0-9零一两二三四五六七八九十]|.{0,4}格)|延迟|安排|排队|延一延|推迟|放放|延后)|(?<!不用)(?:往后顺延|先缓缓|先放下|等一下再|延迟执行|过后再说|下回再说|等我想好|稍微等等|等一等再|先不要急|先别急|先等等|暂时缓一缓|等我再|再考虑下|别忙着|先听我说|听指示再|先不要动|先别跑|不要启动)"
            + "|(?:排|放|加|留|拖|安排|挪|推|换|移)(?:进|在|到|入)(?:明早|后天|下轮|下把|下次|今晚再|明天|以后|下周|下半场|下个|下一)(?!重生|复活)"
            + "|(?:下轮|下回合|明日|下局|下回|下把|改天|晚些|明早|明天|后天|周末|下次|今晚|下周|下个月)(?:我|你|才|再|帮我|替我|给我){0,3}(?:执行|动手|办|做|处理|开始|弄)"
            + "|(?:我|我们|咱|这边)?(?:还要|还得|需要|得先|再让(?:我|咱)|让我先|打算再)(?:再|先)?(?:想想|想一下|想一会儿?|商量|确认一下再|考虑一下|考虑考虑|考虑一会儿?)"
            + "|(?:等|到|等到).{1,9}(?:时|好了|完|完毕|到了|到齐|结束|之后|以后|上线|收工|开赛|重生|开局|下线|回来|点头|到达|允许|出现|出发|那一刻|时候|通知)(?:再|才)(?:给|替|来|为|帮|让|做|开始|动|在|执行|处理|把|将|发|送|拿|用)"
            + "|(?:^|[。,:;!])(?:先|就|暂时|还是|您|你)?(?:不用再|不需要再|不必再|别再|先不要|请勿|不要真的|先别|别忙着)[,。!;:]");
    private static final Pattern MENTION=Pattern.compile(
            "(?:帮我|替我|请|给我|麻烦|需要你)?(?:校对|检查语法|校验语法|复述|分析|朗读|念一下|重复|看一眼|评价|润色|点评|听听|翻译|抄写|解读)(?:一下|一下子|下|我刚才的)?(?:这|那|我说的|我发的|刚才的|刚刚的|上面这|上)(?:一)?(?:句|条|段|行|个请求|句话)"
            + "|(?:猜|你看|你听|想知道|告诉我)(?:一下|猜|我|他|她|这句|我想|我在){0,3}(?:想干嘛|干嘛|什么|含义|什么意思|怎么说|会怎么样|是啥意思)"
            + "|(?:在|从)(?:书上|屏幕上|台词里|论坛|聊天框|纸上|广告上|牌子上|弹幕里|群里|教程中|聊天记录里|公告上)(?:刚|好像|之前|刚刚)?(?:看到|看见|听到|读到|发现|抄到|学到|找到|抄来|写着)"
            + "|(?:只|只是|刚才只|我在|只想|我就|单纯|仅仅|就当|就算)(?:在|要|是|想)?(?:念|读|说给你听|大声读|朗读|练习(?:打字|发音|读|说话|语音|输入|朗读|台词)|演戏|演个戏|对台词|表演|试试识别|试识别|试录音|练发音|读出来|看看效果|念给你听|研究一下|试麦|演练|试试麦|模拟一下)"
            + "|(?:人声|语音|发音|语音识别|录音|识别率|话筒|麦克风|收音|试麦|听写|台词|输入法)(?:的)?(?:校对|测试|校验|调试|试验)(?:就好|中|结束|用|而已|完成|专用|阶段|一下|完了|完毕)?"+END);
    private static final Pattern ADDITIONAL=Pattern.compile(
            "(?:操作|执行|处理|动手|生效|领取|做|附魔|传送)(?:之)?(?:前|后)(?:必须|还要|得|要|立刻|随后|马上|先|请|记得|别忘了|还得|请你|一并|同时|就|再|帮我){0,4}(?:备份|通知|截图|恢复|还原|调回|退给|收回|拿回|核对|告诉|清理|清除|检查|测试|查|汇报|反馈|返回|回报|说|加|给|送|拿|发|切|变回|取消|移除)"
            + "|(?:必须|一定要|只能|要求|前提是|要等)(?:我|你|他|队友|所有人|玩家)(?:站在|处于|手持|手里有|拥有|脚下|穿上|脚踩|戴着|靠近|先去|先拿到|先收到)"
            + "|(?:别忘了|[,。!;:](?:还得|另外)|另外还要|顺手还要|同时还要|再顺手)(?:先|再|也|顺手|顺便)?(?:给我|传送|清除|清空|开|补|送|杀|把|发|通知|移除|修好|恢复|关闭|记录)");
    // Imperatives quoted as hypotheses or subsequently withdrawn. This
    // check is never run on a substring in place of the original request.
    private static final Pattern INDIRECT=Pattern.compile(
            "(?<!不是)(?<!并非)(?<!不做)(?<!不用)(?<!不再是)(?<!不用再)(?<!不必再)(?<!不是在)假设|算[了啦](?:吧|啊|哦)?[。!]*$|还是算[了啦]|不作数了|想来想去算了|如果说|倘若|只想(?:先|再)?(?:听|看一下|看看|了解|知道|学|研究|问)|(?:上面|这个|这件事|这事|这条|这次)?我(?:还要|还是|决定|打算|要|就)?自己(?:来|办|弄|操作|处理|动手|做)(?:吧|好了|啊|啦|了)?"+END
            + "|(?:再过|等到?|过上?)"+TimeExpressions.NUMBER+"(?:个)?(?:游戏)?刻(?:再|以后|之后|到了|给|把|才|执行|让|替|帮|时)"
            + "|(?:撤回|取消|撤销|放弃|暂停)(?:刚才|刚刚|之前|原先|先前)?(?:把|将|给|为|替|请|帮|让)(?![^,。]{0,16}(?:加|附|施加)的[^,。]{1,7}(?:效果|药效|状态)).{0,24}(?:清|杀|删|给|移|抹|消|附|升|设|生成|召唤|传送|换|扣|调|加)"
            + "|(?:(?:清除|清空|清理|消除|解除|去掉|加上|添加|移除).{0,12}(?:状态|效果|药效)|经验|指令|操作|任务|请求|要求)(?:先|还是|全部)?(?:撤回|取消|撤销|放弃|暂停)(?:吧|好了|算了|掉|了|啦)?"+END);
    static boolean blocked(String request) {
        return blocked(request,false);
    }
    // With two resolved amounts the separator may join a factual
    // observation to the only requested act. Do not drop either side
    // or ignore any other obligation, condition or cancellation.
    private static boolean separate(String text, boolean observation) {
        java.util.regex.Matcher match = ADDITIONAL.matcher(text);
        while (match.find()) {
            if (observation && text.startsWith(",另外",match.start())) continue;
            return true;
        }
        return false;
    }
    static boolean blocked(String request, boolean observation) {
        String s=Normalizer.normalize(request,Normalizer.Form.NFKC).replace(" ","");
        return SpeechPurpose.veto(s) || PREREQUISITE.matcher(s).find() || INDIRECT.matcher(s).find() || ArgumentScope.blocked(s) || SpokenPreamble.additional(s) || LATER.matcher(s).find() || CANCEL.matcher(s).find() || CONDITIONAL.matcher(s).find() || WITHDRAWN_DATA.matcher(s).find()
                || VETO.matcher(s).find() || HOLD.matcher(s).find() || MENTION.matcher(s).find() || separate(s,observation)
                || DIRECT_DENIAL.matcher(REJECTED_OPTION.matcher(s).replaceFirst("")).find();
    }

    private static final Pattern EXCLUDED = Pattern.compile("(?:并非|不是|别给|不要给|不算|别算上|不包括|排除|并不是|又不是|跳过|略过|撇开)(?:给|为|对|玩家|队友|那位|叫做|叫|名叫){0,3}([A-Za-z0-9_]{1,16})(?![A-Za-z0-9_])"
            + "|(?<![A-Za-z0-9_])([A-Za-z0-9_]{1,16})(?:(?:不需要|不用|不必|不要|无需|不想)(?=(?:再)?(?:升|加|补|提|增|扣|减|给|发(?!光)|附|传|拿|送|领|来|参与|移动|获得|收下|清除|调到|设置|[。!,;:]|$))|不算|不参与|别给|先别|就免了|除外|不包括|不算在内|(?:的)?(?:这|那)?(?:一)?(?:行|项|份|个人|条|个)?(?:先|直接)?(?:跳过|略过|划去|划掉|不算|排除))");
    private static final Pattern ADVANCE = Pattern.compile(
            "(?:往|朝|向)(?:着)?(?:将来|未来)(?:跳|拨|推|走|移|调|快进|推进)|走完(?:接下来|后面|剩下)|(?:让|使)?(?:世界|游戏)?时间(?:再|能|继续)?(?:流过|流逝|经过|前进|走过|度过|过去|往前走)(?!到|至)");
    private static final Pattern ABSOLUTE = Pattern.compile(
            "(?:定|设定)(?:一?个|下|一下)?(?:当前|新的)?经验(?:等级|级别|值|条|点数)|(?:经验|等级)(?:条|值|级别|点数|等级)?(?:直接|全部|完全)?(?:覆盖|写死|填成)|(?:等级|经验)(?:就|直接|按|点数)?定[在为到成]");
    private static final Pattern SPECIFIC=Pattern.compile(
            "(?<!每)(?:一个|那个|这个|某个|特定|指定|(?<!每一)个|一种|一种叫|叫做|名字是|名为)(?:的|药水|负面|正面|身上的|异常){0,3}(?:状态|效果|药效)(?:[,。!:]|$)|(?:效果|状态|药效)(?:的)?(?:名称|名字|叫|名为)");
    // /effect clear has only two arities: one exact ID or the complete
    // set. No command in this ABI implements a filtered complement.
    private static final Pattern ALL_STATES=Pattern.compile(
            "(?:所有|全部|一切|每一种|每个)(?:的)?(?:药水|药物)?(?:状态|效果|药效)"
            + "|(?:效果|状态|药效)(?:栏)?(?:给我|帮我|都给我|全给我)?(?:全部|统统|全|都|清空|清干净|清零)"
            + "|(?:清空|清零|清干净)(?:.{0,10})(?:身上的|现有的|当前的)?(?:药水效果|效果栏|状态栏|药效栏)"
            + "|(?:清空|清零)(?:我|他|她|自己|[a-zA-Z_][a-zA-Z0-9_]{0,15})?(?:的|身上的|当前的|现有的)?(?:药水)?(?:效果|状态|药效)"
            + "|(?:状态|效果|药效)(?:一个|1个|一个也|1个也)不留");
    static boolean allStates(String normalized) {
        return ALL_STATES.matcher(normalized).find();
    }
    private static final Pattern EXCEPTION=Pattern.compile(
            "(?<![清移消解去删祛驱剔排])除了|除外|以外的|之外的|唯独|其余的清|其他的清|(?:^|[,。!;:])除去[^,。!;:]{1,16}[,。!;:]");
    // "tp <entity> <entity>" has no offset, landmark, heading,
    // facing or safety argument. Reject a spatial qualifier even if
    // both encoders agree about the two players and the action.
    private static final Pattern OFFSET=Pattern.compile(
            "(?:(?:正|偏|的|靠|往|朝|向|斜|左|右|上|下){0,3}(?:东南|东北|西南|西北|东|西|南|北|前|后|左|右|上|下)(?:手边|边|侧|面|方|角|头|端|边上|偏|一点|[0-9零一二三四五六七八九十两半])"
            + "|正?对面|背后|身后|头上|头顶|脚底下|正下|更高|更低|上空|准星|安全|平地|离地|脸朝|朝向|面朝|望向|视线|面对|偏移|错开|交换|互换|附近的|刚才站|原来站)");
    private static boolean exactDestination(String source,String command) {
        int end=command.indexOf(' ',3);
        if (end<0 || command.indexOf(' ',end+1)>=0) return true;
        String s=Normalizer.normalize(source,Normalizer.Form.NFKC).replace(" ","");
        int boundary=Math.max(s.lastIndexOf('传'),Math.max(s.lastIndexOf('送'),s.lastIndexOf('挪')));
        return !OFFSET.matcher(s).region(Math.max(0,boundary),s.length()).find();
    }
    // World settings have no region parameter. An explicit restriction
    // must not be discarded even if each reader agrees on the setting.
    // "I'm at ...; please change the weather" is not such a restriction.
    private static final Pattern REGION=Pattern.compile(
            "(?:只在|仅在|仅限|限于|只限|局限|仅作用于|仅对|只作用于|别处不|其他区域不|其他地方不|别的地方不)"
            + "|(?:仅|只|光|就)(?:给|让|把|对|限|改|调)?[^,。!:;?改设调开关切换变]{0,14}?(?:这|那)(?:里|儿|边|块|片|带|一片|一带|一区|个区域|一区域)"
            + "|[这那](?:一)?(?:片|块|带|个区域|片区域)(?:的)?(?:改|调|切|换|设置|变|设|时间|天气|难度|昼夜|游戏规则|开|关)"
            + "|(?:局部|区域内|范围内|半径|区块内|区块里|区域限定)");
    private static final Pattern SWITCH_CHOICE=Pattern.compile(
            "(?:关(?!于|注|系|卡)|开(?!局|始|场|荒|战)|启用|禁用|停用|取消|勾选|恢复)[^,。!:;?]{0,16}还是(?:应该|要|直接|先|把|将)?(?:关|开|打[开勾]|启用|禁用|停用|取消|勾选|恢复)");
    static boolean wrongExtent(String text, LocalPlan result) {
        if (result==null || result.kind!=LocalPlan.Kind.SINGLE) return false;
        if (result.value.startsWith("tp ")) return !exactDestination(text,result.value);
        if (result.value.startsWith("gamerule ") || result.value.startsWith("time ")
                || result.value.startsWith("weather ") || result.value.startsWith("difficulty ")) {
            String world=Normalizer.normalize(text,Normalizer.Form.NFKC).replace(" ","");
            return REGION.matcher(world).find()
                    || result.value.startsWith("gamerule ") && SWITCH_CHOICE.matcher(world).find();
        }
        if (!result.value.startsWith("effect clear ")) return false;
        String s=Normalizer.normalize(text,Normalizer.Form.NFKC).replace(" ","");
        if (EXCEPTION.matcher(s).find() || s.contains("图标") || s.contains("状态栏显示")) return true;
        if (!result.value.contains(" minecraft:") && has(s,"不影响","不许碰","不能碰","别碰","留下来","其余","除了","只留","不包括","不算上","别去掉","别清掉","不要去掉")) return true;
        return result.value.contains(" minecraft:") && allStates(s)
                && has(s,"包括","算在内","也去掉","也清","也得清","也不要","也清除","一个不留","在内","所有药水效果","所有状态","所有的状态","所有效果","所有的效果");
    }
    static boolean agrees(String text,String command,IntentModel model) {
        if (command==null)return true;
        if (!ArgumentScope.fits(text,command))return false;
        String s=Normalizer.normalize(text,Normalizer.Form.NFKC).replace(" ","");
        if ((command.startsWith("time ") || command.startsWith("weather ") || command.startsWith("experience ") || command.startsWith("enchant "))
                && SpokenPreamble.hasDetachedValue(s))return false;
        if (command.startsWith("time set ") && ADVANCE.matcher(s).find()) return false;
        if (command.startsWith("time add ") && WorldPhrase.clockLiteral(s))return false;
        if (command.startsWith("time add ") && has(s,"游戏日","游戏昼夜")) {
            String normalized=TimeExpressions.normalize(s);
            if (normalized==null || !normalized.contains(command.substring(9)+"刻")) return false;
        }
        if (command.startsWith("experience add ") && ABSOLUTE.matcher(s).find()) return false;
        if (command.startsWith("effect clear ") && command.indexOf(" minecraft:")<0) {
            if (SPECIFIC.matcher(s).find())return false;
            Utterance u=Utterance.scan(text,model.lexicon);
            if (u!=null) for (SlotLexicon.Entry e:u.subjects) {
                if (e.effect!=null && !allStates(s) && !has(s,"所有效果","所有的效果","全部效果","全部的效果","全部清","所有状态","所有的状态","全部状态","状态全","效果全","全都清","药效全","一切效果","无论好坏")) return false;
            }
        }
        Matcher denied=EXCLUDED.matcher(s);
        while (denied.find()) {
            String name=denied.group(1)==null?denied.group(2):denied.group(1);
            for (String word:command.split(" ")) if (word.equalsIgnoreCase(name)) return false;
        }
        return true;
    }
    static boolean relativeClock(String raw) {return ADVANCE.matcher(raw).find();}
    static boolean assignsXP(String raw) {return ABSOLUTE.matcher(raw).find();}
}

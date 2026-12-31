package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * Interprets a single, intact aside. The frame network classifies only its role;
 * it may not erase conditions, an operand, another action or a target. Two
 * competing asides, multiple boundaries and ambiguous requests abstain.
 */
final class SpokenScope {
    private static final Pattern CLAUSE = Pattern.compile("[\\u4e00-\\u9fff]{2,24}");
    private static final Pattern CONDITIONAL = Pattern.compile(
            "靠近就|接近就|如果|假如|假设|假定|哪怕|要是|要不|万一|一旦|只有|除非|无论|条件|前提|否则|触发|必须|的话|为止|方可|随时|期间|当时"
            + "|再$|时$|后$|前$|就$|了才|好再|完再|再做|再来|再说|过后|之后|以后|之前|过一会|过会|等到|等会|待会|等下|等我|下次|下一|下个|什么时候|的时候|时候|后再|之时|时再|时就|刚要|那一刻|那会|那时|那时候|那一下|之际|之中|在此之前|一到|到时|就得|才算|晚点|回头再|还没|尚未|明天|将来|一次|每[隔次天晚当过]|延迟|倒计时|定时|下一步"
            + "|需要先|我得先|我需要你|先[来帮把给去查弄看看问听做确认送动试]|才[能可行执做生动算会给来弄要]|(?<!我)得(?!到|很|太|快|真|像|上|下)|我得(?!去|用|赶|先|自己)|需要有|得有|位置在|限制|优先|要求|要能|只能|至少|最多|要在|光是|期间|保证|确保|前后|未[经到完]|准许|许可|批准|允许");
    private static final Pattern SPEECH = Pattern.compile(
            "研究(?:一下|下|怎么|如何|能否|能不能|是否|个)|分析一下|分析下|探讨|帮我看看|报错|照办|只是|聊天|代码|喊|提出|提过|备份|反过来|比方|不对|误会|无效|我会|我先|我叫|我无法|没权|有权|讲|问|原话|听|写|说|教|消息|讨论|命令|范例|例子|举例|示范|演示|示例|输入|重复|复制|解释|告诉|梦|玩笑|假装|文本|测试用例|建议|攻略|指令|验证|查询|记录|记下|估计|教程|意思|保存|确认|核实|想象|猜|声称|看起来|学会|试探|想过|通知|发言|提醒|提到|请求|实现|学怎么|句子|意思|样例|文档|示意|描写|描述|原理|练习打字|想知道|好奇"
            + "|吗|么|为何|如何|几|哪|多少|是不是|是否|能否|敢不敢|行不行|可不可以|谁|听我|看我|查下|看看我|我想先");
    private static final Pattern REJECT = Pattern.compile(
            "悔|打住|不做|算了|算啦|罢了|没事了|取消|要不要|搞错|不算|撤|作罢|作废|拒绝|禁止|严禁|忽略|收回|停手|禁用|错了|错字|误解|暂停|改主意|反话|改口|停下|免得|说错|未必|别|先不|哪怕|避免|搁置|我没有|我没让|没让|没说|没打算|没决定|算[啦吧]|不(?:是|要|许|能|想|行|用|需|准|同意|急|改|做|执行|了|算|确定|打算|再|许|必|可以|喜欢|敢|妥|合适|允许|接受|希望|打扰|影响|应该|知道|保留)");
    private static final Pattern ARGUMENT = Pattern.compile(
            "给我|帮我|替我|你|他|她|我们|大家|有人|朋友|队友|那人|玩家|全服|全体|别人|对方|敌人|我的也|我想要|还想要|同样|相同|按原样|我自己扣|我现在换|我还要|余额|扣除|背包里的|站在|站的地方|安全点|周围有|周围没|落点|目的地|目标|半径|范围|位置|距离|坐标|圆心|中心|附近|原样|另一个|其他人|旁人|附近的|我也想|我也要|还要|也要|也给|要给|一份|一半|一组|一套|一格|一把|一块|一双|一件|一个人|一起|害人|安全区|我想你|礼物|拿走|用掉|交易"
            + "|装备着|穿着|主手|拿的是|拿着|我拿|手里|手中|手持|手头|手上|握|附魔|锄头|帽子|靴子|胸甲|裤子|护腿|头盔|武器|好效果|坏效果|好的|坏的|保留|留下|留着|补偿|交换|当作|改为|换成|持续|条件是|格内|格外|格子|秒|分钟|小时|钟头|一轮|组|次|十|百|千|万|[二两三四五六七八九]");
    private static final Pattern ANOTHER_TASK = Pattern.compile(
            "翻新|重构|重置|翻修|重建|装修|建成|改建|拆除|换掉|铺满|夷平|填满|改造|拆掉|挖空|改为|改成|变成|清空|清掉|整片|整座|整个区域|全都要|还想|另外|而且|然后|接着|接下来|第二|第一步|依次|即将|一遍|一回|只要|同时|一并|顺便|还是|或者|随后|以及|并且|只限|一边|自动|还有|麻烦|拜托|我让|我要求|我想造|我想建|我想搭|我希望|我自己(?:拿|给|得|取|要|想要|加|扣|分|留|收|用掉|再)|给[我他她]|我要(?:一|两|三|四|五|六|七|八|九|十|半|两|双|件|把|组|块)|我自己再|我还得|关过|开过|调过|设过|改过|做过|用过|设的|空出来"
            + "|指[定示]|生效|传送|传我|击杀|杀死|清理掉|移除|修改|切换|生成|召唤|降下|落雷|雷击|执行|操作|启用|关闭|开启|清除|开创造|开生存|设置|调整|转给|给予|发给|命名|血量上限|升级|分给|返还|恢复到|掉落|出生点|重生点|还原|安全位置|我自己来$"
            + "|^(?:等|当|就|还|再|或|但|记|先|那就|让|把|给|请|也|看一下|帮|去|过一|想让|来个|继续|刚才的|往|替|想把|要把|要|需要|我想让|我想把|我想看一下|我想看看我|我希望|只|只想|顺手|我自己会|我再|我给|我把|我先)");
    private static final Pattern VERB = Pattern.compile(
            "^(?:给|把|让|切|改|换|设|调|刷|做|建|搭|挖|升|造|修|清|来|查|放|传|拉|杀|开|关|拿|送|打|装|起|丢|撤|添加|盖|砍|拆|加|减|扣|飞|试下|补|弄|上|提升|召|带|种|用|找|允许)");
    private static final Pattern NARRATIVE = Pattern.compile(
            "^(?:我(?:要|正|还在|准备|打算|急|想|得|就|已经|自己|刚|在|马上|今天|现在|这边|这里|好|最近|没|手|快|是|又|站|被|的|都|人|困|太|实在|这|去|受|有|进|到|可|才|迷|身上|不够|怕|缺|需要)|为了|用来|拿来|准备|打算|正在|因为|太|天太|外面|这边|这里|前面|这儿|天已经|刚|已经|终于|总算|现在我|快要|实在是|现在太|东西|装备|主要是)"
            + "|(?:完|着|了|完毕|就绪|到位|就位|站稳|结束|受伤|卡住|着急|太吓人|走丢|不够|用光|见底|用的|要用|要用的|需要用|备用|用|太暗|太黑|太亮|看不清|太大|快没血|太远|没血|刚到|看不见|缺东西|好了啊|快死啦|太慢|太吵|太难|有点卡|饿死啦)$");
    private static final Pattern DESCRIPTIVE = Pattern.compile(
            "刚|已经|我|因为|好像|感觉|太|实在|快没|最近|地上|光线|视野|挺|老是|有点|根本|满地|全是|都是|一直|真|好多|又|都|在|快要|之前|被|挺|有些|老有|就差|都没|只剩|连着|没[有血气饭吃光]|一直|完了|得像|只剩|缺|了|呢|啦|呀|嘛|用$");

    // Rare descriptions have less predictable word order than "I just...".
    // They use a *second* independent check on the uncut message, never a
    // blanket exception to the checks for quoted/conditional/compound text.
    private static final Pattern POSSIBLE_ORDER = Pattern.compile(
            "才(?:能|做|要|给|可|行|算|来|动)|就(?:要|得|给|做|来|传|召|执行)|后(?:再|就|才)|还得先|一旦|为止|直到|之前|之后|以后|时$|还没到|还没完|再帮|继续|我会|刚要|按原样|按之前|保持|跟上回|安全|一定|得是|得有|得给|要求|只能|只能给|必须|可以先|先给|先做|我刚说|我才说|取决于|指定"
            + "|(?:我|这边|大家)?(?:要|想|需要)(?:一|几|多|新的|同样|个|座|另一|你|给|更|把)|我想让|来一个|还想|能给|也给|不准|任意一个|各来|还有|剩下的|再来|一个人|要给|要用掉|另有|另外|一并|甚至|的话|先别|什么|行不行|我自己给|得先|还是|我也要|我想要|下一个|别忘"
            + "|听人|听过|听见|念|读|朗诵|喊|转述|语音|配音|对白|通知|短信|消息|词条|屏幕|文字|试读|这一句|这句话|我才发现|我刚收到|任务是|已经发给|我想知道|了解|我配|我在配|比方|意思|刚才发|上一条|误会|想到|我亲自|听从|操作|规划|演出|换个|看完再|故事|建议|我说|教我"
            + "|先|条件|这次不用|用我的|从我|数量|几份|点经验|两位|一人|我的也|我也|同样的|相同的|只做|只给|只对|想领|想拿|要点|也来|我来给|先看看|按照|要是|三个人|来个|有空才|也想要|范围|我需要|允许|必须|要能|特殊|[格秒级组]|分钟|半径|时间|手中的|手里的|附魔|算啦|我自己来|不要");
    private static final Pattern INCIDENTAL = Pattern.compile(
            "我得(?=去|赶|回|下|准备|找|救|躲|自己)|(?:觉|记|弄|打|吹|烫|累|摔|吓|忙|晃|敲|堵|卡|跑|撞|追|绕|挤|饿|跳|砍|爬|堆|气|飞|炸|烤|笑)得|距离(?:开服|开局|上次)|好几(?=行|炉|辆|页|家|年|天|回|趟|堆|把|次|局|座|层|个)|想一口气|得(?=我|有点|一塌|走不动|太|很|飞|厉害|特别|跟|可以|快|不|没|上|下|发慌|像|慌|高|慢|满地|到处|乱|头晕|眼睛|站不稳|人|看不清|眼花|真|连)"
            + "|几(?=[天回次分只块条乎个步处遍把场颗座台架])|几个|几乎|(?:上|那|刚才那|这)次|(?:两|三|四|五|六|七|八|九|十)(?=[天回次只条个步处遍把场颗座台架])|(?:我把|我给)(?=.{2,14}(?:完|好|了|过)$)");
    private static final Pattern DESCRIPTION = Pattern.compile(
            "^[^,]{0,4}想(?:看|试|躲|打|赶|去|用|拍|躺|逛|欣赏|听|钓|体验|找|当|休息|好好|多练)|刚|太|都|终于|又|最近|总是|看着|主要|满|全|常|实在|负责|真|一直|好像|已经|昨天|今天|打算|发现|没[血气]了|感觉|到处|等了|早就|刚刚|视野|颜色|上镜|好看|这趟|这车|天亮|马上要|实况|合影|在这|这里|进度|一地|看不|来不及|得像|有点|特别|差点|压根|看清|还在|一下|挺|忘了|老有|就差|几乎|都没|还剩|只剩|上回|身边|这边|完|需要用|[了着呢啊呀啦嘛的用]$");

    // When both interpretations of the full message and core already agree,
    // aspect markers distinguish e.g. “大家已经到齐了” from “给大家”.
    private static final Pattern ACTORS = Pattern.compile(
            "^(?:队友们?|对方|朋友们?|我们|咱们|同伴|他|她|大家|这边|旁边|附近)(?=都|又|被|已经|总算|还|的|上次|在|一直|快|刚|太|好像|好久|老是|全|忙|正|还在|跑|躲|身上|自己|上回)");
    private static final Pattern OPERAND = Pattern.compile(
            "换|剩下|归|附带|先|希望|故意|给|有权|需要|我得|已经可以|叫|请|要你|想你|等|才会|才行|就会|能否|还可以|帮|替|让|忘了|任务|取决|每人|限于|各自|都要|一起");
    private static final Pattern RESULT = Pattern.compile("(?<=.{2})得(?=我|很|太|有点|像|都|头|眼|一|厉害|不|难|快|慢|就|满|天)");
    private static boolean background(String s, SemanticModel.Network model) {
        if (!DESCRIPTIVE.matcher(s).find() && !NARRATIVE.matcher(s).find() || OPERAND.matcher(s).find()
                || POSSIBLE_ORDER.matcher(s).find()
                || SPEECH.matcher(s).find() || ANOTHER_TASK.matcher(s).find() || VERB.matcher(s).find()) return false;
        String neutral = RESULT.matcher(ACTORS.matcher(s).replaceFirst("我")).replaceAll("");
        if (ARGUMENT.matcher(neutral).find() || CONDITIONAL.matcher(neutral).find()) return false;
        SemanticModel.Prediction prediction = model.predict(s);
        return prediction != null && prediction.accepts(.975f) && prediction.unknown <= 1;
    }

    // Discourse not covered by the small base lexicon. An aside cannot contain
    // a second imperative, an argument, reported speech, a veto or a condition.
    // Even this independent clause head is insufficient: the intent head must
    // agree on BOTH the complete text and the untouched action span.
    private static final Pattern SHIFT = Pattern.compile(
            "如果|假如|要是|除非|假设|前提|条件|视情况|一旦|到时|这时|时候|之前|之后|以后|以前|明天|下次|过会|稍后|等会|等下|待会|晚点|延迟|缓一缓|等等|等我|先别|等到|没准备好|还没|先不|就要|才|否则|再说|先确认|随时|撤|取消|取消掉|不许|禁止|别|莫|勿|作废|不能|不必|未必|不用|不行|并不|不要|算了|后悔|从未|不想|不做|不是|改主意|没让|没要|开玩笑"
            + "|[你您他她谁]|玩家|队友|朋友|对方|其他人|别人|大家|大伙|附近的人|所有人|全服|另|我们|咱们|双方|对面|这人|目标|对象|同伴|这个人|全部|一起|同时|还有|另外|并且|接着|然后|还要|顺便|顺带|或者|还是|换个|最好|只要|只限|只在|仅|每|至少|最多|实际|指定|必须|保证|要求|确认|只需|限制|顺序|例外|一样的"
            + "|[二两三四五六七八九十百千万零]|一个人|一份|一组|一格|一块|一件|一次|一半|一套|小时|分钟|秒|个点|等级|点数|一整|一下子|距离|坐标|目的地|位置|半径|范围|落点|圆心|中心|这儿|这里|那里|那儿|那边|附近|脚下|原地|背包|手持|手里|手上|主手|副手|拿|握|正举|穿着|装备着|武器|持有|这把|这件|那把|那件|这双|那双|锄头|护腿|帽子|靴子|头盔|弓|弩|剑|斧|镐|铲|胸甲|附魔|三叉戟|钓鱼竿|盾牌|鞘翅"
            + "|帮我|请|给我|替我|帮忙|麻烦先|快点|快去|赶快|立即|立刻|先|想让|需要|得让|我希望|执行|操作|规划|验证|检查|随后|复述|算算|命令|指令|研究|咨询|讨论|提议|想想|想过|设想|假想|假装|想象|挺怪|奇怪|奇葩|知道|不知道|打比方|比如|譬如|方才|玩笑|开玩|模仿|我说|解释|学会|问|意思|能否|是不是|行吗|可不可以"
            + "|传送(?!门)|击杀|杀死|杀了|强杀|杀掉|干掉|处决|召唤|落雷|引雷|劈|关掉|开启|关闭|打开|取消|解除|清除|清空|清掉|去掉|去除|移除|清理|启用|禁用|保留|恢复|锁定|固定|解锁|冻结|循环|切换|改为|设为|改成|设成|调成|设到|设在|切到|换成|拉到|重置|生成|重生点|出生点|扣除|扣掉|减掉|加上|提升|发放|奖励|附上|持续|维持|操作|/|^再|再$|完$|时$|后$|前$|就$");
    private static final Pattern NARRATOR = Pattern.compile(
            "^(?:我|本人|俺)(?:自己|这边|刚|已经|现在|当时|还在|马上要|正|快|终于|打算|准备|得赶紧|想去|想试|想看|想用|要去|要在|来|急着|懒得|还得|想把|正在|要自己|准备自己)"
            + "|^(?:为了|方便我|准备去|打算去|正在|急着|想去|想看|想试|想用|打算|准备|试试|实在|刚刚|外头|外面|好让我|这样我|这次我|今天我|现在我)"
            + "|(?:太|很|又|有点|真|急需|只剩|很难|不够|不太|用完了|差点|坏了|炸了|碎了|快坏了|来不及|不方便|全是|太慢|太快|试用|备用|急用|不清|不着|不见|不动|不到)"
            + "|(?:结束|完毕|好了|刚到|到家|开张|刚开|用完|收工|不够|太长|太远|难走|测完了|没了|准备好了|完成了|拍完了|开拍了|试用的|用的)$");
    private static final Pattern IMPERATIVE = Pattern.compile(
            "^(?:来|找|做|建|造|试着|刷|测|挖|拉|拿|改|切|放|走|扔|去|要|给|把|送|造|弄|弄个|换|学|加|减|杀|砍|让|补|清|收|领|拍|开|画|拆|带|留|再|还|用|替|试下|查|看下|拿点|装|买|先|打(?!算)|拿下|教|劈|拉|选|给|把)");

    // Short, slot-free observations only. The caller separately checks that
    // full sentence and isolated action agree before using the remaining text.
    private static final Pattern OBSERVATION = Pattern.compile(
            "^(?:我(?:人|本人)?(?:刚刚?|还|现在|正在|正|已经|在|有点|太|又|打算|准备)|这边|眼前|这儿|目前|最近|这里)"
            + "|(?:光线|视野|路上|周围|外面|环境|场地|山里|天色).*(?:太|好|有点|挺|很|真|特别)"
            + "|(?:到了|多了|慢了|太暗了|太亮了|坏了|看不清了|用尽了|用光了|刚回来)$");

    static boolean observation(String s, SemanticModel.Network frame, IntentModel fast) {
        if (s.length() < 4 || !CLAUSE.matcher(s).matches() || !OBSERVATION.matcher(s).find()
                || SHIFT.matcher(s).find() || SPEECH.matcher(s).find() || CONDITIONAL.matcher(s).find()
                || OPERAND.matcher(s).find() || IMPERATIVE.matcher(s).find() || ANOTHER_TASK.matcher(s).find()
                || ARGUMENT.matcher(s).find() || VERB.matcher(s).find() || POSSIBLE_ORDER.matcher(s).find()) return false;
        Utterance u = Utterance.scan(s, fast.lexicon);
        if (u == null || u.ambiguous || u.player != null || u.position != null
                || !u.subjects.isEmpty() || !u.amounts.isEmpty()) return false;
        SemanticModel.Prediction p = frame.predict(s);
        return p != null && p.unknown == 0 && p.accepts(.985f);
    }

    static boolean conversation(String s, SemanticModel.Network frame) {
        if (s.length() < 3 || !CLAUSE.matcher(s).matches() || SHIFT.matcher(s).find()
                || IMPERATIVE.matcher(s).find() || !NARRATOR.matcher(s).find()
                || SPEECH.matcher(s).find() || REJECT.matcher(s).find()
                || CONDITIONAL.matcher(s).find() || VERB.matcher(s).find()) return false;
        SemanticModel.Prediction p = frame.predict(s);
        return p != null && p.accepts(.955f) && p.unknown <= Math.max(1, s.length() / 4);
    }

    // Compact completed-event clauses (“矿车被他抢走了”) often contain a
    // pronoun. They are eligible only with a named, independently grounded
    // action. Don't let a pronoun authorize an implicit self-target.
    private static final Pattern EVENT = Pattern.compile(
            "(?:.{2,}(?:过了|掉了|没了|起来了|完了|完啦|齐了|好啦|好了|够了|满了|光了|见底了|坏了|空了|累了|开张了|完工了|停工了|撑不住了|快死了)"
            + "|(?:我刚刚?|刚刚?|我已经|已经|终于|我把|他把|她把|我被|他被|她被|他又|她又|我们刚).{2,}了"
            + "|(?:他|她|我|这边|对面|外面|地下|天上|地上|前边).{1,}(?:着呢|了|太快|太慢|太远|太暗|太难|不动|不着|不够)"
            + "|.{1,12}(?:被[他她我]|让[他她我]|都被|全被|又被|又把|又掉|刚才|刚刚|已经|终于).{1,8}[了啦]"
            + "|.{2,10}(?:太|特别|有点|真|好|可真|都快|快要|挺|实在|有些)(?:费劲|累|麻烦|慢|快|难|远|深|高|热|暗|亮|冷|急|多|少|低|挤|危险|大|小|窄|吵|黑)(?:了|啊|呀|呢)?"
            + "|.{2,8}(?:快没了|快用完了|都没了|打光了|真不错|见底了|耐久见底了|用光了|炸没了|坏掉了|碎了|坏了|丢了|破了|不见了|挺好的|刚刚好|全齐了|刚做完|还不错)"
            + "|(?:准备|我想|想要|我准备|我急着|我亲自|我还得|想)(?:去|把|自己|试试|试下|多|看|亲自|再去|赶紧).{2,12})");
    private static final Pattern FOREIGN = Pattern.compile(
            "你|您|全服|队友|玩家|朋友|都给|所有人|全体|其他|还要|别人|大家|我们|对面|双方|对象|主人|同伴|使用者|给|帮|替|麻烦|请|让他去|让她去|让我去|叫|原地|坐标|附近|位置|范围|方向|目标|目的地|数量|距离|时间|地点|装备|手上|拿|手持|主手|副手"
            + "|如果|只|限定|才|同时|等|再说|以[后前]|之前|随后|再来|完成后|改|换|开关|开着|开了|关着|关了|重来|先|来得及|赶快|立即|马上|确认|另外|注意|顺便|命令|随便|这句|这条|天后|这一句|请求|操作|按错|改变|错误|后悔|误|执行|剧情|反悔|算了|发错|取消|撤|别|不许|没让|没有|不要|不[是用能想必需做]|仅|举例|示范|好像|口头|台词|玩笑|逗|打趣|记住|怎么|建议|听|字|指令|说|念|随口|怀疑|消息|聊天|举报|声称|可能|想象|投票|猜|希望|假|打错|写|学|这样|办法|奇怪|认为|觉得|研究|问|真要"
            + "|[零一二两三四五六七八九十百千万]|每|个点|等级|药效|药水|生命值|经验|雷电|落点|劈|击杀|弄死|打死|杀了|召唤|清空|开[启关]|禁用|解除|传送|送到|传到|关闭|条件|需要|立刻|拿着|想让|想要你|清除|持续|效果|恢复|延长|减去|增加|附魔|手中|手里|穿着|想做|想知道|我自己来|复述|仅仅|至少|最多|限制|世界规则|开玩笑");
    private static final Pattern PRONOUN = Pattern.compile("[他她]");
    private static final Pattern ITEM = Pattern.compile("弓|弩|剑|刀|斧|护腿|鞋|靴|铲|镐|锄|盔|甲|铠|盾|钓竿|竿|裤|装备|翅|武器|书|火把|工具|这把|这件|握|拿|手|帽");

    static boolean event(String aside, String order, SemanticModel.Network frame, IntentModel fast) {
        if (aside.length() < 4 || !CLAUSE.matcher(aside).matches() || !EVENT.matcher(aside).matches()
                || FOREIGN.matcher(aside).find() || CONDITIONAL.matcher(aside).find()
                || SPEECH.matcher(aside).find() || REJECT.matcher(aside).find()) return false;
        if (VERB.matcher(aside).find() && !aside.contains("完") && !aside.contains("累")) return false;
        Utterance core = Utterance.scan(order, fast.lexicon);
        if (core == null || core.ambiguous || core.player == null && PRONOUN.matcher(aside).find()) return false;
        if (core.subject != null && core.subject.enchant != null && ITEM.matcher(aside).find()) return false;
        SemanticModel.Prediction p = frame.predict(aside);
        return p != null && p.accepts(.91f) && p.unknown <= 1;
    }

    // Completed travel or the speaker's own activity. A high aside score
    // by itself is NOT permission to drop a clause: neither new destinations
    // nor grants for party members fit this closed set of constructions.
    private static final String PARTNER = "(?:同伴|队友|朋友|大伙|队里的人|伙伴)";
    private static final String ACTIVITY =
            "(?:(?:下界|地底|下洞|下井|进洞|出门|上山|出海|出去|回家|回去|下地)?"
            + "(?:采矿|挖矿|挖煤|钓鱼|探险|赶路|拍照|跑图|砍树|收菜|跑商|采集|采药|种田|打怪|刷怪|开荒)"
            + "|(?:整理|修理|修补|检查|收拾|清点|准备)(?:物资|材料|盔甲|装备|工具|仓库|轨道|箱子|行李)"
            + "|(?:跟|同|和|去找|去接)" + PARTNER + "(?:汇合|会合|碰头|集合|见面|一起赶路)"
            + "|(?:帮|给|替)" + PARTNER + "(?:带路|指路|引路|领路))";
    private static final Pattern PERSONAL = Pattern.compile(
            "(?:(?:接下来|今天|马上)?我(?:现在|这边|马上|正好|接下来|正)?"
            + "(?:需要|正在|得赶紧|急着|正想|来|得|还得|正要|计划|打算|准备|要|想|是想|是为了|在|快要)"
            + "(?:自己|亲自|自行)?(?:去|先去|再去|过去|出门去)?" + ACTIVITY
            + "|(?:现在)?我(?:人|现在|本人)?(?:刚|已经|正好|还|正|就|刚刚|仍然|目前)?(?:在|站在|到|到了|走到|跑到)"
            + "(?:主城|城|家|营地|湖|海|村庄|村子|峡谷|平原|山|据点|房子|河|悬崖|矿洞|树林|传送门|下界|末地|岛|小岛|森林|城堡|地狱门)"
            + "(?:大门口|门口|的岛上|中央|里头|里边|附近|上面|下面|里面|外面|顶上|边上|脚下|入口|出口|旁边|边|底|口|下|上|里|外)?(?:了|呢|啦)?"
            + "|(?:挖矿|采矿|造船|钓鱼|刷怪|养殖|刷马|种地|跑图|拍照|修路|装修|造房|盖房|盖房子|酿药|炼药|赶路|打怪)用的?)");

    // A declared personal purpose has no addressee, parameters or second
    // operation. Never infer these roles from a frame network score alone.
    private static final String LEISURE = "(?:练(?:弓|级|手|习|箭|技术|跑酷|射箭)|刷经验|打比赛|过关|出发|休息|看风景|开宝箱|录像|截(?:一?[张个次幅])?(?:屏|图)|留念"
            + "|拍(?:一?[张个点段组])?(?:照|照片|视频|短片|片|视频素材|素材|夜景|日出|日落|风景|合照)|录(?:个|段|制)?(?:像|视频|素材|教程|短片|屏)"
            + "|看(?:一?下|看)?(?:地形|地貌|风景|夜景|日出|日落|效果|周围|天气|情况|光影|海面|天空)|体验(?:下|一下)?(?:战斗|跑酷|飞行|光影)"
            + "|试(?:一?下|试)?(?:装备|武器|伤害|效果|手感|光影)|(?:造|搭|做|修|建|盖|铺|种|挖|砍|打|推|测|检查|探索|下|跑|捡|找|去|看|爬|挑战)(?:船|塔|路|台子|房子|铁轨|桥|矿道|矿洞|药水|木头|隧道|矿|树|铁|木材|麦子|小麦|菜|花|鱼|沙子|房|地形|拱门|数据|效果|地狱|山|酷|地图|比赛|怪|箱子|资源|东西|材料|食物|村庄|迷宫|副本|末地|下界|城堡|伐木场|队友))";
    private static final Pattern PURPOSE = Pattern.compile(
            "(?:(?:我|本人|俺)(?:自己|现在|这边|马上|今天|一会儿|待会儿|接下来|回头|接着)?"
            + "(?:打算|计划|想|是想|准备|就想|正准备|正要|要|还要|需要|得|打算自己|要自己|正想|还得|想去|得赶紧|正在|在)"
            + "|(?:准备|打算|为了|方便|正准备|想|我来|急着))"
            + "(?:自己|亲自|自行)?(?:先去|去|进山|出门去|再去|到时候去|拿来|用来)?(?:" + ACTIVITY + "|" + LEISURE + ")(?:用的?|了|呢|啦|啊|来着)?");
    private static final Pattern SITUATION = Pattern.compile(
            "^(?:我|俺|刚刚|今天|最近|昨天|这回|这一|这次|这边|眼前|地里|家里|这里|路上|刚从|刚被|实在|好不容易|终于|总算|因为|为了|想去|想看|想用|打算|准备)"
            + "|(?:已经|刚好|终于|目前|老是|这边|根本|快要|不够|没了|坏了|都快|只剩|太难|太远|太吵|太冷|太暗|看不|看得|看清|实在|没法|没有|不见|不清|差点|一直|有点|有些|还是得|缺了|坏掉|掉进|炸了|快没)"
            + "|(?:啦|了|不方便|太难|太慢|不够|太热|太远|太近|太费劲|太麻烦|太大|好看|太深|好难|不见|不清|用的|急用|比较好|有点烦)$");
    private static final Pattern SECONDARY = Pattern.compile(
            "(?:[你您他她谁]|这句|那句|错|意见|模仿|考虑|反话|想法|预览|台词|犹豫|刚才|来源|自己来|自己做|正在做|确认|演习|例句|猜|玩笑|口误|朗读|撤|解释|参考|咨询|文字|称呼)"
            + "|(?:[只仅每等才]|另|明天|同时|已经做|计时|需要|假|计划|决定|期待|将要|打算自己|准备好|商量|确定|前提|最后|我要给|有了才|信号|准备好|没准备|我会|我来|我负责|这一步|一下再|一旦)"
            + "|(?:请|让|求|安排|设置|更改|锁住|弄|改|建立|建造|放下|发我|召|给|送|施加|传送|额外|移动|动作|地点|当前的|为准|保留|切换|转换|清空|减掉|扣除|出发点|必须|背包|加上|放在|换掉|目标|禁止|代替|位置|范围|这身|改到|这里的|限制|限定)");

    static boolean picture(String s, String command, SemanticModel.Network frame, IntentModel fast) {
        if (s.length() < 4 || !CLAUSE.matcher(s).matches() || !SITUATION.matcher(s).find()
                || SECONDARY.matcher(s).find() || ARGUMENT.matcher(s).find() || CONDITIONAL.matcher(s).find()
                || SPEECH.matcher(s).find() || REJECT.matcher(s).find() || ANOTHER_TASK.matcher(s).find()
                || VERB.matcher(s).find() || ITEM.matcher(s).find()) return false;
        Utterance core = Utterance.scan(command, fast.lexicon);
        if (core == null || core.ambiguous || core.heldItem != null) return false;
        SemanticModel.Prediction p = frame.predict(s);
        return p != null && p.accepts(.98f) && p.unknown <= 1;
    }

    static boolean personal(String aside, SemanticModel.Network frame) {
        if (aside.length() > 24 || !PERSONAL.matcher(aside).matches() && !PURPOSE.matcher(aside).matches()) return false;
        SemanticModel.Prediction p = frame.predict(aside);
        return p != null && p.accepts(.90f) && p.unknown <= 1;
    }

    private SpokenScope() {}

    static boolean potentialAside(String s, SemanticModel.Network model) {
        if (s.length() < 5 || !CLAUSE.matcher(s).matches() || REJECT.matcher(s).find()) return false;
        if (background(s, model)) return true;
        if (!DESCRIPTION.matcher(s).find()) return false;
        String context = INCIDENTAL.matcher(s).replaceAll("");
        // Nouns such as 传送门 and aspect-marked clauses such as 找了... are
        // not by themselves commands. Never remove player names, amounts or conditions.
        context = context.replaceFirst("^(?:传送门|上回|上周|上个月|找了|挖了|盖了|砍了|种了|打了|买了|搭了|杀了|开荒|开服|开局|走了|跑了|开船|拿着)", "刚");
        if (POSSIBLE_ORDER.matcher(context).find() || VERB.matcher(context).find()) return false;
        if (CONDITIONAL.matcher(context).find() || SPEECH.matcher(context).find()
                || ANOTHER_TASK.matcher(context).find() || ARGUMENT.matcher(context).find()) return false;
        SemanticModel.Prediction p = model.predict(s);
        return p != null && p.accepts(.72f) && p.unknown <= Math.max(1, s.length() / 3);
    }

    static boolean isAside(String s, SemanticModel.Network model) {
        if (!CLAUSE.matcher(s).matches() || CONDITIONAL.matcher(s).find() || REJECT.matcher(s).find()
                || SPEECH.matcher(s).find() || ARGUMENT.matcher(s).find() || ANOTHER_TASK.matcher(s).find()) return false;
        if (VERB.matcher(s).find() && !s.endsWith("用") && !s.startsWith("用来")) return false;
        boolean narrative = NARRATIVE.matcher(s).find();
        if (!narrative && (s.length() < 5 || !DESCRIPTIVE.matcher(s).find())) return false;
        SemanticModel.Prediction p = model.predict(s);
        return p != null && p.accepts(narrative ? .84f : .965f) && p.unknown <= Math.max(1, s.length() / 3);
    }
}

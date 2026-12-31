package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Second opinion on the outside of an instruction. The specialist sees a
 * single delimiter in place of the action (no verb, value, name or unit).
 * Require a present commitment, a finished prerequisite, or work belonging
 * to the speaker. The ML result cannot override a failed scope/argument check.
 */
final class FrameConsent {
    private FrameConsent(){}
    private static final Pattern BREAK=Pattern.compile("[,。:;!、…]+");
    private static final Pattern SYMBOLS=Pattern.compile("[\\p{IsHan}，|]+");
    private static final Pattern CONDITION=Pattern.compile(
            "^(?:等(?:到|待|着|我|人|他|你|大家|队友)|上次|待到|直到|如果|过会|一会|等(?!级|完|够|过|的就是))|等我说|收到.+(?:短信|消息|通知|要求|请求|台词)|然后|短信|接下来带|我看着的|空着手|发错|如果|帮人|顺便"
            + "|等会再|下回再|回头再|等一下再|等我再|等我先|未完成|还没|要是|假设|一旦|如果|倘若|万一|前提|满足了|满足再|才可以|才行|就不|有空再|通过后|为条件|条件是|除非|以后再|到时候"
            + "|(?:时|时候|之后|过后|期间|之时|瞬间|那一刻|之前|才|一会儿再|稍后|还要|就会|再说|以后|马上再)(?:再|就|才|才能|给我|还|能|让你|可以|来|你就|你|请|行|吧|呢|啦|了){0,2}$");
    private static final Pattern OTHER=Pattern.compile(
            "谁|吗|是不是|挑一个|还是说|地点|周围的|附近的|差不多|合适|不远|位置|坐标|目标|参数|半径|同样|相同|一样多|范围|几份|同等|那一格|哪位|几个|另一个|所有人|玩家|某人|还是我|也给|改给"
            + "|[两三四五六七八九十百千万零〇]|一(?:套|格|刻|秒|个小时|分钟|天|组|只|个也|个都|条也|叠|级|点经验|堆)"
            + "|^怎么|请问|问问|听说|别人说|他说|她说|他让|她让|上次我|据说|以前我|那时|传闻|过去我|我曾|我打算试|我正测试|我在测试|我正在测试|想学|刚学会|我已经学会|我好奇|我想看|我在学|我想了解|我想问|能否|可否|能不能|可以不|先不做|再决定|我那句"
            + "|(?:还|同时|然后|再麻烦|替我|帮我|另外|记得|顺便|接下来|也|你要|你来|你去|先去)(?:要|请|再|给我|你|帮我|替我|还|记得|同时|得|去|先|来){0,3}(?:给|放|去|找|查|看|建|盖|搭|造|铺|挖|砍|钓|养|做个|做一|做农|带|搬|拆|点|清|修|挂|加|收|种|杀|移|调|用|换|扣|出来|分|传|领|再做|刷|生成|召唤|设)");
    private static final Pattern DROP=Pattern.compile(
            "作废|别做|别管了|不算|别动手|不生效|不执行|别执行|别办|不用了|暂停|取消|撤回|收回|放弃|先停|不必了|撤销|交还|不用管了|失效|无效|忽略|算了|我来执行|我亲自办|我自己执行|我自己办"
            + "|^(?:这条|这事|这件事|这个|这句话|这句|都|全|就|那|还是|留给|交给|由|让|等)?我(?:自己|来|自己来|亲自|来负责|亲自来|会自己|自己会|等会儿|来亲自){1,3}(?:处理|办|弄|来|动手|解决|搞定|做|操作|承担|负责|动|执行|说了算)?(?:一下|吧|了|就好|就行|就可以|呢|即可)?$");
    private static final Pattern COMMIT=Pattern.compile(
            "(?:按|照|直接|动手|马上|现在|当场|当下|即刻|立刻|立即|这就|来真的|赶紧|请|请你|你|需要|想让你|尽管|真的|认真|开始|实际|正式|才是|真|就是要|你就|赶快|当即|立马|务必|要|快|继续|打算|就|优先|决定|给我|全权)"
            + "(?:给我|对我|去|你|照|按|来|动手|马上|先|实际|正式|就|直接|这就|现在|赶紧|当场|尽快|帮我|真|真正|亲自|在游戏里|替我|依据|原话|照着|这句|这条|它|这个|意思|要求|上面|听到的|原样|说的|这样|这么|这个意思|我说的){0,4}"
            + "(?:动手|照办|执行|办|做|操作|处理|实操|干|动真格|照做|生效|行动|开始|来真的|开工|弄好|落实|应用|出手|下手|搞定|来吧|动起来|开干|按这个来|照这个来)"
            + "|照办|照做|办正事|开始办|就靠你|办事吧|真做|真实操作|真执行|现在就做|马上动手|听我的|我让你|我要求你|要你|交给你|实打实的要求|真要|你来办|你来做|动真格|来真的|是指令|是命令|正式请求|要求是|说的是现在|就按|就照|算数|作数|仍有效|还有效");
    private static final Pattern DONE=Pattern.compile(
            "(?:我|已经|刚刚|刚才|刚|全都|早就|都|才|终于|提醒|时间|信号|暗号|口令|准备|倒计时|现在|约定的|闹钟|正好|完成|刚好|总算|早已)"
            + "[\\p{IsHan}]{0,11}(?:完|弄好|办妥|好了|就位|明白|搞定|准备好|回来|回到|办完|干完|到了|到齐|完毕|到点|截止|归零|过去|齐了|到期|完成|到场|弄明白|结束|抵达|响|过了|清楚|上来|上线|进来|回归|喊|齐备|发过|备好|停了|过来|到位|下来|落地|来齐|发了|喊了|到时间|搞清|过关|赶到)"
            + "(?:好的|好|了|啦|哈|吧|啊|的|刚|就|你|这就|做吧|开始吧|你先|马上|真|直接|来|你来|动手|现在|立刻|赶紧|现在就|办吧|来吧|这会儿|立即|先|快|快点|做|办|当场|过|呢|是|动手吧|执行|正好|即刻){0,5}$");
    private static final Pattern OWN=Pattern.compile(
            "我(?:在|正|现在在|刚|现在|正在|需要自己|轮到|自己|自己来|来|去|来负责|还在|这就|还得|顺手|负责|亲自|继续|今天|会|忙着|那边|独自|这边|这头|留下来|随后|自己会|打算|准备|得|一个人|正好|能|可以|要|跟着|想|决定){0,4}"
            + "(?:盖|搬|备|挖|清点|负责|研究|检查|盯|跑|装|核对|守|收集|处理|照看|选|砍|收拾|搭|铺|带|打|算|找|看着|钓|修|点亮|做|开荒|决定|判断|确认|救|数|巡|走|整理|弄|观察|想办法|试|画|练|探|照顾|带路|换|记|录|统计|建|烤|钻|分|查|收|采|进|标记|量|测|喂|种|对比|放|拿|扫|坐|管|配|拉|爬|安排|扛|考虑|写|翻|读|挑|知道|保管|忙|回来|歇)"
            + "|(?:由我|我自己|我一个人|归我|交给我|我可以|我负责|我亲手|我亲自|我这头|我这边|轮到我)(?:来|会|负责|自己|先|去|处理|管|办|做|弄|要|判断|选|拿|干|干完|检查|研究|想|决定|考虑|搞定)");
    private static final Pattern DISSOCIATE=Pattern.compile(
            "(?:不要|别|没有|不必|没在|没有在|没让|不需要|不用|不用再|没打算|并非|不是|无需|不只是|不光|不在|不耽误|不影响|没|不算|别只|别光|不是在|不要光|不要只|不让|不是要|不打算|我不想|不想|不准备|不必再|不再|没必要)(?:只|仅|光|你|在|要|来|再|去|让|给我|给|请|着|等|先|真|去做|对着|说|听|继续|刻意|特意|单纯|真的|为了|试试|当|把|做|当作|当成|请你|拿|用|跟|想|需要|给我来){0,4}"
            + "(?:等|等待|迟疑|拖|犹豫|搁|延期|推后|推迟|耽误|考虑|打听|咨询|问|聊天|建议|解释|回答|重复|回复|复述|转述|读|照读|念|照念|跟读|复读|模拟|玩笑|演戏|试音|试麦|测试|讨论|商量|请教|排练|举例|打比方|开玩笑|写|说着玩|演示|示范|翻译|转写|录音|放着|指令|改写|语法|语气|练习|讲|配音|试验|教|教程|确认|记下|假装|告知|展示|分析|看看|验证|学|追问|想象|假设|猜|闲聊|口述|命令|怎么|台词|倒计时)");
    private static final Pattern URGING=Pattern.compile("(?:现在|这会儿|当场|马上|立刻|立即|快|直接|现在就|立马|赶快|快点|赶紧|当下|这就|你先|你来|开始|尽快|你|接着|先|请|只管|正式|动手|真|吧|好|就|好的|知道了|谢谢|麻烦你|帮个忙|嗯|听好|是的|好吧|来|对|动手吧){1,5}");
    private static final Pattern NOTE=Pattern.compile(
            "(?:这回|这次|我|我来|听|听我|听好|你听|用|我在|请|跟你|现在|下面|这|发出|就|先|刚才|刚刚|你|语音|正式|通过|你要|只|这样|我说|从|换|给你|来|按|口头|这条|就是|上面|那|刚|给|说个|一个|说句|只用){0,4}"
            + "(?:要求|开口|喊|说|说话|这句|发言|语音键|说的|命令|事情|这话|告诉你|请求|语音|指令|想法|决定|话|委托|正事|说明|例子|实际要求|重点|这个事|这条|动手|操作|开麦|说一句|讲|消息|这段话|我说的|口头说|喊话|请你|你来|你|一句|对你说|要|这个|正式){1,3}(?:就好|吧|的|了|啦|是|好|你|先|你先|直接|给你|呀|马上|就|现在|啊|听|就是|的是){0,3}");
    // Discourse supports an already authorized action. None of the
    // attribution/transition clauses below is sufficient on its own.
    private static final Pattern ADDRESS=Pattern.compile(
            "(?:我|这|这回|这次|本次|这是|这个|这句话|这条|那句|就|上一句|刚才|我刚才|上一段|上一条|那|本来|刚才的|我说的|我发的|其实|才|就|还|是|请|只是|已经|现在|要|先|正好|这边|那边|就这|还是){0,5}"
            + "(?:听懂|听见|听到|喊的|说|提到|说到|聊到|讲到|要求|指令|原话|语音|对话|对着|对你|按|用|叫|问|确认|那是|例句|是|跟你|说给你|借用|引用|转发|转来|传话|用的|说个|发的|刚才是|就那句|前面|之前)"
            + "(?:你|听|的|了|给|我|麦|麦克风|用|开|过|话|例句|命令|正式指令|没|这|一句|下的|一句话|个|这段|句|这个|一下|中文|口头|正式|说|语音|语音键|语言|一个|那|做|玩笑|打趣|开玩笑|演的|试音|练习|试话筒|测试|话筒|是|到|这儿|这里|给你|意思|大概|说法|啊|吧|了|呢|啦|哈|直接|现在|的意思|这样){0,7}");
    private static final Pattern AGREEMENT=Pattern.compile(
            "(?:我|我的|这次|这回|这|我这次|我说的|这个|这条|刚才的|是|就是|还|确实|当前|现在|事情|这件|这句话|要求|这事|正式|命令|请求|句|指令|原话|话|正事|这话|那么|这就|已经|来|直接|按|你|你来|拜托|先|听|给我|就|一直|仍然|还|最后|已经|情况|条件|那就){0,5}"
            + "(?:算数|有效|照常|没变|没改|仍旧|依旧|作数|认了|我认|没撤|办正事|靠你|交给你|拜托你|由你|你负责|负责任|你来|办|做|执行|实现|真心的|正事|说真的|真格的|实操|认真|是真想|我要你|直说|就按这个来|改到现在|提到现在|继续有效|仍然成立|按分工你来|往前提|就现在|就是现在|动手)"
            + "(?:的|就行|就好|是|给我|你|来|吧|做|一下|了|这一条|就可以|就够|啦|现在|直接|呗|行|好了|就|啊|哈|即可|呢){0,3}");
    private static final Pattern DONE_ACTIVITY=Pattern.compile(
            "(?:刚|之前|刚才|我|我们|这边|现在|才|上一个|刚刚|已经|早就|都|刚好|一早|才刚|那边|正好|已|早){1,5}"
            + "(?:把|打|干|建|走|带|买|盖|飞|翻|铺|放|拿|封|复活|架|过|搭|进|挖|做|砍|登|领|跨|绕|烧|送|清|关|合|走|采|上|升|站|吃|巡|跑|到|回|出|修|搬|看|确认|收|准备|种|下|说清|核对|学完|读完|钓|处理|抵达|就位|碰|拍|倒|弄|选|排|等完|结束)"
            + "[\\p{IsHan}]{0,9}(?:了|就位|到齐|完毕|准备好|回来|到位|搞定|复活|弄好|上线)"
            + "(?:啊|啦|好|你|这就|直接|来吧|你来|先|现在|马上|这会儿|我|这边|就|赶紧|立刻|立即|当场|快|开始|可以|做|开始吧|赶快|接着|立即|先|正好|执行|动手|弄|照做|办|做吧|吧){0,5}");
    private static final Pattern SOLO=Pattern.compile(
            "(?:我|我们|本人|这边|我这边|他们|队友|大家|那边|这边我|你们)"
            + "(?:在|刚|还|才|正在|还在|现|现在|已经|刚刚|都|忙|暂时|正|就|一直|自己){1,4}"
            + "[\\p{IsHan}]{0,6}(?:旁边|边上|家里|野外|现场|身旁|附近|营地|这里|这儿|路口|村里|下面|上边|底下|洞里|地里|田里|工坊|基地|山上|岸边|路上|桥上|河边|身边|旁边|城里|水里|矿洞|工地|地上|村口|门口|矿道|家门口|准备|等着|等你|赶路|跑图)(?:呢|啊|哦|啦|了|着|的|快点|直接|马上|先|你){0,3}"
            + "|[^你]{0,10}(?:我来|我自己|由我|归我|我会自己|我亲自|我这边自己|我负责|我去)(?:来|去|负责|做|看|确认|检查|处理|判断|对比|比较|管|看看|量|试|干|研究|核对|想|选|拿主意|处理|完成|决定|做主|帮忙|盯|解决|收拾)(?:一下|完|着|吧|就好|啦|了|就行|现在){0,3}");
    private static final Pattern OTHER_TOPIC=Pattern.compile(
            "(?:别的|其它|其他|剩下的|除此之外|那边|别的事|另外的|那件事|其他的|其它的)(?:事情|事|的事|工作|活|的|你|都|就|先){0,3}"
            + "(?:回头说|以后说|另说|不用管|不管|先放放|不用做|不用忙|不用了|不用|不管了|都不做|放一边|不用你管|不用理|我来|我自己来|回头再说)(?:了|吧|哦|哈)?"
            + "|(?:这次|你|我|这回|其他|先|就|那边|我这边|这些|那就|你这边){0,3}(?:不用|不必|无需|不需要|没必要|别管|别|不影响|不耽误)(?:你|再|跟|帮|管|去|这边|忙|换|改|参与|停|等|干涉|过来|管我|管那边|帮我|这个|说法|措辞|关心|介入|过问){1,4}(?:了|吧|哦|哈)?");
    private static final Pattern TRACE=Pattern.compile(
            "(?:^|我|刚才|原话|之前|这|那|上)(?:条|句|个|次|一|事|一次|段话|的|我|是|说|说的|刚才|当时|那个|以前|是我|决定|那|这){0,6}"
            + "(?:改口|不是我的意思|口误|不对|错了|开玩笑|玩笑|说着玩|听错|打错|说错|说快|说反|演戏|别当真|结束了|说过了|练习|试麦|试音|在演|举例|说说而已|没说清楚|说着玩的|不作数)"
            + "(?:啊|的|的了|了|不算|呀|先|呢|吧|那句|结束|作废|不是这句|实话|哦|哈){0,3}");
    private static final int URGE=1, PERFORM=2, READY=4, BUSY=8, REFUSED_ALTERNATIVE=16, MENTION=32;
    private static int clause(String s) {
        if(s.length()==0)return 0;
        if(s.length()>28 || CONDITION.matcher(s).find() || DROP.matcher(s).find()
                || has(s,"我来做","我来办","我自己动手","我做就行","谁来","不用执行","不用动手","不用办","不用操作","不需要执行","不必执行","不要执行","暂时","我还没","试试能否","我能自己","我问你","你问我"))return -1;
        if(OTHER_TOPIC.matcher(s).matches())return REFUSED_ALTERNATIVE;
        if(OTHER.matcher(s).find())return -1;
        if(URGING.matcher(s).matches())return URGE;
        if(AGREEMENT.matcher(s).matches())return PERFORM;
        if(TRACE.matcher(s).matches())return MENTION;
        if(!has(s,"不要","先别","不是","想要","试试","看到","发言","想看","想问","怎么","哪","自己来","有空","下次","测试","准备等","打算","只是","不行","不能","想知道","没来","别急","没法")
                && DONE_ACTIVITY.matcher(s).matches())return READY;
        if(SOLO.matcher(s).matches() && !has(s,"打算","等到","让你","还要你","给我","替我","请你"))return BUSY;
        if(ADDRESS.matcher(s).matches())return MENTION;
        boolean denied=DISSOCIATE.matcher(s).find();
        if(!denied && has(s,"不","没","别","怎么","何时","为什么","怎样","可不可以","多少","问你","什么","要不要","假装","示例","只是","咨询","意思是","原理","指令是","样例","排练","在念","在读","正在练"))return -1;
        int mask=0;
        if(denied)mask|=REFUSED_ALTERNATIVE;
        if(COMMIT.matcher(s).find())mask|=PERFORM;
        if(DONE.matcher(s).find())mask|=READY;
        if(OWN.matcher(s).find() && !has(s,"你帮","帮我","请你","替我","给我","我想让你","要你去","我还要你","我来执行","我想学","我在练","教我"))mask|=BUSY;
        if(mask!=0)return mask;
        if(NOTE.matcher(s).matches())return MENTION;
        return -1;
    }
    private static String clean(String s) {
        return BREAK.matcher(s.replace(" ","")).replaceAll("，");
    }
    static int rules(String view) {
        int flags=0;
        for(String s:view.split("[，|]")) {
            int kind=clause(s);
            if(kind<0)return -1;
            flags|=kind;
        }
        return flags;
    }
    // An unused referent in a different clause cannot be treated as a
    // correction if that clause is a condition, cancellation, or deferral.
    static boolean pending(String text) {
        for (String clause : clean(text).split("，")) {
            if (DROP.matcher(clause).find()) return true;
            java.util.regex.Matcher condition = CONDITION.matcher(clause);
            while (condition.find())
                if (condition.start() == 0 || condition.end() == clause.length()) return true;
        }
        return false;
    }

    private static boolean reinforced(String text, String tail, SpokenInterpreter reader) {
        // An independent boundary must include the complete trailing
        // clause, not just a convenient final acknowledgement.
        CommandSpan command = reader.confirmedBoundary(text);
        if (command == null || !clean(command.after).replaceAll("^，|，$","").equals(tail)) return false;
        if (ContextLicense.accepts(command,true)) return true;
        if (!reader.confirmedContext("|"+tail)) return false;
        for (String part : tail.split("，"))
            if (COMMIT.matcher(part).find() || AGREEMENT.matcher(part).matches()
                    || URGING.matcher(part).matches()) return true;
        return false;
    }

    static boolean remainder(String text, String words, SpokenInterpreter reader) {
        SemanticModel.Network outer = reader.outer;
        String view = clean(words).replaceAll("^，|，$", "");
        if (view.isEmpty() || URGING.matcher(view).matches()) return true;
        if (outer == null || view.length() > 46) return false;
        if (pending(words)) return reinforced(text,view,reader);
        if (Motivation.aside(view)) return true;
        SemanticModel.Prediction external = outer.predict("|"+view);
        if (external == null || external.unknown > 1) return false;
        if (permits(rules("|"+view),external.direct*external.probability)
                && external.accepts(.88f)) return true;
        if ((ContextLicense.supportsAfter(words) || ClauseFrame.annotation(view)) && external.accepts(.90f)) return true;
        if (external.accepts(.985f) && reinforced(text,view,reader)) return true;
        if (!external.accepts(.995f)) return false;
        String last = view.substring(view.lastIndexOf('，')+1);
        return COMMIT.matcher(last).find() || AGREEMENT.matcher(last).matches()
                || URGING.matcher(last).matches();
    }

    static boolean accounted(CommandSpan section) {
        return rules(clean(section.before) + "|" + clean(section.after)) > 0;
    }

    static boolean permits(int flags,float strength) {
        if(flags<=0)return false;
        if((flags&PERFORM)!=0)return strength>=.895f;
        if((flags&MENTION)!=0)return false;
        if((flags&READY)!=0)return strength>=.91f;
        if((flags&BUSY)!=0)return strength>=.952f;
        if((flags&REFUSED_ALTERNATIVE)!=0 && (flags&URGE)!=0)return strength>=.97f;
        return false;
    }
    /**
     * Independent check of everything OUTSIDE a proposed command span.
     * Only used after the two full-sentence encoders agree. A question,
     * condition or unbound extra parameter is not an introductory remark.
     */
    static boolean supports(String raw, CommandSpan v, SemanticModel.Network context,
                            SemanticModel.Projection joint) {
        if (context == null || joint == null || v == null || v.body.length() < 3
                || v.before.isEmpty() && v.after.isEmpty() || v.intent.unknown > 4
                || !v.intent.accepts(.86f) || Math.min(v.startConfidence,v.endConfidence) < .65f
                || RequestQualifiers.fixedVeto(raw)) return false;
        String view = (clean(v.before) + "|" + clean(v.after)).replaceAll("^，|，$", "");
        if (view.length() < 3 || view.length() > 48 || !SYMBOLS.matcher(view).matches()) return false;
        for (String part : view.split("[，|]")) {
            if (part.length() > 28 || CONDITION.matcher(part).find() || DROP.matcher(part).find()
                    || OTHER.matcher(part).find() && !OTHER_TOPIC.matcher(part).matches()) return false;
        }
        SemanticModel.Prediction vote = context.predict(view);
        return vote != null && vote.unknown <= 2 && vote.accepts(.992f) && v.confirmed(raw,joint);
    }

    /**
     * The extra student is trained in pairs: identical command, different
     * external speech acts. It cannot see the command it is authorizing.
     * Use it only as evidence for independently verified whole-utterance
     * roles. The original and punctuation-free readings share weights.
     */
    static boolean additional(String raw, CommandSpan span, SemanticModel.Network outer,
                              SemanticModel.Network earlier, SemanticModel.Projection projection) {
        if (span == null || outer == null || earlier == null || projection == null
                || span.body.length() < 3 || span.before.isEmpty() && span.after.isEmpty()
                || !span.intent.accepts(.87f) || span.intent.unknown > 3
                || Math.min(span.startConfidence,span.endConfidence) < .62f
                || RequestQualifiers.fixedVeto(raw) || raw.indexOf('|') >= 0) return false;
        String view = (clean(span.before) + "|" + clean(span.after)).replaceAll("^，|，$", "");
        if (view.length() < 3 || view.length() > 48 || !SYMBOLS.matcher(view).matches()) return false;
        boolean contested = false;
        for (String clause : view.split("[，|]")) {
            if (clause.length() > 28 || OTHER.matcher(clause).find() && !OTHER_TOPIC.matcher(clause).matches())
                return false;
            contested |= CONDITION.matcher(clause).find() || DROP.matcher(clause).find();
        }
        SemanticModel.Prediction masked = outer.predict(view);
        if (masked == null || masked.unknown > 1 || !masked.accepts(contested ? .997f : .99f)) return false;
        if (contested) {
            SemanticModel.Prediction plain = outer.predict(view.replace("，",""));
            SemanticModel.Prediction second = earlier.predict(view);
            if (plain == null || !plain.accepts(.97f) || second == null || !second.accepts(.90f)) return false;
        }
        return span.confirmed(raw,projection);
    }

    static boolean agrees(String raw, CommandSpan v, SemanticModel.Network context,SemanticModel.Projection joint) {
        if(context==null || v==null || !v.intent.accepts(.88f) || v.intent.unknown>5
                || Math.min(v.startConfidence,v.endConfidence)<.60f || v.body.length()<3
                || v.body.length()>62 || v.before.isEmpty() && v.after.isEmpty()
                || has(raw,"[","]","|","<",">","?","？","\u0060","/","@","\\","$","&"))return false;
        String view=(clean(v.before)+"|"+clean(v.after)).replaceAll("^，|，$","");
        if(view.length()<3 || view.length()>48)return false;
        String core=view;
        boolean quote=false;
        if(!SYMBOLS.matcher(core).matches()) {
            String open="“「『",close="”」』";
            int b=core.indexOf('|');
            if(b<1 || b+1==core.length())return false;
            int i=open.indexOf(core.charAt(b-1));
            if(i<0 || close.indexOf(core.charAt(b+1))!=i)return false;
            core=core.substring(0,b-1)+"|"+core.substring(b+2);
            if(!SYMBOLS.matcher(core).matches())return false;
            quote=true;
        }
        int flags=rules(core);
        if(quote && (flags&PERFORM)==0)return false;
        if(flags<=0)return false;
        SemanticModel.Prediction vote=context.predict(view);
        if(vote==null || !vote.accepts(.89f) || vote.unknown>3
                || !permits(flags,vote.probability*vote.direct) || !v.confirmed(raw,joint))return false;
        // Replace the action with unrelated phrases and check that both the
        // readout and the span change accordingly. Never compile these probes.
        int n=0;
        if(v.substitution(raw,joint,"把世界时间调到正午","NOON",true)>.8f)n++;
        if(v.substitution(raw,joint,"原地生成一只羊","SUMMON",true)>.8f)n++;
        if(v.substitution(raw,joint,"将我的位置往北平移七格","MOVE",true)>.8f)n++;
        if(v.substitution(raw,joint,"给我十二个苹果","GIVE",false)>.8f)n++;
        return n>=3;
    }
}

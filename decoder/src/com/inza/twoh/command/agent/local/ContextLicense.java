package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * A predicted span is a proposal, never permission. Interpret both sides
 * as complete clauses, even for transcripts with no separators. The only
 * admissible surroundings are an explicit commitment, an already fulfilled
 * requirement, a repair of an earlier utterance or the speaker's own work.
 * Unknown words are NOT a default "aside" class.
 */
final class ContextLicense {
    private ContextLicense() {}
    private static final int UNKNOWN=-1, NEUTRAL=0, ACTIVE=1, ASIDE=2, NEEDS_ACTION=4;
    private static final Pattern CUT=Pattern.compile("[,。:;!]+");
    private static final Pattern LETTER=Pattern.compile("[^\\p{IsHan}]|[零〇二两三四五六七八九十百千万亿半]|一(?:格|秒|刻|分钟|小时|级|组|只|块|条|天|头|点经验)");
    private static final Pattern ANSWER=Pattern.compile("[“”「」『』\"?？]|会不会|能不能|都行吗|行不行|可不可以|要不要|好不好|对不对");
    private static final String THIS="(?:我|我们|你|本人|给我|我说的|刚才|这|这个|这一|这次|这回|现在|我刚才|刚刚|刚刚的|这次的|这回的|我现在|这边|本次|本|以上|上面|下面|接下来|最后|刚才的|新的|刚说的|听到的|语音里|引号里|刚才我说的)";
    private static final String TOPIC="(?:句|条|一|句话|条消息|话|事|事情|件事|请求|要求|决定|声音|语音|说法|指令|安排|命令|内容|通知|动作|操作|任务|委托|例子|一段|段|样|个|的)";
    private static final String NOW="(?:马上|立刻|立即|当场|赶紧|赶快|直接|这就|现在|这会儿|就地|当下|即刻|眼下|尽快|赶忙|立马|此刻|当即|快点|赶快点|快)";
    private static final String AUX="(?:请|请你|你|您|麻烦|麻烦你|帮我|给我|辛苦你|替我|帮忙|拜托|正式|实际|在游戏里|真|就|先|要|开始|务必|随即|接着|照着|来|实际地|真正|真的|直接|得|亲手|可以|尽管|按原话|干脆|继续|一定要|"+NOW+")";
    private static final String ACT="(?:办|办好|搞定|做|照办|照做|动手|行动|落实|生效|执行|实操|操作|应用|用上|干|弄|干活|搞|下手|搞起来|开工|动起来|处理|进行|动真格|上手|来真的|开干|动|来|上|改|用|弄好|开动|弄完|实现|做成|实践|下达|提交|发给你|来一次|做一次|做到|安排)";
    private static final String END="(?:的|啊|呢|呀|哈|了|吧|啦|就好|就行|一遍|一下|一回|一次|看看|出来|成了|下|起来|给我看|给我|到游戏里|即可|这句|这条|这个|它){0,3}";
    private static final Pattern SOFT=Pattern.compile("(?:你|请|麻烦你|麻烦|能帮我|辛苦你|帮个忙|拜托|谢谢|谢谢你|说白了|好吧|行啊|来|来吧|嗯|好的|好|给你说|好嘞|就|先|"+NOW+"){1,4}");
    private static final Pattern COMMIT=Pattern.compile(
            "(?:"+THIS+"{0,3}"+TOPIC+"{0,3})(?:就|是|给你的|我|确实|真的|绝对|当真|明确|已经|正式|最后|是要|是请|请|亲口|才|让|希望|要|想要|算|确定|我要|很|都|说的|是发给你|发给你|我在|在|叫|就是|为了|说给你听|这么说|这样说|说这话|其实|是在|等于|实在|认真|要求|打算|有意|叫你|让你|要你|想让你){0,5}"
            + "(?:"+AUX+"{0,4}"+ACT+"{1,2}|明确指令|正式命令|命令|指令|正式要求|请求|实际要求|要你办的事|实际效果|实际操作|正事|当真的|真要的|认真的|说定|说准|决定|确认|确定|算数|算话|作数|说清楚|确认执行)"+END);
    private static final Pattern AS_SAID=Pattern.compile(
            "(?:请|听|就|你|我|直接|先|继续|"+NOW+"){0,3}(?:听|照|照着|按照|按|听从|遵照|依照|以|照原样|根据|看)"
            +THIS+"{0,3}"+TOPIC+"{0,4}(?:为准|的意思|为准的|就是|去)?"+AUX+"{0,3}"+ACT+"{1,2}"+END);
    private static final Pattern REPAIR=Pattern.compile(
            "(?:我|我们|刚才|前面|刚刚|先前|刚|之前|上|前|刚说的|上面|上次|那个|那样|旧|原来|的|前面的|我说的|我刚说的|刚才那|那|我上一|刚刚那){1,4}"
            +"(?:句|条|次|一|个|回|段|话|条要求|个请求|要求|事|操作|请求|决定|说法|想法|安排|命令|指令|那个|这样|的|那样){0,3}"
            +"(?:是我|给|就|先|有些|有点|都|已经|可|可能|说的|我)?(?:口误|讲错|说反|说少|说多|说偏|说岔|说错|说得不对|说不清|说乱|弄错|搞错|没说好|没说准|说得不够清楚|说得有点绕|没表达清楚|错|是玩笑|是开玩笑|不对|作废|无效|不算|不算数|算了|不作数|取消|不做|不要|不合适)"+END);
    private static final Pattern RESTATE=Pattern.compile(
            "(?:我|这回|这次|最后|这句|现在|听我|你听|我来|我把|以前的|之前的|刚才的|上面的|说法|应该|要|就|请|再|重|重新|还是|给我|直接|想要|自己|想了想|我说的|决定|你|现在就){0,5}"
            + "(?:说一遍|改口|说清楚|说清楚点|说准确点|重说|重来|说个准的|说准了|说一下|说个实际的|来真的|重新下令|明确一下|换个说法|换个想法|改个说法|改一下|换个决定|换成这个|改成这样|换这个|这样|这么办|这么说|说的是现在|明说|简单点|听这句|说正事|说个要求|说个要你办的事)"+END);
    private static final Pattern DENIED_DELAY=Pattern.compile(
            THIS+"{0,3}"+TOPIC+"{0,3}(?:可|也|就|请|都|并|真的|确实|肯定|打算|绝对|想|给我|已经|这次|我|特意){0,3}"
            + "(?:不必|不要|不用|无需|别|别再|不想|不需要|没|没有|不|并不|不是|无须|用不着|不打算|不要再|不想再)"
            + "(?:再|给我|特地|主动|让你|往后|向后|现在|叫你|要你|继续|先|一直|去|现在就|打算|想|在|等着|留着|提前|需要|等|拿来|想让你|让|要|准备){0,3}"
            + "(?:问|问问题|打听|问你|问我|求教|问效果|解释|口述|答疑|只是问问|看说明|教|讲课|讲解|教我|讲方法|讲步骤|讲用法|讲原理|说明|演练|模拟|演示|示范|试麦|试音|作假设|开玩笑|假设|设想|玩笑|说笑|聊天|商量|做别的|改主意|反悔|变卦|改口|取消|说取消|叫停|收回|后悔|撤回|停|暂停|退回|拖|等|等了|等我|等通知|等待|等一下|着急解释|推|挪|推迟|缓|拖延|留着|推后|拖到明天|晚点|改天|延后|稍后|以后再说|明天|改主意|犹豫|再确认|确认|等许可|征求同意|想象|走模拟流程)"+END);
    private static final Pattern ANYWAY=Pattern.compile(
            "(?:不管|不用管|不必管|无论|不论|不用等|无需等|不必等|别等|不必检查|不用检查|无需考虑|不用看|不用考虑|不受|不限|无需确认)"
            + "(?:我|我这边|我能否|我现在|周围|身边|队友|其他人|我手里|我的|我身上|大家|别人|环境|这边|这里|装备|我是否|我是不是|我会不会|我有没有|我在不在|目前){0,3}"
            + "(?:[\\p{IsHan}]{1,9})(?:了|啦|吧|的限制|的影响)?");
    private static final Pattern RETRACTION=Pattern.compile(
            "说的话|别|不做|没说|不对|不想|不让|不许|不准|不需要|不用|先不|不必|还没|再说|提醒|语气|得先|取消|撤|算了|作废|反悔|同意|失败|没做|改天|说错|不执行|求你|等会|改口|离线|否认|以后|明天|之后|不生效|只要|才|的话|万一|到时候|你|必须|应该|尽量|请求|指令|清[理空掉]|传送|设[定为]|加[上给]|送给|杀|给予|给[我他她]|让[我他她]|变成|拿走|调[到成]|改[成为]|召唤|帮忙|生成|扣除|获得|执行|命令|技能|效果|材料不足|最多|最少|上限|等级|时间设|每个|每人");
    private static final Pattern PAST=Pattern.compile(
            "(?:[\\p{IsHan}]{0,10})?(?:我|我们|我这边|队友|已经|刚刚|刚|都|大家|早已|上次|也|总算|终于){1,4}"
            +"(?:从.{1,5})?(?:看|做|检查|走|听|走|查|弄|选|学|听懂|收|收拾|整|理|调整|准备|备|商量|约|到|站|选|进|穿|过|用|跑|打|到|离|进|回来|出来|上来|下去|就绪|登录|收工|回家|入场|离开|完成|结束|完成|处理|赶到|提交|启动|完|解开|试|做好|出了|上线|处理好|满意|领|花|等|交|录|了解|听清楚)(?:完|好|够|上|到|过|清楚|齐|毕|就绪|完毕|妥|完事|了|正常){0,2}(?:了|啦|完毕)");
    private static final Pattern MY_WORK=Pattern.compile(
            "(?:[\\p{IsHan}]{0,10})(?:我|我会|我来|我能|我去|由我|我打算|我们|我回头|交给我|我待会儿|我正好|我自己|我到时|我稍后)"
            + "(?:自己|本人|会|去|亲自|独自|来|回头|一会儿|马上|负责|接手|要|先|还要|打算|想|准备|再|需要|得|手动|可以){1,4}"
            + "(?:核对|检查|清点|处理|记录|收拾|修|写|整理|照看|拿|制作|安装|选|盖|建|修|搭|做|挖|试|算|查|确认|盯|看|数|种|采|走|过去|赶路|测|钓|抓|拆|取|跑|选|决定|负责|完成|准备|想办法|插|点|拍|练|弄|管|铺|找|交|清理|回来|去|读|用|对照|练习|收|打|搞|回去|办).{0,8}");
    private static final Pattern COMPLETE=Pattern.compile(
            "(?:刚才|这回|本次|现在|这次|之前的|这边|游戏|前面的|刚刚的|上个|前一个|原来的|我|我的|上次|旧的|最后的){0,3}"
            + "(?:流程|步骤|环节|任务|阶段|准备|手续|授权|等待|要求|条件|限制|口令|时间|倒计时|测试|试音|调试|语音|试麦|练习|练习环节|演示|假设|提问|模拟|演练|游戏|玩笑|暂停|表演|故事|聊天|讨论|画面|设备|麦克风|检查|说笑|声音|操作|休息|排练|例子|课|打字|试验|确认|验收|命令|上一步|提问环节|手续|校对|例句|协商)"
            + "(?:都|已经|我|刚刚|早|全|总算|现在|算|刚|终于|一切|完全|我已经|也|早已|到此|正式|全都|大家){0,3}"
            +"(?:结束|过去|完|完事|通过|完成|好了|办好|讲完|处理完|弄完|弄好|办完|说完|搞定|解除|取消|做到|完成了|做完|正常|没问题|恢复|成功|停下|完毕|OK|准备好|结束了|准备妥当|做完了|出来|到了|到|收到|就位|齐|达到|消失|没了|满足|解除|有效|具备|没变|为止|可以了|已过|到期|都好|批准|办妥|同意)"+END);
    private static final Pattern REPORT=Pattern.compile(
            "(?:只是|纯属|纯粹|我在回忆|之前说过|听见|看到|听过|听说|见过|读到|听别人|读了|阅读|复盘|回想|回忆|念|练习说|练习读|我来做|我自己办|还是我|我自己处理|这件事我|这事我|我自己动手|我自己来|我自己操作|我来弄|我亲自来|我来办|我替你|我负责执行|对不起|别管|在想|打算说|想试|等到|等下再|还想要|还要看|还得看|想先|还要查|先要|才能|要等|接着再|顺便|稍后再|到时候|再去做|先把|下次|的话|每次|刚才说|一会儿才|挂起|到时候|要先|还需要|等我|没想好|刚发现|打错|有空|不敢|想问|时候|再改|存起来|效果怎么样|等你|有问题|怀疑|我没|由你|交给你|你来|还要你|帮我|如果|同时|回复|什么时候|问你|大概是|应该是|想知道|说的是|还得你|我说过|谁说|不太|给别人|等着你|还得再|退回去|有没有人说|死了|刚开始|然后|但是|要不然|建议|不然|你觉得|试试看|取消|打算等)");
    private static final Pattern URGENT=Pattern.compile("(?:(?:请|你|你先|你就|那么|就|好|可以|给我|麻烦你|先|你来|来|直接|快|接着|听好了|干脆|现在就|"+NOW+"){1,4})(?:执行|开始|办|动手|做|照办|吧|弄|上|来|就|做吧|办吧|照做)?$");
    private static int clause(String s,boolean prefix) {
        if(s.isEmpty())return NEUTRAL;
        if(s.length()>24 || LETTER.matcher(s).find())return UNKNOWN;
        if(s.equals("指令") || s.equals("命令") || s.startsWith("的") || s.startsWith("等") && !s.startsWith("等待")
                || s.startsWith("带我") || s.startsWith("送我") || s.startsWith("给我去")
                || s.contains("先看") || s.contains("先查") || s.contains("先确认")
                || s.contains("想先") || s.contains("我先去") || s.contains("得先")
                || s.contains("不想改") || s.contains("不打算改"))return UNKNOWN;
        if(SOFT.matcher(s).matches())return NEUTRAL;
        int old=SpeechEnvelope.kind(s);
        if(old>=0)return old==0?NEUTRAL:old==1?ASIDE:ACTIVE;
        if(COMMIT.matcher(s).matches() || AS_SAID.matcher(s).matches())return ACTIVE;
        if(COMPLETE.matcher(s).matches() || DENIED_DELAY.matcher(s).matches())return ASIDE;
        if(prefix && REPAIR.matcher(s).matches())return NEEDS_ACTION;
        if(prefix && RESTATE.matcher(s).matches())return ACTIVE;
        if(ANYWAY.matcher(s).matches() && !RETRACTION.matcher(s).find())return ASIDE;
        String brief=URGENT.matcher(s).replaceFirst("");
        boolean urging=brief.length()!=s.length();
        if(urging && !brief.isEmpty()) {
            int earlier=SpeechEnvelope.kind(brief);
            if(earlier>0 || COMPLETE.matcher(brief).matches() || DENIED_DELAY.matcher(brief).matches()
                    || prefix && (REPAIR.matcher(brief).matches() || RESTATE.matcher(brief).matches()))return ACTIVE;
        }
        if(brief.isEmpty() || REPORT.matcher(brief).find() || RETRACTION.matcher(brief).find()
                || brief.indexOf('不')>=0 || brief.indexOf('没')>=0
                || brief.contains("说") || brief.contains("问") || brief.contains("如果"))return UNKNOWN;
        if(PAST.matcher(brief).matches() || MY_WORK.matcher(brief).matches())return urging?ACTIVE:ASIDE;
        return UNKNOWN;
    }
    private static int side(String side, boolean prefix,boolean marked) {
        int flags=0;
        String[] parts=CUT.split(side.replace(" ",""));
        if(parts.length>5)return UNKNOWN;
        for(String part:parts) {
            int f=clause(part,prefix);
            if(f==UNKNOWN && marked && !LETTER.matcher(part).find())f=SpeechAct.classify(part,prefix);
            if(f==UNKNOWN)return UNKNOWN;
            flags|=f;
        }
        return flags;
    }
    static boolean supportsAfter(String words) {
        int flags = side(words,false,true);
        return flags > 0 && ((flags & ACTIVE) != 0 || (flags & NEEDS_ACTION) == 0);
    }

    static boolean accepts(CommandSpan v) {
        return accepts(v,false);
    }
    static boolean accepts(CommandSpan v, boolean marked) {
        if(v==null || v.body.endsWith("是假") || v.body.endsWith("不算") || v.body.length()<3 || v.body.length()>72 || v.before.isEmpty() && v.after.isEmpty()
                || v.intent.unknown>5 || !v.intent.accepts(.85f) || Math.min(v.startConfidence,v.endConfidence)<.60f
                || ANSWER.matcher(v.body).find())return false;
        String a=v.before.trim(),b=v.after.trim();
        String open="“「『\"",close="”」』\"";
        int left=a.isEmpty() ? -1 : open.indexOf(a.charAt(a.length()-1));
        int right=b.isEmpty() ? -1 : close.indexOf(b.charAt(0));
        if(left!=right)return false;
        if(left>=0){a=a.substring(0,a.length()-1);b=b.substring(1);}
        int flags=side(a,true,marked) | side(b,false,marked);
        if(flags<=0)return false;
        return (flags & ACTIVE)!=0 || left<0 && (flags & NEEDS_ACTION)==0;
    }
}

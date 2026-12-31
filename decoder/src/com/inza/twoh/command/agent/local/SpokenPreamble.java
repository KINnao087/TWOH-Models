package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Connected speech may have no commas. Distinguish the speaker's own
 * plans from extra work entrusted to the Agent. Completed waiting times
 * are not command durations, countdown values are not clock positions.
 */
final class SpokenPreamble {
    private SpokenPreamble() {}
    private static final String N="(?:[0-9零〇一二两三四五六七八九十百千万]+|半)";
    private static final String PERIOD=N+"(?:个)?(?:分钟|小时|秒钟?|钟头|天|回合)";
    private static final String READY="(?:我|我们|大家|这边|刚刚|都|也|现在|刚才|刚|已经|终于|早就|总算|已|等的){0,4}";
    private static final String GAP="(?:[,。!:;]?)(?:现在|这会儿|快点|赶紧|就|马上|立刻|立即|直接|赶快|可以|快|这就){0,3}";
    private static final Pattern TIMER=Pattern.compile("^"+READY+"(?:"+PERIOD+READY
            + "(?:到|过去|过|到了|结束|等完|过完|倒计时结束|等够|数完|用完)|数到"+N+"|等满"+PERIOD+"|等"+PERIOD+READY+"(?:完|到|够))(?:了|啦|了啊)(?![,。!:;]?(?:再|才|等|以后|之后|我再|你再|方可|才能|才可|才会|就会|才要|之前|才准|的话|那时|届时))"+GAP);
    private static final Pattern TIMED=Pattern.compile(PERIOD+"(?:过去|完毕|倒计时结束|到期|过|结束|到|够|等完|到了|到点)(?:了|啦)?(?:[,。!:;]?(?:你|我|请|就|需要))?(?:再|才|以后再|过后再|之后再|方可|才能|才可|才会|之后才|那时再|才准|的话)");
    private static final Pattern WAIVE=Pattern.compile("[,。!;:]?(?:(?:现在|马上|立刻|直接|就)(?:执行|做|动手|办|弄)吧?[,。!;:]?)?"
            + "(?:不必|别|不用|无需|不要)再?等(?:那|这|多)?"+PERIOD+"(?:了|啦|吧|了吧)?[。!]*$");
    private static final Pattern ASIDE=Pattern.compile("[,。!;:]?(?:设置|环境|设备|麦克风|音量|画面|状态栏|游戏画面|选项)(?:已经|都|刚才|现在)?(?:调好|恢复正常|准备好|弄好|调整好)了"
            + "(?:[,。!;:]?(?:不用|别|不必|无需)再?等了?)?[。!]*$");
    private static final Pattern PAST_WAIT=Pattern.compile(
            "[,。!:;]"+READY+"(?:等了|等够了|等完了|等足了|等满了|等待了|已等了|等满|等够|等完|等足)"+PERIOD+"(?:了|啦|整|了啊)?"
            + "(?:[,。!:;]?(?:现在|马上|立即|直接|立刻|这就|就|可以|赶紧){0,2}(?:开始|做|办|动手|执行|操作|照办)(?:吧|啦|了|啊|就行)?)?[。!]*$");
    private static final Pattern DETACHED=Pattern.compile(
            "(?:[一二三四五六七八九十百零两0-9])周围.{0,14}(?:自己|我来|我会|我去|我负责)");
    static String active(String raw) {
        if(raw==null || raw.length()>88)return raw;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim();
        String core=TIMER.matcher(s).replaceFirst("");
        core=WAIVE.matcher(core).replaceFirst("");
        core=PAST_WAIT.matcher(core).replaceFirst("");
        core=ASIDE.matcher(core).replaceFirst("");
        return !core.equals(s) && core.length()>=3 ? core:raw;
    }
    static boolean hasDetachedValue(String s) {
        return TIMER.matcher(s).find() || WAIVE.matcher(s).find() || ASIDE.matcher(s).find() || DETACHED.matcher(s).find() || PAST_WAIT.matcher(s).find();
    }
    private static final Pattern ASSIGNED=Pattern.compile(
            "(?:也|还|另外|再|然后|顺手|顺便|同时|接着)(?:要|需要|想让|得|得请|要请|请|交给|拜托|麻烦|劳烦|归|由|给|让|留给|交由|要求|算|指望|希望|托|靠|等着|是我交给|是我要|请你|都){1,3}你(?!现在|立刻|直接|马上|确认|执行|照办|立马|动手|开始|照做)"
            + "|(?:交给|交由|留给|拜托|需要|归|由|得|要麻烦)你(?:了|来)?(?:负责|管|补|收|清点|看着|核对|帮我|帮忙|盯着|说一下|报给|回收|处理完|准备好)"
            + "|(?:位置|工作|地方|路线|材料|事情|任务|记录|进度|装备|安排|结果|数量|问题|箱子|物品|背包|空位|的路|的活|的事|地点|坐标|入口|出口)你(?:也|还|再|得|先|要|顺便)?(?:负责|来|帮我|帮忙|替我|给我|处理|去|选|想|查|找|补|报|算)"
            + "|(?:还|也|另|顺便|额外)(?:请你|帮我|替我|给我|让你|由你|你来|记得)(?:记下|记好|选|查|补(?:修|种|上)|确定|记录|转交|还回|带走|清理|帮忙|处理|收下|报|带路|挑|盯|管|铺|照看|调查|看一下)"
            + "|(?:整理|调查|探查|盘点|收拾|清理|处理|进服|上线|走|付|清点|登记|吃|喝|拍|安装|建|站|赶到|离开)完(?:了|毕)?再(?:来|去|办|做|动|改|执行)");
    private static final Pattern REPORTED=Pattern.compile(
            "(?:我|他|她|我们|你|队友|有人)(?:刚刚|刚才|刚|之前|方才|以前|刚好)?(?:听到|听见|看到|看见|读到|说起)(?:过|了|一句|一条|有人说|这话|这句|这样说)?[,。:;]"
            + "|(?:只是|还在|正在|只想|就想|纯粹|这次只|这回只|用来|专门|只用来)(?:在|要|给我)?(?:测试语音|试音|试试音|试麦|跟读|测音|测一下|测下|看看听|看下你听|试试收音|念|读|练习说话|试录音|练普通话|练发音|讲个例子|看转写|试试识别|看识别|测识别|试下音量|试声音)"
            + "|(?:这条|那条|上面这条|这句话|这个|这句|此句|此条|这个请求|这次要求)(?:先|就|只|给我|帮我|暂时)?(?:存一下|留个记录|记下来|记着|记住|记录一下|保存一下|保留下来)"
            + "|(?:请你|让你|要你|你|你只要|我需要你|你负责|你来|帮我|给我|听清就)(?:负责|给我|原样|照着|来|一字不差|完整|只要){0,3}(?:跟读|复述|读出来|打出来|念回来|转成文字|评评|评价一下|分析一下|校正|念一遍|按原文|照着念|跟我读|一字不漏)"
            + "|(?:我只|我来|我在|我|替人|帮忙|帮他|替他)(?:转达|转告|转述|口述|读一遍|重复一遍)(?:下|一下|而已|给你|这句|这条|刚才|一句|[,。;:]|$)"
            + "|(?:我(?:现在|决定|暂时|又|已经|还是)?(?:不想|不做|不要|不打算|不愿|不弄|反悔)了(?:吧|哈|啊)?(?:$|[,。!;:])|我(?:不打算|不想|不准备|不愿)改了(?:$|[。!,;])|不来真的|没让你真做|不是真要|不是真让|不是真的要|只说说|我的本意不是|麦克风识别|只确认转写|只要识别|只用识别|只是测试语音|刚才没识别好|还没识别好|没打算要你|只是读一读|想取消的就?是这|想撤回的就?是这|别急着照办|不要当成指令)");
    // A refusal of narration is not an assignment to narrate. Require
    // a complete, delimited clause followed by an immediate imperative.
    private static final Pattern WITHOUT_NARRATION=Pattern.compile(
            "^(?:我|这次|我这次|我这回)?(?:不是|并不是|并非|不用|不是要|不需要|不必)(?:让|叫|请|要)?(?:你|您)(?:给我|帮我|再)?(?:复述|念一遍|重复|念回来|转述|跟读|朗读)(?:一下|这句|一遍|了)?[,。:!](?=(?:马上|立刻|现在|立即|直接|赶紧|这就))");
    private static final Pattern CHANNEL=Pattern.compile(
            "(?:试一下|试下|测试一下|测试下|试试|测试|测一下|看看|试一试|检查|确认|调试)(?:我的|这个|下|一下|这支|这只)?(?:麦|话筒|语音|麦克风|识别|收音|录音|输入法|转写)(?:克风|设备|功能|音量|效果)?(?:能不能|好不好|是否|可不可以|有没有|准不准|怎么|灵不灵|正不正常|行不行|能用吗|怎么样)"
            + "|(?<!不用)(?<!不必)(?<!不需要)(?<!不是)(?<!不要)(?<!别)(?:直接|就|先|只要|请|帮我|你|要你|给我|麻烦你|替我|请你|照着|完整|照原文|照原样|原样|只需|再)?(?:跟读|念|读|朗读|说|复述|翻译|念出来|读出来)(?:一遍|一下|给|下)?(?:给我听|给我看|我听|给他听|给她听)(?:即可|就好|就行|就可以|吧|啊|呀|哈)?(?:[。!,;:]|$)"
            + "|(?:原版|这版|这个版本|你|本服|插件|游戏|指令|命令|它|这个|系统|这里|这个模组)?(?:能支持|支不支持|支持吗|能做到吗|能办到吗|能用吗|能实现吗|可以实现吗|能运行吗|可不可行)"
            + "|(?<!别的)(?<!其他)(?<!坐标)(?<!高度)(?<!轴)(?<!其余)(?<!其他的)(?<!其余的)(?<!状态)(?<!药效)(?<!效果)(?<!太阳)(?<!月亮)(?<!时间)(?<!天气)(?<!等级)(?:不用|别|先别|别再|不要|不要再|不必|不需要|用不着|无需)(?:麻烦|真|真的|现在|你|替我|给我|帮我|实际|直接){0,4}(?:改|做|改动|动手|操作|干|执行|弄|弄了|去办|去做|动|动了|实际执行)(?:吧|啊|呀|哈|了)?(?:[。!,;:]|$)"
            + "|(?:(?:别忘了|记得|别漏了|顺带|另外|顺便|顺手|还要|并且)(?=也|再|一并|同时)|(?<=.)(?:另外|顺便|顺手|还要|并且))(?:再|给我|也|请|要|帮我|替我|你|给|替|帮|把它){1,4}(?:把|给|将|让我|弄|修|整理|放|拴|带|还原|关|开|标记|查|收|回收|放回|清点|挑|拿|写|记录|存)");
    static boolean additional(String t) {
        if(t.contains("你") || t.contains("您"))t=WITHOUT_NARRATION.matcher(t).replaceFirst("");
        return CHANNEL.matcher(t).find() || TIMED.matcher(t).find() || ASSIGNED.matcher(t).find() || REPORTED.matcher(t).find();
    }
}

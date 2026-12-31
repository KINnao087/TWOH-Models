package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A second chance for a fully specified command surrounded by a speech act.
 * Only complete, closed expressions of consent or immediacy can be removed.
 * The inner instruction still goes through both classifiers and every slot check.
 * Nothing quoted, attributed, conditional or left to a preceding turn is inferred.
 */
final class DirectiveFrame {
    private DirectiveFrame() {}

    private static final String NOW = "(?:就现在|就在这会儿|现在就|立刻|立马|即刻|马上|立即|当场|直接|现在|这就|这会儿就)";
    private static final String ASSENT =
            "(?:我(?:本人)?(?:已经|现在|也|真的|确实)?(?:确定|确认|同意|批准|决定|拿定主意|想清楚|想好|考虑好|考虑清楚)(?:了|啦)?"
            + "|(?:我)?(?:是认真的|说真的|来真的|没开玩笑|没跟你开玩笑|动真格的|不是开玩笑|可不是随口一说)"
            + "|(?:我)?(?:这回|这次|这局|这趟)(?:动真格的|来真的|说真的|是认真的|就这么玩)"
            + "|(?:没问题|可以开始|准备好了|确认执行|说干就干|说到做到|决定好了|下定决心)(?:了|啦|啊)?"
            + "|(?:我说的|我要的|我指的|我想要的)(?:就是|是|正是)"+NOW+")";
    private static final String HASTE =
            "(?:(?:请|你|请你|麻烦你|帮我)?(?:(?:赶快|赶紧|快点|快些|加快|抓紧|抓紧时间|麻溜地|赶紧的|麻烦一下|救个急|别犹豫|别磨蹭|别拖延|别再等了|不用再等了|别等了|无需等待|不用等待|不用再等|不必等待|不必等了|不用等啦|别等啦|不必再等|快执行|不用等了)"
            + "|"+NOW+")(?:就|要|就要|吧|啦|啊|好|照做|做|安排|动手|行动|办|处理|生效|来|执行|照办|给我办|帮我办|帮我办这件事|给我办这件事)?"
            + "|(?:(?:请|请你|帮忙|麻烦|麻烦你|你|替我|给我)?(?:实际|直接|认真|马上|立刻|立即|现在就)?(?:执行|照做|照办|操作|落实|动手|实施|行动|处理)(?:即可|就行|吧|一下|这条|这件事|这个要求)?)"
            + "|(?:我要求你|我需要你|请你务必|务必|我想让你|我要你|请你帮我|请你替我|这条照做|这条照办)(?:"+NOW+")?)";
    private static final String DO_IT =
            "(?:(?:不是|并不是|我不是|不是叫你|我不是叫你|我不是让你|不是让你|我不要你)(?:问你会不会|问方法|问怎么做|教我|复述|讲解|举例|演示|开玩笑|想看教程|要教程|要说明|模拟|演练|预演|叫你念|让你念|让你翻译|让你解释|让你教我|让你复述|问你怎么做)"
            + "|(?:不用|不必|无需|别光|不要光|别只|不用你|不需要你)(?:预览|给我看|讲原理|解释|说明|演示|举例|朗读|复述|告诉我怎么弄|告诉我怎么做|告诉我怎么写|写教程|教我|教我怎么做|给我讲解))";
    private static final String INSTANT =
            "(?:(?:不必|不用|无需|不需要|别|不要)(?:再)?(?:等待?|等到|拖到|延到|留到|留给|推迟到|延迟到)(?:天亮|天黑|早上|白天|晚上|夜里|下次|以后|下次上线|下次登录|明天|下一局|明早|下回|以后再来|信号|我的信号|我上线|我回复|我点头)(?:了)?"
            + "|(?:延时|定时|延迟|预约|倒计时|排队|等待)(?:就)?(?:算了|取消了|不用了|免了)|(?:取消|不要|别|免去|不必|不用|无需)(?:延时|延迟|定时|倒计时|等待))";
    private static final String RESET =
            "(?:(?:前面|上一条|上条|先前|之前|刚才|前一条)(?:的|说的|那条|那句|那个)?(?:不算|算了|不做了|先放放|是玩笑|说反了|先不管|作废了)"
            + "|(?:我)?(?:改口|改主意了|改想法了|变卦了|重新决定了|想了想))";
    private static final String POLITE =
            "(?:劳驾|有劳了|拜托了|求你了|现在请你|我同意了|好嘞|请吧|来|帮个忙|帮我个小忙|靠你了|拜托|辛苦你了|打扰一下|就麻烦你了|我真心需要|我真的需要你|请你帮帮忙|搭把手)(?:了|吧|啊|啦|呗|嘛)?"
            + "|(?:我|现在|今天|这次|今天我|现在我)?(?:就)?(?:要求|需要|想让|希望|请|拜托|麻烦)你(?:现在|马上|立刻|立马|直接|立即)?(?:给我|帮我|替我)?(?:按我说的做|照办|做这件事|办这件事|操作|做|来|帮忙|动手|执行|生效)"
            + "|(?:只管|现在就|这会儿|马上|现在|立即|立刻|直接|这就|请你|现在请|现在请你)(?:执行|帮我操作|动手|开始|办|照我说的做|照做|照办|处理|给我做|实际操作)(?:吧|好|一下|即可|就好|就行|了)?"
            + "|(?:我|我已经|我都|我刚刚|我刚|我现在已经|现在我|我这边|我们|我们都|我们已经)(?:确认过|同意|商量好|准备好|点头|决定好|允许|批准|下定决心|想好|决定|准备就绪|就绪|说好|准备完毕|做好准备)(?:了|啦|了啊)?";
    private static final Pattern ENDORSE = Pattern.compile("(?:"+ASSENT+"|"+HASTE+"|"+POLITE+")");
    private static final Pattern IMMEDIATE = Pattern.compile("(?:"+DO_IT+"|"+INSTANT+")");
    private static final Pattern REVISION = Pattern.compile(RESET);
    private static final Pattern START = Pattern.compile("^(?:请|麻烦|你)?(?:你只管|只管|请只管|就请|是让你|是要你|我是要你|我要你|我是让你|我要的是|按我说的|实际操作一下|这次请你|这次就|现在请|务必|赶快|赶紧|快点|请你|请|还是|我这次要|"+NOW+")(?:照办|执行|操作|动手|处理)?[ :]*");
    private static final Pattern FOCUS = Pattern.compile(
            "(?:(?:现在|今天|这次|这回|这里|这一回)?(?:只|仅|就)(?:做|执行|操作|照办|要)(?:眼前|当前|现在|下面|接下来)?(?:的)?(?:这件事|这一条|这个|这条|这一步|这项|效果|一个动作|这一件事|这一件)"
            + "|(?:其他|其余|剩下的|别的)(?:的|事情|事)?(?:我自己来|我来|不用管|不用做|都不动|都不用做|保持不变|先别动|别动|别管|不用动|不做|不变)"
            + "|(?:只做这一件|就这一件|就这一条|到这儿就行|到此为止|别动其他的|不用切换位置|不用换地方|其他都别动|只有这些))");
    private static final Pattern TAIL = Pattern.compile("(?:"+HASTE+"|"+FOCUS+")");
    private static final Pattern INNER = Pattern.compile("[\\p{IsHan}0-9a-zA-Z_~^+ .\\-]{2,70}");
    private static final Pattern PUNCTUATION = Pattern.compile(" *[,:!] *");
    private static final Pattern STRONG = Pattern.compile("^(?:请|赶紧|马上|立刻|就现在|务必|立即|直接|这就|帮我|麻烦|现在|请你|这次就|现在就|这回|是要你|是让你|我要你|我是让你|我是要你|还是|实际操作)");
    private static final Pattern REBOUND = Pattern.compile("^(?:还是|这次请你|这次就|这回请|接下来请你|麻烦马上|改成|我要的是|现在请)");
    // An unconditional statement may remove a precondition, never supply
    // the condition itself. Contrast "不用等雨停，现在..." with "等雨停再...".
    private static final Pattern NO_CHECK = Pattern.compile(
            "(?:无论|不论|不管|管它|不必管|不用管|别管|不用判断|不用等|别等|无需检查|不必等|不需要检查|不用检查|别等到)"
            + "(?:现在|此时|天|这边|游戏里|我|他|天气|队友|人|附近|背包|物品栏|我包里|箱子|村里|周围|世界|信号|白天|晚上|人齐|游戏|家里)?"
            + "(?:是否|是不是|在不在|够不够|会不会|有无|有没有|还会不会|满不满|在|换不换|是不是在|能不能|行不行|要不要|到|亮|黑|下雨|天亮|天黑|天晴|雨停|信号|人齐了?|上线|几点|如何|怎样)"
            + "(?:白天|晚[上间]|夜里|村子里|家里|信号|有空|空位|下雨|放晴|天黑|怪|怪物|人|玩家|东西|空间|位置|到场|上线|变化|睡觉|准备好|在场|在家|在村里|人齐)?(?:呢|了|都无所谓|都行|都一样)?");
    private static final Pattern RESERVED = Pattern.compile("以前|之后|以后|之前|下一个|下次|等我|命令|说过|转述|原话|我说|还要|另外|描述|教程|演示|学习|说明|报告|听说|别真|没让|刚刚|如果|假设|那时候|刚才|上次|别再|只在|直到|按原|照上|先前|也要|否则|一旦|算了|再来|只想|只限|这句话");

    static String core(String raw) {
        if (raw.length() < 4 || raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) return null;
        String s = Normalizer.normalize(raw, Normalizer.Form.NFKC).trim();
        int n = s.length();
        while (n > 0 && " 。!".indexOf(s.charAt(n-1)) >= 0) --n;
        if (n < 4 || n > 100) return null;
        String[] parts = PUNCTUATION.split(s.substring(0,n),4);
        if (parts.length != 2 && parts.length != 3) return null;
        String a = parts[0], b = parts[parts.length-1];
        String inner;
        if (parts.length == 3) {
            if ((ENDORSE.matcher(a).matches() || IMMEDIATE.matcher(a).matches()) && ENDORSE.matcher(parts[1]).matches()) inner = b;
            else if (ENDORSE.matcher(parts[1]).matches() && TAIL.matcher(b).matches()) inner = a;
            else return null;
        } else if (ENDORSE.matcher(a).matches() || FOCUS.matcher(a).matches()) {
            inner = b;
        } else if ((IMMEDIATE.matcher(a).matches() || NO_CHECK.matcher(a).matches()) && STRONG.matcher(b).find()
                || REVISION.matcher(a).matches() && REBOUND.matcher(b).find()) {
            inner = b;
        } else if (TAIL.matcher(b).matches()) {
            inner = a;
        } else {
            inner = ResolvedTurn.core(a, b);
            if (inner == null) inner = PersonalAside.core(a, b);
            if (inner == null) return null;
        }
        if (!INNER.matcher(inner).matches() || RESERVED.matcher(inner).find()) return null;
        Matcher prefix = START.matcher(inner);
        if (prefix.find() && inner.length()-prefix.end() >= 2) inner = inner.substring(prefix.end());
        return inner;
    }
}

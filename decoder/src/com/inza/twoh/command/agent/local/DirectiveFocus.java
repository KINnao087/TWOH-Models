package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A second reading for topic fronting, quantity emphasis and reasons.
 * Only the feature sequence changes. Binding and every veto still use the
 * full, original request, including any evidence outside the focus.
 */
final class DirectiveFocus {
    private DirectiveFocus() {}

    private static final Pattern TOPIC = Pattern.compile("(^|,)([IMHS])的话");
    private static final Pattern EXACT = Pattern.compile(
            ",?(?:别|不要|不用)(?:多给|多拿|多发|给多|给少|给太多|多出来)(?:了|我|啊|吧)?(?=,|$)");
    private static final Pattern POLITE = Pattern.compile("^(?:还有|顺便|顺手|对了|那个|这回|这次|现在|行|那么|拜托|麻烦|嗯|对|哦),?");
    private static final Pattern TIME = Pattern.compile("(?:之后|下面|接下来|随后|往后|接着|从现在起)的?(?=这?N(?:秒|分钟|小时))");
    private static final Pattern REASON = Pattern.compile(
            "^(?:我(?:自己)?(?:打算|刚才|还没|准备|刚|想|得|在|需要|已经|忘了|要|这边|才|正|不想|有点|缺|赶|又|也|还|没)|为了|因为|打算|准备|这场|这局|想|我要|去|得|没|着急|急着|等着|怕|天气太|天太|马上要|之前|演示用|刚才|看|测试|这轮|刚|已经|试试|模拟|想试|想看|方便|别让怪|开局|有点|习惯|愿|作为|新手|还有|掉|不想|要|算上|重新开|感觉|防止|只动我|不太|有人|我来|目前|赶|害怕|地图|场景).{0,11}$"
            + "|.{1,9}(?:用|来了|准备好了|掉帧|太难|太亮|太暗|不够|不够了|挑战|太远|有点远|好烦|不合适|门票|比赛|打完了|结束了|完成了|开局|奖励|惩罚|服输|复活|测试|实验|看看|选错了|错了|赶路|没带床|弄好了|没了|到了|很安全|刚上线|很慢|等急了|不动了|对照|够了|不方便|看不清|方便|不对|集合|不太够|难受|过了|改主意了|买东西|要使用|开荒|准备|补偿|需要|准备出发)$");
    private static final Pattern NOT_CONTEXT = Pattern.compile(
            "[PCN]|如果|等我|要是|一旦|之后|再给|取消|别给|帮我|请|预约|不许|先给|不要|重复|命令|代码|指令|例子|别做|假|问|说|以后再|只要|每|别改|不改|告诉|等到|从前|计划|举例|假如|稍后|先做|不要|撤回|不需要|我给|模仿|记住|讲|先把|我先|要等|要是|我自己来|愿意帮");
    private static final Pattern ORDER = Pattern.compile(
            "召唤|传送|移除|清除|解除|开[启关]|切换|生成|设(?:置|为|成)|调(?:高|低|成|整|到)|改成|改为|关闭|禁用|送到|给我|加上|附魔|发给|增加|扣除|减少|加N|发N|来N|换(?:成|个)|加给|调到|设为|用N|召M|给P|到C|刷[MN]|交给|死亡|复活点|重生点|给[NI]|上[SH]|刷[NU]");
    private static final Pattern DESTINATION = Pattern.compile(
            "(?:传(?:送)?|挪|移动|送)(?:我|P|玩家P)?(?:到|去|至)(?:[\\p{IsHan}]{1,8})(?:,|,?坐标(?:点)?(?:是|为)?|,?位置(?:是|为)?)C");
    static String view(DirectiveSlots f) {
        String s=f.u.modelInput();
        int comma=s.indexOf(',');
        if (comma>0 && comma<s.length()-2) {
            String opening=s.substring(0,comma), body=s.substring(comma+1);
            if (REASON.matcher(opening).matches() && !NOT_CONTEXT.matcher(opening).find() && !ORDER.matcher(opening).find()
                    && (!has(opening,"I","M","S","H") || has(body,"I","M","S","H","天气","时间","难度","规则","模式","经验","天","雨","夜","雷暴","传","复活","重生")))
                s=body;
        }
        s=POLITE.matcher(s).replaceFirst("");
        s=TOPIC.matcher(s).replaceAll("$1$2");
        s=TIME.matcher(s).replaceAll("持续");
        if (s.contains("I") && s.contains("N")) {
            s=EXACT.matcher(s).replaceAll("");
            s=DirectiveSafety.purpose(s);
            s=s.replace("整组","组").replace("物品栏里","背包里").replace("领取","拿").replace("数目","数量");
        }
        if (s.contains("S") && has(s,"掉","清","取消","移除","解除","去除","拿掉","洗掉")) {
            s=s.replace("这个先不要了,","").replace("别的别动,","").replace("只清","清").replace("撤掉","移除").replace("单独移除","移除");
        }
        if (s.contains("C") && !s.contains("P") && DESTINATION.matcher(s).find()) s=DESTINATION.matcher(s).replaceAll("传到坐标C");
        s=s.replace("别下雨了换晴","换晴").replace("停掉这场雷雨","停雨").replace("结束这场雨","停雨").replace("之后的N秒","持续N秒");
        return s;
    }
}

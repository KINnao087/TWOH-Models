package com.inza.twoh.command.agent.local;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * An ordinary purpose is not another job. "我自己去挖矿" and "你去挖矿"
 * must not have the same result. Model votes never discard a second target
 * or a modifier: the outside span has to carry an independent reading.
 */
final class SceneFocus {
    private SceneFocus() {}

    private static final Pattern OPERAND=Pattern.compile(
            "[PC?]|[a-zA-Z_0-9~^]|[零〇二两三四五六七八九十百千万]|一(?:秒|分钟|天|级|只|个|条|头|位|点经验|格|半|星期)|范围|在场|半径|只对|只让|只在|一直|只能|必须|目标是|条件|前提|权限|命令|台词|原文|念|引号|语音|输入|打字|文字|转述|翻译|提问|校对|请求|角色扮演|解释|别|取消|暂停|停止|搁置|推迟|暂缓|故意|作废|举例|学习|听说|告诉|怎么|可否|能不能|可以吗|为什么|有什么|安全|花费|在不在|以后再|后再|倒计时|得先|先要|过会|待会再|的时候|时候再|才[要能可做行]|一旦|如果|假如|未来|除非|之后再"
            +"|有空再|不允许|不让|不需要|不准|不能|不要|不用|不必|没让|没有要求|不想让|不确定|不会|不一定|不行|还没定|不清楚|搞错|错别字|上一条|撤回|改主意|不打算|可能|好像|建议|询问|记得|提醒|对话|截图|消息|发言|聊天|冷却|交易|兑换|附近的|家里才|地域|所在位置|坐标|脚下|头顶|这里的|追加|不超过|最多|至少|总共|合计|一起给|外加|同样|其余|顺便|顺手|还要你|请|麻烦|帮我|给我|给他|让你|你来|替我|要你|你去|为我|替他|跟我|托我|拜托|你|执行|设为|切成|调成|调到|传送|清空|瞬移|召唤|生成|刷出|附上|杀死|击杀|发给|发放|送给|退还|收到以后");
    private static final Pattern PERSONAL=Pattern.compile(
            "(?:我|我们|我俩|咱俩|咱们|队友|朋友|他|她|大伙|大家|人家|对方)(?:自己|本人|亲自|回头|待会儿?|一会儿?|等会儿?|稍后|接下来|到时|然后|马上|今天|正好|刚好|正准备|已经|正在|刚刚|刚|才|我自己|还|再|打算|需要|准备|计划|想要|想|要|急着|在|等着|会|得|去|打算去){1,5}"
            + "(?:联机|进服|开服|上线|开荒|参加|跑|打|建|搭|收|调试|整理|收拾|装修|修|玩|试|检查|挖|研究|演示|测|完成|回|看|用|钓|施工|种|验证|观察|拍|拍摄|录|爬|探|制作|做|合成|穿|听|搭|出发|采|取|交|喂|记录|负责|处理|围|对比|开了|下矿|下水|拿|补|带|离开|等着|到了|进|准备|找|赶路|回去|玩|排队|骑|演练|走|数|练|去|设|确认|摸|拆|学习|画|通知|对照|等).{0,12}");
    private static final Pattern PURPOSE=Pattern.compile(
            "(?:拿来|是要拿去|用来|拿去|方便我|好让我|我好|省得|免得|这样我|为了|便于|好去|用于|是给我拿去|以便|好给我|等着|急着)(?!.{0,3}(?:后|再办|开始)).{1,14}"
            + "|(?:我|他|她|队友|大家)?(?:一会儿?|等下|待会儿?|等会儿?|现在|马上|正好|正|急着|刚好)?(?:要用|等着用|等着|急需|等不及|急用|有用|有急用|等着急用)(?:的|呢|啊|着|了|哈)?");
    private static final Pattern BACKGROUND=Pattern.compile(
            "(?:我|我们|他|她|刚刚|刚才|刚|这次|这局|这回|上局|这关|上一回|开局|之前|前面|等下|队友|对方|游戏|任务|比赛|对面|上场|本场|副本|活动|这边|测试|我的|大家|装备|现在|刚好|目前|当前|本来|原来|这个|这场|上次|刚才的|背包|包里|准备|身上|刚开始|这批|这趟|关卡|之前的|练习|演示|教学|状态|刚进).{0,13}"
            + "(?:打完|完毕|结束|完事|交完|交|就绪|准备好|上线|离开|到位|到场|清点完|回来|进来|选好|开完|录完|够用|好了|太黑|太亮|太暗|太难|难打|没意思|太多|太少|还不够|不够|看不清|不太够|不对劲|不对|来不及|没给|没领|没拿|没收到|没发|没算|没过期|没消失|缺货|着急|没劲|完成|做完|弄完|弄好|用完|打错药|算错|漏算|给错|到手|到期|过期|有点卡|不合适|出了问题)(?:啦|呢|了|了啊|啊|了哈)?");
    private static final Pattern SPEECH=Pattern.compile(
            "到了再|那一刻|那刻|那会儿|之后|时候|以后|之前|后再|时$|后$|这之前|才会|才做|攻略|原理|听着|不敢|没想好|不信|敢不敢|会不会|学着|了解|好奇|问问|咨询|满血|告示|对比文本|抄|复制|标记|翻译|配音|普通话|朗读|打字|练说|排练|猜|印象|试音|这句|这条|我自己处理|我自己来|我来做|就我来|是不是|只要|还要看|还想看|先看|能不能|想问|发音|群里|听到|听见|怀疑|犹豫|存档以后|死亡不掉|这句话|死亡掉落|再帮|说过|提示|窗口|弹出|才准备|我来试|你|回忆|还原|回想|记得|记不清|印象|复盘|口述|才[看试检完打整理进读学说写清赶到走来上线回]|我刚[说提]|服务器说");
    private static boolean aside(String raw,String token, boolean first) {
        String s=raw.replace(" ","");
        if (s.length()<2 || s.length()>22 || token.indexOf('P')>=0 || token.indexOf('C')>=0 || OPERAND.matcher(s).find()
                || SPEECH.matcher(s).find() || token.matches(".*[IHSM].*"))return false;
        return PERSONAL.matcher(s).matches()
                || PURPOSE.matcher(s).matches() || BACKGROUND.matcher(s).matches();
    }
    static String core(String raw, IntentModel model) {
        if(raw.length()>88 || raw.indexOf('，')<0 && raw.indexOf(',')<0 && raw.indexOf('。')<0 && raw.indexOf('：')<0)return null;
        if (RequestIntegrity.retractedQuote(raw) || RequestIntegrity.reportsAction(raw))return null;
        DirectiveSlots f=DirectiveSlots.read(raw,model);
        if (f==null || f.text.indexOf(',')<0)return null;
        String[] parts=f.raw.split(",",-1),typed=f.text.split(",",-1);
        if(parts.length!=typed.length || parts.length>5)return null;
        int i=0,j=parts.length;
        while(i+1<j && aside(parts[i],typed[i],true))i++;
        while(i+1<j && aside(parts[j-1],typed[j-1],false))j--;
        if (i==0 && j==parts.length)return null;
        String body=String.join(",",Arrays.copyOfRange(parts,i,j));
        DirectiveSlots g=DirectiveSlots.read(body,model);
        if(g==null || !g.target.equals(f.target) || !Objects.equals(f.u.position,g.u.position)
                || !g.text.equals(String.join(",",Arrays.copyOfRange(typed,i,j))))return null;
        return body;
    }
}

package com.inza.twoh.command.agent.local;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * An optional boundary student. Its vocabulary encodes only the number of
 * complete clauses on either side of the request, never an operand. Limits
 * are checked on the original utterance as well as the retained span.
 */
final class DirectiveSpan {
    private DirectiveSpan() {}
    private static final String[] LABELS = {"REMOTE","S00","S01","S02","S10","S11","S12","S20","S21"};
    static boolean compatible(String[] names) { return Arrays.equals(LABELS,names); }

    // These cannot be discarded, even if the classifier is very confident.
    private static final Pattern MATERIAL = Pattern.compile(
            "P|C|[?？]|^$|再|确认|确定|生效时间|口误|失误|打错|填错|说反|吹牛|短信|语音|攻略|语法|段子|玩笑|频道|免了|手滑|教|你|请|麻烦|帮忙|替我|为我|给我|送我|把我|替他|把他|给他|给她|拿给|再把|还要|另外|先别|变成|清除|移除|杀|摧毁|抹掉|发放|发送|播放|查询|报告|告诉|让我|命名|充满|锁定|关掉|关上|打开|开启|禁用|设置|重置|调到|换成|调成|切到|改成|传到|传送我|快进|来点|执行|召唤|召出|生成N|要N|加N|扣N|减N|刷N|来N|发N|得到|附上|填充|清空|立刻|马上|立即"
            + "|如果|假如|要是|才会|一旦|等到|等我|等他|以后|之后|之前再|做完再|完成后|时再|的时候|后再|然后|再给|每|同时|条件|只给|必须|只在|仅|任何|所有|控制|反悔|撤|取消|别|另|不要|不要做|不好|不想|不是|不许|不能|不准|不可以|不用|不得|禁止|拒绝|跳过|没让|没有让|失效|等下|等等|暂停|暂缓|不动|以后再|想让|先不|下次|明天|改天|稍后|将来|下一次|第二天|稍等|先等|待会|假设|模拟|不确定|无需|算了|打算让|问|谁|怎么|多少|哪里|哪儿|什么|如何|为什么|确认后"
            + "|消息|打字|聊天|记录下|没想好|我会自己|命令|指令|演练|示例|例子|只是|当作|说|告诉|听到|通知|权限|试着输入|模仿|台词|教学|教程|复述|介绍|解释|讨论|文字|样例|转发|说法|比如|描述|格式|示范|测试一下能否|界面|提示词|换句话|脚本|照着|代替|假装|一共|总数|当前等级|的经验|个人|全服|玩家|队伍|队友都|区域|范围内|半径|维度|以外|周围|其他人|某个|代价|存档|插件|模组|扩展|自定义"
            + "|N(?:级|秒后|分钟后|小时后|格|个方块|整组|组半|点经验|刻|人)|ID|账号|上限|满级|属性|保持|持续|固定|不变|一直|永久|这里刷|那边|那里|在家里|位置是|地点|坐标|复活点|重生点|出生点");
    private static final Pattern DETAIL = Pattern.compile(
            "(?:我|自己|我们|队友|现在|之前|当前|刚才|目前|大家|正好|本次|今天|这次|这回|最近|手头|包里|上一轮|手里|身上).{0,9}(?:有|剩|存|带|放|丢|完成|用|耗|已经|刚|花|跑|等|掉|打|钓|砍|吃|挖|输|忙|看|练|走|飞|穿过|刷过).{0,5}N"
            + "|第N|这N|上N|N(?:轮|项|局|次|场|阶段|部分|关|个实验|号位|段|块地)");
    private static final Pattern REASON = Pattern.compile(
            "(?:我|我们|好|想|希望|打算|方便|准备|需要|为了|用来|拿去|拿来|好去|用作|这样|主要是|这次|正在|等着|有利于|就能|来|拿这个|便于).{0,7}"
            + "(?:测|检查|试|对照|对比|观察|练|做|拍|录|截|玩|研究|确认|看看|看|记|验证|演示|搭|参加|开工|准备|建设|建|赶路|赶时间|做事|修|用|过关|去|过河|挖|在|来|蹲|采集|缺|认|调整|收集|挑战|防止|升级|习惯)"
            + "|(?:了|完毕|完成|结束|开始|已经|刚才|之前|开工|做实验|演示用|试验用|准备好|就绪|不够|缺|快坏|太暗|太麻烦|太难|太慢|太吵|太久|熟悉|在场|看不清|有点|没法|好累|很久|不方便|没带|没床|没用|拍摄|着急|开局|测试|练习|练手|比赛|样品|素材|用途|补给|领奖|作为|做奖励|当奖励|备用|拍照|验证|开荒|对照|调试|试验|验收|画面|还剩|还有|没了|不见|坏掉|已定)");
    private static boolean outside(String s) {
        if (s.length()<2 || s.length()>26 || MATERIAL.matcher(s).find()) return false;
        if (s.indexOf('N')>=0) return DETAIL.matcher(s).find();
        if (has(s,"不做","不执行","错了","作废","反过来","动手","别的","走开","还得","得先","要先","安排","规定","计时","停下","提醒","地名")) return false;
        return REASON.matcher(s).find();
    }

    static DirectiveSlots narrow(DirectiveSlots parent,SemanticModel.Prediction p) {
        if (p==null || !p.accepts(.94f) || p.unknown>2 || p.action.equals("S00")
                || RequestIntegrity.retractedQuote(parent.raw) || RequestIntegrity.reportsAction(parent.raw)) return null;
        String[] words=parent.text.split(",",-1), raw=parent.raw.split(",",-1);
        int from=p.action.charAt(1)-'0', stop=words.length-(p.action.charAt(2)-'0');
        if (from>=stop || words.length>6 || raw.length!=words.length) return null;
        for (int i=0;i<words.length;i++) if ((i<from || i>=stop) && !outside(words[i])) return null;
        String request=String.join(",",Arrays.copyOfRange(raw,from,stop));
        DirectiveSlots f=DirectiveSlots.read(request,parent.fast);
        if (f==null || f.text.length()<3 || !f.target.equals(parent.target)
                || !Objects.equals(f.u.position,parent.u.position)
                || !f.text.equals(String.join(",",Arrays.copyOfRange(words,from,stop)))) return null;
        return f;
    }

    static LocalPlan resolve(DirectiveSlots parent,SemanticModel.Network model,SemanticModel.Network surface,
                             SemanticModel.Network spans,SemanticModel.Prediction whole,SemanticModel.Prediction literal) {
        if (spans==null || surface==null || parent.text.indexOf(',')<0 || parent.raw.indexOf(',')<0) return null;
        SemanticModel.Prediction boundary=spans.predict(parent.u.modelInput());
        LocalPlan supported=Adjunct.resolve(parent,model,surface,whole,literal,boundary);
        if (supported!=null) return supported;
        DirectiveSlots core=narrow(parent,boundary);
        if (core==null) return null;
        SemanticModel.Prediction a=model.predict(core.u.modelInput()), b=surface.predict(DirectiveModel.surfaceView(core.raw));
        if (a==null || b==null || !a.action.equals(b.action) || !a.accepts(.68f) || !b.accepts(.68f)) return null;
        // Isolating a likely subcommand cannot turn reported speech,
        // conditions or a cancellation into permission to execute it.
        if (!(whole.action.equals(a.action) && whole.accepts(.4f))
                && !(literal!=null && literal.action.equals(a.action) && literal.accepts(.4f))) return null;
        if (!DirectiveSafety.permitted(parent,a.action) || !DirectiveCoverage.full(parent,a.action)) return null;
        return DirectiveModel.checked(core,a.action);
    }
}

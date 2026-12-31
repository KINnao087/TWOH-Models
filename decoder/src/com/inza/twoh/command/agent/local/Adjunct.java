package com.inza.twoh.command.agent.local;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A restrictive second interpretation of punctuation: admit only statements
 * of motivation or a completed observation next to a complete directive.
 * Not a general "keep the last clause" rule. Requires corroboration from
 * the whole utterance and keeps all the original subject and final checks.
 */
final class Adjunct {
    private Adjunct() {}
    private static final Pattern CONTROL = Pattern.compile(
            "P|C|备份|备好存档|以前|回忆|回放|原话|先|时才|才行|才可以|才让|才算|带附魔|光效|特殊|属性|前提|附带|效果要|必须|得带|想先|电话|语音|角色扮演|字幕|吹牛|吹M|对话|普通话|背诵|段子|字|念|开玩笑|打反|反着|错误|发错|操作失误|取消|作废|免了|撤|算了|手滑|怀疑|确定|犹豫|拒绝|报错|说|听|聊天|意思|发言|询|教|解释|示范|模拟|比如|例子|方法|用法|措辞|语法|提示|翻译|输入|演练|命令|指令|口令|复述|假装|假设|玩笑|学习|怎么|告诉|能否|是否|问题|想知道|记录|描述|讨论|想让|建议|咨询|示例|台词|小说|日志|句子|故事|数据包|自定义|专属|涉及|限制|插件|脚本|身份|你的|你|可以吗|么|吗|怎么办|啥|谁|如何|什么|多少|哪里|哪儿|先别|别|禁止|暂停执行|继续执行|只有|只给|仅|之后|次再|到时|之前再|等|过会|然后|再说|如果|假如|要是|届时|就去|再去|之后|完成后|结束后|以后|时候|必须|允许|核实|先做|检查完|已决定|规定|投票|或|但|条件|不让|一旦|确认后|下次再|下回|明天|稍后|再来|再给|再发|才会|并且|同时|接着|还有|另外|还要|顺便|受限|指示|[?？]"
            + "|需要你|请|麻烦|帮忙|给他|给我|给她|给队|把他|让我|让他|调到|改到|改成|改为|放到|加到|补到|分给|保留|不动|留下|转给|禁止|固定|循环|冻结|每|重复|设在|设定|装进|重生点|复活点|死亡|传送到|杀掉|击杀|杀死|传给|改名|删除|移除|还原|回滚|拿走|刷出|召唤|得到|加上|扣除|等级|赋予|送到|一起|穿上|永久|半径|周围|范围|全体|其他人|全服|所有人|选择|任意|随机|附近|维度|权限|执行|效果持续|时长|粒子|持续|必须|期限|掉落率|限制|倍数|批量|距离|坐标|位置|地点|当前值|背包里有|已经有|剩下|已有|原本有");
    private static final Pattern MOTIVE = Pattern.compile(
            "^(?:我|我们|咱们|本人|这次我|现在我|队友|大家|大伙儿?|我自己)?(?:想|准备|打算|好|正在|在|正打算|正准备|为了|方便|便于|拿来|用来|去|拿去|要去|得|刚好要|刚好|急着|待会要|急需|需要|接下来要|主要是|还在|正在忙着|想去|好去|要|正好要|得去|想要|免得|省得)(?:再|先|去|和他|跟他|给自己|好好|顶着|拿去|赶紧|有空|帮人)?"
            + "(?:建|种|做|造|搭|喂|录|看|练|试|测|摆|准备|验收|帮|演示|校准|对比|对照|修|捕|养|盖|赶|追|采|升级|防|铺|挖|打|观察|去|走|比较|找|回|带|钓|拍|备|装|展示|备货|吃|检查|过|换|跑|布置|躲|顶|囤|影响|损失|翻|完成|下矿|清点|赶路|运货|造|进|核对|研究|认|补货|弄|爬|用)");
    private static final Pattern COMPLETED = Pattern.compile(
            "^(?:(?:我|我们|玩家|大家|队友|这次|刚才|这回|训练|比赛|实验|活动|上一局|这关|上场|现在|今天|刚|刚刚|目前|这局|营地|家里)?[^,]{0,11})(?:已经|已|刚|刚刚|才|之前|终于|全|都|早就|全都)?"
            + "(?:上线|完工|交完|交了|做完|建成|布置完|好了|备好|准备好|空了|完成|备齐|准备就绪|录完|拍完|结束|没了|进入|用完|坏了|爆了|没床|不足|拿好|吃完|重新进服|看不清|太慢|太远|太暗|太难|太麻烦|不够|赢了|到位|清空了|没带|跑完|回来|累了|交接|摆好|建好|定好|进服|搭好|就绪|试完|快坏|放完|失手|备货|刚到|挡住了|没赶上|还缺|装修中|布置好|喝混了|挖完|掉队了|来过|完毕|没拿到|断了|满了|不方便|没时间|已经录完|喝错了|暂停了|换了|站稳了|进场了|看腻了|来过了|太费劲|用光|拿完|装好)(?:了|啦|啊|呢|咯|着)?$");
    private static final Pattern GOAL = Pattern.compile(
            "(?:比赛|试用|录制|测试|试验|练习|任务|挑战|素材|展区|装备|奖品|奖池|下矿|营地|房子|地图|对战|副本|联机|开荒|新人|补给|工程|食物|校准|队伍|物资|合照|进度|建筑|镜头|对比|效果|试镜|关卡|材料|通道|样品|救急|施工|集合|交易|游戏|跑酷|探险|通关)(?:用|用的|要用|用得上|赶着用|急用|备用|得用|用完了|在进行|要开始了|开始了|结束了|就要开始了|刚开始|已经开始了|刚刚结束)$");
    private static final Pattern DISC = Pattern.compile("(?:这|上|前|下|那|第)N(?:场|关|轮|次|回|局|把|天|段)|N(?:趟|致|番|阵子|会儿|遍|道工序|张照片|下子|份补给|段视频)");
    private static final Pattern DENIAL = Pattern.compile("不(?!够|便|方便|足|清|小心|见|太|好用|好走|想再跑)|没(?!带|有床|床|用|拿到|赶上|了|时间|备|吃|做|准备好)");
    private static boolean optional(String s,String original) {
        if (s.length()<3 || s.length()>23 || CONTROL.matcher(s).find() || DENIAL.matcher(s).find()) return false;
        if (s.contains("N") && DISC.matcher(s).replaceAll("").contains("N")) return false;
        if (has(original,"不需要","对不起","不要","后再","再操作","这句话","看效果就好","我写","不确定","输错","不算","没准备好","先停止","指令","教程","口头","开玩笑","机器人","我说","转述","不必","别","角色扮演","发一下","保持","传出去","就是玩","计划让")) return false;
        if (s.matches("(?:我|这次|这次我|这回|这回我)?(?:想看|看|想见见|观察|来看|要看|看看)[IM](?:了|呢|的表现)?")) return true;
        return MOTIVE.matcher(s).find() || GOAL.matcher(s).find() || COMPLETED.matcher(s).matches();
    }
    static LocalPlan resolve(DirectiveSlots f, SemanticModel.Network typed, SemanticModel.Network surface,
                             SemanticModel.Prediction t,SemanticModel.Prediction l,SemanticModel.Prediction boundary) {
        if (l==null || f.raw.indexOf(',')<0 || f.text.indexOf(',')<0 || RequestIntegrity.retractedQuote(f.raw)) return null;
        String[] parts=f.text.split(",",-1), original=f.raw.split(",",-1);
        if (parts.length!=original.length || parts.length>5) return null;
        int begin=0,end=parts.length;
        while(begin+1<end && optional(parts[begin],original[begin]))begin++;
        while(end>begin+1 && optional(parts[end-1],original[end-1]))end--;
        if (begin==0 && end==parts.length) return null;
        boolean agreed=t.action.equals(l.action) && t.accepts(.60f) && l.accepts(.60f);
        boolean supported=boundary!=null && boundary.accepts(.88f)
                && boundary.action.equals("S"+begin+(parts.length-end));
        if (!agreed && !supported) return null;
        String inner=String.join(",",Arrays.copyOfRange(original,begin,end));
        DirectiveSlots g=DirectiveSlots.read(inner,f.fast);
        if (g==null || g.text.length()<3 || !g.target.equals(f.target)
                || !Objects.equals(g.u.position,f.u.position)
                || !g.text.equals(String.join(",",Arrays.copyOfRange(parts,begin,end)))) return null;
        SemanticModel.Prediction a=typed.predict(g.u.modelInput()),b=surface.predict(DirectiveModel.surfaceView(g.raw));
        if (a==null || b==null) return null;
        String action=null;
        if (a.action.equals(t.action) && a.accepts(.50f) && t.accepts(.52f)) action=a.action;
        if (b.action.equals(l.action) && b.accepts(.50f) && l.accepts(.52f)) {
            if(action!=null && !action.equals(b.action))return null;
            action=b.action;
        }
        if (action==null || !agreed && !a.action.equals(b.action))return null;
        return DirectiveModel.checked(g,action);
    }
}

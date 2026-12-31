package com.inza.twoh.command.agent.local;

import java.util.Objects;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Distinguish a completed observation or explanation from an instruction.
 * Only boundary clauses may be detached; never truncate a raw slot or
 * manufacture a request. A timed, indirect or imperatively phrased side
 * clause is part of the intent, so it cannot be dropped.
 */
final class ClauseFrame {
    private ClauseFrame() {}
    private static final Pattern PROTECTED=Pattern.compile(
            "P|C|[?？]|[每谁再]|时候|时$|一瞬|那刻|以后|上次|模板|台词|复制|唱歌|模仿|语音|字幕|剧本|普通话|文本|这串|段子|朗读|操作|复述|提示框|提示词|听到|看到|攻略|记录|消息|字|聊天|打错|我是看|回忆|之前|还要看|已经做|如果|要是|除非|要等|一旦|当我|的时候|之后|再(?:给|把|改|调|切|做|传|说|刷|加|发|开|关)|每次|先做|前提|条件|需要先|先要|一边|之前先|执行前|执行后|(?<!刚)才|听见|收到|禁止|不能|不准|不该|不得|无需|还想|也想|也要|还有|还得再|另外|或者|同时|接着|请|听说|说话|他说|她说|让我|替我|帮我|替你|帮忙|等我|等到|现在不要|等下|下一步|你|改天|还没准备好|明天|稍后|过会|不需要|先别|别做|别给|先不|不同意|不要|作废|撤回|废弃|取消|放弃|撤销|没想好|不执行|不想执行|暂缓|稍等|照办|停手|反悔|设想|仅供|练习打字|假设|假如|举例|例子|假装|语法|讨论|打算让|的话|想象|指令|命令|照着|处理完|模组|自定义|插件|服务器|限制|上限|职业|问|确认后|同意后|准备好了再|名字|谁|哪个|是否|会不会|怎么样|有没有|手动|报给|转交|只要|很多人|所有人|先等|下一次|之前的|之后的|同上");
    private static final Pattern REQUEST=Pattern.compile(
            "把我|把他|给我(?!的)|直接给|发给|塞给|递给|获得|召唤|刷出|生成(?:N|[IM]|个)|来N|传送(?!门)|瞬移|挪到|给N|补发|下发|击杀|杀死|清掉|清除|移除|解除|清空(?!了$)|启用|打开|关掉|关闭|设置|切换|设为|设成|改成|改为|换到|调到|加上|送到|执行|帮助|先来个|设定|修改|安排好|更改|得到|奖励N|经验值|等级|药效|坐标为|附上|开启|开关|恢复正常|消失|拿走|循环|重置|重生点|复活点|调整到");
    private static final Pattern QUANTITY=Pattern.compile(
            "N(?:级|秒|分钟|分N|小时|格|个方块|刻|组|点经验|点数|双|把|只|头|名|个[IMSH]|个玩家|件I|条[IM]|次执行|份I|份M|[IMSH])|半组|S效果|S状态");
    private static final Pattern OBSERVED=Pattern.compile(
            ".{1,16}(?:太暗了?|黑了|太难了?|太远了?|合适|能落脚|合适了|正好|够大|不够|不够用|坏了|来了|没有了|没了|太久了|刚好|太慢|缺人|少个人|不见了|断了|走错了|不错|在等|满了|已定|就绪了?|空着|空好了|腾好了|齐了|到了|登录了|进服了|回来了|掉线了|回档了|定了|结束了|完成了|完事了|开始了|算好了|领完了|清空了|站好了|修好了|准备好了|还没发完|开始|要开始了|用完了|准备完毕|太麻烦了|已经备好|挑好了|试过了|对准我了|领好了|刚修好|补给|刚好在这里|不方便|选好了|我得赶路|有点累|出发了|合适了|适合复活|合适复活|太危险了|需要复原|准备完成|已经弄好|太烦了|没床了|没带床|天黑了|烦死了|耽误时间|我不想跑|麻烦死了|这局输了|刚才输了|够安全|够用了|练习用|演示用|付清了|已就位|坏掉了|已结束|失败了|录完了|效果不好|不够亮|要开始|看不清|需要对比|要复原|场地很大|场地空着|刚才掉了|过不去|很安全|不能用|算错了|划好了|已确认|已经确认|走完了|取货了|收货了|领奖了|分配好了|太吵了|用光了|还没发|已经到位|确认完了|太轻松了|太简单了|布置好了|挤满了|太刺眼了|都到齐了|很烦|看腻了|听腻了)");
    private static final Pattern MOTIVE=Pattern.compile(
            "(?:我|我们|咱们|我自己|我本人|我这边|现在我|这次我|这次|这回|本次|今天我|我现在|这局|这一局|这边|为|为了|用来|拿来|拿去|这是为了|方便|好去|原因是|这回我|我还|我得){0,2}"
            + "(?:准备|正在|要|正要|得|还要|来|在|打算|想要|想|想要去|去|是|想试着|试着|需要|正准备|刚|刚刚|已经|好|刚才|需要先|又|打算去|还得|本人|这边|自己|现在){0,3}"
            + "(?:录|拍|验证|观察|准备|比较|试验|试试|试下|测试|做|实验|对比|检查|看一下|开荒|截图|研究|搭|展示|演示|修理|复原|挖|生存|等着|建设|修|造|盖|打怪|挑战|战斗|开局|跑|修复|玩|纪念|打算|教学|看看|见识|赶路|开工|测|调整镜头|计时|看下|探路|进|学|重新|校验|重现|试|想看|听|拍摄|合成|钓|观看|数|练习|准备用|开了|探索|配|做个|搭建|准备出发|站在|爬|腾|带|建筑|核对|收集|比较|钓鱼|试音|损失|整理|蹲|采集|开会|开始|布置|对照|开播|观察|骑|升级|营建|守|补货|练习|调整视角).{0,14}");
    private static final Pattern PERSONAL=Pattern.compile(
            "^(?:我|我们|我自己|我这边|这边|这回我|这次我|今天我|咱们|为|为了|用来|拿来|这是为了|方便|好去|原因是|想|刚才|我刚|准备|要去|打算|怕|不想|要录|要拍|要看|要做|要测|再试|刚从)");
    private static final Pattern INCIDENTAL=Pattern.compile(
            "^(?:我(?:不想让|怕|不想|担心|害怕|刚才|不希望)|刚才|想)(?:手滑|影响|弄坏|丢|输|把|误伤|掉|玩得|有点风险|破坏|不小心|拆|绕路|走太远|来不及|看不见|摔死|被|再跑).{0,12}$"
            + "|^(?:第N|这N|上N|下N|剩下N|最后N|又N|新N)(?:个|批|份|轮|局)(?:是|留给|的|先|补给|物资|已经|领|到|名单|分|按|由|轮|要|我|还|不|拿|准备|刚|都).{0,12}$"
            + "|^(?:这是|这回是|这是我|这一次|这回|现在|这次|本次)(?:是)?(?:实验|做测试|做个实验|测试|对比|教学|演示|生存|比赛|测一下|测测|验证|补给|领物资|录像|给队友的|给自己的|准备|用来|跟拍|按名单|确定|单人|领取|拍|开局|挑战|对照|模拟|看实体|玩|只测|算作|作为|重做|为了).{0,10}$");
    // A factual count about the speaker's inventory or recent activity
    // cannot supply an argument for teleport, experience or a world command.
    private static final Pattern OBSERVATION=Pattern.compile(
            "(?:我(?:这边|身上|包里|的背包里|背包里|现在|自己|手边)?(?:还有|还剩|有|只剩)|(?:我)?刚(?:才|刚)?(?:钓|砍|跑|挖|用|走|等|看|采|飞|刷)了)"
            + "N(?:(?:根|个|块|条|只|棵|把|瓶|颗|支|组|面)(?:[IM]|树|木头|鱼|东西|花|石头)|分钟|秒|小时)(?:了)?");
    static boolean annotation(String part) {
        if (OBSERVATION.matcher(part).matches() || part.matches("(?:测(?:一?下|试)?|观察|测试一下)(?:饱食度|饥饿值|视野|视角|声音|画面|药水效果|屏幕变化)")
                || part.matches("(?:我|我们)?(?:等下|等会儿?|待会儿?)(?:准备|还要|得|要)(?:耕地|睡觉|挖矿|赶路|种地|出海|建房|探险)")) return true;
        if (part.isEmpty() || part.length()>22 || PROTECTED.matcher(part).find()
                || REQUEST.matcher(part).find() || QUANTITY.matcher(part).find()) return false;
        if (has(part,"不做","不打算","不希望","不想") && has(part,"动","运行","操作","发","改","开","停","加","减","扔","传","去掉","使用")) return false;
        if (OBSERVED.matcher(part).matches() && !has(part,"不算","不对","算了","之前","说","未经","别","我错了","发错","给错","打错","反悔","可以了","放弃")) return true;
        if (INCIDENTAL.matcher(part).matches()) return true;
        return PERSONAL.matcher(part).find() && MOTIVE.matcher(part).matches()
                && !has(part,"想确认","有条件","看能","想知道","不一定","照做","还在想","生效","想好","试着输入","学习怎么","跟着我","谁","提醒","喊","提问","转述","怎么写","复读","说","文字","这句","发送消息","翻译","执行","能帮","玩家都","记录下");
    }

    static DirectiveSlots core(DirectiveSlots f) {
        if (RequestIntegrity.retractedQuote(f.raw) || RequestIntegrity.reportsAction(f.raw) || PersonalAside.describesOperation(f.raw)) return f;
        if (f.text.indexOf(',')<0 || f.raw.indexOf(',')<0) return f;
        String[] form=f.text.split(",",-1), raw=f.raw.split(",",-1);
        if (form.length!=raw.length || form.length>6) return f;
        int a=0,b=form.length;
        while (a+1<b && annotation(form[a])) a++;
        while (a+1<b && annotation(form[b-1])) b--;
        if (a==0 && b==form.length) return f;
        StringBuilder q=new StringBuilder(),m=new StringBuilder();
        for (int i=a;i<b;i++) {
            if (i>a) { q.append(','); m.append(','); }
            q.append(raw[i]); m.append(form[i]);
        }
        DirectiveSlots core=DirectiveSlots.read(q.toString(),f.fast);
        if (core==null || !core.target.equals(f.target) || !Objects.equals(f.u.position,core.u.position)
                || !core.text.contentEquals(m) || core.text.length()<3) return f;
        return core;
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Speech around an already compiled instruction. A frame is either a
 * positive commitment, an aside, or only meaningful with an independent
 * commitment. Never treat "unknown" as mere filler. Keep the language
 * of these spans separate from the verbs/operands that change a world.
 */
final class SpeechAct {
    private SpeechAct(){}
    private static final int UNKNOWN=-1, NEUTRAL=0, ACTIVE=1, ASIDE=2, NEEDS_ACTION=4;
    private static final String PARTICLES="的 个 一 一次 一下 一回 一遍 一点 这 这个 它 事 事情 话 句 条 回 次 件 这件 这条 这句 这回 这次 这段 这件事 这个事 这事 那个 这么 这样 我 我们 这边 我这边 我本人 你 您 吧 哈 呀 啊 哦 啦 就 就在 啦 就行 就好 就够了 呗 呢 了 的 嘛 谢谢 谢了 多谢 来";
    private static final String DIRECT="请 麻烦 帮我 帮忙 帮个忙 给我 为我 替我 劳驾 辛苦 劳烦 辛苦了 交给 交给你 只要 还是 先 要 该 能够 确实 想要 想 想让 让 要求 叫 希望 真 真正 真实 认真 正式 真心 真的 真是 的确 来真的 当真 认真地 亲自 是 打算 一定 得 才 来 实际 真要 需要 尽管 放心 只 只管";
    private static final String URGENCY="这就 即刻 立刻 马上 立即 立马 赶快 现在 此刻 开始 当场 直接 赶紧 眼下 目前 当下 就地 赶忙 忙完 接着 继续 这会儿 优先 尽快 马上就 快点 快 立即 当即 赶紧地";
    private static final String SPEECH="正式 指令 请求 命令 动作 行动 操作 任务 要求 内容 语音 说 说的 原话 话 通知 刚说的 刚才的 我说的 听到的 收到的 发的 给你的 上面 下面 以上 这一句 这一条 刚刚说的 刚才说的 文字 这一点 正事 决定";
    private static final String VERBS="办 干 做 动手 执行 行动 照办 照做 开工 做事 操作 实操 办妥 处理 办好 干活 开始 办理 采用 进行 动起来 运行 动真格 真做 落实 搞定 搞 兑现 实现 应用 生效 出手 下手 搞起来 做起来 完成 弄 照 依 按 按照 照着 依照 以 为准 着 说定 说准 说好 说干就干 听 说了算 当真";
    private static final PhraseCover POSITIVE=new PhraseCover(PARTICLES,DIRECT,URGENCY,SPEECH,VERBS,
            "按原样 原样 照原样 听见 听到 按着 现在就 从 开始 按原话 做到 按要求 亲口 亲手 希望 最后 最终 决定 讲定 认准 作准 同意 授权 强调 在游戏里 游戏中 在游戏中 在游戏内 拜托 特地 确认了 说的是 这就 开干 真干 按说的 认定");
    private static final Pattern PERFORM=Pattern.compile(
            "(?:请|麻烦|辛苦|替我|给我|就|赶紧|你|您|让你|继续|接着|现在|立即|立刻|马上|直接|照|这次|这回|这就|先|开始|尽快|真|实际|正式|要|想|帮我|得|要求|动手|当场|当即|照原话|开始)(?:来|去|先|亲自|给我|马上|立即|动手|实际|真的|帮我|就|直接|照|照着|真|正式|在游戏里|按要求|立刻|当场|现在|动手){0,3}"
            + "(?:来真的|落实|行动|操作|办|做|执行|干|处理|动手|搞定|生效|开始|办好|弄|开工|开干|出手|实现|提交|采取行动|实操|照办|照做|用上|兑现)"
            + "|(?:照办|照做|按原话办|就这么办|说干就干|想来想去还是做|听到这句就|想让你|就按.{0,5}为准|真要你|确实要你|我说的是现在|想要你|这就动手)");
    private static final Pattern BAD_SUBJECT=Pattern.compile(
            "我(?:会|来|要来|去|刚|刚刚|正|已经|自己|马上|现在就|这就|亲自|亲手|打算|负责)(?:办|动手|执行|做|处理|操作|照|弄|干|亲自)|我说你|你说|告诉我|你想|我说的指令是|说要|照着念|我听|授予|别人");
    private static final String NOW="(?:现在|立刻|马上|当场|这就|眼下|先|就|立即|当即|直接|赶紧|接着|继续|快点|请|动手|此刻)";
    private static final Pattern URGE=Pattern.compile(NOW+"{1,3}$");
    private static final Pattern CURRENT=Pattern.compile(
            "(?:这(?:个|件事|件|次|回|条|句|事)?|我|请|麻烦|先|就|那|我现在|已经|这次我|这个事|你){0,4}"
            + "(?:不用|不必|别|不要|无需|不需要|不用再|别再|不打算|不想|不用先|不要再|不再|不必再|没必要|用不着)"
            + "(?:继续|再|给我|特意|先|为了我|额外|另外|特地|一直|以后|明天|下次|再来){0,2}"
            + "(?:等(?:到|着|待)?(?:我|大家|别人|他|她|咱们|队友|我这边|到|别的事|其他事|那边|下|明天|下次|以后|开场|开赛|准备)[\\p{IsHan}]{0,7}"
            + "|管(?:我|他|她|天气|大家|时间|这里|队友|别人|环境|旁边|附近|其他|位置|那边)[\\p{IsHan}]{0,7}"
            + "|管|等待|挂起|迟疑|暂停|中断|停下|等|停|犹豫|耽误|拖延|推后|推迟|推到.{1,5}|放到.{1,5}|延后|留到.{1,5}|留着|再确认|延迟|口述|问我|磨蹭|光解释|再问|解释|演示|请示|拖到.{1,5}|假设|讲解|只说|光说|说了再做|继续等)"
            + "(?:了|啊|啦|吧|呢|哦|就好){0,2}");
    private static final Pattern DENIED=Pattern.compile(
            "(?:谁|什么|怎么|之后|以前|以后再|稍后再|提醒|别|不|没|还没|撤|取消|等我说|前先|再看|保留|要先|帮我|用我|就不能|就要|反悔|停手|先做|放弃|除非|之后再|再来|才做|说停|等等|再问|等我允许)");
    private static final Pattern MARKED=Pattern.compile(
            "(?:[\\p{IsHan}]{0,5})(?:已经|刚才|刚|刚刚|总算|终于|刚好|早就|都|我刚|现在|我已经|全都|全部|已经都)?"
            + "(?:好了|都好了|准备好|忙完|干完|说完|设置好|搞定|定好|确认好|调好|办好|选好|决定好|交代好|弄好|腾出手|准备就绪|说清楚|说明白|说对|按好|登录|复活|开始|结束|完成|打完|过了|没问题|齐了|就位|就绪|恢复|通过|成功|学会|到位|开了|开好|退出|试完|熟悉|知道|明白|懂了|可以开始|到点|到时间|回来|到齐|看完|查过|到此为止|过关|备好|做好|解除|处理完)"
            + "(?:了|啦|哦|呀|啊|的|呢|吧|完毕|菜单|设置|怎么选|这次|现在|这边|时间|游戏|世界|界面|条件|操作|测试|准备|游戏了|了吧){0,3}");
    private static final Pattern FINISHED=Pattern.compile(
            "^(?:我的?|我这边|当前|这回|这次|游戏|我们|这里|大家|现在|刚才|刚|条件|语音|麦克风|操作|等待|确认|时间|准备|倒计时|区块|刚刚|之前|刚才那件事|前面|刚才的|最后|已经|都|全员|队友|大家|测试|示范|演示|排练|练习|试讲|试音|命令|指令|设置|原来|比赛|任务|事情|步骤|准备工作|状态|流程|刚才的事|这个|登录|一切|这局|这个档|上场|这关|上一局|可以|开局|这边|说|轮到|到点|到时间|时机|条件|前置|等待时间|上一个|刚才的事)");
    private static final Pattern DISCOURSE=Pattern.compile(
            "(?:我来|我|请|请你|听|你听|麻烦|你|这回|我先|现在|刚才|给你|先|刚|这次|这是|这条|上面|下面|我这次|正式|听我){0,4}"
            + "(?:说|说起|说到|下达|提|提个|提个小|发|提出|发出|交代|讲|听|听好|听听|宣布|下|强调|是|就说|想做|做|打个|下个|喊|说个|说句|补充|确认|给|发话)"
            + "(?:这条|个|实际的|一个|这个|我的|一条|一句|这句|大概|具体的|具体的要求|正式|具体|实际|实际的|新的|小|一下|这儿|这件事|这点|这个事|件|现在|最后|当前|我要的|刚才的|真话|给你的|是给你的|点|自己的){0,3}"
            + "(?:语音|请求|要求|要求了|通知|内容|消息|声音|指令|命令|操作|决定|任务|想法|事情|动作|实话|记录|说明|需求|真格的|正事|开始|话|这句话|就是|想法|的|呀|了|啊|吧|哈){0,3}");
    private static final Pattern MY_PART=Pattern.compile(
            "(?:[\\p{IsHan}]{1,10})(?:由|归|交给|给)?我(?:本人|自己|来|亲自|单独|会|来负责|负责|主动|去){1,3}"
            + "(?:做|记|负责|记录|选择|整理|决定|完成|写|清点|核对|拿|确认|选|算|判断|处理|搞定|盯|看|检查|跑|管|看着|备|量|想|修|带|安排|办|测|收|盖|打理|写下来|收拾|检查完|管理)?(?:就行|起来|好了|下来|一下|就好|吧|哦|啦)?"
            + "|我(?:自己|亲自|会|这边|一个人|单独|来|再|随后|之后|待会儿|去){1,4}(?:写|确认|检查|去看|收拾|测|核对|考察|算|看看|清点|算算|看|管|安排|负责|记|记录|盯|研究|找|选择)[\\p{IsHan}]{1,10}");
    private static final Pattern MY_COMMAND=Pattern.compile(
            "(?:这句|这条|执行|操作|动手|按键|怎么做|命令|指令|这事|这个|这件|它|分开|首先|这边要|事情我|它我|还没|别|这一步|说|问|条件|需要|必须|以前|之后|提前|那就|决定好了|等我|你|要求|当前任务|这个任务|发生|要是|要先|先去|先让|会再|就能|先做)");
    private static final Pattern IMPERATIVE=Pattern.compile(
            "(?:请|来|动手|直接|现在|快|就|立刻|赶紧|你|继续|马上|接着|先|麻烦|正式|真的|真|眼下|可以|我让你|麻烦你|帮我|我说|就按|我需要|我要求|只管|给我){1,5}"
            + "(?:做|办|来|动手|处理|执行|操作|照办|落实|生效|动起来|办事|弄|干|开始|上|照做|来吧|动真格|开工|行动)(?:吧|了|啊|就行|就好|哦|呢|呀|啦|立刻|一下|好|这件事|这件|这个|这条|这句|它){0,2}$");
    static int classify(String s,boolean prefix) {
        if(s.isEmpty() || s.length()>22 || has(s,"过后","那一刻","才执行","之后再","不算","算了","别动手","我要先","前先","完再","前再","不急","先把","等我说","请先","不该","到时候","又要","以后再","假装","再把","问我再","再决定"))return UNKNOWN;
        if(PERFORM.matcher(s).find() && POSITIVE.covers(s) && !BAD_SUBJECT.matcher(s).find()
                && !has(s,"刚才说的","我说你","听到的","上面的条","你先确认","我来","上面这句"))return ACTIVE;
        boolean withAct=false;
        Matcher go=IMPERATIVE.matcher(s);
        if(go.find() && go.start()>0) {
            withAct=true;
            s=s.substring(0,go.start());
        }
        Matcher tail=URGE.matcher(s);
        boolean urging=tail.find();
        if(urging && tail.start()>0)s=s.substring(0,tail.start());
        if(CURRENT.matcher(s).matches()) {
            int k=Math.max(s.indexOf('不'),s.indexOf('别'));
            if(k<0 || DENIED.matcher(s.substring(k+1)).find())return UNKNOWN;
            return withAct || urging && prefix?ACTIVE:ASIDE;
        }
        if(MY_PART.matcher(s).matches() && !MY_COMMAND.matcher(s).find())
            return withAct || urging && prefix ? ACTIVE:ASIDE;
        if(has(s,"别","还没","以后","再等","只是","听说","先前说","之前说","不","没说","没想","没做","没准备","之前的指令","等我","需要","玩家","假如","如果","再说","当作","学会这个","听见","打字","模拟","但是","还是","怎么样","如何","什么时候","之前","那句","先检查","再看看","我怎么","我做","我自己","这次的要求是","我要你先","条件是","才会"))return UNKNOWN;
        if(s.endsWith("时") || s.endsWith("后") || s.endsWith("前"))return UNKNOWN;
        if(MARKED.matcher(s).matches() && FINISHED.matcher(s).find()
                && !has(s,"我在","刚才说","我一","准备开始","会说","我打算","答案","我想","我也想","我来办","我在唱","我在念","我刚刚学","一旦","来之前","开关","要是","就得","明天","等了"))
            return withAct || urging?ACTIVE:ASIDE;
        if(DISCOURSE.matcher(s).matches())return withAct?ACTIVE:NEEDS_ACTION;
        return UNKNOWN;
    }
}

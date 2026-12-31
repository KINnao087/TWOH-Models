package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Whole-turn obligations that a valid Brigadier command alone cannot prove. */
final class ArgumentScope {
    private ArgumentScope() {}
    // A named participant in a description is not necessarily the recipient.
    // "给 X 带路的那位" is not X, and is certainly not @s either.
    private static final Pattern SPECIFIED=Pattern.compile("(?:这个|那个|这位|那位)?(?:玩家名是|玩家名为|玩家名字是|玩家|名是|名字是|叫做|叫|名叫|名为|名称为|ID为|id为)(?:叫做|名叫|叫)?[a-zA-Z_0-9]{1,16}(?:的)?(?:那个人|这位玩家|那位玩家|那个玩家|这个玩家|玩家|那位|这位|这个人|的人|那人|这人)?");
    private static final Pattern UNBOUND=Pattern.compile(
            "(?:这|那|哪|刚才那|上次那|前面那|后面那|最后那|队首那|队尾那)(?:个|名|一位|位|一名|个人|些|一群)(?:[\\p{IsHan}a-zA-Z_0-9]{1,15}的(?:玩家|队员|新人|人(?!物)|队友|朋友|伙伴|家伙|新手|成员))"
            + "|(?:下矿|挖矿|带路|帮忙|做任务|带队|进服|上线|来这里|死掉|复活|掉线|最后到|获胜|看守|跟着|看着|站着|打怪|种地|修房子|战斗|守门|领队|盖房|站岗|组队)(?:了|过)?(?:的)?(?:那个人|那人|那位|那个玩家|那名玩家|那一个|这位|这人|这个人|那队友|那家伙|那名|那小子|那个新手)"
            + "|(?:那人|那家伙|那位|队尾那位|队首那位|队伍最后一位|那个玩家|那个人|带队的人|队长|给我带路的|跟着我的|排第一的|刚上线的人|某位玩家)(?:的|传|送|到|进|身上|换|想|要|把|玩|拿|加|去|给|设|拉|上|清|改|获|手|回|脚下|切|这边|那里|当前位置|当前|现在|[。!,:]|$)"
            + "|(?:的是|把|将|给|让|帮|替|为|叫|传|设置|到|跟随|找|和)(?:刚刚|刚才|刚|以前|之前|上次|上回|上局|上把|前面|旁边|身边|队尾|队首|当前|正在|那个|那位|负责|一直|离我|距离|帮我|跟我|我旁边|我身边).{0,15}(?:的那位|的那人|的那名|的人(?!物|气)|那个人|的队员|的玩家|的队友|的伙伴|的朋友|的新手|的新人|的那家伙|那位玩家)(?![a-zA-Z_0-9])");
    private static final Pattern SEPARATE=Pattern.compile(
            "(?<=.)(?<!一)(?<!合)(?:并|并且|还要|接着|然后|此外|同时|顺便|之后|以后|另外|随后|执行完|最后再)(?:再|请|就|把它|把东西|帮我|自动|替我|给我|也|你){0,3}"
            + "(?:清掉|清空|清除|关掉|打开|还原|恢复|传送|移除|发给|加上|召唤|击杀|生成|附魔|添加|调成|切换|拿走|退回|带走|放回|带回|送回|归还|换回|收回|给玩家|标记|标好)"
            + "|用完(?:就|之后|后)?(?:把它|再|给我|请|帮我|自动|记得){0,3}(?:放回|带走|归还|拿走|还|送回|收回|复原|恢复|取消|销毁)");
    private static final Pattern EXTRA=Pattern.compile(
            "(?:完|结束|弄好|完以后|之后|完后|以后|放完|走完|好了|接下来|还|再|同时|而且|然后|另外|顺手|顺便|并且|还要|还得|也要|也得|再帮我|用完|连带|都要|也|接着|并)(?:请|要|先|再|还|就|得|给我|帮我|记得|顺便|同时|你|将|把|自动|替我){0,4}"
            + "(?:标记|标好|标出|标一下|清点|整理|排好|排序|整齐|分类|分好|摆好|放回|送回|回收|归还|交还|告知|告诉|报告|分配|卖出|拆分|汇报|列出|列个|列一下|修好|修复|查出|查询|统计|核对|画个|画出|找出来|选出|记录|截图|保存|恢复原|还原|盖好|造一个|更新|报数)"
            + "|(?:还|同时|另外|顺便|再|并且|也|再顺便)(?:要|得|请|帮我|务必|给我|你|记得|再|随后|替我){0,3}把.{1,18}(?:收回|整理|修好|备份|保存|关掉|关上|打开|开启|收好|放回|还原|改回|恢复|返还|清理|挖掉|删掉|带走|移走|送回|修复|记录|清空|带上|存到)"
            + "|(?:[。,!;:]|然后|顺便)(?:请你|还得|也把|再把|要把|也要|顺便把|把).{1,16}(?:也|一并|自动|同时|按种类|全部给我)(?:关掉|关闭|开[启关]|打开|启用|禁用|查|报告|排列|整理|分类|分|补|加|拿|清理|保存)"
            + "|(?:剩余|其余|时间|时长|别的|其他|材料|额外|背包|物品栏|内容|物品|人数|信息|等级|效果|状态).{0,12}(?:列个表|列出来|生成表|列一下|发个列表|也查出|给我排序|给我列出|做个统计|自动排|自动整理|自动存|自动补齐|也要查|统计出|查一下|再告诉我)"
            + "|(?:保留|继承|沿用|保持|不失去)(?:之前|原先|原本|原来|刚才|上次|上一个|原|上一|旧)(?:游戏)?(?:模式|存档|设置|装备|难度|游戏|角色|职业)(?:下|里|中)?的(?:飞行|装备|能力|权限|功能|血量|效果|特性|属性)");
    private static final Pattern RESTRICTED=Pattern.compile(
            "(?:只|仅|专门)(?:发到|改|改变|调|加|给|设置|影响|限制|让|调整|为|针对)(?:我|他|某|你|指定|这个|那个)(?:这个人|自己|个人|一个人|这边|这儿|这里|的客户端|所在的|当前的|一个玩家|的游戏画面|的客户端|的维度|的屏幕|的世界|的区块)(?:的时钟|的时间|的天|的难度|的昼夜|的天气|变天|看到|生效|有效|使用|显示|下雨|更新|改变)"
            + "|(?:只在|只影响|仅在|仅限|限制在|排除|除了|不包括|不能影响|只让|只能让|只有).{0,14}(?:里的玩家|围墙内|内生效|的范围|的玩家|的人|那几位|的客户端|的天气|的时钟|一个人看到|看到变化|发生变化|受到影响|区域内|范围内|附近生效|的画面|看得见|的村庄)"
            + "|(?:才|否则不|不然不)(?:可以|会|能|准|让|有)?(?:算数|算话|作数|算完成|算成功|算生效|算有效|能执行|允许生效|有效|给我|触发|生效|去做|动手|允许执行)"
            + "|(?:只|只要|只用|只想|只是|就|光|就想)(?:请|替我|给我|帮我|帮忙|帮|想|你|让你|要你|问|想请你|用){0,3}(?:判断|解答|告诉我|回答|分析|估算|解释|说明|介绍|说说|检查一下|看看能否|看看可不可以|帮我算|帮我查)"
            + "|(?:需要|要用|占用|得用|能有|要求|最小|要留|要准备|需要准备|占|得有|花费|能带来|能达到|给出|用|要花)(?:多少|多大|多久|多长|几秒|几格|多高|多远|几块|多宽)(?:的|个|块|空地|地方|场地|材料|时间|空间|经验|等级|金币|代价|成本|钱|范围|大小|位置|格|区域|经验值|地皮|距离|[?？]|$)");
    private static final Pattern SUBTASK=Pattern.compile(
            "(?:[,。:;!])(?:还|再|另外|顺手|顺便|同时|然后|接着|也|额外)(?:请|要|得|帮我|给我|替我|你也|你|再){0,3}"
            + "(?:给我|送我|发我|递我|加上|给他|给她|给自己|给玩家|来|给|送|拿|发|补)(?:来|加|拿|补|发|点|个)?(?:[0-9零一二两三四五六七八九十百千万]+)(?:份|件|个(?!游戏|经验|小时|刻|钟头)|本|把|块|张|枚|颗|瓶|组|桶|条|套)");
    // "只告诉我" asks for an explanation; "别只告诉我" negates
    // that limitation, but only with a separate immediate request.
    private static final Pattern MORE_THAN_WORDS=Pattern.compile(
            "^(?:请|你|请你)?(?:别光|别只|不要光|不要只|不只是)(?:给我|帮我)?(?:解释|分析|念|告诉我|说|读|口述|给命令|给指令|发命令|说说)(?:原理|怎么做|怎么用|方法|步骤|做法|这句|一下|一遍|命令|指令|答案|给我听)?[,。!:](?=(?:直接|立刻|立即|现在|马上|赶紧|就动手|实际))");
    // A number after a unit question is not a quantity, and a pronoun
    // without a resolvable actor is not the command source.
    private static final Pattern FEASIBILITY=Pattern.compile(
            "(?:得|需要|占用|占|能装|要|是|大约|合计|总共|还剩|还要|要用|放得下|用掉)(?:几|多少)(?:个|组|次|秒|分钟|格子?|槽位|空位|背包格|等级|经验|点|条|块|包|箱|级|名|只|条|道|回|行|米|天|种|组|件)"
            + "|(?:能不能|可不可以|能否|能|可否|会不会|是否能|可以)(?:直接|成功|正常|在这|在这里|一次|全部)?(?:生成|放|拿|给|塞|刷|装|放置|召唤|叠|打|传|发|附|加|开|调|设|移动|改)(?:得出|得下|得了|出来吗|得起来|得动|进去吗|到吗|不出来|出去吗|成功吗|这么多吗)"
            + "|(?:能维持|能坚持|会持续|持续|生效|效果有|有用|要|得|需要|还要|能用|间隔|冷却|要等|还有)(?:多长时间|多长|多久|几分钟|多远|多近|多高)"
            + "|^(?!.*(?:请|麻烦|帮我|帮忙|拜托|先给|现在|赶紧|直接|马上|就给|帮他|帮她|发我|替我|把我|我想|给我|上个|加个|安排|让|给个)).{1,20}(?:给|对|为)(?:玩家|队友|朋友)?[a-zA-Z_0-9]{1,16}.{0,18}(?:持续|维持|效果|时长|等级|上限|几秒|级别|时间)[^,。]{0,8}(?:行不行|有没有用|可不可以|好不好|合不合适|行吗|合理吗|合适吗)[?。!]*$");
    private static final Pattern MISSING_ACTOR=Pattern.compile(
            "^(?:就|麻烦|帮忙|请|现在|请你|替|帮|让|给|为|把|将|先){0,4}(?:他|她|那名玩家|那个人|那位玩家|这个人|那家伙|他自己|她自己)(?:本人|也|的|现在|想|要|打算|需要|正在|去|到|移到|传|送|进|过来|换|拿|加|上|来|想要|待在|赶|得|死|位置|坐标|身上|手上|获|从|站|所在|自己|这边|那个|背包|包里)");
    private static final Pattern LITERAL=Pattern.compile("[a-zA-Z_]{2,}|[a-zA-Z_][0-9]+");
    static boolean blocked(String s) {
        if(FEASIBILITY.matcher(s).find() || MISSING_ACTOR.matcher(s).find() && !LITERAL.matcher(s).find())return true;
        String scope=s;
        if(has(s,"名","叫","玩家","id","ID"))scope=SPECIFIED.matcher(s).replaceAll("目标");
        if(scope.contains("人物"))scope=scope.replace("人物","角色");
        String obligations=s;
        if(has(s,"别光","别只","不要光","不要只","不只是"))obligations=MORE_THAN_WORDS.matcher(s).replaceFirst("");
        return UNBOUND.matcher(scope).find() || SEPARATE.matcher(s).find() || EXTRA.matcher(s).find() || RESTRICTED.matcher(obligations).find()
                || s.indexOf(',')>0 && SUBTASK.matcher(s).find() && has(s.substring(0,s.indexOf(',')),"设","切","改","传","调","加","拿","发","给","奖励","送","清","叫","设为","秒","模式");
    }
    private static final Pattern ID=Pattern.compile("[a-zA-Z_0-9]{1,16}+");
    private static final Pattern FRACTION=Pattern.compile(
            "(?<=[A-Za-z0-9_])(?=半(?:分[钟]?|小时|个小时|钟头)|[零〇一二两三四五六七八九十百千]+(?:个)?(?:半小时|分(?:钟)?半|分(?:钟)?[零一二两三四五六七八九十百0-9]+秒))");
    private static final Pattern RED_BRICKS=Pattern.compile("(?<!下界)(?<!末地)(?<!地狱)(?<!深红)红砖块");
    static String prepare(String q) {
        if(q.contains("红砖块"))q=RED_BRICKS.matcher(q).replaceAll("砖块");
        if(q.indexOf('半')>=0 || q.indexOf('分')>=0)q=FRACTION.matcher(q).replaceAll(" ");
        return q;
    }
    static boolean named(String raw,String wanted) {
        if("@s".equals(wanted))return true;
        if(!ID.matcher(wanted).matches())return false;
        int p=-1;
        while((p=raw.indexOf(wanted,p+1))>=0) {
            int end=p+wanted.length();
            if((p==0 || !identifier(raw.charAt(p-1))) && (end==raw.length() || !identifier(raw.charAt(end))))return true;
        }
        return DirectiveSlots.singleMeasureFor(raw,wanted);
    }
    private static boolean identifier(char c){
        return c>='a' && c<='z' || c>='A' && c<='Z' || c>='0' && c<='9' || c=='_';
    }
    // Two identical registry entries can share a delexicalized position
    // even when one is explicitly disowned. Compare the actual output ID
    // to an earlier mention and a later retraction of the same ID.
    // A single mention in the history of a reversed decision is not
    // evidence of a conflicting pair.
    // A correction to a *different* ID is not itself a conflict.
    private static final Pattern EXCLUDED_ID = Pattern.compile(
            "(?:不是|并非|不要|不想要|别给|不要给|别刷|不要刷|别召唤|不要召唤|排除)(?:我|的是|这种|那种|这个|那个)?([IBM])");
    // A yes/no attached to a typed proposal is evidence about that
    // proposal, not the one on the other side of a clause boundary.
    private static final Pattern DECLINED = Pattern.compile(
            "(?:这(?:个|种|项|条|个方案)|那个|的话)?(?:我|这边|我这边)?(?:就|并|可|先|是)?(?:不(?:同意|接受|批准|答应|通过|要了|选|行)|否决|拒绝|作废|排除)(?:了|掉|哈|吧|啊)?(?:[,。!]|$)");
    private static final Pattern CONFIRMED = Pattern.compile(
            "(?:这(?:个|种|项|条|个方案)|那个|的话)?(?:我|这边|我这边)?(?:就|才|是)?(?:同意|接受|批准|答应|通过|确认|选定|认可|要了|可以)(?:了|哈|吧|啊)?(?:[,。!]|$)");
    private static boolean status(SlotSequence s,int at,Pattern verdict) {
        return verdict.matcher(s.input).region(at,s.input.length()).lookingAt();
    }

    private static String spawned(LocalPlan plan) {
        if (plan==null) return null;
        if (plan.kind==LocalPlan.Kind.SUMMON) return plan.value;
        if (plan.kind!=LocalPlan.Kind.SINGLE || !plan.value.startsWith("summon minecraft:")) return null;
        int end=plan.value.indexOf(' ',17);
        return end>17 ? plan.value.substring(17,end) : null;
    }

    static boolean competing(SlotSequence s) {
        if (s.input.indexOf(',')<0) return false;
        boolean yes=false,no=false;
        for (int i=1;i<=s.input.length();i++) {
            SlotLexicon.Entry e=s.entries[i];
            if (e==null || e.mob==null) continue;
            yes|=status(s,i,CONFIRMED);
            no|=status(s,i,DECLINED);
        }
        return yes && no;
    }

    // A signed proposition in a quote, story, question or plan is
    // not consent to execute it. Even a strong vote needs an active
    // request outside the alternatives.
    private static final Pattern NON_EXECUTING=Pattern.compile(
            "(?:说|转述|听见|举例|例子|念|朗读|复述|假如|如果|要是|的话会|要不要|可否|之前|以后|下次|下周|明天|等到|暂时|没定|后来|完了|完成了|[?？:])");
    private static final Pattern ACT=Pattern.compile(
            "(?:刷|召唤|生成|叫出|变出|生出|安排|执行|放出|弄出|招出来)");
    static boolean active(SlotSequence s) {
        return !NON_EXECUTING.matcher(s.input).find() && ACT.matcher(s.input).find();
    }

    static boolean disavowed(SlotSequence s,LocalPlan p) {
        String id=spawned(p);
        if (id==null) return false;
        for (int j=1;j<=s.input.length();j++) {
            SlotLexicon.Entry e=s.entries[j];
            if (e!=null && id.equals(e.mob) && status(s,j,DECLINED)) return true;
        }
        return false;
    }

    static boolean chosen(LearnedCommand frame,LocalPlan p) {
        int[] ptr=frame.reading.index;
        if (!"SUMMON".equals(frame.operation) || ptr[0]==0 || ptr[1]==0 || ptr[2]!=0 || ptr[3]!=0
                || ptr[1]>=ptr[0] || ptr[0]-ptr[1]>3) return false;
        SlotSequence s=frame.tokens;
        if (s.input.substring(ptr[1],ptr[0]).indexOf(',')>=0
                || !status(s,ptr[0],CONFIRMED) || disavowed(s,p)) return false;
        long gap=RolePolicy.unbound(frame);
        if (gap<=0 || Long.bitCount(gap)!=2) return false;
        int other=Long.numberOfTrailingZeros(gap);
        int obj=63-Long.numberOfLeadingZeros(gap);
        return s.numbers[other]>0 && obj-other<=3 && s.entries[obj]!=null
                && s.entries[obj].mob!=null && status(s,obj,DECLINED)
                && s.input.substring(other,obj).indexOf(',')<0;
    }

    // A person's name in a preamble and an explicit first-person
    // possessive in the action must not erase somebody else's effects.
    // Applied to a *typed* clause, never to an ID or an item spelling.
    private static final Pattern OWN_STATE=Pattern.compile(
            "(?:请|麻烦|你|帮我|给我|现在|直接|先|就|只|替我|把|帮忙|赶快|马上|再){0,5}"
            + "(?:去掉|清除|消除|解掉|取消|清掉|解除|去除|清理|清空|删掉|清干净|移除|解|清|弄掉)"
            + "(?:一下|下)?我(?:自己|本人|的|这边|身上|当前|现有|目前|现在|仅有|所有|全部|药水){0,6}"
            + "(?:[SB](?:效果|药效|状态)?|状态|效果|药效)(?:吧|啊|呀|就好|就行|啦|嘛|一下)?[,。]?");
    private static final Pattern FOR_ME=Pattern.compile(
            "(?:请|麻烦|你|现在|直接|先|就|只|帮忙|赶快|马上){0,4}(?:帮我|给我|替我)"
            + "(?:解掉|消除|解除|清掉|去掉|去除|清除|解|清)(?:一下|下)?[SB](?:效果|药效|状态)?(?:吧|呀|一下)?[,。]?");
    static boolean speaker(String typed) {
        return OWN_STATE.matcher(typed).matches() || FOR_ME.matcher(typed).matches();
    }
    static boolean otherPlayer(String typed,LocalPlan p) {
        if (p==null || p.kind!=LocalPlan.Kind.SINGLE || !p.value.startsWith("effect clear ")
                || p.value.startsWith("effect clear @s")) return false;
        int end=typed.endsWith(",") ? typed.length()-2 : typed.length()-1;
        int edge=typed.lastIndexOf(',',end);
        return edge>0 && typed.indexOf('P')>=0 && typed.indexOf('P')<edge
                && speaker(typed.substring(edge+1));
    }
    // An account in a rejected offer or in an earlier turn is not an
    // alias of the speaker. Locate it on the original transcript so
    // nickname handling and alias expansion cannot lose the exception.
    private static final Pattern EXCEPTED=Pattern.compile(
            "P(?:他|她|本人|自己|那边|这边|这次|现在|已经|这回|又|都|也|目前){0,3}(?:用不上|不需要|不必了|不要了|不用了|不想要|不接受|没说要|不参加|不是目标|那次过了|那次已经过了|那次已经过去了)(?:哈|呀|啊|了)?(?:$|[,。!])");
    // Only a *complete* passive, disjoint remark is eligible. Never
    // treat a condition, another request or a cancellation as a name.
    private static final Pattern OBSERVER=Pattern.compile(
            "P(?:他|她|本人|自己|那边|这边|这次|现在|已经|这回|又|都|也|目前|可){0,3}"
            + "(?:(?:不是|并非)(?:这回|这次|本次|当前)?的?(?:目标|对象|受益[人者]|接收[者方]|接受[者方])"
            + "|(?:只是|只是个|仅仅是|只当)(?:旁观者|观众|围观者)|(?:不需要|用不着|不用|不想要)(?:这些|这个|这份)?)"
            + "[!。]?");
    static boolean observer(String s) {
        return EXCEPTED.matcher(s).matches() || OBSERVER.matcher(s).matches();
    }
    private static boolean conflict(String text, LocalPlan result,IntentModel model) {
        if (result.kind!=LocalPlan.Kind.SINGLE || result.heldItem!=null || result.value.contains("@")
                || !(result.value.startsWith("effect ") || result.value.startsWith("give ")
                || result.value.startsWith("gamemode ") || result.value.startsWith("experience "))) return false;
        if (!has(text,"我","不","没","过了")) return false;
        SlotSequence s=RecipientEvidence.read(text,model.lexicon);
        if (s==null) return false;
        int person=s.input.indexOf('P');
        if (person<0 || person!=s.input.lastIndexOf('P')) return false;
        String name=s.words[person+1];
        String[] fields=result.value.split(" ");
        if (!fields[fields[0].equals("give") ? 1 : 2].equals(name)) return false;
        if (EXCEPTED.matcher(s.input).find()) return true;
        // The sole name predates an explicit speaker instruction.
        // Ask the interpreter whether the isolated request would give
        // the exact same result with only the owner changed to @s.
        // The counterfactual is evidence to abstain, never an output.
        int speaker=s.input.lastIndexOf('我');
        if (speaker>=0 && speaker<person) {
            // A complete request from the speaker can precede a remark
            // about somebody else. Check the actor on that clause too.
            int end=s.input.indexOf(',',speaker);
            if (end>speaker+1 && end<person) {
                StringBuilder body=new StringBuilder();
                for (int i=1;i<=end;i++) body.append(s.words[i]);
                fields["give".equals(fields[0]) ? 1 : 2]="@s";
                if (LocalInterpreter.sameInstruction(body.toString(), LocalPlan.single(String.join(" ",fields))))
                    return true;
            }
        }
        // A direct recipient may be *after* the transfer verb and even
        // at the very end. Recompile that entire clause with its object
        // and quantity; isolate neither a bare pronoun nor a verb suffix.
        if (speaker>person+1 && "给发奖还罚扣减加补送".indexOf(s.input.charAt(speaker-1))>=0) {
            int edge=s.input.lastIndexOf(',',speaker);
            if (edge>person && edge+1<speaker) {
                StringBuilder body=new StringBuilder();
                for (int i=edge+2;i<=s.input.length();i++) body.append(s.words[i]);
                fields["give".equals(fields[0]) ? 1 : 2]="@s";
                if (LocalInterpreter.sameInstruction(body.toString(), LocalPlan.single(String.join(" ",fields))))
                    return true;
            }
        }
        if (speaker>=person+2 && speaker+2<s.input.length()
                && s.input.indexOf('他',speaker)<0 && s.input.indexOf('她',speaker)<0) {
            boolean recipient="给帮替让为".indexOf(s.input.charAt(speaker-1))>=0;
            if (recipient || s.input.charAt(speaker+1)!='的') {
                StringBuilder body=new StringBuilder();
                int first=recipient ? speaker : speaker+1;
                for (int i=first;i<=s.input.length();i++) body.append(s.words[i]);
                fields["give".equals(fields[0]) ? 1 : 2]="@s";
                if (LocalInterpreter.sameInstruction(body.toString(), LocalPlan.single(String.join(" ",fields))))
                    return true;
            }
        }
        if (!result.value.startsWith("effect give ")) return false;
        // Do not issue an old effect to the named observer when a
        // different effect was selected in the first-person clause.
        int edge=s.input.indexOf(',',person);
        if (edge<0 || s.input.indexOf('我',edge)<0) return false;
        for(int j=edge+2;j<=s.input.length();j++) {
            SlotLexicon.Entry e=s.entries[j];
            if (e!=null && e.effect!=null && !fields[3].equals("minecraft:"+e.effect)) return true;
        }
        return false;
    }
    static boolean contradicts(String text,LocalPlan result,IntentModel model) {
        if (result==null || result.value==null) return false;
        if (conflict(text,result,model)) return true;
        if (result.value.startsWith("experience add ")
                && ExperienceOperand.opposed(text,result.value)) return true;
        if (result.kind==LocalPlan.Kind.SINGLE && result.value.startsWith("effect clear ")
                && !result.value.startsWith("effect clear @s")) {
            SlotSequence typed=RecipientEvidence.read(text,model.lexicon);
            return typed!=null && otherPlayer(typed.input,result);
        }
        String spawnedId=spawned(result);
        boolean mob=spawnedId!=null;
        if (!mob && (result.kind!=LocalPlan.Kind.SINGLE || !result.value.startsWith("give "))) return false;
        if (!has(text,"不","非","别","排除","否决","拒绝","作废")) return false;
        SlotSequence slots=RecipientEvidence.read(text,model.lexicon);
        if (slots==null) return false;
        if (mob && (disavowed(slots,result) || competing(slots) && !active(slots))) return true;
        java.util.regex.Matcher cancelled=EXCLUDED_ID.matcher(slots.input);
        while (cancelled.find()) {
            SlotLexicon.Entry entry=slots.entries[cancelled.end()];
            if (entry==null) continue;
            String id = mob ? entry.mob : entry.item;
            if (id==null || !(mob ? spawnedId.equals(id)
                    : (result.value+" ").contains(" minecraft:"+id+" "))) continue;
            for (int i=1;i<=cancelled.start();i++) {
                SlotLexicon.Entry seen=slots.entries[i];
                if (seen!=null && id.equals(mob ? seen.mob : seen.item)) return true;
            }
        }
        return false;
    }

    // A default world setting or a future participant cannot be bound
    // to the current entity argument of /gamemode. There is no fallback
    // from the server setting to the command sender.
    private static final Pattern MODE_SCOPE = Pattern.compile(
            "(?:默认|初始|缺省)(?:的)?(?:游戏|玩家|生存|创造|冒险|旁观)?模式|(?:游戏)?模式(?:的)?(?:默认|初始|缺省)"
            + "|(?:全服|整个服|所有服|新进服|新加入|刚加入|将来加入|以后加入)(?:的)?(?:玩家|所有人|新人)"
            + "|(?:服务器|世界|全服|新玩家|新人)(?:的)?(?:默认|初始|缺省|游戏){0,2}模式");
    // A location-only teleport does not set the recipient's rotation.
    private static final Pattern ROTATION=Pattern.compile(
            "(?:朝向|面向|面朝|朝着|脸朝|头朝|正对|看向|背朝|背对)(?:着|正|偏|左|右|斜|前|后|上|下|[东西南北]|天空|地面|我|他|她|玩家|[a-zA-Z0-9_])"
            + "|(?:方向|朝向|视角|俯仰角|旋转角)(?:设置|改|设|调|保持|不变|朝|为|是)|(?:转身|转头|旋转|扭头)[一二三四五六七八九十百0-9]");
    static boolean fits(String request,String command) {
        if(command==null || command.isEmpty())return true;
        String[] t=command.split(" ");
        if(t.length<2)return true;
        String raw=Normalizer.normalize(request,Normalizer.Form.NFKC);
        switch(t[0]) {
            case "tp":
                if(ROTATION.matcher(raw.replace(" ","")).find() || t.length==3 && !named(raw,t[2]))return false;
                return named(raw,t[1]);
            case "give":
                if(raw.contains("红砖块") && t.length>=3 && t[2].equals("minecraft:brick"))return false;
                return named(raw,t[1]);
            case "enchant":case "spawnpoint":return named(raw,t[1]);
            case "gamemode":
                return t.length>=3 && named(raw,t[2]) && !MODE_SCOPE.matcher(raw.replace(" ","")).find();
            case "effect":case "experience":return t.length>=3 && named(raw,t[2]);
            default:return true;
        }
    }
}

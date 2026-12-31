package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Negative evidence from any clause overrides the late semantic head. */
final class DirectiveSafety {
    private DirectiveSafety() {}

    private static final Pattern META = Pattern.compile(
            "如果|假使|假如|假设|假装|假定|要是|万一|一旦|只有|除非|否则|的话|条件|用于判断|检测|预设|设想|想象|模拟|好比|举例|打比方|举个|例如|样例|例子|示例|比如|比方"
            + "|怎么|如何|咋|为何|为什么|是否|能否|可否|哪些|哪种|哪儿|哪里|多少|什么|谁|(?<![差好])几[个次级组只]|真的能|有没有|会不会|能做到|能实现|我能|我可以|我想知道|我想问|请问"
            + "|询问|确认|咨询|查询|查看|检查|查一下|查下|查查|测量|说明|统计|统计|告诉|转述|转告|回复|发言|发布|喊话|复述|翻译|解释|(?<!解)说|听说|教|讲|写|教程|攻略|消息|聊天|口令|台词|日记|书上|牌子上|提示词|指令|命令|代码|语法|文本|记录下|保存为|复制|粘贴"
            + "|拿来举|原文|原话|听到|听见|看过|有人让|有人叫|他让|他叫|叫你|让我给|我给你|想过(?!去)|提议|建议|讨论|研究|输入|显示|权限|风险|影响|后果|怕你|担心|玩笑|我自己来|我来执行|预览|只看|光想|觉得|猜猜"
            + "|回头|明天|改天|下一次|下次|下回|下局|下轮|稍后|一会再|晚点|过会|待会|以后再|先等|等我|等他|等到|等你|等待|等一下|一会儿再|准备好再|时候|时再|完再|满足|之前再|之后再|再决定|再议|并且|然后|还有一个|顺便|同时|或者|依次|挨个|接着|随后|另外再|还有再|否则|才行"
            + "|每(?:隔|次|秒|分|个|逢|到|N)|一直给|直至|直到|(?<!设)定时|自动执行|延迟|推迟|重复|反复|持续到|循环(?:给(?!我取消)|刷|召|加|使用|执行|设置)|无限次|永久|常驻|连续|间隔|倒计时|(?<!刚)才(?:给|传|召|刷|改|换|设|把|做|能|加|扣)"
            + "|不执行|不许|收回上|千万别|撤销|撤回|撤消|作废|(?<![多少算错])算了|弄错|发错|打错|取消执行|反悔|想想|想好再|缓一缓|等等|停手|禁止执行|用不着你|无须|毋须|勿|拒绝|别管|不想让你"
            + "|一人|各(?:自|给|发|来|加|扣|召|传|N)|一起给|他俩|他们都|我俩|咱俩|我们俩|我们都|自己和|所有(?:人|玩家)|全体|全员|大家都(?!同意|准备|到齐)|在线玩家|全服玩家|每人|所有的玩家|其他玩家|所有生物|随机(?!变化)|批量|成群|一堆"
            + "|模组|插件|自定义|跨服|维度|副手|附带|附加属性|带有|发光的|隐形的|骑着|穿着|戴着|幼年|成年的|成年版|已驯服|驯服的|起名|命名|名字|变异|精英|稀有|准星|视线|跟准|附近的|附近安全|安全地点|地表|存档点|指定位置(?!C)|之前的|跟上次|上一次|同上|照旧|原样|和刚才|按刚才|前面那|刚刚那|用上次");
    private static final Pattern MULTIPLE = Pattern.compile(
            "(?:原地|在此|^|,|请|帮我|给我|把|再|还要|顺手|接着|随后|之后|并|另外)(?:帮我)?(?:建造|修建|建一个|盖一|造一|建个|搭个|搭建|造个|盖个|造座|生成一座|击杀|杀死|杀掉|处死|消灭|清理(?![IPS我身所全状掉])|删除|填充|清空背包|打开背包|把血|回满|回家|存档(?!回|恢|加载)|补满|治好我|给我加血|传我回家|清怪|删除)"
            + "|[NMISHPC](?:和|跟(?!丢)|与|以及|还有|再给|再来(?!N)|并给|加上一个|和N|还有N|或者|之后再)|以及|同时|再(?:召|传|发|给|刷|建|加|开|关|附|杀|清|设置|切换|去掉|改成).{0,24}再(?:召|传|发|给|刷|建|加|开|关|附|杀|清|设置|切换|去掉|改成)"
            + "|(?:地狱|魔法|生化|虚空|暗影|火焰|量子|黑曜石|红宝石|秘银|强化|星辰|传说|极限|超级|灵魂|末影|超强|特殊|高级|法术|月银|神圣|血月|没见过的|神话|魔力|带毒|无敌|巨型|迷你)(?:的)?[IMHS]");
    private static final Pattern COMMAND_NEGATION = Pattern.compile(
            "(?:别|不要|不用|不需要|不必|没让|没有让|不想|不准|不该|不能|不打算|取消|停止|禁止|并非|不是|并不|不打算|请勿|尚未|不允许)(?:(?:真的?|现在|马上|立刻|就|再|去|先|直接|你|帮忙|给我|替我|你来|动手|这样|私自|擅自|,)){0,5}(?:做|动|执行|处理|操作|照办|刷|发|给|送|扔|丢|整|弄|安排|让|拿|开|关|改|把|加|设置|调|换|下|召|生成|传|送|附|升级|移|叫|来|清|解除|激活|赋予|交|补|扣|降|奖励|切|设|带|重置|取消|动手|开启|启用|禁用|选|搞|买|领|确认)"
            + "|(?:不|别|不要|不用|没必要|暂缓|取消|待定|等一等|等下|暂停|放一放|先别|先不|留着|先不做|先等等|不行|停下|放弃|不对)(?:了|啊|吧)?[,。!]*$");
    private static final Pattern FIXED_SITE=Pattern.compile("选(?:我)?(?:现在|当前|此刻|站|所在|这里|这儿|这里的|这格|脚下|脚底|这个|位置|坐标|此处|这边|原地|的){1,7}(?:当|作|做|为)");
    private static final Pattern CLARIFY = Pattern.compile(
            "^(?:刚才|之前|刚刚|上次)?(?:我)?(?:选错了|点错了|改主意了|换主意了|多(?:发|算|给|加)了|(?:这边|这次|开局)?(?:位置|地点|数值|坐标|数量|进度)不对),"
            + "|^(?:为了)?(?:演示|测试|拍照|拍摄|展示|直播|录制|录视频|对照|实验)用,"
            + "|^(?:我)?(?:想|要|准备)?(?:试|看)(?:试|看|一下|下)(?:这个)?(?:效果|药效|伤害|速度),");
    private static final Pattern STRICT = Pattern.compile(
            "(?:,|^)(?:我只是|这只是|这是|刚才的是|仅供|打算以后|假|如果|等到|要是|当我|当你|等着我|帮我看|先看看|仅仅|只有|除非|要等|只需|先查|我会|先考虑|不如|最好|莫|要不要|我问)"
            + "|(?:到了?|有了|拿到|收到|后|走到|就绪|满足|靠近|进服|上线|死了|输了|赢了|回家)(?:了)?(?:就|才|再)(?:请|帮|给|把|刷|召|加|扣|减|设置|发|改|切|清|传)"
            + "|N(?:分钟|秒钟?|小时|天|分钟|次|刻)(?:后|以后|之后|再|才|内每|一轮|一次)"
            + "|[P我他她](?:要求|希望|建议|让我|叫我|命令|拜托我|请我|喊我|打算给|帮我给|让你(?:先|帮))|(?:先|再)?不要[啊吧]?$");

    private static final Pattern NONDIRECT = Pattern.compile(
            "通知|提醒|记得|是否|提示我|打算下|会怎样|将来|试想|先前|上回|曾经|听到|语音|喊过|喊着|来过|还记|做过|学过|以前|这之前|先赶|任务[后之]|打完[^,]{1,7}再"
            + "|(?:打完|走完|杀完|挖完|完成|回来|回去|到家|晚上了|出了.{1,4}|到了|准备好|天亮|天黑|日出|日落|做好|进去|活动结束|进服|上线|下线|集合|下雨|下班)[^,]{0,6}(?:以后|了再|再给|后再|后帮|再帮|再把|后给|就给|了就|再开|再关|再传)"
            + "|(?:^|,)(?:先)?等(?!级|着|不及|的).{0,18}(?:再|以后|之后|就|才|,)|(?:每天|每晚|每局|每逢|每回|每隔|天天|定期|每到|到时|只要我|长期|轮番|成倍|双倍|半价)"
            + "|每人|我[和跟与]P|P[和与]我|P跟我(?:一|都|各)|[他她]们(?:一|各|每)|一起(?:设|改|传|刷|开|去|给|调)|全(?:队|班|组|部队|部人|体|部玩)|所有(?:参|队|人|服|同|玩家|在)|大伙|同学|队员|参赛|全地图|一帮|伙伴们|大家(?:一|每|各)"
            + "|插件|扩展功能|天赋|技能|声望|法力|等级系统|副职业|经验池|扩展包|数据包|等价交换|指令方块|M人(?!,)|M王|M精|兽人|流血|付费|不打算|不要停|不用停|不用锁|别急|别折腾|不能这样|别听|不想执行|再想|别碰|别照|不动手|先看|别弄|别改|用不着动|没确定|再决定"
            + "|(?:改|开|关|加|减|刷|传|召|清|换|附|给|打|发|送|做|增加|设置|移除|奖励|补|调|变|设|升|降|切|扣|罚|掉|领|扔|放)了.{0,15}吗|有没有|请教|帮我问|这条是|取消这|放弃这|你(?:之前|上次|刚才|确定|真的)|[呢吗么]$");
    private static final Pattern POLITE = Pattern.compile("(?:^|,)(?:请问)?(?:能不能|可不可以|可以|能|能否|方便|麻烦|请|帮)(?:你|您)?(?:帮忙|帮我|给我|为我|替我|把|让|来|给|帮|在|将|送|发|刷|召|生成|传|拉|送|整|附|换|移|弄|拿|奖励|加|补|开|关|下雨)");
    static boolean polite(String text) { return has(text,"可不可以","能不能","可以","方便","能","行吗") && POLITE.matcher(text).find(); }
    private static final Pattern EXPLANATION = Pattern.compile(
            "^(?:(?:我|这边|这儿|这里|这个地方|这个区域|这个位置|这个点|当前|现在|此处|刚刚|刚才|之前|位置|地点|坐标|地方|这个|效果|状态|药效|已经|先|这个档|这条路|原来的|又|去|上次|很|很是|挺|非常|比较|真|都|在|刚|有点|这次|这回|这局|目前)){0,5}"
            + "(?:安全|很安全|够安全|选好了|挑好了|找好了|掉线了|断线了|掉线|卡了|有点卡|测试完了|打完了|用完了|不想要了|不要了|先不要了|多算了|给多了|多发了|多给了|加多了|多加了|算错了|调错了|给错了|选错了|错了|弄错了|改主意了|比赛结束了|很方便|钓鱼去了|床没了|没床了|开局|打算试试),");
    private static final Pattern CONTEXT_TIME = Pattern.compile(
            "(?:回头|等会儿?|待会儿?|等我|拿去|拿来|用来|好去|留着|我得|我要|用去|留给自己)(?:自己)?(?:要|去|拿去|拿来|得|需要)?(?:烤|吃|合成|做|挖|搭|运|挡|修|种|堆|插|写|挂|喝|切|取暖|点火|砍|打|建|放|射|烧|换|刷|喂|酿|炸|照|赶|用|收|钓|采|布|骑|铺|造|合|装|开|点|接|升级|下|进|防|插|填|写|当|合成|开荒|酿造|放置|炼|攻|爬|睡|扩|剪|保命|催熟|自保|过河|种植|防身)(?!给|我|P)[^,]{0,6}(?=,|$)");
    private static final Pattern ITEM_TOPIC = Pattern.compile("(^|,)([IMHS])的话");
    private static final Pattern CLOCK_TARGET = Pattern.compile("(到|成|为|要|选|定在|调回|改回|切回|用|按|调至)(日出|日落|天亮|太阳下山|太阳落山|太阳出来|黎明|黄昏|白天|夜晚|正午|午夜)的时候");
    private static final Pattern CLOSED_CLAUSE = Pattern.compile(
            "(?:^|,)(?:我|他|她|我们|他们|玩家|P)?(?:正在|刚在|会|现在|刚刚|曾经|一直在)?(?:听(?!不清)|在听|在想|回忆|考虑|假装|预演|幻想|以为|预想|抄|复读|听见|想起|还没决定|去接任务|提醒|喊|发消息|记下|确认|存起来|试图|画|种树|聊天|找人|背过|练习说|这句|先等等|别急|先不|用不着(?!了)|别动|有人(?!挂机|在线|在|玩|第|准备)|跟我说)"
            + "|(?:^|,)(?:先|请|另|另外|顺手|直接|麻烦|帮忙|你先|你|替我|帮我|给我|再){0,4}(?:种树|挖矿|打开箱子|搜索|提问|存档$|出发$|做个房|回基地|接任务|看背包|找人|造房|建村|开宝箱|收拾|种地|分享|买|卖)");
    private static final Pattern REVISED=Pattern.compile(
            "(^|,)(?:我|我刚刚|刚刚|我刚才|刚才)?(?:改主意了|选错了|点错了|想错了|改口了),(?=[^,]{0,14}(?:调|开|切|改|换|转|变|选|设|要)(?:为|成|到|下|个|回)?(?:冒险|创造|旁观|生存|和平|普通|简单|困难))");
    private static final Pattern INTENT_TRADE=Pattern.compile(
            "(?:我|好|要|用来|拿去|准备|打算|想|去|好去|我准备|我打算|我想|留着){1,4}(?:找|去找|跟|和|跟着|同)(?:村民|猪灵)(?:做)?交易");
    private static final Pattern CRAFT_USE=Pattern.compile(
            "(?:要|好|留着|拿去|用来|准备|打算|我要|我去|我得|我准备|我打算|我想|得|去){1,3}(?:做|布置|摆|放|合成|制作)(?:附魔台|附魔室)");
    private static String integrityView(DirectiveSlots f,String kind) {
        String s=f.raw;
        // A digit in a *bound* player name is not a quantity: R2背包 != 2 backpacks.
        if (f.named() && f.u.player.length()>0 && Character.isDigit(f.u.player.charAt(f.u.player.length()-1))) {
            s=s.replace(f.u.player,"GamePlayer");
        }
        if (kind.equals("GIVE")) {
            s=INTENT_TRADE.matcher(s).replaceAll("作为材料");
            s=CRAFT_USE.matcher(s).replaceAll("作为材料");
            if (!purpose(f.text).equals(f.text)) {
                int n=f.text.indexOf(',',f.text.indexOf('I'));
                int index=-1;
                for(int i=0;i<=n;i++) if (f.text.charAt(i)==',') {
                    index=s.indexOf(',',index+1);
                    if (index<0) return s;
                }
                if (index>0) s=s.substring(0,index);
            }
        }
        if (kind.equals("ENCHANT")) s=s.replace("打在","附到");
        if (kind.equals("SUMMON")) s=s.replace("地点选在","位置在");
        if (kind.startsWith("TP_")) s=s.replace("来就可以","来就好");
        if (has(kind,"PEACEFUL","EASY","NORMAL","HARD","CREATIVE","ADVENTURE","SURVIVAL","SPECTATOR")) s=REVISED.matcher(s).replaceAll("$1");
        return s;
    }
    private static String mainClause(String raw) {
        String old=raw;
        for (int i=0;i<3;i++) {
            String next=CLARIFY.matcher(EXPLANATION.matcher(old).replaceFirst("")).replaceFirst("");
            if (next.equals(old)) break;
            old=next;
        }
        return old;
    }
    private static final Pattern SEARCH_SITE=Pattern.compile(
            "找(?:个|一|个新|处|到|安全|合适|块|出)|寻找|搜索|帮我选|替我选|挑个|挑一|推荐|周围|附近|范围|随机|安全的|选择一个|选择更|空旷|平坦|能站|最好|上方|下方|选个|有空|检查|检测|确认安全");
    private static final Pattern EXPLICIT_SITE=Pattern.compile(
            "这里|这儿|此处|脚底|脚下|我(?:的)?(?:正在|当前|现在|此刻)?(?:所站|站|所在)|站的地方|这个位置|这个点|这个坐标|这一格|这地方|现在的位置");
    static boolean direction(String raw, LocalPlan plan) {
        if (plan.value.startsWith("spawnpoint ") && !SEARCH_SITE.matcher(raw).find()
                && (plan.value.split(" ").length==5 || EXPLICIT_SITE.matcher(raw).find())) return true;
        return RequestIntegrity.preservesDirection(raw,plan) || RequestIntegrity.preservesDirection(mainClause(raw),plan)
                || plan.value.startsWith("spawnpoint ") && (FIXED_SITE.matcher(raw).find()
                || has(raw,"在这里","把这里","在这儿","脚下","在我这","在此处","我站的地方","选我站的") && !has(raw,"帮我找","随便选","给我选个","挑个","范围内","附近","安全点","随机","找块","找一块"));
    }
    // Recognise only postposed purpose adjuncts after a granted item.
    // Never discard a delay or continuation before an imperative.
    static String purpose(String text) {
        int first=text.indexOf('I');
        int comma=text.indexOf(',',first);
        if (first<0 || comma<0) return text;
        String suffix=text.substring(comma+1);
        if (has(suffix,"发给","再给","给我","把我","再把","加上","还要","然后","才给","再来","再发","要给","之后","以前","N","P","C","先","别做","取消","再做","通知","等我说","确认","动手","再执行","提醒","交给","条件")) return text;
        java.util.regex.Matcher m=CONTEXT_TIME.matcher(suffix);
        if (!m.lookingAt()) return text;
        String tail=suffix.substring(m.end());
        return tail.isEmpty() || tail.matches(",(?:别多给|不要多给|谢谢|谢啦|谢谢啦|急用|现在就要|麻烦了|谢了|就这些|就好|现在就给|拜托了)[啊呀吧哈啦哦!。]*") ? text.substring(0,comma) : text;
    }

    static boolean permitted(DirectiveSlots f, String kind) {
        String s = f.text;
        if (s.length() < 2 || f.raw.contains("我俩") || f.raw.contains("咱俩") || f.raw.contains("仨人")) return false;
        String neutral = s.replace("能不能", "能").replace("可不可以", "可以").replace("行不行", "").replace("好不好", "")
                .replace("级别", "等级").replace("P跟丢", "P迷路").replace("一并清理", "一并移除");
        neutral=neutral.replace("漏算了","少算过").replace("多算了","多算过").replace("检查站","关卡");
        if (kind.equals("SPAWNPOINT")) neutral=neutral.replace("下次我死","我死").replace("下次阵亡","阵亡")
                .replace("下次我阵亡","我阵亡").replace("以后在","在").replace("坐标写","坐标是");
        if (kind.equals("MOVE")) neutral=neutral.replaceAll("(N(?:格|米|方块),?)并且(?=朝|向|往|正|沿)","$1")
                .replaceAll("方便(?:查看|确认|检查|观察|核对)(?:地形|建筑|营地|区块|周围|范围|坐标|结构){1,3}","便于拍摄");
        neutral=neutral.replaceAll("(?:行不|可以不|成不)(?:啊|呀|呢)?$","");
        if (polite(s) && neutral.endsWith("吗")) neutral=neutral.substring(0,neutral.length()-1);
        if (kind.equals("SPAWNPOINT")) neutral=neutral.replace("下次让","让").replace("下次复活","复活").replace("下次重生","重生");
        if (kind.equals("MOVE")) neutral=neutral.replace("其他坐标别动","其余不变").replace("别的坐标别动","其余不变");
        if (kind.equals("SUMMON") || kind.equals("GIVE")) {
            neutral=ITEM_TOPIC.matcher(neutral).replaceAll("$1$2");
            if (neutral.startsWith("顺便")) neutral=neutral.substring(2);
        }
        if (kind.equals("GIVE") && neutral.contains("I")) neutral=purpose(neutral);
        if (kind.equals("EFFECT") && !s.contains("模拟操作")) neutral=neutral.replace("模拟M攻击,","遭受攻击,").replace("模拟踩到陷阱,","踏入陷阱,");
        if (kind.equals("SUMMON")) neutral=neutral.replace("批量生成","生成").replace("N条M,同时刷出来","N条M,刷出来").replace("N个M,同时刷出来","N个M,刷出来").replace("N只M,同时刷出来","N只M,刷出来");
        if (kind.equals("TIME_SET") || kind.equals("TIME_ADD")) neutral=neutral.replace("我说的是","我指的是").replace("不是要往后加","以此为准");
        if (kind.equals("GIVE") && neutral.contains("N整组")) neutral=neutral.replace("N整组","N组");
        if (kind.equals("CURE") || kind.equals("CLEAR_EFFECTS")) {
            neutral=neutral.replace("这个先不要了,", "").replace("不需要加成","移除加成").replace("清理","移除");
        }
        if (kind.equals("PEACEFUL")) neutral=neutral.replace("别让怪","避开怪").replace("先别刷怪","无需怪");
        if (kind.equals("SUMMON")) neutral=neutral.replace("位置别改","就在这里");
        if (kind.equals("MOVE")) neutral=neutral.replaceAll("(N(?:格|米|方块),?)(?:同时|还要)(?=往|向|朝|正|沿|升高|降低|东西轴|南北轴|高度轴|上升|下降)","$1");
        if (kind.equals("CLEAR")) neutral=neutral.replace("别下雨了","停雨");
        if (kind.equals("SKY_OFF") || kind.equals("SUN_OFF"))
            neutral=neutral.replace("太阳别动","固定太阳").replace("别让天气自己变","锁定天气")
                    .replace("循环给","循环").replace("暂停","停用");
        neutral=SpeechRoles.neutral(neutral,kind);
        neutral=CLOCK_TARGET.matcher(neutral).replaceAll("$1$2");
        if (NONDIRECT.matcher(neutral).find() || CLOSED_CLAUSE.matcher(neutral).find() || f.from("不要在","别在","别往","禁止在","拒绝在","请勿","再把天气","再把时间","再开启","再关掉","再关闭","再调成","再把我传","再把我送","再给我的","也要把","再切成","再给我传","取消这","收回这","只让这","只给管理员","日志","这条跳过","下周","明天","冻雨","无敌模式","独立的难度","保留的经验","死亡经验","先把时间改成","之前通知","独立难度","之前提醒")) return false;
        if (META.matcher(neutral).find() || MULTIPLE.matcher(neutral).find() || STRICT.matcher(neutral).find()) return false;
        boolean rule = kind.endsWith("_ON") || kind.endsWith("_OFF");
        boolean clear = kind.equals("CURE") || kind.equals("CLEAR_EFFECTS");
        if (clear) neutral = neutral.replace("其余别动", "").replace("别的别动", "").replace("其他别动", "").replace("别的不要动", "")
                .replace("别动其他", "保留其他").replace("其他都别动", "").replace("其余不动", "");
        if (rule || clear) neutral = neutral.replace("给取消", "给移除").replace("一并取消", "一并移除")
                .replace("取消掉", "移除掉").replaceAll("取消(?=[了啊吧呀,]*$)", "移除");
        if (kind.equals("GIVE")) neutral = neutral.replace("别多给", "按量给").replace("不要多给", "按量给");
        if (COMMAND_NEGATION.matcher(neutral).find()) return false;
        if (has(neutral, "不是让", "不是叫", "不想要", "不打算", "不能帮", "只是在", "暂时不", "不是真的", "先放着", "先不", "先别", "现在别", "不要再", "我没让", "我没叫", "不一定", "只限", "仅限", "没决定", "还没想好", "取消刚", "取消上", "发给大家", "别真的", "取消给")) return false;
        if (!rule && !clear && has(neutral,"取消","禁用","禁止","停用","别给","别加")) return false;
        if (f.named() && has(s,"我给P","P给我","P给你","P送我","问P","让P帮","让P给","P让","P请","P打算给","P帮我","P说","P告诉","P替我")) return false;
        // Re-check the entire order using the same integrity checks as the primary path.
        // A completed observation BEFORE an explicit replacement is not a suffix cancellation.
        String raw = f.raw;
        if (RequestIntegrity.reportsAction(raw) || RequestIntegrity.blocked(raw)) {
            String scoped = mainClause(SpeechRoles.neutral(integrityView(f,kind),kind));
            if (kind.equals("GIVE") && f.named() && (s.startsWith("P背包") || s.startsWith("P的背包"))) scoped="玩家"+scoped;
            if (rule || clear) scoped = scoped.replaceAll("取消(?=[了啊吧呀,。!]*$)", "移除");
            if (kind.equals("CLEAR") && scoped.endsWith("把雨停了")) scoped = scoped.replace("把雨停了", "停雨");
            if (RequestIntegrity.blocked(scoped) || RequestIntegrity.reportsAction(scoped)) return false;
        }
        if (PersonalAside.describesOperation(raw) && !kind.equals("SUMMON")) return false;
        return true;
    }
}

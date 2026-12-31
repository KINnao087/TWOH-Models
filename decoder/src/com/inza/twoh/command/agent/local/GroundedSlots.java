package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Optional typed expert. It can classify the operation, sign and unit, but
 * cannot invent the target, coordinates, quantity or a registry entry.
 * Existing interpreters get first refusal; older model packs need no migration.
 */
final class GroundedSlots {
    private static final String[] LABELS = {"REMOTE", "CLEAR_EFFECTS", "CURE", "EFFECT", "GIVE",
            "SPAWNPOINT", "SUMMON", "TP_COORD", "TP_HERE", "TP_TO", "XP_ADD_LEVELS", "XP_ADD_POINTS",
            "XP_SET_LEVELS", "XP_SET_POINTS", "XP_SUB_LEVELS", "XP_SUB_POINTS"};
    private static final Pattern STOP = Pattern.compile(
            "[?;:<>@#“”‘’\"'/\\[\\]{}（）()]|\\p{Cntrl}|如果|假[如设装]|要是|万一|除非|一旦|只有|只要|若|触发|条件|等(?!级)|(?:时候|时才|完成后|以后再|之后|之前|再说|下次|明天|稍后|过会|定时|延迟|待会|一会|以后请)|每|循环|一边"
            + "|撤|作废|收回|算了|算啦|算吧|停手|打住|停下|停止|暂|中止|终止|拒绝|无须|无需|取消|禁止|并非|甭|勿|别|不要|不能|不许|不同意|不必|不准|不想|不做|不用|先不|不对|没让|未曾|从未|没说"
            + "|发言|提到|慌|玩笑|转述|刚才说|转告|留言|发送|复读|造句|台词|描述|说明|写|建议|翻译|解释|知道|告诉|说|听|提问|问|想过|考虑|记录|教程|教学|教我|念|喊|朗读|示例|比如|例如|举例|假定|输入|消息|聊天|日志|模拟|句子|命令|指令|脚本|文本|删除|演示一下|怎么|为什么|是否|能否|如何|谁|什么|咋|多少|可以吗|吗|么|哪|啥|查询|查看|查查|确认"
            + "|也要|然后|再把|再给|再帮|顺便|顺带|还要|额外再|另外|接着|并且|同时|以及|或者|还是|任选|随机|分别|依次|多次|连续|重复|换算|转移|借|交易|买|卖|价格|共享|分配|均分|自动|修改器|模组|插件|自定义|跨服|跨界|跨维度|建造|修建|建筑|搭建|命名|隐藏|清背包|公告|标题|杀死|消灭|落雷|闪电|爆炸|召唤物|指向|准星|瞄准|最近|选中|指定区域|半径|范围|周围|附近|队伍|所有人|所有玩家|全服|我们|你们|他们|她们|大家|咱们|那些|上次|同样|照旧");
    private static final Pattern FUSED = Pattern.compile(
            "[a-zA-Z_][a-zA-Z_0-9]*[0-9] *(?:组|个|瓶|件|套|支|页|把|片|点|级|格|秒|分钟|小时)");
    private static final Pattern OTHER_GOAL = Pattern.compile(
            "要求|一定要|必须|保证|确保|前提|限制|畅通|空旷|可通行|可到达|可站|要有|没有障碍|无障碍|希望看到|希望能看|想看到|想看下|想知道|先看看|拍下来|截图给|给我看一下|观察一下|检测|测量|展示|打个包|外加|加起来|少给|多退|少退|少发|少加|少扣|再少|并给|再顺|要同时|接下来再");
    // Context is admissible only as a complete scene or accounting noun phrase.
    // Do not drop a second instruction, object, quantity, actor or condition.
    private static final Pattern TOPIC = Pattern.compile(
            "(?:(?:我|我这边|刚|刚刚|刚才|这轮|这局|这次|这回|今天|本轮|本局|本次|本场|新|重新|现在|刚刚才|又|快|快要|要|准备|打算|马上|刚好|已经|正好|马上要|正准备|在)){0,3}"
            + "(?:(?:开始|进入|进|换|换了|搬到|选好|找好|选定|到了|回到|准备|准备进|准备去)?(?:存档|场地|地图|关卡|营地|新家|据点|副本|基地|主城|房间|赛场|对局|比赛|任务|世界|开局|开荒|打怪|开打|挑战|训练|冒险|战斗|测试|实验|探险|出发|搬家|换家|跑图|跑酷|爬山|录屏|赶路|升级|附魔|下矿)"
            + "|(?:赢|输|胜利|失败|获胜|犯规|通关|过关|完成|结束|输了|扣分|获奖|结算)|(?:床|基地|道具|材料|位置|家|装备|场地)(?:刚|已|已经)?(?:被)?(?:拆|拆掉|选好|用完|破坏|没|坏|丢|准备好))"
            + "(?:了|啦|呢|用|用的|结束|完成|完了|一下|结束了|完成了)?");
    private static final Pattern ACCOUNTING = Pattern.compile(
            "(?:(?:现在|这轮|这局|这次|这回|本局|本轮|本次|重新|按|有|有份|这份|一份|当作|作为|结算|结算一下|发放|发一下|发|拿来|用作|给|算作|算|做个|新的|新|游戏|比赛|通关|任务|奖励|惩罚|额外|打怪|升级|经验|扣|加)){0,5}"
            + "(?:奖励|奖品|奖赏|补偿|回报|费用|门票|惩罚|罚分|惩罚项|扣分|积分|测试|实验|对照|规则|规则来)");
    private static boolean background(String clause) {
        return clause.length() <= 14 && !has(clause, "帮", "请", "你", "他", "她", "等", "再给", "转", "先", "别", "让", "要先")
                && (ASIDE.matcher(clause).matches() || TOPIC.matcher(clause).matches()
                || ACCOUNTING.matcher(clause).matches());
    }
    private static final Pattern META_CONTEXT = Pattern.compile(
            "攻略|打字|范例|示范|文案|打个比方|比喻|句式|讲|原理|字幕|标语|标牌|提示|教材|草稿|壁纸|复制|粘贴|朗诵|练习题|照着|帮我看|帮忙看|这是|那行|你觉得|免了|忘掉|忘了|无效|保留原|试想|回忆|先等|时机|上局|天空|天色|天一|天黑|天亮|下雨|昼夜|怪物生成|白天|晚上|天气|模式|难度"
            + "|N(?:级|点|个|条|页|组|块|支|把|份|格|秒|分钟|颗|件|只|头)半|半N|和P|跟P|与P|P和|P跟|P与|我俩|他俩|两人|都设|都放|都改|都换|都要|都加|也给|要再|我还想|还想|其他|给大家|其余|额外做|转发|看完|再等|天后");
    private static final Pattern META = Pattern.compile(
            "(?<!等)待|没(?!了)|不(?!够)|过后|消息|别人|其他人|他[们的让给要想]|她[们的让给要想]|由P|让P给|让P把|P给我|P替我|P让我|P帮我|P说|P要给|有空|只能|仅限|除了|不要|保留|附带|带有|自动|约|左右|差不多|至少|最多|大概|任意|若干|N倍|N半|半[组个条秒分级点]|翻倍|分之|少于|多于|N到N|N至N|第N|N次|N天|N秒后|N分钟后|N小时后|之前|永久|无尽|无限|等价|消耗|现有|已有|刚刚|已经|完了再|才给|就给我再|全体|全员|伙伴|朋友|房主|服主|管理员|队长|队员|公会|会员");
    // Only a bounded standalone non-imperative aside may be excluded when binding
    // slots. The network must still vote on the entire text with the aside present.
    private static final Pattern ASIDE = Pattern.compile(
            "(?:我(?:这边)?(?:正|正在|在|要|想|准备|快|刚)?(?:练手|开荒|开工|赶路|试试|试一下|测试|跑图|出发|下矿|探险|录屏|截图|搭房子|盖房|换家|搬家|开局|赶时间|备货|做实验|做任务|做测试)(?:了|用|用的|一下|看看|效果)?"
            + "|[\\p{IsHan}]{1,8}(?:准备好了|选好了|收拾好了|搞定了|结束了|打完了|赢了|输掉了|到齐了|没了|用完了|搬完了|不够了|好了)"
            + "|(?:做个|做下|做一次|这次|这轮|这局|这回|我来|我做个)?(?:实验|测试|对照|演示|调试|练习|试验|挑战)(?:用|用的|一下|下|完了)?"
            + "|(?:谢谢你?|麻烦了|辛苦了|谢啦|急用|现在|就现在|拜托了|拜托|快点|帮个忙|就好|就行|马上|我试试|我试一下|赶时间|多谢|愿赌服输|换家了|搬家了|开局|救急|开荒用|我测试一下))");
    private static final Pattern ADDRESSED = Pattern.compile(
            "^(?:玩家)?P|(?:为|让|把|将|替|给|送|帮|发|补|加|扣掉|扣|罚|减|去掉|拿掉|移除|清除|解除|清空|消除|作为|记作|设成|奖励|传送|传|拉)(?:玩家)?P|P(?:的|那份|这个号|这号|这边|背包|身上)");
    private static final Pattern UNIT = Pattern.compile("N(?:个|把|条|颗|根|块|支|件|双|箱|组|本|张|份|套|头|只|匹|瓶|袋|片|桶|盒|枚|粒|朵|座|副|锭|棵|捆|顶|名|幅)");
    private static final Pattern AT = Pattern.compile(
            "原地|当前位置|当前坐标|脚下|脚底|脚边这格|现在的坐标|我(?:所站|站|所在|现在|自己|当前|的)?(?:的)?(?:地方|位置|坐标|格子|这|这里|脚下)|这里|这儿|这格|这块地|此处|此地|这个位置|这个点|所在的格|站的这|站的地方");
    private static final Pattern OFFSITE = Pattern.compile(
            "远处|基地|我家|家里|房顶|屋顶|天上|空中|地底|上方|上空|下方|旁边|周边|前方|前面|后方|背后|旁边|身后|头顶|头上|左边|右边|对面|那边|门口|村口|附近|以外|外面|对岸|水里|面前|远方|角落|前N|N格|N米|指定|维度|朝向|安全|出生地|世界出生|世界重生|地表|最高|群系|下界|末地|主世界|维持");
    private static final Pattern SUMMON = Pattern.compile(
            "召唤出?|召出?|刷出?|生成|出现|出生在|叫N|变出|叫出|叫来|弄出|放出|(?:放|变|弄).{1,10}出来");
    private static final Pattern MOB_COUNT = Pattern.compile("N(?:只|个|头|条|名|匹|位)");
    private static final Pattern MOB_TERMS = Pattern.compile(
            "召唤|召出|这种生物|这种怪物|生物|刷怪位置|刷出来|刷出|生成|变出|叫来|叫出|放出|弄出|出来|出生在|出现|让我看看|给我看看|看下效果|我看看|试试看|试试|瞧瞧|一下|就行|就好|看看|这次|坐标点|就地|用我|我想看看|我想看|我想要|想看看|让它|我站|我在|原地|脚底下|脚底|脚下|这儿|这边|这里|正在|现在|当前|坐标|用|所在|地方|位置|格子|站着|站的|此处|此地|正好|直接|马上|麻烦|劳驾|赶紧|立刻|请你|帮忙|谢谢|数量|总共|一共|我要|一次|只需|请|帮|你|我|给|把|让|它|们|替|先|要|就|快|再|咱|按|照|选|来|在|刷|召|放|变|弄|到|定|是|为|里|出|的|这|上|格|块|地|个|头|条|名|匹|只|下|呢|嘛|哈|填|种|位|啊|呀|吧|呗|啦|N|M|,");
    private static final Pattern SUB = Pattern.compile("扣|减|降低|下调|降N|降了|罚|损失");
    private static final Pattern PLUS = Pattern.compile("奖励|领|补|返|发|加|增加|提升|涨|还给|来|给");
    private static final Pattern SET = Pattern.compile("设置|设[定为成到在]|调整|调到|调成|调为|改成|改到|改为|变[成为到]|定[到成为在]|填[为成到]|直接填|升到|升至|降到|降至|加到|扣到|目标|固定|改一下|设一下");
    private static final Pattern XP_OPPOSITE = Pattern.compile("升级用|要花|需要|原来|刚才|还剩|我有|我想要|用了|原本|兑换|转给|转交|给了|扣了|花掉|少了|捡到|取走|扣完|扣完了|满级|剩下|还差|差N|缺N|增加到|补到N|到N点后|经验瓶|经验球|保留|从P|从我|给P的给我");
    private static final Pattern XP_UNIT = Pattern.compile("N(?:级|点)");
    private static final Pattern STRIP = Pattern.compile("^(?:(?:麻烦你|麻烦|拜托|劳驾|帮忙|赶紧|现在就|马上|请你|请|能不能帮忙|能不能帮我|可不可以帮我),? *){1,4}");
    private static final Pattern MODE = Pattern.compile("调|选|设|改|换|记|放|绑|定|作为|用作|当作|存|挪到|安排|让");
    // "All adverse effects" is a subset and cannot become /effect clear.
    // Consume every token instead of trying to enumerate all possible qualifiers.
    private static final Pattern ALL_EFFECTS = Pattern.compile(
            "(?:去掉|消除|清空|清除|移除|拿掉|清理|清掉|解除|清光|洗掉|去除|清|掉|光|全都|全部|所有|一并|都|一起|一次性|一次|"
            + "状态|效果|药效|玩家|我|P|身上|当前|现在|此刻|的|把|将|给|帮|麻烦|直接|请|一下|就好|就行|吧|呀|啊|谢谢|,)+");
    private static final Pattern CLEAN = Pattern.compile("消除|消掉|清|去除|移除|去掉|拿掉|解除|解掉|取消|删除|撤|治好|治愈|解毒|洗掉");
    private static final Pattern CAST = Pattern.compile("给|加|施|套|来|上|开|挂|要|获得|赋予|整|弄|安排|补|持续");

    static boolean compatible(String[] labels) { return Arrays.equals(labels, LABELS); }

    static LocalPlan plan(String raw, IntentModel fast, SemanticModel.Network expert) {
        String text = Normalizer.normalize(raw, Normalizer.Form.NFKC).trim();
        text = STRIP.matcher(text).replaceFirst("").trim();
        if (text.length() < 3 || STOP.matcher(text).find() || RequestIntegrity.blocked(text)
                || FUSED.matcher(text).find() || OTHER_GOAL.matcher(text).find()
                || RequestIntegrity.reportsAction(text)) return null;
        // "这一格", "这一级" are deictic phrases, not an additional numeric slot.
        text = text.replace("这一格", "这格").replace("这一级", "本级").replace("这一个位置", "这个位置")
                .replace("骡子", "骡").replace("药水效果", "效果").replace("药水状态", "状态");
        Utterance full = Utterance.scan(text, fast.lexicon);
        if (full == null) return null;
        String core = text;
        int i = text.indexOf(','), j = text.lastIndexOf(',');
        if (i >= 2 && background(text.substring(0, i).trim())) core = text.substring(i + 1).trim();
        if (j >= 2 && background(text.substring(j + 1).trim()) && core.contains(","))
            core = core.substring(0, core.lastIndexOf(',')).trim();
        Utterance u = text.equals(core) ? full : Utterance.scan(core, fast.lexicon);
        if (u == null || u.ambiguous || u.heldItem != null || u.subjects.size() > 1
                || u.amounts.size() > 2 || META.matcher(u.text).find() || RequestIntegrity.blocked(core)) return null;
        if (!java.util.Objects.equals(u.player, full.player) || !java.util.Objects.equals(u.position, full.position)
                || META_CONTEXT.matcher(full.text).find() || META_CONTEXT.matcher(u.text).find()) return null;
        SemanticModel.Prediction p = expert.predict(full.modelInput());
        if (p == null || p.unknown > 3 || !p.accepts(.955f)) return null;
        if (full != u) {
            String side = core.length() < text.length() ? text.replace(core, "") : "";
            if (ACCOUNTING.matcher(side.replace(",", "").trim()).matches()
                    && !p.action.startsWith("XP_") && !"GIVE".equals(p.action)) return null;
            SemanticModel.Prediction b = expert.predict(u.modelInput());
            if (b == null || !b.action.equals(p.action) || !b.accepts(.85f)) return null;
        }
        String action = p.action, s = u.text;
        // The shared clause scope validator understands the public action names,
        // not the specialist's finer sign/unit labels.
        String scope = action.startsWith("XP_SET_") ? "XP_SET" : action.startsWith("XP_") ? "XP_ADD" : action;
        if (!"SUMMON".equals(action) && !RequestScope.matches(s, scope, u)) return null;
        boolean tp = action.startsWith("TP_");
        if (!tp && u.player != null && !ADDRESSED.matcher(s).find()) return null;
        if (u.player == null && has(s, "玩家", "对方", "队友", "同伴", "朋友", "给他", "给她", "帮他", "帮她", "给你", "给小", "给老", "给阿")) return null;
        if (!"SPAWNPOINT".equals(action) && !tp && u.position != null) return null;
        if (has(s, "改名", "改成物品", "带着", "交易", "刻字", "身上那", "原有", "换掉", "取出", "退回", "N组半", "我有", "已经有", "手上", "主手", "副手")) return null;
        String target = u.player == null ? "@s" : u.player;
        if (action.startsWith("XP_")) return experience(u, action, target);
        switch (action) {
            case "SUMMON": return summon(u);
            case "SPAWNPOINT": return spawn(u, target);
            case "GIVE":
                if (u.subject == null || u.subject.item == null || u.subject.mob != null || u.amounts.size() != 1
                        || !UNIT.matcher(s).find() || !has(s, "给", "发", "补", "送", "领", "塞", "拿", "来", "放进", "加")
                        || has(s, "拿去", "装备", "手里", "换", "借", "买", "特制", "特别", "高级", "修复", "分给", "附魔", "转", "附带", "做成", "做个", "做N", "放到", "放置", "清", "摆", "合成", "补到", "凑到", "把我", "把P", "全", "N套", "N箱", "N桶", "N盒", "N捆", "N袋", "N代")) return null;
                if (u.player != null && has(s, "我包", "我背包", "我的包", "我的背包", "我也", "给我", "P给", "P发给")) return null;
                break;
            case "CLEAR_EFFECTS":
                if (u.subject != null || !u.amounts.isEmpty() || u.position != null
                        || !has(s, "所有", "全部", "全都") || !has(s, "状态", "效果", "药效")
                        || !CLEAN.matcher(s).find() || !ALL_EFFECTS.matcher(s).matches()) return null;
                break;
            case "CURE": case "EFFECT":
                if (u.subject == null || u.subject.effect == null || u.subject.item != null || has(s, "都清", "都消", "都去", "全清", "全消", "全去")
                        || has(s, "所有", "全部", "混合", "几种", "只有", "其他", "只留", "消失后", "手持", "箭", "瓶", "武器", "叠加", "延长", "缩短", "减少", "降低", "升级", "升到", "实体", "物品", "方块")) return null;
                if ("CURE".equals(action)) {
                    if (!u.amounts.isEmpty() || !CLEAN.matcher(s).find()) return null;
                    return LocalPlan.single("effect clear " + target + " minecraft:" + u.subject.effect);
                }
                if (!CAST.matcher(s).find() || CLEAN.matcher(s).find() || !has(s, "N秒", "N分钟", "N小时")) return null;
                break;
            case "TP_COORD": case "TP_TO": case "TP_HERE":
                if (u.subject != null || !u.amounts.isEmpty() || OFFSITE.matcher(s).find()
                        || !has(s, "传", "送到", "移动", "瞬移", "挪", "拉来", "拉到")
                        || has(s, "从C", "我在C", "我现在在", "回到原", "坐标加", "坐标减", "朝", "复活", "重生", "交换", "互换", "空地", "我已", "救人", "P把我")) return null;
                if ("TP_COORD".equals(action) && u.player != null && (!ADDRESSED.matcher(s).find() || has(s, "我去", "传我", "P传我", "把我", "带我"))) return null;
                break;
            default: return null;
        }
        LocalPlan plan = new CommandDecoder(u, fast.operands).decode(action);
        return plan != null && plan.kind == LocalPlan.Kind.SINGLE ? plan : null;
    }

    private static LocalPlan experience(Utterance u, String action, String target) {
        String s = u.text;
        if (u.subject != null || u.amounts.size() != 1 || !XP_UNIT.matcher(s).find() || XP_OPPOSITE.matcher(s).find()) return null;
        boolean level = s.contains("N级");
        if (level != action.endsWith("_LEVELS") || !level && !s.contains("经验")
                || has(s, "状态", "伤害", "效果", "附魔", "主手", "武器", "技能", "经验修补", "生命", "点数换")) return null;
        boolean set = SET.matcher(s).find(), sub = SUB.matcher(s).find();
        if (set != action.startsWith("XP_SET_") || !set && sub != action.startsWith("XP_SUB_")
                || !set && !sub && !PLUS.matcher(s).find() || sub && has(s, "奖励", "增加", "再加", "加上", "补给")) return null;
        if (u.player != null && has(s, "给我", "罚我", "扣我", "我的经验", "我这边也", "我也", "我和", "和我")) return null;
        int n = u.amounts.get(0).value;
        if (n < (set ? 0 : 1) || n > 10000) return null;
        return LocalPlan.single("experience " + (set ? "set " : "add ") + target + " "
                + (sub && !set ? -n : n) + (level ? " levels" : " points"));
    }

    private static LocalPlan spawn(Utterance u, String target) {
        String s = u.text;
        if (!u.amounts.isEmpty() || u.subject != null || !has(s, "重生", "复活") || !MODE.matcher(s).find()
                || OFFSITE.matcher(s).find() || has(s, "传送", "那里", "那儿", "世界", "家门", "撤销", "清除", "解除", "删除", "床边", "床上", "回家", "床旁", "归来", "让P帮", "全局", "营地里")) return null;
        if (u.player != null && has(s, "到P", "在P", "P本人", "P的脚下", "P所在", "P站", "P的位置", "P的坐标", "P这里", "P脚下", "我的重生", "我的复活")) return null;
        if (u.position == null && !AT.matcher(s).find() || u.position != null && has(u.position, ".", "^")) return null;
        return LocalPlan.single("spawnpoint " + target + (u.position == null ? "" : " " + u.position));
    }

    private static LocalPlan summon(Utterance u) {
        if (u.subject == null || u.subject.mob == null || u.player != null || u.amounts.size() > 1
                || !SUMMON.matcher(u.text).find() || OFFSITE.matcher(u.text).find()) return null;
        String s = u.text;
        if (u.subject.item != null && !has(s, "召", "生成", "刷")) return null;
        if (!MOB_TERMS.matcher(s.replace('I', 'M')).replaceAll("").isEmpty()) return null;
        if (has(s, "小M", "变成", "在M", "给M", "召唤师", "它们给", "群", "召唤蛋", "召唤物", "变M")) return null;
        if (!u.amounts.isEmpty() && !MOB_COUNT.matcher(s).find()) return null;
        int n = u.amounts.isEmpty() ? 1 : u.amounts.get(0).value;
        if (n < 1 || n > 128 || "wither".equals(u.subject.mob) || "ender_dragon".equals(u.subject.mob) || "lightning_bolt".equals(u.subject.mob)) return null;
        return n == 1 ? LocalPlan.single("summon minecraft:" + u.subject.mob + " ~ ~ ~") : LocalPlan.summon(u.subject.mob, n);
    }

    private GroundedSlots() {}
}

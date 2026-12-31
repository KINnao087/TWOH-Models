package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Last-resort inference on a complete request. Two checkpoints vote on the action,
 * never on literal values. The typed decoder still owns scope, roles and bounds.
 * No free-form commands, kill, lightning or multi-step plans on this path.
 */
final class VerifiedRequest {
    private static final Pattern UNSAFE = Pattern.compile(
            "[?？;；:：/\"“”‘’<>《》【】]|(?:如果|要是|若|假|一旦|条件|一会|下次|明天|过会|稍后|之后|之前|后再|再给|再来|才|每|循环执行|定时|触发)"
            + "|(?:别|不(?!掉落)|勿|没|撤|否|取消|收回|算了|停手|打住|打断|停止|终止|中止|作罢|作废|拒绝|算啦|先等等|暂停执行|等(?!级)|暂缓|说|讲|念|问|听|告诉|示范|比如|例如|记录|地形|畅通|无障碍|必须|保证|务必|确保|天色|天一|一旦|一到|刚到|等到|房主|服主|管理员|让他|让她|转告|转达|台词|原话|例子|输入|教学|示例|写|解释|翻译|描述|发言|聊天|测试句|造句|给我看|猜|看看|查|确认|觉得|看过|刚才|刚刚|上次|已经|以前|想过|要不要|或|吗|呢|啥|么|哪|谁|怎样|怎么|为什么|几)"
            + "|(?:然后|接着|还要|并且|同时|顺便|以及|外加|一起|随机|附近|范围|所有|全体|大家|我们|咱们|他们|她们|队伍|选中|最近|同样|额外|大概|差不多|至少|最多|左右|无限|永久|自定义|模组|插件|指令|命令|升级版|脚本|背包里那)");
    private static final Pattern REQUEST = Pattern.compile(
            "给|发|送|塞|领|补|拿|来|要|帮|请|麻烦|弄|整|加|扣|减|刷|召|生成|放|传|移|带|拉|调|切|改|开|关|设|换|选|升|降|定|变|附|清|解除|解掉|上个|打上|恢复|锁|启用|禁用|开启|关闭|停掉");
    private static final Pattern PURPOSE = Pattern.compile(
            "(?:我(?:想|要|正|在|正要|准备|正在|这边)?(?:赶路|下矿|开荒|探险|跑图|装修|赶工|收拾东西|练手|拍照|录视频|做实验|测试|赶时间|出发|备货|升级装备|修装备|拍视频|喂[牛羊马鸡猪]|搬家|开箱|看风景)|"
            + "(?:方便我|留着|拿来|用来|我)?(?:赶路|跑图|拍照|练手|开荒|装修|附魔|下矿|测试|修东西|修装备|战斗|备用|探险|建房|盖房)用的?|"
            + "(?:我|这边|场地|地图|材料|房间|空地|新家|装备|工具|实验室|队伍)(?:已|都)?(?:准备好|选好|备齐|就绪|到位|完工|收拾好|搞定|布置好)了?)[啊呀啦]?");
    // A count can change the routing label in a network taught that only single
    // summons are possible. Normalize only that feature, not the actual slot.
    private static final Pattern MOB_TOKENS = Pattern.compile(
            "召唤出|召唤|召出|刷出|生成|叫出|变出|放出|弄出|出来|原地|脚底下|脚底|脚下|此地|这里|这儿|这边|这块|当前位置|当前坐标|所在位置|所在坐标|坐标|位置|站着|现在|马上|直接|麻烦|拜托|劳驾|帮忙|立刻|赶紧|帮|替|给|请|你|我|就|这|在|的|个|只|匹|头|条|名|召|刷|放|来|出|吧|啊|呀|呗|啦|下|N|M|,");
    private static final Pattern MOB_NUMBER = Pattern.compile("N(?=[只头名匹条个])");
    private static final Pattern EFFECT_WORDS = Pattern.compile("给|加|赋予|获得|施加|来|开|套|挂|上|整|安排|移除|解|消|清|去掉");
    private static final Pattern DANGEROUS = Pattern.compile(
            "击杀|杀死|消灭|杀掉|落雷|闪电|雷击|穿上|建造|造个|搭建|村庄|破坏|放置|清空|交易|回收|拿走|取走|丢掉|删除|交换|替换|卖|买|转交|转让|自带|带有|名字|命名|世界出生|指向|看向|准星|视线|维度|安全|附近|之外|周围|上空|副手|指定位置|被动|隐藏|粒子|附带|附加|翻倍|一半|半组|N倍|N半|N套|N次");

    static LocalPlan plan(String request, IntentModel fast, SemanticModel.Network first, SemanticModel.Network second) {
        String raw = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        if (UNSAFE.matcher(raw).find() || ExpansionModel.unsafeFallback(raw)) return null;
        String core = raw;
        int comma = raw.indexOf(',');
        if (comma >= 2 && comma == raw.lastIndexOf(',')) {
            String left = raw.substring(0, comma).trim(), right = raw.substring(comma + 1).trim();
            if (PURPOSE.matcher(left).matches()) core = right;
            else if (PURPOSE.matcher(right).matches()) core = left;
        }
        if (core.length() < 3 || RequestIntegrity.blocked(core) || RequestIntegrity.reportsAction(core)) return null;
        String normalized = ItemPhrasing.normalize(SpokenInput.alternate(core), fast.lexicon);
        if (normalized == null) return null;
        Utterance u = Utterance.scan(normalized, fast.lexicon);
        if (u == null || u.ambiguous || u.text.length() > 32 || DANGEROUS.matcher(u.text).find()
                || !REQUEST.matcher(u.text).find()) return null;
        String s = u.text;
        if (has(s, "过了", "好像", "能否", "给了", "发了", "传了", "开了", "变了", "改了", "用过", "试过", "看见", "看到", "准备", "计划", "提醒", "梦", "怕", "需要什么")) return null;
        boolean batch = u.subject != null && u.subject.mob != null && u.amounts.size() == 1
                && u.amounts.get(0).value > 1 && MOB_NUMBER.matcher(s).find();
        String input = batch ? MOB_NUMBER.matcher(s).replaceFirst("U") : u.modelInput();
        SemanticModel.Prediction a = first.predict(input), b = second.predict(input);
        if (a == null || b == null || !a.action.equals(b.action) || !a.accepts(.82f) || !b.accepts(.94f)
                || a.unknown > 2 || b.unknown > 2) return null;
        String action = a.action;
        switch (action) {
            case "KILL": case "KILL_MOB": case "LIGHTNING": case "CLEAR_EFFECTS":
            case "HEAL": case "FEED": case "MOVE": return null;
            case "SUMMON":
                if (u.subject == null || u.subject.mob == null || u.player != null || u.position != null
                        || u.subjects.size() != 1 || u.amounts.size() > 1 || !has(s, "召", "刷", "生成", "叫出", "放出", "变出", "弄出")
                        || !MOB_TOKENS.matcher(s).replaceAll("").isEmpty() || !RequestScope.matches(s, action, u)) return null;
                if (batch) {
                    int n = u.amounts.get(0).value;
                    if (n > 128 || "ender_dragon".equals(u.subject.mob) || "wither".equals(u.subject.mob)) return null;
                    return LocalPlan.summon(u.subject.mob, n);
                }
                break;
            case "GIVE":
                if (u.subject == null || u.subject.item == null || u.subjects.size() != 1 || u.position != null
                        || u.amounts.size() != 1 || has(s, "升级", "修改", "打造", "箱子里", "转给", "再", "以后", "收下", "缺", "差", "少", "回去")) return null;
                break;
            case "EFFECT": case "CURE":
                if (!EFFECT_WORDS.matcher(s).find() || u.position != null || has(s, "都", "全部", "全清", "清光", "全消", "全解", "一切")) return null;
                break;
            case "TP_COORD": case "TP_HERE": case "TP_TO": case "SPAWNPOINT":
                if (has(s, "前", "后面", "往", "朝", "向", "远", "近", "边上", "东", "南", "西", "北", "下方", "上方", "格外", "外面", "里面")) return null;
                break;
            default: break;
        }
        LocalPlan plan = LocalInterpreter.checked(u, action, true);
        return plan != null && plan.kind == LocalPlan.Kind.SINGLE ? plan : null;
    }

    private VerifiedRequest() {}
}

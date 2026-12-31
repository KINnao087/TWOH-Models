package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EN: Extract the operative clause only when the rest has an explicit, non-operative role.
 * Quoting, ordering a second task and scheduling the task are not polite modifiers.
 * 中文：只消去语义封闭的催促、客套和本人后续用途。不能删除实际需求中的“别”、条件或另一个动作。
 */
final class DirectRequest {
    private static final String WAIT_EVENT =
            "(?:天亮|天黑|白天|黑夜|晚上|明天|下次|下一局|下一轮|下次上线|下个整点|下个回合|(?:这场)?雨停"
            + "|我(?:回来|回家|回话|上线|重生|复活|同意|点头|确认|发口令|发信号)|血回满|第二次通知)";
    private static final Pattern IMMEDIATE = Pattern.compile(
            "(?:(?:不|不用|不需要|无需|别|不要|不必|莫)(?:再|继续)?"
            + "(?:等(?:到|着)?" + WAIT_EVENT + "?|(?:拖|留|推|排)到" + WAIT_EVENT
            + "|磨蹭|犹豫|拖延|延迟|倒计时|倒数|定时|(?:挑|选|掐|看)(?:日子|时间))"
            + "|(?:我|我这边)?(?:等不及|不想再?等|不打算再?等)|(?:倒计时|定时|延迟)就?(?:免|算)了"
            + "|就?现在|立刻|马上|当下|当场|赶紧|赶快|快点儿?|快|急用|抓紧时间|趁现在|这会儿|事不宜迟"
            + "|(?:别的|其他的|其余的)(?:先放放|等会儿?再说|我自己来)|插个队|救个急|就这一次"
            + "|(?:眼下|现在)?(?:最要紧|最急|最重要)的是这件事|(?:这个|这件事)(?:最急|优先)|(?:咱们)?先(?:来这个|把这事办了)"
            + "|劳驾|有劳|辛苦你|谢谢你?|麻烦你?(?:一下)?|拜托你?|帮(?:我)?个忙|帮忙|求你|先谢|来来来|搭把手|开始吧|请)[了啦啊吧呗哈呀]{0,2}");
    private static final Pattern PREFIX = Pattern.compile(
            "^(?:再忙也先|优先(?:处理|办)?(?:这个|这件事)?[：:]?|这会儿就|就现在|先(?=把|给|来|设|改|切|开|关|杀|召|从|传|调|清|发|加|移))");
    private static final Pattern RANGE = Pattern.compile("距(?:离)?我不超过(" + TimeExpressions.NUMBER + ")([格米])(?!内)");
    private static final Pattern FIRST_PERSON = Pattern.compile("给我|发我|送我|我自己|放到我|往我|把我|让我|我要|我想要|我需要");
    private static final String NAME = "(?:玩家)?[a-zA-Z_][a-zA-Z_0-9]{0,15}";
    // A name in a personal intention isn't the recipient of the grant.
    private static final Pattern OWN_PURPOSE = Pattern.compile(
            "我(?:自己)?(?:想|要|打算|准备)?(?:拿去(?:找|送|给|见)|带去|带给|拿给|去找)(?:" + NAME
            + "|队友|朋友|同伴)(?:那边|那里|那里用|用|备用)?");
    private static final Pattern BACKGROUND = Pattern.compile(
            "(?:" + NAME + "(?:也在玩|要过来了)|我(?:要去找|准备去找|打算去找|从)" + NAME + "(?:那边出发|那里出发)?)");
    private static final String ACTIVITY =
            "(?:刷怪|打怪|打龙|挖矿|挖地道|盖房子?|搭桥|铺路|修路|砍树|修房子|装修|建房|建家|建筑|附魔|种地|钓鱼|搬家|下矿|下洞|探索|下水|拍照|录(?:个)?视频|截图|跑图|赶路|赶路用|拍闪电|拍建筑|拍素材|做测试|测试|打架|战斗|撤退|赶工)";
    private static final String STATUS =
            "(?:(?:已经|现在|这边|刚才)?(?:快?(?:没血|饿死|饿|没吃的|掉下去|淹死)|肚子饿|受伤|卡死|卡住|被困住|打不过|追不上|掉队|人手不够|看不清|没出路|没路|想赶路|装备坏|经验不够|没粮|回不去|东西不够|要撤|得撤|打完|拍完|要下洞|要下矿)了?"
            + "|(?:想要|要|准备|打算|想|正在|需要|继续)" + ACTIVITY + "了?)";
    private static final Pattern SITUATION = Pattern.compile(
            "(?:(?:我自己|我|这里|这边|洞里|外面)?" + STATUS
            + "|(?:黑得|太暗了?|天黑|洞里)(?:啥也|什么都)?看不(?:清|见)(?:了)?|(?:外面|现在|天气)?(?:雨|雷雨|雪|天|太阳)(?:太大|太烦|烦死|太热|太晒|太暗|太黑)了"
            + "|(?:为了|用来|准备)?" + ACTIVITY + "(?:用|需要|去|要用)|(?:准备|我要|我想|我在|想|我要去|我准备|要)" + ACTIVITY + "了?"
            + "|(?:我)?(?:怕|担心)(?:摔死|掉进?岩浆|淹死|着火|迷路|被炸|掉下去)|(?:竞技场|游戏|比赛|训练场)(?:里|中)|搬家|开工|救命)[呢啊啦呀]?");
    private static final Pattern DECLARED_PURPOSE = Pattern.compile(
            "我(?:自己|继续|去|来|打算|想|要|准备|接着)?(?:挖|看下地形|看下建筑效果|看幻翼|听雨声|试(?:试|下)(?:引雷|激流|三叉戟)|" + ACTIVITY + ")[去呢啊吧了]?");
    // Resolve one explicit subject, never create a name from a player description.
    private static final Pattern ANTECEDENT = Pattern.compile(
            "^(?:(?:我(?:的)?)?(?:队友|朋友|玩家))?([a-zA-Z_][a-zA-Z_0-9]{0,15})" + STATUS
            + ",((?:现在|直接|赶紧|麻烦|请|快|先)?(?:给|把|让|替|帮|送|发|多发))[他她]([^,]+)$");
    private static final Pattern DELIBERATE = Pattern.compile(
            "^(?:让我|给|改|换|切|调|设|刷|麻烦|先|开|关|拉|送|请|发|补|叫|帮|传|带|上|拿|把|现在|快|直接|清|召|杀|击杀|用|来|求|加|立刻|多|我要)");

    private DirectRequest() {}

    // Normalize an entire unqualified self-mode request, never a substring of a question.
    private static final Pattern SELF_MODE = Pattern.compile(
            "(?:(?i:TWOH) +)?(?:请|麻烦|帮我|来|现在)?(?:把我|给我)?(?:变|调|换|切|改|设|切换|更换|调整)(?:成|到|为)"
            + "(创造|生存|冒险|旁观|观察者)(?:模式)?[吧呀啊]?");

    static String unwrap(String request) {
        if (request == null || request.length() > 100) return request;
        String text = request.trim().replace('，', ',');
        Matcher mode = SELF_MODE.matcher(text);
        if (mode.matches()) return "切换到" + mode.group(1).replace("观察者", "旁观") + "模式";
        if (text.startsWith("给予我")) text = "给我" + text.substring(3);
        int first = text.indexOf(',');
        if (first >= 0) {
            Matcher named = ANTECEDENT.matcher(text);
            if (named.matches()) return named.group(2) + "玩家" + named.group(1) + " " + named.group(3);
            String left = text.substring(0, first).trim();
            String right = text.substring(first + 1).trim();
            if (IMMEDIATE.matcher(left).matches() ||
                    BACKGROUND.matcher(left).matches() && FIRST_PERSON.matcher(right).find() ||
                    DELIBERATE.matcher(right).find() && SITUATION.matcher(left).matches()) {
                text = right;
            }
            int last = text.lastIndexOf(',');
            if (last >= 0) {
                String tail = text.substring(last + 1).trim();
                int end = tail.length();
                while (end > 0 && "。!！ ".indexOf(tail.charAt(end - 1)) >= 0) end--;
                tail = tail.substring(0, end);
                String core = text.substring(0, last).trim();
                if (IMMEDIATE.matcher(tail).matches() || DECLARED_PURPOSE.matcher(tail).matches() ||
                        FIRST_PERSON.matcher(core).find() && OWN_PURPOSE.matcher(tail).matches()) {
                    text = core;
                }
            }
        }
        Matcher prefix = PREFIX.matcher(text);
        if (prefix.find()) text = text.substring(prefix.end()).trim();
        return RANGE.matcher(text).replaceAll("距离我$1$2内").replace("观战模式", "旁观模式").replace("日升日落", "昼夜循环")
                .replace("朝我看的方向", "向前").replace("向我看的方向", "向前")
                .replace("食物值", "饥饿值")
                .replace("帮我满血", "帮我回满血").replace("帮我满饱食", "帮我补满饱食");
    }
}

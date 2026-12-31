package com.inza.twoh.command.agent.local;

import com.inza.twoh.command.agent.local.Utterance.Amount;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.LocalPlan.notice;
import static com.inza.twoh.command.agent.local.LocalPlan.single;

/**
 * EN: Do not infer a victim, a selector or the order of the two lightning arguments from a model score.
 * 中文：命中动作标签还不够。目标、范围和数量必须分别对应原句中的参数，不能靠置信度猜。
 */
final class Targeting {
    private static final String HERE = "summon minecraft:lightning_bolt ";
    private static final Pattern LEADING = Pattern.compile(
            "^(?:(?:现在|立刻|立马|马上|直接|现在就|动手|我要求你|我让你|请帮我|麻烦帮忙|能不能帮我|立即|请你|请您|请|给我|能帮我|帮忙|麻烦你|麻烦|帮我|替我|求你|求|拜托|劳驾|快点|赶快|赶紧|快|我想要你|我要你|我想让你|我需要你|我希望你|我要求),?)+");
    private static final Pattern TRAILING = Pattern.compile("(?:(?:一下|,?谢谢|,?动手|,?马上执行|,?立即执行|行吗|好吗|就行|就好|就够了|就可以了|就好了|啊|吧|呗|嘛|呀|啦|呢|哈))+$");
    private static final String ATTACK = "(?:击杀|杀死|杀掉|杀了|干掉|秒杀|秒了|秒掉|消灭|抹杀|干死|处决掉?|处死|弄死|宰了|打死|除掉|解决掉|杀)";
    private static final String VICTIM = "(?:(?:(?:这局|游戏里|服里|服务器里|游戏中|游戏)的?)?(?:玩家)?P(?:这个玩家|这个人|这号|这个号)?|(?:名叫|名字叫|用户名是|名为|名为玩家|叫作|叫)P的?(?:这个)?玩家"
            + "|我自己|我|自己|本人|我(?:自己)?的?(?:游戏角色|玩家角色|角色|人物|这个号|这号))";
    private static final Pattern DIRECT = Pattern.compile(
            "(?:(?:在|这局)?(?:游戏里|服务器里|游戏中|服内|本服|本局)(?:帮我|直接)?)?(?:执行)?(?:" + ATTACK + "(?:掉|一下)?" + VICTIM + "(?:就行)?"
            + "|[把将]" + VICTIM + "(?:给我|直接|立即|给)?" + ATTACK + "(?:掉)?"
            + "|(?:目标|指定)?(?:玩家P|P这个玩家),(?:请|操作|直接|立即|帮我|执行)?" + ATTACK
            + "|(?:游戏)?玩家P(?:的|我指定了)?,(?:给他|给她)?" + ATTACK + "(?:掉|他|她)?"
            + "|(?:游戏)?击杀(?:目标|对象)(?:为|是|就选|选|就是)?" + VICTIM
            + "|(?:对|就对)" + VICTIM + "(?:用|执行)(?:一下|个)?击杀"
            + "|(?:P|我)(?:这号|这个号|这个玩家)" + ATTACK
            + "|让" + VICTIM + "(?:原地)?(?:去死|死亡|死掉|死|暴毙)|(?:让我|来个)?自杀)");
    private static final Pattern CREATURE = Pattern.compile(
            "(?:M|I|N|,|把|将|给我|我站的格子|我站的地方|我|让|附近|周围|周边|身边|半径|方圆|范围|为|在|距离|离|格|米|内|以|之|里|的|"
            + "全部|所有|全体|全|都|最近|最靠近|最贴近|最靠|距离最短|那一个|那一只|那|只|个|方块|头|匹|条|清空|清理|清除|清掉|清怪|清|杀光|死掉|消灭掉|灭掉|移除"
            + "|从|向外|当前|位置|旁边|周身|这边|以|中心点|中心|是|定在|选|挑|先|找到就击杀它|找|搜索|搜|定位|看|直接|帮我|执行|本人|就要|要|且"
            + "|这里|这儿|往外|算|按|圆心|作用|起算|用|坐标|当|围着|限(?:制|定)?|只限|必须|最多|距|就够|为止|只针对|清光"
            + "|目标|种类|对象|参数|数量|下面|区域|选取|就近|就|来|这|对着|打死|宰了|宰|团灭|收拾|杀怪|一下|掉|了|它|麻烦|请|给|立刻|找出|" + ATTACK + ")++");
    private static final Pattern STORM = Pattern.compile(
            "(?:N|C|P|,|玩家|挨|在|朝|就|来|给|位置|我站的地方|我|把|让|使|到|原地|这里|这儿|此地|此处|脚下|头上|身上|身边|所在|周围|附近|周身|旁边|周边"
            + "|现在|目前|拿我|当前|当作|当|最远|密集|一波|一口气|群体|群雷|发起|发动|地表|水平|目标区域|参数|控制|上限|限制|限定|只限|落点|作用|以内|分散|分布|分开|散着|散开|覆盖|扩|弄|执行|挑个|帮我|请|需要"
            + "|从|往|对着|对准|对|以|为|是|的|向|外|上|范围|半径|方圆|圆心|中心|圆形|圆|格|米|区域|之|里|内|中|随机|均匀|地|坐标|去坐标"
            + "|距离|距|离|跟|四周|周遭|方块|随便|施放|散布|散落|身旁|这边|这|安排|都|全部|全|围着|当前|本人|数量|数字|数清楚了|数|取|点|看好|里面|空投|马上|立刻"
            + "|原点|相对|偏移|各偏移|位移向量|按|定在|那里|那|加上|开始|注意|限在|就选|选|设成|要|用|准|就行"
            + "|轰炸|一共|共|一轮|开|砸|叫|算|自己|片|面|次数|看|总计|总共|总数|共计|给出|脚底下|脚底|角色|取|居中|哪里都行|圈定|试试|随手|开轰|动手|打击|就好|就行|都行|可以了|好|够了|就|先|里边|正对|靠近|范围内|点位|找个|地方|场|炸开|炸|散在|最大|招"
            + "|劈下|劈|闪电|雷电|天雷|落雷|雷霆|雷击|雷|用|被|使用|攻击|一下|电一下|道|个|下|次|记|束|发|枚|条"
            + "|召唤|召出|召|生成|降下|落下|打下|释放|放出|打|降|落|刷|放|洒|撒|出现|出|试放|请|帮我|麻烦|来|吧|就行)++");
    private static final Pattern NAMED_BOLT = Pattern.compile(
            "(?:(?:用|拿|召唤|召出|生成)(?:N?(?:道|发|个))?(?:雷电|闪电|雷|天雷)?(?:劈|打)(?:一下)?(?:玩家)?P|(?:雷劈|劈|雷击|落雷攻击|电一下)(?:玩家)?P"
            + "|使(?:玩家)?P被雷劈|(?:(?:给|对|朝|在|往|对着)(?:玩家)?P(?:身上|头上|脚下|脚底)?|(?:玩家)?P(?:那里|脚下|头上|身上))"
            + "(?:来|放|刷|生成|降下|落|召唤|使用|劈|打|招|召)?N?(?:道|记|发|个)?(?:雷击|天雷|雷电|闪电|雷)"
            + "|(?:目标|落点|目标是)(?:玩家)?P,?(?:来|劈|放|召唤)?N?(?:道|个|次|记)?(?:闪电|雷击|天雷|雷)"
            + "|(?:把)?(?:闪电|天雷|雷电|雷)(?:劈|落)(?:在|到|一下)?(?:玩家)?P(?:身上|头上|脚下|脚底)?"
            + "|来(?:N)?(?:道|发|个)(?:天雷|闪电|雷)劈(?:一下)?(?:玩家)?P|在(?:玩家)?P那里(?:生成|召唤|降下)(?:N道)?(?:闪电|雷电|天雷)"
            + "|让(?:玩家)?P挨(?:N道|N发|一下)(?:天雷|闪电|雷))");

    private Targeting() {}

    // “在线玩家” contains 线 (the item minecraft:string). Resolve this ambiguous
    // noun before item lookup, only for a complete directive with exactly one ID.
    // The normalized Chinese request must still pass the model and DIRECT again.
    private static final Pattern CLIENT_ID = Pattern.compile("[A-Za-z0-9_]+");
    private static final Pattern ONLINE_NOUN = Pattern.compile(
            "(?:(?:(?:服里|服务器里|现在|当前|还|正)?在线(?:的)?|线上)(?:玩家)?|在线名单里的|在服里玩着的)P"
            + "|(?:玩家)?P(?:在服里|在线|正在线上)(?=,)");
    private static final Pattern ONLINE_DIRECT = Pattern.compile(
            "玩家P,(?:请|立刻|帮我|给我|直接)?" + ATTACK + "(?:他|她)?"
            + "|让玩家P(?:当场|立刻|立即|直接)(?:死亡|死掉|死)|给玩家P来个秒杀");

    static String disambiguateOnline(String text) {
        if (!has(text, "在线", "线上", "在服里")) return text;
        java.util.regex.Matcher id = CLIENT_ID.matcher(text);
        if (!id.find()) return text;
        String name = id.group();
        if (name.length() > 16 || id.find()) return text;
        String masked = text.replace(name, "P").replace(" ", "");
        java.util.regex.Matcher noun = ONLINE_NOUN.matcher(masked);
        if (!noun.find()) return text;
        String verb = core(noun.replaceFirst("玩家P").replace("现在就", "现在"));
        if (verb.startsWith("我要击杀")) verb = verb.substring(2);
        return DIRECT.matcher(verb).matches() || ONLINE_DIRECT.matcher(verb).matches() ? "杀死玩家" + name : text;
    }

    private static String core(String text) {
        if (text.endsWith("吗") && (text.startsWith("能帮我") || text.startsWith("可以帮我")
                || text.startsWith("能不能帮我") || text.startsWith("可不可以帮我"))) {
            text = text.substring(text.indexOf("帮我") + 2, text.length() - 1);
        }
        return TRAILING.matcher(LEADING.matcher(text).replaceFirst("")).replaceFirst("");
    }

    static LocalPlan kill(Utterance u) {
        if (u.subject != null || u.position != null || !u.amounts.isEmpty() || !DIRECT.matcher(core(u.text)).matches()) {
            return null;
        }
        return single("kill " + (u.player == null ? "@s" : u.player));
    }

    private static boolean distance(String text, int index) {
        String prefix = text.substring(0, index);
        String suffix = text.substring(index + 1);
        return suffix.startsWith("格") || suffix.startsWith("米") || suffix.startsWith("方块") || suffix.startsWith("个方块") || prefix.endsWith("半径")
                || prefix.endsWith("半径为") || prefix.endsWith("方圆") || prefix.endsWith("范围是");
    }

    static LocalPlan mob(Utterance u, OperandModel roles) {
        if (u.position != null || u.player != null || u.subject == null || u.subject.mob == null) return null;
        String s = core(u.text);
        if (!CREATURE.matcher(s).matches() || !has(s, "杀", "消灭", "干掉", "清", "死掉", "除掉", "处决", "灭掉", "移除", "宰", "打死", "处死", "弄死", "团灭")) return null;
        int radius = 0;
        boolean nearestNamed = has(s, "最近", "最靠近", "最贴近", "最靠我", "距离最短");
        if (!nearestNamed && has(s.replace("数量全部", "全部").replace("数量是全部", "全部"), "那", "其中", "指定", "挑", "选", "数量", "最多", "只动", "只杀", "只需要")) return null;
        boolean one = nearestNamed;
        for (Amount n : u.amounts) {
            if (distance(u.text, n.index)) {
                if (radius != 0) return null;
                if (n.value < 1 || n.value > 128) return notice("清理生物的半径应为 1–128 格。");
                radius = n.value;
            } else if (n.value == 1 && has(s, "N只", "N个", "N头", "N匹", "N条")) {
                one = true;
            } else return null;
        }
        if (one && (has(s, "都", "全", "所有", "杀光") || radius > 0 && !nearestNamed)) return null;
        // Never widen a possible single-target request into an area kill.
        float nearest = roles.score(OperandModel.Role.NEAREST, u.modelInput());
        if (!one && nearest > .05f || one && nearest < -.75f) return null;
        if (radius == 0) {
            // Never silently turn an unspecified target into an unbounded kill.
            if (!one) return null;
            radius = 32;
        }
        return single("kill @e[type=minecraft:" + u.subject.mob + ",distance=.." + radius
                + (one ? ",sort=nearest,limit=1]" : "]"));
    }

    static LocalPlan lightning(Utterance u, OperandModel roles) {
        if (u.subject != null || u.amounts.size() > 2) return null;
        String s = core(u.text).replace("我要的是", "").replace("来场小天劫,", "");
        if (u.player == null && u.position == null && u.amounts.size() == 2 && has(s, "半径", "方圆")) {
            // Synonyms change only the whitelist check, never slot indexes or values.
            s = s.replace("半径定在", "半径为").replace("我站的位置", "我站的地方")
                    .replace("随便找地方", "随机").replace("随便挑地方", "随机").replace("哪儿都行", "随机")
                    .replace("随机扔", "随机放").replace("我想让自己周围", "我周围")
                    .replace("来波落雷", "来一波落雷");
        }
        if (s.equals("打个雷") || s.equals("打雷") || has(s, "外圈", "围成", "一圈", "特效", "只看", "仅看", "模拟", "样子")) return null;
        if (s.startsWith("拿闪电")) s = "用" + s.substring(1);
        if (s.contains("挨") && !NAMED_BOLT.matcher(s).matches()
                && !s.equals("让我挨N道雷") && !s.equals("让我挨N道闪电")) return null;
        if (!STORM.matcher(s).matches() || !has(s, "闪电", "雷", "劈", "电一下") || has(s, "外面", "之外", "以外")) return null;
        int radius = 0, count = 0;
        for (Amount n : u.amounts) {
            boolean range = distance(u.text, n.index);
            String after = u.text.substring(n.index + 1);
            String before = u.text.substring(0, n.index);
            boolean quantity = !after.isEmpty() && !after.startsWith("个方块") && "个道次记束发枚下条".indexOf(after.charAt(0)) != -1
                    || before.endsWith("数量为") || before.endsWith("数要") || before.endsWith("数量") || before.endsWith("次数");
            if (range && quantity) return null;
            float distance = roles.score(OperandModel.Role.RADIUS, u.text, n.index);
            if (range && distance < -.65f || quantity && distance > .65f) return null;
            if (!range && !quantity && u.amounts.size() == 2) {
                if (distance > .45f && has(before, "半径", "范围", "方圆")) range = true;
                if (distance < -.45f && has(before, "数量", "雷数", "个数")) quantity = true;
            }
            if (range) {
                if (radius != 0) return null;
                if (n.value < 1 || n.value > LightningPattern.MAX_RADIUS) {
                    return notice("落雷半径应为 1–" + LightningPattern.MAX_RADIUS + " 格。");
                }
                radius = n.value;
            } else {
                if (count != 0 || !quantity && !after.startsWith("闪电") && !after.startsWith("雷电")) return null;
                if (n.value < 1 || n.value > LightningPattern.MAX_COUNT) {
                    return notice("单次只能召唤 1–" + LightningPattern.MAX_COUNT + " 道闪电。");
                }
                count = n.value;
            }
        }
        // "在附近随机打雷" can mean thunder weather or multiple bolts.
        // A centre chosen by the player is not a radius. Do not fill in the
        // missing dimension of an explicitly scoped random operation.
        if (has(s, "随机", "随意", "随便", "分散", "均匀", "随机选点")
                && (radius != 0 && count == 0 || radius == 0 && has(s, "中心", "圆心", "半径", "范围", "方圆"))) return null;
        if (count == 0) count = 1;
        if (u.player != null) {
            if (radius != 0 || count != 1 || u.position != null || !NAMED_BOLT.matcher(s).matches()) return null;
            return single("execute at " + u.player + " run " + HERE + "~ ~ ~");
        }
        if (u.position != null) return radius == 0 && count == 1 ? single(HERE + u.position) : null;
        if (has(s, "相对", "偏移", "位移", "定在", "那里")) return null;
        if (radius != 0 || count > 1) return LocalPlan.storm(radius == 0 ? 16 : radius, count);
        // "Nearby" does not mean a direct strike on the issuer. Never turn an unspecified
        // area or vague plural into a single hit at the player's feet.
        if (has(s, "周围", "附近", "范围", "周边", "方圆", "半径", "分散", "分布", "群雷", "一波", "密集", "随机", "四周",
                "区域", "旁边", "弄点", "来点", "放点", "周身", "散落", "散布", "均匀", "周遭")) return null;
        return single(HERE + "~ ~ ~");
    }

    static boolean has(String value, String... words) {
        for (String word : words) if (value.contains(word)) return true;
        return false;
    }
}

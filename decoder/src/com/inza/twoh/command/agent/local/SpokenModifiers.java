package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;
import static com.inza.twoh.command.agent.local.LocalPlan.single;

/** Handle typed modifiers before generic effect and movement fallbacks. */
final class SpokenModifiers {
    private static final String[] HELD = (
            "H S N I P , 把 将 对 给 我 我的 自己 正 现在 当前 这次 今天 这回 给我 麻烦 帮我 请 帮忙 直接 先 马上 立刻 在 让 我想 选中 选中的 是 就 目标 目标是 目标选 上 去 来 打 加 加上 打上 弄 搞 来个 弄个 整个 打个 加个 强化 增加 升到 升至 " +
            "玩家 主手 主手上 手 手持 手里 手中 手上 这 那 这个 这件 这把 这双 这顶 这边 这柄 那把 那件 那双 那顶 物品 道具 武器 装备 当前装备 它 它们 手里的 手持的 手上这把 现在拿着的 拿 拿着 拿好 抓 抓着 握 握着 到 在 把 已经 刚 刚刚 拿在 拿到 " +
            "的 个 级 等级 满级 拉满 最高级 附魔 附上 附 附到 附在 附个 附加 附上去 附魔到 附上个 级附魔 要 要的 就是 吧 呐 啊 一下 好 好了 了 啦 呗 呢 只 这次 级别 点 上去"
            ).split(" ");
    private static final Pattern RANK = Pattern.compile("(?:N级|等级(?:为|是)?N|[HS](?:打到|加到|升到)?N)");
    private static final Pattern EFFECT_CLEAR = Pattern.compile(
            "(?:把我(?:的|身上|身上的)?|我(?:的|身上|的身上|挂着的)?|给我)?"
            + "(?:所有|全部|正面和负面|增益和减益|增益与减益|正面负面)?(?:状态效果|药水效果|状态|效果)"
            + "(?:一起|全部|全都|全|都|统统|通通)?(?:撤了|清了|清除|清空|清掉|解除|取消|移除|去掉|撤掉|解掉)");
    private static final Pattern FULL_FOOD = Pattern.compile(
            "(?:把|给|帮)?(?:我|我自己)(?:的|身上的)?(?:饥饿|饱食|食物|饱腹)(?:值|度|条)?(?:一次|直接|马上)?(?:加满|补满|回满|拉满|恢复满|恢复到满|填满)");
    private static final Pattern FULL_HP = Pattern.compile(
            "(?:玩家)?P(?:残了|没血了|残血了|快死了|血不多了|血量见底了|快撑不住了|要死了),"
            + "(?:快|赶紧|马上|请|立刻)?(?:给|让|把|帮)?[他她](?:把)?(?:血量|血|生命值)?(?:奶满|回满|加满|补满|恢复满|恢复到满)(?:血|血量|生命值)?");
    private static final Pattern FORWARD = Pattern.compile(
            "(?:我)?(?:朝着|朝|沿着|照着|顺着|顺|照|按|向|往)?(?:我)?(?:当前的?|现在的?)?(?:准星(?:指的|指向的)?|面朝的|朝向的|瞄准的|瞄的|看的|视角的?|看着的|面向的)"
            + "(?:方向|前方|向前|往前)?(?:把我|让我|给我)?(?:闪现|传送|送|传|瞬移|移动|位移)(?:我)?(?:向前|往前|出去|前进)?N(?:米|格|个方块)(?:远|去)?"
            + "|(?:把我|给我|让)?(?:传送|传|移动|送|瞬移|闪现)(?:我)?(?:到|去)?(?:我)?(?:准星指向的|瞄准的|视角正|面朝的|所看的)前方N(?:米|格|个方块)(?:处|远)?(?:,用瞬移|,用传送)?"
            + "|我(?:看|面朝|朝向|瞄)(?:哪儿|哪里|哪)就往(?:哪儿|哪里|哪)(?:瞬移|传送|传|闪现)(?:我)?N(?:米|格|个方块)");
    private static final Pattern BACK = Pattern.compile(
            "(?:我想|我要|把我|我|往|给我|让我)?(?:朝|沿|顺着|沿着|向|按)?(?:我)?(?:现在的?|当前的?)?(?:准星|视角|朝向|面朝方向)(?:的)?"
            + "(?:反方向|背后|倒退|后退|往后|向后)(?:直接)?(?:瞬移|传送|传|闪现|退|移动|平移|位移)?N(?:米|格|个方块)(?:,直接瞬移|,用传送|,直接传送)?");
    private static final Pattern RISE = Pattern.compile(
            "(?:原地)?(?:把我|我的位置|我|我的高度|给我|让我)?(?:原地)?(?:向上|往上|上升|抬高|上移|升高|往高处|高度加)"
            + "(?:传送|传|挪|闪现|移动|瞬移|位移|上升|抬高|升)?N(?:格|米|个方块)(?:,直接瞬移|,直接传送|,用传送)?");
    private static final Pattern AXIS_Y = Pattern.compile(
            "(?:把|将)?我(?:的)?(?:高度|高度轴|高度坐标|高度轴坐标)(加|减|增加|降低|减少)N(?:米|格|个方块)?(?:,?水平位置不变)?(?:,直接传|,直接传送|,用传送)");
    private static final String PLAYER = "(?:玩家)?P";
    private static final String ONE_BOLT = "(?:N?(?:道|记|发|个|束))?(?:闪电|落雷|天雷|雷电|雷击|雷)";
    private static final String AT = "(?:的)?(?:头顶|头上|所在的位置|站的地方|身上|那里|脚下|脚底|脚底下|那儿|那|当前位置|位置|坐标)";
    private static final Pattern AT_PLAYER = Pattern.compile(
            "(?:(?:给我|我要|我想|请|把|给我把)?(?:用|拿|召唤|召出|发|来|丢|打|引|落|降)?" + ONE_BOLT
            + "(?:去|直接)?(?:劈|劈在|劈到|打|打到|打在|击中|引到|送给|砸到|击中|落在|降到|攻击)(?:一下)?" + PLAYER + AT + "?"
            + "|(?:在|对|给|朝|往|向|让|送给|来给|对着|朝着)?" + PLAYER + AT + "?(?:来上|吃|来|挨|放|打|降|降下|落|召唤|召|劈下|劈|砸|生成|引来|刷出|整|送|挨上|放下)" + ONE_BOLT
            + "|(?:我要|我想|请|直接|马上|立刻)?(?:用雷劈|雷击|雷劈|用闪电劈|拿雷劈|用天雷劈|来道雷劈)" + PLAYER
            + "|(?:给|送给)(?:那个|这个)?叫P的(?:玩家)?(?:来|劈|送|打)?" + ONE_BOLT
            + "|送给" + PLAYER + ONE_BOLT + ")");
    private static final Pattern REPLENISH = Pattern.compile(
            "(?:(?:帮|给|为|让|替|把)?" + PLAYER + "(?:的|身上的|把)?(?:血|血量|生命值|血条|生命)?(?:直接|赶快)?(?:回满血|回满|奶满|加满|补到上限|加到上限|恢复到上限|治疗到满血|补满血|加到满血|恢复满血|补到满血)"
            + "|(?:把|让)?(?:奶|治疗|回血给)" + PLAYER + "(?:到满血|满血|到满|到血量全满|一口))");
    private static final Pattern FEED_PLAYER = Pattern.compile(
            "(?:把|给|帮|让|替)?" + PLAYER + "(?:跑饿了|没吃的了|快饿死了|饿了|肚子饿了|没体力了),(?:帮|给|替)?(?:他|她)?(?:喂饱|恢复饥饿值|补满饥饿值|把饱食度加满)"
            + "|(?:把|给|帮|让|替)?" + PLAYER + "(?:的)?(?:饥饿值?|饱食度|饥饿条|肚子|饱腹度)(?:补满|加满|拉满|填满|恢复满)");
    private static final String BOLT = "(?:闪电|天雷|雷击|雷霆|落雷|雷电|雷)";
    private static final String ONE = "(?:N?(?:道|记|发|条|个|束|次))?";
    private static final String STRIKE = "(?:降下|落下|放下|释放|落|打|砸|来|劈下|劈|召唤|引来|召|放|赐|招|召来|生成|降|投下)";
    private static final String SELF = "(?:本人|我本人|我(?:自己|本人)?的?(?:脚下这格|脚下|身上|头上|头顶|当头|脚底|这儿|现在的位置|所在之处|当前位置|现在站的地方|站的位置|所在的位置|站着的地方|脚底下|这格|这里|这)?)";
    private static final Pattern SELF_BOLT = Pattern.compile(
            "(?:(?:给我|给|请|朝|在|往|让|冲|向|对|赐)?(?:就|直接)?" + SELF + "(?:当头|直接|正上方|当场)?" + STRIKE + ONE + BOLT
            + "|(?:给|赐|请给)" + SELF + "(?:当头|正中)?" + ONE + BOLT
            + "|(?:把|将|让|用|拿|放|召唤)?" + ONE + BOLT + "(?:劈|打|砸|落|降落|降下|召唤|召|放|劈到|打到|击中|正中|劈中|劈在|打在|落到|砸到)(?:到|在)?" + SELF + "(?:N次|一下|试试)?"
            + "|" + BOLT + "(?:来|给我来|降下)" + ONE + ",?(?:击中|劈中|打中|落在|正中|打在|砸在|冲|对准)" + SELF
            + "|以" + SELF + "(?:作为|当作|为)(?:目标|落点|落雷点|坐标),?" + STRIKE + ONE + BOLT + ")");
    private static final Pattern NAMED_BOLT = Pattern.compile(
            "(?:(?:就)?(?:在|对|给|朝|往|向|让)(?:玩家)?P(?:的)?(?:头顶|头上|所在的位置|身上|那里|脚下|脚底|当前位置|当前坐标|坐标|所在之处|当前的位置|当头)?"
            + "(?:来|挨|放|打|降|降下|落|召唤|召|劈下|劈|砸|生成)(?:N?(?:道|记|个|发))?(?:雷电|雷|落雷|天雷|闪电)"
            + "|(?:劈|打|砸)(?:一下|中)?(?:玩家)?P,?用" + ONE + BOLT
            + "|(?:给|让|使)(?:玩家)?P(?:被|挨)" + ONE + BOLT + "(?:命中|击中|劈中|劈|打中|打到)(?:N次|一下)?"
            + "|(?:对|朝|向|给)(?:玩家)?P(?:发动|释放|来|使用)" + ONE + "(?:定点|定向)?" + BOLT
            + "|" + ONE + BOLT + ",?(?:送给|给|请打在|劈在|落在)(?:玩家)?P(?:头上|头顶|身上|脚下)?"
            + "|(?:拿|用|来)?(?:N?(?:道|个|记))?(?:天雷|闪电|雷电|雷)(?:劈|劈一下|砸|打|打到|劈到|击中)(?:玩家)?P(?:身上|头上|头顶|的头上|的身上)?(?:一次|N次|一下)?(?:试试)?)");

    static LocalPlan apply(Utterance u, String label, String s, IntentModel model) {
        if (u.position != null || u.amounts.size() > 1) return null;
        int n = u.amounts.isEmpty() ? 0 : u.amounts.get(0).value;
        if ("ENCHANT".equals(label) && u.subject != null && u.subject.enchant != null) {
            if (has(s, "将来", "正在主手", "我自己正在", "我自己给", "正在附", "我给", "我自己附", "我自己加", "顺便", "装备着")) return null;
            if (u.player != null && (has(s, "让P", "让玩家P", "P来", "P给我", "P帮", "P替", "我手", "我的", "我拿", "P把我")
                    || !has(s, "P主手", "P的主手", "P手", "P拿", "P的手", "P现在手", "P握", "P当前", "P正在", "给P", "给玩家P"))) return null;
            if (u.heldItem != null && !model.canEnchant(u.heldItem, u.subject.enchant)) return null;
            if (!has(s, "附", "打", "强化", "加", "上个", "上N", "上H", "上S", "来个", "弄个")
                    || !has(s, "手", "拿", "握", "附魔", "附上", "武器", "装备", "附在")
                    || !SpokenTargets.covered(s, HELD)) return null;
            boolean max = has(s, "满级", "拉满");
            if (!u.amounts.isEmpty() && (max || !RANK.matcher(s).find())) return null;
            int rank = max ? u.subject.level : u.amounts.isEmpty() ? 1 : n;
            if (rank < 1 || rank > u.subject.level) return null;
            String target = u.player == null ? "@s" : u.player;
            return LocalPlan.enchant("enchant " + target + " minecraft:" + u.subject.enchant + " " + rank, u.heldItem, target);
        }
        if (u.subject != null) return null;
        if ("LIGHTNING".equals(label) && u.player == null && (u.amounts.isEmpty() || n == 1)
                && has(s, "本人", "头上", "头顶", "当头", "身上", "脚", "站", "位置", "落点", "我这", "我自己",
                        "朝我", "冲我", "对我", "瞄准我", "击中我", "劈我", "正中我", "我所在", "砸我", "劈中我")
                && SELF_BOLT.matcher(s).matches() && has(s, "劈", "来", "打", "落", "引", "召", "招", "降", "砸", "给我", "放", "击中", "赐"))
            return single("summon minecraft:lightning_bolt ~ ~ ~");
        if ("LIGHTNING".equals(label) && u.player != null && (u.amounts.isEmpty() || n == 1)
                && (NAMED_BOLT.matcher(s).matches() || AT_PLAYER.matcher(s).matches())) {
            return single("execute at " + u.player + " run summon minecraft:lightning_bolt ~ ~ ~");
        }
        if (u.player != null) {
            if ("FEED".equals(label) && u.amounts.isEmpty() && FEED_PLAYER.matcher(s).matches())
                return single("effect give " + u.player + " minecraft:saturation 1 19");
            if ("HEAL".equals(label) && u.amounts.isEmpty() && (FULL_HP.matcher(s).matches() || REPLENISH.matcher(s).matches())) {
                return single("effect give " + u.player + " minecraft:instant_health 1 5");
            }
            return null;
        }
        if ("MOVE".equals(label) && n >= 1 && n <= 2048) {
            if (FORWARD.matcher(s).matches()) return single("tp @s ^ ^ ^" + n);
            if (BACK.matcher(s).matches()) return single("tp @s ^ ^ ^-" + n);
            if (RISE.matcher(s).matches()) return single("tp @s ~ ~" + n + " ~");
            java.util.regex.Matcher y = AXIS_Y.matcher(s);
            if (y.matches()) return single("tp @s ~ ~" + (y.group(1).contains("加") ? n : -n) + " ~");
        }
        if (!u.amounts.isEmpty()) return null;
        if ("FEED".equals(label) && FULL_FOOD.matcher(s).matches()) return single("effect give @s minecraft:saturation 1 19");
        if ("CLEAR_EFFECTS".equals(label) && EFFECT_CLEAR.matcher(s).matches()) return single("effect clear @s");
        return null;
    }

    private SpokenModifiers() {}
}

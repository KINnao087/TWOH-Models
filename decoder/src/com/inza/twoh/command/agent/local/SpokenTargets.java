package com.inza.twoh.command.agent.local;

import com.inza.twoh.command.agent.local.Utterance.Amount;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Additional inflections for high-impact actions. These rules constrain a neural proposal;
 * they never derive an intent or an operand from the nearest word or a floating-point score.
 */
final class SpokenTargets {
    private static final String ATTACK = "(?:击杀|斩杀|斩了|击毙|终结掉|杀死|杀掉|杀了|干掉|秒杀|秒了|秒掉|搞死|灭了|消灭|抹杀|干死|处决掉?|强制处死|处死|弄死|处以死刑|判死|判死刑|宰了|宰掉|打死|除掉|解决掉|刀了|刀死|噶了|一击必杀|杀)";
    private static final String WHO = "(?:(?:我(?:的)?)?(?:服里(?:的)?|这个服的|服务器上的?|服内的?|游戏中的|这位|这个|指定的?|在线的?|那个)?(?:玩家|游戏玩家|队友|队员|队长|朋友|测试号|小号|对手|人|敌对玩家|敌人|游戏角色|角色|账号|号)?"
            + "(?:名为|名叫|名字是|名字叫|叫作|叫做|叫|是|为)?P(?:这个人|这个游戏角色|这玩家|这个玩家|这位玩家|这名玩家|这家伙|这个号|这号|这个角色|的玩家|的那位玩家|的这个玩家|的那位|的那个人|的人)?)";
    private static final String DO = "(?:(?:给我|请|帮我|直接|给|就|原地|马上|立刻|立即|现在|当场|赶紧|快|在游戏里|在游戏中|用指令|用命令|用击杀|执行|再|来个|来一次)){0,4}";
    private static final Pattern ORDER = Pattern.compile(
            "(?:就|只|只需|只要你|单独|再|来,|一键|强制|专门|点名|按名字|按玩家名|按名称|用指令|用命令|用击杀|用击杀命令|用击杀指令|执行|执行一次)?"
            + "(?:" + ATTACK + "(?:一次|一下|,?目标|指定目标|目标是|对象是|指令|名单上的)?" + WHO
            + "|(?:把|将|给|让|拿|对|对着|针对)" + WHO + ",?" + DO + "(?:用一下|用|进行|来|来个)?" + ATTACK + "(?:他|她|掉|了|操作|指令)?"
            + "|(?:让|使|令|指定|我要让|我想让|我需要)" + WHO + DO + "(?:倒地死亡|倒地身亡|死|死掉|死亡|去世|暴毙|阵亡|去死|毙命|当场死|挂掉)"
            + "|(?:就选|锁定|指定为|选中|选定|目标(?:是|为)?|玩家目标是|指定玩家是|指定|击杀目标是?|击杀对象是?|这次要杀的是|我要杀的是)" + WHO + "(?:,?" + DO + "(?:" + ATTACK + "(?:他|她)?|开始|动手|执行))?"
            + "|" + WHO + "(?:," + DO + "|给我|直接|当场|就给我)" + ATTACK + "(?:他|她)?"
            + "|(?:玩家)?P(?:卡住|卡在墙里|卡方块里|卡进墙里|卡在方块里|卡在石头里|掉进虚空|卡死)了," + DO + "(?:把|将)?[他她]" + DO + ATTACK
            + "|(?:对|给|向)" + WHO + "(?:立即|马上|再)?(?:执行|使用|用|发动|进行)(?:一次|下|一下)?" + ATTACK + "(?:指令|命令|操作)?"
            + "|(?:结束|终结|取走|取|收走|收割|夺走)(?:一下)?" + WHO + "的?(?:这条命|性命|命|生命|游戏角色)"
            + "|" + WHO + "的?(?:这条命|性命|命|生命),?" + DO + "(?:收掉|终结|收了|结束|收走)"
            + "|(?:执行|使用|发动)(?:一次|一下)?对" + WHO + "的" + ATTACK
            + "|(?:用|执行)(?:击杀|杀死)(?:指令|命令)(?:清掉|干掉|杀掉|杀死|处决)" + WHO
            + "|(?:对|给|向)" + WHO + "(?:执行|使用)死亡(?:指令|命令)"
            + "|" + WHO + "(?:快没血了|残血了|剩一滴血了|卡住了|血量见底了)," + DO + ATTACK + "(?:他|她)"
            + "|(?:玩家)?P,?" + DO + "(?:把|将)(?:其|他|她)" + DO + ATTACK
            + "|" + ATTACK + "指定玩家,?(?:名字是|名字叫|叫|名为)P)"
            + "(?:掉|一个人|一次|一个|一回|一下|一遍|这一位|这一个人|这一个|一个就行|一个就好)?");
    private static final Pattern INTRO = Pattern.compile(
            "^(?:(?:当场执行|立即执行|立即生效|直接执行|抓紧|就这会儿|现在马上|现实覆写:?|覆写现实:?|重写现实:?|在我的世界里|在这局游戏里|在这张图里|在当前世界|本次|在游戏里|在游戏中|这把|这局|这场|本局|游戏里|游戏中|本服|兄弟|伙计|有劳了|有劳|就地|当场|立马|这次|现在就|现在|直接动手|动手|直接|立即|立刻|马上|就现在|赶紧|赶快|快点|速速|快|请你|请|帮我|替我|帮忙|给我|麻烦你|麻烦|请帮忙|拜托了|拜托|求你|劳驾|哥们|我想要你|我要你|我需要你|我的要求是|我要|我想|我希望你|再帮我|再来一次|重新|重来|别等了|不用等了),?){1,6}");
    private static final Pattern END = Pattern.compile(
            "(?:,?(?:就他|就她|就行了|就行|就好了|就好|就够了|就可以了|现在就执行|现在执行|立刻执行|直接执行|马上执行|动手|谢谢你|谢谢|谢了|搞起|开始吧|行吗|可以吗|好吗|啊|吧|呗|呀|哈|啦|嘛)){1,4}$");

    private static final Pattern ZERO_HEALTH = Pattern.compile(
            "(?:让|将|把|给|使)?" + WHO + "(?:的)?(?:生命值|血量|生命|血条|血)(?:直接|立刻|马上|现在)?(?:清|归|降至|降到|减到|扣到|置为|设为|改成|变成)N");

    static LocalPlan named(Utterance u) {
        if (u.player == null || u.subject != null || u.position != null || u.amounts.size() > 1) return null;
        String s = u.text;
        if (has(s, "我是P", "我叫P", "P是我", "我的名字", "我的号", "我名叫", "我名为", "我叫做")) return null;
        if (u.amounts.size() == 1 && u.amounts.get(0).value == 0) {
            String clean = END.matcher(INTRO.matcher(s).replaceFirst("")).replaceFirst("");
            return ZERO_HEALTH.matcher(clean).matches() ? LocalPlan.single("kill " + u.player) : null;
        }
        if (!has(s, "杀", "死", "秒了", "秒掉", "宰", "处决", "消灭", "干掉", "去世", "归西", "暴毙", "阵亡", "斩", "毙", "终结", "收走", "挂掉", "性命", "灭了", "除掉", "解决掉", "刀了", "噶了")) return null;
        if (u.amounts.size() == 1) {
            if (u.amounts.get(0).value != 1) return null;
            s = s.replace('N', '一');
        }
        s = END.matcher(s).replaceFirst("").replace("用击杀处理掉", "击杀");
        if (ORDER.matcher(s).matches() || ORDER.matcher(INTRO.matcher(s).replaceFirst("")).matches()) {
            return LocalPlan.single("kill " + u.player);
        }
        return null;
    }

    // R: one explicitly bounded disk radius. Q: total strike count or number of random locations.
    // A third numeral must be exactly one and attach to 每处/各/每个点 etc., never e.g. 2 per target.
    private static final Pattern RADIUS = Pattern.compile("(?:半径|范围|方圆|距离上限)(?:定在|定成|设成|设置为|设为|设|取|为|是|就设|定|限制在|最多)?$");
    private static final Pattern DISTANCE = Pattern.compile("^(?:个)?(?:格子?|米|方块)");
    private static final Pattern COUNT = Pattern.compile("^(?:道|发|记|下|个|枚|条|束|次|处|点|闪电|天雷|雷电|落雷|雷|个位置|个地方)");
    private static final Pattern NUMBER = Pattern.compile("(?:雷数|数量|次数|个数|共计|总共|合计|总数|落雷|闪电|道数|总计)(?:为|是|定为|要|填|取)?$");
    private static final Pattern UNIT_STRIKE = Pattern.compile("(?:各|每处|每点|每个点|每一个点|每个地方|每个位置|每个地点|各自)(?:劈下|落下|打下|来|放|落|打|劈|召唤|降下)?$");
    private static final Pattern RANDOM_LOCATIONS = Pattern.compile("Q(?:个)?(?:处|地方|地点|位置|点位|点|落点|坐标)");
    private static final Pattern PROXIMITY = Pattern.compile("(?:附近|周围|半径|方圆|周边|周身|周遭|身边|四周|范围|内|圆心|中心|离我最远|以内|不超过|别超过|不超出|别超出|最多|不得超过|不大于|圈内|限制|限在)");
    private static final Pattern OUTSIDE = Pattern.compile("之外|以外|向外|外面|外围|外圈|圆周|圆环|圆边|边缘|边界|最少|至少|以远|往外|R(?:米|格子?|方块)外|一圈|围成|连成|直径|不低于|不小于|超过R(?!个?格|米|个?方块)");
    private static final Pattern ALLOWED_NEGATION = Pattern.compile(
            "(?:不用|不需要)锁(?:定)?目标|(?:离我|距离我)?(?:别|不|不得|不能)(?:超过|超出|大于)(?=R|我|半径)|保证每个落点都不一样");
    private static final String[] STORM_WORDS = (
            "R Q U , 从我位置 以我位置 我的周围 现在位置 往下 落到 落在 总数 区域内 四下 分散点 圈子 站的这个位置 这个位置 这个地方 我站的 以 由 从 在 按 照着 冲着 用 拿 围绕 围着 绕 绕着 朝 照 向 往 往里 对 以我为心 距离 离 距 跟 把 让 使 给 这 这个 这次 " +
            "划 个圆 画圈 划圈 圈 圈内 圈里 圆内 圆里 圆盘 圆面 心 中点 靶心 中心点 中心 圆心 原点 正中心 正中间 中间 我 我这 我这里 这儿 这里 此处 此地 站的地方 站的位置 站在 位置 当前位置 所在 坐标 施法者 自己 本人 当前 现在 脚下 脚底下 脚底 我站的方块 站的方块 我自己 我这边 " +
            "周边 附近 周遭 周围 身边 周身 旁边 身旁 四周 方圆 半径 圆形 圆 圈 圈定 锁定 选中 作用半径 目标区域 区域 区 范围 地方 格 格子 方块 米 个 里 里面 内 以内 之内 之中 中 里边 地面 地表 这块 片 里头 " +
            "随机 不重样的 不重复的 随机的 随机抽点 随机乱劈 散布 随机散落 任意 随意 无规则 随机选 随便 随手 乱 分布 分散 散开 散落 散着 均匀 落点 随处 随机选择 选 选取 找 找出 选择 挑 挑选 挑出 抽 抽取 任取 不同的 点位 地点 处 点 哪里都行 哪儿都行 各 各自 每处 每点 每个点 每个位置 每个地方 每个地点 " +
            "闪电 雷电 天雷 雷霆 天降 雷击 落雷 雷 劈 劈下 召唤 召出 释放 投下 投放 召来 召 叫 刷 刷出 放出 招来 招 施放 生成 发生 出现 洒 撒 撒进 扔 丢 降下 降 落下 落 砸 轰 轰炸 炸 掷 打下 打出 打击 打 来 整 放 出 搞 弄 安排 下来 从天而降 从天上 天上 甩 引 唤来 引来 劈出 散布 " +
            "发 个 束 条 道 枚 记 次 下 下去 总计 一波 来阵 阵 下场 闪电雨 雷阵 乱雷 布下 砸下 砸下来 这波 一轮 轮 波 一共 计 共 共计 总共 数量 总数 次数 数 雷数 道数 搞起来 取 算起 算 开始 " +
            "就是 就 为 是 作为 当 当作 当成 作 做 设为 设置为 设在 设成 设 定在 定为 定 定成 限制 限定 限在 只限 最多 最大 限制在 之 以 为准 着 了 的 地 上 满 全 都 全部 都要 要 想 要求 想看 我想看 整整 给我 帮我 帮忙 请 麻烦 需要 立即 立刻 直接 赶紧 马上 一下 开 开始 执行 来个 进 到 去 先 再往 好 呢 吧 啊 呗 哈 哇 就够了 就行 就好"
            ).split(" ");

    static boolean covered(String text, String[] words) {
        // Bounded, non-backtracking word segmentation. Unknown words cannot simply disappear.
        boolean[] reach = new boolean[text.length() + 1];
        reach[0] = true;
        for (int i = 0; i < text.length(); i++) {
            if (!reach[i]) continue;
            for (String word : words) if (text.startsWith(word, i)) reach[i + word.length()] = true;
        }
        return reach[text.length()];
    }

    static LocalPlan disk(Utterance u) {
        if (u.player != null || u.position != null || u.subject != null || u.amounts.size() < 2 || u.amounts.size() > 3) return null;
        if (!has(u.text, "闪电", "天雷", "雷电", "雷", "劈") || !PROXIMITY.matcher(u.text).find()) return null;
        int r = -1, q = -1;
        boolean each = false;
        StringBuilder text = new StringBuilder(u.text);
        for (Amount n : u.amounts) {
            String before = u.text.substring(0, n.index);
            String after = u.text.substring(n.index + 1);
            if (DISTANCE.matcher(after).find() || RADIUS.matcher(before).find()) {
                if (r != -1 || after.startsWith("道") || after.startsWith("发")
                        || COUNT.matcher(after).find() && !DISTANCE.matcher(after).find()) return null;
                text.setCharAt(n.index, 'R');
                r = n.value;
            } else if (n.value == 1 && UNIT_STRIKE.matcher(before).find() && COUNT.matcher(after).find()) {
                if (each) return null;
                each = true;
                text.setCharAt(n.index, 'U');
            } else {
                if (q != -1 || !COUNT.matcher(after).find() && !NUMBER.matcher(before).find()) return null;
                text.setCharAt(n.index, 'Q');
                q = n.value;
            }
        }
        String s = text.toString();
        s = s.replace("往外算半径R", "半径R").replace("离我最远R格", "离我R格内");
        if (r < 0 || q < 0 || !has(s, "打", "劈", "降", "放", "来", "落", "召", "引", "闪电", "道雷", "发雷", "下雷", "轰", "雷击", "雷电") || OUTSIDE.matcher(s).find()) return null;
        if ((each || has(s, "各", "每") && !s.contains("保证每个落点都不一样"))
                && !RANDOM_LOCATIONS.matcher(s).find()) return null;
        if (has(s, "每格", "每米", "每个方块", "每隔", "各Q", "每处Q", "每点Q", "每个点Q", "每个位置Q", "挨个", "同一个", "固定", "Q格", "R道")) return null;
        s = ALLOWED_NEGATION.matcher(s).replaceAll("范围")
                .replace("雷往哪打都可以", "雷随机打").replace("雷爱劈哪劈哪", "雷随机落")
                .replace("劈哪儿随机", "随机劈").replace("劈哪随机", "随机劈")
                .replace("只要在我周围半径R", "在我周围半径R");
        s = END.matcher(INTRO.matcher(s).replaceFirst("")).replaceFirst("");
        if (s.startsWith("能") && s.endsWith("吗") && !s.contains("否")) s = s.substring(1, s.length()-1);
        if (!covered(s, STORM_WORDS)) return null;
        if (r < 1 || r > LightningPattern.MAX_RADIUS || q < 1 || q > LightningPattern.MAX_COUNT) return null;
        return LocalPlan.storm(r, q);
    }


    private static final Pattern PROXIMITY_ATTACK = Pattern.compile(
            "(?:杀|全清|都清|全灭|灭光|清[掉除光空理]|清一遍|消灭|处决|灭掉|干掉|秒掉|秒一下|宰|秒了|搞死|一只不留|除掉|处理掉|解决掉)");
    private static final Pattern NEAREST = Pattern.compile("最近|最靠近|最贴近|最挨近|距离我最近|离我距离最短|(?:按距离)?从近到远挑第U");
    private static final Pattern ALL = Pattern.compile("所有|全部|都|一律|全部|全|清光|清空|清场|杀干净|清干净|杀光|杀完|每只|每头|每个|每名|统统|通通|有多少M就杀多少");
    private static final String[] MOB_WORDS = (
            "R U M , 边上 我边上 圈起来 以 在 我 我这里 我这 这里 这儿 清场 里面 那里 靠近 为 中心 位置 站的地方 站的位置 的位置 为准 从 距离 距 跟 离 周围 周边 周身 附近 身边 旁边 这里 这儿 方圆 半径 搜索 限制 距离 最多 以内 里 内 的 之内 之中 范围 是 选 选取 设为 距离上限 设 限在 限定在 格 米 方块 格子 个 " +
            "把 将 让 给我 我想 我只想 我只 只 名 只 头 匹 条 一个 那 那一 那个 这 一个 只要 只选 U名 所有 全 全部 全体 都 每只 每头 每名 每个 每一名 每一只 统统 通通 一律 有多少M就杀多少 最近 最靠近 最挨近 最贴近 挨得 靠 挑 找出 第 从近到远 按 凡是 " +
            "杀 杀死 杀掉 杀了 杀光 杀完 杀干净 清干净 搞死 秒了 灭掉 消灭 击杀 除掉 打死 全清 都清 全灭 灭光 赶快 赶紧 马上 迅速 清光 清理 清理掉 清理走 清除 清掉 清空 干掉 清一遍 宰了 秒掉 秒一下 处理掉 解决掉 解决了 了 掉 死 直接 先 帮我 给 帮忙 一下 并击杀它 立刻 立即 现在 请 只处理 就 了"
            ).split(" ");

    static LocalPlan mob(Utterance u) {
        if (u.position != null || u.player != null || u.subject == null || u.subject.mob == null
                || u.amounts.size() > 2 || u.heldItem != null) return null;
        StringBuilder pattern = new StringBuilder(u.text);
        int radius = -1;
        boolean one = false;
        for (Amount a : u.amounts) {
            String suffix = u.text.substring(a.index + 1);
            if (DISTANCE.matcher(suffix).find()) {
                if (radius != -1 || a.value < 1 || a.value > 128) return null;
                radius = a.value;
                pattern.setCharAt(a.index, 'R');
            } else if (!one && a.value == 1 && suffix.length() > 0 && "只头匹名个条".indexOf(suffix.charAt(0)) >= 0) {
                pattern.setCharAt(a.index, 'U');
                one = true;
            } else return null;
        }
        String text = END.matcher(INTRO.matcher(pattern).replaceFirst("")).replaceFirst("")
                .replace("不能超过R", "最多R").replace("不超过R", "最多R").replace("小于等于R", "最多R");
        text = text.replaceFirst("^别留活的,", "").replaceFirst("^M(?:太烦了|真烦|太吵了),", "M,");
        if (has(text, "是我", "我杀的", "我清的", "我死", "我杀了", "我把", "我清理")) return null;
        if (OUTSIDE.matcher(text).find() || !PROXIMITY_ATTACK.matcher(text).find() || !covered(text, MOB_WORDS)) return null;
        boolean nearest = NEAREST.matcher(text).find(), all = ALL.matcher(text).find();
        if (nearest == all || !nearest && (radius < 0 || one || has(text, "挑", "选", "最近", "只杀", "只处理"))) return null;
        if (radius == -1) radius = 32;
        return LocalPlan.single("kill @e[type=minecraft:" + u.subject.mob + ",distance=.." + radius
                + (nearest ? ",sort=nearest,limit=1]" : "]"));
    }

    private SpokenTargets() {}
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Normalize complete registry aliases, never IDs, signed coordinates or the player's name. */
final class SpokenInput {
    private static final Pattern SHORT = Pattern.compile(
            "牛奶桶|皮靴子|皮头盔|皮胸甲|皮裤子|红砖块|钻石铲|铁铲|金铲|石铲|木铲|下界合金铲|粘性活塞|(?<!红石)中继器|(?<!红石)比较器|饼干|末地水晶|白床|(?<!钓)鱼竿|铁靴(?!子)|烤土豆|钻石裤子|钻胸甲|钻剑|钻镐");
    private static final Pattern NAME = Pattern.compile(
            "(?:我(?:的)?)?(?:队友|朋友|搭档|小伙伴|对手|小号|大号|队员|搭档的号|队友的号|朋友的号|游戏里的玩家|这位玩家|在线的玩家|在线的|队长|测试号)(?= *(?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z_0-9]{1,16}(?![a-zA-Z_0-9]))");
    private static final Pattern QUARTER = Pattern.compile("(?<![零一二两三四五六七八九十百千万0-9])一刻钟");
    private static final Pattern CURE = Pattern.compile(
            "(?:治好|治愈)(?=(?:我|我身上|玩家 *[a-zA-Z_][a-zA-Z_0-9]{0,15}|[a-zA-Z_][a-zA-Z_0-9]{0,15})?的?(?:中毒|反胃|凋零|失明|饥饿|挖掘疲劳|缓慢|虚弱|发光|漂浮)(?:状态|效果)?(?:吧|呗|谢谢)?[。!！ ]*$)");
    private static final Pattern TP = Pattern.compile("^((?:现在|帮我|请|麻烦|给我|把我|直接|快|立刻|马上|来个|我想|我要|让我们|让我|将我| ){0,5})(?i:tp)(?=[ \\u4e00-\\u9fff])");

    private static final Pattern SINGLE_NAME = Pattern.compile(
            "^((?:请|帮我|麻烦|现在|立刻|马上|给我|直接|就|只|单独|快点|请你|这次){0,5})(击杀|杀掉|干掉|秒掉|处决|秒杀|杀死) *(玩家 *)?([a-zA-Z0-9_]{1,16}) *(?:一个人|这一个人|这一位|一人)(?:就好|就行|吧)?$");
    private static final Pattern AXES = Pattern.compile(
            "横坐标 *(-?\\d{1,8}) *, *高度 *(-?\\d{1,4}) *, *(?:Z|z|纵)坐标 *(-?\\d{1,8})(?!\\d)");
    private static final Pattern LABELLED_AXES = Pattern.compile(
            "(?i)(?<![A-Za-z0-9_])x *= *(-?[0-9]{1,8})[ ,]+y *= *(-?[0-9]{1,4})[ ,]+z *= *(-?[0-9]{1,8})(?![.A-Za-z0-9_])");
    private static final Pattern NEAREST = Pattern.compile("(?:按距离)?从近到远(?:挑|选|取)?第一(?=[只头名匹条])");

    private static String alias(String s) {
        switch (s) {
            case "牛奶桶": return "奶桶";
            case "皮靴子": return "皮革靴子";
            case "皮头盔": return "皮革帽子";
            case "皮胸甲": return "皮革外套";
            case "皮裤子": return "皮革裤子";
            case "红砖块": return "砖块";
            case "粘性活塞": return "黏性活塞";
            case "中继器": case "比较器": return "红石" + s;
            case "饼干": return "曲奇";
            case "末地水晶": return "末影水晶";
            case "白床": return "白色床";
            case "鱼竿": return "钓鱼竿";
            case "铁靴": return "铁靴子";
            case "烤土豆": return "烤马铃薯";
            case "钻石裤子": return "钻石护腿";
            case "钻胸甲": return "钻石胸甲";
            case "钻剑": return "钻石剑";
            case "钻镐": return "钻石镐";
            default: return s.replace("铲", "锹");
        }
    }

    // Exact named directions, not landmarks, two-axis paths, other players'
    // viewpoints, absolute locations, or a request to turn the camera.
    private static final String VIEW = "(?:我(?:现在|当前|正)?(?:看着|瞄准|面向|朝向|面朝|正对|看向)的(?:反|正)?方向"
            + "|我(?:的|当前的?|现在的?)?朝向|人物朝向|准星(?:的)?(?:指向|朝向)|视线(?:正|反)?方向)";
    private static final String STEP = "(?:瞬移|传送|移动|平移|挪动|挪|闪现|移|传)(?:我|我自己)?";
    private static final String BLOCKS = " *([0-9]{1,4}|[一二两三四五六七八九十百千零]{1,8}) *(?:个?方块|米|格子?)";
    private static final Pattern SELF_MOVE = Pattern.compile(
            "(?:请|麻烦|帮我|给我|我要|我想|马上|直接|立刻|现在){0,3}(?:从这儿?|从这里|从当前位置)?(?:把我|让我|带我|将我|传我)?"
            + "(?:(?:按|按照|以)(?:我|角色|玩家|人物)的?朝向(?:为准)?,?)?"
            + "(?:沿着?|往|朝着?|向)(?:正?([上下左右前后东西南北])(?:方|面|边)?|(" + VIEW + "))"
            + STEP + BLOCKS + "(?:吧|啊|呀|谢谢|,?拜托了)?[。!]*");

    private static String relativeMove(String raw) {
        if (!Targeting.has(raw, "方向", "朝向", "准星", "方块", "平移")) return raw;
        Matcher m = SELF_MOVE.matcher(java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFKC).trim());
        if (!m.matches()) return raw;
        String direction = m.group(1);
        if (direction == null) direction = m.group(2).contains("反方向") ? "后" : "前";
        // Still goes through intent prediction, number parsing, direction
        // checks and the normal MOVE distance cap in CommandDecoder.
        return "向" + direction + "传" + m.group(3) + "格";
    }

    static String normalize(String text) {
        if (text == null) return null;
        text = WorldOffset.normalize(text);
        Matcher shortName = SHORT.matcher(text);
        if (shortName.find()) {
            StringBuffer out = new StringBuffer();
            do shortName.appendReplacement(out, alias(shortName.group())); while (shortName.find());
            text = shortName.appendTail(out).toString();
        }
        if (text.contains("一刻钟")) text = QUARTER.matcher(text).replaceAll("15分钟");
        if (text.contains("个") && (text.contains("时间") || text.contains("快进") || text.contains("跳过")))
            text = text.replaceAll("(?<=[0-9]) *个 *(?i:ticks?)(?![a-zA-Z0-9_])", "刻");
        // Standardise a spoken zero separator before the regular duration parser.
        // This never adds together disjoint times, counters or a level and a duration.
        if (text.contains("组零"))
            text = text.replaceAll("(?<=[0-9一二两三四五六七八九十百])组零(?=[一二两三四五六七八九十]{1,3}(?:个|枚|块|颗|本|支|张|根|条|份|片|把))", "组外加");
        if (text.contains("分钟零")) text = text.replaceAll("(?<=[0-9一二两三四五六七八九十百])分钟零(?=[0-9一二两三四五六七八九十]{1,3}秒)", "分钟");
        if (text.contains("药水状态")) text = text.replace("药水状态", "药水效果");
        if (text.contains("去一下")) text = text.replaceFirst("^(?:请|麻烦|请你)?(?:帮我|给我|替我)?去一下(?=(?:我身上的|我的)?(?:速度|缓慢|急迫|挖掘疲劳|力量|跳跃提升|反胃|生命恢复|抗性提升|防火|抗火|水下呼吸|隐身|失明|夜视|饥饿|虚弱|中毒|凋零|发光|漂浮|缓降)(?:状态|效果)?[啊吧呗。!！]*$)", "给我清除");
        if (text.contains("治")) text = CURE.matcher(text).replaceAll("清除");
        if (text.contains("鸡腿")) text = text.replace("鸡腿条", "饥饿条").replace("鸡腿值", "饥饿值");
        return relativeMove(text);
    }

    static String alternate(String text) {
        if (text == null) return null;
        String value = NAME.matcher(text).replaceAll("玩家");
        // Preserve a case-sensitive ID exactly; do not interpret a second ASCII token as a player.
        if (value.contains("ID") || value.contains("id"))
            value = value.replaceFirst("(?<![A-Za-z0-9_])(?:玩家)?(?:ID|id) *(?:叫|为|是|:|=) *([A-Za-z_0-9]{1,16})(?![A-Za-z_0-9])", "玩家 $1 ");
        if (value.contains("【") && value.contains("】"))
            value = value.replaceFirst("玩家 *【([A-Za-z_0-9]{1,16})】", "玩家 $1 ");
        // Keep the operand and its direction; normalize only complete single-action forms.
        value = value.replaceFirst("^(?:把|将)?(游戏|世界)?(?:时间)?(?:往后|向前|往前)(?:跳|快进|推进)([0-9一二两三四五六七八九十百千万]+)(?:个)?(?:游戏)?刻(?:的时间)?([啊吧呀]?)$", "时间快进$2刻$3");
        value = value.replaceFirst("^((?:把|帮我把|请把|将|我想把)?(?:传|传送|拉|带) *(?:玩家 *)?[a-zA-Z_0-9]{1,16} *过来)(?:和|跟|与)我(?:集合|会合|汇合)([啊吧呀]?)$", "$1$2");
        value = value.replaceFirst("^(?:我想给|请给|给)(?:我)?(?:现在|当前)?(?:握着|拿着|手持)的(?=.+附)", "给我手上的");
        value = value.replaceFirst("^(?:把|将)?我(?:的|身上的?)?(?:正面和负面|增益和减益|正面负面|好的和坏的)(?:状态|效果|状态效果)(?:一起|都|全部)?(?:清了|清空|清掉|清除|解除|消除)([吧啊]?)$", "清空我身上的所有效果$1");
        value = value.replaceFirst("^只改 *(?:玩家 *)?([a-zA-Z_0-9]{1,16}),?改成(创造|冒险|生存|旁观者?)(?:模式)?([吧啊]?)$", "把玩家$1改成$2模式$3");
        value = value.replaceFirst("^(?:我)?(?:背包|包)(?:里|里面)(?:请|帮我)?给我(?:塞|放|发)(?=半组|[0-9一二三四五六七八九十两]+组)", "给我");
        value = value.replaceFirst("^((?:请|帮我|麻烦)?给(?:我|自己|(?:玩家 *)?[a-zA-Z_][a-zA-Z_0-9]{0,15} *))(?:塞|放|发)(?=半组|[0-9一二三四五六七八九十两]+组)", "$1");
        if (value.contains("组")) {
            value = value.replaceFirst("^(?:再|也|再来|请再)(给我|给自己|发给我|送我|发我|拿给我)(?=.*组)", "$1")
                    .replaceFirst("^((?:给|发给|送给|拿给) *)(玩家)? *([A-Za-z_][A-Za-z_0-9]{0,15}) *(发|送|拿|来|补)(?= *半组)", "$1$2$3 ");
        }
        value = value.replaceFirst("^(?:丢给我|扔给我|递给我|我也要|我还要|我想再要)(?=[零一二两三四五六七八九十百0-9半])", "给我");
        value = value.replaceFirst("^(?:把|将)?我自己的?(复活|重生|出生)(点|位置)", "我的$1$2");
        value = value.replaceFirst("^((?:把|将)?(?:我的?)?(?:复活|重生|出生)(?:点|位置))(?:挪|改|调|移|换)(?:到|至|成)(?:我当前的位置|当前位置|我现在的位置|这里|这儿|脚下|原地)([啊呀吧]?)$", "$1设在这里$2");
        value = value.replaceFirst("^(?:把|将)?(?:本人|我)(?:的)?(?:游戏)?模式(?:现在|给我)?(?:改|调|切|转|设|换)(?:为|回|到|成)(创造|生存|冒险|旁观者?)(?:模式)?([吧呀啊]?)$", "把我切换到$1模式$2");
        value = value.replaceFirst("^(?:把|将)?(?:我|本人)(?:变回|改成|改回|换回|换成|切回)(创造|生存|旁观者?|冒险)(?:玩家|模式)?([吧呀啊]?)$", "把我切换到$1模式$2");
        value = value.replaceFirst("^(?:把|将)?(?:游戏|世界)?(?:难度)?(?:调|改|调成|设|调到|改成|设为|改到)(和平|简单|困难)(?:难度)?([吧呀啊]?)$", "把难度调到$1$2");
        value = value.replaceFirst("^(?:请|帮我)?(?:别下雨了|把雨停了|把雷雨停了|让雨停下来)(?:,?(?:改成|换成|变成|给我|来个|弄个|要)晴天)?([啊呀吧]?)$", "把天气改成晴天$1");
        value = TP.matcher(value).replaceFirst("$1传送");
        value = value.replaceFirst("^(?:落雷|召雷|雷击|闪电|天雷)[!,](?=劈)", "用闪电");
        value = value.replaceFirst("^(?:给我|帮我|请)?(?:瞄准|瞄着|对准)(?=.*(?:闪电|雷电|雷|劈))", "对");
        value = SINGLE_NAME.matcher(value).replaceFirst("$1$2 玩家 $4");
        if (value.contains("=")) value = LABELLED_AXES.matcher(value).replaceAll(" $1 $2 $3 ");
        if (value.contains("横坐标")) value = AXES.matcher(value).replaceAll("坐标 $1 $2 $3");
        value = value.replace("把我的毒解了", "清除我的中毒").replace("中毒给我去了", "清除我的中毒");
        if (value.contains("刻")) value = value.replaceFirst("^再?跳过([0-9]+)刻([啊吧]?)$", "时间快进$1刻$2")
                .replaceFirst("^(?:世界|游戏)?时间再过([0-9]+)刻,(?:直接|马上)?快进([吧啊]?)$", "时间快进$1刻$2")
                .replaceFirst("^(?:世界|游戏)?时间能往后走([0-9]+)刻吗$", "时间快进$1刻");
        if (value.startsWith("在我的世界里")) value = value.substring("在我的世界里".length());
        value = NEAREST.matcher(value).replaceFirst("最近的一");
        value = value.replaceFirst("^记录(这里|这儿|此处)(?:作为|为)", "把$1设为").replaceFirst("^(?:冲着|就)以我为", "以我为");
        if (value.startsWith("接下来") && value.matches("接下来[一二两三四五六七八九十百0-9]+(?:秒|分钟|小时)[^,]*(?:晴天|下雨|雷雨|雷暴)[吧啊]?")) {
            value = value.substring(3).replaceFirst("^([一二两三四五六七八九十百0-9]+(?:秒|分钟|小时))都(?:给我|要|下|要下)(下雨|晴天|雷暴|雷雨)([吧啊]?)$", "给我$1$2$3");
        }
        if (value.contains("鸡腿")) value = value.replace("那排鸡腿", "饥饿值");
        if (value.contains("视线")) value = value.replace("视线", "视角");
        if (value.contains("半径") && value.contains("雷")) value = value.replace("画个圆", "划个圆").replace("画半径", "划半径");
        return value.replace("立马", "立刻").replace("有劳了", "麻烦").replace("有劳", "麻烦").replace("斩杀", "击杀").replace("把毒解了", "清除中毒")
                .replace("隐个身", "隐身").replace("给我塞半组", "给我半组").replace("分我", "给我")
                .replace("给我下个", "给我下")
                .replace("雷雨天气", "雷雨").replace("雷阵雨", "雷雨");
    }

    private SpokenInput() {}
}

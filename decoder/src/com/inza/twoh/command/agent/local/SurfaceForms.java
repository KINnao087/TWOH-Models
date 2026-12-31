package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * EN: Normalize punctuation and game terminology, never turn untrusted text into a raw command.
 * 中文：只规范化标点、量词和游戏术语，不拼接或执行原文。
 */
final class SurfaceForms {
    private static final String NUMBER = " *[:=为是]? *((?:-?[0-9]+(?:\\.[0-9]+)?|负?[零〇一二两三四五六七八九十百千万]+))";
    private static final Pattern XYZ = Pattern.compile("(?i)(?<![a-z0-9_])x" + NUMBER + "[, ]+y" + NUMBER + "[, ]+z" + NUMBER);
    private static final String NAMED = "([xyz]|高度)(?:轴|坐标)? *(?:设|取|用)?" + NUMBER;
    private static final String SEPARATOR = "[, ]+(?:其余|站在)?|和";
    private static final Pattern NAMED_AXES = Pattern.compile("(?i)(?<![a-z0-9_])" + NAMED + "(?:" + SEPARATOR
            + ")" + NAMED + "(?:" + SEPARATOR + ")" + NAMED + "(?![a-z0-9_])");
    private static final Pattern AXES = Pattern.compile("(?i)(?<![a-z0-9_])x[, ]*y[, ]*z(?= *(?:[=:0-9]|顺序|各偏移|分别|排列|取))");
    private static final Pattern AXIS = Pattern.compile("(?i)(?<![a-z0-9_])([xyz])(?=轴|坐标|增加|减少|加|减|[+-][0-9])");
    private static final Pattern MULTIPLY = Pattern.compile("[×*](?= *[0-9])");
    private static final Pattern GAME = Pattern.compile("(?i)(?<![a-z0-9_])(?:minecraft|mc|pvp)(?![a-z0-9_:])");
    private static final Pattern ID = Pattern.compile("(?i)(?<![a-z0-9_])ID *(?:为|是|[:=, ]) *(?=[a-z0-9_])");
    private static final Pattern KILL = Pattern.compile("(?i)(?<![a-z0-9_])/?kill(?![a-z_0-9])");
    private static final Pattern EXPLICIT_KILL = Pattern.compile("(?i)(?<=(?:杀死|击杀|杀掉|干掉|杀了|处决|杀|消灭|秒杀|弄死)) *(?=[a-z0-9_]{1,16}$)");
    private static final Pattern EXPLICIT_NAME = Pattern.compile("(?i)玩家 *(?:mc|minecraft|pvp|kill)(?![a-z_0-9])");
    private static final Pattern TP = Pattern.compile("(?i)(?<![a-z0-9_])tp(?=[0-9]+[格米])");
    private static final Pattern LIST = Pattern.compile("(?<!minecraft)[:=]");
    private static final Pattern EXTRA = Pattern.compile("(?<=[0-9])/(?=-?[0-9])");
    private static final Pattern STATUS = Pattern.compile("(?i)(?:药水)?buff和debuff");
    private static final Pattern MARKS = Pattern.compile("[；;、!。]+");
    private static final Pattern SPACE = Pattern.compile("[()\\[\\]]");
    static final Pattern IDIOM = Pattern.compile(
            "一(?:共|律|锅端|轮|波|遍|口气|并|起|直|局|步|下|定|会儿|键|些|瞬间|样|类|旦|次性)|[这那]一(?:格|次|级|个|名|轮|把|点|只|头|步|类|发)"
            + "|饥饿值|饱食度|饥饿条|分钟|秒钟|四周|马上|万里|零花钱|下一张|那一秒|一点点");

    private SurfaceForms() {}

    // ASR can return 负42, 负 42 or a Unicode minus. These are lexical
    // signs, not part of the optional X/Y/Z axis notation.
    private static final Pattern SIGN = Pattern.compile("(?:负|[-−]) *(?=[0-9])");
    private static final Pattern DUPLICATE_SIGN = Pattern.compile("[-−负+] *[-−负+] *(?=[0-9])");
    static String normalize(String raw) {
        String s = raw.replace("药水效果", "状态效果").replace("分种", "分钟").replace("俩", "两个").replace('−', '-')
                .replace("午夜零时", "午夜").replace("最高级", "满级").replace("等级拉满", "满级")
                .replace("這", "这").replace("→", "到").replace("->", "到").replace("≤", "以内")
                .replace("十字中心", "中心").replace("那一刻", "那刻").replace("一次性", "直接")
                .replace("每一", "每").replace("一个不剩", "全").replace("一只不留", "全部")
                .replace("统一", "全部").replace("这一局", "这局").replace("就一只", "就只")
                .replace("这个点", "此处").replace("那一点", "那里").replace("一点一道", "每点一道");
        s = TimeExpressions.normalize(s);
        if (s == null) return null;
        if (s.endsWith("?") && (s.endsWith("吗?") || s.endsWith("不?") || s.startsWith("能")
                || s.startsWith("可以") || s.endsWith("好不好?") || s.endsWith("行不行?"))) {
            s = s.substring(0, s.length() - 1);
        }
        s = s.replace("吗?", "吗,");
        s = SPACE.matcher(MARKS.matcher(s).replaceAll(",")).replaceAll(" ");
        s = MULTIPLY.matcher(s).replaceAll(" ");
        s = STATUS.matcher(s).replaceAll("全部效果");
        if (DUPLICATE_SIGN.matcher(s).find()) return null;
        s = SIGN.matcher(s).replaceAll("-");
        if (s.indexOf('X') >= 0 || s.indexOf('x') >= 0 || s.indexOf('Y') >= 0 || s.indexOf('Z') >= 0
                || s.indexOf('y') >= 0 || s.indexOf('z') >= 0) {
            s = XYZ.matcher(s.replace("X,Z保持不变", "水平位置不变")).replaceAll(" $1 $2 $3 ");
            Matcher axes = NAMED_AXES.matcher(s);
            if (axes.find()) {
                String[] xyz = new String[3];
                for (int i = 1; i <= 5; i += 2) {
                    String name = axes.group(i);
                    int index = "高度".equals(name) ? 1 : "xyz".indexOf(Character.toLowerCase(name.charAt(0)));
                    if (xyz[index] != null) return null;
                    xyz[index] = axes.group(i + 1);
                }
                s = axes.replaceFirst(" " + String.join(" ", xyz) + " ");
            }
            s = AXES.matcher(s).replaceAll("坐标");
            if (AXIS.matcher(s).find()) {
                s = s.replaceAll("(?i)(?<![a-z0-9_])x(?=轴|坐标|增加|减少|加|减|[+-][0-9])", "东西轴")
                        .replaceAll("(?i)(?<![a-z0-9_])y(?=轴|坐标|增加|减少|加|减|[+-][0-9])", "高度轴")
                        .replaceAll("(?i)(?<![a-z0-9_])z(?=轴|坐标|增加|减少|加|减|[+-][0-9])", "南北轴")
                        .replace("轴轴", "轴").replace("轴+", "轴加").replace("轴-", "轴减");
            }
        }
        if (s.contains("坐标")) s = EXTRA.matcher(s).replaceAll(" ");
        s = ID.matcher(s).replaceAll("玩家").replace("玩家玩家", "玩家").replace("玩家名:", "玩家");
        if (EXPLICIT_KILL.matcher(s).find() && !s.contains("玩家") && GAME.matcher(s).find()) {
            s = EXPLICIT_KILL.matcher(s).replaceFirst("玩家");
        }
        boolean name = EXPLICIT_NAME.matcher(s).find();
        if (!s.startsWith("kill ") && !s.startsWith("/") && !name) s = KILL.matcher(s).replaceAll("击杀");
        if (s.indexOf('格') >= 0 || s.indexOf('米') >= 0) s = TP.matcher(s).replaceAll("传送");
        if (!name) s = GAME.matcher(s).replaceAll("游戏");
        return LIST.matcher(s).replaceAll(" ");
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Canonicalize axis-labelled coordinates and offsets; no landmark or dimension lookup. */
final class CoordinateFrame {
    private static final String NAME = "(?:我|(?:玩家 *)?(?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z0-9_]{1,16}+)";
    private static final String NUM = TimeExpressions.NUMBER;
    private static final String XYZ = "((?:~?-?[0-9]{1,8}|~)(?:[ ,]+(?:~?-?[0-9]{1,8}|~)){2})";
    private static final String VALUE = " *(?:轴)? *(?:是|为|设为)? *([-负]?" + NUM + ") *";
    private static final Pattern LABELED = Pattern.compile(
            "((?:给|为|帮|将|把)? *" + NAME + " *(?:的)?(?:设|设置|定|改|换)?(?:个|一个)?(?:个人)?(?:复活|重生|出生)(?:点|坐标|位置)(?:设|改|换)?(?:到|为|在|成)?) *,? *"
                    + "(?:[Xx]|横轴|横坐标)" + VALUE + ", *(?:[Yy]|纵轴|高度|纵坐标)" + VALUE + ", *(?:[Zz]|深度)" + VALUE);
    private static final String DELTA = "([XYZxyz]) *轴? *(加|减|增加|减少|\\+|-) *(" + NUM + ") *(?:格)?";
    private static final Pattern SHIFT = Pattern.compile(
            "(?:我|我这边|我的位置|当前位置|我的坐标)? *" + DELTA + " *, *" + DELTA + " *, *(?:帮我|给我)?(?:按|按这个|按此)(?:偏移量?|位移)(?:传我|移动我|传送我|挪我|移动|传送)");
    private static final Pattern CHUNKS = Pattern.compile(
            "(?:把我|让我)?(?:向|往|朝)(?:正)?([东南西北])(?:给我|帮我)?(?:平移|移动|传送|挪|走|移)(" + NUM
                    + ")个?区块, *(?:也就是|即|共)?(" + NUM + ")格");
    private static final String LOCATION = "(?:出生平台|出生点|平台|安全区|目的地|目标点|矿区|基地|家门口|山顶|楼顶|地狱顶上|广场|集合点|城门口)(?:那里|那个点|这个点|这边)?";
    private static final Pattern TELEPORT = Pattern.compile(
            "(?:请|麻烦|帮忙|帮我)?(?:把|将|让|传送一下|传一下|带一下|送一下|传送|传)? *(" + NAME + ") *(?:丢|传送|拉|传|移动|带|送)?(?:到|去|至)"
                    + "(?:" + LOCATION + " *, *)? *(?:坐标|位置|位置是|坐标是)? *" + XYZ
                    + "(?:, *(?:(?:就)?在当前维度|[他她我]卡住了|[他她我]迷路了|[他她我]掉下去了))?");
    private static final Pattern HERE = Pattern.compile("(?:就)?(?:选|用|定|要)?(?:这格|这里|这个位置|脚下这格)(?:了)?, *(?:设|设置|记|定)(?:成|为)我的(?:重生|出生|复活)(?:点|地|位置)");
    private CoordinateFrame() {}

    static String normalize(String s) {
        if (s.contains("重生") || s.contains("复活") || s.contains("出生")) {
            s = s.replaceFirst("^我(?:站的|站的位置|这里|脚下)是(?:安全区|营地|基地|出生点), *", "");
            Matcher m = LABELED.matcher(s);
            if (m.matches()) {
                StringBuilder output = new StringBuilder(m.group(1));
                for (int i = 2; i <= 4; i++) {
                    String raw = m.group(i);
                    int value = Utterance.integer(raw.replaceFirst("^[-负]", ""));
                    if (value < 0) return s;
                    output.append(' ').append(raw.startsWith("负") || raw.startsWith("-") ? -value : value);
                }
                return output.toString();
            }
        }
        return s;
    }

    static boolean selectsCurrentBlock(String s) {
        // A stated block ("就选这里") is not a request to find a safe site.
        return HERE.matcher(s).matches();
    }

    static String rewrite(String s) {
        Matcher m = CHUNKS.matcher(s);
        if (m.matches()) {
            int chunks = Utterance.integer(m.group(2)), blocks = Utterance.integer(m.group(3));
            if (chunks < 1 || chunks > 64 || 16 * chunks != blocks) return null;
            return "把我往" + m.group(1) + "挪" + blocks + "格";
        }
        m = SHIFT.matcher(s);
        if (m.matches()) {
            String[] axes = {"~", "~", "~"};
            for (int i : new int[]{1, 4}) {
                int axis = Character.toUpperCase(m.group(i).charAt(0)) - 'X';
                int amount = Utterance.integer(m.group(i + 2));
                if (!axes[axis].equals("~") || amount < 1 || amount > 1024) return null;
                axes[axis] += (m.group(i + 1).matches("减|减少|-") ? -amount : amount);
            }
            return "把我传到 " + String.join(" ", axes);
        }
        m = TELEPORT.matcher(s);
        if (m.matches() && (!s.contains("地狱") || s.endsWith("当前维度")))
            return "把 " + m.group(1) + " 传到 " + m.group(2);
        return null;
    }
}

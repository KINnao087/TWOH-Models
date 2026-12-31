package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translate a fully specified world-space displacement to explicit ~ coordinates.
 * No inference from the viewing direction: forward/back/left/right stay in the
 * separate ^-based motion interpreter. No summing duplicate axes or waypoints.
 */
final class WorldOffset {
    private WorldOffset() {}
    private static final String NUM = "([0-9]{1,4}|[零一二两三四五六七八九十百千]{1,8})";
    private static final String HERE = "(?:这里|这儿|这|现在的位置|当前位置|所在位置|当前坐标|我的当前位置|我现在的位置|我目前的位置)";
    private static final String SPAWN = "(?:复活点|重生点|复活位置|重生位置|复活的位置|重生的位置)";
    private static final String DIRECTION = "(?:往|朝|向)?(?:正)?([东西南北上下])(?:边|方|面)?" + NUM + "(?:个)?(?:格|米|方块)";
    private static final Pattern SITE = Pattern.compile(
            "(?:(?:把|将)?我(?:的)?" + SPAWN + "(?:给我)?(?:设到|设置到|定在|换到|设在|改到|设为|设置在|改成|移到)|我(?:下次)?(?:复活|重生)(?:在|到))"
            + "(?:(?:从|离)?" + HERE + ")?" + DIRECTION + "(?:的地方|的位置|处)?");
    private static final Pattern SET = Pattern.compile(
            "(?:从|离)?" + HERE + DIRECTION + "(?:处|的地方|的位置)?(?:当|作为|设置为|设成|设为|改为|定为)(?:我的?)?" + SPAWN);
    private static final Pattern VECTOR = Pattern.compile(
            "(?:把我|将我|让我|我|请|帮我)?(?:传送?|送|瞬移|移动|(?i:tp))(?:我自己|我)?(?:到|去|至)(?:我|我的)?"
            + "(?:现在的|当前的?|现在|原来的?|原)?(?:位置|坐标)(?:上)?(?:再)?(?:加上|加|偏移|加一个向量) *"
            + "(?:\\( *)?(-?[0-9]{1,4})[ ,]+(-?[0-9]{1,4})[ ,]+(-?[0-9]{1,4})(?: *\\))?(?:处|的地方|的位置|那里)?");
    private static final Pattern BOTH = Pattern.compile(
            "(?:把我|将我|让我|我|帮我)?(?:从" + HERE + ")?(?:往|向|朝)(?:正)?([东西南北上下])(?:方|面|边)?"
            + "(?:挪|移动|平移|传送|传|瞬移|送|移|飞|传我|挪动)" + NUM + "(?:格|米|个方块),?"
            + "(?:同时|并|顺带)(?:往|向|朝)?([东西南北上下]|升高|降低)(?:方|边)?(?:平移|挪|移|移动)?"
            + NUM + "(?:格|米|个方块)(?:,一次(?:传送|瞬移|(?i:tp))到位)?");
    private static final Pattern ONE_JUMP = Pattern.compile(
            "(?:把我|将我|让我|我|帮我)?(?:从" + HERE + ")?(?:往|向|朝)(?:正)?([东西南北上下])(?:方|面|边)?"
            + "(?:挪|移动|平移|传送|传|瞬移|送|移|飞|传我|挪动)" + NUM + "(?:格|米|个方块),?再" + DIRECTION
            + ",?一次(?:传送|瞬移|(?i:tp))到位");
    private static final Pattern ORDER = Pattern.compile(
            "(?:就)?(?:从|按|以)" + HERE + "(?:为准|开始|出发)?," + DIRECTION + ",?" + DIRECTION
            + ",(?:把我|将我|让我|给我)?(?:传|瞬移|传送|挪|移动)(?:过去|过去一下|到那|到那里)");
    private static final Pattern AXIS = Pattern.compile(
            "(?:把我|将我|让我|我|帮我)?(?:沿|往|朝|向)([xXyYzZ])(?:轴)?(?:的)?([正负])(?:方向|向)"
            + "(?:平移|传送?|瞬移|移动|挪)" + NUM + "(?:格|米|个方块)(,高度(?:不变|不动))?");
    private static final String AXIS_DELTA = "([xXyYzZ])(?:轴)?(增加|减少|减|加|不变)([0-9]{1,4})?";
    private static final Pattern NAMED = Pattern.compile(
            "(?:将我|让我|把我|我|帮我)?(?:平移|移动|传送?|瞬移)(?:我)?(?:到)?(?:相对(?:于)?我自己|相对我|相对当前位置|相对坐标|在当前坐标上)"
            + AXIS_DELTA + ",?" + AXIS_DELTA + ",?" + AXIS_DELTA + "(?:的位置|的地方|处)?");

    private static int axis(String d) {
        if ("升高".equals(d)) return 2;
        if ("降低".equals(d)) return 3;
        return "东西上下南北".indexOf(d);
    }

    private static boolean put(String[] xyz, int code, String amount) {
        if (code < 0 || xyz[code / 2] != null || amount == null) return false;
        int n = Utterance.integer(amount);
        if (n < 1 || n > 256) return false;
        xyz[code / 2] = "~" + (code % 2 == 0 ? n : -n);
        return true;
    }

    private static String coords(String[] xyz) {
        for (int i = 0; i < xyz.length; i++) if (xyz[i] == null) xyz[i] = "~";
        return String.join(" ", xyz);
    }

    static String normalize(String text) {
        if (text.length() > 100 || !Targeting.has(text, "传", "挪", "移", "送", "复活", "重生", "tp", "TP")) return text;
        String s = SpokenEnvelope.trim(Normalizer.normalize(text, Normalizer.Form.NFKC).trim());
        String[] xyz = new String[3];
        Matcher m = VECTOR.matcher(s);
        if (m.matches()) {
            if (s.contains("(") != s.contains(")")) return text;
            for (int i = 0; i < 3; i++) {
                int v = Integer.parseInt(m.group(i + 1));
                if (Math.abs(v) > 256) return text;
                xyz[i] = v == 0 ? "~" : "~" + v;
            }
            return "把我传到 " + coords(xyz);
        }
        if (s.matches(".*[0-9] +[0-9].*")) return text;
        s = s.replace(" ", "");
        m = SITE.matcher(s);
        if (m.matches() || (m = SET.matcher(s)).matches()) {
            if (put(xyz, axis(m.group(1)), m.group(2))) return "把我的重生点设在 " + coords(xyz);
        } else if ((m = BOTH.matcher(s)).matches() || (m = ONE_JUMP.matcher(s)).matches() || (m = ORDER.matcher(s)).matches()) {
            if (put(xyz, axis(m.group(1)), m.group(2)) && put(xyz, axis(m.group(3)), m.group(4)))
                return "把我传到 " + coords(xyz);
        } else if ((m = AXIS.matcher(s)).matches()) {
            int a = "xXyYzZ".indexOf(m.group(1)) / 2;
            if (a == 1 && m.group(4) != null) return text;
            if (put(xyz, a * 2 + ("负".equals(m.group(2)) ? 1 : 0), m.group(3))) return "把我传到 " + coords(xyz);
        } else if ((m = NAMED.matcher(s)).matches()) {
            for (int i = 1; i <= 7; i += 3) {
                int a = "xXyYzZ".indexOf(m.group(i)) / 2;
                String step = m.group(i+1), amount = m.group(i+2);
                if ("不变".equals(step)) {
                    if (xyz[a] != null || amount != null) return text;
                    xyz[a] = "~";
                } else if (!put(xyz, 2 * a + (step.contains("减") ? 1 : 0), amount)) return text;
            }
            return "把我传到 " + coords(xyz);
        }
        return text;
    }
}

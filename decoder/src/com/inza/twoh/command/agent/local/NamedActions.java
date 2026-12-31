package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bind at most one literal player. Requests involving two other players stay with the planner. */
final class NamedActions {
    private static final String LEAD = "(?:(?:请你|请|现在|麻烦你|麻烦|帮我|直接|立刻|先|给我) *){0,3}";
    private static final String NAME = " *(?:玩家 *)?((?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z0-9_]{1,16}+) *";
    private static final String END = "(?:一下|吧|呗|谢谢|呀|啊|就行|就好){0,2}[!。 ]*";
    private static final String SITE = "(?:我(?:的|现在|当前|现在的|现在站的|所在的|站的)?(?:位置|脚下|坐标|地方|这一格|这格)|这儿|这里|此处|原地|当前位置|当前坐标|我这儿|我这里|我这|脚下这格)";
    private static final String HOME = "(?:个人)?(?:重生|复活|出生)(?:点|位置|坐标|地点|地)";
    private static final String SET = "(?:改|设置|设|定|设定|更改|设置好|绑定|换|放)(?:一下|下|个|一个)?";
    private static final String MODE = "(?:冒险|创造|生存|观察者|旁观者|旁观)";
    private static final String SWAP = "(?:调|切换|切|改|转|换|变|设|设置)(?:一下|下)?(?:回到|到|为|成|回|至)?";
    private static final Pattern PLAYER_MODE = Pattern.compile(LEAD
            + "(?:(?:进图|上线|进服|刚进来|新来|刚上线|负责红石|负责建造|负责建筑|负责指挥|负责测试|负责解谜|守门|观战|做裁判|开服)的)?(?:给|帮|把|将|让|为)?" + NAME + "(?:也|的)?(?:该(?:进场|退场|上场|下场|上了|休息)了, *(?:把|让|给|帮)[他她])?"
            + "(?:的)?(?:游戏模式|模式)?(?:从" + MODE + "(?:模式)?)?" + SWAP + "(" + MODE + ")(?:模式)?" + END);
    private static final Pattern WANTS_MODE = Pattern.compile(LEAD
            + "(?:(?:进图|上线|进服|刚进来|新来|刚上线)的)?" + NAME
            + "(?:想要|要用|想用|想玩|要玩|要切到|想换成|用)(" + MODE + ")(?:模式)?(?:入场|开局|进场|开始游戏)? *, *(?:给他|给她|帮他|帮她|替他|替她)" + SWAP + "(?:好)?" + END);
    private static final Pattern ZERO_POINTS = Pattern.compile(LEAD + "(?:把|将|给)?" + NAME
            + "(?:的)?(?:这一级|本级|当前级别|当前等级|这级)?(?:的)?(?:经验进度|经验条|经验点数|经验点)"
            + "(?:设为零|归零|清零|调到零|归0|清空)(?:,? *(?:等级|级数)(?:保持不变|不变|别动|保留))?" + END);
    private static final Pattern PLAYER_SPAWN = Pattern.compile(LEAD
            + "(?:(?:把|将)?" + NAME + "(?:的)?" + HOME + SET + "|(?:给|帮|为)" + NAME + SET + HOME + "|(?:给|帮|为)" + NAME + "(?:把|将)?" + HOME + SET + ")"
            + "(?:,? *(?:就)?(?:在|到|成|为|至)?(?:坐标)? *(" + SITE + "|[-~0-9 ,]{5,40}))?" + END);
    private static final Pattern RESPAWN = Pattern.compile(LEAD + "我(?:以后|下次)?(?:死了|挂了|死亡后|死后)(?:就)?在"
            + SITE + "(?:复活|重生|出生)(?:, *)(?:帮我|给我|请)" + SET + "(?:" + HOME + ")?" + END);

    private NamedActions() {}

    static LocalPlan parse(String raw, SlotLexicon lexicon) {
        String s = Normalizer.normalize(raw, Normalizer.Form.NFKC).trim();
        s = CoordinateFrame.normalize(s);
        Matcher m = PLAYER_MODE.matcher(s);
        if (!m.matches()) m = WANTS_MODE.matcher(s);
        if (m.matches()) {
            String value = m.group(2);
            String mode = value.equals("生存") ? "survival" : value.equals("创造") ? "creative"
                    : value.equals("冒险") ? "adventure" : "spectator";
            return LocalPlan.single("gamemode " + mode + " " + m.group(1));
        }
        m = ZERO_POINTS.matcher(s);
        if (m.matches()) return LocalPlan.single("experience set " + m.group(1) + " 0 points");
        if (RESPAWN.matcher(s).matches() || CoordinateFrame.selectsCurrentBlock(s))
            return LocalPlan.single("spawnpoint @s");
        m = PLAYER_SPAWN.matcher(s);
        if (!m.matches()) return null;
        String target = m.group(1) != null ? m.group(1) : m.group(2) != null ? m.group(2) : m.group(3);
        String destination = m.group(4);
        if (destination == null || destination.matches(SITE)) return LocalPlan.single("spawnpoint " + target);
        if (!destination.matches("(?:~?-?[0-9]{1,8}|~)(?:[ ,]+(?:~?-?[0-9]{1,8}|~)){2}")) return null;
        Utterance pos = Utterance.scan("设置我的重生点 " + destination, lexicon);
        if (pos == null || pos.position == null || !pos.amounts.isEmpty() || pos.player != null
                || pos.position.contains(".") || pos.position.contains("^")) return null;
        return LocalPlan.single("spawnpoint " + target + " " + pos.position);
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * A destination must already be bound. Never look up a landmark, bed, last
 * death or a dimension: place labels here only qualify a supplied coordinate.
 */
final class SpokenLocation {
    private static final String LEAD = "(?:(?:就|请|先|帮忙|帮我|给我|替我|直接|我想|我要|我需要|我希望)){0,3}";
    private static final String MY = "(?:个人的?|本人的?|我(?:自己|本人)?的?|自己(?:的)?|我下次的?|我个人的?)?";
    private static final String HOME = "(?:重生|复活|出生)(?:点|地|位置|地点|地方|坐标)";
    private static final String NOW = "(?:这里|这|这儿|此地|此处|原地|当前|脚下|脚底下|我?脚下这个地方|我?现在这个地方|我?现在站的这格|我站的这格|当前位置|当前的位置|现在的位置|我的当前位置|我(?:的|当前|现在|目前|现在站的|目前站的|站的|所在的)?(?:位置|坐标|地方|脚下|脚底下))";
    private static final String PLACE = "(?:我家|家门口|家里|山顶|山上|山下|基地|矿洞|海底神殿|神殿|村庄|村口|林地府邸|营地|大本营|雪山|遗迹|矿井|要塞|地牢|城堡|海边|刷怪塔|仓库|广场|小镇|堡垒|城墙|屋顶|塔顶|下界门|传送门)(?:门口|外面|里面)?";
    private static final String XYZ = "(?:(?:" + PLACE + "的?)?(?:坐标|位置|这个位置|这个坐标)?(?:是|为|:|在)?C(?:这里|这儿|这地方|这个地方)?)";
    private static final String POS = "(?:" + NOW + "|" + XYZ + ")";
    private static final String SET = "(?:设|设置|定|定位|改|换|挪|移动|改设|放|记|记录|绑定|存|保存|改动|设定)(?:去|到|在|为|至|成|回|一下|上|下)?";
    private static final String DIE = "(?:(?:我|我下次|下次我|本人)?(?:死亡后?|死了以后|死了之后|死了|死后|挂了以后|挂掉后?|挂了|阵亡后?))";
    private static final Pattern RESPAWN = Pattern.compile(LEAD + "(?:"
            + "(?:把|将|给|我想把)?" + MY + "(?:新|下次的?)?" + HOME
            + "(?:就|直接|帮我|给我|现在|想|要){0,2}" + SET + POS + "(?:设一下|设好|,不用传送|,别传送我)?"
            + "|(?:把|将|拿|用|就拿|在)" + POS + "(?:当作|作为|当|记作|就)?(?:" + SET + ")?" + MY + HOME
            + "|(?:让|让我|我想|我想让|下次|以后|以后让|以后我|下次让|想要|请让|我下次)?"
            + "(?:下次|我以后|以后|我|让我)?" + DIE + "?(?:就|请|还|也|要|让我|想|想要){0,2}在" + POS
            + "(?:重生|复活|再出现)(?:,?(?:给我|请|帮我)?(?:设一下|设好|设置好|记住|记一下))?"
            + "|(?:我下次|下次我|以后我|让我下次|我以后)(?:重生|复活)(?:就|要|要出现|直接)?在" + POS
            + "|(?:让|以后|下次|以后让)?" + DIE + "(?:请|帮我|把我|就|再)?(?:重生在|复活在|回到|返回)" + POS
            + "|(?:记一下,|替我记一下,)?" + POS + "(?:就是|作为|当|就当)" + MY + "(?:新)?" + HOME
            + "|" + PLACE + "的?(?:坐标|位置)(?:是|为|在)?C,(?:请|给我|帮我)?" + SET + MY + HOME
            + ")(?:,?(?:别传送我|不用传送|不用传我|不要传送))?");
    private static final String TRAVEL = "(?:拉|传|传送|瞬移|送|带|挪|移|飞|移动|闪现|传送我|传我|送我|拉我|带我)";
    private static final String VERB = "(?:(?:把|将|让)?(?:我|本人|我本人|我自己)?(?:直接|马上|想|想被|需要|要)?"
            + TRAVEL + "(?:去|到|至|往|去到|回到|回|过去|过来)?)";
    private static final String GO = "(?:我要去|我想去|我需要去|让我去|" + VERB + ")";
    private static final String MOVE = "(?:帮我|给我|直接|请|现在|请把我|把我){0,2}" + TRAVEL + "(?:过去|过去吧|到那|到那边|回去|过去一下)";
    private static final Pattern VISIT = Pattern.compile(LEAD + "(?:"
            + GO + "(?:" + XYZ + "|\\(C\\)|C那里的" + PLACE + ")"
            + "|" + GO + PLACE + ",(?:坐标|位置|就在|地点|定位)(?:是|为|:|在)?C"
            + "|(?:我想去|我需要去|我要去|目的地是)" + PLACE + ",(?:帮我|请)?" + VERB + XYZ
            + "|(?:我记得|我知道|我的)?" + PLACE + "(?:的)?(?:位置|坐标)?(?:是|在|为|:)?C," + MOVE
            + ")");

    static LocalPlan decode(Utterance u, String action) {
        if (u.player != null || u.heldItem != null || u.subject != null || u.ambiguous || !u.amounts.isEmpty()) return null;
        if ("SPAWNPOINT".equals(action) && (u.position == null || !Targeting.has(u.position, ".", "^"))
                && RESPAWN.matcher(SpokenEnvelope.trim(u.text)).matches())
            return LocalPlan.single("spawnpoint @s" + (u.position == null ? "" : " " + u.position));
        if ("TP_COORD".equals(action) && u.position != null && VISIT.matcher(SpokenEnvelope.trim(u.text)).matches())
            return LocalPlan.single("tp @s " + u.position);
        return null;
    }

    private SpokenLocation() {}
}

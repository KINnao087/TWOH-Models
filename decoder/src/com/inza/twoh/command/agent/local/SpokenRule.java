package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Explicit Boolean settings. A check box can be named on either side of
 * the desired change. The inferred action and the logical polarity must
 * agree, in particular when the player says "掉落" instead of "保留".
 */
final class SpokenRule {
    private static final String AREA = "(?:(?:在|给|把|让|到)?(?:本|咱|整个|这个|全|当前)?(?:服|全服|服务器|世界|游戏)(?:里|中|内|的)?(?:全体玩家|所有玩家)?(?:都|一律)?)?";
    private static final String OPTION = "(?:(?:世界|游戏)?(?:规则|设置|选项)(?:里|中|里的|中的|内|的|改一下,|调整一下,)?)?";
    private static final String RULE = "((?:死亡|死后|死)(?:不掉落|保留物品栏?|保留背包|保包|掉落)(?:物品|道具|装备|背包|东西)?|(?:日夜|昼夜|天气)(?:自动)?(?:循环|交替|更替|切换|轮换|轮转|变化))";
    private static final String ON = "开|开启|打开|开个|开下|开一下|启用|启动|恢复|勾选|勾上|打勾|重新开启|重新打开|重新启用|继续";
    private static final String OFF = "关|关闭|关掉|关下|关一下|停用|暂停|停止|禁用|取消|取消勾选|去掉|去掉勾选|去掉勾|取消掉|关上|取消打勾";
    private static final String POLARITY = "(" + ON + "|" + OFF + ")";
    private static final Pattern ENABLE = Pattern.compile("(?:" + ON + ")");
    private static final Pattern BEFORE = Pattern.compile(
            "(?:把|替我|给我|帮我|让)?" + AREA + OPTION + "(?:给我|把|请|给|将|直接|一律)?" + POLARITY
            + "(?:这个|那个|这条|游戏规则|游戏里的|游戏的|当前的)?" + RULE
            + "(?:这个选项|这个规则|的规则|那个勾|的勾|,全服生效|,所有人都生效)?");
    private static final Pattern AFTER = Pattern.compile(
            "(?:把|替我|给我|帮我|让)?" + AREA + OPTION + "(?:把|请把|将|给)?" + RULE
            + "(?:选项|开关|这个选项|这个规则|的规则|游戏规则|那一项)?"
            + "(?:,?(?:直接|统一|改成|改为|设置成|设为|设成|调到|切到|给我|帮我|要|从现在开始|现在|先|就|请|给)){0,2}" + POLARITY + "(?:状态|吧)?");

    static LocalPlan decode(Utterance u, String label, String phrase) {
        if (u.subject != null || u.player != null || u.position != null || !u.amounts.isEmpty()) return null;
        Matcher match = BEFORE.matcher(phrase);
        boolean first = match.matches();
        if (!first) {
            match = AFTER.matcher(phrase);
            if (!match.matches()) return null;
        }
        String key = match.group(first ? 2 : 1);
        boolean value = ENABLE.matcher(match.group(first ? 1 : 2)).matches();
        String prefix, rule;
        if (key.startsWith("死")) {
            rule = "keepInventory";
            prefix = "KEEP_";
            if (key.contains("掉落") && !key.contains("不掉落")) value = !value;
        }
        else if (key.startsWith("天气")) {
            rule = "doWeatherCycle";
            prefix = "SKY_";
        }
        else {
            rule = "doDaylightCycle";
            prefix = "SUN_";
        }
        if (!label.equals(prefix + (value ? "ON" : "OFF"))) return null;
        return LocalPlan.single("gamerule " + rule + " " + value);
    }

    private SpokenRule() {}
}

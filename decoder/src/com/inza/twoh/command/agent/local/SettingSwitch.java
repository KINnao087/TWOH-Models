package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The network picks the option family. The payload is a Boolean expression, not
 * a learned guess: closing a lock starts a cycle, closing a cycle stops it.
 * The whole utterance must reduce to ONE option and ONE operation on it.
 */
final class SettingSwitch {
    private static final String NATURAL = "(?:(?:自动|自己|自然|正常|随机|照常|继续|重新|不断))?";
    private static final String SUN = "(?:日夜|昼夜|白天和?黑夜|时间|游戏时间)";
    private static final String SKY = "(?:天气|晴雨)";
    private static final String CYCLE = "(?:" + SUN + "|" + SKY + ")" + NATURAL
            + "(?:交替|更替|轮换|轮转|流逝|流动|循环|变化|切换|变换|推进|更换|运转|移动|转动)";
    private static final String SUBJECT = "(?:" + SUN + "|" + SKY + ")";
    private static final String LOCK = "(?:" + SUBJECT + "(?:锁|锁定|固定|冻结|暂停)|(?:固定|锁定|冻结|暂停)" + SUBJECT + ")";
    private static final String DEATH = "(?:死亡后?|死后|死了|死的时候|阵亡后?|挂了)";
    private static final String GEAR = "(?:装备和物品|背包物品|物品栏|背包|物品|道具|装备|东西|身上的东西|所有物品|包里的东西)";
    private static final String KEEP = "(?:" + DEATH + "(?:(?:不掉落?|不丢)" + GEAR + "?|(?:保留|保存|保住)" + GEAR
            + "|保包|" + GEAR + "保留)|保留(?:物品栏|背包)|物品死亡保留)";
    private static final String DROP = DEATH + "(?:正常|照常|会)?(?:掉落" + GEAR + "?|(?:丢|爆|掉)" + GEAR + ")";
    private static final Pattern LOCKED = Pattern.compile(LOCK);
    // When a clipped option could cause inventory loss, require an explicit
    // verb, an object or a named setting, not the bare term used in menus.
    private static final Pattern CLIPPED = Pattern.compile(
            "(?:帮我|给我|把|将|请)?开(?:死亡|死后|阵亡)掉落|(?:把|将)?(?:死亡|死后|阵亡)掉落开");
    private static final Pattern DROPS = Pattern.compile(DROP);
    private static final Pattern HOLD = Pattern.compile(KEEP);
    private static final String KEY = "(" + CYCLE + "|" + LOCK + "|" + KEEP + "|" + DROP + ")";
    private static final String NOUN = "(?:选项|开关|规则|设置|功能|勾|那一项|那项)";
    private static final String AREA = "(?:(?:这个|当前|本|全|整个)?(?:服|服务器|地图|世界|游戏|存档|档)(?:的|里|里边)?)?";
    private static final String META = "(?:(?:游戏|全局|全球|世界)?(?:规则|设置)(?:里|中|内|中的|里的|改下,|调整一下,)?)?";
    private static final String START = "(?:我希望|我想|请|麻烦|帮我|给我|替我|先|把|将){0,3}" + AREA + META
            + "(?:请|先|现在|帮我|把|给我|直接|将){0,2}";
    private static final String ON = "开|开启|打开|开一下|开下|开起来|启用|启动|恢复|勾上|勾选|打勾|打上|重新开启|重新打开|重新启用";
    private static final String OFF = "关|关闭|关上|关掉|关了|关一下|关下|禁用|停用|取消|取消掉|取消勾选|暂停|停止|去掉|撤掉|解除|关起来";
    private static final Pattern ENABLE = Pattern.compile(ON);
    private static final String OP = "(" + ON + "|" + OFF + ")";
    private static final String OPTION = "(?:(?:这条|那个|的|这项|这个|那条|那项)?" + NOUN + ")?";
    private static final String END = "(?:状态|了|,全服生效|,全服有效|,对所有人生效)?";
    private static final Pattern FIRST = Pattern.compile(START + OP + AREA + KEY + OPTION + END);
    private static final Pattern LAST = Pattern.compile(START + KEY + OPTION
            + "(?:,?(?:给|给我|替我|帮我|设为|设成|设置为|改为|改成|调成|调到|调为|变成|切到|现在|直接|先|就)){0,2}" + OP + END);
    private static final Pattern RESUME = Pattern.compile(
            "(?:(?:让|把|将|恢复|恢复成|恢复正常)(?:游戏里的|这个世界的|这个世界|现在的|当前的)?"
            + SUBJECT + "(?:继续|恢复|重新|接着|照常|正常|自己|自然|自动){0,3}(?:解锁|流动|往前走|变化|切换|交替|流逝|更替|变换|轮转|走起来)|"
            + "别再?(?:锁|固定|锁住|冻结)" + SUBJECT + "了?)");
    private static final Pattern FREEZE = Pattern.compile(
            "(?:让|把|将|请|帮我|给我)?(?:现在的?|当前的?|此刻的?)?"
            + "(?:(" + SUBJECT + ")(?:给我|先|就)?(?:停在现在|别再走了|别走了|保持现状|停止变化|不再变化|别自己变了|别再自己变了|锁起来|固定下来|固定住|锁住|定住|冻结|别再流动|停止往前走)"
            + "|(?:锁住|锁定|冻结|定住|固定住?)(?:现在的?|当前的?|此刻的?)?(" + SUBJECT + ")|别让(" + SUBJECT + ")(?:乱变|继续变化|流动|自动切换))");

    static boolean clipped(String text) {
        return CLIPPED.matcher(SpokenEnvelope.trim(text)).matches();
    }

    static LocalPlan decode(Utterance u, String family) {
        if (u.player != null || u.position != null || u.heldItem != null || u.subject != null) return null;
        String text = u.text;
        if (!u.amounts.isEmpty()) {
            if (u.amounts.size() != 1 || u.amounts.get(0).value != 1 || !text.contains("那N项")) return null;
            text = text.replace("那N项", "那一项");
        }
        text = SpokenEnvelope.trim(text);
        if (CLIPPED.matcher(text).matches()) return null;
        Matcher m = FIRST.matcher(text);
        if (m.matches()) return command(family, m.group(2), ENABLE.matcher(m.group(1)).matches());
        m = LAST.matcher(text);
        if (m.matches()) return command(family, m.group(1), ENABLE.matcher(m.group(2)).matches());
        m = FREEZE.matcher(text);
        if (m.matches()) return cycle(family, text, false);
        m = RESUME.matcher(text);
        if (m.matches()) return cycle(family, text, true);
        return null;
    }

    private static LocalPlan command(String family, String option, boolean enabled) {
        boolean drops = DROPS.matcher(option).matches();
        if (drops || HOLD.matcher(option).matches()) {
            return family.startsWith("KEEP_") ? LocalPlan.single("gamerule keepInventory " + (enabled != drops)) : null;
        }
        return cycle(family, option, enabled != LOCKED.matcher(option).matches());
    }

    private static LocalPlan cycle(String family, String text, boolean value) {
        boolean weather = text.contains("天气") || text.contains("晴雨");
        if (!family.startsWith(weather ? "SKY_" : "SUN_")) return null;
        return LocalPlan.single("gamerule " + (weather ? "doWeatherCycle " : "doDaylightCycle ") + value);
    }

    private SettingSwitch() {}
}

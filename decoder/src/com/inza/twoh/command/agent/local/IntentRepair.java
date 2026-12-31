package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A spoken correction must replace a value of the same property. This is
 * not general last-clause-wins logic: keep the subject, the operation,
 * all unrelated clauses, and any outstanding constraints.
 */
final class IntentRepair {
    private IntentRepair() {}

    private static final String FIX = "(?:不对|口误了?|说反了|说错了|我说错了|刚才说错了|等下,改口|改口了)";
    private static final String LINK = "(?:吧|了|那一档|那档|时段|模式|难度|天气){0,3},?" + FIX
            + ",?(?:改口|应该|还是|就|我|给他|给我|帮我|给她|请|改成|换回|换成|调到|换到|拨到|跳到|切换到|开|设为|选|要|是|设成|切成|改回|换|调回){0,4}";
    private static final String TOGGLE = "(?:启用|禁用|开启|关闭|打开|关掉)";
    private static final String QUANTITY = "[零一二两三四五六七八九十百千万0-9]{1,7}(?:分钟|秒钟?|个?小时)";
    private static final Pattern SWITCH = pair(TOGGLE);
    private static final Pattern DURATION = pair(QUANTITY);
    private static final Pattern VOID = Pattern.compile(
            "(" + TOGGLE + ")(?:吧|啊)?,(?:不是|并不是|而不是|刚才说|我刚说)" + TOGGLE + "(?:是口误|说错了)?[啊吧]?$");
    private static final Pattern INTRO = Pattern.compile("^(?:刚才|刚刚|我|我刚才)?(?:说反了|说错了|口误了?),");

    static Pattern pair(String field) {
        return Pattern.compile("(?:" + field + ")" + LINK + "((?:" + field + "))");
    }
    static String single(Pattern pair,String input) {
        Matcher m=pair.matcher(input);
        if (!m.find()) return input;
        int begin=m.start(), end=m.start(1);
        return m.find() ? input : input.substring(0,begin)+input.substring(end);
    }
    static String weather(String input) { return single(DURATION,input); }
    static String toggle(String input) {
        String change=single(SWITCH,input);
        change=VOID.matcher(change).replaceFirst("$1");
        return change.equals(input) ? input : INTRO.matcher(change).replaceFirst("");
    }
}

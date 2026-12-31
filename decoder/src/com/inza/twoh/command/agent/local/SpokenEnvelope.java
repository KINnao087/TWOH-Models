package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Removes only bounded *outer* speech markers, never an operand or an inner clause. */
final class SpokenEnvelope {
    private static final Pattern LEAD = Pattern.compile(
            "^(?:麻溜儿|麻溜|劳您驾|快快快|搞快点|赶紧的|兄弟|小助手|哥们|这一次请|这次|这回|在游戏里|我希望你|我想让你|请马上|请直接|请你|请|麻烦现在|麻烦帮我|麻烦你|麻烦|"
            + "拜托了|拜托你|拜托啦|拜托|劳烦你|劳烦|劳驾|帮忙|帮个忙|给我马上|给我直接|快帮我|快一点|快点|赶紧|"
            + "快|立刻执行|现在请你|现在就|就现在|现在|立马|马上就|马上|立刻|立即|直接执行|直接),?");
    private static final Pattern TAIL = Pattern.compile(
            ",?(?:就可以了|就行了|就够了|就好了|就行|就好|快点|就现在|现在就做|现在就执行|现在执行|马上执行|"
            + "直接执行|立刻执行|立即执行|立即生效|麻烦了|谢谢你|谢谢啦|谢谢|辛苦啦|辛苦了|麻烦啦|谢啦|谢了|拜托了|拜托|有劳了|[吧啊呀呗哇哈啦噻撒喽齁嘛咯哦])$");
    private static final Pattern ASK = Pattern.compile("^(?:能不能帮我|可以帮我|能帮我|能帮忙)(.+)吗\\??$");

    static String trim(String text) {
        Matcher polite = ASK.matcher(text);
        if (polite.matches()) text = polite.group(1);
        for (int i = 0; i < 4; i++) {
            Matcher left = LEAD.matcher(text);
            if (!left.find()) break;
            text = text.substring(left.end());
        }
        for (int i = 0; i < 3; i++) {
            Matcher right = TAIL.matcher(text);
            if (!right.find()) break;
            text = text.substring(0, right.start());
        }
        return text;
    }

    private SpokenEnvelope() {}
}

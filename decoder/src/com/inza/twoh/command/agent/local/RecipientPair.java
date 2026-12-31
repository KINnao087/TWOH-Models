package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Two literal names have roles, not "one ambiguous player". Only accept a
 * complete from->to grammar. No selectors, coordinate modifiers, fuzzy
 * references or guessed players. Personal-relative commands stay separate.
 */
final class RecipientPair {
    private RecipientPair() {}
    private static final String ID="(?:玩家|队友|伙伴|朋友|小伙伴|名叫|叫作|名字是|游戏名为|ID是|名字叫)? *((?=[0-9]{0,15}[a-zA-Z_])[a-zA-Z0-9_]{1,16}+) *";
    private static final String START="(?:(?:帮我|麻烦|请|替我|麻烦你|请你|帮忙|赶快|现在|立刻|先|赶紧|直接|你|快把|给我|这就|马上|快点|要) *,? *){0,4}";
    private static final String ACTION="(?:传送|瞬移|移动|转移|tp|TP)(?:一下|一下子|过去)?(?:给|到|去|至|到达)";
    private static final String AT="(?:的|目前的|当前的|现在|现有的|当前位置的|现在的)?(?:所在的?|站的|站着的|所在的那个|站的那个|此刻站的|站着的那个)?(?:位置|坐标|所在处|那个点|点|地方|身边|那儿|那边|那|那里|旁边|跟前|这儿|这里)?";
    private static final String END="(?:去|就好|就行|谢谢|就可以了|吧|啦|哈|啊|呗|了|一下|即可|直接传|赶紧传|传过去|请传送|现在传|直接传送|麻烦了|[。!,]){0,4}";
    private static final Pattern NAME=Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
    private static final Pattern DIRECT=Pattern.compile(START+"(?:将|把|让|帮|令|给)? *"+ID+"(?:这个玩家|这位玩家)?(?:直接|给我|马上|现在|立刻)?"+ACTION+" *"+ID+AT+END);
    private static final Pattern CAUSATIVE=Pattern.compile(START+"(?:传送|瞬移|移动|tp|TP) *"+ID+"(?:去|到|至|给) *"+ID+AT+END);
    private static final Pattern DESTINATION=Pattern.compile(START+ID+"(?:是|为)(?:要被传送|要传送|被传送|要传|被传|要移动|要瞬移|要送|需要移动|要被传|要被移动)的(?:人|玩家) *,? *(?:目标|终点|目的地|落点|终点位置|传送点)(?:是|为|就选|选|设为|用|定在|就定在) *"+ID+AT+END);
    // Both operands are other players. Require explicit teleport terminology;
    // single-character verbs ("传","拉","送") also refer to items and invitations.
    private static final Pattern GROUP=Pattern.compile(
            "^(?:为了|因为|他们|她们|两人|两个人|这两人|他俩|她俩|两位队友){1,3}(?:需要|想|要|打算|准备|正打算|马上|正在)?(?:一起|现在|在游戏里)?(?:见面|会和|会合|碰头|汇合|集合|组队|碰面|会面|组队出发|一起出发|见个面) *, *");
    static LocalPlan parse(String raw) {
        if(raw.length()>75 || !Targeting.has(raw,"传","瞬移","送","挪","移动","tp","TP","拉"))return null;
        Matcher names=NAME.matcher(raw);
        if(!names.find() || !names.find())return null;
        String text=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim();
        if(text.indexOf('@')>=0 || text.indexOf('/')>=0)return null;
        text=GROUP.matcher(text).replaceFirst("");
        Matcher m=DIRECT.matcher(text);
        if(!m.matches() && !(m=CAUSATIVE.matcher(text)).matches() && !(m=DESTINATION.matcher(text)).matches())return null;
        String a=m.group(1),b=m.group(2);
        if(a.equalsIgnoreCase(b) || "tp".equalsIgnoreCase(a) || "tp".equalsIgnoreCase(b))return null;
        return LocalPlan.single("tp "+a+" "+b);
    }
}

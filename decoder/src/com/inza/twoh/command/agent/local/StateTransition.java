package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Symmetric state values are particularly easy to confuse in short
 * utterances ("把晴天改为雨天" vs. "把雨天改为晴天"). Recognize only a
 * complete typed transition, preserving the recipient and duration.
 */
final class StateTransition {
    private StateTransition() {}
    private enum Field { CLOCK, SKY, MODE, DIFFICULTY }
    private static final class Value {
        final Field field;
        final String command;
        Value(Field field,String command) { this.field=field;this.command=command; }
    }
    private static final Map<String,Value> VALUES=new LinkedHashMap<>();
    private static void put(Field field,String command,String... words) {
        Value v=new Value(field,command);
        for (String name:words) VALUES.put(name,v);
    }
    static {
        put(Field.CLOCK,"time set 0","黎明","日出","太阳升起","清晨","破晓");
        put(Field.CLOCK,"time set day","白天","白昼","日间","白日","早上","天亮");
        put(Field.CLOCK,"time set noon","中午","正午","午时");
        put(Field.CLOCK,"time set 12000","黄昏","傍晚","落日","日落","太阳落山","太阳下山");
        put(Field.CLOCK,"time set night","夜晚","黑夜","夜间","晚上","天黑");
        put(Field.CLOCK,"time set midnight","半夜","午夜","子夜","深夜");
        put(Field.SKY,"weather clear","晴天","晴朗","大晴天","晴");
        put(Field.SKY,"weather thunder","雷雨天","雷暴","雷雨","雷阵雨","暴风雨","打雷");
        put(Field.SKY,"weather rain","雨天","下雨天","下雨","降雨","普通雨天");
        put(Field.MODE,"gamemode survival","生存");
        put(Field.MODE,"gamemode creative","创造");
        put(Field.MODE,"gamemode adventure","冒险");
        put(Field.MODE,"gamemode spectator","旁观者","旁观","观察者","观战","观众");
        put(Field.DIFFICULTY,"difficulty peaceful","和平");
        put(Field.DIFFICULTY,"difficulty easy","简单","容易");
        put(Field.DIFFICULTY,"difficulty normal","普通","正常");
        put(Field.DIFFICULTY,"difficulty hard","困难");
    }
    private static final String TERM="("+String.join("|",VALUES.keySet())+")";
    private static final String SUFFIX="(游戏模式|模式|难度|天气|时段|时间)?";
    private static final String SHIFT="(?:改|调|切|换|设|设置|换回|调整|切换|变|变更|更改|拨|转|转换|跳)(?:成|到|为|回|至)";
    private static final Pattern DUAL=Pattern.compile(
            "^(?:请|麻烦你?|帮我|帮忙|劳驾|赶紧|给我|替我|现在就|直接|这次|这局|拜托|先|一下){0,3}(?:把|将|让)?"
            + "(?:(?:玩家)?([A-Za-z_][A-Za-z_0-9]{0,15})的?|我的?)?(?:(?:当前|原来|现在|目前)的?)?"
            + "(游戏模式|模式|世界难度|游戏难度|难度|世界时间|游戏时间|时间|天气)?"
            + "(?:由|从|现在是|是|不是|别选|我刚才说的|刚才说的|刚才的|原本是|目前是)?" + TERM + SUFFIX
            + "(?:了|是口误|说错了|不对)?[,]?(?:就|现在|请|给我|帮我|直接|再帮我|还是|麻烦){0,2}" + SHIFT
            + TERM + SUFFIX + "(?:,?(?:并)?(?:持续|时长为?|保持|维持|时间为?)?([0-9零〇一二两三四五六七八九十百千万]+(?:秒钟?|分钟|小时)))?"
            + "(?:吧|呀|啦|啊|谢谢|就好|就行|一下){0,2}[。!]*$");
    private static final Pattern DURATION=Pattern.compile(
            "^[0-9零〇一二两三四五六七八九十百千万]+(?:秒钟?|分钟|小时)");
    private static final Pattern ORIGIN=Pattern.compile(
            "(?:把|将|由|从|原本|当前|原来|现在)?"+TERM+SUFFIX+"(?:给我|帮我|直接)?"+SHIFT);
    private static boolean field(String word,Field type) {
        if (word==null) return true;
        if (word.endsWith("模式")) return type==Field.MODE;
        if (word.endsWith("难度")) return type==Field.DIFFICULTY;
        if (word.equals("天气")) return type==Field.SKY;
        return type==Field.CLOCK;
    }
    private static String key(String raw) {
        return Normalizer.normalize(raw,Normalizer.Form.NFKC).trim().replace(" ","");
    }
    static LocalPlan parse(String raw,IntentModel model) {
        if (raw==null || model==null || raw.length()>88 || !has(raw,"改","调","切","换","设","转","变","跳","拨")) return null;
        Matcher m=DUAL.matcher(key(raw));
        if (!m.matches())return null;
        Value before=VALUES.get(m.group(3)),after=VALUES.get(m.group(5));
        if (before.field!=after.field || !field(m.group(2),after.field) || !field(m.group(4),after.field)
                || !field(m.group(6),after.field))return null;
        String who=m.group(1),span=m.group(7);
        if (who!=null && after.field!=Field.MODE || span!=null && after.field!=Field.SKY) return null;
        DirectiveSlots f=DirectiveSlots.read(raw,model);
        if (f==null || f.u.position!=null || !java.util.Objects.equals(who,f.u.player))return null;
        String result=after.command;
        if (span!=null) {
            if (f.numbers.size()!=1)return null;
            int duration=f.seconds(f.numbers.get(0));
            if (duration<=0)return null;
            result+=" "+duration;
        } else if (!f.numbers.isEmpty())return null;
        return LocalPlan.single(result+(after.field==Field.MODE?" "+f.target:""));
    }

    // Never execute the old state if a material qualifier prevents a
    // transition from being bound (e.g. asking for a mod-specific state).
    static boolean repeatsSource(String s,String value) {
        if (!has(s,"改","调","切","换","设","转","变","跳","拨"))return false;
        Matcher m=ORIGIN.matcher(s);
        if (!m.find())return false;
        // In "晴天设成十分钟" the change applies to the duration.
        if (value.startsWith("weather ") && DURATION.matcher(s.substring(m.end())).find()) return false;
        String old=VALUES.get(m.group(1)).command;
        return (value.equals(old)||value.startsWith(old+" ")) && !DUAL.matcher(s).matches();
    }
}

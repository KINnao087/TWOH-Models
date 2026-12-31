package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A previous choice is not a second value ("从困难改到普通"). Account for
 * both mentions and require an explicit replacement in the same field.
 */
final class StateChoice {
    private static final String MODES="创造|生存|冒险|旁观者?|观察者|观战|观众";
    private static final String DIFFICULTIES="和平|普通|正常|标准|简单|困难|容易";
    private static final String CLOCK="日出|太阳刚?升起|清晨|破晓|黎明|天亮|白天|日间|白日|白昼|正午|午时|中午|太阳下山|太阳刚?落山|黄昏|傍晚|日落|落日|夜晚|晚上|夜里(?:十二点)?|黑夜|深夜|半夜(?:十二点)?|夜间|午夜";
    private static final String SKY="晴朗|大?晴天|放晴|出太阳|下雨天|下雨|雨天|下雷雨|雷雨|雷暴|打雷|下[一1]?场雨|下点(?:普通的)?雨|来一场雨|让雨停|停雨|雨停|收雨";
    private static final Pattern CHANGE=Pattern.compile(
            "(?:改|调|换|切|选|开|设|拨|过|跳|转|进|选|是|调整|设置|变|切换|启动|更改)(?:个|到|为|成|回|至|下|一下|用|起来)?");
    private static final Pattern BLOCK=Pattern.compile(
            "如果|同时|一边|先.{0,12}再|之后|以后|之前要|结束时|再去|再把|再切|再调|再加|再关|再开|再设|等.{0,10}再|只在|某个|沿用|一旦|什么时候|之前再|否则|接着|然后|有条件|才|或者|的话|轮流|依次|一直|反复|别执行|不执行|撤销|说完|提到|问|刚想起|说的是|预览|假设|模拟|发言|写|记录|举例|提问|再说|重来|好像|没决定|要不要|我怕|先等|提示|仅|取消执行|指令|命令|看到|听到|告诉|听说|上一个|之前的操作|怎么|照做|学会|不起作用|忍住|执行了吗|别照|只想|管理员|马上再|是吗|为什么|什么|不确定|不处理");
    private static final Pattern PRIOR = Pattern.compile(
            "(?:本来|原来|之前|目前|现在|刚才|上一局|上次|原先|先前|以前)(?:开着|开|用|选了|选择|用的|是|调的|设置的|切的|设置|有|用的是|开的是|调的是|的|切成|还是|选的是|的模式是|的难度是|选择的是|是个)?$"
            + "|(?:说成|说的是|说过的?|本来说要|说要|说只要|本来想要|原本打算选|别调到|别按刚才说的|别按之前的|说的|说要调到|说要切成|说要开|上次开的|别选|不选|不要选|别调成|别换成|先别开|不是要|不是给我开|别再给我调成|别给我开|别来|别来场|别把(?:玩家|队友)?[A-Za-z0-9_]{1,16}变成|别把我变成|不用|别|别用|不要|不要再|不选|不想用|不想要|不是|别开|不要再用|别换|不要切|不需要|不再|不用选|不用开|不要开|别给我开|别切|不要改|别改|不切|不用改|不想切|不想再用)(?:成|到|为|去|开|来|用|下|一场)?$");
    private static final Pattern AFTER = Pattern.compile(
            "^(?:(?:游戏)?模式|难度|天气|天|了|去|吧|的|先){0,3}(?:不算|是口误|是说错了|说错了|不是我要的|不合适|不太合适|不行|不想再用|没意思|不要了|不适合|就算了|算了|就免了|先不选|别用了|不考虑|不用了|不对|不想要了|不选了|选错了|点错了|切错了|已经用过|太难了|太简单了)");
    private static final Pattern FROM = Pattern.compile(
            "从(?:原来的?|之前的?|当前的?)?(?:"+MODES+"|"+DIFFICULTIES+"|"+CLOCK+"|"+SKY+")(?:游戏模式|模式|难度|天气)?(?=调|改|升|降|换|切|变|转|跳|设)");
    private static final Pattern CONTRAST = Pattern.compile(
            "而(?:不(?:是|要)|非)(?:"+MODES+"|"+DIFFICULTIES+"|"+CLOCK+"|"+SKY+")(?:模式|难度|天气)?");
    private static final Pattern DIRECTIVE = Pattern.compile(
            "放晴|雨停|停雨|晴天|让雨停|下点普通的雨|就用|就按|按照|帮忙|按.{1,5}来|下场雨|来一场雨|下点雨|下雨|下场|换一下|选择|设置|调整|打开|切换|切[到成回]|调[到为成回]|设[为成]|改[为成回]|换[成到回]|给我|帮我|麻烦|设定|变成|要|选|先开|启用|现在|改用");
    private static final Pattern LAST = Pattern.compile("^(?:我|我这次|这次|这回|现在|这个存档的难度我|这个世界的难度我)?(?:不对|口误|口误了|刚才口误|刚才点错天气了|说错了|刚才说错了|改主意了|改口了|改主意啦|主意变了|换主意了|刚才选错了|选择错了|我改变主意了|刚才说错模式了|之前说错了|说反了)[呀啊吧呢]?$");
    private static final Pattern[] TYPES={Pattern.compile(MODES),Pattern.compile(DIFFICULTIES),Pattern.compile(CLOCK),Pattern.compile(SKY)};

    private static final Pattern[] CORRECT={IntentRepair.pair(MODES),IntentRepair.pair(DIFFICULTIES),
            IntentRepair.pair(CLOCK),IntentRepair.pair(SKY)};
    // A previous switch state is an observation. It may only disappear
    // if the same named setting is followed by a direct absolute operation.
    private static final Pattern PREVIOUS_TOGGLE = Pattern.compile(
            "(?:原来|原先|之前|刚才|本来|目前)(?:是)?(?:开|关)(?:着|启|闭)的|(?:现在|原本|之前)(?:是)?(?:开|关)(?:着|启|闭)?的?,(?=.{0,9}(?:打开|关闭|启用|禁用|关掉|开启))"
            + "|^(?:我)?(?:刚才?|先前|之前)说(?:开|关|打开|关闭)是口误,");
    private static final Pattern SINGLE_SWITCH=Pattern.compile(
            "(?:保留|不掉|循环|自动|交替|流动|自然|昼夜|日夜|死后|死亡|天气|时间).{0,22}(?:打开|启用|开启|关闭|禁用|关掉|要开|要关)");
    private static DirectiveSlots switchState(DirectiveSlots f) {
        if (!SINGLE_SWITCH.matcher(f.raw).find() || has(f.raw,"区域","单独","某个","轮流","如果","只对","的人","条件","还是","是否")) return f;
        String changed=PREVIOUS_TOGGLE.matcher(IntentRepair.toggle(f.raw)).replaceAll("").replaceAll("别按(?:刚才|之前|原先)说的(?:开|关)(?:启|闭)?(?=,改成)","");
        if (changed.equals(f.raw)) return f;
        DirectiveSlots end=DirectiveSlots.read(changed,f.fast);
        return end!=null && end.target.equals(f.target) && end.u.position==null && f.u.position==null?end:f;
    }

    private static int family(String action) {
        if (has(action,"ADVENTURE","CREATIVE","SURVIVAL","SPECTATOR")) return 0;
        if (has(action,"PEACEFUL","EASY","NORMAL","HARD")) return 1;
        if (has(action,"DAWN","DUSK","DAY","NOON","MIDNIGHT","NIGHT","TIME_")) return 2;
        if (action.equals("CLEAR") || action.equals("RAIN") || action.equals("THUNDER")) return 3;
        return -1;
    }

    static DirectiveSlots resolve(DirectiveSlots f,String action) {
        int family=family(action);
        boolean rule=action.endsWith("_ON") || action.endsWith("_OFF");
        if (family<0 && !rule) return f;
        String s=f.raw.replace(" ","");
        if (BLOCK.matcher(s.replace("刚才","刚刚")).find()) return f;
        if (rule) return switchState(f);
        String repair=IntentRepair.single(CORRECT[family],f.raw);
        if (family==3) repair=IntentRepair.weather(repair);
        if (!repair.equals(f.raw)) {
            DirectiveSlots corrected=DirectiveSlots.read(repair,f.fast);
            if (corrected!=null && corrected.target.equals(f.target) && corrected.u.position==null && f.u.position==null)
                return corrected;
        }
        Pattern words=TYPES[family];
        Matcher seen=words.matcher(s);
        if (!seen.find() || !seen.find()) return f;
        // "从...到..." and "而不是..." never discard a player, duration or independent clause.
        String updated=CONTRAST.matcher(FROM.matcher(f.raw).replaceAll("")).replaceAll("");
        StringBuilder goal=new StringBuilder();
        boolean changed=!updated.equals(f.raw), explicit=false, lostName=false;
        String name=f.u.player;
        for (String piece:updated.split(",",-1)) {
            String part=piece.replace(" ","");
            if (part.isEmpty()) continue;
            if (LAST.matcher(part).matches()) { changed=true; continue; }
            Matcher m=words.matcher(part);
            if (m.find()) {
                String before=part.substring(0,m.start()), after=part.substring(m.end());
                boolean was=PRIOR.matcher(before).find() || AFTER.matcher(after).find();
                if (was && !m.find() && !has(part,"触发","计时","锁定","秒","分钟","小时","传","杀","改成","加血","背包","游戏规则","玩家都","再换成","保持","禁用","命令","示例","建造","造个","造一","播","演示","掉落","循环")) {
                    if (name!=null && part.contains(name)) lostName=true;
                    changed=true;
                    continue;
                }
                if (CHANGE.matcher(before).find() || DIRECTIVE.matcher(part).find()) explicit=true;
            }
            if (goal.length()>0) goal.append(',');
            goal.append(piece);
        }
        if (!changed || !explicit || !words.matcher(goal).find()) return f;
        if (lostName && family==0 && name!=null) goal.insert(0,"玩家 "+name+" ");
        DirectiveSlots revised=DirectiveSlots.read(goal.toString(),f.fast);
        return revised!=null && revised.target.equals(f.target) && revised.u.position==null && f.u.position==null ? revised:f;
    }

    private StateChoice() {}
}

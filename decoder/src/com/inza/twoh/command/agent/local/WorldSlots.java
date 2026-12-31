package com.inza.twoh.command.agent.local;

import java.util.Locale;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/** Explicit world-state evidence prevents polarity flips (especially turning a negative rule off). */
final class WorldSlots {
    private WorldSlots() {}

    private static final Pattern CHANGE = Pattern.compile(
            "调|改|设置|设[为成到定个下]|变|换|切|开|关|选择|选|回|恢复|快进|跳|过到|跳过|挪|定|弄|搞|整|来|让|给|拉|升|降|锁|增加|加|推进|拨|校|进到|推到|转|重置|过渡|到|换回|换成|想要|需要|我要|麻烦|帮|请|开启|下雨|下雪|停雨|放晴|出太阳|打雷");
    private static final Pattern NOT_WORLD = Pattern.compile(
            "自定义|世界边界|相机|建造模式|旁观视角|游戏速度|速度倍率|时间流速|倍速|降雨量|冰雹|下雪|流星|沙尘|天气预报|火雨|血雨|酸雨|雨雪|台风|末日|末世|极限|超难|高难模式|特殊|多人模式|噩梦|地狱难度|虚空|梦境|超平坦|血月|本地时间|北京时间|现实时间|服务器时间戳|当前日期|时区|掉落率|死亡次数|备份|保留等级|背包栏|全物品");
    private static final Pattern SETTING = Pattern.compile("循环|交替|日夜|昼夜|日月|时间(?:流动|流逝|流转|自动)|天气(?:变化|变换|切换(?!成|为|到)|轮换|自动)|变天|自然天气|死后|死亡|死了|挂了|不掉|保留背包|太阳(?:继续|停|移动|转|走)|时间锁|锁定时间|固定时间|固定天气|天气锁|冻结天气|天气冻结|锁定天气|天气固定");
    private static final Pattern ADVANCE = Pattern.compile("加(?!载|入|班|油|盟|工|速器|热)|增加|推进|往前|向前|往后(?!拖|延|推迟)|继续走|再走|多走|快进|跳过|前进|流逝|过去(?=N)|经过|走过|推移|往前拨|多走|推后");
    private static final Pattern POINT = Pattern.compile("用N|用第N|设|改|指定|调|拨|设置|切换|切|固定|换|跳到|填|变成|对准|定为|定在|设在|挪到|时间为|设定|重置|时间到|拉到");
    private static final Pattern WET = Pattern.compile("下雨|下上N(?:分钟|小时|秒)的雨|下个雨|下点雨|给点雨|求个雨|来点雨|(?:下|来|降|落|刮)(?:N(?:场|阵|秒|分钟|小时|天)|阵|一场)(?:的)?(?:小|大)?雨|来场雨|来一场雨|来N场雨|来雨|来个雨|雨天|大雨|小雨|降雨|雨水|有雨|开雨|开始下|淋雨|阴雨|雨下|雨吧|下场雨|下N场雨|下起雨");
    private static final Pattern DRY = Pattern.compile("晴|太阳出来|出太阳|雨(?:给我)?停|雨(?:给我)?关|雨(?:给我)?收|停下?雨|停掉雨|停一下雨|停止下雨|停了雨|别下雨|不要下雨|别再下|别下了|不下雨|雨过天|关掉雨|无雨|雨停了|结束这场雨|停掉这场雷雨|停掉这场雨|结束降雨|停降雨|关了雨|停止降雨|雨给停|收雨");
    private static final Pattern THUNDER = Pattern.compile("雷暴|雷雨|雷阵雨|打雷|电闪雷鸣|暴风雨|雷电天气|雷电交加|带雷的雨|带雷电的雨");
    private static final Pattern PROFILE = Pattern.compile("切|设置|调|切换|设为|设定|改|升|降|开|换|变|选|进入|回到|转|来|弄成|想要|让|给|请|麻烦|我要|帮|模式|难度");
    private static final Pattern CALENDAR = Pattern.compile("太阳刚?升起|太阳下山|午时|落日|黄昏|日落|日出|黎明|早晨|清晨|早上|上午|下午|午后|夜里|午夜|中午|正午|晚上|天亮|夜晚|白天|白日|日间|黑夜|天黑|半夜|深夜|夜间|傍晚|白昼|凌晨|子夜|太阳落山|太阳刚落山|太阳出来|破晓");
    private static final Pattern OBJECTIVE = Pattern.compile(
            "得|要|没|喜欢|怕|不想|我都|结束|好了|得|要求|缺|测试|修|我想|我准备|我打算|拍|看|刷|打|我来|想|试|我在|为了|有点|不够|不用|需要|太|没带|没有|不想|已经|不喜欢|不方便|讨厌|不太|老是|这么|刚才|白天太|晚上太|等着|适合|要去|好去|准备|测试");

    private static String focus(String s) {
        int cut=0;
        for (int i=s.indexOf(','); i>=0; i=s.indexOf(',',cut)) {
            String part=s.substring(cut,i);
            if (part.isEmpty() || part.contains("P") || part.contains("C") || !OBJECTIVE.matcher(part).find()
                    || has(part,"给我","切到","加上","切换","传送","召唤","设为","设置","切成","直接改","改成","请你")) break;
            cut=i+1;
        }
        if (cut<=0) return s;
        String remainder=s.substring(cut);
        // A trailing verb ("我要雨天，调一下") need not repeat its argument.
        if (!CALENDAR.matcher(remainder).find() && !WET.matcher(remainder).find() && !DRY.matcher(remainder).find()
                && !THUNDER.matcher(remainder).find() && !has(remainder,"生存","冒险","创造","旁观","观战","和平","普通","简单","困难","N刻","开启","关闭","启用","禁用","锁","打开","关掉","规则","重生","放晴","来雨")) return s;
        return remainder;
    }

    // A complaint about the old weather followed by a request to stop it
    // has a different polarity from a request to make it rain.
    private static final Pattern END_RAIN = Pattern.compile(
            "(?:下雨|雨下|在下|雷雨|雷暴|这场雨)[^,，。]{0,18}[,，。](?:快|赶快|快点|请|麻烦|帮我|给我|帮忙|赶紧|现在|直接){0,4}(?:停了|停掉|停下|停止|停一下|停|关掉|关了|收了|收掉|结束)(?:吧|啊|呀|哈|了|啦|哦|呗|。|!|！)*$");
    static boolean endRain(String s) { return END_RAIN.matcher(s).find(); }

    static LocalPlan resolve(DirectiveSlots f, String action) {
        if (f.u.position!=null || NOT_WORLD.matcher(f.raw).find()) return null;
        String s=focus(f.text);
        if (!CALENDAR.matcher(s).find() && CALENDAR.matcher(f.text).find() && has(s,"改一下","换一下","弄一下","调一下","切一下","设置一下")) s=f.text;
        if (s.isEmpty()) return null;
        boolean mode=has(action,"CREATIVE","ADVENTURE","SURVIVAL","SPECTATOR");
        boolean diff=has(action,"PEACEFUL","EASY","NORMAL","HARD");
        boolean rule=action.endsWith("_ON") || action.endsWith("_OFF");
        boolean weather=has(action,"RAIN","THUNDER","CLEAR");
        if (!rule && has(s,"规则","这个选项","这个功能","按键","自动","每次","禁止")) return null;
        if (!mode && f.named() || !mode && has(s,"我的角色","我的游戏模式","个人模式","玩家模式")) return null;
        if (has(s,"给I","刷M","发I","召唤","杀死","传送","药水","药效","复活点","经验值","清空","背包里","附魔","[","@")) return null;
        for (int i:f.indices) {
            if (i>=f.text.length()-s.length() && !f.before(i,"时","点","一","这","个","改","把","拨","下","的","拍","有","弄","设","先","试","来","帮","想")
                    && !f.at(i+1,"拨","调","走","动","停","对准","改","指向","会儿","表","设","转","换")) return null;
        }
        int duration=0,ticks=-1,previous=-1;
        for (Utterance.Amount n:f.numbers) {
            int i=n.index;
            if (i<f.text.length()-s.length() && f.at(i+1,"场","次","回","局","遍","条命")) continue;
            int d=f.seconds(n);
            if (d!=0) {
                if (d<0 || !weather) return null;
                // Adjacent minutes and seconds are one duration. Repeated
                // durations, alternatives, and timers are not interchangeable.
                if (duration!=0 && !(d<60 && f.at(i+1,"秒") &&
                        (previous+2==i && f.at(previous+1,"分N秒") || previous+3==i && f.at(previous+1,"分钟N秒")))) return null;
                duration+=d;
                if (duration>1000000) return null;
                previous=i;
            } else if (n.value==1 && (f.before(i,"这") && f.at(i+1,"刻") && rule || f.at(i+1,"场","次","个","阵","把","局","档","波","会","遍","点儿","段","轮","张","道","项","条规则","调","换","改","设"))) {
                if (f.at(i+1,"次再","场后","次后")) return null;
            } else if (action.equals("TIME_ADD") && ticks<0 && f.at(i+1,"天","整天","昼夜","日")) {
                if (n.value<1 || n.value>1000) return null;
                ticks=n.value*24000;
            } else if ((action.equals("TIME_SET") || action.equals("TIME_ADD")) && ticks<0 && (f.at(i+1,"刻","游戏刻","个游戏刻","个刻") || f.before(i,"设为","设成","调到","设置为","填","时间","时间为","设置成","拨到","改成","改为","加","加上","推进","快进","调成","用","用第","数值为","数值设为","数值是","值填","到","为"))) {
                ticks=n.value;
            } else return null;
        }
        if (mode || diff) {
            if (diff && (CHANGE.matcher(s).find() || s.contains("走起")))
                s=s.replaceAll("(简单|和平|困难|容易)(?:游戏)?模式","$1难度");
            if (!PROFILE.matcher(s).find() || has(s,"循环","时长","持续","天气","时间","转为白天","再给","全服","所有人","其他人","临时","过会","离开","退出","保持不变")) return null;
            if (mode && s.contains("难度") || diff && s.contains("模式")) return null;
            String[] names = mode ? new String[] {"SURVIVAL","CREATIVE","ADVENTURE","SPECTATOR"} : new String[]{"PEACEFUL","EASY","NORMAL","HARD"};
            if (!mode && s.contains("从")) s=s.replaceFirst("从(?:简单|容易|普通|和平|困难)(?:难度)?(?=改|切|调|换|设|变)","");
            if (mode) s=s.replaceFirst("去掉(?:创造|生存|冒险|旁观)(?:模式)?(?=换|切|改|调)","");
            boolean[] seen=mode ? new boolean[]{s.contains("生存"),s.contains("创造"),s.contains("冒险"),has(s,"旁观","观察者","观战","观众模式")}
                    : new boolean[]{has(s,"和平","最低","最简单","最容易"),has(s.replace("最简单",""),"简单","容易") && !s.contains("最容易"),
                            has(s,"普通","正常","标准"),has(s,"困难","最高","最难","最难的","升到顶","拉满")};
            String value=null;
            for (int i=0;i<names.length;i++) if (seen[i]) { if (value!=null) return null; value=names[i]; }
            if (!action.equals(value)) return null;
            if (diff && !has(s,"难度","改为","调成","改成","调到","设成","设为","改回","换到","换成","调回","改到","切换","开到","调为","来个","切","就用","设在","就按","选","要","换","定成","走起","这一档","开成")) return null;
            return LocalPlan.single((mode?"gamemode ":"difficulty ")+action.toLowerCase(Locale.ROOT)+(mode?" "+f.target:""));
        }
        if (rule) {
            if (CALENDAR.matcher(s).find() && has(s,"定在","调到","设在","调成","设到","改成","切到","跳到","变为")) return null;
            return setting(s,action);
        }
        if (SETTING.matcher(s).find() || has(s,"模式","难度","只给我","关闭时间","锁住","暂停","保持不变","停止时间","不用改","停住")) return null;
        if (weather) {
            if (has(s,"时间调","时间改","切到晚上","改成晚上","时间设","切到夜晚","切成白天","变成白天") && CALENDAR.matcher(s).find()) return null;
            boolean thunder=THUNDER.matcher(s).find(),dry=DRY.matcher(s).find(),wet=WET.matcher(s).find();
            if (endRain(f.raw.replace(" ",""))) { thunder=false; dry=true; }
            if (has(s,"不打雷的雨","没有雷的雨","没有雷电的雨","不带雷的雨")) thunder=false;
            if (has(s,"停掉这场雷雨","停止雷雨","结束雷雨","停止雷暴","停掉雷雨") && !has(s,"改成雷","变成雷","切到雷","要雷")) { thunder=false; dry=true; }
            if (thunder && dry || dry && has(s,"再下雨","改成下雨","转为雨","切成雨","调成雨") || has(s,"闪电劈","召雷","击中","下次","雷劈","引来闪电","落雷","改成雪")) return null;
            if (!action.equals(dry?"CLEAR":thunder?"THUNDER":wet?"RAIN":"")) return null;
            if (!CHANGE.matcher(s).find() && !has(s,"天气","雨","晴","打雷","雷暴")) return null;
            return LocalPlan.single("weather "+action.toLowerCase(Locale.ROOT)+(duration>0?" "+duration:""));
        }
        if (has(s,"天气","开雨","下雨","晴天","雷暴","游戏规则")) return null;
        if (ticks>=0) {
            boolean add=ADVANCE.matcher(s.replace("不是要往后加","")).find() || ExecutionScope.relativeClock(s);
            if (add && has(s,"加到","加至","前进到","推进到","快进到","增至","设到","加成","往回")) return null;
            if (!add && !POINT.matcher(s).find() || !action.equals(add?"TIME_ADD":"TIME_SET")) return null;
            if (!has(s,"时间","刻","钟","时刻","日程","N天","N整天","N日") || ticks>24000000 || add && ticks<=0 || s.contains("减")) return null;
            return LocalPlan.single("time "+(add?"add ":"set ")+ticks);
        }
        if (!CALENDAR.matcher(s).find() || !CHANGE.matcher(s).find() && !has(s,"时间","时段","天亮","天黑","应该","那档","那N档")) return null;
        if (has(s,"跳过夜","跳过黑夜","跳过晚","略过夜","夜晚跳过","黑夜跳过") && !has(s,"等到","凌晨","半夜","日出","日落","午夜","正午","黄昏")) {
            return action.equals("DAY") ? LocalPlan.single("time set day") : null;
        }
        if (has(s,"跳过白天","白天跳过") && !has(s,"日出","日落","午夜","正午","黄昏"))
            return action.equals("NIGHT") ? LocalPlan.single("time set night") : null;
        String hour=s.replaceFirst("(?:把|跳过)(?:黑夜|晚上|白天)(?:直接)?(?=到|跳到|调到|改成|切到)","").replace("午夜","子夜").replace("夜里十二点","子夜");
        boolean[] marks={has(hour,"日出","黎明","破晓","太阳升起","太阳刚升起","清晨"),has(hour,"落日","日落","黄昏","傍晚","太阳落山","太阳刚落山","太阳下山"),
                has(hour,"白天","白昼","白日","日间","天亮","早上","早晨","清早"),has(hour,"夜里","晚上","夜晚","黑夜","天黑","夜间"),
                has(hour,"中午","正午","午时","日中"),has(hour,"子夜","深夜","半夜")};
        String[] keys={"DAWN","DUSK","DAY","NIGHT","NOON","MIDNIGHT"};
        String value=null;
        for (int i=0;i<marks.length;i++) if (marks[i]) {
            if (value!=null) return null;
            value=keys[i];
        }
        if (!action.equals(value)) return null;
        return LocalPlan.single("time set "+(value.equals("DAWN")?"0":value.equals("DUSK")?"12000":value.toLowerCase(Locale.ROOT)));
    }

    private static LocalPlan setting(String s,String action) {
        boolean keep=has(s,"死亡","死了","死后","死前","挂了","不掉落","保留物品","掉东西","死时","死掉","保留背包","带着装备复活","复活的时候","复活后背包");
        boolean sun=has(s,"昼夜","日夜","日月","时间","天色","太阳","白天黑夜","天黑天亮");
        boolean sky=has(s,"天气","变天","晴雨","雨雪");
        if ((keep?1:0)+(sun?1:0)+(sky?1:0)!=1 || has(s,"模式","难度","时长","持续","重生点","复活点","保留经验","装备掉落率")) return null;
        Boolean on=RuleState.resolve(s,keep);
        if (on==null) return null;
        if (sky && has(s,"下雨,","下雷雨,","换成晴天","切到雨天","改成晴天","改成下雨")) return null;
        if (keep && has(s,"只保留","仅保留","部分","指定","背包中的","一部分")) return null;
        if (has(s,"白天固定","改成白天","时间设为","切到晚上","改成雨天","改成晴天","设置天气为","再锁","先锁","再解锁")) return null;
        String prefix=keep?"KEEP":sun?"SUN":"SKY";
        if (!action.equals(prefix+(on?"_ON":"_OFF"))) return null;
        return LocalPlan.single("gamerule "+(keep?"keepInventory":sun?"doDaylightCycle":"doWeatherCycle")+" "+on);
    }
}

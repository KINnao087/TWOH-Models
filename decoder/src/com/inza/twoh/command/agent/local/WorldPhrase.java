package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Normalize complete colloquial world instructions. Every word outside
 * the single value must be accounted for. Never shorten a mixed operation. */
final class WorldPhrase {
    private WorldPhrase() {}
    private static final String NUMBER=TimeExpressions.NUMBER;
    private static final String COMMON=", 。 ! 的 里 这个 这项 这张 这幅 这 地图 档 图 存档 关卡 世界 当前 现在 此时 目前 游戏 游戏里 游戏内 这儿 这里 咱们 我们 我的 本局 这局 这个档 服 本服 服务器 本世界 本局 当前世界 当前游戏 当前存档 " +
            "请 您 你 我 请你 给我 帮我 帮忙 辛苦你 劳驾 麻烦 麻烦你 拜托 请帮我 替我 马上 就 现在就 只需 只需要 赶紧 立刻 当场 直接 正式 立即 即刻 先 只 只要 就要 一下 一下子 一口气 一次 一次性 这次 这回 一把 了 啊 啦 吧 呗 哦 哈 谢谢 多谢 就行 就好 就够了 就可以 好 谢了 立刻生效 " +
            "把 让 给 将 就用 选 选择 选个 我想 我要 想要 需要 要 我要的 我需要 说的是 当作 用 是 为 就是 已经 一点 再 呢 还是 照 按";
    private static final String SET="改 改为 改成 改回 改下 改一下 改到 改过去 调 调整 调下 调一下 调到 调为 调成 调回 调至 调过去 切 切到 切成 切回 切换 切换成 切换为 切换到 切过去 " +
            "换 换回 换成 换为 换到 换过去 定位到 定位在 校准到 变 变成 变到 变为 变回 设 设为 设成 设置 设置成 设置为 设到 设置到 设在 设定 设为 设回 设过去 设定为 定 定为 定到 定在 归到 变更 变更为 恢复为 恢复成 来个 换个 就用 用这个 直接用 就选 选择 选中";
    private static final String TIME="时刻 时间 天色 时段 时钟 时间值 当前时间 世界时间 游戏时间 游戏里的时间 游戏内时间 当前时刻 昼夜时间 游戏刻 时间点 同一时刻 数值 精确 具体 具体是 那个 那一刻 那会儿 目标 目标时间 计时 指针 太阳 时辰 " +
            "往前 向前 一下 快速 朝前 过去 过掉 往后 向后 走 走完 跑完 度过 快进 多走 加到 走过 跳 跳过 跳过去 跨过 跳到 直接跳 掠过 推 推进 前进 前进到 快进到 推进到 前进至 快进至 推进至 推移 增加 加 加上 额外 额外加 往前加 加快 往前走 调快 让时间 向前走 再过 流逝 经过 过 推过去 再走 往前推 " +
            "拨 拨过去 拨到 拨成 拨为 拨回 拨至 校到 校正到 选在 设到 上调 从 现在起 起 到 在 一共 总共 第 那样 那个点 那时候 那个时候 那时 那会儿 的样子 就在 那个时刻 不用等到 不用等 这么久不用等了 直接跳过去 只动 不用重设 不是修改到固定时刻 不是设到 不是设为 不要重设 对齐 刻度 这个时刻";
    private static final String OPTIONS="选项 设置 这项设置 项 这一项 列表 列表里 选项里 选项 规则 游戏规则 默认为 这条 指定 当前 开关 开 关 打开 关闭 关掉 开启 启用 启动 禁用 停用 关上 打开状态 开启状态 关闭状态 状态 设为 设成 真 假 为真 为假";
    private static final PhraseCover CLOCK=new PhraseCover(COMMON,SET,TIME);
    private static final PhraseCover DIFFICULTY=new PhraseCover(COMMON,SET,"难度 难易度 难度值 一档 档 这档 那档 这一档 那一档 这一种 这种 上 一下 直接用 用 玩 试试 体验 想玩 玩玩 难度选项 关卡难度 游戏难度 世界难度 档位 开成 调成 把难度");
    private static final PhraseCover RULE=new PhraseCover(COMMON,SET,OPTIONS);
    private static final Pattern TICKS=Pattern.compile("("+NUMBER+")(?:个)?(游戏刻|刻|ticks?|游戏日|游戏天|完整游戏日|昼夜|整天|天)(?!气|空|亮|黑|色|的天气|雨|雷)",Pattern.CASE_INSENSITIVE);
    private static final Pattern HOURS=Pattern.compile("(?:凌晨|午夜|半夜|清晨|早上|上午|中午|正午|下午|傍晚|晚上|夜里)"+NUMBER+"点(?:(?:一刻|半|"+NUMBER+"分))?(?:整|钟)?|(?<![A-Za-z0-9_])[0-9]{1,2}:[0-9]{2}(?![0-9])");
    private static final Pattern MOMENT=Pattern.compile("白天|白昼|上午|正午|中午|夜晚|晚上|黑夜|午夜|半夜|子夜|日落|黄昏|日出|黎明");
    private static final Pattern FORWARD=Pattern.compile(
            "加(?!快)|(?:推进|前进|快进)(?![到至])|向前走|往前|向前|往后推|向后推|多走|再走|走过|走完|走掉|走#|流逝|跳过|推移|过掉|度过|再过|经过|过去#|跑完|跨过|增加|额外加|加上|之后的同一时刻");
    private static final Pattern POINT=Pattern.compile("调[到回至为成]|切[到回至为成]|改[到回至为成]|拨[到回至为成]|换[到回至为成]|变[到回至为成]|设|定在|定位[在到]|校准到|跳到|对准|用第|当前时间为|校到|校正到|时间选|(?:前进|快进|推进)[到至]");
    private static final Pattern SPECIFY=Pattern.compile("指定|设置|设|切|调|选|换|拨|改|弄成|我要|就用|变|快进到|跳到|跳过去|来个|定在|定为|想玩|我想要|想要|要把|就要");
    private static final Pattern LEVEL=Pattern.compile("和平|简单|容易|普通|正常|困难");
    private static final Pattern SETTING=Pattern.compile("死亡后?不掉落|死亡后?保留(?:物品栏?|背包)|死后保留(?:物品|背包)|昼夜(?:自动|自然)?(?:交替|更替|循环)|日夜(?:自动|自然)?(?:循环|交替|更替)|天气(?:自动切换|自然变化|自动变化|自然切换|循环)");
    private static final Pattern SWITCH=Pattern.compile("打开|开启|启动|启用|关闭|关掉|禁用|关上|停用|为真|为假|开(?!关)|(?<!开)关");
    private static final Pattern SAME=Pattern.compile("("+NUMBER+")(?:个)?(?:游戏日|天|整天|游戏天|昼夜|完整游戏日)(?:之后|以后|后)(?:的)?同一时刻");
    private static final Pattern PAUSE=Pattern.compile(
            "别等自动变天了|不再等自动变天了|不用等自动变天了|我在记游戏天数|我在看游戏天数|不是修改到固定时刻|不是设成固定时间|别重设时间|时间不用重设|不是设定时刻|不是指定时间点|不是修改时间点");
    private static String without(String s,Matcher m) {
        return s.substring(0,m.start())+","+s.substring(m.end());
    }
    // A negated *operation*, with no argument, can coexist with a
    // complete clock setting. Do not read "no advance" as an increment.
    private static final Pattern NO_ADVANCE=Pattern.compile(
            "(?:别|不要|不用|无需|不需要|不必|并非|不是)(?:再|去|给我)?(?:快进|推进|往后推|向前推|往前推|前进|跳过)(?:时间|了|啊|哈)?");
    private static final Pattern BARE_TICK=Pattern.compile("("+NUMBER+")(?:吧|就行)?$");
    static String alternative(String raw) {
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","");
        int sep=s.indexOf(',');
        if (sep<1 || sep!=s.lastIndexOf(',')) return null;
        String head=s.substring(0,sep),tail=s.substring(sep+1);
        String clause=NO_ADVANCE.matcher(head).matches() ? tail
                : NO_ADVANCE.matcher(tail).matches() ? head : null;
        if (clause==null || !has(clause,"时间","时钟","时刻","游戏刻")
                || !POINT.matcher(clause).find() || FORWARD.matcher(clause).find()) return null;
        Matcher bare=BARE_TICK.matcher(clause);
        if (bare.find()) clause=clause.substring(0,bare.end(1))+"刻"+clause.substring(bare.end(1));
        return clock(clause);
    }

    private static String clock(String input) {
        String s=PAUSE.matcher(input).replaceAll("");
        // "把 X 天加到时间里" is an increment. "把时间加到 X 刻"
        // remains ambiguous (set vs add) and must not share this rewrite.
        s=s.replaceFirst("^(?:按|照|按照|就按)(?:当前|现在|这个)?(?:游戏|地图|世界)(?:里|内|中)?(?:的)?(?:天数|天|游戏日|一天|昼夜|游戏刻|刻)(?:为单位|来算|计算|算|来计算|来计),?","");
        s=s.replaceFirst("^(?:还|我还|本来还|前面还)?(?:得|要|需要)等(?:上一会儿?|一会儿?|一阵子?|很久|好久|半天),(?=(?:帮我|替我|麻烦|请|直接|给我|就){0,2}(?:把时间|把世界时间|快进|跳过|给时间加|加快时间))","");
        Matcher hour=HOURS.matcher(s);
        if(hour.find()) {
            String literal=hour.group(),rest=without(s,hour);
            if(hour.find() || !CLOCK.covers(rest) || !SPECIFY.matcher(rest).find()
                    || has(rest,"增加","加上","减","每","到时","往后","往前","之前","之后","再过","流逝","加快","推进"))return null;
            String value=TimeExpressions.normalize(literal);
            if(value==null)return null;
            if(value.equals("正午") || value.equals("6000刻"))return "把游戏时间设为正午";
            if(value.equals("午夜") || value.equals("18000刻"))return "把游戏时间设为午夜";
            return value.matches("[0-9]{1,5}刻")?"把游戏时间设为"+value:null;
        }
        Matcher same=SAME.matcher(s);
        if(same.find()) {
            int n=Utterance.integer(same.group(1));
            String remainder=without(s,same);
            return !same.find() && n>0 && n<=1000 && CLOCK.covers(remainder) && SPECIFY.matcher(remainder).find()
                    ? "给世界时间加"+n*24000+"刻":null;
        }
        Matcher amount=TICKS.matcher(s);
        if(amount.find()) {
            String unit=amount.group(2),text=amount.group(1);
            int n=Utterance.integer(text);
            if(n<0)return null;
            boolean days=has(unit,"日","天","昼夜");
            String rest=without(s,amount),mask=s.substring(0,amount.start())+"#"+s.substring(amount.end());
            if(amount.find() || !CLOCK.covers(rest))return null;
            boolean advance=FORWARD.matcher(mask).find();
            boolean set=POINT.matcher(mask).find();
            if(days && (!advance || set && !has(mask,"跳过","过掉")))return null;
            if(advance && set || !advance && !set)return null;
            if(advance && (n==0 || days && n>1000 || !days && n>24000000))return null;
            if(!advance && n>24000000)return null;
            boolean preposed=advance && mask.matches("(?:给我|把|将|直接|帮我|请|麻烦|就|再|请你|现在){0,4}#(?:再)?加到(?:现在|当前|此刻|目前)?(?:游戏|世界|地图)?(?:里|内|的)?(?:时间|时钟|时刻)(?:上|里|中|内)?(?:吧|啊|啦|哦|哈|谢谢|就好|,|!){0,2}");
            if(preposed)return "给世界时间加"+n*(days?24000:1)+"刻";
            if(has(mask,"#后","#之后","#以后","#时","等到#","先等","再加到","到#再","从#","加到","不动","加快") && !has(mask,"不用等到#"))return null;
            return advance?"给世界时间加"+n*(days?24000:1)+"刻":"把世界时间设为"+n+"刻";
        }
        Matcher moment=MOMENT.matcher(s);
        if(!moment.find() || !has(s,"时间","游戏里","时刻","天色","当前世界","时钟"))return null;
        String term=moment.group(),rest=without(s,moment);
        if(moment.find() || !CLOCK.covers(rest) || !SPECIFY.matcher(rest).find()
                || has(rest,"之后","推进","增加","再过","流逝","跳过","额外加","切到白天","快进"))return null;
        if(term.equals("上午") || term.equals("白昼"))term="白天";
        return "把游戏时间设为"+term;
    }
    // Clock literals name an instant, not a relative tick count. An
    // absolute clock in any other clause also vetoes a relative guess.
    static boolean clockLiteral(String normalized) {
        return HOURS.matcher(normalized).find();
    }
    private static final Pattern LIMIT_REASON=Pattern.compile(
            "[,。!](?:因为|毕竟|这里|现在|这个世界|这张图|目前|一直|这个|这边|刚刚|外面|游戏|的){0,3}(?:天气|时间|昼夜|天色)(?:一直|已经|被|总是|老是)?(?:固定|锁住|没变|不变|没有变化|没变化|冻住|停着|被锁定|停止|没走|没动)(?:了|的时间|得)?(?:好久|很久|太久|太长时间|太长|太多天)(?:了|啦|啊)?[!。]*$");
    private static final Pattern RESUME_CYCLE=Pattern.compile(
            "(?:打开|启用|开启|恢复|启动|重新开|重新打开|让|把|将).{0,18}(?:自动变化|自然变化|自动切换|自然切换|循环|交替|变化|流动|流逝|更替)(?:打开|开启|恢复|启动|开|开起来|打开来|继续|启用|重新开)?(?:了|吧|起来|啊|啦)?$");
    static String withoutObservation(String request) {
        if(!has(request,"天气","昼夜","时间","天色"))return request;
        String n=Normalizer.normalize(request,Normalizer.Form.NFKC).trim();
        Matcher tail=LIMIT_REASON.matcher(n);
        if(!tail.find())return request;
        String action=n.substring(0,tail.start()).trim();
        if(has(action,"停","不","关","锁","禁","固定","别","让它","等","?","怎么","能不能","说","打算","记录","已经"))return request;
        if(!RESUME_CYCLE.matcher(action).find() || !has(action,"开启","开","恢复","启用","启动","继续"))return request;
        return action.replaceAll("(?:开|开启|打开)了$","开启");
    }
    static String canonical(String raw) {
        if(raw.length()>66)return null;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","").replace('。',',');
        if(s.matches(".*(?:已经|刚刚|刚才).*(?:调|开|关|换|设|改|切|加|拨).{0,10}了.*") || s.matches(".*(?:开|关|切|换|改|设|拨)了[哦啊啦吧。!]*$"))return null;
        if(has(s,"?","@","!再","!!","之前","先等","再来","等我","还是要","还是不","你会","这里的时间只","刚才是","故意","以后再","不需要","怎么样","如果","要是","的话","不许","上一次","关掉以后","几秒后","%"))return null;
        if(s.contains("难度")) {
            Matcher m=LEVEL.matcher(s);
            if(!m.find() || !SPECIFY.matcher(s).find())return null;
            String value=m.group(),rest=without(s,m);
            if(m.find() || !DIFFICULTY.covers(rest))return null;
            return "把游戏难度改成"+value;
        }
        Matcher m=SETTING.matcher(s);
        if(m.find()) {
            String rule=m.group(),rest=without(s,m);
            Matcher on=SWITCH.matcher(rest);
            if(m.find() || !RULE.covers(rest) || !on.find())return null;
            boolean value=has(on.group(),"开","启","启动","真");
            if(on.find())return null;
            return (value?"开启":"关闭")+(rule.startsWith("天气")?"天气循环":rule.startsWith("死")?"死亡不掉落":"昼夜循环");
        }
        if(has(s,"时间","刻","跳过","游戏日","游戏里","时刻","点半","时钟","tick","推进"))return clock(s);
        return null;
    }
}

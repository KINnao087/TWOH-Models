package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * A full, typed form can license an unseen word boundary in an otherwise known
 * request. No open-ended suffixes: every quantity, name, item and position is
 * retained and still has to pass the existing scope and command decoder.
 */
final class SpokenOrder {
    private static final Pattern LEAD = Pattern.compile(
            "^(?:(?:当场执行|立刻执行|立即生效|直接执行|现在就|就现在|劳驾|请你|请|给我|替我|帮忙|麻烦你|麻烦|拜托|马上|立即|现在|立刻|直接|赶紧|快点|快|我希望你|我想让你|我需要你|我要求你|能帮我|帮我),?){1,5}");
    private static final Pattern END = Pattern.compile(
            "(?:,?(?:谢谢你|谢了|谢谢|多谢|谢啦|好不好|可以吗|行吗|就行|就好|吧|呗|啊|啦|嘛|呀|哈)){1,4}$");
    private static final String SWITCH = "(?:开|开个|切|切到|切回|改为|改成|调到|调成|调为|设置为|设为|设成|换到|切成|换成|换回|切换到|切换为|切换成|恢复成|恢复到|变成|转为|改回|调回|恢复|切换)";
    private static final String MODE = "(?:创造|生存|冒险|旁观者?|观察者)(?:模式)?";
    private static final Pattern GAME_MODE = Pattern.compile(
            "(?:(?:把|给|帮|替|将|让|为)?(?:玩家P|P|我自己|我|自己)?(?:的)?(?:游戏模式|模式)?" + SWITCH + MODE
            + "|(?:(?:我|玩家P|P)(?:这边|那边)(?:切个|切|换成|换到)|给(?:我|玩家P|P)来个|模式换|切一下我的模式,)" + MODE
            + "|模式换" + MODE + ",给我换"
            + "|(?:玩家P|P)(?:要玩|想玩|想开)" + MODE + ",(?:给[他她]切|给[他她]换|帮[他她]切)"
            + "|(?:现在)?我玩" + MODE + ",(?:切一下|帮我切一下|给我换)"
            + "|(?:我|把我|P|玩家P|给我)?(?:切|切到|改|改成|改回|换|切换|转成|换到|换成|进)" + MODE + ",(?:现在改|给我换|帮我切下|切我一下|就我|立刻换|帮我切一下|现在就换)"
            + "|(?:把|给我把|给我|给自己把|帮我把|把我的|我的)?" + MODE + "(?:开起来|打开|开上|开启))");
    private static final Pattern RULE = Pattern.compile(
            "(?:在|到|去)?(?:(?:这个|本|当前|这)?(?:世界|游戏|全服|服务器)(?:设置|规则)?(?:里|中|这边)?)?"
            + "(?:请|把|将|让|给我)?"
            + "(?:本世界的|世界的|游戏的|游戏规则)?(?:日夜|昼夜|天气)(?:更替|变化|轮换|轮回|交替|循环|切换)"
            + "(?:这条游戏规则|这个规则|的状态)?(?:设为|设成|设置成|设置为|改成|改为)?(?:开启|关闭|打开|启用|禁用|关掉|开|关|恢复|暂停)(?:状态)?");
    private static final Pattern RULE_FIRST = Pattern.compile(
            "(?:在)?(?:(?:游戏|世界)(?:规则|设置)(?:里|中|这边)?)?(?:打开|开启|关掉|关闭|暂停|启用|禁用|恢复|勾选|停用|继续)"
            + "(?:世界的|游戏的)?(?:昼夜|日夜|天气)(?:自动)?(?:更替|变化|轮换|轮回|交替|循环|切换)(?:的状态)?");
    private static final Pattern CLOCK = Pattern.compile(
            "(?:把|让|将)?(?:(?:这|这个|本|当前)?(?:游戏|世界|服务器|服)(?:里|中|的)?(?:时间|时钟)?|时间|时钟|天色)?"
            + "(?:马上|直接|立刻|现在就|现在|就)?(?:跳到|到|进入|迎来|变成|变为|切到|改到|改成|设置为|换成|调成|调到|换到|调整为|调为|改为|设为)"
            + "(?:日出|黎明|拂晓|天亮|白天|白昼|中午|正午|黄昏|日落|夕阳|傍晚|晚上|黑夜|夜晚|夜里|午夜|深夜|半夜)(?:那刻|时刻|时间)?");
    private static final Pattern WEATHER = Pattern.compile(
            "(?:让|把|来|改|换|调|开|变|整|搞|安排|设置|切换|切|给我来)(?:个|场|一下|成|为|到)?"
            + "(?:晴空万里|晴朗|晴天|雷雨天?|雷暴|雷阵雨|大雨|下雨|雨天)");
    private static final Pattern ADVANCE = Pattern.compile(
            "(?:就)?(?:在|把|给)?(?:现有的|现在的|当前的|已有的)?(?:游戏|世界)?(?:时钟|时间)(?:上|往前|向前)?(?:增加|加上|加|推进|快进)N(?:游戏)?刻");
    private static final Pattern ITEM = Pattern.compile(
            "(?:(?:发我|给我|给|给我发|奖励我|来|给我来|给我拿|我想要|想要|我要|拿|供料|送我|给自己|提供)?N(?:个|块|粒|把|枚|颗|根|组|只|张|支|份|件|盏|本|桶|条|瓶)?I"
            + "(?:给我|拿来用|备用|救急|当奖励|试种|解解馋|用来照明|装战利品|带着|防身|认路|搭桥|盖房子|收树叶|补充库存|作材料|当材料|充饥|垫肚子|盖屋用|喂牛|喂羊|喂马|喂猪|铺路|当口粮)?"
            + "|I(?:给我|给|来|拿)N(?:个|块|粒|把|根|组|颗)(?:试种|防身|备用)?)");
    private static final Pattern SUMMON = Pattern.compile(
            "(?:(?:在)?(?:码头|地铁站|站台|展厅|基地|车站|营地|家门口|大厅|院子|门口)?(?:的|这边)?(?:坐标)?C,?(?:在这|在这里)?"
            + "(?:生成|召唤|放|刷)(?:U|N)?(?:个|只|条|辆|头|匹|艘|名)?(?:I|M)"
            + "|(?:在)?(?:码头|地铁站|站台|展厅|基地|车站|营地|家门口|大厅|院子|门口)(?:这边)?(?:生成|召唤|刷)(?:U|N)?(?:个|只|条|辆|头|匹|艘|名)?(?:I|M),(?:具体)?(?:位置|坐标)C)");
    private static final Pattern CURE = Pattern.compile(
            "(?:我想|我要|请|给我)?(?:只)?(?:解除|清除|去掉|移除|取消)(?:我|我的|我身上的)?S(?:这个)?(?:效果|状态|状态效果)?(?:,其他药效保留|,别的效果不动)?");

    // A high-confidence intent may cover a new word order, never an
    // unrecognised modifier. Consume the entire typed utterance. No targets
    // other than self, destructive actions or implicit second operations.
    private static final String FILLER =
            "帮我|替我|给我|我的|现在|当前|马上|这会儿|立刻|直接|一下|麻烦|请|我|把|给|将|的|吧|呗|啊|呀|成|为|到|至|在|个|下";
    private static final String CHANGE =
            "调整|切换|更改|设置|设定|调|改|换|设|切|转|选|开|来|弄|整|用";
    private static Pattern words(String tokens) {
        return Pattern.compile("(?:" + tokens + "|" + FILLER + ")");
    }
    private static final Pattern WORLD = words(CHANGE + "|世界|游戏|服务器|本服|这张地图|难度|模式|简单|普通|正常|困难|和平|创造|旁观者?|生存|冒险|档位|档|那栏|那一栏|那一档");
    private static final Pattern TIME = words(CHANGE + "|游戏|世界|时间|时刻|钟表|钟|快进|推进|跳过|推|拨|跳|加|刻|N|白天|黑夜|白昼|夜晚|晚上|早上|夜里|午夜|正午|中午|半夜|日出|破晓|清晨|黎明|黄昏|傍晚|日落");
    private static final Pattern STACK = words("背包里|背包|包里|放进|放入|塞进|往|放|塞|加上|添加|补充|加|补|发|送|来|拿|提供|安排|奖励|想要|需要|要|N|I|组|份|把|颗|块|根|瓶|件|支|张|枚|本|桶|条|只");
    private static final Pattern EXPERIENCE = words(CHANGE + "|经验值|经验等级|经验|等级|本级|加上|增加|升至|升到|调至|提升到|提高到|加|点|级|N");
    private static final Pattern RECOVERY = words("拉满|回满|补满|填满|恢复|回|补|满|清空|清除|移除|清掉|解除|所有|全部|身上|身上的|状态|效果|药水|生命值|血量|血|饱食度|饥饿值|饥饿条|吃饱|治疗|治好|急救");
    private static final Pattern ORDER = Pattern.compile("给|把|请|想要|需要|调整|切换|改|设|调|转|补|拿|发|切|加|恢复|清|移除|解除|换|帮|放|塞|来|送|弄|选|跳|快进|拨");

    static boolean direct(Utterance u, String action) {
        if (u.player != null || u.position != null || u.text.length() > 28 || u.heldItem != null
                || !ORDER.matcher(u.text).find() || u.text.contains("了") || u.text.contains("给我的")) return false;
        Pattern vocabulary;
        switch (action) {
            case "GIVE":
                if (u.subject == null || u.amounts.size() != 1 || u.text.contains("背包里的")) return false;
                vocabulary = STACK; break;
            case "XP_ADD": case "XP_SET":
                if (u.amounts.size() != 1 || !u.text.contains("经验")) return false;
                vocabulary = EXPERIENCE; break;
            case "DAY": case "NIGHT": case "NOON": case "MIDNIGHT": case "DAWN": case "DUSK":
            case "TIME_SET": case "TIME_ADD":
                vocabulary = TIME; break;
            case "CREATIVE": case "SURVIVAL": case "SPECTATOR": case "ADVENTURE":
            case "PEACEFUL": case "NORMAL": case "HARD": case "EASY":
                vocabulary = WORLD; break;
            case "CLEAR_EFFECTS": case "HEAL": case "FEED":
                vocabulary = RECOVERY; break;
            default: return false;
        }
        return vocabulary.matcher(u.text).replaceAll("").isEmpty();
    }

    // Secondary path for an unfamiliar ordering of otherwise well-bound
    // arguments. It may only affect the issuer or a single world option.
    private static final Pattern FIRST_ACTION = Pattern.compile(
            "^(?:帮我|给我|替我|为我|把|将|我的|我想|我需要|我要|我只想|我身上|我手上|在游戏里|游戏里"
            + "|请|马上|直接|立刻|现在就|调整|设置|切换|切到|换成|改成|打开|开启|增加|补充|移除|清掉|清除|发我|来个|恢复|开个)");
    private static final Pattern UNRESOLVED = Pattern.compile(
            "停|暂停|终止|中止|取消|撤|作废|不要|不准|禁止|阻止|拒绝|不再|打住|先别|不执行|别再|别管|等|再说|缓缓|"
            + "最多|最少|至少|至多|大约|大概|左右|小于|多于|少于|超过|以上|以下|以内|以外|不得|不限|上限|下限|"
            + "让(?!我)|房主|服主|管理员|主人|对方|队长|盟友|敌人|全服|角色|指定|别人|对面|一旦|要是|才|时候|变暗|前先|"
            + "[,。;:?!()<>]|可能|好像|想想|还在|刚刚|已经|还是|刚才|当时|想问|吗|么|呢|何|想知道|可以不|"
            + "别(?!的)|不要|不用|算了|不行|作废|取消|后悔|算啦|不对|先不|暂时|等到|下次|一会|条件|还没|没让|"
            + "如果|否则|一旦|等我|等下|后再|之前|期间|每次|多个|批量|一起|另外|随便|随机|和(?!平)|或者|的话|"
            + "还要|还想|顺便|转给|换成N|补到|凑到|只剩|差N|还缺|丢了|给过|做过|过了|曾经|刚|赚|已有|本来|"
            + "那个|这些|指令|命令|台词|原话|举例|只是|聊天|发送|转述|告示|讲|读|算不算|他说|我的话|例子|模型|"
            + "商店|购买|价格|交易|合成|制作|打造|带有|自定义|无敌|命名|叠加|概率|自动执行|另一个|除外|以外|除非|"
            + "所有人|全体|其他|队友|朋友|玩家|他|她|你们|我们|别人|附近|目标|执行完|在吗|做法|意思|安排完");

    static boolean consensus(Utterance u, String action, IntentModel fast) {
        if (u.player != null || u.position != null || u.heldItem != null
                || u.text.length() > 24 || !FIRST_ACTION.matcher(u.text).find() || !ORDER.matcher(u.text).find()
                || UNRESOLVED.matcher(u.text).find() || u.subjects.size() > 1) return false;
        switch (action) {
            case "GIVE": case "EFFECT": case "CURE": case "ENCHANT":
                if (u.subject == null) return false;
                break;
            case "XP_ADD": case "XP_SET": case "TIME_ADD": case "TIME_SET":
                if (u.subject != null || u.amounts.size() != 1) return false;
                break;
            case "SUN": case "RAIN": case "THUNDER":
            case "DAY": case "NIGHT": case "NOON": case "MIDNIGHT": case "DAWN": case "DUSK":
            case "CREATIVE": case "SURVIVAL": case "SPECTATOR": case "ADVENTURE":
            case "PEACEFUL": case "NORMAL": case "HARD": case "EASY":
            case "HEAL": case "FEED": case "CLEAR_EFFECTS":
                if (u.subject != null || !u.amounts.isEmpty()) return false;
                break;
            case "SUN_ON": case "SUN_OFF": case "SKY_ON": case "SKY_OFF":
            case "KEEP_ON": case "KEEP_OFF":
                if (SettingSwitch.decode(u, action) == null) return false;
                break;
            default: return false;
        }
        // Require independent agreement; the decoder will additionally check
        // semantics, quantities, type, direction, limits and clause boundaries.
        float[] scores = fast.scores(u);
        int best = 0;
        for (int i = 1; i < fast.actions.length; i++) if (scores[i] > scores[best]) best = i;
        return action.equals(fast.actions[best]);
    }

    static boolean permits(Utterance u, String action) {
        String in = u.text;
        if (in.length() > 40 || in.indexOf('?') >= 0) return false;
        if (in.startsWith("能帮我") && in.endsWith("吗")) in = in.substring(0, in.length()-1);
        String clause = END.matcher(LEAD.matcher(in).replaceFirst("")).replaceFirst("");
        switch (action) {
            case "SURVIVAL": case "CREATIVE": case "ADVENTURE": case "SPECTATOR":
                return GAME_MODE.matcher(clause).matches();
            case "SUN_ON": case "SUN_OFF": case "SKY_ON": case "SKY_OFF":
                return RULE.matcher(clause).matches() || RULE_FIRST.matcher(clause).matches();
            case "DAY": case "DAWN": case "NOON": case "DUSK": case "NIGHT": case "MIDNIGHT":
                return CLOCK.matcher(clause).matches();
            case "TIME_ADD": return ADVANCE.matcher(clause).matches();
            case "SUN": case "THUNDER": case "RAIN": return WEATHER.matcher(clause).matches();
            case "GIVE": return u.player == null && ITEM.matcher(clause).matches()
                    && (in.startsWith("给我") || in.startsWith("帮我") || in.startsWith("拿") || in.startsWith("请")
                    || Targeting.has(clause, "给", "要", "发", "来", "供料", "拿", "送"));
            case "SUMMON": return u.position != null && SUMMON.matcher(clause).matches();
            case "CURE": return CURE.matcher(clause).matches();
            default: return false;
        }
    }

    private SpokenOrder() {}
}

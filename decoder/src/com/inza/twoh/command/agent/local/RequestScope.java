package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * EN: A comma often separates parameters, not instructions. Validate the scope of the winning
 * program rather than executing the easiest clause of a request.
 * 中文：逗号既可分隔参数，也能分隔多条需求。若有其他动作或指代不明，交还完整请求。
 */
final class RequestScope {
    private static final Pattern CLOCK = Pattern.compile("白天|白昼|早上|早晨|日间|黑夜|晚上|黑天|夜晚|夜间|入夜|深夜|午夜|半夜|天黑|天亮|日出|日落|正午|黄昏|中午|黎明|清晨|破晓|昼夜|日夜|时间(?:[设调改]|切换|加|快进)|N刻");
    private static final Pattern WEATHER = Pattern.compile("天气|晴|雨|雷暴|雷阵");
    private static final Pattern OTHER = Pattern.compile("挖|方块填|铺满|建[个座]|新建|墙壁|刷怪笼|传送门|坐骑|定制|组成|轮廓|复制|替换|换掉|替换成|对换|回收|制作|做一个|配方|合成|菜单|按钮|标志|告示|文本|意思|强度|带上|自动执行|保护我|屏蔽|变为方块|成一圈");
    private static final Pattern INJURY = Pattern.compile("杀|消灭|处决|处死|弄死|干掉|秒掉|除掉|解决掉|原地死亡|让.+死掉");
    private static final Pattern MOVE = Pattern.compile("瞬移|传送|移动|位移|传到|拉到|拉过去|拉我|传我|传去|传至|传过来|我传|P传|传一下|送到坐标|带我去|送我去|送我回|带我到|拉过来|把我带|带我回");
    // Partial units and transfers cannot be represented by our integer grant/set commands.
    private static final Pattern PARTIAL = Pattern.compile("N(?:[个级组页点把格米份件道只条张根瓶颗块发])?半(?!径)|半[个级组页点把格米份件道只条张根瓶颗块发]|分之|N成|N倍|成半");
    private static final Pattern TRANSFER = Pattern.compile(
            "转给|转移|过给|转到|转交|转让|交易|卖给|兑换|均分|平分|借给|拿走|取出|取走|抽出|换成N|从.+?扣"
            + "|转N|用我|用P|现有的|原有的|凑齐|补(?:齐|充)?到|加够|还差|还缺|存放|储物|箱里|箱内|仓库|背包里的|包里的"
            + "|攒(?:下|着|出|起|的)|存(?:下|着|起|的)|挣(?:下|到|的)|赚(?:下|到|的)|手头的|积累|积攒|捐出|送出|让出|分出|均摊|交给|平摊|归还|作为报酬|抵押"
            + "|把(?:我|P)的(?:N|I)|(?:我的|P的|背包|包里|原来|现有|手里|身上).+?分给");
    private static final Pattern UNBOUND_RECEIVER = Pattern.compile(
            "怪物|生物|(?<!传送)目标(?!是C)|敌人|野怪|盯着|指向|瞄着|准星|我看的|路人|队伍|那边的|这边的|每人|全场|队里|公会|附近|周围|擂主|主人|的人|队长|同伴"
            + "|给(?!(?:我|本人|自己|咱(?!们)|N|I|S|H|[个根枚把颗组件瓶点支条张块本套份]|足))[^,NISH]{1,4}(?:发|送|补|加|来|添)?N");
    private static final Pattern WRONG_PERSON = Pattern.compile(
            "找P|带去P|送去P|从P|从玩家P|跟P|像P|比P|比玩家P|P比|P想|P要|P让|P给我|P叫我|P的目标"
            + "|我(?:自己)?的(?:经验|等级|背包|物品栏|血|状态|游戏模式)|(?:给|让|把|传|送|发)我(?:自己|N|I|S|去|传|换|切|变|开|加|拿|补|发|$)"
            + "|我(?:自己)?(?:想要|要拿|要用|拿去|带去)|自己(?:给|改|换|发|传)|亲自|也在|那边|要过来|P.+?给我$|P.+?给我[,吧]"
            + "|^P帮我|^玩家P帮我|^我给P.+了$|让(?:玩家)?P(?:再|先|来)?[给发送]|让我[发送]|我自己[发送]|自己手[里上]|P的好朋友");
    private static final Pattern ADDRESSED = Pattern.compile(
            "^(?:(?:帮我|请你|请|赶紧|立刻|快点|快|现在|麻烦|能帮我|立即|给|直接|替我|我想让你|我希望你|帮忙),?)*(?:玩家)?P"
            + "|(?:[给把将让替为帮]|治疗|赋予|传送|拉|移除|去掉|清除|解除|清空|清掉|恢复|修改|奖励|喂饱|打在|发放到)(?:我(?:的)?(?:队友|好友|朋友)?|队友|朋友)?(?:玩家)?P"
            + "|游戏名是P|目标玩家P|(?:给予|给搭档|往|向|对|解掉|送到|送给|清空|清掉|补给)(?:玩家)?P|到P(?:物品|背包|包里)|角色名P|玩家名P|目标是P|给P|指定P|收件人P");
    private static final Pattern LANDMARK = Pattern.compile("看向|我看|看的|瞄准|望向|标记|(?<!玩)家|据点|领地|基地|出生|床|旁边的|脚下的|所指|身后的|上方的");
    private static final Pattern UNBOUND_PERSON = Pattern.compile(
            "队长|队员|阵营|同队|全队|在场|在场的|在线的|旁边的?人|周围的?人|边上的?人|附近的?人|最近的?人|跟着我的|旁边的?玩家|附近的?玩家"
            + "|各位|人们|对方|那位|各自|N个人|N群人|N名玩家|N个玩家|这群人|全员|其他人|另外N人|[他她]俩"
            + "|[旁身周]边的?那人|[旁身]边的人|P(?:[身旁]边|附近|周围|后面|前面|所在)?的?(?:队伍|邻居|亲友|小号|队友|搭档|同伴|跟班|好友|朋友)|P(?:亲自|自己|来帮)|让(?:玩家)?P给自己");
    private static final Pattern SPECIAL_CONDITION = Pattern.compile(
            "隔N|仅当|限[晴雨雪夜]|限白天|[局赛]开始|开始时|结束时|有.+?就(?:刷|召|发|改|切)|先问|要确认|先确认|[喊念]了|跟着.{0,4}念|复诵|我收回|不再需要"
            + "|我还在|我用.{2,7}打过|终于|真(?:方便|难|强|棒|美|帅)|好(?:难受|难用|强|好玩)|这会儿是|原本是|之前是|我以为|自动(?:换甲|开N|发|给|施加|触发|建|刷|传)"
            + "|搁置|延迟|降临时|落地时|结束后|开始后|之前先|N(?:分钟|小时|秒钟?|天|刻)后|到点|点火瞬间|倒计时|计时器|指示灯|[迟晚]些|看完|先让我.+[捡看]"
            + "|[那这]名玩家|选中|我选的|我指的|世界边界|整理背包|存档[,吧了]?$|把进度|发(?:个|条)?标题|搭[个座]|小号|我做过|我想着|好玩|日志|么$|啥");
    private static final Pattern UNKNOWN_SUBJECT = Pattern.compile(
            "(?:给|帮|让|把|将)(?:[小老阿][\\u4e00-\\u9fff]{1,2}|(?!我|主手|本人|自己)[\\u4e00-\\u9fff]{1,5}(?:长|主|友|手|员|哥|姐|姐夫))(?=传|移|的|满|获|喝|改|设|切|换|发|加|上|刷|来|一|N|S|I)");
    private static final Pattern DEFERRED = Pattern.compile(
            "一会儿|[呆待]会|稍后|回头再|过一阵|(?:晚|迟|慢)点|过阵|等到|下局|下回|改天|后天|明天|明早|下次|之后|到家|进门|死亡时|上线时|靠近时|打我时|按下|触发|执行时"
            + "|算了|作罢|撤了|缓缓|先缓|先停|先跳过|算啦|再说|(?<!马)上把|上局|玩玩而已|只要.+就|只允许|若.+就|要看|或换|或是"
            + "|近时|时请|死后请|了就|,取消|取消掉$|取消$|[他她]希望|[他她]让|[他她]想|队长想|执行前"
            + "|下(?:一|个|N)(?:局|轮|天|回合)|才(?:要|能|让|给|改|开)|等(?!级|价|于)|间隔|过后|回头有空|有空再|只挑|只选|才行|得[能在有等]|淋得|取消对|(?<![替帮给])我取消");
    private static final Pattern DISCUSSION = Pattern.compile(
            "复读|造句|朗读|转述|复盘|评价|分析|疑问|喊我|可行|咋|靠谱吗|帮我看|看下|看一看|你觉得|太酷|太爽|值得|听听|输出|这句话|副作用"
            + "|更爱|很强|很弱|更喜欢|更好|^我被|^P被|我差点|我已经|真漂亮|可惜|有趣|例子|示例|比如|例如|举个|样子|挺帅|厉害|听起来|说起来");
    private static final Pattern DISJOINT_TASK = Pattern.compile(
            "修好|修个|修座|修一|建个|建座|建造|自动换|打个地基|打地基|回家|开个店|开个商店|放灯|通知|修复|谜|打扫|隐形斗篷|换甲|解题|保护玩家"
            + "|刷怪|生成率|传去下界|回主世界|传去末地|昼夜交替速度|游戏速度");
    private static final Pattern GAME_MODE = Pattern.compile("创造|生存|冒险|旁观|观察者|游戏模式");
    private static final Pattern REFERENCE = Pattern.compile("[他她它]们?");
    private static final Pattern AGAIN = Pattern.compile("再(?!来N|加N|涨N|走N|给我N|补N|多N|多给|发N|要N)");
    private static final Pattern DUPLICATED = Pattern.compile("(满血|饥饿值|所有状态|所有效果|创造|生存|冒险|旁观|白天|黑夜|夜晚|正午|午夜|晴天|下雨|雷暴|经验值|重生点).*?,.*?\\1");
    private static final Pattern QUESTION = Pattern.compile("^(?:(?:现在|那|你|请你|请|能不能|可不可以),?)*(?:能|可以|方便|帮|请|麻烦)|帮我.*吗$");
    private static final Pattern INDIRECT = Pattern.compile(
            "打字|打错|口头|答应|台词|原话|复述|一句|这句|语句|记住|小心|梦到|梦见|我会|我能|我可以|我(还)?在(?:学|尝试|试着|考虑|研究)"
            + "|我准备|我只会|手动|听见|收到|有人|别人|朋友让|比喻|错了|随便问|提醒|任务|举例|参考|研究|无感|抱怨|有啥|很酷|怀疑|流行|预览"
            + "|我正在|我刚|你刚|以为|认为|主意|经常|早就|关于|付出|代价|看起来|问题|会.{0,8}吗|安全吗|取消暂停|暂停时间加"
            + "|模仿|语气|朗读|读一下|笔记|先存一下|是这关的|才可以|才(?:把|改|调|打|下|换|召|切|做)|停止处理|随机找|示范|给管理员|适合|还挺|真舒服|真狠|艾特|严禁|禁止|严令|不准|莫非|切勿|免了|[打做]个比方|比方说|好比|设想|假使|姑且|倘若|譬如|作为例|随口|随便说|我说的是|像是|请勿|万万"
            + "|住手|打住|收回|撤销|反例|看法|这么用|先存着|先存下|取消吧|撤消|后悔|放放|缓一缓|做反了|说反了|还在想|再考虑|先不做|先停|先放着|搁着|暂停一下|过会儿|叙述|简述|阐述|用处|用途|作用是什么"
            + "|就消失|消失了|又消失|就没了|过期了|挑[个個]|找[个個]好|安全点|好地方|合适的|合适位置|找[个個]地方"
            + "|看见|了解|学一下|靠近就|盖房|解说|讲讲|想问|问问|有机会|碰到就|打听|值不值|能否|还是说|原来如此|一直|连续(?:将|把|给)"
            + "|后重置|先等|等我|等天|到时|过会|等下|等会|先确认|考虑|先看|[亮黑暗雨晴]后|下雨时|其他世界|另一个|另外|[^并]且(?!在N格)|次再"
            + "|作废|忘了|那会|多久|多长|多快|多高|叫啥|要多久|选个合适|自己选|自己打|想学|语法|得输|问的是|取消这|[调加改换]N[调加改换]"
            + "|自动给|就停|就关|就开|就给|就杀|就传|就放|就执行|(?<!在)就让|(?<!在)就变|我得确认|有点|太快|太慢|不确定");
    private static final Pattern DAY_PART = Pattern.compile("白天|白昼|正午|天亮|日出|中午");
    private static final Pattern NIGHT_PART = Pattern.compile("天黑|晚上|夜晚|黄昏|午夜|黑夜|半夜|日落");
    // Reject assertions, quoted intentions, completed actions and transfers of existing items.
    // A recognizable command noun in a conversation is not by itself permission to act.
    private static final Pattern STATEMENT = Pattern.compile(
            "还是|似乎|觉得|好大|真大|真亮|很亮|很暗|真是|真好|太亮|太暗|想想|想象|我就走|我正要|等一下|我先去|我自己会|原本|本来|[开关]过"
            + "|(?:我|P|大家|现在|目前|今天|时间|天气|服务器|模式|难度)(?:的|现在|已经)?(?:是|在)(?:白天|黑夜|夜晚|半夜|午夜|正午|晴天|雨天|创造|生存|旁观|冒险|和平|简单|普通|困难)"
            + "|(?<![让使给])我(?:的状态带|有|拥有|身上有|获得|拿到|拿着|现在满|满血|还有)|想花N|P(?:想要|刚给)|把我的I|把I送给"
            + "|太(?:容易|简单|难|麻烦|危险|厉害|强|弱|烦|可怕|吓人)|真(?:难|烦|吓人|可惜|没劲)|好(?:简单|难|烦|吓人)|也太|感觉|居然|原来有"
            + "|刚(?:转|切|开始|变|下|刷|发|给)|(?:转晴|刷出来|变亮|降临|下雨|雷雨|天晴|满血|N级|那里)了$|^(?:刚|之前|过去|最近有人|曾经|本来|早就|当时)");
    private static final Pattern MODIFIED_MOB = Pattern.compile("(?:只|头|条|匹|辆|个)[\\u4e00-\\u9fff]{1,6}[MI]");

    private RequestScope() {}

    static boolean matches(String s, String action, Utterance u) {
        if (!ClauseBoundary.accountsFor(s, action)) return false;
        if (DEFERRED.matcher(s).find() || DISCUSSION.matcher(s).find() || DISJOINT_TASK.matcher(s).find()
                || SPECIAL_CONDITION.matcher(s).find()) return false;
        if (personal(action)) {
            if (u.player == null && (UNBOUND_RECEIVER.matcher(s).find() || UNKNOWN_SUBJECT.matcher(s).find()
                    || s.contains("玩家") && !has(s, "我这个玩家", "玩家本人", "我的玩家"))) return false;
            if (u.player != null && (!ADDRESSED.matcher(s).find() || WRONG_PERSON.matcher(s).find())) return false;
        }
        if (UNBOUND_PERSON.matcher(s).find() && !action.startsWith("KEEP_")) return false;
        if (s.contains("死后") && !action.equals("SPAWNPOINT") && !action.startsWith("KEEP_")) return false;
        if (has(s, "将来", "今天我又", "我自己正在", "我正准备", "他要", "她要", "我跳起来", "顺带", "完事后",
                "头顶N格", "脚下N格", "那一下", "信号", "我点头", "先做", "先帮我做", "打开背包", "布置", "公会库")) return false;
        if (has(s, "多远", "多大", "干嘛", "干吗", "你想", "很大", "怎么着", "发句话", "看情况", "再决定", "发条消息",
                "再判断", "为准", "指着", "那个人", "那人", "区域限制", "的床", "第N秒", "第N分钟", "现实里", "现实时间")) return false;
        if (PARTIAL.matcher(s).find() || has(s, "又要", "一边", "还得", "还需", "还想", "此外", "再顺手",
                "加倍", "翻倍", "减半", "倍数", "解绑", "转赠", "转卖", "弄到地面", "送回去", "给我松绑")) return false;
        if ((action.startsWith("XP_") || action.equals("GIVE") || action.equals("EFFECT") || action.equals("CURE"))
                && TRANSFER.matcher(s).find()) return false;
        if (action.startsWith("TP_") && LANDMARK.matcher(s).find()) return false;
        if (STATEMENT.matcher(action.equals("ENCHANT") ? s.replace("我拿着", "手持") : s).find()) return false;
        if (s.contains("那刻") && !has(action, "DAY", "NIGHT", "NOON", "DAWN", "DUSK")) return false;
        if (has(s, "宠物", "坐骑", "随从", "召唤物", "的马", "的狼", "的狗", "的猫", "我们", "咱们")) return false;
        if (action.startsWith("KEEP_") && has(s, "红队", "蓝队", "玩家P", "队长", "队员", "队伍", "只给", "只让", "仅让", "个人")) return false;
        if (has(s, "雷区", "清理掉落物", "清掉落物", "回血药", "治疗药", "最大那种", "最小那种")) return false;
        if (u.player == null && has(s, "队友", "同伴", "旁人", "朋友", "搭档", "小号", "哥们", "那个人", "那个人物", "另一位", "那家伙")) return false;
        if (has(s, "平台", "铺个", "刷满", "装满", "满背包", "塞满", "占满", "填充", "高亮", "发光标记",
                "扣我", "库存", "过期", "储物", "洞口", "水边", "池子里", "带旗", "插旗")) return false;
        if (s.contains("填满") && !has(action, "HEAL", "FEED")) return false;
        if (action.equals("SUMMON") && MODIFIED_MOB.matcher(s).find()) return false;
        if ((action.equals("SUMMON") || action.equals("SPAWNPOINT")) && u.position == null &&
                has(s, "远处", "远方", "门口", "村口", "村里", "城里", "城外", "河边", "海边", "前面", "左边", "右边", "天上", "空中", "房顶", "山顶",
                        "山脚", "脚边", "附近", "安全", "家里", "我家", "床上", "最高", "最高处", "地底", "眼前", "洞里", "外面", "里面", "角落", "边缘", "尽头",
                        "营地", "传送点", "那边", "那头", "右侧", "左侧", "对岸", "对面", "更高", "大厅", "河里", "神庙", "农田", "阵地")) return false;
        if (s.contains(",") && (DUPLICATED.matcher(s).find()
                || DAY_PART.matcher(s).find() && NIGHT_PART.matcher(s).find())) return false;
        if (has(s, "肚子饿了", "个人保留", "保留我现在")) return false;
        if (has(s, "正午", "午夜") && (s.startsWith("正午") || s.startsWith("午夜")) &&
                has(s.substring(2), "调", "改", "设", "切", "转成", "换到", "过后", "时间加", "加N")) return false;
        if (has(s, "日升日落", "日出日落", "日夜轮转", "太阳月亮") && !action.startsWith("SUN_")) return false;
        if (INDIRECT.matcher(s).find() || s.endsWith("吗") && !QUESTION.matcher(s).find()) return false;
        if (s.contains("N次") && !has(action, "TP_", "LIGHTNING", "SUN", "THUNDER", "RAIN")) return false;
        if (s.contains("持续") && !has(action, "EFFECT", "SUN", "THUNDER", "RAIN")) return false;
        if (s.contains("不掉") && !action.startsWith("KEEP_")) return false;
        if (s.contains("再") && (s.contains("先") || AGAIN.matcher(s).find())) return false;
        if (has(s, "无尽", "无限", "无穷", "一直", "永续", "永久", "上了吧", "开了吧", "过了吧", "了吗", "变色", "颜色", "渐变",
                "蓝色", "红色", "绿色", "紫色", "黑色", "白色", "彩色", "点亮", "照亮", "整个洞", "下次", "只在")) return false;
        if (s.contains("连续") && (!has(s, "N秒", "N分钟", "N小时") || !has(action, "RAIN", "THUNDER", "SUN", "EFFECT"))) return false;
        boolean rule = action.startsWith("KEEP_") || action.startsWith("SUN_") || action.startsWith("SKY_");
        if (has(s, "开局", "上N局", "下一局", "下个", "第一天", "我得", "照旧", "主世界", "地狱里", "下界", "末地")) return false;
        if (!rule && s.contains("自动")) return false;
        if (s.contains("一轮") && !action.equals("LIGHTNING")) return false;
        if (s.contains("取消") && !rule && !action.equals("CURE") && !action.equals("CLEAR_EFFECTS")) return false;
        if (REFERENCE.matcher(s).find() && u.player == null && u.heldItem == null
                && !(action.equals("KILL_MOB") && s.contains("找到就击杀它"))) return false;
        if (has(s, "他们", "她们", "它们", "我俩", "大家", "全体", "全服") && !rule && !action.equals("KILL_MOB")) return false;
        if (s.contains("暂停") && !rule) return false;
        if (OTHER.matcher(s).find()) return false;
        if ((CLOCK.matcher(s).find() || has(s, "夜里", "夜晚", "拂晓", "晨曦", "太阳落山", "午时", "傍晚", "子夜"))
                && !has(action, "TIME_", "DAY", "NIGHT", "NOON", "DAWN", "DUSK", "SUN_")) return false;
        if (WEATHER.matcher(s).find() && !action.equals("SUN") && !has(action, "RAIN", "THUNDER", "SKY_")) return false;
        // "Switch to midnight, stop time" and "rain and lock weather" are two actions, not a rule flag.
        if (action.startsWith("SUN_") && (DAY_PART.matcher(s).find() || NIGHT_PART.matcher(s).find()
                || has(s, "N刻", "拂晓", "子夜", "晨曦", "早上", "深夜", "傍晚", "清晨", "黎明"))) return false;
        if (action.startsWith("SKY_") && has(s, "晴", "雨", "雷", "放晴", "转阴")) return false;
        if (INJURY.matcher(s).find() && !action.startsWith("KILL")) return false;
        if (GAME_MODE.matcher(s).find() && !has(action, "CREATIVE", "ADVENTURE", "SURVIVAL", "SPECTATOR")) return false;
        if (s.contains("难度") && !has(action, "HARD", "PEACEFUL", "NORMAL", "EASY")) return false;
        if (has(s, "游戏规则", "掉落", "交替", "循环", "保包", "保留背包", "昼夜", "日夜") && !rule) return false;
        if (has(s, "经验") && !action.startsWith("XP_") && !action.startsWith("KEEP_")) return false;
        if (s.contains("经验") && (s.contains("捡") || action.startsWith("KEEP_") &&
                has(s, "只要", "只留", "只保留", "照常掉"))) return false;
        if (!action.equals("SPAWNPOINT") && (has(s, "出生点", "重生点", "复活点", "死后回来")
                || has(s, "重生", "复活") && !action.startsWith("KEEP_"))) return false;
        if (MOVE.matcher(s).find() && !action.startsWith("TP_") && !action.equals("MOVE")
                && !(action.equals("LIGHTNING") && s.contains("位移向量"))) return false;
        if (has(s, "回血", "回满血", "加血", "满血", "治疗", "奶我", "血量", "生命值", "补血", "补一下血", "回一下血",
                "掉的血", "血回", "血恢", "血加", "血补", "血拉", "血条", "血槽") && !action.equals("HEAL")) return false;
        if (has(s, "饱食", "饥饿值", "饥饿条", "吃饱", "食物条", "满饱", "喂饱", "补饱", "饱腹", "饿肚", "鸡腿条") && !action.equals("FEED")) return false;
        if (has(s, "劈", "道雷", "闪电", "落雷", "雷击", "天雷") && !action.equals("LIGHTNING")) return false;
        if (has(s, "换天", "变天") && !action.startsWith("SKY_") && !action.equals("SUN")) return false;
        if (has(s, "召唤", "生成", "召出") && !action.equals("SUMMON") && !action.equals("LIGHTNING")
                && !(action.equals("GIVE") && s.contains("生成") && u.subject != null && u.subject.mob == null)) return false;
        if (has(s, "药效", "状态效果", "所有状态", "全部状态", "所有效果", "全部效果", "清效果", "清除效果", "清空效果", "清空状态") && !has(action, "CURE", "CLEAR_EFFECTS", "EFFECT")) return false;
        return true;
    }

    private static boolean personal(String action) {
        switch (action) {
            case "GIVE": case "XP_ADD": case "XP_SET": case "EFFECT": case "ENCHANT":
            case "TP_COORD": case "HEAL": case "FEED": case "CLEAR_EFFECTS": case "CURE":
            case "ADVENTURE": case "CREATIVE": case "SPECTATOR": case "SURVIVAL":
                return true;
            default: return false;
        }
    }
}

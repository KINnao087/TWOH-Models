package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Semantic postconditions common to all local routes. In particular, global
 * rules cannot be restricted to a team or a region and player XP cannot
 * implement skills belonging to a mod.
 */
final class CommandEvidence {
    private CommandEvidence() {}

    private static final Pattern NOT_NOW = Pattern.compile(
            "(?:这条|这句|这个|这个操作|上一条|整条|前面这句|刚才的|刚才那句)(?:就|先|请|都)?(?:跳过|无效|作废|不要做|取消|撤销|不用|忽略|别执行|算了)"
            + "|下(?:周(?!边|围)|个月|星期|礼拜|个周末|个赛季|个月底)|后天|明天|明晚|大后天|明早|明年|过几天|将来|暂不执行|暂缓|另行通知|不必照办|未确认|打字练习|练习打字|别当真|预演|模拟执行|先别执行|等通知|就当没|等我(?:同意|确认|允许|回来|通知|发话|说|上线|下线)|有空再|别照做");
    private static final Pattern INDIRECT = Pattern.compile(
            "(?:仅|只|单独|局部)(?:限|对|让|在|改|给|为|设置|设|影响|作用|覆盖|调整).{0,12}(?:这个区|这里|玩家|人|片|地|队|山|森林|洞|群系|村|岛|家|基地|范围|城|图书馆|方块|周围|房|建筑|维度|区域|区块|世界里|地狱|下界|平原|丛林)"
            + "|(?:单独|专属|个人|独立|局部|区域)(?:的)?(?:设置|开启|关闭|设|世界难度|游戏难度|难度|天气|时间|规则)|(?:局部|单独|独立)[^,]{0,3}(?:难度|天气|时间)|[红蓝黄绿黑白橙紫]队|我们队|对方队|全班|所有观众|各自|队员|管理员专用|仅限|只给管理员|特定(?:的)?玩家|半径|方圆|区块内|这个区内|这个区域|这片区域|一个维度|仅对我|我个人|只给我(?:一个|自己)|别人(?:照常|不变)|其他人(?:维持|不变|照常|正常)|单独设|范围就|范围后|出了范围|进入这片|离开这片|其他人死|村里的玩家|只在(?:白天|晚上|指定|雨天|夜间|雷雨|夜里)");
    private static final Pattern XP_DIFFERENT = Pattern.compile(
            "(?:战斗|冒险家|武器|装备|职业|战士|技能|法术|魔法|锻造|手艺|采矿|挖掘|钓鱼|宠物|生活|炼药|种植|农业|经验瓶|技术|天赋|熟练|剑术|等级上限|法师|匠人|采集|灵力|熟练度|声望|烹饪|炼金|伐木|会员|公会|账号|区块|角色属性|积分|等级奖励|赛季)(?:技能|系统|职业|类|的)?(?:经验|点数|等级|级别)"
            + "|(?:死后|死亡|挂掉).{0,12}(?:保留|留住|掉落|丢掉|损失|不掉).{0,7}经验|经验(?:值|等级|点数)?(?:保留|上限|倍率|翻倍|继承|掉落|转移|兑换|比例)|每级需要|经验转给|经验给别|经验给他|剩下的经验给|经验球(?!反馈|音效)|经验瓶|经验药水|经验修补");
    private static final Pattern UNIQUE = Pattern.compile(
            "全体(?:玩家|队员|队友|成员)|全班|全部(?:队友|在线|生存|玩家|成员|动物|人)|所有(?:观众|参赛|用户|玩家|队友|队员|在线|生存|创造|人|活着|附近)|队伍里|每位玩家|玩家(?:们|都|各)|给大家|附近(?:的)?玩家|活着的玩家|平分|均分|分摊|在场玩家|(?:下落|地面|冲刺|攻击|游泳|飞行|骑马|隐身|走路|移动|附近|死亡|存活|最近|在线|状态)的玩家|者都|的人都(?!准备|到齐|同意|等着)|同组的|排除掉|所有人都|整队|玩家分别|给全服|每个人|给他们|给她们");
    private static final Pattern MATERIAL = Pattern.compile(
            "(?:都|全|全部|统统)?(?:拿去|拿来|去)(?:烤|熔炼|烧|煮|合成|加工|冶炼|分解|分拆|改造)(?:了|好)?(?:给|送|交)|防具|铠甲|甲套|套装|整套|一套|全套|装备一身|全身装备|手上那把|全副武装|装备全套|给我穿上|塞满|填满|从.{0,16}背包(?:中|里面|里|内|拿)|(?:背包|我包|我包裹|物品栏)(?:中|里的|里|内)?的?.{0,10}(?:转给|还给|交给|送给|挪到|取出)|从我的物品栏|从他身上|拿走我|我的物品给");
    // Only the two-operand inventory compiler can prove an absolute target.
    // The transfer, equipment and material restrictions above apply to both.
    private static final Pattern TARGET_QUANTITY = Pattern.compile(
            "补(?:足|齐|到|成|至|满)|凑(?:足|齐|到|满)|把数量改成");
    private static final Pattern NON_VANILLA = Pattern.compile(
            "迅捷潜行|灵魂绑定|无限耐久|风爆|穿刺附魔书|附魔等级上限|自定义|模块专用|模组(?:里|的|中|专用|自带)|插件(?:里|的|中|专用|自带)|数据包(?:里|的|中)|扩展包(?:中|里|的)|在服务器插件|非原版|自创|附加包|魔改|(?:飞行|无敌|鬼魂|间谍|睡眠|过关|街机|地牢|主宰|神明|专家|职业|管理员|摄影|隐身|极限|旁观飞行|自由镜头|自由视角|建筑师|沙盒|竞技场|大逃杀|战斗|高空|模拟|挑战|战役|空岛|大师|隐形)模式"
            + "|(?:酸|火|毒|冻|箭|雪|冰|台风|血|熔岩|岩浆|陨石|流星|辐射|骷髅|落石|爆炸|鱼|金钱|紫色|绿色|钻石|腐蚀)雨|(?:沙尘|冰|雪|龙卷|风暴|台风|浓雾|大雾|阴天|阴沉|雾霾|血月|极光)天气");
    private static final Pattern EXTRA_KEEP = Pattern.compile(
            "仅保留|只(?:保留|掉|留下|留住|保存|恢复|保护)|不掉(?:落)?(?:经验|等级)|保留(?:我的|玩家的|的|当前)?经验|经验(?:保留|掉落|值保留|不掉落)|复活(?:保留|不掉)|保留背包里|保留一部分|特定物品|经验值单独|保留手中|掉一半|装备不掉物品|物品不掉装备|保留护甲|只掉经验|分开设置");
    private static final Pattern PERFORMER = Pattern.compile(
            "让(?:玩家)?[a-zA-Z_][a-zA-Z0-9_]{0,15}(?:去|来)?(?:自己|亲自)(?:去)?(?:换|改|开|调|切|做|执行|给|刷|跑|选)");
    private static final Pattern PLAYER_COUNT = Pattern.compile(
            "(?:玩家|给|发|送|补|奖励|扣|罚|加|转给|交给)(?:玩家)?[a-zA-Z_][a-zA-Z0-9_]*[0-9](?:个|件|只|份|套|张|条|支|组|枚|块|把|瓶|双|颗|根|点|级)(?!人|号|这|那个|这里|位置|数|等级|别|经验级|援|的|上|着|放)");
    private static final Pattern REPEAT = Pattern.compile(
            "(?:每隔|每次|逐个|每晚|每天|每周|每秒|每分钟|按时|隔段时间|每局|每回|循环执行|周期性|反复|轮流|每人|每位|触发后|只要有|等到下次)");
    private static final Pattern WRONG_MOB = Pattern.compile("召唤|召出|招出|刷(?:出)?[零一二两三四五六七八九十百0-9]+[只头匹条]|生成.{0,4}[只头匹条]|在(?:我)?(?:脚下|原地|这里|这儿).{0,6}刷");

    private static final Pattern SUMMON_RULE = Pattern.compile(
            "(?:开|关|停|启|禁止|允许|关闭|禁用|取消|控制|恢复|拒绝)(?:了|掉|启|用|许|止|消|置|始|放|一下|这|这个|自动)?[^,]{0,9}(?:自然|自动)?生成(?:吧|规则|开关|功能|数量|条件|机制|频率|率|选项|$)"
            + "|(?:生成|刷新)(?:率|数量|上限|间隔|速度|规则|条件|选项|机制|开关|频率|功能|概率|区域|范围|半径|地点不变|给我关|给我开|关掉|给禁用)|(?:补到|凑到|只剩|控制在|补齐|补足|补满|场上总数|数量调整到|总数保持|总数达到|已有|现有数量|剩下的数量)");
    // A plain summon can express a type, position and repetition count,
    // but not a custom name, life stage or individual entity state.
    private static final Pattern ENTITY_DATA = Pattern.compile(
            "(?:颜|毛|肤|花|染)色(?:要|是|为|都|全|改|换|变|弄|指定|相同|一样)|(?:红|橙|黄|绿|蓝|紫|青|黑|灰|棕|褐|白|粉|彩)色(?:的|[羊马牛狼猫兔猪鸡鸟狗狐熊龙]|[。!,?]|$)"
            + "|(?:每个|每只|全部|都|全|统一|名字|名称)(?:要|得|给我|必须|取名|起名|让它){0,2}叫(?!出|来|声)|(?:幼年|成年|刚出生|没长大|已驯服|驯服的|驯化的|无敌|不会动|不移动|无重力|无碰撞|永生|不会死|不会消失)");
    private static final Pattern NEGATED_ACTION = Pattern.compile(
            "(?:不要|别|不用|不需要|取消|禁止|暂缓|(?<!能)不能)(?:马上|现在|再|先|真的|给我|去|立即){0,2}(?:去掉|去除|清理|清空|清除|移除|消掉|消除|中止|解除|删除|清掉|拿走|撤掉|洗掉|给我发|发放|创造|召唤|生成|传送)"
            + "|(?:的操作|这条|这个要求|这一条|的任务)(?:安排|排在|放到|等待|暂缓|取消)|(?:完|到了?|到达|靠近|进入|离开).{0,10}(?:再操作|之后再|后再|后执行|后才|结束后|时再)");
    private static final Pattern WITHHELD_WEATHER=Pattern.compile(
            "(?:别|不要|不用|不再|不想|不选|不喜欢|不是|不需要)(?:再|要|给我)?(?:开|选|改成|切成|来个|换成|变成)?(晴|放晴|出太阳|打雷|雷暴|雷雨|下雨|雨天)");
    private static final Pattern EQUIP_ORDER=Pattern.compile(
            "(?:附魔|附上|横扫|耐久|精准采集|丝绸之触|锋利|效率|打上|火保护|投射物保护|迅捷潜行|加个保护|荆棘|亡灵杀手|火焰附加|水下速掘|消失诅咒)");
    static boolean maySummon(String raw) {
        String text=raw.replace(" ", "");
        return !SUMMON_RULE.matcher(text).find() && !ENTITY_DATA.matcher(text).find();
    }
    private static final Pattern PARTICLE_SCOPE=Pattern.compile(
            "(?:全服|整个服务器|全图|所有玩家|每个玩家|大家|所有人).{0,10}(?:粒子|气泡|特效|图标|效果显示)");
    private static final Pattern EXTRA_GEAR=Pattern.compile(
            "(?:^|[,。!])(?:再|还要|同时|另外|顺便|然后|你|记得|并且|并|直接|自动|帮|替|给|我|他|她){1,6}(?:穿上|穿好|戴上|戴好|装备上|装备好|装备到|装备进)");
    private static final Pattern FROZEN_TIME=Pattern.compile(
            "(?:定在|停在|锁在|锁定到|固定到|保持在|维持在|锁定在|冻结在|暂停在|固定在)(?:每天|每晚|一天的|同一天的)?(?:晚上|早上|白天|夜晚|深夜|半夜|凌晨|清晨|日出|日落|午夜|中午|正午|黄昏|[0-9]+刻)");
    private static final Pattern MIXED_OPTIONS=Pattern.compile(
            "(?:难度|困难|普通|和平|简单)(?:和|加|以及|一起|配合|搭配|同时|外加)(?:生存|创造|冒险|旁观)");
    static boolean valid(String raw, String command) {
        return valid(raw,command,false);
    }

    static boolean valid(String raw, String command, boolean measuredStock) {
        if (command.indexOf('|')>=0 || command.startsWith("@") || command.startsWith("kill ") || command.startsWith("execute ")) return true;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","");
        if (NEGATED_ACTION.matcher(s).find()) return false;
        if (command.startsWith("effect ") && PARTICLE_SCOPE.matcher(s).find()) return false;
        if (command.startsWith("give ") && EXTRA_GEAR.matcher(s).find()) return false;
        if ((command.startsWith("gamerule doDaylightCycle ") || command.startsWith("time "))
                && FROZEN_TIME.matcher(s).find()) return false;
        if ((command.startsWith("difficulty ") || command.startsWith("gamemode "))
                && MIXED_OPTIONS.matcher(s).find()) return false;
        if (command.startsWith("time add ") && s.matches(".*(?:设|调|拨|改|切换|跳|定位|前进|快进|推进)(?:成|到|为|至)[0-9零一二两三四五六七八九十百千万]+(?:个)?(?:游戏)?刻.*")) return false;
        if (command.startsWith("tp ") && command.contains(" ^") && s.matches(".*(?:脚下|脚底|正下方|头顶|上方)[0-9零一二两三四五六七八九十百千万]+(?:米|格|个方块).*")) return false;
        if (command.startsWith("summon ") && !maySummon(s)) return false;
        if (NOT_NOW.matcher(s).find() || PERFORMER.matcher(s).find() || NON_VANILLA.matcher(s.replace("挑战模式,","").replace("顶着箭雨","防箭").replace("躲过箭雨","防箭")).find()) return false;
        if (command.startsWith("gamerule ") || command.startsWith("weather ") || command.startsWith("time ") || command.startsWith("difficulty ")) {
            if (INDIRECT.matcher(s).find() || REPEAT.matcher(s).find()) return false;
            if (command.startsWith("time ") && has(s,"锁在","锁定","冻结时间","固定在当前","保持这一刻","停止流动")) return false;
            if (command.startsWith("weather ")) {
                java.util.regex.Matcher m=WITHHELD_WEATHER.matcher(s);
                while(m.find()) {
                    String weather=has(m.group(1),"晴","太阳")?"clear":m.group(1).contains("雷")?"thunder":"rain";
                    if (command.startsWith("weather "+weather)) return false;
                }
            }
            if (command.startsWith("gamerule do") && has(s,"锁","固定","冻结","解冻")) {
                Boolean required=RuleState.resolve(s,false);
                if (required!=null && required!=command.endsWith(" true")) return false;
            }
            if (command.startsWith("gamerule keepInventory ")) {
                if (EXTRA_KEEP.matcher(s).find()) return false;
                Boolean required=RuleState.resolve(s,true);
                if (required!=null && required!=command.endsWith(" true")) return false;
            }
            if (command.startsWith("gamerule ") && has(s,"反过来","反着来","反一下","反转","取反","倒过来","切换一下当前","改成相反","翻转")) return false;
            if (command.startsWith("difficulty ") && has(s,"锁死","难度上限","难度锁","难度系数","动态难度","难度倍率")) return false;
            if (command.startsWith("time add ") && has(s,"一天","一整天","1天","1整天") && command.endsWith(" 1")) return false;
            if (command.startsWith("time set ") && has(s,"跳过夜","跳过黑夜","跳过晚","略过夜") && command.endsWith(" night")) return false;
        } else if (command.startsWith("experience ") || command.startsWith("effect ") || command.startsWith("tp ")
                || command.startsWith("gamemode ") || command.startsWith("give ") || command.startsWith("spawnpoint ") || command.startsWith("enchant ")) {
            if (UNIQUE.matcher(s.replace("给大家跟拍","拍摄").replace("给大家演示","演示")).find() || command.contains(" @s") && !command.startsWith("tp ") && has(s,"给队长","给朋友","给同伴","给伙伴","给队友","给他","给她")) return false;
            if (command.startsWith("experience ")) {
                if (command.startsWith("experience add ") && has(s,"升到","调到","加到","升至","降至","加至","减到","减至")) return false;
                if (command.startsWith("experience set ") && has(s,"比现在低","比现在高","比当前低","比当前高","往下砍")) return false;
                if (has(s,"给我附","打个附魔","主手","附上","附个","手持物","附魔到","附到","手里的物品","武器上","来个附魔","装备上","给剑","给镐","给我的剑")) return false;
                if (!ExperienceOperand.agrees(s,command)) return false;
                if (XP_DIFFERENT.matcher(s).find() || has(s,"属性点","天赋点","技能点")) return false;
                if (command.endsWith(" levels") && has(s,"当前等级的经验进度","本级经验","当前这级的经验","这一级的经验","当前等级内","这一级内","本级的经验")) return false;
                if (command.startsWith("experience add ") && !command.contains(" -") && has(s,"往下砍","砍掉","往下扣","往下减","扣回去","收回","少给","撤掉","拿走","罚掉","罚我")) return false;
                if (has(s,"从我身上","从我这里","从我这儿","从我这边") && !command.contains(" @s ")) return false;
            }
            if (command.startsWith("give ")) {
                if (!ItemPhrasing.compatibleBucket(s,command)) return false;
                if (EQUIP_ORDER.matcher(s).find() && has(s,"打上","附上","给我的剑","附横扫","主手来","给我附","附魔到","附魔给","附个","手持的","上个","手上了","给铁斧","加个附魔")) return false;
                if (has(s,"箭靶","挡箭") && command.contains(":arrow ")) return false;
                if (!measuredStock && TARGET_QUANTITY.matcher(s).find()) return false;
                if (MATERIAL.matcher(s.replace("都凑齐了","都齐了").replace("配防具","备装")).find() || has(s,"桶蜂蜜","桶氧气","桶汽油","桶油")) return false;
                if (!command.startsWith("give @s ") && PLAYER_COUNT.matcher(Normalizer.normalize(raw,Normalizer.Form.NFKC)).find()) return false;
                if ((command.contains(":pufferfish ") || command.contains(":tropical_fish ") || command.contains(":cod ") || command.contains(":salmon "))
                        && WRONG_MOB.matcher(s).find() && !has(s,"背包","物品栏")) return false;
            }
        }
        return true;
    }
}

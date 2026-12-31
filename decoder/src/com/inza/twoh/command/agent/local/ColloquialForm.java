package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Closed, whole-sentence equivalences. No command is produced here. A successful
 * match must still be parsed, classified and validated as a fresh single action.
 * In particular, never consume an unrecognised suffix, player, negation or count.
 */
final class ColloquialForm {
    private ColloquialForm() {}

    private static final String PLAYER = " *(?:(?:玩家|这位玩家|队友|小号|账号|游戏角色|我的队友|我的小号|名叫|叫做|名为|那个叫|对面那个|队长|角色|游戏里的|测试号) *)?([a-zA-Z_][a-zA-Z_0-9]{0,15}) *(?:的那个人|的那个玩家|的玩家|这家伙|这位玩家|的那位|这个号)? *";
    private static final String N = " *([0-9]{1,5}|[零〇一二两三四五六七八九十百千]{1,8}) *";
    private static final String OP = "(?:送|带|传送|传|平移|移动|挪|拉|移|瞬移|闪现|丢|(?i:tp))";
    private static final String AXIS = "(?:[~^](?:[-+]?\\d{1,8})?|[-+]?\\d{1,8})";
    private static final String POS = " *("+AXIS+" +"+AXIS+" +"+AXIS+") *";
    private static final String XYZ = "(?:(?:位置|目标|具体|目的地)?(?:坐标|(?i:xyz))(?:为|在|是|:|=)?)?";
    private static final String POINT = "(?:重生|复活|个人出生)(?:点|位置|地点)";
    private static final String VIEW = "(?:我(?:的|现在的?|当前的?)?(?:面朝|面向|朝向|正对|看着|看)(?:的?方向)?|人物朝向|准星方向|视线方向)";
    private static final String START = "(?:请你|请|让我|帮我|帮忙|给我|把我|我想|我要|将我|我|从这里|从现在的位置){0,2}";
    private static final String ACTION = "(?:给我|替我|帮我|请|请你|我要你|我要求你|我要求|我希望你){0,2}";
    private static final String DURATION = N+"(秒钟?|分钟|小时|分半|小时半)";
    private static final String REACH = "(?:来|过来|到我这儿?|到我这里|到我身边|到我旁边|到我当前位置|到我脚下|到这来|来我这儿?|来我这里|来我身边)";
    private static final String THERE = "(?:那里|那儿|那里去|那边去?|这边|身旁|身边|旁边|脚下|脚下那个点|站的地方|现在站的地方|当前位置|的?位置|的?坐标)";
    private static final String DESTROY = "(?:击杀|处决|击毙|秒杀|抹杀|干掉|消灭|杀|杀死|杀掉|处死|杀了|斩杀)";
    private static final String BOLT = "(?:雷电|天雷|闪电|雷|雷击)";
    private static final String UNIT = "(?:件|本|条|顶|瓶|根|个|颗|支|张|块|片|把|份|枚|双|面|只|盏|扇|辆)";
    private static final String NUM = "(?:[0-9]{1,4}|[零〇一二两三四五六七八九十百千]{1,8})";
    private static final String QUANTITY = " *(" + NUM + "组(?:(?:另加|再加|外加|加上|又加|加|多|又|零)" + NUM + UNIT + "|半)?|半组|" + NUM + UNIT + ") *";
    private static final String ITEM = "([\\p{IsHan}]{1,12})";
    private static final String SUPPLY = "(?:交给|发放给|发给|提供给|发放|奖励|丢给|补给|塞给|送给|发|给|补上|刷|塞|送|拿给|来|拿|补充)";
    private static final String BAG = "(?:的)?(?:物品栏|背包|包裹|包)(?:里|中|里面)?";
    private static final String WHY = "(?:备用|备着|存着|垫脚|解解馋|盖房子|挖矿用|充饥|照明|应急用|应急|修桥用|铺底|喂牛|喂羊|认路|当口粮|救急|防身|用来照明|防身用|补充体力|带着|装货|当建材|吃)";
    private static final String LENGTH = "((?:" + NUM + "分(?:钟)?(?:零?[0-9]{1,2}秒|" + NUM + "秒|半)?|" + NUM + "秒钟?|半分钟|半个?小时|" + NUM + "个?小时))";
    private static final String SKY = "(晴天|晴|普通雨|雨天|下雨|下雷雨|雷雨天|雷雨|雨|雷暴|雷暴天|雷阵雨)";
    private static final Pattern EDGE = Pattern.compile("[!。 ]+$");
    private static final Pattern SIMPLE = Pattern.compile("[\\p{IsHan}a-zA-Z_0-9 ,:.~^=+\\-]{2,72}");

    private static final class Form {
        final Pattern pattern;
        final String text;
        // Positive index: item name. Negative: effect name. Zero: no free noun slot.
        final int noun;
        Form(String pattern, String replacement) {
            this(pattern, replacement, 0);
        }
        Form(String pattern, String replacement, int noun) {
            this.noun = noun;
            this.pattern = Pattern.compile("^(?:" + pattern + ")$");
            text = replacement;
        }
    }

    private static final Form[] FORMS = {
            // Quantity must be adjacent to a complete registered noun. Keep player IDs intact.
            new Form(ACTION+"(?:开局物资|补给|建材|建筑材料|补给物资|消耗品|食物|建筑用的材料)?(?:请|再|多|额外)?"+SUPPLY+"(?:给我|我自己|我|到我背包里)"+QUANTITY+ITEM+"(?:给我|"+WHY+")?", "给我$1$2", 2),
            new Form(ACTION+"(?:开局物资|补给|建材|建筑材料|补给物资)?(?:请|再|多|额外)?"+SUPPLY+QUANTITY+ITEM+"(?:给我|发给我|交给我|到我这里|给我自己|给我用|"+WHY+")", "给我$1$2", 2),
            new Form(ACTION+"(?:我这边要|我想领|我想再领|我还需要|我需要|我这边需要|我想拿|我要|我还要|想要|往我包里放|包里再添)"+QUANTITY+ITEM+"(?:"+WHY+")?", "给我$1$2", 2),
            new Form(ACTION+"(?:把|将)"+ITEM+"(?:交给|发给|送给|分给)(?:我|我本人|我自己)", "给我1个$1", 1),
            new Form(ACTION+"(?:交给|发给|提供给|送给)"+PLAYER+ITEM, "给玩家 $1 1个$2", 2),
            new Form(ACTION+"(?:把|将|发|刷|拿|给|送)?"+QUANTITY+ITEM+"(?:发到|放入|放到|发给|交给|放进|送到|给|到)"+PLAYER+"(?:"+BAG+"|备用|存着)?", "给玩家 $3 $1$2", 2),
            new Form(ACTION+"(?:给|发给|送给|交给|补给|丢给)"+PLAYER+"(?:那个人|的那个人|的那个号|的朋友|的那位)?(?:补上|发放|发|送|补|加上|来|提供)?"+QUANTITY+ITEM, "给玩家 $1 $2$3", 3),
            new Form(ACTION+"(?:给|往|向)?"+PLAYER+BAG+"(?:添|再添|再加|放入|放|加|多放|补上|新加|补充|发)"+QUANTITY+ITEM, "给玩家 $1 $2$3", 3),
            // Direction is determined by word order, not by mere presence of a name.
            new Form(START + OP + "(?:我|我自己|我本人)?(?:到|去|至)?" + PLAYER + "(?:这个号|这位玩家)?" + THERE + "(?:去|会合|集合|汇合)?", "把我传送到玩家$1身边"),
            new Form("(?:我也要|我要|我想|让我|带我)去" + PLAYER + "(?:的)?(?:脚下|那里|那儿|身边|现在站的地方|当前位置)", "把我传送到玩家$1身边"),
            new Form("(?:我要|我想|让我|把我)(?:跟|和|去找|去)" + PLAYER + "(?:这个号)?(?:站一块|站一起|汇合|会合|集合),(?:给我|请|帮我)?(?:传|传送|拉)(?:过去|我过去|我一个)", "把我传送到玩家$1身边"),
            new Form("(?:以|终点是|目的地是)" + PLAYER + "(?:的)?(?:实时位置|当前位置)?(?:为目的地|为目标)?,(?:给我|我要|帮我)?(?:传过去|传送过去|传送|传我过去)(?:一次)?", "把我传送到玩家$1身边"),
            new Form("(?:以我(?:的)?(?:实时位置|当前位置)?为目的地,|目标是我,|来,|帮忙接个队友,)?(?:给|把|将|请把|帮我把)?" + PLAYER + "(?:这个人|这个玩家)?(?:给我)?" + OP + REACH + "(?:一次|跟我站一起|和我汇合|和我集合)?", "把玩家$1传送到我这里"),
            new Form("(?:我的小号|我的队友|玩家)" + PLAYER + ",(?:帮我|给我)?" + OP + REACH, "把玩家$1传送到我这里"),
            new Form("(?:来,|(?:帮忙)?接个队友,|帮忙|帮我|给我)?(?:传|传送|拉|带)" + PLAYER + REACH, "把玩家$1传送到我这里"),
            new Form("(?:把|将)?" + PLAYER + "(?:喊|拉|拽|拖)到我这(?:里|儿)?,用传送", "把玩家$1传送到我这里"),
            new Form("(?:帮忙|我本人|把我|我|帮我|请把我|给我|我要|我想)?" + OP + "(?:我本人|自己|我)?(?:到|去|至)?[,]?" + XYZ + POS + "(?:那里|那边|那个位置|这个点|这里|这个地方)?", "把我传送到 $1"),
            new Form("(?:把我|将我)(?:传|送|移动|传送)(?:走|过去)?,(?:目的地|目标|终点)(?:为|在|是|:|=)?" + POS, "把我传送到 $1"),
            new Form("(?:从这儿|从这里|从我现在的位置)?" + START + "(?:(?:按|按照|以|沿着?|面向)" + VIEW + "(?:为准)?,?)?"
                    + "(?:向|往|朝)(?:正)?([前后左右])(?:方|面|边)?" + OP + "(?:我)?" + N + "(?:格|米|方块)"
                    + "(?:,?(?:按|按照|以)" + VIEW + "(?:为准)?)?(?:,直接(?i:tp))?", "向$1传$2格"),
            new Form("(?:让|将|把|设置|设定|设|修改|请把|给我设置)?(?:我|本人)?的?(?:个人)?" + POINT + "(?:就在|在|放到|放在|设为|改在|设到|改到|移到|设成|定在|挪到|设在|改为|定为)"+XYZ+POS+"(?:那里|这儿|这里|这个点)?", "将我的重生点设为坐标 $1"),
            new Form(POS+"(?:就是|设为|设置为|定为|是)(?:我的?)?新?"+POINT+"(?:,帮我改好)?", "将我的重生点设为坐标 $1"),
            new Form("(?:我|下次我|以后我|我下次)?(?:死后|死了|死亡后)(?:就)?(?:让我)?(?:从这里复活|在这儿复活|在这里复活|在脚下复活|从这里重生)", "把我重生点设在这里"),
            // One named avatar or exactly one strike, never an inferred target.
            new Form(ACTION+"(?:把|将|让)?(?:我本人|我自己|自己)(?:给我|给)?(?:杀掉|杀死|击杀|处死|干掉|杀了)", "击杀我自己"),
            new Form(ACTION+"(?:把|将)?"+PLAYER+"(?:这个玩家|这名玩家|这位玩家)?(?:帮我|给我|请帮我)(?:用指令|在游戏里)?"+DESTROY+"(?:一下|一次|一回|一遍|了)?", "击杀玩家$1"),
            new Form(ACTION+"(?:用现实覆写|用指令|在游戏里)?"+DESTROY+"(?:在线的|在线的那位|那位在线的|游戏中叫做|游戏里的|那个)?"+PLAYER+"(?:一次|一回|那个人|的那个人)?", "击杀玩家$1"),
            new Form(ACTION+"(?:结束|终结)"+PLAYER+"的(?:性命|生命|这条命)", "击杀玩家$1"),
            new Form(ACTION+"(?:把他杀了|让他死亡|把她杀了|让她死亡|击杀他|击杀她),(?:玩家名|游戏名|玩家名字|游戏名字|游戏昵称)(?:是|为)?"+PLAYER, "击杀玩家$1"),
            new Form(ACTION+"(?:让|令|使)"+PLAYER+"(?:的那个人|这个人)?(?:当场暴毙|直接暴毙|立即暴毙|立刻暴毙|死亡一回|去世一次|暴毙一次)", "击杀玩家$1"),
            new Form(ACTION+"(?:在|就在)"+PLAYER+"(?:的)?(?:脚下|头顶|当前位置|所在位置)(?:降下|放|劈|召唤|打|落)(?:一道|一发|一次|一记|一下)"+BOLT, "用一道闪电劈玩家$1"),
            new Form(ACTION+"(?:把|将)(?:那个)?(?:名叫|名字叫|叫做|叫|游戏名为|ID叫)?"+PLAYER+"(?:的?那个玩家|那个[人号]|的玩家|这个玩家|这个游戏角色|这家伙)?(?:给)?"+DESTROY+"(?:了|掉)?", "击杀玩家$1"),
            new Form(ACTION+"(?:击杀|处决|秒杀|击毙|杀死|斩杀)(?:一下)?(?:那个|这位)?(?:ID叫|名为|名叫|游戏名叫)?"+PLAYER+"(?:的玩家|这个玩家|的那个玩家|的那个人|这个人|一次)?", "击杀玩家$1"),
            new Form(ACTION+"(?:请|直接)?(?:判|判定|让|叫|使)"+PLAYER+"(?:的角色|的游戏角色|这个号)?(?:死亡|直接死亡|死一次|当场死亡)", "击杀玩家$1"),
            new Form(ACTION+"(?:把|将|送)"+PLAYER+"(?:这家伙|这个玩家)?(?:送去看|送去|送到|去看|去|送上)死亡界面", "击杀玩家$1"),
            new Form(ACTION+"(?:招|叫|召|召唤|降下|引|来|用)?(?:一(?:道|次|发|记))?"+BOLT+"(?:下来)?(?:给我)?(?:就)?(?:劈中|击中|打中|砸中|落在|打到|落到|劈到|劈在|击打|劈|打在)"+PLAYER+"(?:的)?(?:身上|头顶|那里|脚下|那个位置|那儿|一次)?", "用一道闪电劈玩家$1"),
            new Form(ACTION+"(?:朝|对|照着|往|对准)"+PLAYER+"(?:的)?(?:坐标|当前位置|位置|头顶|脚下|身上)?(?:来|打|落|劈|放|召唤|召)(?:一下|个|一道|一发|一次|一记)?"+BOLT, "用一道闪电劈玩家$1"),
            new Form(ACTION+"(?:在这里|就|我这次只想|只)(?:击杀|处决|杀死|消灭|秒杀)"+PLAYER,"击杀玩家$1"),
            new Form(ACTION+"(?:我要|让|令|使)"+PLAYER+"(?:立刻|现在就|立即|当场)(?:死|死亡|丧命)", "击杀玩家$1"),
            new Form(ACTION+"(?:让我杀死的|杀的人|击杀对象|要杀的人|击杀目标|处决目标)(?:就是|是|为)"+PLAYER, "击杀玩家$1"),
            new Form(ACTION+PLAYER+"(?:被)?卡(?:死)?在(?:墙|方块|基岩|石头|地面|地形)里(?:了)?,(?:请|直接|马上)?(?:让他直接死亡|帮他自杀|让他死一次|帮忙杀了他|杀了他)", "击杀玩家$1"),
            new Form(ACTION+"(?:让|请让)"+PLAYER+"(?:的)?(?:这条命结束|结束这条命|立刻死亡|死亡一次)", "击杀玩家$1"),
            new Form(ACTION+"(?:单杀|秒了|干掉|宰了|处死|杀掉|击毙|斩杀)"+PLAYER, "击杀玩家$1"),
            new Form(ACTION+"(?:正对|对准|对着|给|朝)"+PLAYER+"(?:的|头顶|身上)?(?:来一下|来个|来一道|降下|召唤|落|招|引|触发)"+BOLT, "用一道闪电劈玩家$1"),
            new Form(ACTION+"(?:落雷|召雷|引雷|降雷)(?:打到|击中|到|在|劈中|劈|劈在)"+PLAYER+"(?:身上|那里|脚下|头顶)?", "用一道闪电劈玩家$1"),
            new Form(ACTION+"(?:送|把|将)"+PLAYER+"(?:送上|送到|送去|去|去看)死亡(?:界面|画面|屏幕)", "击杀玩家$1"),
            new Form(ACTION+"(?:给|奖励|交给|发给|发放给|向)"+PLAYER+"(?:发|送|给|发放|补|塞|来)?"+N+" *(?:个|份|块|张|根|支|颗) *([\\p{IsHan}]{1,12})", "给玩家 $1 $2个$3", 3),
            new Form(ACTION+"(?:送|给|发|把|将)"+N+" *(?:个|份|块|根|支|颗|张) *([\\p{IsHan}]{1,12}?)(?:送到|交给|给|发给|送给|放进)"+PLAYER+"(?:的?背包里|的?包里)?", "给玩家 $3 $1个$2", 2),
            new Form(ACTION+"(?:多给我|再给我|给我背包里放|给我的背包里放|我还需要|我想要|让我拿到|发给我|给我来) *([0-9一二两三四五六七八九十]{0,2}组半|半组) *([\\p{IsHan}]{1,10})", "给我$1$2", 2),
            new Form(ACTION+"(?:给|发给|交给)"+PLAYER+"(半组|[0-9一二两三四五六七八九十]{1,2}组半) *([\\p{IsHan}]{1,10})", "发给$1本人$2$3", 3),
            new Form(ACTION+"(?:我缺|我还缺|还缺|我缺少|我需要)([\\p{IsHan}]{2,10}),给我(?:补|发|补充|补上)"+N+"(组|个|份|根|块|颗|张|件|把)", "给我$2$3$1", 1),
            // Time set and elapsed ticks are distinct operations.
            new Form(ACTION+"(?:我想|我要求|我要)?(?:接下来|未来|从现在开始|从现在起|给我来|来|让我看看|我想要|我需要|我想让天气变成)"+LENGTH+"(?:内|里)?(?:都是|全是|的|给我|保持|保持为|就要|变为|就下|一直下|一直是|都下|都要|要)?"+SKY, "天气改成$2，持续$1"),
            new Form(ACTION+"(?:天气|把天气|将天气|让天气|来场|天气切一下,)?(?:设为|设成|改成|设置为|改为|切换到|切换成|换成|开始|让)?"+SKY+",?(?:下|保持|维持|持续|时长为|持续时间是|维持时间为)"+LENGTH, "天气改成$1，持续$2"),
            new Form(ACTION+"(?:把|将|让)?(?:游戏里|游戏中|游戏世界|游戏|世界|服务器里|我们服里)?(?:的)?(?:时间|时钟|游戏时间|钟|天色)?(?:给我|现在|马上|直接)?(?:调到|切到|换成|改成|改为|变为|变成|切换到|变|拨到|切成|调成|设为|设置为)(白天|黑夜|晚上|夜里|夜晚|半夜|午夜|正午|中午|早上)", "把时间设置为$1"),
            new Form(ACTION+"(?:我想看|想看|想要|我要)(白天|夜晚|半夜|午夜|正午|中午),(?:帮我|给我)?(?:调一下|切一下|调下时间|改一下|调时间)", "把时间设置为$1"),
            new Form("(?:把|让)?(?:钟|时钟|游戏时间|时间)?(?:调到|调整至|改成|改为|变为|设为|设成|切到)(?:午夜|半夜|凌晨|深夜)?(?:零点|0点|0时|零时)", "切到午夜"),
            new Form("(?:让|把)?太阳(?:走到|到|挂在|移到|升到)(?:正头顶|正上方|头顶正上方|正中央)", "切到正午"),
            new Form("(?:从现在算,|游戏里|游戏时间|时间|世界时间|把时间)?(?:快进|直接过掉|跳过|往后过|往后跳|向前推进|往前走|向前走|往后走|向后走|推进|增加)"+N+"(?:个)?(?:游戏刻|刻|(?i:ticks?))", "时间快进$1刻"),
            new Form("(?:快进|跳过|直接过掉|过掉)(?:完整的)?半个?(?:游戏|(?i:mc))日", "时间增加12000刻"),
            new Form("(?:快进|跳过|直接过掉)(?:完整的)?一(?:整|个)?(?:游戏|(?i:mc))日", "时间增加24000刻"),
            new Form("(?:我想|我要求|我要)?(?:接下来|从现在起|未来|现在接下来|现实时间)"+DURATION+"(?:内)?(?:都|全|一直)?(?:保持|是|要|为|变成|变为|设为|下)?(?:普通的)?(下雨|雨天|晴天|雷雨|雷暴|雷雨天|晴|雨)", "天气设置成$3，持续$1$2"),
            new Form("(?:别再下|不要再下|停止下|停下|结束|让)(?:雪|雨雪)(?:了|停下|停|停止|停下来)", "把天气改成晴天"),
            new Form("(?:先|给我)?(?:来|下)(?:一?点|一场)?(?:普通的?)?(?:雨|雨天),别打雷", "把天气改成雨天"),
            // The switch is distinct from the system it locks.
            new Form(ACTION+"(?:把|将)?(?:我|我自己)?(?:下次|以后|今后)?的?(?:个人)?(?:出生点|复活点|重生点|重生位置|出生位置|复活位置)(?:设置到|改到|挪到|搬到|设置在|换到|设为|改成|定在|放在|移到|设在|记录成|定为|设成)(?:我)?(?:这里|这儿|脚下|这个地方|现在的位置|这个点|当前所在位置|现在站的地方)", "把我的重生点设在这里"),
            new Form(ACTION+"(?:把|将)?(?:我|我自己)(?:下次|以后|今后)?的?(?:个人)?(?:出生点|复活点|重生点|重生位置|出生位置|复活位置)(?:设置到|改到|挪到|搬到|设置在|换到|设为|改成|定在|放在|移到|设在|记录成|定为|设成)"+XYZ+POS, "把我的重生点设在 $1"),
            new Form(ACTION+"(?:让我|使我|我)(?:下次|以后|今后|下回)?(?:死了|死亡后|死后|死亡时|死掉后)?(?:就在|在|从|就从)"+XYZ+POS+"(?:这里|那里|这个点|这个位置|这个地方)?(?:重生|复活)", "把我的重生点设在 $1"),
            new Form(ACTION+"(?:请)?(?:把|将)?"+XYZ+POS+"(?:设为|定为|设成|设置成|定成|设置为)我(?:的|下次|下一次)?(?:重生点|出生点|复活点|复活的地方|重生的位置|复活的位置)", "把我的重生点设在 $1"),
            new Form(ACTION+"(?:我想当个|我需要切到|我切|我的模式改成|我想用|想用|帮我改成|我想切到|让我进入|把我的游戏模式设为)(生存|创造|冒险|旁观者?)(?:模式|模式的玩家)?(?:,只改我|,其他人不动|,给我换一下)?", "把我切换到$1模式"),
            new Form(ACTION+"(?:给我|直接)?(?:把|将)?(?:全服|世界|游戏)?难度(?:给我)?(?:改到|调为|拉到|设为|改成|改|调到|调整为|设置为|换成|切到)(简单|普通|困难|和平)(?:难度)?", "设置难度为$1"),
            new Form(ACTION+"(?:给我|请给我|我需要|我想要|我还需要|我要|帮我加|给我加|给我来|给我上)"+LENGTH+"的?([\\p{IsHan}]{2,7}?)"+N+"级", "给我$3级$2，持续$1", -2),
            new Form("(?:让|把|请让|请把)?(?:日月|日夜|太阳和月亮|太阳|时间|昼夜)(?:都)?(?:停在当前的?位置|停在现在的?位置|暂停转动|停止转动|别再走了|别动了|停下来|固定不动)(?:,把昼夜循环关了)?", "关闭昼夜循环"),
            new Form("(?:请)?(?:让|使|把)?(?:太阳和月亮|日月|日夜|白天黑夜|昼夜|时间)(?:继续|正常|恢复|重新|再次)(?:轮换|轮转|交替|交替变化|转起来|转动|运转|流逝|往前走)", "开启昼夜循环"),
            new Form("(?:把|让|给我把)?(?:昼夜|日夜)(?:交替|循环|自动轮换|自动轮转|自动交替)(?:再|重新)?(?:给我)?(?:打开|开了|开启|启用|恢复|恢复正常)", "开启昼夜循环"),
            new Form("(?:把|让)?天气(?:给我)?(?:锁一下|锁死|保持不变|持续不变|一直不变|不要自动变化|就一直保持现在这样|固定住|保持现状)", "关闭天气循环"),
            new Form("(?:禁止|取消|不要|停用|不许|停止)(?:自动切换天气|天气自动变化|天气自行变换|自动变天)", "关闭天气循环"),
            new Form("(?:把|让)?天气(?:别固定了|别锁定了|别锁住了|解除固定|别锁着了|不要锁住)(?:,让它(?:随机|自然|正常|自动)变化)?", "开启天气循环"),
            new Form("(?:让|让大家|让全服|让玩家|让所有人)?(?:人死了|死后|死亡后|玩家死后|玩家死亡后)(?:背包|东西|物品|装备)(?:都)?(?:还在身上|还在|不丢|保留)", "开启死亡不掉落"),
            new Form("(?:禁止|不允许)(?:玩家)?(?:死亡时|死后|死亡后|死了)(?:掉东西|掉落物品|掉落装备|掉落)", "开启死亡不掉落"),
            new Form("(?:关了|关闭|关掉|禁用|取消|不要)(?:死亡|死后|死亡后)?(?:保背包|保留物品栏|保留背包)(?:了)?", "关闭死亡不掉落"),
            new Form("(?:改成|恢复|改回|设成|开启|打开)?(?:人死了|死了|死亡时|死后|死亡后)(?:东西会掉地上|爆装备|不保留物品栏|掉东西|会掉物品|掉装备)(?:的设定|的规则)?", "关闭死亡不掉落"),
            new Form("(?:我也要|我切|我想进|我改玩|就改我一个人,调到|把我切成|把我调到|给我切成|让我切到)(创造|冒险|生存|旁观者?)(?:模式|玩家)?(?:了,切一下|看一眼)?", "把我切换到$1模式"),
            new Form("(?:想玩|我要玩|我想玩|全服难度换|难度就用|难度换|调为|难度改)(和平|简单|普通|困难)(?:,改一下难度|难度)?", "设置难度为$1"),
            new Form("(?:给我|帮我)(?:清空|清除|洗掉)(?:身上的?)?(?:所有|全部)(?:药水)?(?:状态|效果)(?:,好的坏的都清|,负面的正面的都清|,正面负面全清)?", "清空我身上的所有效果"),
            new Form("(?:给我|我想要)(?:加|来|上)?一个持续"+DURATION+"的([\\p{IsHan}]{2,6})"+N+"级", "给我$4级$3，持续$1$2", -3),
            new Form("(?:帮|给|替|把)"+PLAYER+"(?:的)?(?:把)?经验等级(?:减|扣|降|降低|扣掉|下调)"+N+"级", "扣除玩家$1的经验$2级"),
            new Form("(?:请|麻烦)?(?:设置|设定|修改|调整)"+PLAYER+"的?经验等级(?:到|为|成)"+N+"(?:级)?", "把玩家$1的经验等级设为$2级")
    };

    private static final Pattern FUSED = Pattern.compile("[a-zA-Z_][0-9]+(?:个|份|块|张|根|支|颗|组)");
    private static final Pattern INTRO = Pattern.compile("^就麻烦你");
    static String rewrite(String request, SlotLexicon lexicon) {
        String s = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        s = INTRO.matcher(s).replaceFirst("");
        s = SpokenEnvelope.trim(EDGE.matcher(s).replaceFirst("")).trim();
        if (!SIMPLE.matcher(s).matches()) return null;
        // Splitting a number from an attached player suffix would turn "Fox54"
        // into a grant of four things to Fox5. Reject all such ambiguous forms.
        boolean fused = FUSED.matcher(s).find();
        for (Form form : FORMS) {
            Matcher m = form.pattern.matcher(s);
            if (m.matches()) {
                if (form.noun != 0) {
                    // The WHOLE noun must resolve to the requested slot, not just
                    // a known prefix inside a different request (e.g. a loan).
                    SlotLexicon.Entry entry = lexicon.byId(m.group(Math.abs(form.noun)));
                    if (entry == null || (form.noun > 0 ? entry.item : entry.effect) == null) return null;
                }
                String candidate = m.replaceFirst(form.text);
                if (candidate.contains("，持续")) {
                    candidate = TimeExpressions.normalize(candidate);
                    if (candidate == null) return null;
                }
                if (fused && (candidate.startsWith("给玩家 ") || candidate.startsWith("发给"))) return null;
                if (!candidate.equals(request)) return candidate;
            }
        }
        return null;
    }
}

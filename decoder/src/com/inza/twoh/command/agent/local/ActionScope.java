package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Cross-check a proposed single action against the original unsegmented request. */
final class ActionScope {
    private ActionScope() {}

    // A relational reference is not an implicit reference to the caster.
    private static final Pattern PERSON = Pattern.compile(
            "(?:我(?:的)?|那(?:个|位|名)?|这(?:个|位|名))"
            + "(?:堂|表|亲|亲生|小|副|大|前|老|新)?(?:哥哥?|弟弟?|妹妹?|姐姐?|爸爸?|妈妈?|家人|兄弟|儿子|女儿|对象|同学|搭档|熟人|[男女战网好基队损挚盟室舍牌学球]友|[男女好]?朋友|同伴|同桌|同事|伙伴|新手|新人|萌新|建筑师|家伙|徒弟|师傅|师父|搭子|邻居|队长|队员|跟班|助手|教练|同伙|盟主|团长|管理员|同盟)"
            + "(?:的|那边|这边|本人|手|要|想|先|直接|模式|游戏|用|得|进|开|来|称|换|变|切|改|调|给|收|拿|加|减|去|[零一二两三四五六七八九十百0-9]|上|下|变成|转|设|发|学|传|当前|重生|复活|身上|获得|[。！!]|$)"
            + "|(?:我|昨天|之前|刚才).{0,8}(?:认识|带|组队|碰见|遇见|邀请)的(?:那个|那位)?(?:玩家|人|朋友|新人|队友)"
            + "|(?:新来|刚来|刚上线|刚进服|刚加入)的(?:玩家|那个|那位|那个人)|(?:他|她)(?:的)?(?:游戏)?模式");
    private static final Pattern OTHER_RULESET = Pattern.compile(
            "(?:塔防|无敌|超能|超级|无限|极限|特殊|自定义|随机|职业|飞行|无尽|加强|高级|困难|冒险家|战斗)(?:版的?|的)?(?:生存|创造|冒险|旁观)(?:游戏)?模式"
            + "|(?:彩虹|酸|血|魔法|流星|火焰|箭|钻石|岩浆|陨石|金钱|宝石|物品|金币)雨(?:天|天气|模式)?");
    private static final String MOMENT = "(?:白天|日出|日落|黄昏|傍晚|清晨|中午|正午|黑夜|晚上|半夜|夜晚|午夜|黎明)";
    private static final String SKY = "(?:天气|晴天|下雨|雨天|降雨|普通雨|雷雨|雷暴|暴雨|打雷)";
    private static final Pattern BOTH = Pattern.compile(
            MOMENT+"(?:和|,|再|加上?|搭?配|配上|同时|还有|伴随|外加){1,3}"+SKY
            + "|"+SKY+"(?:和|,|再|加上?|搭?配|配上|同时|还有|伴随|外加){1,3}"+MOMENT);
    private static final Pattern REVERT = Pattern.compile(
            "(?:取消|撤销|还原|撤回|恢复|回到|改回|调回)(?:到|掉|至|成|回)?(?:我)?(?:刚进服|刚上线|刚登录|刚进游戏|刚开局|前一|上一|之前那|上次|先前|原先|那一|那次)"
            + "|(?:那次|上次|先前|上一局|上一场|刚进服|刚才那条)[^,，。！!]{0,20}(?:还原|恢复|退回去|撤销|撤回|返回原样|时的$|时的状态)"
            + "|(?:下线|离开|离线|下服|登出|用完|玩完|结束|打完|完事|开局|复活|进服)(?:时|之后|以后|后|了)?(?:再|就|要|自动|帮我|给我){0,3}(?:改回|换回|变回|切回|恢复|复原|还原|收回|调回|调成|改成|变成|切到)");
    private static final Pattern SCHEDULED = Pattern.compile(
            "(?:我|他|她|下次|下一次|等我)?(?:死了|死亡|挂了|挂掉|复活|重生|上线|进服|下线|离开)(?:了|时|后|之后|以后)?(?:再|再去|才|才去)(?:给|改|调|设|把|将|挪|移动|帮|切|换|刷|召|传)"
            + "|只(?:在|管|限|针对|用于|算|生效)(?:这|本|一|下|下一)(?:次|局|场|轮)(?:死亡|复活|重生|有效|生效|有用)"
            + "|(?:每当|每次|只要|一旦|以后|往后|将来|之后).{0,24}(?:自动给|自动把|自动扣|自动加|就给|就扣|就加|就把|就召唤|就执行|就触发)"
            + "|(?<!刚)(?<!刚刚)(?:下线|上线|下服|登出|进服|进入下界|进地狱|进末地|到主世界|死后|复活)(?:时|以后|之后|后)?[,，]?(?:自动|就自动|再给我|就帮我)");
    private static final Pattern EXTRA_COST = Pattern.compile(
            "收费|付费|按.{0,8}计费|代扣|扣费|自动扣除|作为代价|作为报酬|扣除相应|付出代价"
            + "|(?:原有|原来|之前|已有)的?(?:附魔|魔咒)(?:全部|全|都|也)?(?:覆盖|替代|换掉|去掉|抹掉|删除|清除|保留|移除)"
            + "|改名为|重命名|(?:名字|物品名|名称|附魔名|颜色)(?:给我|也|都)?(?:换成|改成|设成|改为|设为)");
    private static final Pattern SIGNED = Pattern.compile("[-−负] *[0-9]");
    static boolean nonImmediate(String text) {
        return REVERT.matcher(text).find() || SCHEDULED.matcher(text).find()
                || has(text,"为啥","为什么会","为啥会","怎么又","为何会","什么原因");
    }
    static boolean covers(String text,String output) {
        if (output.contains(" @s") && PERSON.matcher(text).find()) return false;
        if (output.startsWith("weather ") || output.startsWith("time ") || output.startsWith("gamemode ")
                || output.startsWith("gamerule ") || output.startsWith("difficulty ")) {
            if (OTHER_RULESET.matcher(text).find() || BOTH.matcher(text).find()) return false;
        }
        if (output.startsWith("give ") || output.startsWith("enchant ") || output.startsWith("effect ")) {
            if (EXTRA_COST.matcher(text).find()) return false;
        }
        // Negative scalar slots are not coordinates. Never strip a signed
        // count/duration to turn it into a positive one.
        return output.startsWith("tp ") || output.startsWith("spawnpoint ") || output.startsWith("summon ")
                || !SIGNED.matcher(text).find();
    }
}

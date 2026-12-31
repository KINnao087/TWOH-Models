package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Semantic constraints shared by old decoders and the two directive heads. */
final class ExperienceOperand {
    private ExperienceOperand() {}
    private static final Pattern FIELD=Pattern.compile(
            "(?:我|玩家|[A-Za-z_][A-Za-z_0-9]{0,15})的(?!人(?:本|手头|的|这|目前|当前|现|剩|原|身上))([\\p{IsHan}]{1,10}?)(?:等级|经验)");
    private static final Pattern VANILLA=Pattern.compile(
            "(?:经验(?:条|栏)(?:上|里|中)(?:面|那个|那一格|那条)?的?|绿条上(?:面)?的|游戏里(?:的)?|人物的|原版的|当前|目前|现在|原来|身上|剩余|本级|这级|本次|当前级|当前这级|这一级|这一级的|级内|手上|玩家|人物|角色|绿条|游戏|手头|主|个人|现有|经验|等级|升级|总|新|初始|新手|号|账户|已有|全部|所有|正常|普通|原版|基础|头上|经验条|进度条|整|实际|点数|等级内|等级中|当前等级的){1,4}");
    private static final Pattern SECONDARY=Pattern.compile(
            "(?:专精|专长|技能|称号|熟练度|职业|替身|体力|信仰|势力|阵营|公会|角色属性|声望|宠物|法术|刀法|魔力|战力|技术|天赋)(?:加成|熟练度|进度|升级|角色|的|总)?(?:等级|级别|经验)"
            + "|(?:[\\p{IsHan}]{1,6}的)?(?:经验|等级)(?:倍率|价格|掉落|专精|加成|削减率|恢复率|获取速度|上限)|(?:的|把)[\\p{IsHan}]{2,9}升级经验");
    private static final Pattern ANCHOR=Pattern.compile(
            "(?:按照|照着|按|以)[零一二三四五六七八九十百千两0-9N]+(?:个)?(?:点|级)(?:的经验|经验值|经验)?(?:来|去)?(?:改|填|调|设|定)"
            + "|(?:经验等级|经验级别|级别|等级|经验值)弄成|(?:补|升|提高|提升|增加|减少|降低|加|降|减|调|设|保持|固定|换|校正|校准|恢复|回)(?:为|成|到|至|在|(?<!加)回)(?:刚好|正好|整)?[零一二三四五六七八九十百千两0-9N]+(?:个)?(?:点|级)"
            + "|(?:用|以)[零一二三四五六七八九十百千两0-9N]+级经验(?:参加|开始|进|出场)|(?:参加|进入)[^,]{1,12}用[零一二三四五六七八九十百千两0-9N]+级经验"
            + "|(?:本级|当前级|这一级|级内)(?:的)?经验(?:点数|值|条)?(?:校正|保持|换|固定|填|是|设|改|调)");
    // A mention of the XP bar in a different clause cannot supply the
    // missing unit of an unqualified amount ("经验改成5").
    private static final Pattern NO_UNIT=Pattern.compile(
            "(?<!级内)(?<!本级)(?<!等级的)经验(?:直接)?(?:改|调|设|加|弄)(?:成|到|至|为)[零一二三四五六七八九十百千两0-9N]+(?:吧|啊|啦)?(?:$|[,。!])");
    // No XP opcode consults a different player's balance, transfers
    // currency, or computes points remaining to cross a level boundary.
    private static final String QTY="[零〇两一二三四五六七八九十百千万0-9]+";
    private static final Pattern TRANSACTION=Pattern.compile(
            "(?:转账|转移|转给|转去|转到|分给|挪给|挪到|划拨|划过去|分摊|平分|瓜分|均分|过户)"
            + "|(?:挪|转|划|拨|分|抽|取|搬)(?:出|走|过去|过来)?"+QTY+"(?:个)?(?:点|级)(?:的?经验(?:值|点数)?)?(?:给|去|至|到|给到)"
            + "|(?:拿走|抽走|扣走|扣掉|从|取走|挪走|收走|减掉)(?:我|他|她|玩家|[a-zA-Z_][a-zA-Z_0-9]{0,15})[^,。!?]{1,17}(?:给|转|奖|补|加)(?:到)?(?:我|他|她|玩家|[a-zA-Z_])");
    private static final Pattern THRESHOLD=Pattern.compile(
            "(?:足够|够|足以|只差|(?:刚好|恰好|正好|补到|增到|涨到|加到|达到|升到|只)(?:能|可以))(?:让|使|给|再|直接|刚好|够|我|他|她|[a-zA-Z_][a-zA-Z0-9_]{0,15}+){0,4}(?:升级|升到?"+QTY+"级|到下一级)"
            + "|(?:升级|升到?"+QTY+"级|下一级)(?:还|所|要|时)?(?:需要|差|缺|所需|得用)");
    private static final Pattern LOSS=Pattern.compile(
            "(?:抽走|抽掉|抽出|抽取|往下压|向下压|下扣|扣回|收取|征收|罚没|扣取|没收|收走|扣走|收回|扣款|划走|划掉|扣去|扣除|剪掉|削掉|扣下|减去|降低|砍去|退去|拿走|扣掉|扣回|减少|罚掉)"
            + "|(?:从|把)(?:我|[a-zA-Z_0-9]+|玩家)[^,]{0,20}(?:收|扣|拿|减|罚|取|抽)[零一二三四五六七八九十百千两0-9N]|(?:比当前|比现在|较原来)(?:等级)?低");
    private static final Pattern EARN=Pattern.compile(
            "赚取|[奖励发]放|奖励|给付|支付给|补贴|补发|划给|结算|补偿|奖给|酬劳|报酬|发薪|发工资|添上|增加|额外给|提高了|升上去|奖[零一二三四五六七八九十百千两0-9N]");

    static boolean nonPlayer(String raw) {
        if (SECONDARY.matcher(raw).find()) return true;
        Matcher m=FIELD.matcher(raw);
        while (m.find()) {
            String name=m.group(1);
            if (VANILLA.matcher(name).matches() || has(name,"点","级","直接","加","改","设","调","拿","补","扣","给","奖励","增加","减少","来","差","够","掉","升到","涨","发","要","下","还有")) continue;
            return true;
        }
        return false;
    }
    static boolean absolute(String s) {return ANCHOR.matcher(s).find();}
    static boolean debit(String s) {return LOSS.matcher(s).find();}
    static boolean credit(String s) {return EARN.matcher(s).find();}
    // 'set points' changes the current level's progress bar, not
    // the player's cumulative experience across multiple levels.
    private static final Pattern TOTAL=Pattern.compile(
            "(?:累计|累积|总计|总共|累加|合计|跨等级|所有等级的|全部等级的|各级的)(?:的|所有|全部|总共|全部等级的|总){0,3}经验"
            + "|总经验(?:总数|值|点数|量|点)?(?:设|调|改|定|变|换|置|填|为|弄|等于)"
            + "|(?:经验|经验值)(?:的)?(?:总量|总和|总数|累计值|总点数|总值)");
    private static final Pattern RECEIVE=Pattern.compile(
            "(?:我|咱)(?:(?:还|想|要|再|打算|准备|来|需要|可以|得){1,4}收(?:到|下|取)?|收(?:到|下))"+QTY+"(?:级|点)");
    // Argument order matters: accepting a payment and being charged
    // cannot license the same sign. This check can only reject a plan.
    private static final Pattern CHARGE=Pattern.compile(
            "(?<!接)(?<!吸)(?<!回)收(?:我|咱)(?:的|本人|自己|这边|一共|总共|整整|合计|共|算上){0,3}"+QTY+"(?:级|点)");
    static boolean opposed(String raw,String command) {
        String s=raw.replace(" ","");
        return command.contains(" -") ? RECEIVE.matcher(s).find() : CHARGE.matcher(s).find();
    }
    static boolean agrees(String s,String command) {
        if (command.startsWith("experience set ") && TOTAL.matcher(s).find()
                || opposed(s,command)) return false;
        if (nonPlayer(s) || NO_UNIT.matcher(s).find()
                || TRANSACTION.matcher(s).find() || THRESHOLD.matcher(s).find()) return false;
        boolean set=command.startsWith("experience set "),negative=command.contains(" -");
        if (absolute(s)) return set;
        if (debit(s)) return negative && !set;
        if (credit(s) && !has(s,"扣","减","罚","损失","下调","下降","收走","收回","降","设置","改成","设为","调成","更改为","固定","经验设","直接填","重置")) return !set && !negative;
        return true;
    }
}

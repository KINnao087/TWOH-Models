package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Arguments which cannot safely be reduced to a single local command. */
final class RequestQualifiers {
    private RequestQualifiers() {}

    private static final Pattern UNDO = Pattern.compile(
            "回滚|提示是|提示为|提示里|原话|复读|照抄|逐字|稍后再|(?:^|,)(?:一会儿?|等会儿?)(?:给|请|帮|再|把|改|让|为)|退还给|退回去|还回去|收回刚|退货|作废[了吧啊。!]*$|撤销(?:上|前|刚|先前|之前|刚刚|那|这)|把.{0,18}撤回来|"
            + "(?:还原|恢复|改回|变回|回到).{0,18}(?:当初|先前|之前|上次|上一场|上场|上[一]?轮|以前|原先|原本|赛前|开局前).{0,6}(?:样子|状态|情况|设置|配置|那样|那个|一样)");
    private static final Pattern SELECTOR = Pattern.compile(
            "(?:里的|内的|区的|旁的|旁边的|附近的|周围的|场上的|范围内|区域里|在场的|这一队的|那组的)(?:每个|所有|全部|那几个)?(?:观众|队员|新人|队友|玩家|成员|人们)"
            + "|(?:玩家|观众|新人|新手|队友|队员|成员|参与者)(?:们|各|全体|人手|每人|都要)"
            + "|观众的(?:个人)?(?:重生点|复活点)|统一(?:设|给|调|切|换)到");
    private static final Pattern TRIGGER = Pattern.compile(
            "(?:碰到|遇到|触发|撞到|踩到|接触|接近|挨着|快到|到了)(?:了|有)?(?:障碍物|方块|墙|水|怪|人|岩浆|地面|边界|空气|树|玩家|目标)(?:时|后|以后|就|为止|才|再)"
            + "|(?:为|给|帮).{1,8}(?:做|写|设计|造|加|制作)(?:一|个|一个|种|套)?(?:被动|主动技能|专属技能|替身能力|被动技能|技能槽)"
            + "|(?:被动|技能|能力).{0,6}(?:触发|冷却|变强|升级|生效)");
    // This check must run before isolating the active clause: a withdrawal
    // applies to the whole turn, even if the imperative was unambiguous.
    private static final Pattern WITHDRAWN = Pattern.compile(
            "(?:不要|不用|别|请勿)(?:真的?|实际|照着|按这(?:条|句))(?:执行|操作|做|弄|发|改|动|生效)|(?:这条|这句|上句|这次|此条)(?:指令|操作)?(?:不要|不必|不许|不应|不)(?:执行|生效|算数|作数)"
            + "|(?:取消的是|撤回的是)(?:这|该|上)(?:一)?(?:条|句|次)|算(?:我)?(?:没说|没提|没发)|不(?:弄|刷|改|做|跑|召唤|执行)了|不要了(?:吧|哈|啊)?[。!！]*$|纯打听|只是打听|只想问问"
            + "|[，,。!！;；]接下来(?:再|就|还|请|帮我)?(?:清|把|给|发|送|拿|补|杀|调|让|改|设|开|关|传|召|刷|切|结束|停止|取消|加|建|铺)");
    static boolean fixedVeto(String s) {
        s=s.replace(" ","");
        return WITHDRAWN.matcher(s).find() || TRIGGER.matcher(s).find() || SELECTOR.matcher(s).find();
    }
    static boolean unsupported(String s) {
        return unsupported(s,false);
    }
    static boolean unsupported(String s, boolean observation) {
        return ExecutionScope.blocked(s,observation) || SpeechCommitment.withheld(s) || ActionScope.nonImmediate(s) || WITHDRAWN.matcher(s).find() || UNDO.matcher(s).find() || TRIGGER.matcher(s).find() || SELECTOR.matcher(s).find();
    }

    // Check vague tool names against the same offline compatibility table as
    // full item IDs. The representative material is never sent to Minecraft.
    private static final String[][] TOOL = {
        {"diamond_shovel","铲","锹"}, {"diamond_axe","斧"}, {"diamond_pickaxe","镐"},
        {"diamond_hoe","锄"}, {"diamond_sword","剑"}, {"crossbow","弩"},
        {"diamond_boots","靴"}, {"diamond_leggings","护腿"}, {"diamond_chestplate","胸甲"},
        {"diamond_helmet","头盔"}, {"trident","三叉戟"}, {"fishing_rod","钓竿","鱼竿"},
        {"shield","盾牌"},{"elytra","鞘翅"}
    };
    static boolean compatible(String s,String value,IntentModel model) {
        int start=value.indexOf("minecraft:");
        if (start<0) return false;
        String id=value.substring(start+10,value.lastIndexOf(' '));
        // The word "剑" in a book or build description isn't a target.
        for (String[] family:TOOL) {
            for(int i=1;i<family.length;i++) {
                if (s.contains(family[i]) && !model.canEnchant(family[0],id)) return false;
            }
        }
        return !has(s,"弓") || has(s,"弩") || model.canEnchant("bow",id);
    }
    static boolean forBow(String s) {
        return has(s,"弓","镐","斧","锹","铲","锄","剑","弩","三叉戟","钓竿","胸甲","头盔","靴子") && s.contains("力量") && has(s,"拿","附","手上","手中","主手","手里","握","弓上","给弓")
                && !has(s,"秒","分钟","小时","药水","药效","状态","给我自己","力量效果","力量增益");
    }
}

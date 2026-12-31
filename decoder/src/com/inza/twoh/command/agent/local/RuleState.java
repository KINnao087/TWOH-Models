package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Map natural toggle operands to the polarity of Minecraft's *positive* gamerules. */
final class RuleState {
    private RuleState() {}

    private static final Pattern START = Pattern.compile(
            "(?i:true)|开上|开一下|请开|勾上|打勾|勾选|打开|开启|启用|开(?:下|了|着|一下|起来|通|吧|昼夜|日夜|天气|死亡|自动|自然|保留)|开$|恢复|重新开始|[成为是填]真|[成为是]开|允许|继续|重新启");
    private static final Pattern STOP = Pattern.compile(
            "(?i:false)|失效|勾(?:给我)?去掉|取消勾选|去掉勾|关|禁了|给禁|禁掉|禁用|停用|取消|禁止|停止|停了|停一停|停N停|停下|暂停|别让|不让|不再|别再|[为到成填]假|停掉|别开|不准|不要|移除|撤下");
    private static final Pattern LOCK = Pattern.compile("锁|暂停|固定|冻结|静止|停止");
    private static final Pattern UNLOCK = Pattern.compile("解锁|解冻|(?:别|不要|不用|不再|不需要|无需|不必)(?:再|一直|继续|总是|老是|长时间)?(?:锁着|锁定|固定|锁住|冻结)|关(?=(?:游戏的?|世界的?|这个世界的?|当前的?|自动的?)?(?:日夜|天色|时间|昼夜|天气|日月)).{0,8}(?:锁|冻结|固定)|(?:关一下|关掉|暂停|关上|请关|关了|关下|不再|关闭|解开|解除|取消|撤销|撤掉|关掉|关闭|禁用|停用|去掉|撤下|别再|移除|停止|放开|停掉).{0,11}(?:锁|固定|冻结|暂停)|(?:锁|暂停|固定|冻结).{0,12}(?:解除|解开|关|取消|禁用|停用|撤掉|去掉|开了锁)");
    private static final Pattern RUN = Pattern.compile(
            "(?:正常|自然|自动|自己|重新|随机|恢复|继续|开始|照常|照旧|正常地|自然地|自己能|能够|自由)(?:往前|再|开始|地)?(?:流|走|动|变|转|轮|交替|前进|更替|运转|换)|流动起来|自然变化|跟着游戏变化|跟着时间变|允许更替|恢复正常|正常循环|变换起来");
    private static final Pattern HOLD = Pattern.compile("一直保持|静止|定住|不流|不走|不动|不再动|别走|别动|别变|不变|停下|停在|停住|定在|保持现在|保持原样|保持不变|保持下去|保持在|维持在|别再动|不许动|不再变化");
    private static final Pattern RETAIN = Pattern.compile(
            "留住|留在背包|留在包里|不掉|别掉|别再掉|保留|不丢|别丢|留下|不清空|不消失|不损失|不爆|不散落|不会掉|不再掉|不再丢|不会再掉|不要掉|不让掉");
    private static final Pattern LOSE = Pattern.compile(
            "掉(?:落|东西|背包|装备|物品|出来)|丢(?:失|东西|背包|装备|物品)|爆出来|照常掉|恢复掉|往地上掉|就掉|会掉|要掉|都掉|该掉|应该掉|正常掉");
    private static final Pattern NEGATE_RETAIN = Pattern.compile(
            "(?:不|别|不会|禁止|不要|不用|不能|不再|不会再|不要再|别再|不能再|不准)(?:去|给我)?(?:保留|留住|留下)|(?:取消|关闭|停用|禁用|关掉)(?:死亡|死后|死了|背包|物品|时|后|自动){0,4}(?:不掉|保留)");
    private static final Pattern REPLACE = Pattern.compile(
            "改成|改为|变成|设成|设为|换成|切成|调成|调为|改回|恢复成|变回");
    private static final Pattern EXPLICIT=Pattern.compile(
            "(?:改|变|设|设置|调|切换|换)(?:成|为|到)(?:(?i:true|false)|打开|开启|启用|关(?:闭)?|禁用|开|真|假)(?:吧|了)?(?:$|[,!。])");
    private static final Pattern BOTH = Pattern.compile("再锁|再解|再关|再开|再把|再设|再停|先.{0,12}再|然后|接着|同时|或者|还是要|的话|如果|当.{0,8}时|过后|生效后");

    // null means there is insufficient evidence, not that the rule should be disabled.
    static Boolean resolve(String s,boolean inventory) {
        s=IntentRepair.toggle(s).replace("开关","选项");
        // A description like "the sky has been locked for ages" is
        // evidence of the old state, not the requested state.
        // A list of possible old values does not describe the
        // direction of a subsequent explicit change ("...on or off").
        int pivot=s.lastIndexOf("现在");
        if (pivot>2 && s.substring(0,pivot).contains("还是")) {
            String tail=s.substring(pivot+2);
            if (has(tail,"昼夜","日夜","时间","天气","死亡","死后") &&
                    (LOCK.matcher(tail).find() || START.matcher(tail).find() || STOP.matcher(tail).find()))
                s=tail;
        }
        int comma=s.lastIndexOf(',');
        if (comma>0) {
            String last=s.substring(comma+1);
            if (has(last,"循环","自动变化","自动更替","自动推进","自然天气变化","自动切换","正常流动","正常的昼夜","昼夜更替","日夜更替","自然流逝","重新流动","死不掉","死亡","死后","天气冻结","交替")
                    && (START.matcher(last).find() || STOP.matcher(last).find())
                    && !has(last,"之后","接着","然后","再把","再改","再开","再关")) s=last;
        }
        if (BOTH.matcher(s.replace("别再锁","解除锁").replace("不要再锁","解除锁")).find()) return null;
        if (inventory && (comma=s.lastIndexOf(','))>0) {
            String first=s.substring(0,comma),last=s.substring(comma+1);
            if (has(first,"玩法","太轻松","太难了","喜欢","我想拍","上次","我想试试") && has(last,"死","挂了","复活")) s=last;
            if (has(last,"玩法","太轻松","太难了","喜欢","我想拍","我想试试") && has(first,"死","挂了","复活")) s=first;
        }
        if (inventory) return inventory(s);
        if (has(s,"停止打开","停止开启","别打开","停止关闭","禁止开启","取消打开","禁止关闭","停止启用")) return null;
        if (has(s,"照常变化","照常运行","正常更替","重新流动","正常的昼夜变化","放开昼夜循环","放开日夜循环","放开天气循环","恢复随机","恢复自由","恢复自动","恢复正常流","恢复正常变","恢复自然流","恢复自然变") && !has(s,"关闭","停止","取消","不要恢复","别恢复","禁止")) return Boolean.TRUE;
        if (UNLOCK.matcher(s).find() || has(s,"恢复流动","恢复流逝","恢复自然变化")) return Boolean.TRUE;
        boolean locked=LOCK.matcher(s).find();
        boolean start=START.matcher(s).find(), stop=STOP.matcher(s).find();
        if (locked && !has(s,"恢复时间流","恢复天气变化","恢复昼夜交替")) return Boolean.FALSE;
        if (start!=stop) return start;
        if (start) return null;
        // The positive name of an option ("natural passage of time")
        // is not its value. Use the motion predicate only as a fallback
        // after resolving an explicit polarity in either word order.
        boolean run=RUN.matcher(s).find(), hold=HOLD.matcher(s).find();
        return run==hold ? null : Boolean.valueOf(run);
    }

    private static Boolean inventory(String s) {
        // The possessive is the state, not its polarity. Keep it when only
        // the new switch position follows "改成".
        s=s.replace("不要再留着","不保留").replace("别再让人带着装备复活","死亡不掉落关闭");
        // Do not take a narrative about dropped items for the operand
        // of an explicit switch assignment in the preceding clause.
        if (s.indexOf(',')>=0) {
            for (String clause:s.split(",")) {
                if (EXPLICIT.matcher(clause).find() && (RETAIN.matcher(clause).find() || LOSE.matcher(clause).find())) {
                    s=clause;
                    break;
                }
            }
        }
        String[] parts=REPLACE.split(s);
        if (parts.length==2 && (RETAIN.matcher(parts[1]).find() || LOSE.matcher(parts[1]).find())) s=parts[1];
        if (NEGATE_RETAIN.matcher(s).find()) return Boolean.FALSE;
        boolean retain=RETAIN.matcher(s).find();
        boolean lose=LOSE.matcher(s).find();
        if (!retain && !lose) return null;
        String op=s.replace("不要掉","不掉").replace("别再掉","不掉").replace("不会再掉","不掉")
                .replace("不再丢","不丢").replace("不再掉","不掉");
        boolean stop=STOP.matcher(op).find(), start=START.matcher(op).find();
        if (stop && start) return null;
        return retain!=stop;
    }
}

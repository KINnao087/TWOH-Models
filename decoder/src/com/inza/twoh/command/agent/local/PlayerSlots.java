package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/** Player-bound updates. Both the operation and its unit must agree with the trained head. */
final class PlayerSlots {
    private PlayerSlots() {}
    private static final Pattern XP_UNIT = Pattern.compile("N点(?![钟半])|N个经验点|N级|经验(?:等级|点数|条|值|级别)");
    private static final Pattern CREDIT = Pattern.compile("赏|多算|添|加|凑上|涨|提N级|上调|向上调|拉高|高N|奖|结算|补|奖励|返还|升(?!到|成|级到)|提[升高]|多给|多发|发|额外|多拿|再给|给|赠|送|来|领|算到|算入|还差");
    private static final Pattern DEBIT = Pattern.compile("抽走|抽掉|抽出|抽取|往下压|向下压|扣|减|罚|砍|交回|交还|收走|向下调|倒退|收P|收我|收N点|降低|降[下低级我P]|下调|剥夺|撤掉|撤回|收回|拿走|抵掉|掉落N级|掉N|拿掉|去掉|削去|倒扣|退回|失去|降N|少N|比现在低|比当前低|往下(?:降|调|减)|退N|扣去");
    private static final Pattern FIXED = Pattern.compile(
            "(?<![铺架建假])设(?!备|施|计|想|法|立)|改作|改过去|换成N|校正|正好有|正好是|显示N|数值用|写入N|修正|到达N|等于N|设定|改到|改成|改为|补[到至成]N|数值为|数值是|调整[至为到成]|改下|调[成至到为回]|固定|直接填|填[成至到为]|定[在到为]|变[为到成]|重置|锁在|增加[到至]|减少[到至]|降低[到至]|提升[到至]|提高[到至]|升到|降到|加到N|减到N|升至|降至|拉到|跳到|变回|拉回|调回|改回|改至|刷到|弄到|弄成|变更为|回到N|按N级");
    private static final Pattern UNSUPPORTED_XP = Pattern.compile(
            "技能|等级上限|战斗等级|职业|段位|熟练|武器|铁匠|积分|计分|分数|血量|饱食|好感|成就|声望|法力|金币|经济|金币|金钱|余额|价格|价格|钱包|百分|进度条|耐久|生命|魔力|法术|现金|总经验|总共经验|附魔台等级|经验瓶|经验球|多退少补|附魔等级|存入|兑换|拿去换|每级|半级|一半|翻倍|N倍|转移|转给|交给|交易|P的N级给我|给我P");
    private static final Pattern OTHER_TARGET = Pattern.compile(
            "(?:P的|P那边|P那份|P身上|P现在的|P旁边|P这边).{0,15}(?:给我|换给我|挪给我|还我|转我)|(?:给|换|加|奖励|扣|减|罚)我.{0,12}(?:给P|到P|转P)|从P.{0,20}(?:给我|到我)|我.{0,4}(?:送|发|奖励)给P");
    private static final Pattern REMOVE = Pattern.compile(
            "清了|摘了|摘掉|全解|甩掉|全去|消去|停掉|停用|清掉|让.+失效|解(?:掉|除|一下|了|毒)|解S|清|去掉|去除|取消|移除|消掉|消除|删|抹|洗|驱散|驱除|拿掉|撤掉|摘掉|解除|掉了|消失|移走|关掉|退掉|退去|剥离|解除|治好|关了|扫掉|弄掉|清理|除掉|解除|解除|解开|拿走|重置|驱走|去一下|消一下|取消|解除|终止|结束|去S|解个|摆脱|消散|恢复正常");
    private static final Pattern APPLY = Pattern.compile(
            "授予|借|施加|加|给|来|上|安排|获得|赋|整|弄|搞|挂|开|套|施放|持续|保持|生效|要|需要|想|吃|时长|增添|用|激活|让|补|施予|设置|附上|放");
    private static final Pattern FOREIGN = Pattern.compile(
            "附魔|武器|生命值|饱食度|饱食条|经验值|药水瓶|药箭|箭矢|飞溅|喷溅|滞留|药水物品|背包|放在|放到地|物品栏|负面|正面|增益效果|减益效果|有害|有益|惩罚效果|粒子|视觉效果|画面|特效|发光的|提高速度|移动速度|飞行速度|挖掘速度|效果上限|冷却|叠加|其他人|其他玩家|最近的玩家|全场|多种|中途|中断|维持到|加满|满级|持续至|一次性药水");
    private static final Pattern ALL = Pattern.compile(
            "(?:所有|全部|全身|全都|一切|所有的|全部的|身上|现在的|当前的|身上的|药水|状态|一身|整身|身上带的|身上挂的|整个|身上的全部|身上所有的)?(?:状态|效果|药效|药水|I状态|I效果)");

    static LocalPlan experience(DirectiveSlots f, String action) {
        String s=f.text;
        if (has(s.substring(s.lastIndexOf(',')+1),"主手","附魔","锻造","经验保留") && !has(s.substring(s.lastIndexOf(',')+1),"用来附魔","拿去附魔","要附魔","学习附魔","好去附魔") || f.u.position!=null || f.numbers.size()!=1 || !XP_UNIT.matcher(s).find()
                || UNSUPPORTED_XP.matcher(s.substring(f.left(f.numbers.get(0).index))).find() || OTHER_TARGET.matcher(s).find()) return null;
        int pos=f.numbers.get(0).index;
        int n=f.numbers.get(0).value;
        boolean levels=action.endsWith("_LEVELS");
        boolean unit=f.at(pos+1,levels ? "级" : "点");
        if (!levels && f.at(pos+1,"个经验点")) unit=true;
        if (levels && f.at(pos+1,"个经验等级","个等级")) unit=true;
        if (!unit && !f.at(pos+1,"级","点","格","个","秒","分钟")) {
            unit=levels ? has(s,"经验等级","经验级别","等级值") : has(s,"经验点","经验值");
        }
        if (n>10000 || n<0 || !unit
                || !levels && !s.contains("经验") || f.at(pos+1,"点钟","点半","级的S","级的H","级S","级H")) return null;
        for (int i:f.indices) {
            String before=s.substring(f.left(i),i);
            if (i<pos && (has(before,"为","打算","需要用","用","拿","修理","准备","按","踩","测试","错") || f.at(i+1,"有功","有错","用完","课程","犯规","做完","跑错"))
                    && has(s.substring(i+1),"经验","N级","扣","发","减","等级","奖励")
                    && !has(before,"给我","传","送","召唤","刷","附魔","先","加上","拿到")) continue;
            if (i >= f.left(pos) || !f.clause(i).endsWith("了") && !has(f.clause(i),"不够","不了","差","不行","不小心","用不了")) return null;
        }
        int split = f.left(pos);
        // Keep trailing corrections ("多领了五级，扣掉") in scope.
        String op=s.substring(split);
        if (split>0 && !CREDIT.matcher(op).find() && !DEBIT.matcher(op).find() && !FIXED.matcher(op).find()) op=s;
        boolean debit=DEBIT.matcher(op).find() || ExperienceOperand.debit(op);
        boolean credit=CREDIT.matcher(op).find() || ExperienceOperand.credit(op);
        boolean set=has(op,"级替换","点替换","点覆盖原值","级覆盖原值","级覆盖原来","点覆盖原来") || FIXED.matcher(op).find() || ExperienceOperand.absolute(s) || ExecutionScope.assignsXP(s);
        if (set && debit && !has(op,"减到","降到","降至","减至","减少到","减少至","降低到","降低至")) return null;
        if (set && !action.startsWith("XP_SET_") || !set && action.startsWith("XP_SET_")
                || !set && !debit && !credit || n==0 && !set || !set && debit != action.startsWith("XP_SUB_")) return null;
        if (debit && has(op,"奖励","再加","加上","加N","增加","补发","返还","同时","交换","翻倍")) return null;
        return f.single(set ? "experience set" : "experience add", " " + (!set && debit ? -n : n) + (levels ? " levels" : " points"));
    }

    static LocalPlan effects(DirectiveSlots f, String action) {
        String s=f.text;
        boolean apply=action.equals("EFFECT");
        if (apply && RequestQualifiers.forBow(f.raw)) return null;
        boolean all=action.equals("CLEAR_EFFECTS");
        if (f.u.position!=null || FOREIGN.matcher(s).find() || OTHER_TARGET.matcher(s).find()) return null;
        if (apply && (!APPLY.matcher(s).find() || REMOVE.matcher(s.replace("解毒时间","时长")).find()) || !apply && !REMOVE.matcher(s).find()) return null;
        if (!apply && !all && f.from("全清","清空全部","清掉全部","所有状态","全部状态","效果都清","全都清","所有药效","全部药效")) return null;
        if (apply && f.from("头盔","胸甲","护腿","靴子","拿的","手拿","手里","手上","主手","附魔","装备上","护甲","武器","背包","建造模式")) return null;
        int idx=-1;
        String effect=null;
        for (int j=0; j<f.indices.length; j++) {
            int p=f.indices[j];
            SlotLexicon.Entry e=f.entry(j);
            if (e.item!=null && f.at(p+1,"课程","实验","测试","演示","教学","教程","验收","考核","机制","练习","模拟","比赛","面","演示","评测") && s.indexOf('S')>=0) continue;
            if ("potion".equals(e.item) && (!apply || f.at(p+1,"状态","效果"))) continue;
            if (p < s.indexOf(',') && (f.clause(p).startsWith("看看") || f.clause(p).startsWith("下水找") || f.clause(p).startsWith("模拟")) && s.indexOf('S',s.indexOf(','))>=0) continue;
            if (p<s.indexOf(',') && !f.directObject(p) && f.clause(p).endsWith("用")) continue;
            if (effect!=null || e.effect==null || e.enchant!=null && f.from("装备","弓","手里","主手","拿着")) return null;
            effect=e.effect;
            idx=p;
        }
        if ((effect==null) != all || all && !ALL.matcher(s).find()) return null;
        if (idx>0 && !f.before(idx,"级","N","点","层","阶","个","秒","秒钟","分钟","分","的","上","来","加","给","是","着","想","要","开","挂","施","取","掉","除","消","解","清","用","开个","去","P","我","他","她","有","效果","拿走","清空","清理","掉了",",","刷","下","强度","状态","来点","整","叠","无","让","取消","赋予","打","附","中","直接","现在","换","戴","获得","移走","时","正","先","份","道","发","施放","提供","维持","保持","激活","拥有","劳驾","把","将","套","挂着","加上","选","搭","试","清掉","体验","试试","下个","施个","安排","安排好","送","施予","补","去除","带","身上","身上的","带着","带的","消失","试下","变","给个","请","放","来个","放个","施放","帮忙","麻烦","麻烦你","赶紧","已获得的","想试试")) return null;
        if (idx>=0 && f.at(idx+1,"药水瓶","药水道具","飞溅","药箭","之箭","药剂","附魔","宝石","咒","之力","抗性","符文","药丸","药水物品","药草","方块")) return null;
        if (!apply) {
            for (Utterance.Amount n : f.numbers) if (n.value!=1 || !f.at(n.index+1,"套效果,","项","次","条从","条不剩","个不剩")) return null;
            if (f.from("再加","新加","再给","改为","换成","别清","别删","保留S","叠加","消除全部S","清空除了","除了S","身上除了","状态以外","清空其他","给我上")) return null;
            return f.single("effect clear", all ? "" : " minecraft:" + effect);
        }
        int seconds=0, level=0, last=-9;
        for (Utterance.Amount n:f.numbers) {
            int i=n.index;
            int duration=f.seconds(n);
            if (duration==0 && f.at(i+1,"分半") && n.value>0 && n.value<=16666) duration=n.value*60+30;
            if (duration==0 && f.at(i+1,"分N秒") && n.value>=1 && n.value<=16666) duration=n.value*60;
            if (duration>0 && f.at(i+1,"分钟半")) duration+=30;
            if (duration!=0) {
                if (duration<0) return null;
                if (seconds!=0 && !((i==last+2 && f.at(last+1,"分N秒") || i==last+3 && f.at(last+1,"分钟N秒")) && duration<60)) return null;
                seconds+=duration;
                last=i;
                if (seconds>1000000) return null;
            } else if (n.value==1 && f.at(i+1,"个","份","道","次")) {
                if (f.at(i+1,"次") && f.from("每","再来","重复")) return null;
            } else {
                if (level!=0 || n.value<1 || n.value>256 || !f.at(i+1,"级","阶","层","S") && !f.before(i,"S","等级","等级为","等级是","等级设为","等级调到","等级要","定为","等级定在","等级定为","等级定","强度","级数是","级数为","级别是","级别为")) return null;
                level=n.value;
            }
        }
        if (seconds==0 && f.from("持续","时长","时间","秒","分钟","小时","半分","小时","到期","一会","一阵","短暂","长时间")) return null;
        if (seconds==0) seconds=30;
        return f.single("effect give", " minecraft:" + effect + " " + seconds + " " + Math.max(0,level-1));
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Bind a displacement once in the command source's frame. A local vector
 * (^left ^up ^forward) cannot be mixed with cardinal world directions.
 * Teleporting another player relative to that player would require execute;
 * vanilla tp <player> ~... is relative to the speaker, not the player.
 */
final class RelativeMotion {
    private static final Pattern PART=Pattern.compile(
            "(?:(?:往|朝|向|沿|到|的)(?:世界的|着|正|着正|我的|我)?|正|(?<=我))([东西上下南北左右前后])"
            + "(?:边|方|面|边上|轴|方向)?(?:移|传送我|传送|传|量出|量|算|数|偏|平移|移动|挪|挪动|走|移动了|距离|飞|再|瞬移|推|退|进|移动距离)?(N)(?:个方块|方块|格|米)");
    private static final Pattern REVERSE=Pattern.compile(
            "(N)(?:个方块|方块|格|米)(?:处)?(?:的|往|朝|向)(?:正)?([东西上下南北左右前后])(?:边|面|方|方向)");
    // Axis names have already been normalized by Utterance. Match the
    // sign next to its number, never from another component of the vector.
    private static final Pattern AXIS=Pattern.compile(
            "(东西轴|高度轴|南北轴)(?:的)?(?:坐标|数值)?(?:往|向|朝)?"
            + "(正向|正方向|负向|负方向|增加|加上|加|减去|减少|减|提高|降低|增大|缩小)"
            + "(?:平移|移动|挪动|移|挪|偏移)?N(?:个方块|方块|格|米)");
    private static final Pattern HEIGHT=Pattern.compile(
            "(升高|抬高|上升|上移|升上去|降低|降下|下降|下移|往下降|往上升)N(?:个方块|方块|格|米)");
    private static int component(String s,int index) {
        Matcher axis=AXIS.matcher(s);
        while(axis.find()) if (s.indexOf('N',axis.start())==index) {
            int base=axis.group(1).equals("东西轴") ? 0 : axis.group(1).equals("高度轴") ? 2 : 4;
            return base+(has(axis.group(2),"负","减","降","缩小")?1:0);
        }
        Matcher height=HEIGHT.matcher(s);
        while(height.find()) if (height.end(1)==index) return has(height.group(1),"降","下")?3:2;
        return -1;
    }
    private static final Pattern ORIGIN=Pattern.compile(
            "跟我相距|距我|以我|按我|我这[里儿]|从我|我脚下|照我|相对我|基于我|我(?:的)?(?:现在|目前|当前|所处|所在|这里|这儿|脚下|站的|站位|坐标)|(?:到|来|去|在|选)我(?:正|往|向|朝|这里|这儿)|参考点.{0,3}我");
    private static final Pattern OTHER=Pattern.compile(
            "从P|以P|按P|照P|相对P|P(?:的)?(?:位置|当前|自己|所站|脚下|身边|所在|坐标|为起点|为基准|往|向|朝|正[东西南北上下])|把我(?:移|传|拉|挪|送)|传我去|从他|从她|他自己|她自己|按他|按她|以他|以她|他的坐标|她的坐标");
    private static final Pattern OTHER_ORDER=Pattern.compile(
            "格(?:之后|以后|再|并且|接着|后)(?:再|就)?(?:把|加|传|移|给|召|挪|清|切|设|拿|带|送|跳|回|变|升)|分别|来回|走完|穿过|经过|绕过|先.{0,15}再");
    private static final String NAMES="东西上下南北左右前后";
    private RelativeMotion() {}

    // Self-relative vertical offsets use the world Y axis, not camera
    // pitch and not a forward/back instruction from a different clause.
    private static final Pattern VERTICAL=Pattern.compile(
            "(?:把我|帮我|将我|请把我|麻烦把我)?(?:传送|传|瞬移|移动|挪)(?:到|去|至)(?:我的?|自己(?:的)?)?(?:正)?(脚下|脚底|正下方|头顶|正上方) *([0-9零一两二三四五六七八九十百]+) *(?:格|个方块)(?:的)?(?:位置|地方|那儿|那里)?(?=[。,，!！]|$)");
    static String vertical(String s) {
        if (s.indexOf("脚")<0 && s.indexOf("头顶")<0 && s.indexOf("正下方")<0 && s.indexOf("正上方")<0)return s;
        java.util.regex.Matcher m=VERTICAL.matcher(s);
        if (!m.lookingAt())return s;
        String dir=(m.group(1).contains("顶") || m.group(1).contains("上")) ? "上" : "下";
        return m.replaceFirst("把我向"+dir+"传送"+m.group(2)+"格");
    }

    // Extended variants are confined to the fully covered motion syntax.
    private static final Pattern JOINT=Pattern.compile(
            "(?:^|(?<=[到和与的、,])|往|向|朝|沿|正|再偏|并偏|(?<=格)偏)([东西南北上下])"
            + "(?:方|边|侧|面|方向|向)?(?:偏移|偏|调|调整|传|挪|移|平移|走|动|移动|数)?(N)(?:个方块|方块|格|米)");
    static LocalPlan phrase(DirectiveSlots f) {
        return vector(f,true);
    }
    static LocalPlan vector(DirectiveSlots f) {
        return vector(f,false);
    }
    private static LocalPlan vector(DirectiveSlots f,boolean phrase) {
        if (f.numbers.isEmpty() || f.numbers.size()>5 || f.u.position!=null || OTHER_ORDER.matcher(f.text).find()) return null;
        if (f.named() && (!ORIGIN.matcher(f.text).find() || OTHER.matcher(f.text).find())) return null;
        String s=f.text;
        int[] axis=new int[3];
        int fields=0, expected=0;
        boolean cardinal=false, facing=false;
        Matcher before=PART.matcher(s), after=REVERSE.matcher(s);
        for (Utterance.Amount n : f.numbers) {
            int i=n.index;
            if(phrase && n.value==1 && f.at(i+1,"次,","次、","次往","次朝","次向")) continue;
            if (n.value==1 && f.at(i+1,"次传","次相对传","次瞬移","次挪","次性","次移动")) continue;
            if (f.at(i+1,"个方向","个轴")) {
                if (expected!=0 || n.value<1 || n.value>3) return null;
                expected=n.value;continue;
            }
            if (n.value<=0 || n.value>2048 || ++fields>3) return null;
            String direction=null;
            before.reset();
            while (before.find()) if (before.start(2)==i) { direction=before.group(1); break; }
            if (direction==null && after.find(i) && after.start(1)==i) direction=after.group(2);
            if (direction==null && phrase) {
                Matcher joint=JOINT.matcher(s);
                while(joint.find()) if (joint.start(2)==i) {direction=joint.group(1);break;}
            }
            // 偏/移 differ lexically but keep identical offsets.
            int code=direction==null ? component(phrase?s.replace("偏N","移N"):s,i) : NAMES.indexOf(direction);
            if (code<0) return null;
            if (code<2 || code==4 || code==5) cardinal=true;
            if (code>=6) facing=true;
            int slot=code<6 ? code/2 : code<8 ? 0 : 2;
            if (axis[slot]!=0) return null;
            axis[slot]=code%2==0?n.value:-n.value;
        }
        if (fields==0 || expected!=0 && fields!=expected || facing && (cardinal || f.named() || fields!=1)) return null;
        if (has(s,"和P","跟P","P一起","面前","背后","方向随","相对于它","附近的","周围的")) return null;
        String marker=facing?"^":"~";
        String[] result=new String[3];
        for(int i=0;i<3;i++) result[i]=axis[i]==0 ? marker : marker+axis[i];
        return f.single("tp"," "+String.join(" ",result));
    }
}

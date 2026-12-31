package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/** Distinguish source, moving entity, destination and coordinate frame. */
final class PositionSlots {
    private PositionSlots() {}

    private static final Pattern TRAVEL = Pattern.compile("传(?!送门)|挪|拽|平移|移动|瞬移|移到|移去|搬到|送|拉|带到|带去|移N|移了|偏移|位移|向.移|跳到|飞到|过去|过来|移位|位置调整|调整位置|让我往|让我朝|让我升高|让我降低|把我往|把我向|把我朝");
    private static final Pattern HOME = Pattern.compile("设|选|绑定|绑|固定|登记|标个|录入|定一下|落在|定[为成在到至个好]|录入|搬去|搬到|搬到|指定|记[在作下成到]|换|改|调|作为|当(?:做|成|作)?|放[置在到]|存为|变成|更新|挪|用|把|让|就[在选这]|以后|下次|死[后了]|挂[了掉]|重置");
    private static final Pattern UNSAFE = Pattern.compile(
            "随机|正好能|附近|范围|半径|最高|最低|头顶|正上方(?!N格)|落脚|地面|最高处|地表|路过|无障碍|安全的|安全地|安全点|自动找|寻找|找个|旁边的|朝向|面朝|面向|面对|传送门内|打开传送门|新建|建造|盖好|等到|等他|世界出生|出生区域|全局|集合全|选中|准星|脚边|方向不变.*方向|每次传|维度");
    private static final Pattern OTHER_SITE = Pattern.compile(
            "(?:去|在|到|往|沿|跟|跟着|朝|对准|找|向|移向|站在)(?:那个|队友|玩家|朋友|我队友|我的队友|我朋友|我的朋友|队长|小号)?P"
            + "|(?:到|去|在|往)(?:他|她)(?:脚下|身边|那里|那边|身旁|旁边|附近|坐标|所在)|P(?:他|她)?(?:现在|当前|正|目前|所在|这时)?(?:的)?(?:所在|身旁|旁边|这边|那(?:儿|里|边)|站|位置|坐标|地点|脚下|身边|附近|家)");
    private static final Pattern TOWARD_SELF = Pattern.compile(
            "(?:来|到|至|去|往|回|给)(?:我这里|我这儿|我这|我身边|我身旁|我脚下|我脚底|我旁边|我(?:现在|当前|所在|站|的|目前)|我处|此地|这里|这儿|我此处|此处|这里来)|(?:传|拽|拉|挪|送|带|瞬移)(?:送|移|动)?(?:一下|玩家|队友)?(?:P|他|她)?(?:过|回)?来");
    private static final Pattern ACTOR = Pattern.compile(
            "(?:把|让|将|给|拽|帮|带|帮忙|传|传送|送|拉|挪|移动|移|叫|换)(?:一下|那位|我朋友|我的队友|我队友|队友|玩家|队长|朋友|小号)?(?:P|他|她)"
            + "|P(?:给我|帮我|自己|直接|先|得|还没)?(?:拉过来|送来|拽过来|过来|传来|传到|传送|挪到|移到|去|到|来)");
    private static final Pattern WORLD_AXIS = Pattern.compile("(东西轴|高度轴|南北轴)");
    private static final Pattern DIRECTION = Pattern.compile(
            "(?:(?:往|朝|向|面向|沿|到)(?:着|我的|我|正|着正)?|正)([东西上下南北前后左右])"
            + "|([东西上下南北前后左右])(?:边|方|移|挪|退|进|推|传|走|N格|N米|N个方块)");
    private static final Pattern DELAYED = Pattern.compile(
            "(?:死后|挂了|挂掉|死了|死时|重生|复活|之后|下次|到时候|上线|掉下去|回来后).{0,10}(?:再|就|传|拉|往|给|把)");
    private static final Pattern BECKON = Pattern.compile("把我|让我|将我|帮我|传我|送我|移我|我(?:得|要|想|先|去|赶去|跟|到|过去|再去|也要去)|我自己|我传|带我|让我过去");
    private static boolean invalidNumber(DirectiveSlots f) {
        for (Utterance.Amount n : f.numbers) {
            if (n.value!=1 || !f.at(n.index+1,"个人","关起点","个观察位","个点","块地","号位","格地","个格子","下子","处","个位置","个观察位","个复活点","个重生点")) return true;
        }
        return false;
    }

    static LocalPlan resolve(DirectiveSlots f, String action) {
        String s=f.text.replace("玩家名为P的人","玩家P").replace("叫P的玩家","玩家P").replace("P拽过来","P拉过来");
        String xyz=f.u.position;
        boolean move="MOVE".equals(action);
        if (move) s=s.replace("换个落脚点","换位置").replace("检查传送范围","检查方位").replace("确认区块范围","确认方位").replace("便于拍建造过程","便于录制");
        if ("SPAWNPOINT".equals(action)) s=s.replace("脚下有块安全地面","脚下合适").replace("脚下这块地面","脚下这里");
        if (UNSAFE.matcher(xyz==null?s:s.replace("传送门旁边","门口")).find() || f.from("朝天","背对","转向","另一个世界","多人","查坐标","我的家在P","物品","物资","物件","生物","坐骑","把M","把I","传M","传I")) return null;
        for (int i:f.indices) {
            // "传送门" is a landmark, never a teleport verb by itself.
            if (move && f.before(i,"直","坐标") && f.at(i+1,"位移","轴","坐标")) continue;
            if (!(xyz!=null && (f.before(i,"传送","大","小","屋","M") || f.at(i+1,"门","旁边","家","顶","边","在","处","基地","营地"))) && i>=s.indexOf(',')) return null;
        }
        if ("SPAWNPOINT".equals(action)) {
            if (!f.from("重生","复活","出生","死亡后的返回点","死后返回点","死后回来的地方","死后出现的位置","死了回来的地方") || !HOME.matcher(s).find() || invalidNumber(f)
                    || f.from("世界","公共","全服","全体","删除","取消","清除","撤","去P","P的床","在P","到P","P所在","P站","P脚下","他的位置","他们","我死了就传","把我传","现在复活","马上复活","直接复活","立即复活","立刻复活","复活P","玩家出生地范围")) return null;
            if (s.replace("传送门","").contains("传送")) return null;
            if (f.from("出生") && !f.from("个人","我的","P的","我自己")) return null;
            if (xyz!=null && (has(xyz,".","^") || f.from("附近","偏移","相对","格外"))) return null;
            if (xyz==null && (!f.here() || f.from("那格","那里","那边","那里去","别处","家的","家里","洞口","山顶","城里","这附近","上面","地下"))) return null;
            return f.single("spawnpoint",xyz==null ? "" : " "+xyz);
        }
        if (!TRAVEL.matcher(s).find() || DELAYED.matcher(s).find() || f.from("重生","复活","出生点","世界传送","传送带","给我发","传送回家","随机","I传送","把我和","P和我","P跟我一起")) return null;
        if (move) return move(f);
        if (invalidNumber(f)) return null;
        if ("TP_COORD".equals(action)) {
            if (xyz==null || f.from("减C","从C","当前坐标C","原点C","出发点C","C以外","C周围","C上空","C正","C附近","C前","C后","C旁边","C以东","C以西")) return null;
            if (f.named() && (OTHER_SITE.matcher(s).find() || f.from("把我","让我","我去","我到","我传","传我","送我","我在P"))) return null;
            if (f.named() && (xyz.contains("^") || xyz.contains("~")) && !f.from("以我","按我","相对我")) return null;
            return f.single("tp"," "+xyz);
        }
        if (xyz!=null || !f.named() || f.from("P的家","P家","P的基地","P和","其他人","离开","远离","格外","上方","下方","前面","背后","带上","捎上","我和P")) return null;
        boolean there=OTHER_SITE.matcher(s).find() || has(s,"他那边","她那边","传他那里","传送到他那里","P在等我","传到他这里","跟玩家P集合","和玩家P集合","P集合","P那边","P站的","他那里","她那里","他那儿","她那儿");
        boolean here=TOWARD_SELF.matcher(s).find();
        if ("TP_TO".equals(action)) {
            if (here || !there || f.from("把P","让P","将P","P来我","P到我","P找我")) return null;
            if (!BECKON.matcher(s).find() && !f.from("传到","传送到","送到","前往","过去","传去","到P","去P")) return null;
            return LocalPlan.single("tp @s "+f.target);
        }
        if (!"TP_HERE".equals(action) || !here || there || !ACTOR.matcher(s).find() || f.from("把我传","让我传","我去P","把我送","送我去","传我去")) return null;
        return LocalPlan.single("tp "+f.target+" @s");
    }

    private static LocalPlan move(DirectiveSlots f) {
        if (f.u.position!=null || f.from("对角","斜","东南","东北","西北","西南","左前","右前","左后","右后","山顶","另一边","在前面","前方的","身后","着火","射击","上空","敌人","面前的","离我")) return null;
        LocalPlan bound=RelativeMotion.vector(f);
        if (bound!=null) return bound;
        if (f.named() || f.numbers.size()!=1) return null;
        Utterance.Amount n=f.numbers.get(0);
        if (n.value<=0 || n.value>2048 || f.seconds(n)!=0) return null;
        String s=f.text;
        int code;
        Matcher axes=WORLD_AXIS.matcher(s);
        if (axes.find()) {
            int axis="东西轴".equals(axes.group()) ? 0 : "高度轴".equals(axes.group()) ? 2 : 4;
            if (axes.find()) return null;
            boolean plus=has(s,"加","正向","正方","增大","增加","升高","提高","正轴");
            boolean minus=has(s,"减","负向","负方","降低","负轴","缩小");
            if (plus==minus || !f.at(n.index+1,"米","格","个方块") && !f.before(n.index,"加","加上","增加","减","减去","减少","降低","提高","升高")) return null;
            code=axis+(minus?1:0);
        } else {
            if (!f.at(n.index+1,"米","格","个方块","方块")) return null;
            Matcher m=DIRECTION.matcher(s.replace("当前","").replace("现在","").replace("脚下","脚底").replace("马上","").replace("一下",""));
            if (!m.find()) return null;
            code="东西上下南北左右前后".indexOf(m.group(1)!=null ? m.group(1) : m.group(2));
            if (m.find() || code<0) return null;
        }
        String[] vector=code<6 ? new String[]{"~","~","~"} : new String[]{"^","^","^"};
        int index=code<6 ? code/2 : code<8 ? 0 : 2;
        vector[index]+=Integer.toString(code%2==0 ? n.value : -n.value);
        return LocalPlan.single("tp @s "+String.join(" ",vector));
    }
}

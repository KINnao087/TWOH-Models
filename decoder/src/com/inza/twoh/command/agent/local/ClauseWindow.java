package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Edges of a spoken turn. Consume only entire, independently licensed
 * clauses. Keep one contiguous statement, never reconstruct it from a bag
 * of recognized words. A rejected player, tool or value is a constraint
 * on the resulting plan, not permission to silently drop an argument.
 */
final class ClauseWindow {
    final String body;
    private final Constraint[] modifiers;
    private final boolean scoped;
    private ClauseWindow(String body,Constraint[] modifiers,boolean scoped) {
        this.body=body;
        this.modifiers=modifiers;
        this.scoped=scoped;
    }
    private enum Role { REPAIR, COMMIT, TOPIC, ASIDE, WAIVE, EXCLUDE, RULE, STILL, LOCAL, POINT, EXTRA, SPOKEN }
    private static final class Constraint {
        final Role kind;
        final String text;
        Constraint(Role kind,String text){this.kind=kind;this.text=text;}
    }
    private static final String PREV="(?:前面|前|上|上面|前面那|上面那|上一|上个|先前|原来|原先|刚才|刚才那|刚|刚刚|之前|上次|前边|上回|刚说|刚刚说|刚才说|我刚说|那|原本|之前那)";
    private static final String NP="(?:那|一|的|个|句|句话|件|条|次|上|指令|请求|说法|说的|要求|话|决定|想法|命令|那样|这样|说过的|那个|这件事|说的那个)";
    private static final String PRONOUN="(?:我|这次|这回|刚才|刚|刚刚|那|上一|这一|我的|其实|刚才我|前面|有点|现在|刚说的|前边|最后|之前|我刚刚|确实)";
    private static final String END="(?:的|吧|了|哦|啦|啊|呢|哈|了啊|了哈|一下)?";
    private static final Pattern PREVIOUS=Pattern.compile(
            "(?:我|就|请|你|帮我|先|把|这次|给我){0,3}(?:(?:取消|撤销|撤回|不用管|别管|算了|收回|不要管|忽略|不看|忘掉|暂时不管|别理|不用理|不是|不按|划掉|不管)"+PREV+NP+"{0,4}"
            + "|"+PREV+NP+"{0,4}(?:是|全都|都|先|就|当作|有点|是我|我)?(?:不用了|不算|算了|不算数|不对|无效|作废|错了|撤回|收回|撤销|取消|口误|说错了|不是|算我没说|别当真|演的|开玩笑|玩笑|玩笑话|试说|试音|试麦|举例|说笑|打趣|只是示范|练习|说着玩|模拟|开玩笑的|演戏))"+END
            + "|"+PRONOUN+"{0,3}(?:说|本来|说了|说过|可是|说的|有点|把|把那个|把这个|那个|那句|我说|说得|说的有点){0,3}"
            + "(?:位置|对象|玩家|收件人|人名|名字|人|数量|距离|方向|时长|时间|参数|意思|物品|数|顺序|动词|地方|目标)?"
            + "(?:口误|说错人|说错|说反|弄错|没说好|说偏|说多|说少|说得不准|串了|说岔|说漏|说得有点绕|没说准|没说清楚|说不对|说错名字|说得太快|搞错|顺序反了|有点绕|说得太绕|绕了|说得不对|说得不清楚|记错|喊错|讲错|听错|认错|不对不对|不对|反了)"+END);
    private static final Pattern RESTATE=Pattern.compile(
            PRONOUN+"{0,3}(?:你|就|先|好|还是|再|听我|重新|这次就|请|听|说得|说|我说|想了想|现在|应该|我想|这回要|要|来|我来){0,4}"
            + "(?:改口|改一下主意|换个说法|换一下说法|换个决定|换个主意|换一种说法|换个想法|改主意|改下主意|重说|说一遍|说一次|说清楚|说准|说清楚点|听这回的|这样|这么办|换成这样|是这样|改成这样|重新说|重新来|换这个|换成这个|说准确点|说正事|主意拿定了|下决定|听这句|听这个|改成这个|说个准的|说个明白|说直白点|说简单点|简单点|用下面这个|以这句为准|以这个为准|最后的决定|最后决定|就这么来|照这个来|想让你做的是)"+END);
    private static final Pattern SMALLTALK=Pattern.compile(
            "(?:我|就|现在|先|好了|请|咱们|我们|说起来|你|把|那个|这个|这边|那边|其他的|之前的|刚才的){0,3}"
            + "(?:(?:那|这|上面|前面|刚刚|刚才)?(?:句|个|些|条|段)?(?:玩笑|闲话|闲聊|笑话|废话|客套话|场面话|前言|开场白|叙旧|玩笑话|寒暄|说明|介绍|讨论|演示|测试|理论|练习|试音|排练)(?:我|先|说|开|讲|谈|聊|打|已经|到这儿|都|就){0,3}"
            + "(?:完|结束|到这儿|到这|到此|告一段落|放一边|放到一边|放旁边|放在一边|先停|说完|结束了|讲完|打住|先不说|先不提)"
            + "|说起这事|说到这里|说到这儿|说到这|说起来|说起这个|顺便说一句|顺嘴说一句|顺带说句|顺便提一下|说正事|说真的|正经的|说件正事|不开玩笑|不说笑|不闲聊|说点正事)"+END);
    private static final Pattern COMMIT=Pattern.compile(
            "(?:我|这个|这条|这句|这话|这事|这句话|上面这条|上面|我的|这次|这回|请|就|听|按|麻烦|那句|下面|直接|现在|马上|立即|马上就|立刻|这回就|这就|真的|你|给我|原话|位置|数量|名字|要求|这件事|指令|请求|这件|内容|话|确实|也|还是|你来|当然|正式|接着|就按|下句|本次|下条|在游戏里|最后|就这么|就是|才|用|是){0,5}"
            + "(?:按这个来|按这句来|按这个做|照着做|动手|算数|生效|照做|操作|办|做|来|照办|执行|落实|开工|开始|行动|搞定|安排|生效|实操|实现|完成|确认|没变|没说错|作数|确定|同意|准了|我准了|我认|说了算|说的算数|说的算|说准了|有效|对你说的|给你的|对你下的指令|正式要求|正事|真想|走起|来真的|继续|就行|弄|准许|说定|可执行|赶紧办|开干)"
            + "(?:吧|一遍|一次|就好|就行|即可|就可以|就够了|这件事|一下|这句|这个|这条|这个事|它|说的|游戏里|就好啦|了|的|啊|哦|啦|哈){0,3}");
    private static final String WITHOUT="(?:无需|无须|不用|不用再|别|不需要|不必|不要|不用先|不看|不管|不论|无论|无需再|不必再|不用管|不用看|别管|不需要管|不考虑|不用考虑|不需要考虑|用不着)";
    private static final Pattern WAIVE=Pattern.compile(
            "(?:你|这次|就|先|我|其他|条件|这个|都|现在|直接|那|这条){0,3}"+WITHOUT
            + "(?:再|你|先|特意|给我|另外|管|看|检查|查|查看|看我|关心|理会|核对|确认|在意|考虑|管我|管他|检查一下|顾虑|确认一下|知道|等|去|留意|担心|依赖|限制|检测|问|判断|理){0,4}"
            + "(?:我|他|她|目标|现在|当前|本人|具体|有|的|当时|这里|在|站|身上|手上|附近|周围|背包里|刚才|刚才调的|还剩|还剩下|剩下|有没有|有多少|还有|还|剩|有几|是多少|已经|正在|随身){0,4}"
            + "(?:代价|消耗|维度|哪个维度|什么维度|装备|背包|怪物|敌人|等级|经验值|经验|工具|天气|时间|几点|什么时间|朝向|方向|物品|手里的东西|生命值|血量|生命|饥饿值|状态|条件|亮度|经验等级|位置|地点|坐标|有多少经验|多少血|剩多少血|在哪儿|哪儿|在哪里|哪里|在哪|数量|拿什么|拿的是什么|拿着什么|在哪个维度|在不在屋里|站在什么地方|站在哪儿)"
            + "(?:如何|怎么样|多不多|是多少|情况|什么|还有多少|有多少|多少|了|的|够不够|都行|都可以|都无所谓|就行|都一样|也要|都照办|都执行){0,2}"
            + "|(?:在|我|无论|不论|站|站在|我站|什么|当前位置|当前|这里){0,3}(?:哪儿|哪里|什么地方|哪个位置|哪个地方|哪个维度|任何地方|什么时候|时间|地点|位置|位置怎样|天气如何|在哪儿|怎么站)(?:都|也|随便|无所谓|没关系|不限|可以|行|能|照办|执行|做|直接|不影响|没影响|一样){1,4}");
    private static final Pattern DO_NOT_TELL=Pattern.compile(
            "(?:我|你|请|这次|直接|别的|现在|其它|其他|你就|只|这条|下面这件事){0,3}"+WITHOUT
            + "(?:你|只|光|再|给我|先|帮我|特意|另外|为我|来|多|讲|说|用|做|去){0,3}"
            + "(?:讲解|解释|用嘴说|口述|口头说明|给命令|确认|念|念出来|讲|解释一下|读|演示|复述|照读|延后|等待|等|等我再说|等我说|拖|推迟|搁|拖到明天|放到明天|等到明天|讲原理|输出|写|显示|回答|讨论|描述|告诉我|问我|提供|说|教我|抄写|翻译|回复|写出来|讲步骤|帮别的|转述|读出来)"
            + "(?:语法|方法|怎么做|怎么写|一遍|用法|步骤|教程|这个|这句|这条|这句话|结果|解释|意思|含义|的|命令|指令|命令行|细节|执行方式|理由|指令怎么写|原理|实现|给我听|一下|其它|其他事|了|啊|啦|就行|下一次|明天|晚上){0,3}"
            + "|(?:口述|演示|解释|重复|说明|复述|讲解|命令|指令|废话|教程|步骤|其他事|别的|剩下的|其他)(?:就|都|可以|你|先|暂时){0,3}(?:不用|免|免了|免掉|不用管|省略|回头说|以后说|先不说|不管|不必|先不做|不用说)"+END);
    private static final Pattern OTHER_PLAYER=Pattern.compile(
            "(?:(?:不是|并非|别|不要|不必|不用|不要再|这次别|不是要|并不是|不用再|别再)(?:给|发|对|为|替|让|帮|动|清|传|扣|升|发给|送给|传送|改|加|清掉|移动|换|降|奖励|改动|清除|刷给|拿给|把|将)?"
            + "(?:那个|这个|这位|叫做|名叫|叫|玩家|队友|那位){0,2}([a-zA-Z_][a-zA-Z0-9_]{1,15})"
            + "(?:的|本人|那边|手里|身上|这边|手里的|要|要开|开|加|给|有|拿){0,2}(?:附魔|领|经验|装备|状态|效果|药效|等级|身上的|的状态|传送|升级|物品|加经验|模式|切模式|设置|领取|拿|获得|发|经验值)?"
            + "|(?:玩家|队友)?([a-zA-Z_][a-zA-Z0-9_]{1,15})(?:本人|这边|那边|这次|先|就)?(?:不用|不需要|不领|不拿|不要|别给|不发|就免了|不变|不动|不算|不参与|除外|不必)(?:领|拿|动|改|给|发|加|减|扣|升|动他|变|改动|经验|附魔|效果|升级|接收|移动|帮忙|参与|领取|换模式|算在内){0,2})"+END);
    private static final Pattern GLOBAL=Pattern.compile(
            "(?:别|不要|不用|并非|不是|不必|不想|不是要|无需|这次不要|这次不是|不去)(?:去|再|动|设|改|调整|更换|变动|重设|设置|修改|改动|更改|改变|清除|清掉|换){0,2}"
            + "(?:世界|全服|服务器|全局|大家|其他玩家)(?:的)?(?:重生点|出生点|复活点|默认出生点|重生位置|出生位置)"+END);
    private static final Pattern LOCAL=Pattern.compile(
            "(?:其余|别的|其他|其它|另外的|其它的|别的那些|剩下的|其他的)(?:正面|负面|药水|所有|增益|状态|药效|效果|状态效果|药水效果|身上的){1,3}"
            + "(?:都|全|请|给我|先|全部|继续|先都){0,3}(?:别动|别管|不清|不要清|不用清|勿动|别碰|不要动|不要清除|别清|别改|不能动|不变|不动|不改|保留|留下|留着|保持|保持不变)"+END);
    private static final Pattern SINGLE_POINT=Pattern.compile(
            "(?:所有|全都|请|这次|都)?(?:不要|别|不用|不需要|无需|不能|别再)(?:四处|分开|分散|散开|分批|散着|分布|随机|到处|分好几次|错开)(?:在周围|着|刷|召唤|召|生成|出现|放|分布){0,3}"+END);
    private static final Pattern FACT=Pattern.compile(
            "(?:这次|这回|说的是|我说的是|要改的是|按|以|用|改下|看|这是|注意|就|就按|这里|还是|照|针对|当前|说|要设|我指的是|要改|我想说的是){0,3}"
            + "(?:游戏|地图|世界|局内|存档|这张图|本局|游戏内|这局|游戏中|游戏里|这个世界|这里|当前游戏|这个存档|游戏里的|主世界)?(?:里|中|内|的){0,2}(?:游戏时间|时间|游戏时钟|钟|钟点|时刻|天气|世界时间|游戏模式|我的模式|游戏难度|难度|规则)"
            + "(?:这个|那|这|的|这块|算|来算|方面|的话|计|来计|时间|这一块|来看|这里){0,2}");
    private static final Pattern CLOSED=Pattern.compile(
            "(?:玩家|队友)?([a-zA-Z_][a-zA-Z0-9_]{1,15}|我|本人|我自己|自己)?(?:的|现在的|当前的)?(?:经验)?(?:等级|级别|级数)(?:要|先|还|就|请|给我|仍然)?(?:不变|不动|不用管|别动|保持原样|保持不变|不要改|不改|不用改|别变|先不改|不要动)"+END);
    private static final Pattern OCCUPIED=Pattern.compile(
            "(?:这|那|今天|这次|这回|现在|正好|刚刚|刚|这局|这边|里面|之前|我|目前|好像|已经|差不多){0,3}"
            + "(?:录像|录屏|准备|摄影|倒计时|试音|拍摄|战斗|比赛|任务|测试|宣传片|照片|计时|路程|工程|准备工作|讨论|工作|施工|安装|分配|布置|画面|教学|检查|拍照|字幕|特写|限时|开场|训练|演示|试验|等待|前面的)"
            + "(?:都|刚刚|已经|现在|快|全部|全|终于|正式|总算|刚|全都|我也){0,3}(?:开始|结束|出来|停|完成|搞定|准备好|好|收工|通过|到了|结束了|完|完毕|过了|弄好|恢复|暂停|拍完|到点|归零|响了)了"+END);
    private static final Pattern DELIMITERS=Pattern.compile("[。!]+");
    private static final Pattern OUTSIDE=Pattern.compile("(?<![0-9])[:,，]|[,，](?![0-9])");
    private static Role role(String s,boolean leading) {
        if(s.isEmpty() || s.length()>28)return null;
        if(leading && (PREVIOUS.matcher(s).matches() || RESTATE.matcher(s).matches()))return Role.REPAIR;
        if(leading && SMALLTALK.matcher(s).matches())return Role.TOPIC;
        if(OCCUPIED.matcher(s).matches())return Role.ASIDE;
        if(WAIVE.matcher(s).matches())return Role.WAIVE;
        if(DO_NOT_TELL.matcher(s).matches())return Role.SPOKEN;
        if(OTHER_PLAYER.matcher(s).matches())return Role.EXCLUDE;
        if(GLOBAL.matcher(s).matches())return Role.LOCAL;
        if(LOCAL.matcher(s).matches())return Role.EXTRA;
        if(SINGLE_POINT.matcher(s).matches())return Role.POINT;
        if(CLOSED.matcher(s).matches())return Role.STILL;
        if(FACT.matcher(s).matches())return Role.RULE;
        if(!has(s,"我来","我操作","我执行","我自己","我做","我办","多少","说过","我直接","已经","你确认","我现在办","我现在做","确认这句","请确认","请你确认","先确认","你先","先来")
                && COMMIT.matcher(s).matches())return Role.COMMIT;
        return null;
    }
    static ClauseWindow read(String raw) {
        if(raw==null || raw.length()<6 || raw.length()>88 || !has(raw,",","，","。","：",":","!","！"))return null;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim();
        if(has(s,"?","\"","“","”","「","」","『","』",";","[","]","/","<",">","\\","{","}","|","\n","\r","如果","只有","除非","假如","要是","必须","一旦","才行","再决定","等我发","等我说","下次再","要先","之后再","一律","刚才他说","他说要","翻译成","怎么写"))return null;
        String[] a=OUTSIDE.split(DELIMITERS.matcher(s).replaceAll(","));
        if(a.length<2 || a.length>8)return null;
        int i=0,j=a.length, count=0;
        Constraint[] removed=new Constraint[4];
        boolean repair=false,confirm=false,condition=false,relation=false,withdrawn=false;
        if(has(s,"不改了","不用了","还是算了","算我没说","暂时撤回","不办了","我想清楚了先不","放弃了","算作没说","作废吧","先撤回","作废了吧","先不改","算了吧"))return null;
        while(i+1<j && count<removed.length) {
            String t=a[i].replace(" ","");Role role=role(t,true);
            if(role==null) {
                t=a[j-1].replace(" ","");role=role(t,false);
                if(role==null)break;
                j--;
            } else i++;
            removed[count++]=new Constraint(role,t);
            if(role==Role.REPAIR) {
                repair=true;
                if(has(t,"不算","算了","撤回","收回","作废","无效","忽略","取消","撤销","说反"))withdrawn=true;
            }
            if(role==Role.COMMIT)confirm=true;
            if(role==Role.SPOKEN)condition=true;
            if(role==Role.EXCLUDE || role==Role.STILL)relation=true;
        }
        if(count==0)return null;
        String body=String.join(",",Arrays.copyOfRange(a,i,j)).trim();
        if(body.length()<3 || body.length()>72 || has(body,"如果","时候才","到时候","随后","当我","举例","马上再","才要","才给","才把","下次","原话","命令","指令","上次","现在不","再来决定"))return null;
        if(withdrawn && !confirm && !relation &&
                !has(body,"应该","改成这样","换成这个","现在要","这次要","重新","这回","这次我","正确的是","改口","照这个","照这句","按这个","按这句","实际要","说的是","才是","我现在","这次就","我决定","我真正","换成","选这个"))return null;
        // A retraction in isolation, or a request only for text, cannot
        // become an authorization by adding a generic "please".
        if(condition && !confirm && !has(body,"请","麻烦","给","把","直接","现在","将","我要","要改","立刻","让我","帮","召唤","清除","开启","关闭","设为","改为","调到","切到","切换","换成","传送","移除","刷"))return null;
        return new ClauseWindow(body,Arrays.copyOf(removed,count),repair || relation || condition && confirm);
    }
    private static boolean focus(String s,String cmd) {
        if(has(s,"天气"))return cmd.startsWith("weather ") || cmd.startsWith("gamerule doWeatherCycle ");
        if(has(s,"模式"))return cmd.startsWith("gamemode ");
        if(has(s,"难度"))return cmd.startsWith("difficulty ");
        if(has(s,"规则"))return cmd.startsWith("gamerule ");
        return cmd.startsWith("time ") || cmd.startsWith("gamerule doDaylightCycle ");
    }

    private static boolean except(String s,String cmd,String body) {
        Matcher m=OTHER_PLAYER.matcher(s);
        if(!m.matches())return false;
        String excluded=m.group(1)!=null?m.group(1):m.group(2);
        String[] words=cmd.split(" ");
        if(words.length<2)return false;
        if(ArgumentScope.named(body,excluded))return false;
        for(String w:words)if(w.equalsIgnoreCase(excluded))return false;
        if(has(s,"领","拿","物品","奖励","发给","送给","接收") && !cmd.startsWith("give "))return false;
        if(has(s,"附魔") && !cmd.startsWith("enchant "))return false;
        if(has(s,"状态","药效","效果") && !cmd.startsWith("effect "))return false;
        if(has(s,"传送","移动","别传") && !cmd.startsWith("tp "))return false;
        if(has(s,"等级","经验") && !cmd.startsWith("experience "))return false;
        if(cmd.startsWith("tp ") && words.length==3 && has(s,"传","移动") && !body.contains("我"))return false;
        if(!has(body,"给我","我手","我自","我本人","我身","在我","我的","把我","为我","本人","自己","替我","将我")
                && cmd.contains(" @s") && !body.matches(".*[A-Za-z_][a-zA-Z0-9_]+.*"))return false;
        return cmd.startsWith("give ") || cmd.startsWith("effect ") || cmd.startsWith("enchant ")
                || cmd.startsWith("experience ") || cmd.startsWith("tp ") || cmd.startsWith("gamemode ") || cmd.startsWith("spawnpoint ");
    }
    boolean accepts(String raw,LocalPlan plan,SpokenInterpreter voter,IntentModel model,boolean blocked) {
        if(plan==null || plan.kind==LocalPlan.Kind.NOTICE || plan.kind==LocalPlan.Kind.LIGHTNING
                || plan.kind==LocalPlan.Kind.ARMOR || blocked && !scoped)return false;
        String value=plan.kind==LocalPlan.Kind.SUMMON ? "summon "+plan.value:plan.value;
        if(value==null || value.startsWith("kill ") || value.startsWith("execute "))return false;
        for(Constraint c:modifiers) {
            String text=c.text;
            switch(c.kind) {
                case EXCLUDE: if(!except(text,value,body))return false; break;
                case STILL:
                    Matcher m=CLOSED.matcher(text);
                    if(!m.matches() || !value.startsWith("experience ") || !value.endsWith(" points"))return false;
                    if(m.group(1)!=null) {
                        String who=m.group(1).matches("[a-zA-Z0-9_]+")?m.group(1):"@s";
                        if(!value.split(" ")[2].equals(who))return false;
                    }
                    break;
                case LOCAL: if(!value.startsWith("spawnpoint "))return false; break;
                case EXTRA: if(!value.startsWith("effect clear ") || !value.contains(" minecraft:"))return false;break;
                case POINT: if(!value.startsWith("summon "))return false;break;
                case RULE: if(!focus(text,value))return false;break;
                case COMMIT:
                    if(has(text,"我","你") && has(text,"确认","开工","确定") && !has(text,"我确认","我确定"))return false;
                    break;
                default: break;
            }
        }
        if(!OrderProof.accepts(body,plan,model) || !ArgumentScope.fits(raw,value))return false;
        boolean spoken=voter.recognizes(body,plan);
        SemanticModel.Prediction p=voter.interpretation(raw);
        if(p!=null && p.accepts(.86f) && !JointIntent.accepts(p,plan,.86f))return false;
        return spoken || JointIntent.accepts(p,plan,.90f);
    }
}

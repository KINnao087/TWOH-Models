package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A player's reason for an operation is not another assignment for the
 * assistant ("我要修工具，给我五级经验"). Never discard an arbitrary clause:
 * each side must express an observation, a personal plan or a purpose.
 */
final class Motivation {
    final String body;
    private final String player;
    private final int reason;
    private Motivation(String s,String p,int mode) {body=s;player=p;reason=mode;}
    private static final int OBSERVATION=1, PROJECT=2, EXPERIENCE=3, LOCATION=4;
    private static final String ID="[a-zA-Z_][a-zA-Z_0-9]{1,15}+";
    private static final Pattern ACTOR=Pattern.compile("^(?:这次|这回|这一局|现在|目前|因为|我的|玩家|队友|朋友|那位|这位|刚刚|眼下|今天|这边|这趟){0,3}("+ID+")");
    private static final Pattern SELF=Pattern.compile(
            "(?:P|我|我本人|这个号|我这个号|我自己|自己|他|她|我这边|队友|我的队友|这边|本人|我们|我俩|大家|他俩|大伙儿|大伙|咱们)"
            + "(?:还|正|马上|也|最近|现在|已经|等下|今天|这次|刚|刚才|刚刚|早就|一直|接着|接下来|正好|正在|还在|明天|下次|等会儿?|一会儿?|下局|等到晚上|下回|这回|准备|还要|正在准备|想要|要|还得|刚好|想|打算|得|在|来|就|可以|需要|这趟|这会儿|这下|又|随后|为了|好|卡在|到|自己|我来|去|会|过去|先|在下界|在末地|到下界|到末地|出去|回去|到那边|回家){0,6}"
            + "(?:盖|建|修|搭|造|铺|建造|施工|砍|挖|采|打|放|拍|录|照|找|偷|抵挡|扛|守|钓|挪|升级|试|刷|合|跑|飞|游|逃|守|赶|通过|开|到|练|存|做|穿|看|测试|调|拼|观察|记|对照|量|换|准备|强化|吃|叠|交易|过|下|上|走|留|带|比赛|挑战|过关|装饰|装|玩|收集|探索|度过|冒险|开荒|速通|种|过夜|挖掘|爬|烧|剪|加快|用|补|生存|研究|潜|还|骑|救|跟|追|赶|拆|清|建|搭|卖|帮|修复|对付|进|体验|练习|通关|省|完成|重做|调整|剪|出售)"
            + "[\\p{IsHan}]{0,11}(?:呢|啦|了|呀|哦|啊|吧|用|来着)?");
    private static final Pattern OBJECTIVE=Pattern.compile(
            "(?:接着|今天|下次|现在|这次|这回|这趟|马上|这次是|我|P|这边|到时|后面|先|等下|还|接下来|毕竟|好|可以|一会儿?|想|得|想要|需要|要|再|等会儿?|顺便|过会儿?|咱们|希望|拿来|用来|准备|想去|正好|打算|自己|好去){1,5}"
            + "(?:测|对照|测试|装修|装饰|合并|钓|种|开荒|进|赶路|换种|看|拍|录|存|填坑|盖|修|搭|试|挖|用|检查|生存|留住|建|准备|调试|复现|重现|打|过|换|练|做|研究|赶|体验|方便|拿去|进|用|省|下矿|刷|观察|感受|爬|修复|还原|下界|附魔|补|对比|养|跑)"
            + "[\\p{IsHan}]{0,10}"
            + "|(?:为|为了|方便|好让|我好|这样|便于|免得|省得|这下|拿来|用来|当作|作为|留着|专门|是为了|这次要|这次想|后面好|接着就能)"
            + "(?:我|我俩|我们|他们|大家|以后|后面|一会儿?|等会儿?|自己|之后|下次|P|队友|正式|现在|下局|再|拿去|用|去|回去|容易|继续|顺便|一起|重来|接着){0,4}"
            + "(?:挖|去|装|复原|重现|观察|做|测试|对照|验|实验|碰头|过|赶|回|体验|拍|开|拍摄|抓|看|测|从|研究|带|还原|比较|过|入|给|防|避免|打|演示|造|盖|出|建|交易|处理|切磋|钓|移动|弄|搭|录|刷|修|用|捡|照|防止|影响|探|找|发光|定位|学习|检查|挡|守|补|装饰|省|合成|调试|合并|对付)"
            + "[\\p{IsHan}]{0,10}");
    private static final Pattern MATERIAL=Pattern.compile(
            "(?:这回|马上|打算|现在|刚才|我|又|他|她|P|还要|要|还|再|得|为了|刚好|帮自己|缺|想|准备|这次|继续|下次|接着|需要|计划|想再|给){0,4}"
            + "(?:附(?:一?次|个|一回)?魔|附个好魔|练附魔|强化装备|修补装备|修装备|修复装备|修工具|学附魔|修好旧镐|使用铁砧|用铁砧|用附魔台|合并耐久|合并附魔|修理武器|修盔甲|升级装备|合装备|铁砧修理|附魔台|学习附魔|附魔实验|试附魔|合成工具|给工具附魔|修复工具)"
            + "(?:还|我|正好|刚刚|要|请|需要|得|用|要用|用到|还缺|还得|差|还差|差点|用掉|缺|缺点|缺少|需要点|了|一点|有点|不够|等级|经验|经验值|经验等级|刚好|来着|就差|正缺|不足|低|一次|呢|啦){0,5}");
    private static final Pattern BENEFIT=Pattern.compile(
            "(?:这里|现在|下次|这样|接着|后面|继续|稍后|以后|我|P|等会儿?|要|一会儿?|再|下回|等下|以后|还得|还要|这边|这次|回去){0,3}"
            + "(?:回家|赶路|去村里|下矿|挖矿|探洞|刷怪|出生|复活|回城|练级|打怪|回基地|下地狱|交易|碰头|赶过去|走路|出门|汇合|坐车|守家|回营地|跑图|走这边|传送|买东西|跑回来|补给|见面|集合|返回)"
            + "(?:到家|来回|这边|这里|这条路|走这边|从这里|从这走|之后|更|要|就|也|比较|太|能|会|就能|这样|路上|会更|就更|方便|快|省事|近|容易|远|好走|省力|一点|一些|点|很多|不少|得多|了|呀){1,5}");
    private static final Pattern STATUS=Pattern.compile(
            "(?:刚才|我|他|她|P|我俩|队友|这关|这次|这个|这个世界|那边|这儿|那儿|咱们|一会儿?|这回|这里|这边|那边|今天|前面|后面|现在|附近|当前|现在这|上次|之前|刚刚|方才|马上|刚){0,4}"
            + "(?:[\\p{IsHan}]{1,8})(?:都|已经|全|真|变得|太|有点|有些|确实|实在|挺|还|也|很|刚|比较|老是|一直|太过|还在|还是|快|重|要|不太|差不多|好像|一直没|还没|已经没|又|还缺){1,3}"
            + "(?:高|低|大|小|长|短|弱|强|暗|亮|多|少|特别|差|危险|安全|赶|远|近|重要|贵|方便|晚|凉|慢|好走|远了|近点|用完|干完|快|缺|够|旧|慢|冷|糟|太热|热|费事|麻烦|不够|过期|黑|耗时|危险|难|缺材料|材料|空|没法走|失败|破|乱|深|窄|空旷|宽|热闹|疼|痛|耗耐久|很烦|折磨|严重|可惜|坏|补好|建好|好|转好|修好|不够用|清楚|用完|换好|通|弄好|多了|困难|不够|正常|绕|舒服|够用)"
            + "(?:了|啦|得很|啊|哦|很多|太多|点|多了|呢|得多|了点|好多|一点|些){0,2}");
    private static final Pattern SETUP=Pattern.compile(
            "(?:我|大家|我们|他|她|P|昨天|前面|现在|刚才|刚|刚刚|最近|这次|这边|上次|之前|其实|正好|已经|早就|都|马上|一会儿?){0,4}"
            + "(?:我|P|他们|装备|材料|东西|工具|队友|武器|药水|物资|对方|任务|挑战|游戏|测试|新手|比赛|箱子|库存|战斗|奖励|这批货|这批物资|补给|上次给的药水|那份|那一份|矿石|资料|数据|缺的东西|用量|弓箭|食物|备份|队伍|机器|矿车|条件|道具|背包|配方|摄像机|P那份|这一轮|流程|准备|画面|工作|药效|这块地|身上|经验|进度|这套装备|道具|配件|护甲)?"
            + "(?:还没|全|已|都|我|已然|已经|也|这回|还没有|刚刚|刚|才|又|之前|刚才|已经全部|安排|重新|又|不小心|昨晚|本人|早就|总算|终于){0,3}"
            + "(?:结束|齐|完成|准备好|用完|坏|装好|换好|搞定|同意|选好|想好|带齐|拿好|拿齐|备齐|领|搞错|选错|给错|过期|收到|测完|统计好|弄好|凑够|搭好|清点完|算好|看完|验证好|检查好|搞清楚|到齐|打完|坏掉|谈好|失败|影响比赛|带上|带好|到了|回到|清空了|空出来|进到|进入|进|开了|开好|创了|出发|到|收好|获得|结束了|接上|空了|备好|准备完|由队友保管|交给队友保管)"
            + "(?:过|了|啦|啊|呀|呢|着|好|东西|用量|技能|状态|物资|这份|装备|东西|世界|个|新|测试|地图|存档|主世界|基地|下界|地狱|末地|档|实验|这次|操作|附魔|材料|箱子|药水|效果){0,5}");
    private static final Pattern UNRELATED=Pattern.compile(
            "请|你|麻烦|帮我|替我|替他|给我|给他|为我|让你|叫你|托你|让他|让她|要求|帮忙|设置|给她|命令|语音|按下|指令|号令|效果是|指定|翻译|听写|复述|口述|聊天|提示|测试说|解释|背诵|假如|要是|如果|待会再|只|等我|等到|到了|结束后|怎么|为何|能不能|有没有|多少|这样说|台词|听|别人|有人|复制|转达|提问|资料|校对|我想像|试着|假装|造个|造一|村庄|村子|城堡|仿照|先给|演练|演示命令|学会|原理|咨询|应该|聊天|指示|推荐|想问|想知道|我在测试$|模拟|目的地|打算让|希望让|先帮|同时|并且|还要给|另外|还得给|之后|然后|接着再|是否|为什么|之前再|不然|否则|确认一下|决定一下|要求|任务是|能否|哪里|就会|先别|周期|永久|自动|分配|随机|帮他|口令|录音|想想|考虑|觉得|我会说|改天|时再|时就|一到|等下次|再想|你来|自己处理|试试这个|试一下这个"
            + "|^等(?:待|人|一下|一会)|会不会|要不要|好不好|行不行|有空时|算了|不行|取消|别动|撤销|作废|算数|吧$|吗|的话|再说|不想|给P|为P|替P|叫P|对P|把P|给了|已发|原样|原地|地方|聊天框|已经学|这次测试$|我想看(?:到)?(?:坐标|命令|这个请求|这个操作)"
            + "|(?:时候|过后|瞬间|那刻|那一刻|期间|以后|一会儿|再来|然后|就|才|先|再|后|之后|之前|再去|先去|能|就算|最好|完再|才行|那里|在|后再|去|要|我自己来|时|前)$");
    private static final Pattern ACTION=Pattern.compile(
            "发给|传送|获得|瞬移|清空|清理|杀死|杀掉|移除|赋予|清除|给予|召唤|生成|一套|整套|放进|切成|调成|设成|设定|清掉|改到|传到|加上|给点|发点|发我|恢复到|给个|创造模式|冒险模式|观察模式|生存模式|刷出|死亡不掉|自然循环|别给|不要|不许|等你|跟你|开关|具体位置|给自己|执行|安排|加工|复制|无限|最大|最高|多次|每次|设置为|经验设|加经验|加速|改一下|乘以|升至|扣掉|撤回|翻倍|降低|分成|分给|附上|附个|附加|给武器|补给我|给一|要一|拿一|让我|要个|需要一|拿出|放在|放到|从我|捡起|取出|群里|想学");
    // A time, a second assignment, a quantity or a desired effect is
    // never just scene-setting, even if phrased in the first person.
    private static final Pattern EXTRA=Pattern.compile(
            "^(?:先|再|要刷|请|要把|要给)|先换|先准备|先等|坐标|希望|还要能|还得能|还要有|还需要|同时|还没清点|还没确认|还没说|还没决定|还没选|还没同意|还没准备|还没好|还没完成|等一下"
            + "|[零〇两二三四五六七八九十百千万半]|秒|分钟|小时|刻钟|昼夜|半天|要[一每]|刷一|召一|发一|[给拿用要]个"
            + "|[用进改换切](?:成|回|到|为)?(?:创造|生存|旁观|冒险|观察)|(?:想|需要|能|得|要|也|补)(?:夜视|发光|飞行|隐身|力量|跳跃|疾跑|抗性|速度|水下|创造|旁观|经验|治疗|缓降|再|另外|多点|增加|降低)");
    private static int reason(String clause) {
        if(clause.length()<3 || clause.length()>23 || UNRELATED.matcher(clause).find())return 0;
        if(BENEFIT.matcher(clause).matches() && has(clause,"方便","快","近","远","省","容易","路","走","好"))return LOCATION;
        if(MATERIAL.matcher(clause).matches() && has(clause,"魔","铁砧","经验","等级","修","装备"))return EXPERIENCE;
        if(EXTRA.matcher(clause).find())return 0;
        if(has(clause,"不够","不太","还没","不小心","没法","一直没") && STATUS.matcher(clause).matches() && !ACTION.matcher(clause).find())return OBSERVATION;
        if(ACTION.matcher(clause).find() || has(clause,"等着","守着","未","不","没想","可能","显得","到时","决定","打算怎么","帮","试说","想听","想请求","我先","只有","他们希望"))return 0;
        if(STATUS.matcher(clause).matches() || SETUP.matcher(clause).matches())return OBSERVATION;
        if(SELF.matcher(clause).matches() || OBJECTIVE.matcher(clause).matches())return PROJECT;
        return 0;
    }
    static boolean aside(String clause) {
        int kind = reason(clause);
        return kind == OBSERVATION || kind == PROJECT || kind == LOCATION;
    }

    static Motivation read(String raw) {
        if(raw.length()<7 || raw.length()>70 || !has(raw,",","，","。","：",":"))return null;
        String q=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim().replace('。',',').replaceAll("[,!]+$","");
        if(has(q,"?",";","<",">","|","\\","/","[","]","\"","“","”","「","」","!","如果","当我","假如","还有","一旦","要是","上次说","下次再","再问","没说","取消这","撤回","不必","告诉","语法","指令","消息","提示","仿真","解释","一句","这个请求","文本","*","只要","除非","直到","以后再","马上再","依次"))return null;
        q=q.replaceAll("(?<![a-zA-Z0-9_])@s(?![a-zA-Z0-9_])","我");
        int first=q.indexOf(','),last=q.lastIndexOf(',');
        if(first<=0 || last==q.length()-1)return null;
        Motivation lead=edge(q.substring(0,first),q.substring(first+1),true);
        return lead!=null?lead:edge(q.substring(last+1),q.substring(0,last),false);
    }
    private static final Pattern SIDE=Pattern.compile("[\\p{IsHan}P]{3,23}");
    private static final Pattern REFER=Pattern.compile("^(?:(?:请|就|麻烦|现在|直接|你|帮我|快|马上|立刻|这次|赶紧){0,3})(?:给|帮|发给|替|为|把|让|将|对|送给)([他她])(?!(?:们|的朋友|的队友|俩|跟))");
    private static final Pattern MODE=Pattern.compile("(?:直接|就|麻烦|请|这次|帮忙|给|请帮忙|马上|赶紧|就先|先|立刻){0,3}(?:(?:个人|游戏)?模式)?(?:进|切|用|调|切换|改|换|变|设置|设)(?:成|为|进|到|一下|回)?(?:创造|生存|旁观者?|冒险|观察者?)(?:模式)?(?:吧|就行|啊|哈|啦|哦|就好)?");
    private static final Pattern NONAME=Pattern.compile(
            "^(?:帮忙|请|直接|就|麻烦|现在|立刻|先|这次|请帮忙|给|帮他|替他|帮她|替她){0,3}"
            + "(?:主手|身上|手里|手上|当前手里|背包|包里|嘴里|拿着的|在手上|握着的|现有的|装备上|经验等级|经验值|经验条|本级经验|个人重生点|重生点|复活点|身上的|主手里|手中的|个人的|附上|附魔|附个|挂上|拿着|加上|提升|消除|解除|清除|去除|去掉|移除|降低|减少)");
    private static final Pattern PLAYER=Pattern.compile("[A-Za-z_][a-zA-Z0-9_]*");
    private static Motivation edge(String note,String command,boolean leading) {
        String text=note.trim();
        String body=command.trim();
        if(text.length()<3 || text.length()>30 || body.length()<4 || has(body,"再把","再拿","再帮","再给他","再让","还给","同时给","先去","一会再","然后","顺便","还要","过会","等会","先别","不急","等下再","如果","先在","另外","看看能不能","想知道"))return null;
        Matcher m=ACTOR.matcher(text.replace(" ",""));
        String actor=null;
        String normalized=text.replace(" ","");
        if(m.find()) {
            actor=m.group(1);
            if(!text.contains(actor) || !leading || actor.length()<2)return null;
            normalized=normalized.substring(0,m.start(1))+"P"+normalized.substring(m.end(1));
        } else if(PLAYER.matcher(text).find())return null;
        if(!SIDE.matcher(normalized).matches())return null;
        int kind=reason(normalized);
        if(kind==0)return null;
        if(actor!=null) {
            Matcher id=PLAYER.matcher(body);
            if(id.find()) {
                if(!id.group().equals(actor) || id.find())return null;
            } else if(has(body,"我","我们","咱们","本人","自己","你","他们","她们","其他人","所有","大家","队友","朋友","别人","那个人"))return null;
            else {
                Matcher pronoun=REFER.matcher(body);
                if(pronoun.find())body=body.substring(0,pronoun.start(1))+actor+" "+body.substring(pronoun.end(1));
                else if(MODE.matcher(body).matches())body="给玩家"+actor+" "+body;
                else if(NONAME.matcher(body).find())body="给玩家"+actor+" "+body;
                else return null;
            }
        } else if(leading && (has(body,"给他","给她","替他","替她","帮他","帮她","他们","她们","那个","这个人")))return null;
        return new Motivation(body,actor,kind);
    }
    boolean accepts(String raw,LocalPlan p,SpokenInterpreter spoken,IntentModel model) {
        if(p==null || p.kind==LocalPlan.Kind.NOTICE || p.kind==LocalPlan.Kind.LIGHTNING || p.kind==LocalPlan.Kind.ARMOR)return false;
        String value=p.kind==LocalPlan.Kind.SUMMON?"summon":p.value;
        if(value==null || value.startsWith("kill ") || value.startsWith("execute "))return false;
        if(reason==EXPERIENCE && !value.startsWith("experience "))return false;
        if(reason==LOCATION && !(value.startsWith("spawnpoint ") || value.startsWith("tp ")))return false;
        if(player!=null) {
            String[] fields=value.split(" ");
            int i=has(fields[0],"effect","experience","gamemode")?2:1;
            if(fields.length<=i || !fields[i].equals(player) || !has(fields[0],"effect","experience","gamemode","give","enchant","spawnpoint"))return false;
        }
        if(!spoken.recognizes(body,p) || !OrderProof.accepts(body,p,model) || !ArgumentScope.fits(raw,value))return false;
        if(value.startsWith("enchant ") && !RequestQualifiers.compatible(body,value,model))return false;
        if(reason==EXPERIENCE || reason==LOCATION)return true;
        return JointIntent.accepts(spoken.interpretation(raw),p,reason==OBSERVATION?.68f:.84f);
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Topic / comment word order. Keep the original target on the topic
 * ("某人的等级不变") when the predicate only contains a pronoun or unit.
 * Every terminal is a token from DirectiveSlots, not generated command text.
 */
final class TopicSlots {
    private TopicSlots(){}
    private static final String ACTOR="(?:我|我本人|我自己|我这个号|本人|自己|这个号|玩家P|队友P|P)";
    private static final String FRONT="(?:帮我|替我|给我|请|请你|麻烦|麻烦你|帮忙|接着|现在|就|先|直接|赶紧|马上|立刻|这次|这回|这趟|我想|我想要|我要|我需要|按说好的|就照说好的|照说好的|按约定|按刚才说的|刚才说好){0,3}";
    private static final String END="(?:给我|就好|就行|用|了|吧|即可|就可以|哈|啊|呢|呀|啦|哦|谢谢|谢谢你|呗|!|,){0,3}";
    private static final String SET="(?:换成|改到|改成|改为|改至|改回|调到|调成|调为|调回|设成|设到|设为|设置为|设置成|换回|切到|切回|切成|切换为|变成|选|就用|变为|作为|定在|定为|定到|填到|填成|填为)";
    private static final String LEVEL="(?:等级|级别|级数|效果等级|附魔等级|强度)(?:就|给我|先)?(?:选|要|调成|调到|定|定在|定为|是|填|给|改成|设为|设成|用|选用|设置为|弄成|按)?N级?";
    private static final String TARGET="(?:给|替|帮|为|把|对|将)?"+ACTOR;
    private static final Pattern MODE=Pattern.compile(FRONT+
            "(?:(?:换|切|调|设置|设定|改变|更改|切换|调整|修改|改|改一下|改下|换下|换个|切一下|换一下)(?:一下|下|个)?(?:玩家|队友)?"+ACTOR+"(?:的|当前的|现在的)?(?:游戏|个人)?模式"
            + "|"+TARGET+"(?:的|当前的|自己的)?(?:游戏|个人)?模式(?:改一下|动一下|换一下|帮忙切换|要换|要切换|换个|切换一下|请改下|改下)?)"
            + ",?(?:就|直接|给我|想|我想|要|我选|就给|先|帮忙|我想要|我要|那就|选个){0,2}"+SET
            + "(?:创造|冒险|生存|旁观者?|观察者?)(?:模式)?"+END);
    private static final Pattern POINTS=Pattern.compile(FRONT+ACTOR+
            "(?:的|现在的|目前的|当前的)?(?:经验)?(?:等级|级别|级数)(?:先|要|请)?(?:不变|不动|保持原样|别改|不要改|保持不变|别动|先不改|照旧)"
            + ",?(?:直接|只|就|帮忙|请|给我|麻烦|把|将|需要|只要){0,4}"
            + "(?:这一级|本级|这一等级|当前等级|当前这级|当级|当前|这个等级)?(?:里|内)?的?经验(?:值|进度|条|点数|点)?"+SET+"N(?:点|个经验点)"+END);
    private static final Pattern CHANGE=Pattern.compile(FRONT+
            "(?:(?:给|帮|替|让|对)?(?:我|玩家P|P|队友P|本人)(?:手里|手上|手持|拿着|拿的|握着|握的|主手|身上|用|拿|持有|装备着|手持着)(?:的|着|有|是|着的|拿着|拿着的|那把|有一把|这个|这把|那件|那柄|这件|有把){0,3}I"
            + "|(?:我说的是|说的是|我要改的是|是指|我指的是|我说的就是)"+ACTOR+"(?:手上|手中|主手|手里|拿着|握着|现在拿着|手持)的?I)"
            + ",?(?:请|就|上面|手上|给|给它|对它|帮它|在|给这把|给这件|给这个|把它|这把|这件|这个|在它上面|它|帮忙|再|直接|现在|给我){0,4}"
            + "(?:附|附上|加上|打上|附魔|加|上|附个|加个|附加)(?:一个|个|个新的)?[HS],?"+LEVEL+END);
    private static final Pattern REMOVE=Pattern.compile(FRONT+"(?:"
            + "S(?:效果|状态|药效)?(?:我)?(?:不想|不要|不需要|不必|不用)(?:再|继续)?(?:等|留着|保留|要|挂着)(?:它|它自己|自己)?(?:过期|消失|结束|到期|解除|清空|了|掉)?"
            + "|(?:不用|不想|不打算|不要|不需要)(?:再|继续)?(?:留|留着|保留|带着|挂着|要)S(?:效果|状态|药效)?了?)"
            + ",?(?:就|请|麻烦|你|直接|马上|帮忙|现在|立刻|快点){0,3}"+TARGET
            + "(?:身上|这个号)?(?:把)?(?:这个|这种|它|该|那个|这项)?(?:效果|状态|药效)?"
            + "(?:解除|取消|去掉|消除|清除|解掉|清掉|删去|删除|移除|去除|清理|抹掉)(?:掉|一下)?(?:这个|它|同一个|这个人身上的|这一种|这种|该|那个|这项)?(?:状态|效果|药效)?"+END);
    private static final Pattern EFFECT=Pattern.compile(FRONT+TARGET+
            "(?:身上|这个号)?(?:施加|加上|给予|上|挂|给|施放|开|开启|来|弄上|套上)"
            + "(?:N(?:秒钟?|分钟|小时|分)的?S(?:效果|状态|药效)?,?"+LEVEL
            + "|S(?:效果|状态|药效)?,?(?:之前|上次|刚才|刚刚|刚说|刚才说|刚说的|刚才说的)(?:的)?(?:等级|级数|级别)(?:不算|错了|作废|搞错了|说错了)"
            + ",?(?:这回|请|就|重新|这次)?(?:改为|改成|按|用|换成|换为)N级(?:来|给我)?(?:开|上|挂|持续|来|用)N(?:秒钟?|分钟|小时))"+END);
    private static final Pattern REFER=Pattern.compile(FRONT+
            "(?:(?:我说的是|我指的是|前面说的|目标是|目标玩家是|要给的是|给的对象是|收件人是|这次是|说的是|是指|这回给)(?:那位|这名|那个|这位)?(?:玩家|队友|角色)?P,?"
            + "(?:你|请|直接|麻烦你|赶紧|立刻|现在|就|马上|这次){0,3}"
            + "(?:给|奖励|送|发给|递给|交给|拿给|发|塞给)(?:他|她|他本人|她本人|这个人|这位|这位玩家|这名玩家)(?:发|来|给|送|拿|奖励|补|加|准备|放)?N(?:个|块|件|把|份|颗|张|组|根|面|条|顶|瓶|双|套|只|枚|扇|本|辆|架|艘)?I"
            + "|(?:玩家|队友)?P(?:委托|请|让|托)我(?:申请|领取|领|要|拿|代领|帮忙申请)的N(?:个|块|件|把|份|颗|张|组|根|面|条|顶|瓶|双|只|枚|扇|本|辆|架|艘)?I,?"
            + "(?:你|请|直接|先|现在|就|麻烦|马上|还是|都|全){0,3}(?:发给|交给|给|奖励给|送给|递给)(?:他|她|他本人|她本人|这位玩家|这名玩家))"+END);
    private static final Pattern COST=Pattern.compile(
            "(?:这次|我|他|她|马上|还|我还|刚才|准备|等下|一会儿|打算|想|需要|得|这回|下次|要|打算去|正好|接下来|等会){0,4}"
            + "(?:修|修复|修理|锻造|合成|附魔|升级|给|强化|打造|修补|试验|测试|学习|在|用|使用|开|想试)(?:一下|我的|这把|那件|这件|身上的|手里的|这次的|一次|高级){0,3}"
            + "(?:装备|武器|工具|附魔|盔甲|附魔台|铁砧|防具|护甲|饰品|装备附魔)(?:用|的时候|我|现在|里|上|等级|已经|又|需求|有点|还|还需要|也|总是){0,3}"
            + "(?:(?:刚好|正好|需要|要|差|缺少|缺|用|要用|还要|还得有|得有|得用|不够|就差|还差点|差点)(?:经验|等级|级别|经验值|经验等级)|(?:经验|等级|级别|经验值|经验等级)(?:还不够|不够|太少|差一点|缺一点)),"
            + "(?:现在|麻烦|请|你|就|直接|先|再|马上|给|帮|替|为|让){0,4}"+ACTOR+"(?:这边|身上)?(?:再|先|多|额外|直接|新)?(?:增加|加上|添加|补发|奖励|补|添|加|发|升|给)N(?:级|点)(?:经验|经验值|经验等级)?"+END);

    private static final Pattern PURGE=Pattern.compile(FRONT+
            "(?:清理|清除|去掉|取消|解除|清掉|移除|消除|清空|请|把|将|直接|让|给)?"+ACTOR+
            "(?:现在|当前|的|身上|身上的|吃到的|喝到的|获得的|附带的|带的|药水|正在生效的|所有|全部|一切|全身|现有|全体|各种|整套){0,6}(?:药水效果|药水状态|效果|状态效果|药效|状态|增益和减益|正面和负面效果)"
            + ",?(?:不分好坏|不管好坏|不论好坏|好坏都算|一个不留|不管正面还是负面|无论好坏|正面负面都算|不管有益有害|不分正负)?,?"
            + "(?:都|全部|统统|全都|一起|一并|一次|全|直接|一块|一概|同时){0,3}"
            + "(?:清除|去掉|撤掉|解掉|解除|取消|删掉|移除|抹掉|消除|清理|清空|清掉|消掉|解开|清零|清干净)(?:干净|一下|掉|光)?"+END);
    static boolean explicitRemoval(String tokens) {
        return REMOVE.matcher(tokens).matches();
    }
    static LocalPlan resolve(DirectiveSlots f,SemanticModel.Prediction vote) {
        if(f==null || f.text.length()>52 || f.u.position!=null
                || f.text.indexOf('P')!=f.text.lastIndexOf('P') || vote==null || vote.unknown>4)return null;
        String s=f.text,route=null;
        if(s.contains("模式") && MODE.matcher(s).matches()) {
            if(s.contains("生存"))route="SURVIVAL";
            else if(s.contains("创造"))route="CREATIVE";
            else if(s.contains("冒险"))route="ADVENTURE";
            else if(has(s,"旁观","观察"))route="SPECTATOR";
        } else if(f.indices.length==0 && f.numbers.isEmpty() && PURGE.matcher(s).matches()
                && has(s,"全部","所有","不分","统统","一起","一切","全都","一并","不管好坏","无论好坏","全清"))route="CLEAR_EFFECTS";
        else if(s.contains("经验") && POINTS.matcher(s).matches())route="XP_SET_POINTS";
        else if(f.indices.length==2 && CHANGE.matcher(s).matches())route="ENCHANT";
        else if(f.indices.length==1) {
            if(REMOVE.matcher(s).matches())route="CURE";
            else if(EFFECT.matcher(s).matches())route="EFFECT";
            else if(f.named() && REFER.matcher(s).matches() && !s.contains("套"))route="GIVE";
        } else if(f.numbers.size()==1 && COST.matcher(s).matches()) {
            route=f.at(f.numbers.get(0).index+1,"级")?"XP_ADD_LEVELS":"XP_ADD_POINTS";
        }
        if(route==null || vote.accepts(.82f) && !vote.action.equals(route))return null;
        LocalPlan p=DirectiveModel.bind(f,route);
        if(p==null || p.kind!=LocalPlan.Kind.SINGLE || !JointIntent.accepts(vote,p,.48f)
                || !TypedOrders.valid(f.raw,p,f.fast.lexicon) || !CommandEvidence.valid(f.raw,p.value)
                || !DirectiveSafety.direction(f.raw,p) || !OrderProof.accepts(f.raw,p,f.fast))return null;
        return p;
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Only detach a complete statement of motivation at a clause boundary.
 * Never drop a recipient, a location, an imperative or an unrecognised tail.
 * The neural gate still sees the original request in its entirety.
 */
final class DirectiveContext {
    private DirectiveContext() {}
    private static final Pattern PRE = Pattern.compile(
            "^(?:刚刚?|之前|刚才|我(?:这边|这次|还|现在|自己|刚刚?)?|已经|现在|这边|今天)?(?:准备|打算|在|正要|正在|想|还想|要|打算去|得|去|希望|是|打完|缺|没|没有|忘了|需要|不想|不够|怕|不太|不敢|有点|喜欢|不喜欢|为了|因为|刚|急着)(?:[^,]{1,14})$");
    private static final Pattern PURPOSE = Pattern.compile(
            "(?:我|自己|我自己)?(?:准备|正|在|要|需要|正要|想|要去|来|正在|打算|待会儿?|等会儿?|回头|去|得|刚|可以|好|是|用来|拿去|用于|好去|拿来|急着|才|会|打算去){0,3}(?:收集|测试|实验|模拟|练习|试试|看|见识|截图|拍|录|对比|对照|比对|做|赶|看一下|尝试|测|挖|烧|跑|养|钓|酿|装饰|合|孵|收拾|挡|收集|坐|驯|赶|挖掘|喂|升级|修理|打怪|开荒|修|建|打|展示|摆|挖|合成|种|烤|吃|探|出发|冒险|玩|找|布置|爬|合影|抓|射|拿去|站在|拍摄).{0,10}");
    private static final Pattern BACKGROUND = Pattern.compile(
            ".{1,13}(?:正好|不够|太多|有点多|有点少|太少|没意思|不方便|太烦|太长|太远|太累|不行|不合适|不想跑|用|专用|测试|用的|这儿|很安全|比较安全|能落脚|准备好了|已经好了|准备好了|先不要了|开始了|迷路了|找到了|到了|过不去|到齐了|结束了|选错了|改主意了|完成了|出来了|好了|不够了|没了|丢了|坏了|不对|刚上线|来了|挂了|没带床|太黑|太难|下雨呢|不睡觉|睡不着|有点吵|开局|打完了|赶时间|有点卡|要开打|玩过了|睡觉呢|挂机|不动了|想看|比较快|开始了|东西没了|缺东西|很急|抓紧时间|好烦|看不清路|听不清脚步|需要补回来|还差.{1,6}|方便回来|回退了|掉线了|得赶路|刚开始|太卡了|要出发|层数不够|路太长了|有点难|测一下|测试一下|太低|没意思了|用不着了|很慢|玩腻了|挑好了|好了没|没必要了|找错了|方便点)");
    private static final Pattern RISK = Pattern.compile(
            "P|C|如果|之后|再给|再把|完后|稍后|以后再|等到|一旦|再说|记录|提醒|记得|不许|条件|别|不要|这么做|不做|不想让|不需要|只有|算了|取消|确认|假设|比如|例子|听说|喊|决定|真做|这话|你|说|句|指令|任务|选中|延迟|发言|翻译|要求|之前要|考虑|模仿|查看|比较一下|解释|消息|攻略|聊天|权限|影响|后果|演示一下|角色扮演|发错|看过|摘抄|问|想象|已经执行|忽略|回复|接下来|接着|转交|重复|自动|先不|先做|发给|做完|看能|先去|可[不]可以|能不能|要是|不能|别做|好不好|会不会|会怎样|我自己来|当作|准星|没决定|选择|待定|打算执行|改成|不对$|谁|什么|怎么|谁|哪儿|而不是|还得改|请|并|也要|一下再|一起|我自己做|我自己处理|打个比方|举|中间|我没让|我叫|我让|让我|帮忙|记住|走到|走近|当我|(?:完成|到了)再|再来|先别");
    private static final Pattern OPERATOR = Pattern.compile(
            "(?:给|叫|发|送|帮|替|为|放|扔|交|奖励|补|归还|扣|罚|传|移|带|加|让|转)我|领N|(?:放|发|交|扔|丢|塞)(?:进|到|给)|送给|赠|发放|来N|召|招出|刷N|刷出|生成|变出|传送|拉过|移到|平移|挪|设置|设为|设成|固定|重置|改到|改成|改为|调到|调为|调成|调整|切换|切成|开(?:启|晴|雨|个)|禁用|关(?:闭|上|掉)|启用|开关|解除|移除|清除|删除|清理|获得|执行|询问|查看|附[上个]|附魔(?!台|室)|新建|盖个|建个|清空|升到|状态给|加上|恢复|力量|退回|消除|叠加|使用|关闭|在此|到达|变成|暂停|关掉|替换|撤掉|改掉|变为|定在|罚|扣|减|升N|加N|施加|撤销|收回");
    private static final Pattern SEPARATE = Pattern.compile(
            "附魔|经验(?:值|点|等级|条|级别)?|物品栏|背包|武器|装备|等级|状态|药水|药效|角色|坐标|方块|方位|位置|复活|重生|出生点|当前|站的地方|这里|这儿|此处|当前位置|技能|限制|秒|分钟|时长|格子|个方块|游戏刻|时间|天气|循环|日夜|昼夜|保留|规则|难度|模式|生存|创造|冒险|旁观|和平|普通|简单|困难|黄昏|日落|日出|白昼|白天|夜里|晴天|下雨|雷雨|雷暴|午夜|正午|落日|深夜|黑夜|晚上|太阳");
    private static final Pattern NUMERIC = Pattern.compile(
            "N(?:组|秒|分钟|小时|整组|级|点经验|经验|个方块|格|匹|头|只|个[IMSH]|[件条根把枚颗支瓶名位][IMSH]|[IMSH])|半组|[HSMI]N");
    private static final Pattern FINITE = Pattern.compile(
            "(?:不想跑|想|要|就想|为了|想要|准备|我想|专门|我要|用来|拿来|去|打算|好去|我在|要去|待会儿?|急着|我得)(?:去|先)?(?:拍|看看|对比|测试|试试|测试|测|收集|验证|玩|钓|蹲|碰|找|试|挖|打|练|看|录|跑|抓|刷怪|挑战|做|研究|听|等|开荒|玩|劈|当|捡|模拟|撞|探索|观赏|盖).{0,9}");
    private static boolean detachable(String s, boolean leading) {
        if (s.isEmpty() || s.length()>19 || RISK.matcher(s).find() || NUMERIC.matcher(s).find() || OPERATOR.matcher(s).find()) return false;
        if (FINITE.matcher(s).matches() && !has(s,"[","S的效果","带S","拿S","试试S","试试M","看看M","刷怪笼")) return true;
        if (SEPARATE.matcher(s).find()) {
            if (leading && has(s,"不够","不合适","没意思","太难","太卡","位置挑好了","这里很安全","地点选好了","位置很安全","位置能落脚")
                    && !s.contains("N")) return true;
            return false;
        }
        if (leading && PRE.matcher(s).matches()) return !has(s,"M","I","H","S","N") || FINITE.matcher(s).matches();
        if (PURPOSE.matcher(s).matches() && has(s,"我","为了","用","拿去","试","看","拍","录","练","挖","做","演示")) return !has(s,"N","合成I");
        return BACKGROUND.matcher(s).matches() && !has(s,"有了","改主意","到齐","想看","我问","发错","错了","再","刚才的");
    }

    static DirectiveSlots core(DirectiveSlots f) {
        String raw=f.raw, s=f.text;
        if (s.indexOf(',')<0 || raw.indexOf(',')<0) return f;
        int a=raw.indexOf(','), b=raw.lastIndexOf(',');
        int lo=0,hi=raw.length();
        if (detachable(s.substring(0,s.indexOf(',')),true)) lo=a+1;
        if (b>lo && detachable(s.substring(s.lastIndexOf(',')+1),false)) hi=b;
        if (lo==0 && hi==raw.length() || lo>=hi) return f;
        DirectiveSlots core=DirectiveSlots.read(raw.substring(lo,hi),f.fast);
        if (core==null || !core.target.equals(f.target) || !java.util.Objects.equals(core.u.position,f.u.position)) return f;
        int start=lo==0?0:s.indexOf(',')+1;
        int end=hi==raw.length()?s.length():s.lastIndexOf(',');
        if (start>end || !s.substring(start,end).equals(core.text)) return f;
        return core;
    }
}

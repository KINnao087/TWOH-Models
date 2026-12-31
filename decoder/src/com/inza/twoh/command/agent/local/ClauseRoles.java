package com.inza.twoh.command.agent.local;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Per-clause salience, learned from the same supervised spans as the boundary
 * model. No text is generated. Only a contiguous command can be isolated.
 */
final class ClauseRoles {
    private ClauseRoles() {}
    private static final String[] LABELS={"REMOTE","CORE","SIDE"};
    static boolean compatible(String[] a) {return Arrays.equals(a,LABELS);}
    private static final Pattern BINDING=Pattern.compile(
            "[PC?？]|挂起|挂着先|暂停|暂缓|延后|离线|上线|过会|缓一缓|稍等|先停|稍后|触发|自动|每次|复原|改回|调回|再改|还给|放进|收进|收回|入库|转交|附完|做完|完了|结束后|做了再|用完|放到|转给|装入|箱子里|合计|总数|一共|数量|上限|总量|总计|共N|取消|撤|作废|反悔|别|不要|不想|不许|不准|不要|不能|不用|不行|别去|不做|不改|不算|不算数|收回|忘了这|算了|没说|没让|没有让|没叫|打错|说错|还没定|不确定|不要急|没决定|不一定|还要|还得|另外|顺便|结束后|之后|以前|等到|等我|等他|前提|我下次|假如|假设|当作|一旦|只有|如果|要是|先得|之前|先要|才行|完成后|后再|的时候|时再|就给|提醒|延迟|同时|等会|待会|下次|情形|范围|半径|条件|前面|原来|一会儿|不急着|只在|仅在|重复|轮流|前提|最[多少]|至少|至多|以外|只给|仅给|全体|队伍|成员|每个人|所有人|玩家|满级|等级|经验条|坐标|上空|位置|出生点|重生点|复活点|脚下|物品栏|手上的|主手|副手|装备栏|维度|维持|持续|时间内"
            + "|命令|指令|台词|念|例子|样例|测试句|练习打字|教我|告诉|解释|复述|照着|朋友说|他说|我说|你说|问|输入|聊天|打字|打算|原话|牌子上|字样|模板|格式|演练|听说|能否|如何|为什么|到底|是不是|能不能|行吗|好吗|什么|怎么|对话|界面|改名|收费|禁止|锁定|解锁|保持|不动|留下|留着|只剩|代价|帮我|给我|送我|让你|请|麻烦|让我|为我|替我|给他|执行|转移|把我|删|杀|清除|传送|还原|恢复|建造|移除|召唤|生成|刷出|调到|设成|改成|切换|换成|给N|发N|送N|加N|扣N|增加|减少|加上|再来|一共|总共|或者|合计|共计|之后|播放|支付|结束就|死后|死亡|要N|等待|模拟|扮演|例句|翻译|生效|退货|客服");
    private static final Pattern AMOUNT=Pattern.compile(
            "N(?:刻|天|秒|分|时|米|格|级|段伤害|点经验|块|箱|组|份|名|件|把|只|头|头盔|个|瓶|颗|支|条|辆|轮后|次后|倍|人|种|位)");
    private static boolean aside(String s) {
        if (s.indexOf('N')>=0 && !s.matches(".*(?:这|第|上)N(?:段|轮|局|场|关|回|趟|次)[^N]*"))return false;
        return s.length()>=2 && s.length()<=22 && !BINDING.matcher(s).find() && !AMOUNT.matcher(s).find();
    }
    private static boolean agrees(SemanticModel.Prediction p,String kind,float min) {
        return p!=null && kind.equals(p.action) && p.accepts(min);
    }
    static LocalPlan resolve(String original,IntentModel fast,SemanticModel.Network typed,
            SemanticModel.Network surface,SemanticModel.Network spans,SemanticModel.Network roles) {
        if (roles==null || typed==null || surface==null || spans==null
                || original==null || original.length()>88 || RequestIntegrity.retractedQuote(original)
                || RequestIntegrity.reportsAction(original) || RequestQualifiers.unsupported(original.replace(" ",""))) return null;
        DirectiveSlots f=DirectiveSlots.read(original,fast);
        if (f==null || f.text.indexOf(',')<0) return null;
        String[] text=f.u.modelInput().split(",",-1),raw=f.raw.split(",",-1);
        if (text.length<2 || text.length>4 || text.length!=raw.length) return null;
        int start=-1,stop=0;
        for(int j=0;j<text.length;j++) {
            String part=text[j];
            if (part.length()<2) return null;
            text[j]="["+part+"]";
            SemanticModel.Prediction vote=roles.predict(String.join(",",text));
            text[j]=part;
            if (vote==null || vote.unknown>5) return null;
            if (agrees(vote,"SIDE",.85f) && aside(part)) continue;
            if(!agrees(vote,"CORE",.55f)) return null;
            if (start<0) start=j;
            if (j>start && stop!=j) return null;
            stop=j+1;
        }
        if (start<0 || start==0 && stop==text.length) return null;
        DirectiveSlots part=DirectiveSlots.read(String.join(",",Arrays.copyOfRange(raw,start,stop)),fast);
        if (part==null || !part.target.equals(f.target) || !Objects.equals(part.u.position,f.u.position)
                || !part.u.modelInput().equals(String.join(",",Arrays.copyOfRange(text,start,stop))))return null;
        SemanticModel.Prediction a=typed.predict(part.u.modelInput());
        SemanticModel.Prediction b=surface.predict(DirectiveModel.surfaceView(part.raw));
        if (a==null || !a.accepts(.55f) || !agrees(b,a.action,.55f))return null;
        SemanticModel.Prediction t=typed.predict(f.u.modelInput());
        SemanticModel.Prediction u=surface.predict(DirectiveModel.surfaceView(f.raw));
        boolean first=agrees(t,a.action,.5f),second=agrees(u,a.action,.5f);
        if (!first && !second) return null;
        if (!(first && second)) {
            SemanticModel.Prediction boundary=spans.predict(f.u.modelInput());
            if (!agrees(boundary,"S"+start+(text.length-stop),.85f))return null;
        }
        // Never let the segmentation student authorize an action on its
        // own. The unsplit request still needs semantic scope clearance.
        if (!DirectiveSafety.permitted(f,a.action) || !DirectiveCoverage.full(f,a.action)
                || PersonalAside.describesOperation(f.raw))return null;
        return DirectiveModel.checked(part,a.action);
    }
}

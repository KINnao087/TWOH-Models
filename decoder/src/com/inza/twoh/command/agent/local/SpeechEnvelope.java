package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Compositional acknowledgements. Only remove entire, accounted-for clauses
 * at the two edges. Keep every comma between the verb and its arguments.
 * A sentence about what the speaker said does not in itself authorize a
 * quoted command. Unknown clauses, dangling delimiters and questions stop.
 */
final class SpeechEnvelope {
    private SpeechEnvelope() {}
    private static final int UNKNOWN=-1, NEUTRAL=0, READY=1, COMMIT=2, PERFORM=4;
    private static final Pattern CUT=Pattern.compile("[,。:;!]+|(?<=[\\p{IsHan}]) +(?=[\\p{IsHan}])");
    private static final Pattern INPUT=Pattern.compile("[\\p{IsHan}a-zA-Z0-9_~^ +.,!。:;=“”「」『』\"\\-]+");
    private static final String REF="(?:我(?:刚刚?|现在|才)?(?:说|发|提|讲|喊|下达)的|这|这次的|那|上|刚才|刚刚|前面|上面|最后|刚才这|刚才那|刚刚这|上一|上面这|前面那|本|我这|这个|本次|这回|这一|刚说的|这是|这就是|这可是|是我|就是我|我|我本人|本人|咱|你|引号里|引号里的|给你的)";
    private static final String NOUN="(?:一|句|条|个|事|次|回|段|话|件|操作|事情|命令|请求|任务|动作|指令|要求|内容|决定|安排|的)";
    private static final String META="(?:"+REF+"){0,3}"+NOUN+"{0,5}";
    private static final String POLITE="(?:请你|请|帮我|给我|替我|拜托|麻烦你|麻烦|你|我|帮忙|去|可以|要你|让你|务必|能|真要|真想|想让你|需要你|就|还|还是|都|是|必须|得|真|一定|真心|真的|我想|我要求|正式|实际|认真|在游戏里|给我来|马上|立刻|赶紧|当场|直接|尽快|现在|这就|此刻|这会儿|当下|立即|立马|赶快|先|实际点|就地|快点|确实|抓紧|赶忙|眼下|这次|本次|这回)";
    private static final String END="(?:就行|一下|就好|下|起来|完成|过来|了|的|啦|嘛|吧|哈|啊|呀|哟|就可以|呢|好了|就成|出来|给我看|起来|即可|给我|到游戏里|一遍|生效|着办|哦|行了|就够了|呗|就对了){0,3}";
    private static final String AS_SAID="(?:照着|照|按|按照|就照|就按|根据|依照)(?:这|那|我|刚才|上面|原|你听到|我说的|你听到的|现在|刚刚|我的|这条|这句|现在的|这个|这次|原来|字面|此|要求|刚才那句|原样|这个意思|指令|命令|话|原话|原文|说的|发的|办|做|执行|样|句|条|内容|来|操作){1,5}";
    private static final String ACT="(?:去做|执行|生效|实施|照办|照做|动手|办理|落实|兑现|实现|操作|做|干|办|弄|搞|处理|开始|开工|开干|动起来|搞定|搞起来|实操|动真格|安排|来真的|就这么办|这么做|处理掉|行动|来吧|走起|付诸行动|来做|代劳|搞定它|开始干|整起来|跑起来|办妥|做成|实践|来一遍|来一次|上手|"+AS_SAID+")";
    private static final Pattern DO=Pattern.compile(META+POLITE+"{0,6}(?:"+AS_SAID+")?"+ACT+"{1,2}"+END);
    private static final Pattern FILL=Pattern.compile("(?:过了|这个|这条|这次|这回|好的|好吧|行|行了|好|嗯|嗯嗯|嗯对|对|是的|对呀|没错|那个|哈|真的|哎|诶|啦|是|是啊|成|麻烦了|谢啦|拜托|谢了|多谢|谢谢|有劳|请|拜托了|辛苦了|谢谢你|喂|对了|好啦|行啊|我说|有劳了|麻烦你了|好嘞|不用谢|啊|想来想去){1,4}");
    private static final Pattern YES=Pattern.compile(META+"(?:已经|就|正式|的|绝对|是|可是|才|可|真的|最后|亲自|专门|亲口|确切|明确|给你的|我|在|要|对|现在|的确|就是|确实|真心|本人|很|都|有|做了){0,5}"
            +"(?:确认|确认过|确定|确认无误|说定|说好|说真的|认真|真心|当真|来真的|真话|实话|算数|作数|算话|算真的|有效|生效|决定|定了|选定|承认|批准|许可|授权|同意|下令|发令|发出命令|提交|发布|下达|宣布|要求|明确要求|点头|算我确认|知道了|想清楚|决定好|想好|考虑好|说准|说对|听对|听懂了|没问题|没错|就这么定|拍板|正事|说正事|真格的|实打实的|确定要|要做的|操作要求|动真格|这就来|现在就要|就现在|马上|立刻|立即|当场|真要|直接来|确实需要|真需要|真要执行|想明白|真要你做)"+END);
    private static final Pattern DONE=Pattern.compile("(?:我|我这边|这边|咱们|你|咱|都|大家|这次|这会儿|这回|前面|上个|上次|刚才|这局|本局|上一轮|刚刚|现在|这场|这个|前提|条件|要求|环节|这一步|前面的|比赛|战斗|理论|设备|测试|试麦|麦|话筒|语音|录音|课|课程|教学|示范|练习|示例|例子|演示|打字|准备工作|暂停|休息|讨论|事情|手头的事|手头|玩笑|说笑|检查|手续|流程|话题|许可|口令|信号|授权|通知|消息|等待|时候|时机|客户端|刚好|总算|终于|早就|已经|都已|全都|已|全|刚|也|都|全部){1,6}"
            + "(?:好|结束|齐|齐备|完事|通过|就绪|到位|收到|批准|满足|备妥|到|就位|上线|回来|连进来|进来|准备好|准备完毕|到点|同意|弄好|收拾好|收拾妥|忙完|开完|讲完|学完|听完|看完|下课|试完|测完|停完|想完|说完|休息完|歇够|结束完|调试完|测试完|等到|确认过|做完|过关|办完|打完|过|搞定|暂停解除|解除|处理好|恢复|完成|完毕|搞好|完|到了|收工|完成确认|弄完|运行完|醒|开局|结束了|开始了|开了|听清楚|会说|会操作|懂|明白|排到|考虑好|想好|想清楚|发出)(?:啦|了|了哈|了啊|了吧|了哦|完毕|完了|好了|过了|无误|了呢|啦哈)");
    // A negation licenses only its explicit object; do not treat an
    // arbitrary clause containing 不/别/没 as if it were positive.
    private static final Pattern NO_DELAY=Pattern.compile(META+"(?:我|现在|都|就|你|先|已经|可|也|倒|真的|并|绝对){0,3}"
            + "(?:不用|不必|无需|无须|用不着|别|不要|不|没)(?:继续|再|一直|特地|往后|往下|留着|光|光是|只|只是|跟我|专门|去|说|再来|多|先|提前|等着){0,3}"
            + "(?:拖|拖延|拖到明天|延后|耽搁|拖着|挂起|往后拖|推迟|搁着|搁置|等|等我|等待|等指示|等通知|等信号|等到明天|等明天|等许可|等确认|等口令|等回复|等下次|等下回|改天|晚点|缓|缓一缓|问|问我|问一遍|确认|请示|征求意见|征得同意|犹豫|反悔|后悔|改主意|改变主意|打算反悔|收回|作废|撤回|回头|撤销|取消|退回|变卦|耍你|逗你|教我|讲解|解释|复述|测试|打比方|演示|示范|模拟|考虑|商量|彩排|排练|试麦|说笑|光说|展示|念一遍|讲步骤|教步骤|说说|再想|假设|提醒我|征询|讲原理|问能不能|再说)"+END);
    private static final Pattern REAL=Pattern.compile(META+"(?:并|我|已经|当真|这次|这回|真|可|确实|绝对|真的|真心){0,3}"
            + "(?:不是|并非|没有|没|不|别当成|别理解成|别以为是|不能当成|别当作|别当|不算)(?:个|句|跟你|在|要|是|说|讲|拿来|闹着|和你|对你|随口|只|想|测|给你|单纯|试着|叫你|让你|随便|拿你|打){0,3}"
            + "(?:玩笑|开玩笑|开个玩笑|说笑|梗|闹|笑话|段子|闹着玩|玩|闹着玩的|玩梗|说着玩|说着玩的|玩玩的|逗你|逗你玩|玩笑话|演戏|演习|口误|错|说反|说岔|理解错|说错|读错|听错|理解反|假话|托词|借口|敷衍你|乱说|随口说|说说而已|随便说|比喻|例子|举例|示范|举个例子|例句|举例子|打个比方|问|发问|提问|测试|测语音|测识别|试麦|练习|朗读|排练|彩排|台词|对词|假设|假如|假装|演示|打比方|模拟|引用|商量|问题|传话|聊天|试音|取消|反悔|收回|撤回)"+END);

    static int kind(String s) {
        if (s.isEmpty()||s.length()>22) return UNKNOWN;
        if (FILL.matcher(s).matches())return NEUTRAL;
        if (DO.matcher(s).matches())return PERFORM;
        if (DONE.matcher(s).matches())return READY;
        if (NO_DELAY.matcher(s).matches() || REAL.matcher(s).matches())return READY;
        if (YES.matcher(s).matches())return COMMIT;
        return UNKNOWN;
    }
    static String body(String raw) {
        if (raw==null || raw.length()>88) return null;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim();
        if (!INPUT.matcher(s).matches()) return null;
        String open="“「『\"",close="”」』\"";
        int left=-1,right=-1;
        for (int j=0; j<s.length();j++) {
            char ch=s.charAt(j);
            if(open.indexOf(ch)<0 && close.indexOf(ch)<0) continue;
            if(left<0 && open.indexOf(ch)>=0)left=j;
            else if(left>=0 && right<0 && close.indexOf(ch)==open.indexOf(s.charAt(left)))right=j;
            else return null;
        }
        String body;
        int status=0;
        if (left>=0) {
            if(right<=left+1)return null;
            body=s.substring(left+1,right);
            String side=s.substring(0,left)+","+s.substring(right+1);
            for(String part:CUT.split(side)) {
                if (part.trim().isEmpty())continue;
                int f=kind(part.replace(" ",""));
                if (f<0)return null;
                status|=f;
            }
            if((status & (PERFORM|COMMIT))==0)return null;
        } else {
            java.util.regex.Matcher m=CUT.matcher(s);
            int[] starts=new int[7],ends=new int[7];
            int n=0,prev=0;
            while(m.find()){
                if(n>=6)return null;
                if(m.start()>prev) {starts[n]=prev;ends[n++]=m.start();}
                prev=m.end();
            }
            if(prev<s.length()){starts[n]=prev;ends[n++]=s.length();}
            if(n<2)return null;
            int i=0,j=n;
            while(i<j){
                int f=kind(s.substring(starts[i],ends[i]).replace(" ",""));
                if(f==UNKNOWN)break;
                status|=f;i++;
            }
            while(j>i) {
                int f=kind(s.substring(starts[j-1],ends[j-1]).replace(" ",""));
                if(f==UNKNOWN)break;
                status|=f;j--;
            }
            if(i>=j || status==NEUTRAL)return null;
            body=s.substring(starts[i],ends[j-1]);
        }
        body=body.trim();
        return body.length()>=3 && body.length()<=76 && !body.equals(s) ? body:null;
    }
}

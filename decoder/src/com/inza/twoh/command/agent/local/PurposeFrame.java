package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.text.Normalizer;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A cause may carry the recipient ("Kai 看不清，给他夜视"). Carry that
 * name forward; never decide it is @s just because it was outside the verb.
 * Conversely an intended craft is not necessarily the item being requested.
 */
final class PurposeFrame {
    private PurposeFrame() {}
    private static final Pattern NAME=Pattern.compile("[a-zA-Z_][a-zA-Z_0-9]*");
    private static final Pattern RISK=Pattern.compile(
            "攻略|回想|回忆|听说|记住|提示|聊天|屏幕|打字|台词|错误|讲解|回放|稿子|字样|我才发现|要先|先看|先查|核对完|确认完|猜|能否|是否|那一刻|那刻|那时候|到时|为空|上次的|才开始|再开始|等着|等它|到齐|才算|怎么|此时|以后|要是|如果|假如|可能|当[他你我]|我会说|你|给我|请|再拿|再给|注意|收回|撤回|取消|放弃|撤销|刚才说|不是|不用|不要|不一定|不会|不该|不想|不能|不需要|不打算|不允许|不然|问|指令|测试语音|命令|例子|听见|听到|试音|如何|检查完|说|讲|翻译|练习打字|识别|记得|还没想|先等|不急|等会再|要等|才会|准备好再|以后|之前|之后|后再|那时|时候|的话|再来|等到|才行|提醒|倒计时|自动|需要先|必须|条件|为止|算了|有空|稍后|当前时间|几点|缺不缺|需要多少|还有几|赔偿|积分|百分|加钱|只有|还要|还想|我再|也得|怎么|一起给|其他人|他们|他俩|我俩|好像|错误|发[给放]|生成|杀死|召唤|送给|分给|清空|世界难度|改为|设为|切到|增加到|减少到|改动|任务是|上限是|发错|重复|保持不变|给他|帮他|下次|识别|练习念|[0-9零〇二两三四五六七八九十百千万]|[!?？:;~^@、]");
    private static final String ACTOR="(?:我本人|我自己|我这边|我这个号|本人|咱们|我们|我|他|她|P)";
    private static final String PREP="(?:这次|这局|这回|这一局|今天|现在|当前|这会儿|接下来|正好|正|准备|正准备|即将|将要|马上|待会儿|打算|要|得|想|想要|需要|正要|正打算|刚好|正在|刚刚|急着|很快|马上要|要去|打算去|新来|计划|还得|想去|会|在|先|去|必须|来|想试|要拿去|为了|方便|好|因为|总是|经常|老是|接着|重新|打算拿去|刚才|这场|刚|我好|急需|正缺|这趟)";
    private static final String GOAL="(?:合成|做|造|砌|种|建|搭|盖|修|装饰|铺|装修|装点|布置|用|挖|赶路|整地|过夜|减少|抵挡|恢复|提高|增加|减少|减轻|加快|提高|省|吃|喂|补|填|防|少受|跑|试|观察|练|看|刷|搬|拍|扔|采|钓|养|降落|飞|省|探索|潜水|游泳|下矿|下水|开荒|爬|喝|爬山|冒险|打|检查|体验|拿去|测试|对齐|验证|探|下去|战斗|捕|藏|打算用|玩|演示|测|练习|录|挑战|重来|重新开始|找|逃跑|潜|去|掉|保暖|增强|防止|节约|避免|熬过|回家|出门|出发|清理|学|试|拾取|继续|开采|展示|分辨|多拿|钓鱼|对付|抵抗|飞行|重建|赶|采集|赶工|收集|制作|收拾|发射|提高|研究|打造|强化|比较|浇|穿|孵|装|保|护|回|疗|进|引|修复|抵|战|存|庆祝|烧|剪|收拾|点燃|围|交易|跟[\\p{IsHan}]{1,5}交易|给[\\p{IsHan}]{1,6}做)";
    private static final Pattern PURPOSE=Pattern.compile(
            "(?:这局|这次|这回|接下来|今天|为了|好让|因为|现在|目前|待会儿|正好|等下|回头|新来|以后|方便)?(?:"+ACTOR+")?"+PREP+"{1,4}"+GOAL+"[\\p{IsHan}]{0,12}"
            + "|(?:好让|免得|好|方便|为了|便于|用来|用于|以免|省得|拿去|为)(?:"+ACTOR+")?(?:能|去|用来|可以|能够|接着|继续|先|再次)?"+GOAL+"[\\p{IsHan}]{0,12}");
    private static final Pattern SCENE=Pattern.compile(
            "(?:上次|这边|附近|外面|门外|里边|洞里|周围|里面|后面|当前|这儿|刚才|外边|下面|这里|这会儿|目前|这场|这局|这关|这张图|这次|这回|这趟|这波|这边的|今天|本次|游戏里|场景|之前|我|我的|现在|还有|最近|刚|刚才|演示区|我刚|刚刚|我们).{0,12}"
            + "(?:还没搭好|没搭好|还没建好|还没盖好|还没干完|需要我|干完了|没完工|不够用|没有了|要用了|不够安全|太暗了|太黑了|太难了|看不清|没领到|太亮了|太简单了|用完了|刚好用完|搞错了|记错了|弄错了|算错了|用错药了|加过头了|受伤了|中毒了|不够了|弄完了|发完了|已经结束|准备好了|收工了|完成了|打完了|已经录完|拍完了|已经备好|需要重新来|没给|已经用完|快用完了|要挖|要做|要修|练走位|拍照|有点特别|已经好了|开了个测试世界|太无聊了|出问题了|不是很够用|没有工具|没法做工具|做不到|不够|没地方放|没拿到|还差一点|在等|急着用|有点麻烦|不太方便|不对劲|有点不对劲)"
            + "|(?:周围|门口|外边|门外|下面|上面|洞里|屋外|附近|这里|前面|水里)(?:有|全是|还有|都是)(?:一大群|一群|一堆|很多|不少|成群的|好多)[\\p{IsHan}]{1,6}"
            + "|(?:这是|当作|算是|就当|这算是|算|作为|用作|就算|这次是).{1,8}(?:的)?(?:奖励|物资|礼物|报酬|奖品|惩罚|补偿|代价|测试|起点|基准|处罚)");
    private static final Pattern CRAFT=Pattern.compile(
            "(?:这回|我|我打算|现在|这次|为了|因为|要|想|想要|我正准备|这趟|要去|准备|打算|我需要|我得){1,4}(?:合成|制作|打造|做|修理|建造|搭建|升级)[\\p{IsHan}]{1,9}");
    private static final Pattern WANT=Pattern.compile("^(?:请|麻烦|直接|现在|这次)?(?:给|替|对|为|帮|让|请|送|发|奖励|扣|清除|清理|去掉|移除|清空|补|拿|加|挂|上|设置|调|改|换|切|调整|把|手里|主手|身上|当前|用|来|刷|召|生成|天气|时间|经验|我|难度|游戏|世界|物品|附|套|放|将|快|这边|玩家|按|从|以|请|[a-zA-Z_])");
    static boolean grouped(String raw,Utterance u,String value) {
        if(u.subjects.size()<2 || raw.indexOf('组')<0)return true;
        String t=u.text;int j=0;
        for(int i=0;i<t.length();i++) {
            if("IMSH".indexOf(t.charAt(i))<0)continue;
            if (j>=u.subjects.size())return false;
            SlotLexicon.Entry e=u.subjects.get(j++);
            if(i>=2 && (t.startsWith("半组",i-2) || t.startsWith("N组",i-2)) && e.item!=null) {
                if(!value.contains(" minecraft:"+e.item+" "))return false;
                if(t.startsWith("半组",i-2) && (e.stack%2!=0 || !value.endsWith(" "+e.stack/2)))return false;
            }
        }
        return true;
    }
    static String focus(String q) {
        if(q==null || q.length()>86 || !has(q,"，",",","。","："))return null;
        String s=Normalizer.normalize(q,Normalizer.Form.NFKC).trim().replace('。',',').replace(':',',');
        if(has(s,"?",";","「","“","\"","等会再","你再","请你再","转告","只要","一旦","随后","再给他","再给我","如果","只有","条件","命令","台词","触发","提问","撤回","先别","等我","以后再","必须"))return null;
        s=s.replaceAll("(?<![a-zA-Z_0-9])@s(?![a-zA-Z_0-9])","我");
        int mid=s.indexOf(','),last=s.lastIndexOf(',');
        if(mid<=0 || last>=s.length()-1)return null;
        String b=strip(s.substring(0,mid),s.substring(mid+1),true);
        if(b==null)b=strip(s.substring(last+1),s.substring(0,last),false);
        return b;
    }
    private static String strip(String outside,String inside,boolean prefix) {
        String body=inside.trim();
        String side=outside.replace(" ","");
        if(body.length()<4 || side.length()<2 || side.length()>22 || !WANT.matcher(body).find())return null;
        Matcher id=NAME.matcher(outside);
        String recipient=null;
        if(id.find()) {
            recipient=id.group();
            if(id.find() || recipient.length()>16 || recipient.length()<2)return null;
            side=side.replace("玩家"+recipient,"P").replace(recipient,"P");
            if(!side.matches("^(?:(?:这次|这回|这局|目前|现在|我的队友|队友|因为|为了))?P.*"))return null;
        }
        if(side.startsWith("先") || side.startsWith("接着") && !side.matches("接着(?:做|进行|继续)?[\\p{IsHan}]{0,6}(?:测试|实验|演示)") || side.startsWith("然后") || side.startsWith("要先"))return null;
        if(side.endsWith("时") || side.endsWith("后") || side.endsWith("前") || RISK.matcher(side).find() || side.indexOf('-')>=0 || side.contains("输入") || side.contains("听说")
                || side.contains("发生什么") || side.contains("告诉") || side.contains("想到") || side.contains("等到"))return null;
        if(!PURPOSE.matcher(side).matches() && !SCENE.matcher(side).matches() && !CRAFT.matcher(side).matches())return null;
        Matcher ids=NAME.matcher(body);
        boolean named=ids.find();
        if(recipient!=null) {
            if(named) {
                if(!ids.group().equals(recipient) || ids.find())return null;
            } else {
                if(!prefix || has(body,"我","自己","本人","大家","队友","你","那人","那位","有人","他们","她们"))return null;
                if(body.matches("^(?:给|为|替|帮|让|把|将)[他她].*"))body=body.substring(0,1)+recipient+" "+body.substring(2);
                else if(body.matches("^(?:给上|给个|给加|给来|给拿|给发|给挂|给补|给半|给[一二两三四五六七八九十0-9]).*"))
                    body="给"+recipient+" "+body.substring(1);
                else if(body.matches("^(?:挂上|加上|上个|上[一二两三四五六七八九十0-9]|身上|手上|手里|主手|附魔|附个|奖励|发|送|拿|清掉|去掉|移除|清空|切成|换成|帮忙换|帮忙切).*"))
                    body="给"+recipient+" "+body.replaceFirst("^帮忙","");
                else return null;
            }
        }
        if(!prefix && (side.startsWith("他") || side.startsWith("她")) && !named)return null;
        return body;
    }
}

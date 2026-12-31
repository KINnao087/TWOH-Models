package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Acknowledgements outside a complete imperative. The tiny classifier sees
 * only the wrapper, in place of the proposed imperative it sees '#'. It
 * cannot fill, guess or rewrite parameters. Accept only a unique affirmative
 * parse, with the untouched inside rechecked by the ordinary interpreter.
 */
final class ApprovalEnvelope {
    private ApprovalEnvelope() {}
    static boolean compatible(String[] labels) {
        return Arrays.equals(labels,new String[]{"REMOTE","ACK"});
    }
    private static final String OPEN="“「『\"";
    private static final String CLOSE="”」』\"";
    private static final Pattern CUT=Pattern.compile("[,。:;!]+|(?<=[\\p{IsHan}]) +(?=[\\p{IsHan}])");
    // Every part of a prospective wrapper must be accounted for. A
    // positive "now" beside another instruction is not permission to drop it.
    private static final java.util.Map<Character, String[]> WORDS=lexicalIndex();
    private static java.util.Map<Character, String[]> lexicalIndex() {
        String[] tokens=(
            "# 我 你 这 那 这一 那一 上面 先前 前面 刚才 刚刚 刚 发的 说 说的 刚说的 我发的 我说的 上面这 这次 这回 本次 请求 确定 要求 命令 指令 操作 行动 消息 话 事情 事 主意 意思 想法 决定 想来想去 方案 行 一行 句 一句 条 一条 个 件 件事 段话 句话 此 这个 主动 正式 明确 清楚 明白 真 来真的 认真 当真 肯定 真的 确实 有效 算数 作数 真实 实际 照常 确认 许可 授权 放行 同意 批准 获得 允许 发令 指示 选择 选好 选定 作准 结束 讲完 说完 学完 完事 完成 休息完 准备好 准备就绪 就绪 想好 想清楚 定好 定 说好 说准 说定 点头 有效 提交"
            + " 的 还 是 也 就 了 已 已经 过 吧 呢 啊 啦 哈 嘛 呀 了啊 诶 嗯 对 没错 好 是的 行 谢谢 谢啦 拜托 多谢 麻烦 劳驾 请 请你 你来 来 就是 还是 要 直接 现在 目前 马上 就地 当场 此刻 趁 赶快 赶紧 立即 本人 立刻 这会儿 当下 当即 一下 下 就行 即可 这么 这样 行了 实际上 都 按 照着 照 按照 依 原样 动手 执行 做 弄 办 操作 处理 开始 实施 落实 干 确认完 照办 照做 安排 生效 有用 马上办 真做 真弄 做到 进行 去做 开干 通过 继续 办理"
            + " 并不是 不是 没有 不用 不必 无需 无须 别 不 没 再 等 等待 通知 口令 许可 确认 拖延 犹豫 搁着 推迟 真的 问我 改主意 当玩笑 开玩笑 说笑 随口说 逗你 玩笑 没问题 假设 测试 打比方 玩梗 演示 见证 实测 模拟 练习 这就 这么定"
            + " 这边 这里 这儿 这头 那边 咱们 咱 我们 我这边 我这儿 那个 正 正是 确实 真正 需要 想 想要 可 可以 你来 上手 立马 实操 开干 动真格 落地 实现 兑现 代劳 去 做到 手头 当下 走起 走 赶快 抓紧 赶忙 当场 着手 现场 实打实 事情 请你 务必 真的 按原样 照样 按字面 理解 本意 意图 要求 问题 指示 决心 最后 本来 直接 正经 明确 当真 认准 真的 是真 按下 话 算 这么着 决心 说准 说定 说清楚 说好 说对 说到做到 说了算 说了就算 敲定 想明白 想清楚 确认无误 确认过了 核对 确认完 完毕 完了 完 妥 妥当 下令 命令下达 提交 发布 发出 宣布 原样 这行 引号 引号里 字面 文字 字 消息 本人 给你的 发出的 我本人 一遍 一回 对头 对啊 了哈 呗 噢 哦 诶 好的 啊对 点 认真的 就它 行了 对了 来真的 照这个意思 搞起来 搞 办理 来 让你 帮我 替我 快 开始做 动手做"
            + " 说过的 点头 开始 收到 许可 授权 放行 满足 通过 准备 就绪 已满足 齐 全部 完成 结束 前面 环节 上个 上局 那局 这局 关卡 比赛 比试 开场 打完 暂停解除 休息 恢复正常 操作完 忙完 结束 过去 课程 课 课本 理论 教程 示例 笔记 例子 看完 讲完 讲清楚 读完 听完 想完 讨论完 练完 说完 试完 试麦完 懂 听懂 看懂 话题 理论讲完了 说到这儿 说到这里 正题 回到正题 说起 这个意思 上线 连上 连进来 进来 回来 回到位 就位 到了 到位 拿到 许可 完毕 载入 加载 画面 已加载好 稳定 收拾好 收拾妥 搞定 忙完 歇够 休息完 睡醒 吃完饭 准备好 设备 正常 存档 世界 客户端 在 游戏 游戏里 都 没问题 我确认 已备妥 备妥"
            + " 不收回 不再卡了 不往后拖 不用再缓 不犹豫 不必再问 不用征求意见 不用教我 不用讲解 不用解释 不用再问 不用假设 不用等了 不是试着念 不要再等 不用模拟 不是举例 不是测试 不是演示 不是假设 没说错 没毛病 不拖了 不拖延 不开玩笑 不是开玩笑 没跟你闹 没在开玩笑 别再等 停了 接着做 给你的 明确要求 等我 不是说笑 别等了 不是玩笑 不是彩排 给你下的").split(" ");
        java.util.Map<Character,java.util.Set<String>> grouped=new java.util.HashMap<>();
        for (String term:tokens) if (!term.isEmpty()) {
            grouped.computeIfAbsent(term.charAt(0),ch->new java.util.LinkedHashSet<>()).add(term);
        }
        java.util.Map<Character,String[]> index=new java.util.HashMap<>();
        grouped.forEach((ch,terms)->index.put(ch,terms.toArray(new String[0])));
        return index;
    }
    private static boolean covered(String s) {
        boolean[] ok=new boolean[s.length()+1];
        ok[0]=true;
        for (int i=0;i<s.length();i++) {
            if (!ok[i]) continue;
            String[] terms=WORDS.get(s.charAt(i));
            if (terms!=null) for (String token:terms) if (s.startsWith(token,i)) ok[i+token.length()]=true;
        }
        return ok[s.length()];
    }
    private static final Pattern SUSPEND=Pattern.compile(
            "除非|你先|先确认|先问|先请|先看|先检查|确认一下|确认下|先跟|执行前|操作前|动手前|条件|备份|给我看|给我吧|试着|语感|原句|上下文|划掉|到此为止|照旧|没|未|不|别|无|勿|否|撤|作废|放弃|取消|作罢|推迟|以后|不要|要等|等|改天|晚点|稍后|延后|下次|明天|先停|暂停|作数吗|先放|停手|缓缓|先留|再动|再做|口误|错|退回|停一下|收回|不算|后悔|忽略|作弄|算了|玩笑|逗你|玩玩|随便说|举例|例句|念|提问|复读|学着|演示|讨论|练习|试说|测试句|测试麦|聊天|听说|好奇|教我|请教|翻译|说过|转述|引用|意思|如果|要是|万一|假|想象|时再|时才|的话|再说|一旦|只要|只在|之后|之前|后再|才可以|才能|的时候|当我|等会|再给|才行|记住|每次|吗|呢|怎么|哪|什么|谁|为啥|为什么|是否|建议|计划|打算|能不能|提醒|通知|我想问|打字|抄|听到|照念");
    // Some negatives remove a delay rather than the request. Only consume
    // the whole fixed predicate, not a general negator.
    private static final Pattern ASSERTION=Pattern.compile(
            "不收回了|不再卡了|不往后拖了|不用再缓了|不犹豫了|不必再问|不用征求意见|不用教我|不用讲解|不用解释|不用再问|不用假设|不用模拟|不是试着念|不是测试|不是模拟|不是演示|不是假设|不是举例|没毛病|不拖了|不拖延|不开玩笑|没跟你闹|没在开玩笑|不是说笑|不是玩笑|不是彩排|确认无误|暂停解除了|(?:不用|不必|无需|无须|用不着|别|不要)(?:再|一直)?(?:等(?:我|通知|回复|确认|口令|许可|明天)?|等待|问我|确认|征求意见|犹豫|拖延|搁着|推迟|犹豫了|留着以后办|留到明天)"
            + "|(?:不|没|不是|并非)(?:在|要|跟你)?(?:开玩笑|说笑|玩笑|逗你|随口说|说着玩|玩梗|改主意|用再考虑|是假设|是举例|演示|打比方)"
            + "|没(?:错|问题|意见|说错)|别拖到明天");
    private static final Pattern ARGS=Pattern.compile(
            "[a-zA-Z0-9_~^=+\\-]|[零〇两三四五六七八九十百千万]|(?:一|二)(?:级|份|组|条鱼|件物品|个|天|秒|刻|点|格|次|只|人|块|套)|玩家|他|她|它|队友|附近|别人|大家|全体|所有人|手里|身上|背包里|范围|地点|坐标|等级|级别|默认|最高|最低|最大|最小|至少|至多|剩下|一共|合计|个数|总数|数量|总计|只给|只对|只能|保证|代价|替换|继续|上次|上一|之前|以前|直至|直到|然后|还要|另外|外加|同时|再来|一起|并且|并给|顺便|顺手|先帮|接着|接下来|保持|循环|永久|每人|等价"
            + "|奖励|召唤|劈|闪电|刷|附魔|加上|加点|经验|发给|扣|减|奖励|清掉|清除|传送|打雷|下雨|难度|时间|天气|设置|改成|改为|设为|设成|模式|移动|位置|放在|设到|换成|释放|放到|地上|生成|启用|关闭|打开|切换|停止|玩家|返回|击杀|杀掉|消灭|盖|建造|删除|拆除|给予|修复|帮我查|补给");
    private static final Pattern AFFIRM=Pattern.compile(
            "来真的|立马|手头已|不收回了|不犹豫了|不往后拖了|不再卡了|接着做|确认|核对完|结束|拍板|下令|运行|来吧|走起|搞起来|准备就绪|授权|批准|我已经|我要求|我需要你|认真的|不用再问|不用征求|不用教我|执行|动手|动起来|照做|照办|照着|照我|照这|按这|按我|按刚|开始|确认|确定|我同意|同意了|许可了|批准|放行|可以了|行了|算数|作数|生效|有效|确定了|没问题|没错|准备好|就这样|就这个|就这么|按原样|安排|拜托|请你做|请你办|来吧|动吧|做吧|办吧|办了|做了|实现|落实|干吧|来真的|当真|认真|说定|说好|想好|决定|想清楚|讲完|说完|学完|已经.+了|现在|马上|立刻|立即|当场|直接|赶紧|这会儿|准备完|已就绪|好了|完了|结束了|到了|妥了|提交|发令|指令|命令|我要求|我要|正式|这就|真要|不用等|不必等|不必再等|授权|不改主意");
    private static boolean ok(SemanticModel.Network net,String wrapper) {
        if (wrapper.length()>38 || wrapper.length()<3 || !AFFIRM.matcher(wrapper).find()
                || ARGS.matcher(wrapper).find() || !covered(wrapper)) return false;
        if (SUSPEND.matcher(ASSERTION.matcher(wrapper).replaceAll("")).find()) return false;
        SemanticModel.Prediction result=net.predict(wrapper);
        return result!=null && result.unknown<=3 && result.accepts(.83f);
    }
    private static final Pattern INVALID_CORE=Pattern.compile("[“”「」『』\"!?。;:]");
    private static final Pattern ALLOWED=Pattern.compile("[\\p{IsHan}a-zA-Z0-9_~^ +.,!。:;=“”「」『』\"\\-]+");
    private static boolean inside(String body) {
        return body.length()>=3 && body.length()<=76
                && !INVALID_CORE.matcher(body).find();
    }
    private static String compress(String s) {
        StringBuilder b=new StringBuilder();
        for (int j=0;j<s.length();j++) {
            char c=s.charAt(j);
            if (c=='#'||Character.isLetterOrDigit(c)) b.append(c);
        }
        return b.toString();
    }
    static boolean supported(String request,String body,SemanticModel.Network net) {
        if (net==null) return false;
        String s=Normalizer.normalize(request,Normalizer.Form.NFKC);
        int start=s.indexOf(body);
        if (start<0 || s.indexOf(body,start+1)>=0) return false;
        String masked=compress(s.substring(0,start)+"#"+s.substring(start+body.length()));
        if (masked.length()<3 || masked.length()>38) return false;
        SemanticModel.Prediction p=net.predict(masked);
        return p!=null && p.unknown<=4 && p.accepts(.95f);
    }

    static String extract(String request,SemanticModel.Network net) {
        if (net==null || request==null || request.length()>88) return null;
        if (request.indexOf('，')<0 && request.indexOf(',')<0 && request.indexOf('。')<0
                && request.indexOf('“')<0 && request.indexOf('「')<0 && request.indexOf(':')<0 && request.indexOf('：')<0
                && request.indexOf(' ')<0 && request.indexOf('"')<0 && request.indexOf('！')<0) return null;
        String s=Normalizer.normalize(request,Normalizer.Form.NFKC).trim();
        if (s.indexOf('?')>=0 || s.indexOf('#')>=0 || !ALLOWED.matcher(s).matches()) return null;
        int left=-1,right=-1;
        for (int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if (OPEN.indexOf(c)<0 && CLOSE.indexOf(c)<0) continue;
            if (left==-1 && OPEN.indexOf(c)>=0) left=i;
            else if (left>=0 && right==-1 && CLOSE.indexOf(c)==OPEN.indexOf(s.charAt(left)))right=i;
            else return null;
        }
        if (left>=0 && right>left) {
            String body=s.substring(left+1,right).trim();
            String wrapper=compress(s.substring(0,left)+"#"+s.substring(right+1));
            return inside(body) && ok(net,wrapper) ? body:null;
        }
        if (left>=0)return null;
        String[] parts=CUT.split(s);
        if (parts.length<2 || parts.length>5)return null;
        String single=null;
        for (int i=0;i<parts.length;i++) {
            String body=parts[i].trim();
            if (!inside(body))continue;
            StringBuilder wrapper=new StringBuilder();
            for (int j=0;j<parts.length;j++)wrapper.append(i==j?"#":compress(parts[j]));
            if (!ok(net,wrapper.toString()))continue;
            if (single!=null)return null;
            single=body;
        }
        return single;
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Prove a single destination expressed as a vector. The entire phrase
 * must be covered; each distance must have a direction. Explicit steps,
 * moving relative to a second player and collisions remain server tasks.
 */
final class MotionPhrase {
    private MotionPhrase(){}
    private static final String COMMON="我 我自己 自己 本人 我本人 我这个号 我这边 玩家 朋友 队友 P 人物 角色 我们队友 的 人 这个 当前 现在 目前 此刻 此时 这次 这回 就 直接 正式 立即 一下 N下 一次 N次 先 请 请你 您 你 麻烦 麻烦你 劳烦 劳驾 帮忙 给 给我 帮 帮我 请帮忙 请帮我 为 替 替我 对 让 将 把 要 是 我想 想要 需要 就是 想 好 这 这个 吧 啊 哈 呗 呀 啦 哦 谢谢 了 就可以 就行 就好 , ! 。 、";
    private static final String MOTION="传 传送 瞬移 TP 拉 拽 送 带 移 挪 调 移动 偏 偏移 位移 平移 挪动 飞到 转移 到 至 往 去 那边 那里 那儿 过去 过来 来 传过去 那个 位置 地方 格 格子 米 方块 个方块 距离 所在 这里 这儿 那格 站的 所站 站着 脚下 当前点 位置点 脚下算 所在的 所处 原点 原位 坐标 传送点 点 处 外 格外 目的地 目标 落点 设定 照 按 确定 那个点 此处 那个位置 这个点 该点";
    private static final PhraseCover COVER=new PhraseCover(COMMON,MOTION,
            "从 以 由 算 算起 开始 出发 相对 相对于 对于 参考 作为 当作 为 参考点 起点 基准 中心 基点 参照 原地 参照点 直线 再 向 朝 往 沿 沿着 朝着 向着 顺着 正 方向 数 量出 量 调整 改 改变 坐标轴 " +
            "东 南 西 北 上 下 方 边 侧 面 轴 正向 负向 正方向 负方向 正 负 东西轴 南北轴 高度轴 增加 减少 加上 加 减去 减 提高 降低 增大 缩小 升高 抬高 上升 上移 下移 下降 降下 " +
            "同时 一并 且 并 并且 和 与 加上 共 交点 合成 按照 不动 其他不变 其余不变 其他轴不变 其他坐标不变 N");
    private static final PhraseCover COORDS=new PhraseCover(COMMON,MOTION,"到达 移到 具体 位置是 定为 绝对 相对 按照 坐标点 目标点 目标位置 给出的 数值 C");
    private static final Pattern REJECT=Pattern.compile(
            "暂时|先.{0,24}(?:然后|再|之后|以后|接着|接下来|接下来再)|先后|按顺序|第|分别|全部|来回|然后|各自|之后|等会|停留|经过|前方|后方|跟着|相反|重复|往返|在那|再把|再让|再来|再传|再移|再挪|再送|这边的|方块上|方块下|我和|和我|我跟|和P|P和|P在|P的|从P|以P|相对P|按P|以他|那个人|到P|去P|相对于P|朝P|再去|先去|先到|前后|斜|东[南北]|西[南北]|上下|左右|朝向|^传说|各传|先传|[0-9]次");
    private static final Pattern VERB=Pattern.compile(
            "瞬移|传(?!送门)|移动|位移|平移|挪|调整|送到|拉到|送去|带到|带去|移到|往.调|向.调|朝.调|[东西南北上下]移|把我往|把我朝|把我向");
    private static final Pattern NAMED=Pattern.compile(
            "(?:把|让|将|传|传送|拉|送|挪|移动|带|移)(?:玩家|这名玩家|队友|朋友)?P|P(?:现在|要|需要|这次|直接)?(?:传送|瞬移|传到|移动|挪到|移到|去)");
    // Two perpendicular components leading to one destination. A route
    // with separate verbs or a named reference frame still goes to the API.
    private static final String STEP="(?:往|向|朝|偏|正)?[东西南北](?:向|方|边|侧|面|方向)?N(?:格|个方块|米)";
    private static final String DIAGONAL=STEP+"(?:,|、|再|加|和|并|以及|且)?"+STEP;
    private static final Pattern ONE_VECTOR=Pattern.compile(
            "(?:现在|麻烦|请|帮我|直接|就|这次|现在就|马上){0,3}"
            + "(?:以我为原点|从这儿算|从这里算|从我这算|从我当前位置算|按我现在的位置|以我为中心|以我现在的位置为起点|从这里出发|以我为起点),?"
            + "(?:(?:把我|将我|让我)?(?:传|瞬移|传送|移|挪)(?:我)?(?:去|到|至)?"+DIAGONAL+"(?:的)?(?:地方|位置|格子|那格|那里|那边|点)?"
            + "|"+DIAGONAL+",?(?:把|将)(?:我|玩家P|P)(?:传|移|挪|传送|瞬移)(?:到|去|至)(?:此处|这儿|这个点|那个点|那里|那格|这个位置|那个位置))"
            + "(?:啊|哦|吧|哈|谢谢|就行|就好|啦|!|,){0,2}");
    private static final Pattern EXTENT = Pattern.compile("[NU](?:格|米|个?方块)");
    private static final PhraseCover COMPLEMENT = new PhraseCover(
            "的 那 这 那个 这个 层 点 处 位置 地方 高度 坐标 距离 方向 方位 那里 那格 去 目标点 落点 偏移 处",
            "正 东 西 南 北 上 下 方 面 边 侧 轴 其他 其余 别的 其它 不动 别动 不变 保持 原样 不改 保持不变",
            "啊 哦 呀 哈 吧 啦 呗 嘛 吗 谢谢 就行 就够 就好 就可以 就可以了 , ! 。 、");

    /** A predicted movement is not proof that the entire request is a
     * movement. Account for the text after the last measured component,
     * without deleting it and retrying the command. A consequence is not
     * a destination. Boilerplate in front of the amount is not a licence
     * to attach arbitrary text afterwards. */
    static boolean entire(String text, SlotSequence sequence, SpokenInterpreter readers) {
        if (sequence == null) return false;
        java.util.regex.Matcher distance = EXTENT.matcher(sequence.input);
        int end = sequence.input.length();
        while (distance.find()) end = distance.end();
        if (end == sequence.input.length()) return true;
        String tail = sequence.input.substring(end).replace('U','N');
        if (spatial(tail)) return true;
        StringBuilder suffix = new StringBuilder();
        for (int j = end+1; j <= sequence.input.length(); j++) suffix.append(sequence.words[j]);
        String words = suffix.toString();
        if (spatial(words)) return true;
        // A measured point, the instruction to move there, and a
        // separate motivation can occupy different clauses.
        String[] chunks = words.split("[,。:;!、…]+");
        if (chunks.length > 1) {
            int seen = 0;
            for (String chunk : chunks) {
                if (chunk.isEmpty() || spatial(chunk) || ContextLicense.supportsAfter(chunk)
                        || Motivation.aside(chunk)) continue;
                seen++;
            }
            if (seen == 0) return true;
        }
        if (FrameConsent.remainder(text,words,readers)) return true;
        // A final adjunct can be hard to assign to the spatial grammar.
        // Require agreement with the full instruction, not just an
        // apparent imperative in front of the last distance.
        if (readers.scope == null || FrameConsent.pending(words)) return false;
        SemanticModel.Prediction extra = ClauseEvidence.tail(readers,sequence.input.substring(end));
        if (!ClauseEvidence.strong(extra,"ADJUNCT",.995f)) return false;
        String view = sequence.input.replace('M','O').replace('I','O').replace('B','O');
        return ClauseEvidence.strong(readers.realization.predict(view),"MOVE",.96f)
                || readers.confirmedContext("|"+words);
    }

    private static boolean spatial(String tail) {
        if (COMPLEMENT.covers(tail)) return true;
        // A verb after an offset can describe moving to the point just
        // measured. General polite introductory words alone cannot.
        return COVER.covers(tail) && (VERB.matcher(tail).find()
                || has(tail,"移","拉","送","带","到","去","来","偏","距离","方向","坐标"));
    }

    static LocalPlan exactVector(DirectiveSlots f) {
        return f!=null && f.numbers.size()==2 && ONE_VECTOR.matcher(f.text).matches()?resolve(f,"MOVE"):null;
    }
    static LocalPlan resolve(DirectiveSlots f, String a) {
        String s=f.text;
        if(!VERB.matcher(s).find() || REJECT.matcher(s).find() || f.indices.length!=0
                || s.indexOf('P')!=s.lastIndexOf('P') || f.named() && (!NAMED.matcher(s).find()
                || f.from("我也","传我","传送我","我传","把我","将我","让我","移我","送我","挪我")))return null;
        if(a.equals("TP_COORD") && f.u.position!=null) {
            if(!COORDS.covers(s) || !f.numbers.isEmpty() || s.indexOf('C')!=s.lastIndexOf('C'))return null;
            return PositionSlots.resolve(f,a);
        }
        if(!a.equals("MOVE") || f.u.position!=null || !COVER.covers(s) || f.from("不动","N次N","格N次","格外N","格再N"))return null;
        if(!has(s,"我","P","瞬移","传送","平移","移动"))return null;
        // All numbers (including the second independent component of a
        // diagonal) must be covered by the vector binder, never a bag of signs.
        return RelativeMotion.phrase(f);
    }
}

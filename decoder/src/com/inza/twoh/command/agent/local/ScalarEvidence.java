package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Last-mile check on the integer domain of an already compiled plan.
 * This never proposes an operation. Older specialists may drop an
 * unsupported sign or multiplier, or lex a scientific-notation number
 * as a player. A partial parse is not an instruction for a smaller grant.
 */
final class ScalarEvidence {
    private ScalarEvidence() {}

    private static final String DIGIT = "[0-9零〇一二两三四五六七八九十百千万俩仨]";
    private static final String UNIT = "(?:个|本|张|颗|件|瓶|箱|块|把|名|座|条|份|头|只|匹|根|枚|双|支|盏|发|桶|碗|片|辆|扇|卷|顶|面|位|组|道|格|米|秒|分|小时|天|刻|点|级|倍)";
    private static final Pattern IMPRECISE = Pattern.compile(
            "(?:[好若]几|若干|好些|许多|(?:这么|那么|一样|同样|有多|如此)多|几[十百千万]|(?<![总件次人个])数[十百千万]|上[百千万]|[十百千万]几|"
            + DIGIT + "(?:来|多|余|左右)|(?:任意|相同|最大|最小|不限)数量的?|尽量多的?)" + UNIT
            + "|" + DIGIT + "(?:至|到|或|或者|[~～–—])" + DIGIT + "+" + UNIT);
    private static final Pattern AMBIGUOUS_NAME = Pattern.compile(
            "(?<![A-Za-z_0-9])[0-9]++(?:[eE][+-]?[0-9]++|[_,+^%-][0-9]++|[A-Za-z_][A-Za-z_0-9]*+)\\h*+(?!把(?:当前|经验|我的|身上|全部|现在|等级|药水|主手))" + UNIT);
    private static final Pattern PARTIAL = Pattern.compile(
            "(?<![组分])半(?:个|本|张|颗|件|瓶|块|把|名|条|份|头|只|匹|根|枚|双|支|桶|片|发|道|级)");
    // A package, box or bundle is not an item count. Registry words are
    // masked first; a stack is the one size available in the registry.
    private static final Pattern COLLECTIVE = Pattern.compile(
            "(?:" + DIGIT + "|半|满|整)(?:大|小|整|满|个|整个|大半)?(?:包(?!裹里)|袋|捆|箱子?|车|麻袋|仓库|筐|篮|背包|栏)"
            + "(?=的|半|(?!里|内|中|格|位)\\p{IsHan}{0,4}[IBMKS])");
    private static final Pattern CAPACITY = Pattern.compile(
            "(?:装得下|装满|能装|装下|能放|放得下)(?:的|多少|几|全部)");
    private static final Pattern EXTRA_KIT = Pattern.compile(
            "(?:套|身|副).{1,28}(?:再|又|另|还|多).{0,6}(?:一|1|整|全)(?:整|全)?(?:套|身|副)");
    private static final Pattern BAD_NUMBER = Pattern.compile(
            "(?:负的?|[-−])" + DIGIT
            + "|[壹贰貳叁參肆伍陆陸柒捌玖拾佰仟萬亿億兆]" + UNIT
            + "|" + DIGIT + "[亿億兆]"
            + "|" + DIGIT + "(?:[.×*÷⁄/]|分之|点)" + DIGIT + "++(?!组)" + UNIT);

    // Both effect give and weather write absolute fields. They cannot
    // express a difference from the current value or compare to a prior
    // duration, unlike experience add and time add. Only veto a proposed
    // absolute write; never infer an operation or an argument here.
    private static final String CHANGE =
            "(?:增(?:加)?|减少?|加|升|降|提升?|提高|降低|调高|调低|加强|减弱|多|少|高|低|长|短)";
    private static final String SHIFT =
            "(?:再|多|少|给我|往上|往下|向上|向下|往前|往后|额外|另外|继续)";
    private static final Pattern RELATIVE_MEASURE = Pattern.compile(
            "(?:多加|延长|缩短|续上|续期|额外增加|再延续|延时|叠加|"
            + "(?:等级|级别|时间|时长|强度|秒数|放大器)" + SHIFT + "{0,2}" + CHANGE
            + "|(?:比|较)[^,。!?;]{1,10}?" + CHANGE
            + "|(?:再|额外)?(?:多|少)(?:持续|维持|保持|给|留))"
            + "(?!至|为|到)(?:持续|维持|保持)?(?:了|个)?" + DIGIT + "+(?:级|秒|分|小时|刻|档)"
            + "|放大器" + SHIFT + "{0,2}" + CHANGE + "(?:了)?" + DIGIT);
    // Extending an existing status is not the same as applying a new
    // status. Weather can be maintained for a fixed period from now.
    private static final Pattern CONTINUE_STATUS = Pattern.compile("延续" + DIGIT + "+(?:秒|分|小时|刻)");
    private static final Pattern DISPLAY_TARGET = Pattern.compile(
            "[SB](?:的|效果|状态|药水|药效){0,2}(?=" + OrderProof.UI_ONLY.pattern() + ")");
    // A measured precondition cannot be represented by an unconditional
    // one-shot plan. Do not count a digit in a name as a free measurement.
    private static final Pattern REQUIREMENT = Pattern.compile(
            DIGIT + UNIT + "[^,。!?;]{0,8}的话(?=.)");
    // A measure that has already elapsed cannot populate the duration
    // of a new command. This constraint can veto an output, not infer one.
    private static final String INTERVAL = DIGIT + "+(?:分|秒)钟?";
    private static final Pattern ELAPSED = Pattern.compile(
            "(?:等|忍|熬|耗|用|过去|经过|休息|等待|玩|打|挂机|发呆|赶路|跑|坐|站|睡|躺|停留|忙)了" + INTERVAL
            + "|" + INTERVAL + "(?:的)?(?:我|我们|你|他)?(?:早|早就|已经|已|都|刚|刚刚){0,3}"
            + "(?:等完|等够|过去|过完|过了|熬完|用完|耗尽)");
    private static final Pattern FLOOR = Pattern.compile(
            "(?:扔|丢|掉|放|投|抛|撒)(?:到|出|在|去|向|往|到我|在我)?(?:地面|地上|脚下)"
            + "|(?:丢|抛|扔|撒|投掷)(?:到|在|向|往)(?!(?:我|他|她)?的?(?:背包|包里|物品栏|物品格|手上|身上))"
            + "|(?:丢|抛|扔|撒|投掷)(?!(?:到|进|在|向|往)?(?:我|他|她)?的?(?:背包|包里|物品栏|物品格|手上|身上))[^,。;?!了]{1,5}(?:上面?|下边?|里边?|旁边)(?=$|[。!?吧啊呗呢])"
            + "|(?:脚边|地上|地面上?|地板上)(?:再|去|让我|自己)?(?:捡|拾取|捞)"
            + "|(?:摆放?|放置?|投|扔|丢|抛|撒)(?:到|在|往|向|于|去)?(?:我|他|她)?的?(?:正|斜)?"
            + "(?:[左右](?:边|侧|方|手边)|[前后](?:面|边|方)|头顶|身后|面前|脚边|脚下)"
            + "|(?:别|不要|不许|不准)(?:放|发|塞|进|存|往)(?:进|入|到|去|在)?(?:我|他|她)?的?(?:背包|物品栏)");

    private static String surface(String text, SlotLexicon terms) {
        // Preserve number spelling. A digit inside a player's name and
        // a Chinese magnitude inside a registry word are not numbers.
        SlotSequence seq = SlotSequence.tokenize(text.replace("@s","我"),terms);
        if (seq == null) return text.replace(" ", "");
        StringBuilder b = new StringBuilder();
        for (int i = 1; i <= seq.input.length(); i++) {
            char token = seq.input.charAt(i-1);
            if (seq.entries[i] != null || token == 'P') b.append(token);
            else b.append(seq.words[i]);
        }
        return b.toString();
    }

    // A stuck voice decoder can emit the same fragment over and over.
    // A repeated instruction is not permission to run it once or N times.
    private static boolean periodic(String input) {
        int n = input.length();
        if (n < 3) return false;
        int period = (input + input).indexOf(input, 1);
        return period <= n / 3;
    }

    static boolean valid(String text, LocalPlan plan, SlotLexicon terms) {
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE) return true;
        String raw = Normalizer.normalize(text, Normalizer.Form.NFKC);
        if (!RecipientEvidence.preserves(raw,plan)) return false;
        String flat = raw.replace(" ", "");
        if (periodic(flat) || !FieldCoverage.compatible(raw,flat,plan,terms)) return false;
        if (plan.value.startsWith("give ") && (RecipientEvidence.fused(raw,plan.value)
                || FLOOR.matcher(flat).find())) return false;
        if (plan.kind == LocalPlan.Kind.ARMOR && FLOOR.matcher(flat).find()) return false;
        if (flat.contains("的话") && REQUIREMENT.matcher(surface(raw,terms)).find()) return false;
        if (plan.value.startsWith("give x") || plan.value.startsWith("give X")) {
            SlotSequence seq = RecipientEvidence.read(raw,terms);
            String name = plan.value.split(" ")[1];
            if (seq != null) for (int i = 2; i <= seq.input.length(); i++)
                if (name.equals(seq.words[i]) && RolePolicy.postfix(seq,i)) return false;
        }
        if ((plan.value.startsWith("effect give ") || plan.value.startsWith("weather "))
                && (flat.contains("半秒") || RELATIVE_MEASURE.matcher(flat).find())) return false;
        if (plan.value.startsWith("weather ") && plan.value.lastIndexOf(' ') > 7
                && ELAPSED.matcher(flat).find()) return false;
        if (plan.value.startsWith("effect give ") && !plan.value.contains(" 30 0")) {
            java.util.regex.Matcher past=ELAPSED.matcher(flat);
            if (past.find()) {
                // If a different time expression is also present, let
                // the remaining checks validate it against the plan.
                String remaining=flat.substring(0,past.start())+','+flat.substring(past.end());
                if (!Targeting.has(remaining,"秒","分钟","分半","半分","小时")) return false;
            }
        }
        if (plan.value.startsWith("effect ") && (DISPLAY_TARGET.matcher(surface(raw,terms)).find()
                || CONTINUE_STATUS.matcher(flat).find() || flat.contains("符文"))) return false;
        boolean count = plan.kind == LocalPlan.Kind.ARMOR || plan.kind == LocalPlan.Kind.SUMMON;
        if (plan.kind == LocalPlan.Kind.SINGLE) {
            String command = plan.value;
            count = command.startsWith("give ")
                    || command.startsWith("summon ") && command.endsWith(" ~ ~ ~");
            // Coordinates, clocks and calendar units have separate grammars.
            if (!count && !command.startsWith("effect give ") && !command.startsWith("experience ")
                    && !command.startsWith("weather ") && !command.startsWith("enchant ")) return true;
        }
        if (AMBIGUOUS_NAME.matcher(raw).find()) return false;
        String s = surface(raw,terms);
        if (count && (COLLECTIVE.matcher(s).find() || CAPACITY.matcher(s).find())) return false;
        if (plan.kind == LocalPlan.Kind.ARMOR && EXTRA_KIT.matcher(raw).find()) return false;
        if (BAD_NUMBER.matcher(s).find() || count && PARTIAL.matcher(s).find()) return false;
        Matcher fuzzy = IMPRECISE.matcher(s);
        while (fuzzy.find()) {
            if (!count) return false;
            // A quantity in a background clause without a matching subject
            // need not describe the requested item or creature.
            int l = s.lastIndexOf(',',fuzzy.start()) + 1, r = s.indexOf(',',fuzzy.end());
            if (r < 0) r = s.length();
            if (l == 0 && r == s.length()) return false;
            for (int i = l; i < r; i++) if ("MBKI".indexOf(s.charAt(i)) >= 0) return false;
        }
        return true;
    }
}

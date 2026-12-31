package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Typed operands of a complete request. Keep offsets in the delexicalised
 * sentence: a number is meaningful only in the role indicated by its unit.
 * 数字、玩家名和注册名都从原句提取，不允许把分类器输出当作参数。
 */
final class DirectiveSlots {
    private static final Pattern ILLEGAL = Pattern.compile("[\\p{Cc}\"“”'‘’「」『』《》;；/\\\\{}$#|`]");
    private static final Pattern LINKED = Pattern.compile(
            "(?:[A-Za-z_][A-Za-z0-9_]*[0-9]) *(?:秒|分钟|分半|小时|级(?!别)|阶|倍|点经验|组|把(?!个?人|全部|我的|这|身上|药水|状态|经验|等级|所有|复活|重生|手里|手上|手中|主手|手持|现在|当前)|只|条|个物品|格的距离)");
    // A single digit attached to a nonnumeric ID followed by an explicit
    // quantity unit has only one valid split. Multi-digit suffixes are
    // ambiguous (e.g. Kai212级) and continue to abstain.
    private static final Pattern SINGLE_MEASURE = Pattern.compile(
            "(?<![A-Za-z_0-9])([A-Za-z_]{2,16})([1-9]) *(?=分钟|级(?!别|数)|点经验|秒(?:钟|的|一|二|三|四|五|六|[0-9]|$))");
    static boolean singleMeasureFor(String request,String player) {
        java.util.regex.Matcher m=SINGLE_MEASURE.matcher(request);
        return m.find() && m.group(1).equals(player) && !m.find();
    }
    private static final Pattern LOCATED = Pattern.compile(
            "这一格|这个格子|我这(?!个人|次|局|话)|这里|这儿|此处|此地|这个位置|这个坐标|这块地|这地方|这位置|这格|这边|这块儿|这点|脚底|脚下|原地|"
            + "我(?:的)?(?:现在|当前|此刻|目前)?(?:的)?(?:所在|所站|站|坐标|位置|地点)|当前(?:位置|坐标)|现在的(?:位置|坐标)");
    private static final Pattern AXIS = Pattern.compile("(?i)(?<![a-z0-9_])([xyz]) +(?=轴|坐标)");
    private static final Pattern SHIELD = Pattern.compile("(?<=[面个])盾(?!牌|墙|兵|剑|斧|战)");
    private static final Pattern STEW=Pattern.compile("蘑菇[煲汤]|甜菜汤|兔肉[煲汤]|[谜迷]之炖菜");
    private static final Pattern MEASURE_BOWL=Pattern.compile("(?<=[零一二两三四五六七八九十百0-9])碗(?!空|和|跟|加|再|以及)");
    static boolean food(String raw) { return STEW.matcher(raw).find(); }
    private static final Pattern COOKED = Pattern.compile("烤鸡(?:肉)?(?!蛋|刷怪蛋|块|腿|翅)");
    private static final Pattern NAMED_MIDNIGHT = Pattern.compile(
            "(?:(?:夜里|夜间|晚上|半夜|深夜|午夜)(?:的)?(?:十二|12)|(?:凌晨|午夜)(?:零|0))点(?!钟?[0-9半一二三四五六七八九十零两])");
    static boolean namedMidnight(String raw) {
        return NAMED_MIDNIGHT.matcher(raw).find();
    }
    // Chinese narration often uses a full stop or a colon instead of a
    // comma. Do not split Minecraft namespace IDs, clock notation or xyz.
    private static final Pattern CLAUSE_BREAK=Pattern.compile(
            "(?<=[\\p{IsHan}])[。:!]+(?=\\s*[^,。])");
    private static final Pattern OBSERVER_ITEM=Pattern.compile(
            "(?<=[个组块件台])观察者(?!模式|视角|身份)");
    final IntentModel fast;
    final Utterance u;
    final String raw, text, target;
    final List<Utterance.Amount> numbers = new ArrayList<>(3);
    final int[] indices;

    static DirectiveSlots read(String request, IntentModel fast) {
        if (request == null || request.length() > 88 || fast == null || ILLEGAL.matcher(request).find()) return null;
        String raw = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        raw=CLAUSE_BREAK.matcher(raw).replaceAll(",");
        if (raw.isEmpty() || raw.length() > 88 || RequestIntegrity.retractedQuote(raw)) return null;
        String expanded = COOKED.matcher(AXIS.matcher(raw).replaceAll("$1")).replaceAll("熟鸡肉").replace("烤羊肉", "熟羊肉").replace("烤牛肉", "熟牛肉")
                .replace("烤猪排", "熟猪排").replace("烤兔肉", "熟兔肉").replace("烤鳕鱼", "熟鳕鱼").replace("烤鲑鱼", "熟鲑鱼")
                .replace("锐利","锋利").replace("锋锐","锋利").replace("凋零骷髅", "凋灵骷髅").replace("空铁桶", "桶").replace("空桶", "桶").replace("牛奶桶", "奶桶");
        if (food(expanded)) expanded=MEASURE_BOWL.matcher(expanded).replaceAll("份");
        expanded = OBSERVER_ITEM.matcher(expanded).replaceAll("侦测器");
        expanded = NAMED_MIDNIGHT.matcher(SHIELD.matcher(expanded).replaceAll("盾牌")).replaceAll("午夜");
        String separated=SINGLE_MEASURE.matcher(expanded).replaceAll("$1 $2");
        Utterance u = Utterance.scan(separated, fast.lexicon);
        if (u == null || u.text.length() > 56 || u.subjects.size() > 4) return null;
        if (u.player != null && (LINKED.matcher(separated).find() || u.player.length() > 16)) return null;
        return new DirectiveSlots(fast, u, raw);
    }

    private DirectiveSlots(IntentModel fast, Utterance u, String raw) {
        this.fast = fast;
        this.raw = raw;
        this.u = u;
        text = u.text;
        target = u.player == null ? "@s" : u.player;
        indices = new int[u.subjects.size()];
        for (int i = 0, slot = 0; i < text.length(); i++) {
            if ("IMHS".indexOf(text.charAt(i)) >= 0) indices[slot++] = i;
        }
        for (Utterance.Amount amount : u.amounts) {
            int i = amount.index;
            // Discourse counters are not quantities: 一局 / 一段 / 一场 etc.
            if (amount.value == 1 && (at(i+1, "幕","局","趟","致","段N秒","段N分钟","段N分","段视频","段夜","段生成","场","轮","番","批","波","遍","会儿","阵子","切","次性")
                    || at(i+1,"点") && before(i, "差","缺","有","快","早","慢","小","晚","精确","准确")
                    || before(i,"这","同") && at(i+1,"格","个点","个格子","个位置")
                    || at(i+1,"档","个开始","个是","个实验","个测试") && before(i,"那","这","第")
                    || before(i,"这","上","下","第","同","剩下","另","分","前","新") && at(i+1,"个是","个轮","个营地","项要","项,","项吧","批","波","份补给","份是","份留","件收","位测试")
                    || at(i+1,"带的目标点","带的坐标","起","道建","次全部","条不剩","条都不剩","个不留","点也","把过","心","眼","并"))) continue;
            if (amount.value==2 && before(i,"我","我们","咱","咱们") && at(i+1,"个得","个要","个在","个人得","个一起","个准备")) continue;
            numbers.add(amount);
        }
    }

    boolean at(int i, String... words) {
        for (String word : words) if (text.startsWith(word, i)) return true;
        return false;
    }

    boolean before(int i, String... words) {
        for (String word : words) if (text.startsWith(word, i - word.length())) return true;
        return false;
    }

    int left(int i) { return text.lastIndexOf(',', i - 1) + 1; }
    int right(int i) {
        int p = text.indexOf(',', i);
        return p < 0 ? text.length() : p;
    }
    String clause(int i) { return text.substring(left(i), right(i)); }
    boolean named() { return u.player != null; }
    boolean here() { return LOCATED.matcher(text).find(); }
    boolean from(String... words) { return has(text, words); }

    // The duration must cover its unit; a delay must not turn into a duration.
    int seconds(Utterance.Amount n) {
        int i = n.index;
        int factor = at(i+1,"分钟","分整","分N秒") ? 60 : at(i+1,"秒") ? 1 : at(i+1,"小时","钟头") ? 3600 : 0;
        if (factor == 0) return 0;
        if (before(i, "推迟","隔","每","再过","等待","延迟","倒数","过","等")
                || at(i+1,"秒后","秒以后","分钟后","分钟以后","小时后","秒再","秒才","分钟再","秒一次","分钟一次")) return -1;
        return n.value <= 0 || n.value > 1000000 / factor ? -1 : n.value * factor;
    }

    boolean assertedQuantity(int i) {
        return at(i+1, "个","把","枚","块","组","件","瓶","条","只","头","匹","支","名","位","根","双","颗","张","份","本","碗","顶","捆","箱","片","枝","面","袋","桶","朵","格","把","座","级","点")
                || before(i,"数量","数量为","数量是","要","来","给","补","I","M","S","H");
    }

    SlotLexicon.Entry entry(int i) { return u.subjects.get(i); }
    boolean directObject(int i) {
        return before(i,"个","块","根","把","组","条","只","头","瓶","枚","面","份","双","名","位","顶","张","级","支","柄","件","N","的")
                || at(i+1, "给","来","帮","要","数量","送","发","N");
    }

    LocalPlan single(String prefix, String suffix) {
        return LocalPlan.single(prefix + " " + target + suffix);
    }
}

package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Preconditions for interpreting two numbers as one player's exact stock.
 * This layer can only reject frames, not supply an operation, ID or number.
 * Container contents cannot stand in for a player's inventory. */
final class StockReference {
    private static final Pattern EXTERNAL = Pattern.compile(
            "仓库|库房|货架|仓储|箱|木桶|柜|储藏|地上|基地|熔炉|漏斗|物品框|矿车|交易栏|容器|展示框|储物|收纳");
    private static final Pattern INEXACT = Pattern.compile(
            "大概|大约|可能|估计|至多|最多|至少|起码|不多于|不超过|将近|接近|不到|少于|不止|不足|多于|大致|约莫|"
            + "差不多|左右|上下浮动|还没数|记不清|还没算|数不清|(?<![需想])约[NU]|[NU](?:多|来|余|上下)");
    private static final Pattern THIRD = Pattern.compile("他们|她们|其他人|别人|队友|对方|朋友|他(?:有|的|手|包|背|身|现|还|只|已)|她(?:有|的|手|包|背|身|现|还|只|已)");

    // An observed change of inventory is not its balance. Check the
    // pointer to the supposed starting amount, not the whole sentence:
    // a later explicit "还剩" can still establish a valid balance.
    private static final Pattern DELTA = Pattern.compile(
            "(?:用|丢|扔|花|卖|送|消耗|耗|消失|损失|失去|扣|吃|烧|掉|借出|转出|支出|捡到|买到|领到|获得)"
            + "(?:掉|去|出|完|光|走)?(?:了|过)?(?:整整|共|总计|总共|一共)?$");

    // Two figures alone are not authorisation to fill a shortfall:
    // require a separate directive when both clauses are statements.
    private static final Pattern STATUS=Pattern.compile(
            "(?:我|P|他|她)?(?:的|自己|这次|现在|当前|本次|目前){0,4}(?:目标|计划|定额|预算)(?:是|为|要|有)?[NU][^,]{0,3}[IB](?:[,;。])?"
            + "(?:我|P|他|她)?(?:手头|身上|手上|现在|目前|已经|当前|只|一共|背包|包里){0,4}(?:有|剩|还剩|拿到|已有|存了|攒了)[NU][^,]{0,2}[IB]?[,。]?");
    static boolean countsOnly(String input) { return STATUS.matcher(input).matches(); }

    // An explicitly measured deficit is a delta, not a target inventory.
    // Check only the context attached to the predicted quantity pointer.
    // Never invent a replacement amount, or swap the two network outputs.
    private static final Pattern DEFICIT = Pattern.compile(
            "(?:还差|还缺|尚缺|尚差|只差|只缺|还少|就差|就缺|缺少|欠缺|短缺|缺口)(?:了|是|有|为)?(?:整整|刚好|正好)?$");

    static boolean deficitAt(String sequence, int ptr) {
        return ptr > 1 && DEFICIT.matcher(sequence).region(0, ptr - 1).find();
    }

    private StockReference() {}

    // Back off over the one-to-three tokens immediately preceding the
    // predicted balance. Short histories are stored only if many distinct
    // longer contexts support them in the gap training partition.
    private static boolean supported(String input, int end, String[] contexts) {
        if (contexts == null) return true;
        for (int n = 1; n <= 3 && n <= end; n++)
            if (java.util.Arrays.binarySearch(contexts, input.substring(end-n,end)) >= 0) return true;
        return false;
    }

    // A factual first quantity may be a balance OR a past change.
    // An imperative about the first item is not independent context.
    // This path is only reached after EXTRA has been independently
    // predicted; it is not permission to subtract either operand.
    static boolean observation(String text, LearnedCommand order, String[] contexts) {
        String seq = order.tokens.input;
        int[] ptr = order.reading.index;
        int first = ptr[3], last = ptr[1];
        if (contexts == null || first < 2 || first >= last || ptr[2] != 0 || ptr[0] == 0
                || seq.charAt(ptr[0]-1) != 'I' || !permits(text,order,contexts,true)) return false;
        int boundary = seq.indexOf(',');
        if (boundary >= 0 && (boundary < first || boundary >= last-1 || boundary != seq.lastIndexOf(',')))
            return false;
        String left = seq.substring(0,first-1);
        return supported(seq,first-1,contexts) || left.indexOf('我') >= 0
                && (left.endsWith("了") || left.endsWith("过") || DELTA.matcher(left).find());
    }

    static boolean permits(String text, LearnedCommand order, String[] contexts) {
        return permits(text,order,contexts,false);
    }

    private static boolean permits(String text, LearnedCommand order, String[] contexts, boolean independent) {
        int[] roles = order.reading.index;
        int quantity = roles[1], owner = roles[2], balance = roles[3];
        if (quantity == 0 || balance == 0 || quantity == balance) return false;
        String words = Normalizer.normalize(text, Normalizer.Form.NFKC).replace(" ", "");
        String sequence = order.tokens.input;
        if (EXTERNAL.matcher(words).find() || INEXACT.matcher(sequence).find()) return false;
        // A number inside a pending condition is not an observation.
        // Apply the same timing check to the clause introducing the
        // measured stock, not to unrelated earlier conversation.
        int clause = sequence.lastIndexOf(',', balance-2) + 1;
        if (clause < balance-1 && FrameConsent.pending(sequence.substring(clause,balance-1))) return false;
        if (!independent && DELTA.matcher(sequence).region(0, balance - 1).find()) return false;
        if ("GIVE_GAP".equals(order.operation) && !supported(sequence,balance-1,contexts)) return false;
        if (owner == 0) return !THIRD.matcher(sequence).find();
        // A speaker can introduce a named player before quoting their
        // balance. Afterwards two different possessors are not interchangeable.
        if (owner > balance || sequence.indexOf('我', owner) >= 0) return false;
        int first = Math.min(quantity, balance);
        return sequence.lastIndexOf('我', first - 1) < 0 || owner < first;
    }
}

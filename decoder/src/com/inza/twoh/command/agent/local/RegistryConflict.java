package com.inza.twoh.command.agent.local;

/**
 * Checks a specialist plan against the REGISTRY tokens, before looking at
 * any intent scores. A complete registry word is indivisible. In particular
 * the short name inside a head, a spawn egg, a drop or a cooked item is
 * not an independent target. Ambiguous aliases retain both of their types.
 */
final class RegistryConflict {
    private RegistryConflict() {}

    // Fold an optional genitive ONLY if the complete resulting word is
    // in this installation's typed dictionary. Don't infer a new item
    // from a suffix, and don't change the surface of a player name.
    static String join(String raw, SlotLexicon registry) {
        if (raw.indexOf('的') < 0) return raw;
        for (int i = 0; i < raw.length(); i++) {
            if (!Character.isIdeographic(raw.charAt(i))) continue;
            int end = registry.longest(raw, i);
            if (end == i) continue;
            int pre = end;
            while (pre < raw.length() && raw.charAt(pre) == ' ') pre++;
            if (pre < raw.length() && raw.charAt(pre) == '的') {
                SlotLexicon.Entry noun = registry.byId(raw.substring(i, end));
                if (noun.mob != null) {
                    int post = pre + 1;
                    while (post < raw.length() && raw.charAt(post) == ' ') post++;
                    String compact = raw.substring(0, end) + raw.substring(post);
                    int full = registry.longest(compact, i);
                    if (full > end) {
                        String item = registry.byId(compact.substring(i, full)).item;
                        if (item != null && item.startsWith(noun.mob + "_")) {
                            raw = compact;
                            end = full;
                        }
                    }
                }
            }
            i = end - 1;
        }
        return raw;
    }

    private static boolean denotes(SlotLexicon.Entry item, String id, boolean living) {
        return item != null && id.equals(living ? item.mob : item.item);
    }

    // Return the one indivisible token which contradicts the old target.
    // A negative result means more than one surface form might be meant.
    static int conflict(LocalPlan plan, SlotSequence tokens, SlotLexicon registry) {
        boolean batch = plan.kind == LocalPlan.Kind.SUMMON;
        boolean living = batch || plan.value.startsWith("summon ");
        if (!batch && (plan.kind != LocalPlan.Kind.SINGLE || !living && !plan.value.startsWith("give "))) return 0;
        String id = plan.value;
        if (!batch) {
            String[] words = id.split(" ");
            if (words.length < 3) return 0;
            id = words[living ? 1 : 2].replace("minecraft:", "");
        }
        // The compiler may have resolved an unmasked technical ID or an
        // exact alias elsewhere in a second clause. Neither is a substring.
        for (int i = 1; i <= tokens.input.length(); i++) {
            if (denotes(tokens.entries[i], id, living) || tokens.words[i].equalsIgnoreCase(id)) return 0;
        }
        int hit = 0;
        for (int i = 1; i <= tokens.input.length(); i++) {
            SlotLexicon.Entry entry = tokens.entries[i];
            if (entry == null || entry.item == null || entry.mob != null || tokens.input.charAt(i-1) != 'I') continue;
            String word = tokens.words[i];
            if (word.startsWith("minecraft:")) word = word.substring(10);
            if (!containsAlias(registry,word,id,living)) continue;
            if (hit != 0) return -1;
            hit = i;
        }
        return hit;
    }

    private static boolean containsAlias(SlotLexicon registry, String word, String id, boolean living) {
        for (int from = 0; from < word.length(); from++) {
            for (int to = from + 1; to <= word.length(); to++) {
                if (from == 0 && to == word.length()) continue;
                if (denotes(registry.byId(word.substring(from, to)), id, living)) return true;
            }
        }
        return false;
    }

    // A scalar count can never disappear when passing through a different
    // compiler. Conversions (stacks, fractional units, dozens), multiple
    // operands and explicit coordinates use their own argument proofs.
    static int droppedQuantity(LocalPlan plan, SlotSequence tokens) {
        int start = tokens.input.indexOf('N');
        if (start < 0 || start != tokens.input.lastIndexOf('N')
                || tokens.input.indexOf('组') >= 0 || tokens.input.indexOf('半') >= 0
                || tokens.input.startsWith("打", start + 1)) return 0;
        int amount = tokens.numbers[start + 1];
        if (plan.kind == LocalPlan.Kind.SUMMON)
            return amount == plan.count ? 0 : start + 1;
        if (plan.kind != LocalPlan.Kind.SINGLE) return 0;
        if (plan.value.startsWith("summon ") && plan.value.endsWith(" ~ ~ ~")) return start + 1;
        if (!plan.value.startsWith("give ")) return 0;
        String[] fields = plan.value.split(" ");
        return fields.length == 4 && !fields[3].equals(Integer.toString(amount)) ? start + 1 : 0;
    }

    // Only amount may differ. A named recipient, position or a different
    // registry type must never be introduced by a quantity repair.
    static boolean sameSubject(LocalPlan before, LocalPlan after) {
        if (after == null) return false;
        if (after.kind == LocalPlan.Kind.SUMMON) {
            return before.kind == LocalPlan.Kind.SUMMON ? before.value.equals(after.value)
                    : before.value.equals("summon minecraft:" + after.value + " ~ ~ ~");
        }
        if (after.kind != LocalPlan.Kind.SINGLE || !after.value.startsWith("give ")) return false;
        String[] next = after.value.split(" "), old = before.value.split(" ");
        return next.length == 4 && old.length == 4 && old[0].equals("give")
                && old[1].equals(next[1]) && old[2].equals(next[2]);
    }

    static boolean preserves(LocalPlan existing, LocalPlan next) {
        if (next == null || next.kind != LocalPlan.Kind.SINGLE || !next.value.startsWith("give ")) return false;
        String[] fields = next.value.split(" ");
        if (fields.length != 4) return false;
        if (existing.kind == LocalPlan.Kind.SUMMON)
            return fields[1].equals("@s") && fields[3].equals(Integer.toString(existing.count));
        if (existing.value.startsWith("summon "))
            return fields[1].equals("@s") && fields[3].equals("1") && existing.value.endsWith(" ~ ~ ~");
        String[] previous = existing.value.split(" ");
        return previous.length == 4 && previous[0].equals("give")
                && previous[1].equals(fields[1]) && previous[3].equals(fields[3]);
    }
}

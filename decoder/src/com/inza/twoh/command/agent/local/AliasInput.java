package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opaque player equivalence, never a name lookup. The two views keep their
 * own tokenizers. The third "Alex" in Alex / Alex_1 / Alex is evidence for
 * the first player; no player ID appears in the learned alphabet. Labels
 * describe repetition, not a choice of giver or recipient.
 */
final class AliasInput {
    private static final Pattern WORD = Pattern.compile("[a-zA-Z_][a-zA-Z_0-9]*");
    private String first, second;

    private AliasInput() {}

    private char mark(String word, char other) {
        if (word.equals(first)) return 'R';
        if (word.equals(second)) return 'T';
        if (first == null) first = word;
        else if (second == null) second = word;
        // Further distinct identities remain explicit unbound operands.
        return other;
    }

    static String typed(SlotSequence seq) {
        String text = seq.input;
        int at = text.indexOf('P');
        if (at < 0 || text.indexOf('P', at + 1) < 0) return text;
        AliasInput names = new AliasInput();
        char[] out = text.toCharArray();
        do {
            out[at] = names.mark(seq.words[at + 1], 'P');
            at = text.indexOf('P', at + 1);
        } while (at >= 0);
        return new String(out);
    }

    static String literal(String normalized) {
        Matcher token = WORD.matcher(normalized);
        if (!token.find()) return normalized;
        StringBuilder out = new StringBuilder();
        AliasInput names = new AliasInput();
        int prev = 0;
        do {
            out.append(normalized, prev, token.start());
            out.append(names.mark(token.group(), 'A'));
            prev = token.end();
        } while (token.find());
        return out.append(normalized, prev, normalized.length()).toString();
    }
}

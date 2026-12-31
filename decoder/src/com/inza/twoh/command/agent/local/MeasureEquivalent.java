package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A reversible quantity / noun view of the full input for the neural readers.
 * Never add a verb, trim a clause, choose an addressee, or emit a command.
 * The normalized view must point back to the same item, number and player.
 */
final class MeasureEquivalent {
    private static final Pattern TERM = Pattern.compile(
            "(?:[NU]打半?|半打)(?=[IB])|[MB]的(?:刷怪蛋|生成蛋|孵化蛋)");

    private MeasureEquivalent() {}

    static boolean present(SlotSequence s) {
        if (s.input.indexOf('打') < 0 && s.input.indexOf('蛋') < 0) return false;
        Matcher m = TERM.matcher(s.input);
        if (!m.find()) return false;
        // Do not preempt explicit restatements or compound measurements.
        if (s.input.charAt(m.end()-1) != '蛋')
            for (int i = 1; i <= s.input.length(); i++)
                if (s.numbers[i] >= 0 && i != m.start()+1) return false;
        return true;
    }

    static LocalPlan review(String request, SlotSequence source, IntentModel model, SpokenInterpreter reader) {
        String view = source.input;
        Matcher part = TERM.matcher(view);
        if (!part.find()) return null;
        int begin = part.start(), end = part.end();
        if (part.find()) return null;
        boolean dozen = view.charAt(end-1) != '蛋';
        int noun = dozen ? end + 1 : begin + 1;
        SlotLexicon.Entry entry = source.entries[noun];
        if (entry == null) return null;

        // Recover token boundaries exactly, including spaces separating
        // usernames from amounts. Never parse substrings of an identifier.
        String original = Normalizer.normalize(request,Normalizer.Form.NFKC).trim();
        int from = -1, to = -1, pos = 0;
        String player = null;
        long amount = -1;
        for (int i = 1; i <= view.length(); i++) {
            while (pos < original.length() && original.charAt(pos) == ' ') pos++;
            if (i == begin + 1) from = pos;
            String word = source.words[i];
            if (!original.startsWith(word,pos)) return null;
            pos += word.length();
            if (i == end) to = pos;
            if (i > begin && i <= end) continue;
            if (i != noun && source.entries[i] != null) return null;
            if (source.numbers[i] >= 0) {
                if (dozen || amount >= 0 || source.numbers[i] == 0) return null;
                amount = source.numbers[i];
            }
            if (view.charAt(i-1) == 'P') {
                if (player != null) return null;
                player = word;
            }
        }
        if (pos != original.length() || from < 0 || to < from) return null;

        String replacement, item;
        if (dozen) {
            item = entry.item;
            if (item == null || entry.stack <= 0) return null;
            boolean half = view.charAt(begin) == '半';
            int n = half ? 0 : source.numbers[begin+1];
            if (!half && n <= 0) return null;
            amount = LearnedCommand.dozens(n,half || view.charAt(end-1) == '半' ? 6 : 0);
            if (amount < 1 || amount > 16L * entry.stack) return null;
            // A separating space is needed only if a number could fuse with a name.
            boolean join = begin > 0 && view.charAt(begin-1) == 'P';
            replacement = (join ? " " : "") + amount + "个";
        } else {
            if (entry.mob == null) return null;
            item = entry.mob + "_spawn_egg";
            SlotLexicon.Entry egg = model.lexicon.byId(item);
            if (egg == null || !item.equals(egg.item)) return null;
            replacement = source.words[noun] + view.substring(begin+2,end);
            // Accept the folded form only if the installed dictionary or
            // additional registry spellings have this exact compound.
            SlotLexicon.Entry actual = model.lexicon.byId(replacement);
            if (!item.equals(RoleVocabulary.id(replacement))
                    && (actual == null || !item.equals(actual.item))) return null;
        }

        String text = original.substring(0,from) + replacement + original.substring(to);
        NeuralOrder second = NeuralOrder.read(text,model,reader);
        if (second == null) return null;
        int[] ptr = second.roles.reading.index;
        SlotSequence s = second.roles.tokens;
        if (ptr[0] == 0 || s.entries[ptr[0]] == null || !item.equals(s.entries[ptr[0]].item)
                || (ptr[1] == 0 ? -1 : s.numbers[ptr[1]]) != amount || ptr[3] != 0
                || (player == null ? ptr[2] != 0 : !player.equals(s.words[ptr[2]]))) return null;
        LocalPlan read = second.measuredGrant(text,model);
        if (read == null || !second.independent(text,read,reader)
                || second.realize(text,read,model,reader) != read) return null;
        boolean safe = dozen ? RolePolicy.dozen(request,read,model) : RolePolicy.validates(request,read,model);
        return safe ? read : null;
    }
}

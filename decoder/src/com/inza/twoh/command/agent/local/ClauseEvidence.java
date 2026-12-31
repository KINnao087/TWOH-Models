package com.inza.twoh.command.agent.local;

/** Independent readings of aspect, leftover speech after a measured
 * offset, and the relationship of two amounts. Only the task indicator
 * and a delexicalized view enter this network: it never sees the raw
 * command, desired outcome, item name, player name, or numeric values. */
final class ClauseEvidence {
    private ClauseEvidence() {}

    private static String mask(String text) {
        return text.replace('M','O').replace('B','O').replace('I','O').replace('R','P').replace('T','P');
    }

    static SemanticModel.Prediction tail(SpokenInterpreter reader, String tail) {
        if (reader.scope == null) return null;
        String trimmed = tail.replaceAll("^[,。;:!、…]+|[,。;:!、…]+$","");
        return trimmed.isEmpty() ? null : reader.scope.predict("|"+mask(trimmed));
    }

    static SemanticModel.Prediction relation(SpokenInterpreter reader, LearnedCommand command) {
        return reader.scope == null ? null : reader.scope.predict("#"+mask(command.encoded));
    }

    static SemanticModel.Prediction aspect(SpokenInterpreter reader, SlotSequence tokens) {
        return reader.scope == null ? null : reader.scope.predict("!"+mask(tokens.input));
    }

    // Hide the entire requested action. This independent reading is
    // available only for students trained with such paired contexts.
    static SemanticModel.Prediction introduction(SpokenInterpreter reader, SlotSequence words) {
        if (reader.scope == null || words == null || !reader.scope.acceptsSymbol('$')) return null;
        String text = words.input;
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == ',') end--;
        int seam = text.lastIndexOf(',', end - 1);
        if (seam < 2 || end - seam < 4 || text.indexOf('?') >= 0) return null;
        String lead = text.substring(0,seam).replace(",","");
        if (lead.length() < 2 || lead.length() > 24) return null;
        boolean body = false;
        for (int i = seam + 1; i < end; i++)
            if ("SIBMKHNU".indexOf(text.charAt(i)) >= 0) body = true;
        return body ? reader.scope.predict("$"+mask(lead)) : null;
    }

    // The item comes before an explicit amount. Unlike introduction(),
    // this asks what the noun denotes, not whether the speaker is asking
    // for an action at all. Hide the amount and the rest of the request.
    static String topicView(SlotSequence s, int item, String amount) {
        if (item < 2 || item > 26 || s.input.indexOf('?') >= 0) return null;
        int number = 0;
        for (int i = 1; i <= s.input.length(); i++) {
            if (i != item && s.entries[i] != null && s.entries[i].item != null) return null;
            if (s.numbers[i] < 0) continue;
            if (number != 0 || i <= item + 1 || !amount.equals(Integer.toString(s.numbers[i]))) return null;
            number = i;
        }
        if (number == 0) return null;
        int seam = s.input.indexOf(',');
        if (seam >= 0 && seam < item) return null;
        // Unpunctuated speech has no explicit clause boundary. Do not
        // guess where the subsequent action begins: stop at the noun.
        int end = seam >= item && seam < number - 1 ? seam : item;
        if (end > 26) return null;
        String lead = mask(s.input.substring(0,end));
        return lead.indexOf('P') < 0 ? "=" + lead : null;
    }

    static boolean incidental(SpokenInterpreter reader, SlotSequence s, int item, String amount) {
        if (reader.scope == null || !reader.scope.acceptsSymbol('=')) return false;
        String view = topicView(s,item,amount);
        if (view == null) return false;
        SemanticModel.Prediction topic = reader.scope.predict(view);
        if (strong(topic,"UNASKED",.99f)) return true;
        // A single-character registration at the edge of a clause
        // can also be the last part of an unrelated word. Require
        // support for the boundary or a confident contextual reading.
        if (reader.topicEdges == null || s.words[item].length() != 1 || view.length() != item+1) return false;
        char left = s.input.charAt(item-2);
        return Character.isIdeographic(left) && java.util.Arrays.binarySearch(reader.topicEdges,left) < 0
                && !strong(topic,"PRESENT",.985f);
    }

    // Optional views trained on matched prompts with the same item or
    // effect and different constraints. A task prefix identifies only
    // which proposal is being examined, never its desired verdict.
    static SemanticModel.Prediction adequacy(SpokenInterpreter reader, char task, SlotSequence words) {
        if (reader.scope == null || words == null || (task!='%' && task!='&')
                || !reader.scope.acceptsSymbol(task)) return null;
        return reader.scope.predict(task+mask(words.input));
    }

    static boolean strong(SemanticModel.Prediction vote, String action, float minimum) {
        return vote != null && vote.unknown == 0 && action.equals(vote.action) && vote.accepts(minimum);
    }
}

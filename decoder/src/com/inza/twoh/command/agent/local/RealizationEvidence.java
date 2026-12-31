package com.inza.twoh.command.agent.local;

import java.util.Locale;

/**
 * Contrastive interpretation of an already grounded frame. The small
 * realization network cannot distinguish an item from a mob using its
 * name or catalog type. The remaining context must carry that information.
 * It cannot emit a registry key, action argument, duration or player.
 */
final class RealizationEvidence {
    private RealizationEvidence() {}

    private static boolean object(String action) {
        return "GIVE".equals(action) || "SUMMON".equals(action);
    }

    private static boolean spawn(LocalPlan p) {
        return p != null && (p.kind == LocalPlan.Kind.SUMMON || p.kind == LocalPlan.Kind.SINGLE
                && p.value.startsWith("summon ") && p.value.endsWith(" ~ ~ ~"));
    }

    private static boolean dual(LearnedCommand roles) {
        if (!object(roles.operation)) return false;
        int[] ptr = roles.reading.index;
        if (ptr[0] == 0 || ptr[2] != 0 || ptr[3] != 0) return false;
        SlotLexicon.Entry word = roles.tokens.entries[ptr[0]];
        return word != null && word.mob != null && word.mob.equals(word.item);
    }

    // Only consider one free quantity at a genuine time unit. Fractions,
    // compound durations and other material slots use their own readers.
    private static boolean singleTimer(SlotSequence seq) {
        String view = seq.input;
        boolean found = false;
        for (int i = 1; i <= view.length(); i++) {
            char c = view.charAt(i-1);
            if (c == 'I' && i > 1 && "钟".equals(seq.words[i])
                    && "分秒".indexOf(view.charAt(i-2)) >= 0) continue;
            if (seq.entries[i] != null || c == 'P' || c == '半' || c == '?') return false;
            if (c != 'N' && c != 'U') continue;
            if (i < view.length() && "分秒".indexOf(view.charAt(i)) >= 0) {
                if (found || seq.numbers[i] <= 0) return false;
                found = true;
            } else if (c != 'U') return false;
        }
        return found;
    }

    // Training covers literal quantities of a single catalog entry. A
    // specialist can derive a count from a stock delta, stack capacity or
    // packaging, or compose a different term (filled bucket, spawn egg).
    // This reader has no evidence for or against such frames.
    private static boolean literalObject(LocalPlan p, LearnedCommand roles, boolean grant) {
        if (!object(roles.operation) && !"REMOTE".equals(roles.operation)) return false;
        SlotSequence s = roles.tokens;
        String n = grant ? p.value.substring(p.value.lastIndexOf(' ') + 1) : Integer.toString(p.count);
        boolean unit = "1".equals(n), found = false;
        for (int i = 1; i <= s.input.length(); i++) {
            if (s.numbers[i] > 0 && n.equals(Integer.toString(s.numbers[i]))) unit = true;
            SlotLexicon.Entry word = s.entries[i];
            if (word == null) continue;
            String id = grant ? word.item : word.mob;
            if (id == null) continue;
            if (p.kind == LocalPlan.Kind.SUMMON ? p.value.equals(id)
                    : p.value.contains(" minecraft:" + id + " ")) found = true;
        }
        return unit && found;
    }

    // A legacy parser recognizing a verb, quantity and creature alone
    // is not a mandate. Both action readers and the identity-blind form
    // reader must already have declined. Check the alternative evidence:
    // weak speaker intent in a single clause, or a trailing constraint.
    private static boolean contestedSpawn(SlotSequence words, SemanticModel.Prediction scope,
            SemanticModel.Prediction form, SpokenInterpreter heads, NeuralOrder order) {
        String text = words.input;
        int seam = text.lastIndexOf(',');
        if (scope == null || scope.unknown != 0 || text.indexOf('?') >= 0) return false;
        if (seam < 0) return !ClauseEvidence.strong(scope,"PRESENT",.90f)
                && ("DECLINE".equals(form.action) || order.commitment() < .10f);
        // The tail head was trained on one seam; nested discourse
        // needs the whole-utterance reader rather than the last clause.
        if (seam < 2 || seam != text.indexOf(',') || seam + 2 >= text.length()) return false;
        for (int i = seam + 2; i <= text.length(); i++)
            if (words.numbers[i] >= 0 || words.entries[i] != null) return false;
        return ClauseEvidence.strong(ClauseEvidence.tail(heads,text.substring(seam+1)),"LIMIT",.70f);
    }

    // Rank two already licensed frames, never invent a third. A duration
    // can belong to the requested state or to a nearby observation. Both
    // frames have to bind the very same number of seconds in the full
    // utterance; an isolated clause is only an independent cross-check.
    private static LocalPlan timedVote(String text, LocalPlan current, IntentModel model,
            SpokenInterpreter heads, LearnedCommand roles, String action, NeuralOrder order) {
        SlotSequence s = roles.tokens;
        int seam = s.input.indexOf(','), timer = roles.reading.index[1];
        if (seam < 2 || seam != s.input.lastIndexOf(',') || seam + 3 >= s.input.length()
                || timer == 0 || roles.reading.minimum() < .95f || order.commitment() < .98f
                || FrameConsent.pending(text) || !RolePolicy.complete(roles)) return null;
        String[] fields = current.value.split(" ");
        LocalPlan rival = roles.compile();
        if (rival == null || fields.length != 3 || rival.kind != LocalPlan.Kind.SINGLE
                || !rival.value.equals("weather " + action.toLowerCase(Locale.ROOT) + " " + fields[2])
                || !RolePolicy.validates(text,rival,model)) return null;
        StringBuilder timed = new StringBuilder();
        for (int i = 1; i <= s.input.length(); i++)
            if ((i <= seam) == (timer <= seam) && i != seam + 1) timed.append(s.words[i]);
        String fragment = timed.toString();
        NeuralOrder focus = NeuralOrder.read(fragment,model,heads);
        LocalPlan vote = focus == null ? null : focus.direct(fragment,model);
        if (vote == null) return null;
        if (LocalInterpreter.identical(current,vote)) return current;
        if (!LocalInterpreter.identical(rival,vote)) return null;
        // To overturn the initial reading, the contrastive critic must
        // both accept its challenger and reject the initial frame.
        String old = fields[1].toUpperCase(Locale.ROOT) + roles.operation.substring(action.length());
        SemanticModel.Prediction support = BindingReader.review(heads.binding,roles.encoded,
                roles.reading.intent.choice,roles.reading.index);
        SemanticModel.Prediction against = BindingReader.review(heads.binding,roles.encoded,
                heads.parser.opcode(old),roles.reading.index);
        return ClauseEvidence.strong(support,"MATCH",.95f)
                && ClauseEvidence.strong(against,"CONFLICT",.95f) ? rival : null;
    }

    static LocalPlan review(String text, LocalPlan current, IntentModel model, SpokenInterpreter heads,
            LearnedCommand roles, SemanticModel.Prediction literal, NeuralOrder order) {
        boolean grant = current != null && current.kind == LocalPlan.Kind.SINGLE && current.value.startsWith("give ");
        boolean summon = spawn(current);
        boolean timed = current != null && current.kind == LocalPlan.Kind.SINGLE && current.value.startsWith("weather ");
        // Only these families supplied matched refusals. A concrete
        // negative reading may invalidate an already proposed action.
        // This path never supplies an argument or a replacement command.
        // A direction and quantity alone also occur in descriptions
        // of what would happen if the speaker moved. Only the newest
        // reader has seen both members of these displacement pairs.
        boolean displacement = current != null && heads.realization.actions.length == 13
                && current.kind == LocalPlan.Kind.SINGLE && current.value.startsWith("tp ")
                && current.value.contains(" ~");
        boolean guarded = current != null && heads.realization.actions.length >= 12
                && (displacement || grant || summon || current.kind == LocalPlan.Kind.SINGLE
                    && (current.value.startsWith("experience ") || current.value.startsWith("effect ")));
        if (current != null && !(guarded || grant || summon || timed)) return current;
        SemanticModel.Prediction pointer = roles.reading.intent;
        String action = RolePolicy.group(roles.operation);
        boolean weather = (timed || current == null) && ("CLEAR".equals(action) || "RAIN".equals(action)
                || "THUNDER".equals(action)) && singleTimer(roles.tokens);
        boolean both = !timed && dual(roles);
        boolean counted = current == null && !both && object(roles.operation) && order.counted();
        // No speculative recovery for arbitrary rejected commands.
        boolean supported = weather || both || counted
                || (grant || summon) && literalObject(current,roles,grant);
        if (!guarded && !supported) return current;
        String view = roles.tokens.input.replace('B','O').replace('I','O').replace('M','O');
        SemanticModel.Prediction form = heads.realization.predict(view);
        if (form == null) return current;
        if (guarded && form.unknown == 0 && "DECLINE".equals(form.action)
                && form.accepts(.975f)) return null;
        // Aspect is learned on the complete request, not the isolated
        // verb. A past action in an introductory clause is compatible
        // with a present request. Stock uses its own two-operand critic.
        if (guarded && !displacement && heads.scope != null && !order.stockMentioned()
                && (roles.reading.index[3] == 0 || !grant)) {
            SemanticModel.Prediction scope = ClauseEvidence.aspect(heads,roles.tokens);
            boolean corroborated = "DECLINE".equals(form.action) || "REMOTE".equals(form.action);
            if (summon && corroborated && form.unknown == 0 && "REMOTE".equals(pointer.action)
                    && "REMOTE".equals(literal.action) && pointer.unknown == 0 && literal.unknown == 0
                    && literalObject(current,roles,false)
                    && contestedSpawn(roles.tokens,scope,form,heads,order)) return null;
            if (ClauseEvidence.strong(scope,"UNASKED",corroborated ? .965f : .999f)) return null;
        }
        if (!supported) return current;
        boolean shared = action.equals(literal.action) && pointer.accepts(.93f) && literal.accepts(.93f);
        String expected = weather ? "weather " + action.toLowerCase(Locale.ROOT) : "";
        boolean opposed = weather && timed && shared && !current.value.equals(expected)
                && !current.value.startsWith(expected + " ");
        if (form.unknown != 0) {
            boolean discardedTimer = timed && weather && form.accepts(.99f)
                    && "WEATHER".equals(form.action) && current.value.lastIndexOf(' ') > 7;
            return opposed || discardedTimer ? null : current;
        }
        // A concrete placement request is different from an unknown or
        // a specialist interpretation. PLACE has no local compiler; it can
        // only invalidate a partial result. REMOTE alone has no veto.
        if ((grant || summon) && "PLACE".equals(form.action) && form.accepts(.70f)) return null;
        if (weather && timed && "SPAN".equals(form.action) && form.probability > .50f
                && !current.value.startsWith(expected + " ") && pointer.unknown == 0
                && pointer.accepts(.80f) && literal.unknown <= 1) {
            LocalPlan selected = timedVote(text,current,model,heads,roles,action,order);
            if (selected != null) return selected;
        }
        if (!form.accepts(.94f)) return opposed ? null : current;
        if (counted) {
            // The category-blind reader cannot rely on the registry to
            // infer whether the instruction delivers items or creates
            // entities. The older independent speech-act reader must
            // also agree on the complete, untrimmed instruction.
            String proposal = "GIVE".equals(action) ? "GRANT" : "SPAWN";
            if (!proposal.equals(form.action) || FrameConsent.pending(text)) return null;
            LocalPlan plan = roles.compile();
            SemanticModel.Prediction request = heads.interpretation(text);
            return plan != null && request != null && request.unknown <= 1
                    && JointIntent.accepts(request,plan,.90f) && RolePolicy.validates(text,plan,model)
                    ? plan : null;
        }
        if (weather) {
            // An unclaimed past wait versus a requested duration. The
            // two unmasked readings must agree on the same weather, and
            // the critic must endorse that opcode with NO duration marked.
            if ("SPAN".equals(form.action)) {
                // A lexical decoder may have selected the previous
                // weather instead of the requested state. Use an intact
                // reading, including the units, never splice arguments.
                if (!opposed) return current;
                if (!form.accepts(.99f) || pointer.unknown > 0 || literal.unknown > 1
                        || roles.reading.index[1] == 0 || roles.reading.minimum() < .95f
                        || order.commitment() < .98f || !RolePolicy.complete(roles)
                        || FrameConsent.pending(text)) return null;
                LocalPlan alternative = order.direct(text,model);
                if (alternative == null || alternative.kind != LocalPlan.Kind.SINGLE
                        || !alternative.value.startsWith(expected + " ")) return null;
                // Distinguish the requested weather from an observation
                // in another clause. Test both proposals against the full
                // utterance, marking the exact same duration in both.
                SemanticModel.Prediction check = BindingReader.review(heads.binding,roles.encoded,
                        pointer.choice,roles.reading.index);
                if (!ClauseEvidence.strong(check,"CONFLICT",.95f)) return alternative;
                String[] fields = current.value.split(" ");
                if (fields.length != 3 || !alternative.value.equals(expected + " " + fields[2])) return null;
                String other = fields[1].toUpperCase(Locale.ROOT) + roles.operation.substring(action.length());
                SemanticModel.Prediction rival = BindingReader.review(heads.binding,roles.encoded,
                        heads.parser.opcode(other),roles.reading.index);
                return ClauseEvidence.strong(rival,"MATCH",.95f) ? current : null;
            }
            if (!"WEATHER".equals(form.action)) return opposed ? null : current;
            if (timed && current.value.equals(expected)) return current;
            if (!form.accepts(.99f)) return opposed ? null : current;
            if (!shared || literal.unknown > 1 || pointer.unknown > 0 || order.commitment() < .97f
                    || current == null && (roles.reading.index[1] != 0 || roles.reading.minimum() < .94f)
                    || FrameConsent.pending(text)) return null;
            int op = heads.parser.opcode(action);
            SemanticModel.Prediction noTime = BindingReader.review(heads.binding,roles.encoded,op,new int[4]);
            if (noTime == null || !"MATCH".equals(noTime.action) || !noTime.accepts(.99f)) return null;
            LocalPlan revised = LocalPlan.single(expected);
            return RolePolicy.validates(text,revised,model) ? revised : null;
        }
        if (!both || !("GRANT".equals(form.action) || "SPAWN".equals(form.action))) return current;
        boolean entity = "SPAWN".equals(form.action);
        if (summon && entity || grant && !entity) return current;
        // When both full readers and the existing compiled command
        // agree on a dual-use object, require much stronger evidence to
        // change the operation on the basis of the masked category alone.
        if (current != null && action.equals(literal.action) && pointer.accepts(.90f)
                && literal.accepts(.90f) && !form.accepts(.99f)
                && LocalInterpreter.identical(current,roles.compile())) return current;
        // A proposed switch is valid only for the same self-directed,
        // single object and quantity. No coordinates, names or NBT.
        if (!object(literal.action) || !literal.accepts(.75f) || pointer.direct < .70f
                || pointer.unknown > 0 || literal.unknown > 1 || roles.reading.minimum() < .94f
                || order.commitment() < .90f || FrameConsent.pending(text)
                || view.indexOf('?') >= 0 || view.indexOf('P') >= 0) return null;
        int[] ptr = roles.reading.index;
        LearnedCommand alternative = roles.constrained(heads.parser,ptr[0],entity ? 'M' : 'I');
        if (alternative == null || !alternative.operation.equals(entity ? "SUMMON" : "GIVE")
                || !alternative.reading.intent.accepts(.86f) || alternative.reading.minimum() < .94f) return null;
        String id = roles.tokens.entries[ptr[0]].item;
        int n = ptr[1] == 0 ? 1 : roles.tokens.numbers[ptr[1]];
        if (grant && !current.value.equals("give @s minecraft:" + id + " " + n)) return null;
        if (summon && (current.count != n || !(current.kind == LocalPlan.Kind.SUMMON ? current.value.equals(id)
                : current.value.equals("summon minecraft:" + id + " ~ ~ ~")))) return null;
        if (current == null && (!RolePolicy.complete(alternative) || !form.accepts(.95f))) return null;
        LocalPlan revised = alternative.compile();
        return RolePolicy.validates(text,revised,model) ? revised : null;
    }
}

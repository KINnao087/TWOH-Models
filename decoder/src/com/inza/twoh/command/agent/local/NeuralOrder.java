package com.inza.twoh.command.agent.local;

/**
 * Two independent views of one uncut utterance. A role reader chooses
 * operation and offsets; a literal-character reader checks the assumption
 * that this is an instruction to execute now. Neither one generates text.
 */
final class NeuralOrder {
    final LearnedCommand roles;
    private final SemanticModel.Prediction raw;
    private final SemanticModel.Prediction typed;

    private final SemanticModel.Network auditor;
    private SemanticModel.Prediction neutral, marked;

    private NeuralOrder(LearnedCommand command, SemanticModel.Prediction reader, SemanticModel.Network audit) {
        auditor = audit;
        roles = command;
        typed = command.reading.intent;
        raw = reader;
    }

    static NeuralOrder read(String request, IntentModel registry, SpokenInterpreter models) {
        if (models == null || models.parser == null || models.observer == null) return null;
        LearnedCommand roles = LearnedCommand.predict(request, registry.lexicon, models.parser);
        if (roles == null) return null;
        SemanticModel.Prediction raw = JointIntent.read(models.observer, request);
        return raw == null ? null : new NeuralOrder(roles, raw, models.binding);
    }

    LocalPlan realize(String text, LocalPlan plan, IntentModel model, SpokenInterpreter spoken) {
        LocalPlan ordinary = reviewOnly(text,plan,model,spoken);
        if (ordinary != null) return pairedEntities(text,ordinary,model,spoken);
        if (plan != null) return null;
        LocalPlan agreed = consensus(text,model,spoken);
        if (agreed == null) agreed = repeatedHead(text,model,spoken);
        if (agreed == null) agreed = numericReading(text,model,spoken);
        if (agreed == null) agreed = worldSetting(text,model,spoken);
        if (agreed == null) return null;
        LocalPlan reviewed = reviewOnly(text,agreed,model,spoken);
        return LocalInterpreter.identical(agreed,reviewed) ? reviewed : null;
    }

    LocalPlan reviewOnly(String text, LocalPlan plan, IntentModel model, SpokenInterpreter spoken) {
        if (plan == null && auditor != null && spoken.scope != null)
            plan = independentAmount(text,model,spoken);
        return spoken.realization == null || auditor == null ? plan :
                RealizationEvidence.review(text,plan,model,spoken,roles,raw,this);
    }

    // Pair is a multiplier only for an already resolved entity count,
    // never for inventory objects such as one set of wings. Re-read the
    // whole utterance in individual units and require the same bindings.
    private LocalPlan pairedEntities(String text, LocalPlan plan, IntentModel model, SpokenInterpreter heads) {
        if (!(plan.kind == LocalPlan.Kind.SUMMON || plan.kind == LocalPlan.Kind.SINGLE
                && plan.value.startsWith("summon ") && plan.value.endsWith(" ~ ~ ~"))) return plan;
        SlotSequence s = roles.tokens;
        int[] pos = roles.reading.index;
        int i = pos[1];
        if (i <= 0 || i >= s.input.length() || s.input.charAt(i) != '对' || s.numbers[i] <= 0) return plan;
        if (!"SUMMON".equals(typed.action) || !typed.action.equals(raw.action)
                || !typed.accepts(.9f) || !raw.accepts(.9f) || !RolePolicy.complete(roles)
                || roles.reading.minimum() < .94f || pos[0] == 0 || pos[2] != 0 || pos[3] != 0
                || s.entries[pos[0]] == null || s.entries[pos[0]].mob == null
                || s.numbers[i] > 64 || !LocalInterpreter.identical(roles.compile(),plan)) return null;
        for (int j = 1; j <= s.input.length(); j++)
            if ((j != pos[0] && s.entries[j] != null) || (j != i && s.numbers[j] >= 0)) return null;
        String normalized = java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC).trim();
        String term = s.words[i]+s.words[i+1];
        int at = normalized.indexOf(term);
        if (at < 0 || at != normalized.lastIndexOf(term)) return null;
        int total = 2*s.numbers[i];
        String units = normalized.substring(0,at) + total + "只" + normalized.substring(at+term.length());
        LearnedCommand twin = LearnedCommand.predict(units,model.lexicon,heads.parser);
        if (twin == null || !typed.action.equals(twin.operation) || !twin.reading.intent.accepts(.85f)
                || !java.util.Arrays.equals(pos,twin.reading.index) || twin.tokens.numbers[i] != total
                || !s.words[pos[0]].equals(twin.tokens.words[pos[0]])) return null;
        LocalPlan answer = twin.compile();
        return answer != null && answer.kind == LocalPlan.Kind.SUMMON && answer.count == total
                && RolePolicy.validates(text,answer,model) && LocalInterpreter.sameInstruction(units,answer)
                ? answer : null;
    }

    // A world preset has no item, quantity, recipient or coordinates. A
    // registry mention in the preamble can explain the request without
    // being an operand. Require the masked context and an independent
    // decoder of the complete setting to confirm the whole reading.
    private LocalPlan worldSetting(String text, IntentModel model, SpokenInterpreter spoken) {
        if (spoken.outer == null || auditor == null || typed.unknown != 0 || raw.unknown != 0
                || !typed.action.equals(raw.action) || !typed.accepts(.90f) || !raw.accepts(.55f)
                || roles.reading.minimum() < .93f) return null;
        for (int slot : roles.reading.index) if (slot != 0) return null;
        SlotSequence s = roles.tokens;
        int at = s.input.indexOf(',');
        if (at < 2 || at > 22 || at != s.input.lastIndexOf(',') || at + 3 >= s.input.length()
                || s.input.indexOf('?') >= 0) return null;
        LocalPlan full = roles.compile();
        if (full == null || full.kind != LocalPlan.Kind.SINGLE
                || !(full.value.startsWith("difficulty ") || full.value.startsWith("time set ")
                     || full.value.startsWith("weather "))) return null;
        long extra = RolePolicy.unbound(roles);
        if (extra != 0) {
            if (Long.bitCount(extra) != 1) return null;
            int i = Long.numberOfTrailingZeros(extra);
            if (i > at || s.entries[i] == null) return null;
        }
        if (!",".equals(s.words[at+1]) && !"。".equals(s.words[at+1])) return null;
        String normalized = java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC).trim();
        int offset = normalized.indexOf(s.words[at+1]);
        if (offset <= 0 || FrameConsent.pending(text) || ExecutionScope.blocked(normalized)
                || RequestQualifiers.fixedVeto(normalized) || !RolePolicy.validates(text,full,model)
                || score(neutral()) < .98f || score(marked()) < .90f) return null;
        String lead = normalized.substring(0,offset).replace(" ","");
        SemanticModel.Prediction independent = spoken.interpretation(text);
        if (independent == null || "REMOTE".equals(independent.action) && independent.direct < .15f
                || !ClauseEvidence.strong(spoken.outer.predict(lead+"，|"),"DIRECT",.75f)) return null;
        String body = normalized.substring(offset+1).trim();
        return LocalInterpreter.sameInstruction(body,full) ? full : null;
    }

    // A spoken number directly against an unambiguous creature may
    // already express its own counting unit. Compare a second reading
    // with only that number printed in decimal. Never supply a missing
    // noun, action, preposition, position or quantity in the second view.
    private LocalPlan numericReading(String text, IntentModel model, SpokenInterpreter heads) {
        if (auditor == null || heads.scope == null || heads.realization == null
                || !"SUMMON".equals(typed.action) || !typed.action.equals(raw.action)
                || !typed.accepts(.85f) || !raw.accepts(.92f) || typed.unknown != 0 || raw.unknown > 1
                || roles.reading.minimum() < .97f || !RolePolicy.complete(roles)) return null;
        int[] pos = roles.reading.index;
        SlotSequence s = roles.tokens;
        if (pos[1] < 1 || pos[0] != pos[1]+1 || pos[2] != 0 || pos[3] != 0
                || s.input.charAt(pos[0]-1) != 'M' || s.numbers[pos[1]] <= 1
                || s.input.indexOf('?') >= 0 || s.input.length() > 24) return null;
        for (int i = 1; i <= s.input.length(); i++) {
            if ((i != pos[0] && s.entries[i] != null) || (i != pos[1] && s.numbers[i] >= 0)) return null;
        }
        String norm = java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC).trim();
        String numeral = s.words[pos[1]], digits = Integer.toString(s.numbers[pos[1]]);
        int at = norm.indexOf(numeral);
        if (digits.equals(numeral) || at < 0 || at != norm.lastIndexOf(numeral)
                || norm.indexOf(':') >= 0 || FrameConsent.pending(text) || ExecutionScope.blocked(norm)
                || RequestQualifiers.fixedVeto(norm) || score(neutral()) < .65f || score(marked()) < .60f
                || !ClauseEvidence.strong(ClauseEvidence.aspect(heads,s),"PRESENT",.975f)) return null;
        LocalPlan plan = roles.compile();
        if (plan == null || !RolePolicy.validates(text,plan,model)) return null;
        String decimal = norm.substring(0,at) + digits + norm.substring(at+numeral.length());
        SlotSequence other = SlotSequence.tokenize(decimal,model.lexicon);
        if (other == null || !s.input.equals(other.input)
                || s.numbers[pos[1]] != other.numbers[pos[1]]
                || !s.words[pos[0]].equals(other.words[pos[0]])) return null;
        return LocalInterpreter.sameInstruction(decimal,plan) ? plan : null;
    }

    // The object posterior can be split between two occurrences of
    // the exact same catalog word. Sum just that mass; the amount and
    // recipient must still have a single, unambiguous source each.
    private LocalPlan repeatedHead(String text, IntentModel model, SpokenInterpreter spoken) {
        if (auditor == null || spoken.scope == null || spoken.realization == null) return null;
        String expected = "GIVE".equals(typed.action) ? "GRANT" : "SUMMON".equals(typed.action) ? "SPAWN" : null;
        if (expected == null || !typed.action.equals(raw.action)) return null;
        int[] pos = roles.reading.index;
        if (pos[0] == 0 || pos[1] == 0 || pos[3] != 0) return null;
        SlotSequence s = roles.tokens;
        String t = s.input;
        long extra = RolePolicy.unbound(roles);
        if (Long.bitCount(extra) != 1) return null;
        int spare = Long.numberOfTrailingZeros(extra);
        if (t.length() < 4 || t.indexOf('?') >= 0 || "IMB".indexOf(t.charAt(pos[0]-1)) < 0
                || t.charAt(pos[0]-1) != t.charAt(spare-1) || s.words[pos[0]].length() < 2
                || !s.words[pos[0]].equals(s.words[spare]) || roles.reading.sharedMinimum(spare) < .96f) return null;
        for (int i = 1; i <= t.length(); i++)
            if (s.numbers[i] >= 0 && i != pos[1]) return null;
        int first = Math.min(pos[0],spare), end = Math.max(pos[0],spare);
        String norm = java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC).trim();
        if (norm.indexOf(':') >= 0 || typed.unknown != 0 || raw.unknown > 1
                || !typed.accepts(.85f) || !raw.accepts(.80f) || FrameConsent.pending(text)
                || ExecutionScope.blocked(text) || !ClauseEvidence.strong(
                        ClauseEvidence.aspect(spoken,s),"PRESENT",.99f)) return null;
        // Beyond one possible counting unit require explicit support
        // for the tail as an incidental ending, not a condition.
        String tail = t.substring(Math.max(pos[1],end)).replaceAll(",+$","");
        if (tail.length() > 1 && !ClauseEvidence.strong(
                ClauseEvidence.tail(spoken,tail),"ADJUNCT",.995f)) return null;
        String view = t.replace('M','O').replace('B','O').replace('I','O');
        if (!ClauseEvidence.strong(spoken.realization.predict(view),expected,.91f)) return null;
        LocalPlan plan = roles.compile();
        if (plan == null || !RolePolicy.validates(text,plan,model)) return null;
        if (pos[1] < end) {
            // Quantity before a restated noun. Do not trim a clause to
            // obtain an executable request. Suppress just one copy of
            // the word, keeping all surrounding context and punctuation.
            if (!typed.accepts(.96f) || !raw.accepts(.96f) || score(marked()) < .90f) return null;
            String word = s.words[first];
            int a = norm.indexOf(word), b = norm.lastIndexOf(word);
            if (a < 0 || b < a + word.length() || b != norm.indexOf(word,a + word.length())) return null;
            String one = norm.substring(0,a) + norm.substring(a + word.length());
            String two = norm.substring(0,b) + norm.substring(b + word.length());
            return LocalInterpreter.sameInstruction(one,plan)
                    || !one.equals(two) && LocalInterpreter.sameInstruction(two,plan) ? plan : null;
        }
        if (first > 1) {
            // The words are embedded in a larger request. Do not
            // discard their surrounding clauses. Compare the marked
            // bindings of both positions and the unmarked sentence.
            if (!typed.accepts(.97f) || !raw.accepts(.97f) || score(neutral()) < .985f
                    || !JointIntent.accepts(spoken.interpretation(text),plan,.9f)) return null;
            // Hide the amount and its surrounding clause. It cannot
            // license an object that was merely mentioned or rejected.
            StringBuilder head = new StringBuilder();
            for (int i = 1; i <= end; i++) head.append(s.words[i]);
            NeuralOrder prefix = read(head.toString(),model,spoken);
            if (prefix == null || !prefix.typed.action.equals(typed.action) || !prefix.raw.action.equals(raw.action)
                    || !prefix.typed.accepts(.90f) || !prefix.raw.accepts(.90f)) return null;
            int[] rival = pos.clone();
            rival[0] = spare;
            float alternate = score(BindingReader.review(auditor,roles.encoded,typed.choice,rival));
            return Math.max(alternate,score(marked())) >= .70f ? plan : null;
        }
        // A stutter at the head is compared with a complete second
        // reading that differs only in the number of repeated tokens.
        if (end != 2 && (end != 3 || !",".equals(s.words[2])) || !norm.startsWith(s.words[1])) return null;
        int start = t.charAt(end) == ',' ? end + 1 : end;
        if (start > end && !",".equals(s.words[start]) || pos[1] <= start
                || t.substring(start,pos[1]).indexOf(',') >= 0) return null;
        String rest = norm.substring(s.words[1].length()).trim();
        if (end == 3 && rest.startsWith(",")) rest = rest.substring(1).trim();
        return rest.startsWith(s.words[1]) && LocalInterpreter.sameInstruction(rest,plan) ? plan : null;
    }

    // For a plain introductory clause, compare two analyses without
    // dropping any named player, object, measurement or quoted speech.
    // Every argument comes from the complete request. The second reading
    // can veto but cannot originate a command or change any of its fields.
    private LocalPlan consensus(String text, IntentModel model, SpokenInterpreter spoken) {
        if (spoken.scope == null || spoken.realization == null || auditor == null || text.indexOf(':') >= 0) return null;
        String view = roles.tokens.input;
        int at = view.indexOf(',');
        if (at < 1 || at > 18 || at != view.lastIndexOf(',') || at + 1 == view.length()
                || view.indexOf('?') >= 0 || stockMentioned() || propertyMentioned() || unitMentioned()) return null;
        for (int i = 0; i < view.length(); i++) {
            char c = view.charAt(i);
            if (i < at && Character.UnicodeScript.of(c) != Character.UnicodeScript.HAN
                    || "“”「」『』()".indexOf(c) >= 0) return null;
        }
        String separator = roles.tokens.words[at + 1];
        if (separator.length() != 1 || ",。;".indexOf(separator) < 0) return null;
        String normalized = java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC).trim();
        int seam = normalized.indexOf(separator);
        if (seam < 1 || !normalized.substring(0,seam).replace(" ","").equals(view.substring(0,at))
                || FrameConsent.pending(text) || RequestQualifiers.fixedVeto(normalized)
                || ExecutionScope.blocked(normalized)
                || !ClauseEvidence.strong(ClauseEvidence.aspect(spoken,roles.tokens),"PRESENT",.995f)) return null;
        String body = normalized.substring(seam + 1).trim();
        LocalPlan full = LocalInterpreter.specialized(text);
        // An observation about no longer needing a benefit may support
        // removing one specific effect. It can never authorize a blanket
        // clear, a change of target or an assignment of a new total.
        boolean bounded = full != null && full.kind == LocalPlan.Kind.SINGLE
                && (full.value.startsWith("effect clear ") && full.value.contains(" minecraft:")
                    || full.value.startsWith("experience add "));
        SemanticModel.Prediction preamble = ClauseEvidence.introduction(spoken,roles.tokens);
        if (ClauseEvidence.strong(preamble,"UNASKED",.95f)) return null;
        LocalPlan proposal = bounded && ClauseEvidence.strong(preamble,"PRESENT",.995f)
                ? full : affirmed(text,body,spoken);
        if (proposal == null || full != null && !LocalInterpreter.identical(proposal,full)
                || !RolePolicy.validates(text,proposal,model)) return null;
        return LocalInterpreter.sameInstruction(body,proposal) ? proposal : null;
    }

    private LocalPlan affirmed(String text, String body, SpokenInterpreter spoken) {
        if (!typed.action.equals(raw.action) || typed.unknown != 0 || raw.unknown > 2
                || !typed.accepts(.85f) || !raw.accepts(.85f) || roles.reading.minimum() < .94f
                || !RolePolicy.complete(roles) || score(neutral()) < .91f || score(marked()) < .94f) return null;
        String task;
        switch (typed.action) {
            case "GIVE": task = "GRANT"; break;
            case "SUMMON": task = "SPAWN"; break;
            case "CURE": task = "REMOVE"; break;
            case "XP_ADD_LEVELS": case "XP_ADD_POINTS": task = "REWARD"; break;
            case "XP_SUB_LEVELS": case "XP_SUB_POINTS": task = "CHARGE"; break;
            case "EFFECT": task = "APPLY"; break;
            default: return null;
        }
        String view = roles.tokens.input;
        for (int i = 0; i < view.length(); i++)
            if (view.charAt(i) == 'U' && roles.reading.index[1] != i + 1 && roles.reading.index[3] != i + 1) return null;
        SemanticModel.Prediction form = spoken.realization.predict(view.replace('B','O').replace('M','O').replace('I','O'));
        return ClauseEvidence.strong(form,task,.90f) && spoken.locates(text,body,typed.action)
                ? roles.compile() : null;
    }

    private static boolean grantReading(SemanticModel.Prediction p) {
        return "GIVE".equals(p.action) || "GIVE_MORE".equals(p.action);
    }

    // Treat a past change as context only for an independently granted
    // ADDITIONAL quantity. Preserve both offsets. Check the actual binding,
    // the reversed numbering, and a competing target-total interpretation
    // on the same utterance. No word substitution, deletion or re-parsing.
    private LocalPlan independentAmount(String request, IntentModel registry, SpokenInterpreter reader) {
        if (!grantReading(typed) || !grantReading(raw) || typed.unknown != 0 || raw.unknown > 1
                || roles.reading.index[3] == 0 || roles.reading.minimum() < .965f || !RolePolicy.complete(roles)
                || !typed.accepts(.52f) || !raw.accepts(.55f) || !(typed.accepts(.91f) || raw.accepts(.91f))
                || !StockReference.observation(request,roles,reader.stockContexts)) return null;
        if (!ClauseEvidence.strong(ClauseEvidence.relation(reader,roles),"EXTRA",.995f)
                || score(neutral()) < .99f) return null;
        int opcode = reader.parser.opcode("GIVE_MORE");
        int total = reader.parser.opcode("GIVE_GAP");
        if (opcode < 0 || total < 0) return null;
        int[] slots = roles.reading.index;
        SemanticModel.Prediction direct = BindingReader.review(auditor,roles.encoded,opcode,slots);
        if (score(direct) < .99f) return null;
        int[] reverse = slots.clone();
        reverse[1] = slots[3];
        reverse[3] = slots[1];
        SemanticModel.Prediction swapped = BindingReader.review(auditor,roles.encoded,opcode,reverse);
        SemanticModel.Prediction gap = BindingReader.review(auditor,roles.encoded,total,slots);
        if (swapped == null || gap == null || !"CONFLICT".equals(swapped.action) || !"CONFLICT".equals(gap.action)
                || Math.min(swapped.probability,gap.probability) < .99f) return null;
        LocalPlan grant = roles.additional();
        return grant != null && RolePolicy.additional(request,grant,registry) ? grant : null;
    }

    SemanticModel.Prediction literalVote() { return raw; }
    float commitment() { return score(neutral()); }

    // A complete, explicitly counted object may have no specialist
    // parse. Do not use an imperative word as a substitute: require the
    // full-sentence readings, all argument positions and both unmarked
    // and marked compatibility judgments. No unclaimed article or clause.
    boolean counted() {
        if (!typed.action.equals(raw.action) || typed.unknown > 0 || raw.unknown > 1
                || !typed.accepts(.80f) || !raw.accepts(.80f)
                || roles.reading.minimum() < .94f || !RolePolicy.complete(roles)) return false;
        int[] ids = roles.reading.index;
        String t = roles.tokens.input;
        if (ids[0] == 0 || ids[1] == 0 || ids[3] != 0 || t.length() > 20 || t.indexOf('?') >= 0)
            return false;
        int first = Math.min(ids[0],ids[1]), last = Math.max(ids[0],ids[1]);
        if (ids[2] != 0) {
            first = Math.min(first,ids[2]);
            last = Math.max(last,ids[2]);
        }
        for (int k = 0; k < t.length(); k++) {
            char c = t.charAt(k);
            if (c == 'U' && k+1 != ids[1]) return false;
            if (c == ',' && k > 0 && k+1 < t.length() && (k+1 < first || k+1 > last)) return false;
        }
        return commitment() > .86f && score(marked()) > .86f;
    }

    private static boolean stockOperation(String action) {
        return action.equals("GIVE_GAP") || action.equals("GIVE_MORE");
    }

    boolean stockMentioned() {
        return stockOperation(typed.action) || stockOperation(raw.action);
    }

    LocalPlan stock(String request, IntentModel registry, SpokenInterpreter reader) {
        if (auditor == null || typed.unknown != 0 || raw.unknown > 1
                || !typed.action.equals(raw.action) || !stockOperation(typed.action)
                || !typed.accepts(.70f) || !raw.accepts(.75f) || roles.reading.minimum() < .85f
                || !RolePolicy.complete(roles) || !StockReference.permits(request,roles,reader.stockContexts)) return null;
        SemanticModel.Prediction relation = ClauseEvidence.relation(reader,roles);
        if (!typed.accepts(.85f)) {
            // Both decoders must agree on the operation. If the typed
            // reader has weak intent but very clear argument positions,
            // require extra confirmation from the masked relation, the
            // literal reader and the unmarked critic. The two competing
            // interpretations below must still fail independently.
            String expected = "GIVE_GAP".equals(typed.action) ? "TARGET" : "EXTRA";
            if (!raw.accepts(.85f) || raw.unknown != 0 || roles.reading.minimum() < .985f
                    || score(neutral()) < .99f || !ClauseEvidence.strong(relation,expected,.995f)) return null;
        }
        if (relation != null) {
            String opposite = "GIVE_GAP".equals(typed.action) ? "EXTRA" : "TARGET";
            if (ClauseEvidence.strong(relation,opposite,.98f) || relation.unknown == 0
                    && "REMOTE".equals(relation.action) && relation.probability > .985f) return null;
        }
        LocalPlan plan = roles.compile();
        if (plan == null || score(neutral()) < .85f || score(marked()) < .96f) return null;
        int[] rival = roles.reading.index.clone();
        int original = rival[1];
        rival[1] = rival[3];
        rival[3] = original;
        SemanticModel.Prediction reversed = BindingReader.review(auditor,roles.encoded,typed.choice,rival);
        if (reversed == null || !"CONFLICT".equals(reversed.action) || reversed.probability < .82f) return null;
        // Independently oppose the *opcode*, keeping the same operand order.
        // Neither counterfactual can ever become an executable plan.
        // A low literal score is acceptable only with strong evidence
        // on the typed input, both operands, the neutral view and each
        // of the two independent counterfactuals below.
        if (!raw.accepts(.85f) && (!typed.accepts(.94f) || roles.reading.minimum() < .94f
                || score(neutral()) < .94f)) return null;
        boolean firm = typed.accepts(.90f) && raw.accepts(.90f) && roles.reading.minimum() >= .94f
                && score(neutral()) >= .94f;
        int other = reader.parser.opcode(typed.action.equals("GIVE_MORE") ? "GIVE_GAP" : "GIVE_MORE");
        if (other < 0) return null;
        SemanticModel.Prediction alternative =
                BindingReader.review(auditor,roles.encoded,other,roles.reading.index);
        if (alternative == null || !"CONFLICT".equals(alternative.action)
                || alternative.probability < .82f) return null;
        if (!firm && Math.min(score(marked()),Math.min(reversed.probability,alternative.probability)) < .99f)
            return null;
        return RolePolicy.validates(request, plan, registry, false, true) ? plan : null;
    }

    private boolean contradicts(SpokenInterpreter reader, String alternative, float minimum) {
        int other = reader.parser.opcode(alternative);
        if (other < 0 || auditor == null) return false;
        SemanticModel.Prediction p = BindingReader.review(auditor, roles.encoded, other, roles.reading.index);
        return p != null && "CONFLICT".equals(p.action) && p.probability >= minimum;
    }

    // A dozen, a stack and a single item require different arithmetic;
    // a spawn egg is an item, not permission to spawn a living mob.
    private static boolean derived(String op) {
        return op.equals("EGG") || op.contains("DOZEN");
    }

    // The two readers can use different representations for the same
    // inventory object: literal name vs. creature + product relation.
    // Reconcile only a pointer to a complete, typed registry item. An
    // entity pointer must still pass the derived-operation proof below.
    private boolean sameProduct() {
        if (auditor == null || !"EGG".equals(raw.action) || !"GIVE".equals(typed.action)
                || typed.unknown != 0 || !typed.accepts(.95f) || roles.reading.minimum() < .95f) return false;
        int noun = roles.reading.index[0];
        if (noun == 0) return false;
        SlotLexicon.Entry word = roles.tokens.entries[noun];
        return word != null && word.item != null && word.item.endsWith("_spawn_egg")
                && raw.direct > .90f && score(marked()) >= .95f && score(neutral()) >= .90f;
    }

    boolean unitMentioned() {
        return derived(typed.action) || derived(raw.action) && !sameProduct() || MeasureEquivalent.present(roles.tokens);
    }

    LocalPlan unit(String text, IntentModel model, SpokenInterpreter reader) {
        LocalPlan first = learnedUnit(text,model,reader);
        return first != null ? first : MeasureEquivalent.review(text,roles.tokens,model,reader);
    }

    // The alternative reading must itself be understood as a grant by
    // both students. A noun or a measure alone is never an instruction.
    LocalPlan measuredGrant(String text, IntentModel model) {
        if (auditor == null || !typed.action.equals("GIVE") || !raw.action.equals("GIVE")
                || !typed.accepts(.93f) || !raw.accepts(.90f) || roles.reading.minimum() < .96f
                || typed.unknown != 0 || raw.unknown > 1
                || score(neutral()) < .90f || score(marked()) < .94f) return null;
        return direct(text,model);
    }

    private LocalPlan learnedUnit(String text, IntentModel model, SpokenInterpreter reader) {
        if (!derived(typed.action) || !RolePolicy.group(typed.action).equals(raw.action)
                || auditor == null || typed.unknown > 0 || raw.unknown > 2
                || !typed.accepts(.88f) || !raw.accepts(.88f) || roles.reading.minimum() < .93f
                || !RolePolicy.complete(roles) || score(neutral()) < .92f || score(marked()) < .95f)
            return null;
        boolean egg = typed.action.equals("EGG");
        String rival = egg ? "SUMMON" : typed.action.replace("DOZEN","PACK");
        if (!contradicts(reader,rival,.90f)) return null;
        LocalPlan plan = roles.compile();
        boolean correct = egg ? RolePolicy.validates(text,plan,model) : RolePolicy.dozen(text,plan,model);
        return correct ? plan : null;
    }

    // Visibility and indexing basis are independent fields. A compiler
    // without these operands must not supply an implicit value for either.
    boolean propertyMentioned() {
        return explicit(typed.action) || explicit(raw.action) || roles.tokens.input.contains("放大器")
                || roles.tokens.input.contains("粒子")
                && (typed.action.startsWith("EFFECT") || raw.action.startsWith("EFFECT"));
    }

    private static boolean explicit(String op) {
        return op.startsWith("EFFECT_SHOW") || op.startsWith("EFFECT_HIDE") || op.contains("_AMP")
                || op.startsWith("EFFECT") && op.endsWith("_SPAN");
    }

    LocalPlan property(String text, IntentModel model, SpokenInterpreter reader) {
        if (!explicit(typed.action) || auditor == null || typed.unknown > 0 || raw.unknown > 2
                || !typed.accepts(.88f) || !raw.accepts(.88f) || roles.reading.minimum() < .90f
                || !RolePolicy.complete(roles)) return null;
        boolean hide = typed.action.startsWith("EFFECT_HIDE");
        boolean show = typed.action.startsWith("EFFECT_SHOW");
        boolean amp = typed.action.contains("_AMP");
        if (!hide && !show && roles.tokens.input.contains("粒子")) return null;
        String scale = typed.action.endsWith("_MIN") ? "_MIN" : typed.action.endsWith("_SPAN") ? "_SPAN" : "";
        String stem = hide ? "EFFECT_HIDE" : show ? "EFFECT_SHOW" : "EFFECT";
        String basis = amp ? "_AMP" : "";
        String opposite = hide ? "EFFECT_SHOW" : "EFFECT_HIDE";
        if (reader.parser.opcode("EFFECT_SHOW") < 0) {
            // Earlier paired readers only supervised one of the flag values.
            if (!hide || !raw.action.equals("EFFECT")) return null;
            opposite = "EFFECT";
        } else if (!raw.action.equals(stem + basis)) return null;
        if (score(marked()) < .94f || score(neutral()) < .90f) return null;
        if ((hide || show) && !contradicts(reader,opposite + basis + scale,.80f)) return null;
        if (amp && !contradicts(reader,stem + scale,.90f)) return null;
        if (scale.equals("_SPAN") && !contradicts(reader,stem + basis + "_MIN",.90f)) return null;
        LocalPlan plan = roles.compile();
        return RolePolicy.validates(text,plan,model) ? plan : null;
    }

    private boolean observedObject() {
        String a = RolePolicy.group(typed.action);
        return a.equals("GIVE") || a.equals("SUMMON") || a.equals("ARMOR");
    }

    LocalPlan direct(String text, IntentModel registry) {
        if (!RolePolicy.group(typed.action).equals(raw.action) || typed.unknown > 0 || raw.unknown > 2
                || !typed.accepts(.56f) || !raw.accepts(.56f)
                || roles.reading.minimum() < .90f || !RolePolicy.complete(roles)) return null;
        LocalPlan plan = roles.compile();
        return RolePolicy.validates(text,plan,registry) ? plan : null;
    }

    // No grammar classifier has to recognize an imperative verb or an
    // introductory phrase before the learned parser is allowed to act.
    // Crossing into a non-object opcode requires independent action
    // evidence from the commitment reader, trained on different examples.
    // No imperative phrase, slot template or extractable substring can
    // authorize this path. Spatial jobs keep the stricter geometry reader.
    boolean independent(String request, LocalPlan proposal, SpokenInterpreter spoken) {
        if (shortCommand()) return true;
        if (auditor == null || roles.tokens.input.length() > 22 || roles.tokens.input.indexOf(',') >= 0
                || roles.tokens.input.indexOf('?') >= 0 || roles.operation.startsWith("TP_")
                || proposal.kind != LocalPlan.Kind.SINGLE || proposal.value.startsWith("spawnpoint ")
                || !typed.accepts(.985f) || !raw.accepts(.985f) || roles.reading.minimum() < .98f
                || score(neutral()) < .98f || score(marked()) < .99f) return false;
        // Unclaimed one-tokens can be temporal triggers, not articles.
        // Send them through the full context reader rather than the fast path.
        for (int i = 0; i < roles.tokens.input.length(); i++)
            if (roles.tokens.input.charAt(i) == 'U' && roles.reading.index[1] != i + 1
                    && roles.reading.index[3] != i + 1) return false;
        return JointIntent.accepts(spoken.interpretation(request),proposal,.94f);
    }

    private boolean shortCommand() {
        if (!observedObject() || roles.tokens.input.length() > 12 || roles.reading.minimum() < .95f
                || roles.tokens.input.indexOf('?') >= 0)
            return false;
        // Separate clauses must go through the scope verifier, not the
        // short utterance path. Edge punctuation does not add a clause.
        String view = roles.tokens.input;
        int start = 0, end = view.length();
        while (start < end && view.charAt(start) == ',') start++;
        while (end > start && view.charAt(end - 1) == ',') end--;
        int seam = view.indexOf(',', start);
        if (seam >= 0 && seam < end && (seam - start > 2 || view.lastIndexOf(',', end - 1) > seam)) return false;
        // If either action reading is tentative, require independently
        // strong evidence of a current request *without* marking any roles.
        return (auditor == null || score(neutral()) > .90f && score(marked()) > .90f
                && (typed.accepts(.92f) && raw.accepts(.92f) || score(neutral()) >= .97f))
                && typed.accepts(.84f) && raw.accepts(.84f)
                && (typed.accepts(.97f) || raw.accepts(.97f));
    }

    private SemanticModel.Prediction neutral() {
        if (neutral == null) neutral = BindingReader.review(auditor,roles.encoded,0,null);
        return neutral;
    }

    private SemanticModel.Prediction marked() {
        if (marked == null)
            marked = BindingReader.review(auditor, roles.encoded, typed.choice, roles.reading.index);
        return marked;
    }

    private static float score(SemanticModel.Prediction p) {
        return p != null && "MATCH".equals(p.action) ? Math.min(p.direct,p.probability) : 0;
    }

    // Try to refute a binding with the other literal in the SAME utterance.
    // Substitutions go only to the critic. They are never compiled or sent.
    private boolean distinct(int role, int candidate) {
        int[] rival = roles.reading.index.clone();
        rival[role] = candidate;
        SemanticModel.Prediction other = BindingReader.review(auditor, roles.encoded, typed.choice, rival);
        return other != null && "CONFLICT".equals(other.action) && other.probability >= .80f;
    }

    // Unlike a separate instruction, a pause BETWEEN bound operands
    // doesn't leave a suffix/prefix free to be a separate request. Strip
    // nothing; the full sentence still has to pass every verifier.
    private boolean connectedSlots() {
        int[] pos = roles.reading.index;
        String input = roles.tokens.input;
        if (pos[0] == 0 || pos[1] == 0 || input.length() > 18
                || !("SUMMON".equals(typed.action) || "GIVE".equals(typed.action))) return false;
        int start = Math.min(pos[0],pos[1]), end = Math.max(pos[0],pos[1]);
        if (pos[2] != 0) {
            start = Math.min(start,pos[2]);
            end = Math.max(end,pos[2]);
        }
        int pauses = 0;
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) != ',' || i == 0 || i == input.length()-1) continue;
            if (i + 1 < start || i + 1 > end) return false;
            pauses++;
        }
        return pauses > 0 && pauses <= 2 && typed.accepts(.87f) && raw.accepts(.85f)
                && roles.reading.minimum() >= .935f && score(neutral()) >= .90f && score(marked()) >= .90f;
    }

    // Two explicit player operands in a single transfer. Verify the
    // destination contrastively, not just the presence of two names.
    private LocalPlan transfer(String text, IntentModel registry) {
        if (!typed.accepts(.90f) || !raw.accepts(.75f) || roles.reading.minimum() < .93f
                || !RolePolicy.complete(roles) || roles.tokens.input.indexOf('?') >= 0
                || score(neutral()) < .96f || score(marked()) < .96f) return null;
        int[] other = roles.reading.index.clone();
        if (other[2] == 0 || other[3] == 0) return null;
        int origin = other[2];
        other[2] = other[3];
        other[3] = origin;
        SemanticModel.Prediction swapped = BindingReader.review(auditor, roles.encoded, typed.choice, other);
        if (swapped == null || !"CONFLICT".equals(swapped.action) || swapped.probability < .97f) return null;
        LocalPlan plan = roles.compile();
        return RolePolicy.validates(text,plan,registry) ? plan : null;
    }

    LocalPlan review(String text, IntentModel registry) {
        if (auditor == null || typed.unknown != 0 || raw.unknown > 2
                || !RolePolicy.group(typed.action).equals(raw.action)
                || !typed.accepts(.65f) || !raw.accepts(.65f) || roles.reading.minimum() < .89f)
            return null;
        if (typed.action.equals("TP_PAIR")) return transfer(text,registry);
        // No coordinate, selector, group or storm action is reopened this way.
        if (typed.action.startsWith("TP_") || typed.action.equals("STORM")) return null;
        long extra = RolePolicy.unbound(roles);
        if (extra < 0 || Long.bitCount(extra) > 2 || roles.tokens.input.indexOf('?') >= 0) return null;
        LocalPlan plan = roles.compile();
        if (plan == null) return null;
        if (extra == 0)
            return (score(marked()) >= .99998f && score(neutral()) >= .85f || connectedSlots())
                    && RolePolicy.validates(text,plan,registry) ? plan : null;
        // One operation with a corrected argument, not a list of commands.
        if (FrameConsent.pending(text)) return null;
        String act = roles.operation;
        boolean singleCount = act.equals("GIVE") || act.equals("SUMMON");
        if (!singleCount && !act.startsWith("EFFECT") && !act.equals("CURE")) return null;
        if (!typed.accepts(.92f) || !raw.accepts(.90f) || roles.reading.minimum() < .93f
                || score(marked()) < .96f || score(neutral()) < .98f) return null;
        boolean revision = false, sameWord = false;
        int[] ids = roles.reading.index;
        String tokens = roles.tokens.input;
        while (extra != 0) {
            int position = Long.numberOfTrailingZeros(extra);
            extra &= extra - 1;
            char type = tokens.charAt(position-1);
            if (type == 'N') {
                if (!singleCount || revision || ids[1] == 0 || !distinct(1,position)) return null;
                revision = true;
            } else if (type == 'I' || type == 'M' || type == 'S' || type == 'B') {
                if (ids[0] == 0) return null;
                SlotLexicon.Entry e = roles.tokens.entries[position];
                boolean compatible = act.equals("GIVE") ? e.item != null :
                        act.equals("SUMMON") ? e.mob != null : e.effect != null;
                if ("bucket".equals(e.item)) return null;
                if (roles.tokens.words[ids[0]].equals(roles.tokens.words[position])) sameWord = true;
                if (compatible && !distinct(0,position)) return null;
                // A nearby, unused token may be part of an unsupported
                // compound rather than a separate request. No splitting it.
                if (!compatible && (!singleCount || score(marked()) < .985f
                        || tokens.substring(Math.min(ids[0],position), Math.max(ids[0],position)-1).indexOf(',')<0))
                    return null;
            } else return null;
        }
        if (!revision && sameWord) return null;
        return RolePolicy.validates(text,plan,registry,revision) ? plan : null;
    }

    // Four roles cannot represent a coordinate triple or the
    // compatibility between an enchantment and a held tool. Do not
    // approximate either. Recover a complete specialist argument list
    // only after seeing the intact sentence and its independent outside.
    private LocalPlan framedArguments(String text, IntentModel registry, SpokenInterpreter spoken) {
        if (!("TP_COORD".equals(typed.action) || "MOVE".equals(typed.action)
                || "ENCHANT".equals(typed.action) || "RESPAWN_AT".equals(typed.action)
                || "SUMMON_AT".equals(typed.action))) return null;
        if (auditor == null || spoken.outer == null || typed.unknown > 1 || raw.unknown > 2
                || !typed.action.equals(raw.action) || !typed.accepts(.86f) || !raw.accepts(.86f)
                || roles.tokens.input.indexOf('?') >= 0 || score(neutral()) < .91f
                || ExecutionScope.blocked(text)) return null;
        CommandSpan select = spoken.confirmedBoundary(text);
        if (select == null || !select.intent.accepts(.9f)
                || Math.min(select.startConfidence,select.endConfidence) < .72f) return null;
        int left = select.before.replace(" ","").length();
        int right = left + select.body.replace(" ","").length();
        for (int i = 1, pos = 0; i <= roles.tokens.input.length(); i++) {
            int end = pos + roles.tokens.words[i].length();
            if (pos < left && left < end || pos < right && right < end) return null;
            if (pos < left || end > right) {
                // Never separate a sign, a second player, item, measure or
                // enchantment from what the specialist will be checking.
                char c = roles.tokens.input.charAt(i - 1);
                if ("IPKSMHBN^~+-.".indexOf(c) >= 0 || c == 'U' && !FrameConsent.accounted(select))
                    return null;
            }
            pos = end;
        }
        LocalPlan inner = LocalInterpreter.boundArguments(select);
        if (!matches(select,inner) || !RolePolicy.validates(text,inner,registry)) return null;
        return inner;
    }

    // This path requires command identity, not just action agreement:
    // the uncut parser supplies the fields and a separately segmented
    // reading must produce precisely the same command. No guessed
    // recipient, number or kit may stay outside the executable span.
    LocalPlan dialogue(String text, IntentModel registry, SpokenInterpreter spoken) {
        LocalPlan extended = framedArguments(text,registry,spoken);
        if (extended != null) return extended;
        if (spoken.outer == null || auditor == null || roles.tokens.input.indexOf('?') >= 0
                || typed.unknown > 1 || raw.unknown > 3
                || !typed.accepts(.84f) || !raw.accepts(.84f)
                || !RolePolicy.group(typed.action).equals(raw.action)
                || roles.reading.minimum() < .91f || !RolePolicy.complete(roles)
                || score(neutral()) < .85f || score(marked()) < .93f) return null;
        LocalPlan proposal = roles.compile();
        if (!RolePolicy.validates(text,proposal,registry)) return null;
        CommandSpan section = spoken.confirmedBoundary(text);
        if (section == null || !matches(section,proposal)) return null;
        int left = section.before.replace(" ","").length();
        int right = left + section.body.replace(" ","").length();
        for (int i = 1, offset = 0; i <= roles.tokens.input.length(); i++) {
            int end = offset + roles.tokens.words[i].length();
            if (offset < left && left < end || offset < right && right < end) return null;
            if (offset < left || end > right) {
                // A bare "one" outside the authorized span may belong to
                // an entirely different job; it cannot be silently erased.
                if (roles.tokens.input.charAt(i - 1) == 'U' && !FrameConsent.accounted(section)) return null;
                for (int pos : roles.reading.index) if (pos == i) return null;
            }
            offset = end;
        }
        return LocalInterpreter.corroborates(section,proposal) ? proposal : null;
    }

    CommandSpan span(String text, SpokenInterpreter spoken) {
        if (text.length() < 7 || !RolePolicy.group(typed.action).equals(raw.action)
                || !typed.accepts(.55f) || !raw.accepts(.55f) || typed.unknown > 2 || raw.unknown > 3) return null;
        CommandSpan selected = spoken.learnedSpan(text);
        if (selected == null) return null;
        int left = selected.before.replace(" ","").length();
        int right = left + selected.body.replace(" ","").length();
        for (int i = 1, offset = 0; i <= roles.tokens.input.length(); i++) {
            int end = offset + roles.tokens.words[i].length();
            if (offset < left && left < end || offset < right && right < end) return null;
            if (end <= left || offset >= right) {
                char c = roles.tokens.input.charAt(i-1);
                if (c == 'N' || c == 'P' || c == 'K') return null;
            }
            offset = end;
        }
        return selected;
    }

    boolean matches(CommandSpan span, LocalPlan plan) {
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE || plan.kind == LocalPlan.Kind.LIGHTNING
                || !JointIntent.accepts(span.intent, plan, .86f)) return false;
        if (plan.kind == LocalPlan.Kind.ARMOR) return typed.action.equals("ARMOR");
        String label = RolePolicy.group(typed.action);
        if (label.equals("RESPAWN_AT")) return span.intent.action.equals("SPAWNPOINT");
        if (label.equals("SUMMON_AT")) return span.intent.action.equals("SUMMON");
        return label.equals(span.intent.action);
    }

    // When a specialist compiler authorized a *shorter* item (ore -> gem,
    // spawn egg -> living entity), retain neither its type nor its spelling.
    // Accept correction only for the unique grounded slot when the views
    // agree on the intended action. A disagreement over the owner, quantity or position is unresolved.
    LocalPlan reconcile(LocalPlan existing, String request, IntentModel model) {
        if (existing == null || existing.kind == LocalPlan.Kind.NOTICE) return existing;
        int conflict = RegistryConflict.conflict(existing, roles.tokens, model.lexicon);
        if (conflict != 0) {
            // This is a field repair, not a new imperative. There is
            // already a positive execution decision. Copy the full word
            // only when the independently selected pointer, recipient,
            // quantity, positional constraints and server bounds agree.
            if (conflict < 0 || roles.reading.index[0] != conflict || !observedObject()
                    || typed.probability < .50f || typed.direct < .35f
                    || roles.reading.minimum() < .86f || !RolePolicy.complete(roles)) return null;
            LocalPlan full = roles.compile();
            return RegistryConflict.preserves(existing, full) && RolePolicy.validates(request, full, model)
                    ? full : null;
        }
        int quantity = RegistryConflict.droppedQuantity(existing,roles.tokens);
        if (quantity != 0) {
            if (roles.reading.index[1] != quantity || !typed.accepts(.85f) || !raw.accepts(.80f)
                    || roles.reading.minimum() < .91f
                    || !("SUMMON".equals(typed.action) || "GIVE".equals(typed.action))) return null;
            LocalPlan bound = direct(request,model);
            return RegistryConflict.sameSubject(existing,bound) ? bound : null;
        }
        if (!typed.accepts(.60f)) return existing;
        boolean same = RolePolicy.group(roles.operation).equals(raw.action);
        if (!same && existing.kind != LocalPlan.Kind.SUMMON && !existing.value.startsWith("summon "))
            return existing;
        LocalPlan bound = roles.compile();
        if (bound == null || bound.kind != LocalPlan.Kind.SINGLE) return existing;
        if (existing.kind == LocalPlan.Kind.SINGLE && roles.operation.startsWith("EFFECT_HIDE")
                && bound.value.equals(existing.value + " true") && typed.accepts(.96f) && raw.accepts(.90f))
            return bound;
        if (!bound.value.startsWith("give ") || roles.reading.confidence[0] < .60f) return existing;
        // A count followed by a container may describe either the empty
        // container or its contents; only the container decoder knows that.
        if (bound.value.contains(" minecraft:bucket ")) return existing;
        String[] next = bound.value.split(" ");
        String printed;
        if (existing.kind == LocalPlan.Kind.SUMMON) {
            if (!next[1].equals("@s") || !next[3].equals(Integer.toString(existing.count))) return existing;
            printed = existing.value;
        } else if (existing.kind == LocalPlan.Kind.SINGLE && existing.value.startsWith("give ")) {
            String[] previous = existing.value.split(" ");
            if (previous.length != 4 || !next[1].equals(previous[1]) || !next[3].equals(previous[3])
                    || next[2].equals(previous[2])) return existing;
            printed = previous[2].replace("minecraft:", "");
            // A bare registry path is lexically indistinguishable from
            // a username to the pointer reader. If the independent
            // compiler bound that exact ID to the measured item, don't
            // overwrite it with a different noun in the surrounding text.
            if (!printed.equalsIgnoreCase(previous[1])) {
                for (String word : roles.tokens.words)
                    if (printed.equals(word)) return existing;
            }
        } else if (existing.kind == LocalPlan.Kind.SINGLE && existing.value.startsWith("summon ")
                && existing.value.endsWith(" ~ ~ ~") && next[1].equals("@s") && next[3].equals("1")) {
            printed = existing.value.split(" ")[1].replace("minecraft:", "");
        } else return existing;
        for (SlotLexicon.Entry entry : roles.tokens.entries) {
            if (entry == null) continue;
            if (printed.equals(entry.item) || printed.equals(entry.mob)) return existing;
            if (entry.item != null && !next[2].equals("minecraft:" + entry.item)) return existing;
        }
        // Literal longest-match item wins over an entity that is only a
        // substring, but never choose between two plausible registry types.
        if (!same && (roles.reading.confidence[0] < .99f || !RolePolicy.complete(roles)
                || !"SUMMON".equals(raw.action))) return null;
        if (roles.reading.minimum() < .75f || raw.probability < .5f) return null;
        return bound;
    }

    /** Negative evidence is asymmetric. These students weren't trained to
     * execute removals, tactical targeting or distributed lightning. Don't
     * treat abstention on those specialist classes as a cancellation. */
    boolean declined(LocalPlan plan) {
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE || plan.kind == LocalPlan.Kind.LIGHTNING
                || plan.value.startsWith("kill ") || plan.value.startsWith("execute ")) return false;
        if (!"REMOTE".equals(typed.action) || !"REMOTE".equals(raw.action)) return false;
        if (typed.probability > .995f && raw.probability > .995f
                && typed.direct < .005f && raw.direct < .005f) return true;
        if (auditor == null || typed.probability < .5f || raw.probability < .5f) return false;
        // Do not veto an out-of-vocabulary specialist on the basis of an
        // absent item, material, or entity in the new grounding dictionary.
        String t = roles.tokens.input;
        if (plan.kind == LocalPlan.Kind.ARMOR && !t.contains("K")) return false;
        if ((plan.kind == LocalPlan.Kind.SUMMON || plan.value.startsWith("summon "))
                && !t.contains("B") && !t.contains("M")) return false;
        if (plan.value.startsWith("effect give ") && !t.contains("S") && !t.contains("B")) return false;
        SemanticModel.Prediction p = neutral();
        if (p == null || !"REMOTE".equals(p.action) || p.direct >= .12f) return false;
        // These scores are correlated, not calibrated probabilities.
        float veto = (typed.direct + .0001f) * (raw.direct + .0001f) * p.direct;
        if (plan.value.startsWith("give ")) return veto < .00012f;
        return veto < .000008f && (p.direct < .002f || veto < .0000001f);
    }
}

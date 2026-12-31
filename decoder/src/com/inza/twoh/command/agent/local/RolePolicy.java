package com.inza.twoh.command.agent.local;

/** Structural, fail-closed constraints on a neural frame. No phrase recognition. */
final class RolePolicy {
    private RolePolicy() {}

    static boolean complete(LearnedCommand proposal) {
        return unbound(proposal) == 0;
    }

    // -1 = malformed frame or units not expressible by the opcode;
    // otherwise a bitset of unselected registry, number and player offsets.
    static long unbound(LearnedCommand proposal) {
        long spare = 0;
        SlotSequence seq = proposal.tokens;
        int[] ids = proposal.reading.index;
        for (int k = 0; k < ids.length; k++) {
            if (ids[k] == 0) continue;
            for (int j = 0; j < k; j++) if (ids[j] == ids[k]) return -1;
        }
        for (int i = 1; i <= seq.input.length(); i++) {
            if (i == ids[0] || i == ids[1] || i == ids[2] || i == ids[3]) continue;
            if (proposal.durationField != null && i == proposal.durationField.remainder) continue;
            // A bare one can be a grammatical article. Every other literal
            // quantity and every explicit player must be accounted for.
            char type = seq.input.charAt(i-1);
            // 钟 is both an item and the second half of a unit of time.
            if (type == 'I' && "钟".equals(seq.words[i]) && i > 1
                    && ("分".equals(seq.words[i-1]) || "秒".equals(seq.words[i-1]))) continue;
            // A clock or adverb can contain a second, unrelated
            // registry spelling. Only ignore a word at a clause boundary,
            // never a counted object or a decoded argument.
            if (type=='M' && "马".equals(seq.words[i]) && i+1 < seq.input.length()
                    && (i==1 || seq.input.charAt(i-2)==',')
                    && seq.input.charAt(i)=='上'
                    && "就让给替帮把将为请发来切开换改刷召生调传".indexOf(seq.input.charAt(i+1))>=0) continue;
            // A repeated literal may describe both the owner of the
            // observed balance and the recipient. A different name or
            // registry ID is never made equivalent by the neural encoder.
            if (("GIVE_GAP".equals(proposal.operation) || "GIVE_MORE".equals(proposal.operation))
                    && proposal.encoded.indexOf('R') >= 0) {
                if (type == 'P' && ids[2] > 0 && seq.words[i].equals(seq.words[ids[2]])) continue;
                if ((type == 'I' || type == 'B') && ids[0] > 0
                        && seq.words[i].equals(seq.words[ids[0]])) continue;
            }
            // Two transfer operands may be mentioned more than once.
            // Do not alias different names, substrings or number suffixes.
            if (type == 'P' && "TP_PAIR".equals(proposal.operation)
                    && ids[2] != 0 && ids[3] != 0 && (seq.words[i].equals(seq.words[ids[2]])
                    || seq.words[i].equals(seq.words[ids[3]]))) continue;
            // The generic word "potion" in a particle setting is not a
            // second potion effect. A named potion item remains a real slot.
            if (type == 'I' && "药水".equals(seq.words[i])
                    && (proposal.operation.startsWith("EFFECT") || proposal.operation.equals("CLEAR_EFFECTS")
                    || proposal.operation.equals("CURE"))
                    && (seq.input.startsWith("粒子",i) || seq.input.startsWith("效果",i))) continue;
            if (type == 'P' || type == 'N' || type == 'K' || type == 'M'
                    || type == 'B' || type == 'S' || type == 'H' || type == 'I') spare |= 1L << i;
            if ("~^+-.()“”「」『』".indexOf(type) >= 0) return -1;
        }
        return units(proposal) ? spare : -1;
    }

    // An identifier-looking multiplier can also be a perfectly valid player
    // name. Only an adjacent object suffix has no recipient boundary: let
    // the quantity lexer decide, never infer the player from that suffix.
    private static final java.util.regex.Pattern TIMES = java.util.regex.Pattern.compile("[xX][0-9]+");

    static boolean postfix(SlotSequence seq, int owner) {
        return owner > 1 && seq.input.charAt(owner-1) == 'P' && seq.entries[owner-1] != null
                && TIMES.matcher(seq.words[owner]).matches();
    }

    private static boolean units(LearnedCommand proposal) {
        int[] ids = proposal.reading.index;
        String act = proposal.operation;
        String s = proposal.tokens.input;
        if (postfix(proposal.tokens, ids[2])) return false;
        if (act.contains("DOZEN")) {
            if (s.contains("组") || s.contains("叠")) return false;
            boolean half = act.equals("HALF_DOZEN");
            if (half != (ids[1] == 0)) return false;
            if (half && !s.contains("半打")) return false;
            if (!half && !s.startsWith("打",ids[1])) return false;
            if (!half && (s.indexOf("半") >= 0) != act.equals("DOZEN_HALF")) return false;
            if (act.equals("DOZEN_HALF") && !s.startsWith("打半",ids[1])
                    && !s.startsWith("打加半打",ids[1]) && !s.startsWith("打又半打",ids[1])) return false;
            return act.equals("DOZEN_PLUS") ? ids[3] > ids[1] : ids[3] == 0;
        }
        if (act.equals("EGG")) return !s.contains("半") && !s.contains("组")
                && (s.contains("刷怪蛋") || s.contains("生成蛋") || s.contains("孵化蛋"));
        if (act.equals("GIVE_GAP") || act.equals("GIVE_MORE"))
            return !s.contains("半") && !s.contains("组");
        if (act.equals("GIVE") || act.startsWith("PACK") || act.equals("HALF_PACK")) {
            boolean stacked = !act.equals("GIVE");
            if (stacked != s.contains("组")) return false;
            if (act.endsWith("HALF") || act.equals("HALF_PACK")) return s.contains("半");
            if (s.contains("半")) return false;
        }
        if (act.startsWith("EFFECT") || act.startsWith("RAIN")
                || act.startsWith("THUNDER") || act.equals("CLEAR") || act.startsWith("CLEAR_")) {
            if (act.startsWith("EFFECT")) {
                if (act.contains("_AMP") != s.contains("放大器")) return false;
                if (act.contains("_AMP") && (ids[3] == 0 || s.contains("级")
                        || ids[1] > 0 && !s.startsWith("秒",ids[1]) && !s.startsWith("分",ids[1]))) return false;
            }
            if (act.startsWith("EFFECT") && act.endsWith("_SPAN")) {
                return proposal.durationField != null && proposal.durationField.remainder != ids[3]
                        && !s.contains("小时") && !s.contains("刻")
                        && s.indexOf("分") == s.lastIndexOf("分") && s.indexOf("秒") == s.lastIndexOf("秒");
            }
            // The quantity pointer authors one duration. Fractions, hours and
            // unrepresented scales need the specialist duration decoder.
            if (s.contains("半") || s.contains("小时") || s.contains("钟头") || s.contains("刻")) return false;
            boolean minutes = act.endsWith("_MIN") || act.endsWith("_SPAN");
            if (minutes != s.contains("分")) return false;
            if (minutes && (ids[1] == 0 || !s.startsWith("分", ids[1]))) return false;
            if (act.endsWith("_SPAN") && (ids[3] == 0 || !s.startsWith("秒", ids[3]))) return false;
            if (s.contains("秒") && ids[1] == 0) return false;
            // A weather episode is not a duration of one second. A
            // duration pointer is usable only at an actual duration unit.
            if (!act.startsWith("EFFECT") && ids[1] > 0
                    && !s.startsWith(minutes ? "分" : "秒",ids[1])) return false;
            if (ids[1] > 0 && s.startsWith("级",ids[1])) return false;
            if (ids[3] > 0 && act.startsWith("EFFECT") && (s.startsWith("秒",ids[3])
                    || s.startsWith("分",ids[3]))) return false;
        }
        if (act.equals("TIME_SET") || act.equals("TIME_ADD")) {
            if (!s.contains("刻") || s.contains("小时") || s.contains("游戏日")) return false;
        }
        return true;
    }

    static String group(String op) {
        if (op.contains("DOZEN")) return "DOZEN";
        if (op.startsWith("PACK") || op.equals("HALF_PACK")) return "GIVE";
        if (op.startsWith("EFFECT_")) return "EFFECT";
        if (op.startsWith("RAIN_")) return "RAIN";
        if (op.startsWith("THUNDER_")) return "THUNDER";
        if (op.startsWith("CLEAR_") && !op.equals("CLEAR_EFFECTS")) return "CLEAR";
        return op;
    }

    static boolean validates(String request, LocalPlan p, IntentModel model) {
        return validates(request, p, model, false);
    }

    static boolean validates(String request, LocalPlan p, IntentModel model, boolean correction) {
        return validates(request,p,model,correction,false);
    }

    static boolean validates(String request, LocalPlan p, IntentModel model, boolean correction, boolean stock) {
        return validates(request,p,model,correction,stock,false);
    }

    static boolean dozen(String request, LocalPlan p, IntentModel model) {
        return validates(request,p,model,false,false,true);
    }

    static boolean additional(String request, LocalPlan p, IntentModel model) {
        return validates(request,p,model,false,true,false,true);
    }

    private static boolean validates(String request, LocalPlan p, IntentModel model, boolean correction, boolean stock, boolean dozen) {
        return validates(request,p,model,correction,stock,dozen,false);
    }

    private static boolean validates(String request, LocalPlan p, IntentModel model, boolean correction, boolean stock, boolean dozen, boolean observation) {
        if (p == null || p.kind == LocalPlan.Kind.NOTICE || p.kind == LocalPlan.Kind.LIGHTNING) return false;
        // Local multi-strike plans retain their stricter area and terrain
        // validator. Never discard qualifiers on a batch by checking only
        // the first sub-command in isolation.
        if (RequestQualifiers.unsupported(request.replace(" ", ""),observation)
                || RequestIntegrity.reportsAction(request) || RequestIntegrity.blocked(request, correction, dozen)
                || !RequestIntegrity.preservesDirection(request,p)
                || !(stock || dozen ? OrderProof.measured(request,p,model,stock) : OrderProof.accepts(request,p,model)))
            return false;
        if (p.kind == LocalPlan.Kind.SINGLE && p.value.startsWith("give ")
                && (ExpansionModel.unsafeFallback(request) || p.value.contains(" minecraft:bucket "))) return false;
        if (p.kind == LocalPlan.Kind.SUMMON)
            return CommandEvidence.valid(request, "summon minecraft:" + p.value + " ~ ~ ~");
        if (p.kind == LocalPlan.Kind.ARMOR) return ArmorPhrase.permits(request) && CommandEvidence.valid(request, "armor " + p.value);
        return CommandEvidence.valid(request,p.value,stock) && ArgumentScope.fits(request,p.value);
    }
}

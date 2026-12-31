package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * The learned vocabulary is not a complete list of names on the server.
 * A mod item can even contain the name of a vanilla EFFECT. The additional
 * dictionary can only decline a plan; it never supplies an ID, a command,
 * a regex or a score. No Forge dependency in the offline reader.
 */
final class RegisteredTerms {
    static final int ITEM = 1, ENTITY = 2, EFFECT = 4, ENCHANT = 8, BLOCK = 16;
    private static final int MAX = 30;
    private static final java.util.regex.Pattern RESOURCE = java.util.regex.Pattern.compile(
            "(?<![a-zA-Z0-9_.-])([a-zA-Z0-9_.-]+)\\h*:\\h*([a-zA-Z0-9_.-][a-zA-Z0-9_/.-]*)");

    // AgentRunner already routes server identifiers. Keep this invariant
    // in the local decoder too, including UIs that insert spaces around
    // the colon. A namespace must never become a recipient, nor a modded
    // object become the identically named built-in object.
    static boolean localReferences(String request, SlotLexicon vocabulary) {
        if (request.indexOf(':') < 0 && request.indexOf('：') < 0) return true;
        String text = Normalizer.normalize(request,Normalizer.Form.NFKC);
        java.util.regex.Matcher ref = RESOURCE.matcher(text);
        while (ref.find()) {
            String namespace = ref.group(1), path = ref.group(2);
            // Clock values and axis labels are not resource locations.
            if (path.matches("[+-]?[0-9.]+") && namespace.matches("[0-9]+|[xXyYzZ]")) continue;
            // A colon after a named recipient can introduce a number and
            // classifier rather than a path. Require a recipient slot on
            // the left and a Chinese continuation immediately on the right.
            if (path.matches("[0-9]+") && ref.end() < text.length() && Character.isIdeographic(text.charAt(ref.end()))
                    && text.substring(0,ref.start()).trim().endsWith("给")) continue;
            if ("ID".equals(namespace) && vocabulary.byId(path) == null) continue;
            if (!"minecraft".equals(namespace) || vocabulary.byId(path) == null) return false;
        }
        return true;
    }
    private static volatile RegisteredTerms active = new RegisteredTerms(Collections.emptyMap());

    private final Map<String,Integer> labels;
    // Bit n: a label starting with this character has length n.
    private final Map<Character,Integer> lengths = new HashMap<>();

    private RegisteredTerms(Map<String,Integer> names) {
        Map<String,Integer> next = new HashMap<>();
        for (Map.Entry<String,Integer> row : names.entrySet()) {
            String raw = row.getKey();
            if (raw == null || raw.length() > 2 * MAX) continue;
            String word = compact(raw);
            if (word.length() < 2 || word.length() > MAX || !allHan(word)) continue;
            next.merge(word, row.getValue(), (a,b) -> a | b);
            lengths.merge(word.charAt(0), 1 << word.length(), (a,b) -> a | b);
        }
        labels = Collections.unmodifiableMap(next);
    }

    private static boolean allHan(String word) {
        for (int i = 0; i < word.length(); i++)
            if (!Character.isIdeographic(word.charAt(i))) return false;
        return true;
    }

    private static String compact(String word) {
        return Normalizer.normalize(word, Normalizer.Form.NFKC).replace(" ", "");
    }

    static void publish(Map<String,Integer> names) {
        active = new RegisteredTerms(names);
    }

    static Map<String,Integer> snapshot() {
        return active.labels;
    }

    static boolean allows(String raw, LocalPlan plan, SlotLexicon vanilla) {
        RegisteredTerms table = active;
        if (plan == null || table.labels.isEmpty()) return true;
        int kind = objectType(plan);
        if (kind == 0) return true;
        String text = compact(raw);
        if (!table.clear(text, kind, vanilla)) return false;
        // Spoken genitives are optional inside an object name. Only the
        // conflict check sees this spelling; never edit the request.
        return text.indexOf('的') < 0 || table.clear(text.replace("的", ""), kind, vanilla);
    }

    private static int objectType(LocalPlan plan) {
        if (plan.kind == LocalPlan.Kind.SUMMON || plan.kind == LocalPlan.Kind.LIGHTNING) return ENTITY;
        if (plan.kind == LocalPlan.Kind.ARMOR) return ITEM;
        if (plan.kind != LocalPlan.Kind.SINGLE) return 0;
        String cmd = plan.value;
        if (cmd.startsWith("give ") || cmd.startsWith("clear ")) return ITEM;
        if (cmd.startsWith("setblock ") || cmd.startsWith("fill ")) return BLOCK;
        if (cmd.startsWith("summon ") || cmd.startsWith("kill ")) return ENTITY;
        if (cmd.startsWith("effect ")) return EFFECT;
        if (cmd.startsWith("enchant ")) return ENCHANT | ITEM;
        return 0;
    }

    private boolean clear(String text, int kind, SlotLexicon vanilla) {
        for (int i = 0; i < text.length(); i++) {
            Integer sizes = lengths.get(text.charAt(i));
            if (sizes == null) continue;
            for (int bits = sizes; bits != 0; bits &= bits - 1) {
                int end = i + Integer.numberOfTrailingZeros(bits);
                if (end > text.length()) break;
                Integer types = labels.get(text.substring(i, end));
                if (types == null) continue;
                if (overlap(text, i, end, (kind & types) != 0, vanilla)) return false;
            }
        }
        return true;
    }

    private static int longest(String text, int at, SlotLexicon vanilla) {
        int end = vanilla.longest(text, at);
        int spoken = RoleVocabulary.end(text, at, end);
        if (spoken == end) return end;
        String id = RoleVocabulary.id(text.substring(at, spoken));
        return id != null && vanilla.byId(id) != null ? spoken : end;
    }

    // Only an actual competing span is relevant. A mod can register
    // "backpack", but "put an apple in my backpack" still asks for an
    // apple. Prefer the longest indivisible word in either direction.
    private static boolean overlap(String text, int from, int end, boolean sameType, SlotLexicon vanilla) {
        for (int start = 0; start < from; start++)
            if (longest(text, start, vanilla) >= end) return false;
        int last = longest(text, from, vanilla);
        if (last > end) return false;
        // A placeable block is not necessarily an obtainable item. On
        // equal-length homonyms, require matching registry types.
        if (last == end) return sameType;
        if (last > from) return true;
        for (int start = from + 1; start < end; start++) {
            last = longest(text, start, vanilla);
            if (last > start && last <= end) return true;
        }
        return false;
    }
}

package com.inza.twoh.command.agent.local;

import java.util.Locale;

/**
 * Binds a neural action and four predicted input offsets to the server ABI.
 * The command emitter never interprets a natural-language phrase. It can
 * only copy typed slots selected by the network, check game constraints, and serialize a
 * supported operation. Unbound or incompatible fields produce no command.
 */
final class LearnedCommand {
    final SemanticModel.Reading reading;
    final String operation;
    final SlotSequence tokens;
    final String encoded;
    private final SlotLexicon registry;
    final DurationBinding durationField;

    private LearnedCommand(SlotSequence tokens, SemanticModel.Reading reading, SlotLexicon registry) {
        this(tokens, reading, registry, tokens.input);
    }

    private LearnedCommand(SlotSequence tokens, SemanticModel.Reading reading, SlotLexicon registry, String encoded) {
        this.encoded = encoded;
        this.registry = registry;
        this.tokens = tokens;
        this.reading = reading;
        operation = reading.intent.action;
        durationField = operation.startsWith("EFFECT") && operation.endsWith("_SPAN")
                ? DurationBinding.read(tokens,reading.index[1]) : null;
    }

    static LearnedCommand predict(String text, SlotLexicon registry, SemanticModel.RoleReader parser) {
        if (parser == null) return null;
        SlotSequence sequence = RecipientEvidence.read(text, registry);
        if (sequence == null) return null;
        String encoded = parser.input(sequence);
        SemanticModel.Reading reading = parser.analyze(encoded);
        return reading == null ? null : new LearnedCommand(sequence, reading, registry, encoded);
    }

    // For a dual-role registry entry, ask the joint parser whether the
    // object and amount would be the same with one namespace hidden.
    // The original dictionary record is retained, never the test encoding.
    LearnedCommand constrained(SemanticModel.RoleReader reader, int at, char type) {
        if (at < 1 || at > encoded.length() || encoded.charAt(at-1) != 'B') return null;
        char[] alternative = encoded.toCharArray();
        alternative[at-1] = type;
        SemanticModel.Reading other = reader.analyze(new String(alternative));
        return other == null || !java.util.Arrays.equals(other.index,reading.index) ? null
                : new LearnedCommand(tokens,other,registry,encoded);
    }

    // Only a frame grounded on this same typed utterance. The caller must
    // confirm the operation and all four offsets with an independent reader.
    LearnedCommand decoded(SemanticModel.RoleReader parser, ReviewEncoder.Scores scores) {
        SemanticModel.Reading r = parser.decode(scores);
        if (r == null || scores.pointers[0].length != encoded.length()+1) return null;
        return new LearnedCommand(tokens,r,registry,encoded);
    }

    private int number(int i, int fallback) {
        return i == 0 ? fallback : tokens.numbers[i];
    }

    private String addressee(int i) {
        if (i == 0) return "@s";
        if (tokens.input.charAt(i-1) != 'P' || tokens.words[i].length() < 2) return null;
        return tokens.words[i];
    }

    static long dozens(int whole, int remainder) {
        return whole < 0 || remainder < 0 || remainder >= 12 ? -1 : 12L * whole + remainder;
    }

    private LocalPlan grant(SlotLexicon.Entry entry, String player, int amount, int remainder) {
        if ("EGG".equals(operation)) {
            if (entry == null || entry.mob == null) return null;
            String id = entry.mob + "_spawn_egg";
            entry = registry.byId(id);
            if (entry == null || !id.equals(entry.item)) return null;
        }
        if (entry == null || entry.item == null || entry.stack < 1 || amount < 1) return null;
        int stack = entry.stack;
        long units;
        switch (operation) {
            case "EGG": case "GIVE": units = amount; break;
            case "HALF_DOZEN": units = dozens(0,6); break;
            case "DOZEN": units = dozens(amount,0); break;
            case "DOZEN_HALF": units = dozens(amount,6); break;
            case "DOZEN_PLUS":
                if (remainder <= 0 || remainder >= 12) return null;
                units = dozens(amount,remainder);
                break;
            case "GIVE_GAP": case "GIVE_MORE":
                if (remainder < 0) return null;
                units = operation.equals("GIVE_GAP") ? (long) amount - remainder : amount;
                break;
            case "PACK": units = (long) stack * amount; break;
            case "HALF_PACK":
            case "PACK_HALF":
                if (stack % 2 != 0) return null;
                units = (long) stack * ("HALF_PACK".equals(operation) ? 0 : amount) + stack / 2;
                break;
            case "PACK_PLUS":
                if (remainder <= 0) return null;
                units = (long) stack * amount + remainder;
                break;
            default: return null;
        }
        if (units < 1 || units > 16L * stack) return null;
        return LocalPlan.single("give " + player + " minecraft:" + entry.item + " " + units);
    }

    private LocalPlan spawn(SlotLexicon.Entry entry, int count) {
        if (entry == null || entry.mob == null || count < 1 || count > 128) return null;
        String id = entry.mob;
        if ("lightning_bolt".equals(id) || "player".equals(id)
                || count > 1 && ("wither".equals(id) || "ender_dragon".equals(id))) return null;
        return count == 1 ? LocalPlan.single("summon minecraft:" + id + " ~ ~ ~")
                : LocalPlan.summon(id, count);
    }

    private LocalPlan experience(String player, int value) {
        if (value < 0 || value > 10000) return null;
        boolean set = operation.startsWith("XP_SET_");
        boolean points = operation.endsWith("_POINTS");
        if (!set && value == 0) return null;
        if (operation.startsWith("XP_SUB_")) value = -value;
        return LocalPlan.single("experience " + (set ? "set " : "add ") + player + " "
                + value + (points ? " points" : " levels"));
    }

    // The action reader and the marker reader may disagree between a
    // plain and an additional grant. They must already supply the same
    // operand, verb and object. Never synthesize a count from the history.
    LocalPlan additional() {
        int[] fields = reading.index;
        if (!(operation.equals("GIVE") || operation.equals("GIVE_MORE"))
                || fields[2] != 0 || fields[0] == 0 || fields[3] <= 0 || fields[1] <= fields[3]
                || tokens.numbers[fields[3]] < 0 || tokens.numbers[fields[1]] <= 0) return null;
        return grant(tokens.entries[fields[0]],"@s",tokens.numbers[fields[1]],tokens.numbers[fields[3]]);
    }

    // The separate scope reader can select an arity, never supply an ID.
    // Both paths share the same lexical lookup and command compiler.
    LocalPlan clearFrame(int owner, int effect) {
        String recipient=addressee(owner);
        if (recipient==null) return null;
        return clearAction(recipient,effect==0,tokens.entries[effect]);
    }

    private static LocalPlan clearAction(String recipient,boolean all,SlotLexicon.Entry which) {
        if (all) return which==null ? LocalPlan.single("effect clear "+recipient) : null;
        if (which==null || which.effect==null) return null;
        return LocalPlan.single("effect clear "+recipient+" minecraft:"+which.effect);
    }

    LocalPlan compile() {
        int[] ptr = reading.index;
        int object = ptr[0], count = ptr[1], owner = ptr[2], second = ptr[3];
        SlotLexicon.Entry entry = tokens.entries[object];
        String player = addressee(owner);
        if (player == null || object != 0 && entry == null || count != 0 && tokens.numbers[count] < 0) return null;
        // Never discard an extra argument predicted for a fixed-arity command.
        // A material spelling ("diamond set") cannot become one chestplate.
        if (object != 0 && tokens.input.charAt(object-1) == 'K' && !"ARMOR".equals(operation)) return null;
        int n = number(count, 1);
        String key = operation.toLowerCase(Locale.ROOT);
        switch (operation) {
            case "ARMOR":
                if (entry == null || entry.item == null || !entry.item.endsWith("_chestplate")
                        || count != 0 || second != 0 || tokens.input.charAt(object - 1) != 'K') return null;
                String material = entry.item.substring(0, entry.item.length() - "_chestplate".length());
                return owner == 0 ? LocalPlan.armor(material) : LocalPlan.armor(material, player);
            case "STORM":
                int radius = number(second, -1);
                if (owner != 0 || object != 0 || second == count || count == 0
                        || radius < 1 || radius > LightningPattern.MAX_RADIUS
                        || n < 1 || n > LightningPattern.MAX_COUNT) return null;
                return LocalPlan.storm(radius, n);
            case "SUMMON":
                return owner == 0 && second == 0 ? spawn(entry, n) : null;
            case "GIVE_GAP": case "GIVE_MORE":
                // Both total and current stock are explicit user literals.
                // Never assume an absent operand or read a player's inventory.
                if (count == 0 || second == 0 || second == count) return null;
                if ("GIVE_GAP".equals(operation) && StockReference.deficitAt(tokens.input, count)) return null;
                return grant(entry, player, n, number(second, -1));
            case "DOZEN": case "HALF_DOZEN": case "DOZEN_HALF": case "DOZEN_PLUS":
                if ("HALF_DOZEN".equals(operation) != (count == 0)
                        || "DOZEN_PLUS".equals(operation) != (second != 0)) return null;
                return grant(entry, player, n, number(second, -1));
            case "EGG":
            case "GIVE": case "PACK": case "PACK_PLUS": case "HALF_PACK": case "PACK_HALF":
                if (second != 0 && !"PACK_PLUS".equals(operation)) return null;
                return grant(entry, player, n, number(second, -1));
            case "XP_SET_POINTS": case "XP_SET_LEVELS": case "XP_ADD_POINTS":
            case "XP_ADD_LEVELS": case "XP_SUB_LEVELS": case "XP_SUB_POINTS":
                return object == 0 && second == 0 ? experience(player, number(count, -1)) : null;
            case "CLEAR_EFFECTS":
                if (object != 0 || count != 0 || second != 0) return null;
                return clearAction(player,true,null);
            case "CURE":
                if (entry == null || entry.effect == null || count != 0 || second != 0) return null;
                return clearAction(player,false,entry);
            case "EFFECT": case "EFFECT_MIN": case "EFFECT_HIDE": case "EFFECT_HIDE_MIN":
            case "EFFECT_SHOW": case "EFFECT_SHOW_MIN":
            case "EFFECT_SPAN": case "EFFECT_HIDE_SPAN": case "EFFECT_SHOW_SPAN":
            case "EFFECT_AMP_SPAN": case "EFFECT_HIDE_AMP_SPAN": case "EFFECT_SHOW_AMP_SPAN":
            case "EFFECT_AMP": case "EFFECT_AMP_MIN": case "EFFECT_HIDE_AMP":
            case "EFFECT_HIDE_AMP_MIN": case "EFFECT_SHOW_AMP": case "EFFECT_SHOW_AMP_MIN":
                if (entry == null || entry.effect == null) return null;
                long duration = (long) number(count, 30) * (operation.endsWith("_MIN") ? 60 : 1);
                if (operation.endsWith("_SPAN")) {
                    if (durationField == null || second == durationField.remainder) return null;
                    duration = durationField.seconds;
                }
                // Player-facing levels start at 1. An explicit Minecraft
                // amplifier starts at 0 and must not be decremented again.
                boolean direct = operation.contains("_AMP");
                if (direct && second == 0) return null;
                int amplifier = direct ? number(second, -1) : number(second, 1) - 1;
                if (duration < 1 || duration > 1000000 || amplifier < 0 || amplifier > 255
                        || count != 0 && count == second) return null;
                return LocalPlan.single("effect give " + player + " minecraft:" + entry.effect + " "
                        + duration + " " + amplifier + (operation.contains("_HIDE") ? " true" : ""));
            case "CREATIVE": case "SPECTATOR": case "SURVIVAL": case "ADVENTURE":
                if (object != 0 || count != 0 || second != 0) return null;
                return LocalPlan.single("gamemode " + key + " " + player);
            case "TP_PAIR": case "TP_HERE": case "TP_TO":
                if (("TP_TO".equals(operation) != (owner == 0))
                        || ("TP_HERE".equals(operation) != (second == 0))) return null;
                String other = addressee(second);
                if (other == null || other.equalsIgnoreCase(player) || count != 0 || object != 0) return null;
                return LocalPlan.single("tp " + player + " " + other);
            case "CLEAR_SPAN": case "RAIN_SPAN": case "THUNDER_SPAN":
                if (object != 0 || owner != 0) return null;
                int seconds = number(second, -1);
                if (seconds < 0 || seconds >= 60 || n <= 0 || count == 0 || count == second || n > (1000000 - seconds) / 60)
                    return null;
                return LocalPlan.single("weather " + key.replace("_span", "") + " " + (n * 60 + seconds));
            case "CLEAR": case "RAIN": case "THUNDER":
            case "CLEAR_MIN": case "RAIN_MIN": case "THUNDER_MIN":
                if (object != 0 || owner != 0 || second != 0 || count == 0 && key.endsWith("_min")) return null;
                int scale = key.endsWith("_min") ? 60 : 1;
                if (count != 0 && (n < 1 || n > 1000000 / scale)) return null;
                return LocalPlan.single("weather " + key.replace("_min", "") + (count == 0 ? "" : " " + (n * scale)));
            case "SPAWNPOINT":
                if (object != 0 || count != 0 || second != 0) return null;
                return LocalPlan.single("spawnpoint " + player);
            case "TIME_SET": case "TIME_ADD":
                if (object != 0 || count == 0 || owner != 0 || second != 0 || n > 1000000) return null;
                return LocalPlan.single(("TIME_ADD".equals(operation) ? "time add " : "time set ") + n);
            default:
                if ((object | count | owner | second) != 0) return null;
                return withoutArguments(key);
        }
    }

    private LocalPlan withoutArguments(String key) {
        switch (operation) {
            case "SUN_ON": case "SUN_OFF":
                return LocalPlan.single("gamerule doDaylightCycle " + operation.endsWith("_ON"));
            case "SKY_ON": case "SKY_OFF":
                return LocalPlan.single("gamerule doWeatherCycle " + operation.endsWith("_ON"));
            case "KEEP_ON": case "KEEP_OFF":
                return LocalPlan.single("gamerule keepInventory " + operation.endsWith("_ON"));
            case "EASY": case "NORMAL": case "HARD": case "PEACEFUL":
                return LocalPlan.single("difficulty " + key);
            case "DAY": case "NOON": case "NIGHT": case "MIDNIGHT":
                return LocalPlan.single("time set " + key);
            case "DAWN": return LocalPlan.single("time set 0");
            case "DUSK": return LocalPlan.single("time set 12000");
            default: return null;
        }
    }
}

package com.inza.twoh.command.agent.local;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Server-local word boundaries for an account immediately followed by a
 * decimal amount. No player list is persisted or handed to the model.
 * The roster cannot supply a verb, unit, object, amount or recipient.
 */
final class OnlineRecipients {
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9_]+");
    private static volatile Set<String> active = Collections.emptySet();

    private OnlineRecipients() {}

    static synchronized void clear() { active = Collections.emptySet(); }

    static synchronized void connected(String name, boolean present) {
        if (name == null || !name.matches("[a-zA-Z0-9_]{1,16}")) return;
        Set<String> next = new HashSet<>(active);
        if (present) next.add(name); else next.remove(name);
        active = Collections.unmodifiableSet(next);
    }

    static LocalPlan resolve(String request, LocalPlan original) {
        Set<String> players = active;
        if (players.isEmpty() || request.indexOf(':') >= 0 || request.indexOf('@') >= 0
                || request.indexOf('/') >= 0 || request.indexOf('\\') >= 0) return original;
        Matcher find = WORD.matcher(request);
        if (!find.find()) return original;
        String token = find.group();
        int start = find.start();
        int length = token.length();
        if (length < 2 || length > 20 || find.end() == request.length()
                || !Character.isDigit(token.charAt(length-1)) || find.find()) return original;

        String name = null;
        boolean ambiguous = false;
        for (int i = length - 1; i > 0 && Character.isDigit(token.charAt(i)); i--) {
            if (i > 16) continue;
            String candidate = token.substring(0,i);
            if (!players.contains(candidate)) continue;
            if (name != null) ambiguous = true;
            name = candidate;
        }
        boolean exact = players.contains(token);
        if (name == null && !exact) return original;
        // An explicitly named player including the final digits is not
        // permission to give a different player a guessed amount.
        if (original != null) {
            String[] fields = bounded(original);
            if (fields == null) return original;
            String recipient = fields["give".equals(fields[0]) ? 1 : 2];
            if (!token.startsWith(recipient) || token.equals(recipient)) return original;
            if (ambiguous || exact || !recipient.equals(name)) return null;
            return original;
        }
        if (ambiguous || exact || name == null || name.length() < 2) return null;
        String digits = token.substring(name.length());
        if (digits.length() > 4 || digits.startsWith("0")) return null;
        int boundary = start + name.length();
        // Insert only one boundary. Re-evaluate the entire utterance,
        // including its negatives, questions and qualifications. Compare
        // both resulting arguments exactly; do not compose command text.
        String aligned = request.substring(0,boundary) + " " + request.substring(boundary);
        LocalPlan proposal = LocalInterpreter.literal(aligned);
        String[] fields = bounded(proposal);
        if (fields == null) return null;
        if ("give".equals(fields[0]))
            return name.equals(fields[1]) && digits.equals(fields[3]) ? proposal : null;
        return name.equals(fields[2]) && (digits.equals(fields[3]) || ("-" + digits).equals(fields[3]))
                ? proposal : null;
    }

    private static String[] bounded(LocalPlan plan) {
        if (plan == null || plan.kind != LocalPlan.Kind.SINGLE) return null;
        String[] args = plan.value.split(" ");
        return args.length == 4 && "give".equals(args[0]) && args[2].startsWith("minecraft:")
                || args.length == 5 && "experience".equals(args[0]) && "add".equals(args[1]) ? args : null;
    }
}

package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The offline dictionary grammar treats leading decimal digits as numbers.
 * For explicitly labelled player IDs preserve one opaque player token.
 * A 1 in 1A is not an article and A is never an alias for 1A.
 */
final class RecipientEvidence {
    private static final Pattern LEADING = Pattern.compile(
            "(?<![A-Za-z0-9_:])[0-9]++[a-zA-Z_][a-zA-Z_0-9]*+");

    private static final Pattern NUMBER_ID = Pattern.compile(
            "玩家 *([0-9]{3,16}+)(?![a-zA-Z_0-9]|个|只|套|本|张|件|支|分钟|秒|级|组|块|瓶|把|点|颗|次|号)");
    private static final Pattern INDEXED = Pattern.compile(
            "(?:玩家|名字?|账号|昵称) *[a-zA-Z0-9_]++ *(?:第?[零一二三四五六七八九十]+号|[.\\-][a-zA-Z0-9_]+)");

    private static final Pattern TOUCHING_UNIT = Pattern.compile(
            "(?:[枚瓶颗组片张袋块斤个把件只根盏顶双副份扇套辆桶碗串条匹盒捆对]|本(?!人)|支(?!援)|箱(?!子))");

    // 'ID7' followed immediately by a counter can mean ID receiving
    // seven items. Never guess a recipient or silently default to one.
    static boolean fused(String text, String command) {
        String name = command.split(" ")[1];
        if (!Character.isDigit(name.charAt(name.length() - 1))) return false;
        for (int i = text.indexOf(name); i >= 0; i = text.indexOf(name, i+1)) {
            int end = i + name.length();
            if (TOUCHING_UNIT.matcher(text).region(end,text.length()).lookingAt()) return true;
        }
        return false;
    }

    private RecipientEvidence() {}

    // Final check also applies to a plan returned by an earlier specialist.
    // A real player operand has to be a complete identifier in the request.
    static boolean preserves(String raw, LocalPlan plan) {
        if (plan.kind != LocalPlan.Kind.ARMOR && plan.kind != LocalPlan.Kind.SINGLE) return true;
        String command = plan.kind == LocalPlan.Kind.ARMOR ? plan.armorCommands().get(0) : plan.value;
        String[] words = command.split(" ");
        if (words.length < 2) return true;
        int at;
        switch (words[0]) {
            case "kill":
                if (words[1].startsWith("@")) return true;
                at = 1;
                break;
            case "tp":
                if (words.length == 3 && !whole(raw,words[2])) return false;
                at = 1;
                break;
            case "give": case "enchant": case "spawnpoint": at = 1; break;
            case "gamemode": case "experience": case "effect": at = 2; break;
            default: return true;
        }
        return at < words.length && !INDEXED.matcher(raw).find() && whole(raw,words[at]);
    }

    private static boolean whole(String raw, String name) {
        if ("@s".equals(name)) return true;
        if (!ArgumentScope.named(raw,name)) return false;
        for (int i=0; i<name.length(); i++) if (!Character.isDigit(name.charAt(i))) return true;
        Matcher numeric = NUMBER_ID.matcher(raw);
        while (numeric.find()) if (name.equals(numeric.group(1))) return true;
        return false;
    }

    static SlotSequence read(String request, SlotLexicon registry) {
        if (request == null || request.length() > 128) return null;
        String text = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        Matcher m = LEADING.matcher(text);
        Matcher numeric = NUMBER_ID.matcher(text);
        if (!m.find() && !numeric.find()) return SlotSequence.tokenize(request,registry);
        StringBuilder temp = new StringBuilder(text);
        m.reset(); numeric.reset();
        while (numeric.find()) temp.setCharAt(numeric.start(1),'_');
        while (m.find()) {
            if (m.end()-m.start() > 16) return null;
            // Unlabelled digit/letter sequences can be scalars or quantities
            // touching an identifier. Never propose their suffix as a name.
            if (!text.substring(0,m.start()).trim().endsWith("玩家")) return null;
            temp.setCharAt(m.start(),'_');
        }
        SlotSequence s = SlotSequence.tokenize(temp.toString(),registry);
        if (s == null) return null;
        int offset = 0;
        for (int i = 1; i <= s.input.length(); i++) {
            while (offset < text.length() && text.charAt(offset)==' ') offset++;
            int end = offset + s.words[i].length();
            if (end > text.length()) return null;
            if (s.input.charAt(i-1)=='P') s.words[i] = text.substring(offset,end);
            else if (!text.regionMatches(offset,s.words[i],0,end-offset)) return null;
            offset = end;
        }
        return offset == text.length() ? s : null;
    }
}

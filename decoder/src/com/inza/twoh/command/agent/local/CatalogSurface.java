package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolve a complete catalog name before the player lexer can consume
 * its alphabetic half. There is no action, amount, player or permission
 * here. Both the source and destination of a rewrite have to resolve in
 * the server-independent vocabulary; a composed ID alone is not evidence.
 */
final class CatalogSurface {
    private CatalogSurface() {}

    private static final Pattern PREFIX = Pattern.compile(
            "(?<![a-zA-Z0-9_:/.-])[a-zA-Z]+(?=\\p{IsHan})");
    private static final Pattern RECIPIENT = Pattern.compile(
            "(?:玩家|昵称|账号|名字|[Ii][Dd]|给|送|发)\\h*$");
    private static final Pattern DERIVED = Pattern.compile("(?:的\\h*)?(?:刷怪蛋|生成蛋)");

    private static String mixed(String text, SlotLexicon lexicon) {
        Matcher m = PREFIX.matcher(text);
        String lower = null;
        while (m.find()) {
            if (lower == null) lower = text.toLowerCase(Locale.ROOT);
            if (lower.length() != text.length()) break;
            int start = m.start(), end = lexicon.longest(lower,start);
            if (end <= m.end() || RECIPIENT.matcher(text).region(0,start).find()) continue;
            SlotLexicon.Entry word = lexicon.byId(lower.substring(start,end));
            if (word == null || word.item == null) continue;
            return text.substring(0,start) + "minecraft:" + word.item + text.substring(end);
        }
        return text;
    }

    // A creature's alternative spelling can also occur in its associated
    // inventory name. Never create an egg for an unregistered creature.
    private static String inventory(String text, SlotLexicon lexicon) {
        Matcher m = DERIVED.matcher(text);
        if (!m.find()) return text;
        int start = m.start(), end = m.end();
        if (m.find()) return text;
        while (start > 0 && text.charAt(start-1) == ' ') start--;
        for (int a = Math.max(0,start-16); a < start; a++) {
            if (!Character.isIdeographic(text.charAt(a))) continue;
            String part = text.substring(a,start);
            String alias = RoleVocabulary.id(part);
            SlotLexicon.Entry object = lexicon.byId(alias == null ? part : alias);
            if (object == null || object.mob == null) continue;
            String name = object.mob + "_spawn_egg";
            SlotLexicon.Entry product = lexicon.byId(name);
            if (product == null || !name.equals(product.item)) return null;
            SlotLexicon.Entry compound = lexicon.byId(text.substring(a,end));
            if (compound != null && name.equals(compound.item)) return text;
            String prefix = text.substring(0,a);
            if (a > 0 && text.charAt(a-1) < 128 && Character.isLetterOrDigit(text.charAt(a-1))) prefix += " ";
            return prefix + "minecraft:" + name + text.substring(end);
        }
        return text;
    }

    // Derive inventory names from existing translated entity entries,
    // without extending or changing the trained tokenizer dictionary.
    // The result must be an unambiguous registered object; no partial
    // match, entity ID or dynamically supplied command is returned.
    private static String product(String text, SlotLexicon lexicon) {
        if (text.indexOf('头') < 0) return text;
        int left = -1, right = -1;
        String item = null;
        for (int i=0;i<text.length();) {
            if (!Character.isIdeographic(text.charAt(i))) { i++; continue; }
            int end = RoleVocabulary.end(text,i,lexicon.longest(text,i));
            if (end <= i) { i++; continue; }
            if (end < text.length() && text.charAt(end) == '头' && end-i >= 2) {
                String word = text.substring(i,end);
                SlotLexicon.Entry subject = lexicon.byId(word);
                if (subject != null && subject.mob != null && word.codePoints().allMatch(Character::isIdeographic)) {
                    String head = subject.mob + "_head", skull = subject.mob + "_skull";
                    SlotLexicon.Entry a = lexicon.byId(head), b = lexicon.byId(skull);
                    boolean hasHead = a != null && head.equals(a.item);
                    boolean hasSkull = b != null && skull.equals(b.item);
                    if (hasHead != hasSkull) {
                        if (item != null) return null;
                        item=hasHead ? head : skull;
                        left=i; right=end+1;
                        if (right < text.length() && "颅骨".indexOf(text.charAt(right)) >= 0) right++;
                        end=right;
                    }
                }
            }
            i=end;
        }
        return item == null ? text : text.substring(0,left) + " minecraft:" + item + " " + text.substring(right);
    }

    // Two units for the same registered stack size. Normalize the
    // measure only, not a verb such as "叠加" or a word inside an ID.
    // The existing stack compiler still handles 1/16/64, half-stacks,
    // remainders and the delivery cap. Never assume a stack is 64.
    private static String units(String text, SlotLexicon lexicon) {
        int at = text.indexOf('叠');
        if (at < 0 || text.indexOf('叠',at+1) >= 0) return text;
        SlotSequence s = SlotSequence.tokenize(text,lexicon);
        if (s == null) return text;
        int slot = s.input.indexOf('叠');
        if (slot < 1 || s.numbers[slot] < 0 && s.input.charAt(slot-1) != '半') return text;
        if (s.input.startsWith("叠加",slot)
                && (slot+2 >= s.input.length() || s.numbers[slot+3] < 0)) return text;
        for (SlotLexicon.Entry e : s.entries)
            if (e != null && e.item != null && e.stack > 0)
                return text.substring(0,at) + "组" + text.substring(at+1);
        return text;
    }

    static String encode(String raw, SlotLexicon lexicon) {
        String text = Normalizer.normalize(raw,Normalizer.Form.NFKC);
        String canonical = product(units(mixed(text,lexicon),lexicon),lexicon);
        String revised = canonical == null ? null : inventory(canonical,lexicon);
        return revised == null || revised.length() > 128 ? null : revised.equals(text) ? raw : revised;
    }
}

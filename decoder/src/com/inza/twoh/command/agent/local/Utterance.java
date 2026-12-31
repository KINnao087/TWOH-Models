package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EN: Delexicalize values, not verbs. Keep typed arguments out of the classifier vocabulary.
 * 中文：把参数抽成槽位，保留动作文字。玩家名、数量和坐标不需要在训练时出现过。
 */
final class Utterance {
    private static final String COMPONENT = "(?:[~^](?:-?[0-9]{1,8}(?:\\.[0-9]{1,5})?)?|-?[0-9]{1,8}(?:\\.[0-9]{1,5})?|负?[零〇一二两三四五六七八九十百千万]{1,9})";
    private static final Pattern XYZ = Pattern.compile("(" + COMPONENT + ")[ ,]+(" + COMPONENT
            + ")[ ,]+(" + COMPONENT + ")(?![a-zA-Z0-9_.~^])");
    private static final Pattern ASCII = Pattern.compile("(?:minecraft:)?[0-9]*[a-zA-Z_][a-zA-Z_0-9]*");
    private static final Pattern SELF = Pattern.compile("@s(?![a-zA-Z_0-9])");
    private static final Pattern MULTIPLIER = Pattern.compile("[xX] *(?=[0-9])");
    private static final Pattern INTEGER = Pattern.compile("[0-9]+|[零〇一二两三四五六七八九十百千万]+");
    private static final Pattern PLAYER_DIRECTIVE = Pattern.compile("杀(?!手)|处决|干掉|消灭|弄死|解决掉|除掉|秒了|秒掉");
    private static final Pattern IGNORE = Pattern.compile("^(?:(?:世界[·・]?超越天堂|现实覆写|TWOH)[,:! ]*)+",
            Pattern.CASE_INSENSITIVE);
    private static final String DIGITS = "零一二三四五六七八九";
    private static final String UNITS = "十百千万";
    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    static final class Amount {
        final int index, value;
        Amount(int index, int value) {
            this.index = index;
            this.value = value;
        }
    }

    final List<Amount> amounts = new ArrayList<>(2);
    final List<SlotLexicon.Entry> subjects = new ArrayList<>(2);
    String text;
    String player;
    String position;
    SlotLexicon.Entry subject;
    boolean ambiguous;
    String heldItem;

    private Utterance() {}

    // EN: Singular versus plural matters for "summon a wolf" versus a request for a pack.
    // 中文：物种可以替换，数量为一与需要批量规划的复数则必须区分。
    String modelInput() {
        if (!text.contains("M") || amounts.isEmpty()) return text;
        StringBuilder marked = new StringBuilder(text);
        for (Amount n : amounts) {
            if (n.value == 1 && n.index + 1 < text.length() && "只头个名匹条".indexOf(text.charAt(n.index + 1)) >= 0) {
                marked.setCharAt(n.index, 'U');
            }
        }
        return marked.toString();
    }

    static Utterance scan(String request, SlotLexicon lexicon) {
        if (request == null || request.length() > 128) return null;
        String raw = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        int end = raw.length();
        while (end > 0 && "!。 ".indexOf(raw.charAt(end - 1)) >= 0) end--;
        raw = IGNORE.matcher(raw.substring(0, end)).replaceFirst("");
        if (raw.isEmpty() || raw.length() > 100) return null;
        raw = SurfaceForms.normalize(SELF.matcher(raw).replaceAll("我"));
        if (raw == null || raw.indexOf('@') >= 0 || raw.indexOf('/') >= 0 || raw.indexOf('\n') >= 0) return null;
        Utterance u = new Utterance();
        StringBuilder text = new StringBuilder();
        Matcher xyz = XYZ.matcher(raw);
        Matcher number = INTEGER.matcher(raw);
        Matcher identifier = ASCII.matcher(raw);
        Matcher idiom = SurfaceForms.IDIOM.matcher(raw);
        Matcher multiplier = MULTIPLIER.matcher(raw);
        for (int i = 0; i < raw.length();) {
            char ch = raw.charAt(i);
            if (ch == ' ') {
                i++;
                continue;
            }
            if (text.length() > 0 && text.charAt(text.length() - 1) == 'I'
                    && multiplier.region(i, raw.length()).lookingAt()) {
                i = multiplier.end();
                continue;
            }
            if (xyz.region(i, raw.length()).lookingAt()) {
                if (u.position != null || i > 0 && "负-−".indexOf(raw.charAt(i-1)) >= 0) return null;
                String before = text.toString();
                // Treat an explicitly added vector as an offset in the WORLD
                // frame. Never silently turn subtraction into absolute travel.
                if (before.endsWith("坐标减去") || before.endsWith("坐标减") || before.endsWith("位置减去")) return null;
                boolean offset = before.contains("偏移") || before.contains("相对") || before.endsWith("原坐标上加")
                        || before.contains("位移向量") || before.endsWith("分别移动")
                        || before.endsWith("坐标加上") || before.endsWith("位置加上") || before.endsWith("坐标加")
                        || before.endsWith("坐标上加上") || before.endsWith("位置上加") || before.endsWith("坐标上加");
                if (offset && before.contains("绝对")) return null;
                u.position = coordinates(xyz, offset);
                if (u.position == null) return null;
                text.append('C');
                i = xyz.end();
                continue;
            }
            if (identifier.region(i, raw.length()).lookingAt()) {
                String literal = identifier.group();
                String name = literal.toLowerCase(Locale.ROOT);
                String before = text.toString();
                boolean explicitPlayer = before.endsWith("玩家") || before.endsWith("名为") || before.endsWith("名叫")
                        || before.endsWith("玩家是") || before.endsWith("玩家名") || before.endsWith("玩家为")
                        // An explicit owner outranks an ID or weather keyword.
                        || raw.startsWith("的经验", identifier.end()) || raw.startsWith("的游戏模式", identifier.end())
                        || raw.startsWith("的复活点", identifier.end()) || raw.startsWith("的重生点", identifier.end());
                SlotLexicon.Entry known = lexicon.byId(name.startsWith("minecraft:") ? name.substring(10) : name);
                String word = explicitPlayer || !name.equals(literal) && !name.equals("tp") && !name.equals("xp")
                        && !name.equals("buff") && !name.endsWith("cycle") && !name.equals("keepinventory") ? null : keyword(name);
                int level = before.endsWith("S") || before.endsWith("H") ? roman(literal) : 0;
                if (level > 0) {
                    u.amounts.add(new Amount(text.length(), level));
                    text.append('N');
                } else if (word != null) {
                    text.append(word);
                } else if (!explicitPlayer && known != null && (literal.equals(name) || "tnt".equals(name))) {
                    u.subjects.add(known);
                    text.append(known.marker());
                } else {
                    if (u.player != null || literal.length() > 16 || literal.indexOf(':') >= 0) return null;
                    u.player = literal;
                    text.append('P');
                }
                i = identifier.end();
                continue;
            }
            if (idiom.region(i, raw.length()).lookingAt()) {
                text.append(idiom.group());
                i = idiom.end();
                continue;
            }
            // EN: Match 三叉戟 and 一棵... names before considering a leading numeral.
            // 中文：先用完整名识别“三叉戟”等物品，避免把开头的“三”识别成数量。
            int wordEnd = lexicon.longest(raw, i);
            if (wordEnd > i) {
                SlotLexicon.Entry entry = lexicon.byId(raw.substring(i, wordEnd));
                u.subjects.add(entry);
                text.append(entry.marker());
                i = wordEnd;
                continue;
            }
            if (number.region(i, raw.length()).lookingAt()) {
                if (number.group().charAt(0) <= '9' && (text.toString().endsWith("玩家") && !text.toString().endsWith("P这个玩家")
                        || text.toString().endsWith("名为") || text.toString().endsWith("名叫")
                        || PLAYER_DIRECTIVE.matcher(raw).find()
                            && !raw.contains("格") && !raw.contains("米") && !raw.contains("半径") && !raw.contains("方圆")
                            && !raw.contains("方块"))) {
                    if (u.player != null || number.group().length() > 16) return null;
                    u.player = number.group();
                    text.append('P');
                    i = number.end();
                    continue;
                }
                int n = integer(number.group());
                if (n < 0 || u.amounts.size() == 5) return null;
                u.amounts.add(new Amount(text.length(), n));
                text.append('N');
                i = number.end();
                continue;
            }
            if (ch == ',') {
                text.append(',');
            } else if (ch >= '\u4e00' && ch <= '\u9fff') {
                text.append(ch);
            } else {
                return null;
            }
            i++;
        }
        u.text = text.toString();
        u.bindObjects();
        return u.text.isEmpty() ? null : u;
    }

    private static int roman(String value) {
        for (int i = 1; i < ROMAN.length; i++) if (value.equals(ROMAN[i])) return i;
        return 0;
    }

    private static String keyword(String word) {
        switch (word) {
            case "tp": return "传送";
            case "xp": return "经验";
            case "buff": return "效果";
            case "gamemode": return "游戏模式";
            case "survival": return "生存";
            case "creative": return "创造";
            case "spectator": return "旁观";
            case "adventure": return "冒险";
            case "difficulty": return "难度";
            case "peaceful": return "和平";
            case "easy": return "简单";
            case "normal": return "普通";
            case "hard": return "困难";
            case "weather": return "天气";
            case "clear": return "晴天";
            case "rain": return "下雨";
            case "thunder": return "雷暴";
            case "time": return "时间";
            case "day": return "白天";
            case "night": return "夜晚";
            case "noon": return "正午";
            case "midnight": return "午夜";
            case "gamerule": return "游戏规则";
            case "keepinventory": return "死亡不掉落";
            case "dodaylightcycle": return "昼夜循环";
            case "doweathercycle": return "天气循环";
            case "true": return "为真";
            case "false": return "为假";
            default: return null;
        }
    }

    private void bindObjects() {
        if (subjects.isEmpty()) return;
        subject = subjects.get(0);
        if (subjects.size() == 1) return;
        ambiguous = true;
        if (subjects.size() != 2 || !(text.contains("手") || text.contains("拿着") || text.contains("拿好"))) return;
        SlotLexicon.Entry a = subjects.get(0), b = subjects.get(1);
        if (a.item != null && b.enchant != null || b.item != null && a.enchant != null) {
            subject = a.enchant != null ? a : b;
            heldItem = a.item != null ? a.item : b.item;
            ambiguous = false;
        }
    }

    private static String coordinates(Matcher m, boolean relative) {
        boolean local = m.group(1).startsWith("^");
        String[] result = new String[3];
        for (int j = 1; j <= 3; j++) {
            String part = m.group(j);
            if (part.startsWith("^") != local) return null;
            if (part.charAt(0) >= '\u4e00') {
                boolean negative = part.startsWith("负");
                int value = integer(negative ? part.substring(1) : part);
                if (value < 0) return null;
                part = Integer.toString(negative ? -value : value);
            }
            if (relative && !local && !part.startsWith("~")) part = "~" + part;
            String value = part.startsWith("~") || local ? part.substring(1) : part;
            if (!value.isEmpty() && Math.abs(Double.parseDouble(value)) > (j == 2 ? 2048 : 29999984)) return null;
            result[j - 1] = "~0".equals(part) ? "~" : part;
        }
        return String.join(" ", result);
    }

    // Reject ambiguous shorthand (一百二), repeated units and overflow rather than silently changing a count.
    static int integer(String input) {
        if (input.isEmpty() || input.length() > 9) return -1;
        if (input.charAt(0) <= '9') return Integer.parseInt(input);
        String s = input.replace('两', '二').replace('〇', '零');
        int sum = 0, digit = -1, last = 100000;
        boolean zero = false;
        for (int i = 0; i < s.length(); i++) {
            int d = DIGITS.indexOf(s.charAt(i));
            if (d == 0 && s.length() > 1) {
                if (zero || digit >= 0 || sum == 0) return -1;
                zero = true;
            } else if (d >= 0) {
                if (digit >= 0) return -1;
                digit = d;
            } else {
                int unitIndex = UNITS.indexOf(s.charAt(i));
                if (unitIndex < 0) return -1;
                int unit = unitIndex == 0 ? 10 : unitIndex == 1 ? 100 : unitIndex == 2 ? 1000 : 10000;
                if (unit >= last || digit < 0 && i > 0) return -1;
                if (sum > 0 && (unit * 10 < last) != zero) return -1;
                sum += (digit < 0 ? 1 : digit) * unit;
                last = unit;
                digit = -1;
                zero = false;
            }
        }
        if (zero && digit < 0 || digit >= 0 && sum > 0 && (last > 10) != zero) return -1;
        return sum + Math.max(0, digit);
    }
}

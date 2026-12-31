package com.inza.twoh.command.agent.local;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Quantized n-gram intent head. The model may pick a route, never command text. */
final class ExpansionModel {
    private static final int FEATURES = 1536, WIDTH = 16, KIT = 1, SUMMON = 2;
    private static final String RESOURCE = "/com/inza/twoh/command/agent/local/expansion-v1.bin";
    private static final Pattern ACTION = Pattern.compile("召|刷|生成|叫[出来]|变出|弄出|放出|招[出来]|套|一身|来身|一副");
    private static final Pattern END = Pattern.compile("(?:吧|呀|呗|啊|谢谢|谢啦|就行|就好|啦|嘛|哈|[。!.,])+$");
    private static final Pattern COUNT = Pattern.compile("([0-9]+|[零〇一二两三四五六七八九十百千万]+)?[只个头名条匹位群]?$");
    private static final Pattern NUMBER = Pattern.compile("[0-9零〇一二两三四五六七八九十百千万]+");
    private static final Pattern KIT_TAIL = Pattern.compile(
            ",?(?:(?:从头到脚)?给我(?:来|配齐|配|备)?(?:一份)?|来)?(?:一整套|整套|全套|[一1]?套|一身|一副)?(?:完整的)?"
            + "(?:放进?我?背包里?)?$");
    private static final Pattern SPAWN_TAIL = Pattern.compile("(?:出来|[到在](?:我(?:这里|这|身边|旁边|周围|附近)|这里))?");
    private static final Pattern UNSAFE_FALLBACK = Pattern.compile(
            "(?:套|一身|一副).*(?:甲|防具|装备|全套)|(?:甲|防具|装备).*(?:套|一身|一副)"
            + "|(?:召|刷|生成|叫出|变出|放出).*(?:吗|么|[?？]|不对|算了|举例|不执行|等等|说错)"
            + "|(?:怎么|如何|教我|他刚才|我在测试[:：]|比如|试过).*(?:召|刷|生成)");
    // Reject unbound modifiers, player names, conditions and extra actions. Never strip them to get a match.
    private static final Pattern COMMON = Pattern.compile("麻烦|拜托|帮忙|帮我|替我|给我|为我|劳驾|现在|马上|立刻|直接|赶紧|顺便|再|请|你|快|先");
    private static final Pattern SPAWN_WORDS = Pattern.compile("在我(?:脚下|身边|旁边|附近|周围|这里|这边|这儿|这)|我(?:身边|附近|旁边|周围|这里|这)|在(?:原地|附近|周围|身边|旁边|这边)|在我的位置|在我当前位置|在我站的地方|就在这儿|就在这|在这儿|在这里|在这|这里|这儿|原地|召唤|召|刷|生成|变出|放出|弄出|叫来|叫出|招出|招来|出来|出|来");
    private static final Pattern GEAR_WORDS = Pattern.compile("往我背包里|在我背包里|放进我背包|往我的背包里?|背包里|的背包里?|配齐|配|备|塞|我需要|我想要|我要|我想|送我|发我|赏我|递我|提供|奖励|来个|给|发|送|拿|来|整|搞|弄|放|加|把|全|完整的|一副|套|身|一|1");
    private static final Pattern MEASURE = Pattern.compile("套|身|一副");
    private static final Pattern BAD_KIT = Pattern.compile("[02-9零二两三四五六七八九十百千万]|[1一][1一]");
    private final Map<String, Slot> slots = new HashMap<>();
    private final float[][] input, output;
    private final float[] hiddenBias, outputBias;
    private int maxName;

    private static final class Slot {
        final int type;
        final String id;
        Slot(int type, String id) {
            this.type = type;
            this.id = id;
        }
    }

    static ExpansionModel load() {
        try (InputStream stream = ModelFiles.open(RESOURCE)) {
            byte[] file = new byte[49152];
            int size = 0, n;
            while (size < file.length && (n = stream.read(file, size, file.length - size)) != -1) size += n;
            if (size >= file.length || size < 46) throw new IOException("Invalid expansion size");
            MessageDigest check = MessageDigest.getInstance("SHA-256");
            check.update(file, 0, size - 32);
            if (!Arrays.equals(check.digest(), Arrays.copyOfRange(file, size - 32, size))) {
                throw new IOException("Damaged expansion");
            }
            return new ExpansionModel(new DataInputStream(new ByteArrayInputStream(file, 0, size - 32)));
        } catch (IOException | RuntimeException | NoSuchAlgorithmException e) {
            Logger.getLogger("TWOH").log(Level.WARNING, "Optional kit / summon model unavailable", e);
            return null;
        }
    }

    private ExpansionModel(DataInputStream src) throws IOException {
        if (src.readLong() != 0x5457485830303031L || src.readUnsignedShort() != FEATURES || src.readUnsignedShort() != WIDTH)
            throw new IOException("Unknown expansion format");
        int count = src.readUnsignedShort();
        for (int i = 0; i < count; i++) {
            String name = src.readUTF();
            int type = src.readUnsignedByte();
            String id = src.readUTF();
            if (!id.matches("[a-z_]{1,40}") || (type != KIT && type != SUMMON) || name.isEmpty() || name.length() > 24)
                throw new IOException("Invalid slot");
            maxName = Math.max(maxName, name.length());
            slots.put(name, new Slot(type, id));
        }
        input = weights(src, FEATURES, WIDTH);
        hiddenBias = bias(src, WIDTH);
        output = weights(src, WIDTH, 3);
        outputBias = bias(src, 3);
        if (src.available() != 0) throw new IOException("Unexpected expansion data");
    }

    private static float[][] weights(DataInputStream src, int rows, int cols) throws IOException {
        float scale = src.readFloat();
        float[][] m = new float[rows][cols];
        for (float[] row : m) for (int i = 0; i < cols; i++) row[i] = src.readByte() * scale;
        return m;
    }

    private static float[] bias(DataInputStream src, int count) throws IOException {
        float[] vector = new float[count];
        for (int i = 0; i < count; i++) vector[i] = src.readFloat();
        return vector;
    }

    // Match corpus.py: one occurrence per 1..3-gram. Add only active rows, no dense feature buffer.
    int predict(String masked) {
        String text = "^" + masked + "$";
        float[] h = hiddenBias.clone();
        for (int i = 0; i < text.length(); i++) {
            int hash = 0;
            for (int j = i; j < text.length() && j < i + 3; j++) {
                hash = hash * 31 + text.charAt(j);
                float[] row = input[hash % FEATURES];
                for (int k = 0; k < WIDTH; k++) h[k] += row[k];
            }
        }
        float[] logits = outputBias.clone();
        for (int i = 0; i < WIDTH; i++) if (h[i] > 0) {
            for (int j = 0; j < 3; j++) logits[j] += h[i] * output[i][j];
        }
        int best = logits[KIT] > logits[SUMMON] ? KIT : SUMMON;
        return logits[best] > Math.max(logits[0], logits[3 - best]) + 1.0f ? best : 0;
    }

    boolean spawnReading(String typed) {return predict(typed)==SUMMON;}

    static boolean unsafeFallback(String raw) {
        if (raw.startsWith("能帮我") || raw.startsWith("能给我")) return false;
        if (raw.contains("，") && !raw.contains("算了") && !raw.contains("取消")) return false;
        return UNSAFE_FALLBACK.matcher(raw).find();
    }

    LocalPlan plan(String raw) {
        if (!ACTION.matcher(raw).find()) return null;
        if ((raw.startsWith("能帮我") || raw.startsWith("能给我")) && raw.endsWith("吗"))
            raw = raw.substring(1, raw.length() - 1);
        String text = END.matcher(Normalizer.normalize(raw, Normalizer.Form.NFKC).replace(" ", "")).replaceFirst("");
        if (text.length() > 48 || text.isEmpty()) return null;
        // A literal alias must occupy the complete noun slot, including the variant prefix.
        for (int i = 0; i < text.length(); i++) {
            for (int j = Math.min(i + maxName, text.length()); j > i; j--) {
                Slot slot = slots.get(text.substring(i, j));
                if (slot == null) continue;
                String left = text.substring(0, i), right = text.substring(j);
                String marked = left + (slot.type == KIT ? "G" : "M") + right;
                if (slot.type == KIT) {
                    if (!MEASURE.matcher(text).find() || BAD_KIT.matcher(marked).find()
                            || !KIT_TAIL.matcher(right).matches()) return null;
                    String rest = GEAR_WORDS.matcher(COMMON.matcher(left).replaceAll("")).replaceAll("");
                    if (!rest.isEmpty() || left.isEmpty() && !right.contains("给我")) return null;
                    if (predict(NUMBER.matcher(marked).replaceAll("N")) != KIT || RequestIntegrity.blocked(raw)) return null;
                    return LocalPlan.armor(slot.id);
                }
                if (!SPAWN_TAIL.matcher(right).matches()) continue;
                if (left.isEmpty() || left.endsWith("群")) return null;
                Matcher amount = COUNT.matcher(left);
                if (!amount.find()) return null;
                String prefix = left.substring(0, amount.start());
                if (prefix.isEmpty() || !SPAWN_WORDS.matcher(prefix).find()) return null;
                String rest = COMMON.matcher(SPAWN_WORDS.matcher(prefix.replace("现在", "")).replaceAll("")).replaceAll("");
                if (!rest.isEmpty()) return null;
                int count = amount.group(1) == null ? 1 : Utterance.integer(amount.group(1));
                if (count <= 0 || count > 128 || (count > 1 && ("ender_dragon".equals(slot.id) || "wither".equals(slot.id)))) return null;
                if (predict(NUMBER.matcher(marked).replaceAll("N")) != SUMMON || RequestIntegrity.blocked(raw)) return null;
                return count == 1 ? LocalPlan.single("summon minecraft:" + slot.id + " ~ ~ ~") : LocalPlan.summon(slot.id, count);
            }
        }
        return null;
    }
}

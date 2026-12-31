package com.inza.twoh.command.agent.local;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.InflaterInputStream;

/**
 * EN: Frozen, int8 linear heads over L2-normalized character n-gram counts.
 * The last head distinguishes self-contained commands from requests for the planner.
 * 中文：用量化的字符片段权重识别动作；最后一个分类头独立判断是否应交给规划模型。
 */
final class IntentModel {
    static final String RESOURCE = "/com/inza/twoh/command/agent/local/rewrite-v1.bin";
    final SlotLexicon lexicon;
    final OperandModel operands;
    final FrameModel frames;
    final String[] actions;
    private final int order;
    private final float minScore, minGap, minLocal;
    private final float[] bias, scale;
    private final Map<String, byte[]> features;
    private final Map<String, String> alphabets = new HashMap<>();
    private final Map<String, int[]> phrasePairs = new HashMap<>();
    private final Map<String, Set<String>> enchantable = new HashMap<>();

    static IntentModel read(InputStream source) throws IOException {
        if (source == null) throw new IOException("missing " + RESOURCE);
        CRC32 crc = new CRC32();
        // One streaming decode at startup; neither the compressed nor uncompressed file is kept.
        try (DataInputStream in = new DataInputStream(new CheckedInputStream(
                new BufferedInputStream(new InflaterInputStream(source)), crc))) {
            IntentModel model = new IntentModel(in);
            int actual = (int) crc.getValue();
            if (in.readInt() != actual || in.read() != -1) throw new IOException("model integrity");
            return model;
        }
    }

    private IntentModel(DataInputStream in) throws IOException {
        if (in.readInt() != 0x54574837) throw new IOException("model version");
        lexicon = new SlotLexicon(in);
        order = in.readUnsignedByte();
        minScore = in.readFloat();
        minGap = in.readFloat();
        minLocal = in.readFloat();
        int heads = in.readUnsignedByte();
        int columns = in.readInt();
        if (order < 1 || order > 6 || heads < 3 || heads > 128 || columns < 1 || columns > 65536) {
            throw new IOException("model dimensions");
        }
        actions = new String[heads - 1];
        bias = new float[heads];
        scale = new float[heads];
        for (int i = 0; i < heads; i++) {
            String label = in.readUTF();
            if (i < actions.length) actions[i] = label;
            bias[i] = in.readFloat();
            scale[i] = in.readFloat();
            if (i < actions.length) alphabets.put(label, in.readUTF());
        }
        features = new HashMap<>(columns * 4 / 3 + 1);
        for (int i = 0; i < columns; i++) {
            String key = in.readUTF();
            byte[] weights = new byte[heads];
            in.readFully(weights);
            features.put(key, weights);
        }
        if (features.size() != columns) throw new IOException("invalid model");
        operands = new OperandModel(in);
        String[] names = new String[in.readUnsignedByte()];
        for (int i = 0; i < names.length; i++) names[i] = in.readUTF();
        for (int n = in.readUnsignedShort(); n > 0; n--) {
            String item = in.readUTF();
            Set<String> allowed = new HashSet<>();
            for (int m = in.readUnsignedByte(); m > 0; m--) {
                int index = in.readUnsignedByte();
                if (index >= names.length) throw new IOException("invalid enchantment");
                allowed.add(names[index]);
            }
            enchantable.put(item, allowed);
        }
        for (int n = in.readUnsignedByte(); n > 0; n--) {
            String[] family = in.readUTF().split(" ");
            int[] pairs = new int[in.readUnsignedShort()];
            for (int i = 0; i < pairs.length; i++) pairs[i] = in.readInt();
            Arrays.sort(pairs);
            for (String label : family) phrasePairs.put(label, pairs);
        }
        frames = new FrameModel(in, operands);
    }

    boolean canEnchant(String item, String enchant) {
        Set<String> allowed = enchantable.get(item);
        return allowed != null && allowed.contains(enchant);
    }

    boolean covers(String action, String value) {
        String letters = alphabets.get(action);
        int[] pairs = phrasePairs.get(action);
        if (letters == null || pairs == null) return false;
        // Allow a short conversational prefix/suffix, but never ignore typed arguments.
        int left = Math.min(1, value.length() / 4);
        int holes = 0;
        boolean lastUnknown = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (letters.indexOf(c) < 0 && (c < 128 || --left < 0)) return false;
            // One new join between known words is normal. A run of unseen neighbours
            // is a likely unconsumed modifier, even if all its characters are familiar.
            if (i != 0) {
                char prev = value.charAt(i - 1);
                boolean missing = c != ',' && prev != ',' && Arrays.binarySearch(pairs, prev << 16 | c) < 0;
                if (missing && lastUnknown && ++holes > 1) return false;
                lastUnknown = missing;
            }
        }
        return true;
    }

    float[] scores(Utterance u) {
        float[] result = scores(u.modelInput());
        // A minecart can be either an item or an entity. An unambiguous item may not be
        // summoned as a creature; don't let that impossible reading crowd out a grant.
        if (u.subject != null && u.subject.item != null && u.subject.mob == null && u.text.contains("生成")) {
            for (int i = 0; i < actions.length; i++) {
                if (actions[i].equals("SUMMON")) result[i] = Float.NEGATIVE_INFINITY;
            }
        }
        return result;
    }

    float[] scores(String value) {
        String text = "^" + value + "$";
        int[] sums = new int[bias.length];
        Map<byte[], Integer> counts = new HashMap<>();
        int squared = 0;
        for (int i = 0; i < text.length(); i++) {
            int limit = Math.min(text.length(), i + order);
            for (int end = i + 1; end <= limit; end++) {
                byte[] row = features.get(text.substring(i, end));
                if (row == null) continue;
                int seen = counts.getOrDefault(row, 0);
                counts.put(row, seen + 1);
                squared += 2 * seen + 1;
                for (int h = 0; h < row.length; h++) sums[h] += row[h];
            }
        }
        float norm = (float) Math.sqrt(Math.max(1, squared));
        float[] values = new float[sums.length];
        for (int i = 0; i < values.length; i++) values[i] = bias[i] + scale[i] * sums[i] / norm;
        // Re-rank only within the predicted command family, never promote an unrelated operation.
        int top = 0;
        for (int i = 1; i < actions.length; i++) if (values[i] > values[top]) top = i;
        String label = actions[top];
        if (label.equals("TP_HERE") || label.equals("TP_TO")) {
            refine(values, value, OperandModel.Role.HERE, "TP_HERE", "TP_TO");
        } else if (label.startsWith("XP_") || label.startsWith("TIME_")) {
            String family = label.substring(0, label.indexOf('_') + 1);
            refine(values, value, OperandModel.Role.ADD, family + "ADD", family + "SET");
        } else if (label.endsWith("_ON") || label.endsWith("_OFF")) {
            String family = label.substring(0, label.indexOf('_') + 1);
            refine(values, value, OperandModel.Role.ENABLE, family + "ON", family + "OFF");
        }
        return values;
    }

    private void refine(float[] scores, String text, OperandModel.Role role, String positive, String negative) {
        float bonus = Math.min(.75f, Math.max(-.75f, operands.score(role, text) * .65f));
        for (int i = 0; i < actions.length; i++) {
            if (actions[i].equals(positive)) scores[i] += Math.max(bonus, 0);
            if (actions[i].equals(negative)) scores[i] -= Math.min(bonus, 0);
        }
    }

    String decide(float[] scores) {
        if (scores[actions.length] < minLocal) return "REMOTE";
        int winner = 0;
        float second = Float.NEGATIVE_INFINITY;
        for (int i = 1; i < actions.length; i++) {
            if (scores[i] > scores[winner]) {
                second = scores[winner];
                winner = i;
            } else {
                second = Math.max(second, scores[i]);
            }
        }
        float best = scores[winner];
        return best >= minScore && best - second >= minGap ? actions[winner] : "REMOTE";
    }
}

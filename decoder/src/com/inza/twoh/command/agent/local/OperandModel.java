package com.inza.twoh.command.agent.local;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * EN: Small binary heads trained on arguments of verified commands. Whole sentences for polarity
 * and direction; a window around each marked numeral for units. No generated text or player data.
 * 中文：从校验过的命令参数中学习方向、开关和单位。数值按原句逐个标记，不能混用半径与数量。
 */
final class OperandModel {
    enum Role { ADD, DURATION, ENABLE, HERE, LEVELS, NEAREST, RADIUS, STACK, FRAME }

    private final Head[] heads = new Head[Role.values().length];

    OperandModel(DataInputStream in) throws IOException {
        int count = in.readUnsignedByte();
        if (count != heads.length) throw new IOException("argument model size");
        for (int i = 0; i < count; i++) {
            int key = Role.valueOf(in.readUTF()).ordinal();
            if (heads[key] != null) throw new IOException("duplicate argument model");
            heads[key] = new Head(in);
        }
    }

    float score(Role role, String text) {
        return heads[role.ordinal()].score("^" + text + "$");
    }

    float score(Role role, String text, int i) {
        return score(role, text.substring(Math.max(0, i - 5), i) + "#" + text.substring(i + 1, Math.min(text.length(), i + 6)));
    }

    private static final class Head {
        final float bias, scale;
        final Map<String, Byte> weights = new HashMap<>();

        Head(DataInputStream in) throws IOException {
            bias = in.readFloat();
            scale = in.readFloat();
            int count = in.readUnsignedShort();
            if (count < 1 || count > 2048) throw new IOException("argument features");
            for (int i = 0; i < count; i++) weights.put(in.readUTF(), in.readByte());
        }

        float score(String input) {
            int result = 0;
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < input.length(); i++) {
                int limit = Math.min(input.length(), i + 2);
                for (int j = i + 1; j <= limit; j++) {
                    String key = input.substring(i, j);
                    Byte weight = weights.get(key);
                    if (weight != null && seen.add(key)) result += weight;
                }
            }
            return bias + scale * result / (float) Math.sqrt(Math.max(1, seen.size()));
        }
    }
}

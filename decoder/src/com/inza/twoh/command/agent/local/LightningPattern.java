package com.inza.twoh.command.agent.local;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * EN: Freeze the origin once. Stratify a disk by area, sample distinct block centres and use loaded terrain only.
 * 中文：固定本次施法中心，按面积分层取点，落点在圆内、不重叠，不为一次落雷加载新区块。
 */
public final class LightningPattern {
    public static final int MAX_RADIUS = 256;
    public static final int MAX_COUNT = 128;
    private static final double GOLDEN_ANGLE = Math.PI * (3.0 - Math.sqrt(5.0));

    @FunctionalInterface
    public interface Surface {
        // -1 = outside the world border, no loaded terrain, or no valid surface.
        int y(int x, int z);
    }

    private LightningPattern() {}

    public static List<String> plan(double x, double z, int radius, int count, Random random, Surface surface) {
        if (radius < 1 || radius > MAX_RADIUS || count < 1 || count > MAX_COUNT) return Collections.emptyList();
        List<String> commands = new ArrayList<>(count);
        Set<Long> used = new HashSet<>();
        double offset = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 64 + count * 12 && commands.size() < count; i++) {
            double r = radius * Math.sqrt(i < count ? (i + random.nextDouble()) / count : random.nextDouble());
            double a = offset + GOLDEN_ANGLE * i + random.nextDouble() * 0.16;
            int bx = (int) Math.floor(x + Math.cos(a) * r);
            int bz = (int) Math.floor(z + Math.sin(a) * r);
            double cx = bx + 0.5, cz = bz + 0.5;
            if ((cx - x) * (cx - x) + (cz - z) * (cz - z) > radius * radius) continue;
            long key = (long) bx << 32 | (bz & 0xffffffffL);
            if (!used.add(key)) continue;
            int y = surface.y(bx, bz);
            if (y < 1 || y > 255) continue;
            commands.add("summon minecraft:lightning_bolt " + centre(bx) + " " + y + " " + centre(bz));
        }
        if (commands.size() != count) return Collections.emptyList();
        Collections.shuffle(commands, random);
        return commands;
    }

    // Brigadier's decimal syntax does not accept exponent notation near the world border.
    private static String centre(int block) {
        return (block < 0 ? "-" + (-1L - block) : Integer.toString(block)) + ".5";
    }
}

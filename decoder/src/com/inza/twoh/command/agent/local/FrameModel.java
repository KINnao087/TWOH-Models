package com.inza.twoh.command.agent.local;

import java.io.DataInputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EN: Context distilled separately from the action. A positive cue needs agreement across
 * 16 training actions. An agreed negative cue (3+ actions) vetoes local dispatch. A positive cue can
 * only identify a span: its contents must still pass every model, slot and execution check.
 * 中文：只学习多个动作一致支持的话语边界。反例只作否决，正例不能绕开动作模型、参数或权限检查。
 */
final class FrameModel {
    private static final java.util.regex.Pattern VOCATIVE =
            java.util.regex.Pattern.compile("^(?i:TWOH|世界[·・]?超越天堂|现实覆写)[ ,:!]+");

    private static final class Cue {
        final String left, right;
        final boolean direct;

        Cue(DataInputStream in) throws IOException {
            String pattern = in.readUTF();
            int at = pattern.indexOf('#');
            if (at < 0 || pattern.length() < 4 || at != pattern.lastIndexOf('#')) {
                throw new IOException("invalid frame");
            }
            left = pattern.substring(0, at);
            right = pattern.substring(at + 1);
            direct = in.readBoolean();
        }

        boolean matches(String text) {
            return left.length() + right.length() < text.length()
                    && text.startsWith(left) && text.endsWith(right);
        }
    }

    private final Map<Character, List<Cue>> leading = new HashMap<>();
    private final Map<Character, List<Cue>> trailing = new HashMap<>();

    private final OperandModel roles;

    FrameModel(DataInputStream input, OperandModel roles) throws IOException {
        this.roles = roles;
        int size = input.readUnsignedShort();
        if (size > 4096) throw new IOException("frame table");
        for (int i = 0; i < size; i++) {
            Cue cue = new Cue(input);
            if (!cue.left.isEmpty()) {
                leading.computeIfAbsent(cue.left.charAt(0), c -> new ArrayList<>()).add(cue);
            } else {
                trailing.computeIfAbsent(cue.right.charAt(cue.right.length() - 1), c -> new ArrayList<>()).add(cue);
            }
        }
    }

    String extract(String request) {
        if (request == null || request.length() > 128) return null;
        String text = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        text = VOCATIVE.matcher(text).replaceFirst("");
        int length = text.length();
        while (length > 0 && "。! ".indexOf(text.charAt(length - 1)) >= 0) length--;
        if (length == 0 || length > 100) return null;
        text = text.substring(0, length);
        Cue selected = null;
        for (int end = 0; end < 2; end++) {
            List<Cue> options = end == 0 ? leading.get(text.charAt(0)) : trailing.get(text.charAt(length - 1));
            if (options == null) continue;
            for (Cue c : options) {
                if (c.matches(text)) {
                    if (!c.direct) return null;
                    if (selected != null) return null; // competing boundaries are ambiguous
                    selected = c;
                }
            }
        }
        if (selected == null) return ClauseBoundary.separate(text, roles);
        String inside = text.substring(selected.left.length(), length - selected.right.length()).trim();
        return inside.isEmpty() ? null : inside;
    }
}

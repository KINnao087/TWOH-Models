package com.inza.twoh.command.agent.local;

/**
 * Decode one contiguous minutes-and-seconds field, not two independent
 * arguments. The network points at its first token, leaving the level
 * pointer independent even when the level equals one of the time values.
 */
final class DurationBinding {
    final int seconds;
    final int remainder;

    private DurationBinding(int seconds, int remainder) {
        this.seconds = seconds;
        this.remainder = remainder;
    }

    // A second view of the very same field, not a shortened request.
    // Change only the model-bound span, and only if it occurs once. A
    // number in a name or a second duration must not be folded into it.
    String inSeconds(String request, SlotSequence seq, int start) {
        StringBuilder part = new StringBuilder();
        for (int j=start;j<=remainder;j++) part.append(seq.words[j]);
        if (!"半".equals(seq.words[remainder])) part.append('秒');
        String field = part.toString();
        int at = request.indexOf(field);
        if (at < 0 || at != request.lastIndexOf(field)) return null;
        for (int j=1;j<=seq.input.length();j++)
            if (j!=start && read(seq,j)!=null) return null;
        return request.substring(0,at) + seconds + "秒" + request.substring(at+field.length());
    }

    static DurationBinding read(SlotSequence seq, int start) {
        String view = seq.input;
        if (start <= 0 || start > view.length() || !view.startsWith("分",start)) return null;
        int minutes = seq.numbers[start];
        if (minutes < 1 || minutes > 1000000 / 60) return null;
        int tail = start + 2;
        if (tail <= view.length() && "钟".equals(seq.words[tail])) tail++;
        if (tail > view.length()) return null;
        int seconds;
        if ("半".equals(seq.words[tail])) {
            if (view.startsWith("秒", tail)) return null;  // not half of one second
            seconds = 30;
        } else {
            if (!view.startsWith("秒", tail) || "NU".indexOf(view.charAt(tail - 1)) < 0) return null;
            seconds = seq.numbers[tail];
            if (seconds < 0 || seconds >= 60) return null;
        }
        if (minutes * 60 + seconds > 1000000) return null;
        return new DurationBinding(minutes * 60 + seconds, tail);
    }
}

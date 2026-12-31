package com.inza.twoh.command.agent.local;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** EN: Convert spoken units before learning/predicting an intent. 中文：统一时钟、游戏刻与现实秒数。 */
final class TimeExpressions {
    static final String NUMBER = "(?:[0-9]{1,9}|[零〇一二两三四五六七八九十百千万]+)";
    private static final Pattern CLOCK = Pattern.compile(
            "(早上|上午|清晨|中午|下午|傍晚|晚上|夜里|凌晨|半夜|午夜|正午)(" + NUMBER + ")点(一刻|半|" + NUMBER + "分)?(?:整|钟)?"
                    + "|(?<![a-zA-Z_0-9])([0-9]{1,2}):([0-9]{2})(?![0-9])");
    private static final Pattern HOUR = Pattern.compile(
            "(" + NUMBER + ")?(?:个)?(半)?(?:个)?(?:完整的)?(小时|钟头|游戏日)");
    private static final Pattern MINUTES = Pattern.compile(
            "(" + NUMBER + ")分(?:钟)?(?:(" + NUMBER + ")秒钟?|(半)钟?)");
    private static final Pattern TICKS = Pattern.compile("(?i)(?<=[0-9]) *(?:ticks?|t)(?![a-z0-9_])");
    private static final Pattern SECONDS = Pattern.compile("(?i)(?<=[0-9]) *s(?![a-z0-9_])");
    private static final Pattern SECOND_COUNT = Pattern.compile("秒数(?:设为|填|为|是|设成|[:=])? *(" + NUMBER + ")(?![0-9秒])");
    private static final Pattern LATIN_TIME = Pattern.compile("(?i)(?<![a-z0-9_])time +(set|add)(?![a-z0-9_])");
    private static final Pattern WORLD = Pattern.compile("时间|时刻|游戏日|快进|推进|拨到|调到|游戏内|游戏里|游戏的|跳过|刻");
    private static final Pattern SECOND_UNITS = Pattern.compile("天[气空]|晴|雨|雷暴|雷阵|效果|状态|持续|施加|分钟|药水");

    private TimeExpressions() {}

    static String normalize(String text) {
        String s = text.replace("游戏昼夜", "游戏日")
                .replace("整个游戏日","个游戏日").replace("整游戏日","游戏日")
                .replace("个完整游戏日","个游戏日");
        if (s.contains("time") || s.contains("TIME")) {
            Matcher english = LATIN_TIME.matcher(s);
            if (english.find()) {
                s = english.replaceFirst("add".equalsIgnoreCase(english.group(1)) ? "时间加" : "时间设为");
            }
        }
        boolean clockCommand = s.contains("时钟") && (s.contains("游戏") || s.contains("世界") || s.contains("设")
                || s.contains("拨") || s.contains("调") || s.contains("校") || s.contains("改"));
        boolean world = (clockCommand || WORLD.matcher(s).find()) && !SECOND_UNITS.matcher(s).find();
        if (world) {
            s = TICKS.matcher(s).replaceAll("刻").replace("时钟", "时间").replace("时刻", "时间");
            s = s.replace("时间 +", "时间加").replace("时间+", "时间加").replace("个游戏刻", "刻");
        }
        if (s.indexOf('点') >= 0 || s.indexOf(':') >= 0) {
            Matcher m = CLOCK.matcher(s);
            if (m.find()) {
                String clock = clock(m);
                if (clock == null) return null;
                s = m.replaceFirst(clock);
            }
        }
        if (s.contains("小时") || s.contains("钟头") || s.contains("游戏日")) {
            Matcher m = HOUR.matcher(s);
            if (m.find() && (m.group(1) != null || m.group(2) != null)) {
                int n = m.group(1) == null ? 0 : Utterance.integer(m.group(1));
                if (n < 0 || n > 9999) return null;
                boolean days = "游戏日".equals(m.group(3));
                boolean ticks = days || world && (s.contains("游戏") || s.contains("世界") || s.contains("快进"));
                int units = (2 * n + (m.group(2) == null ? 0 : 1)) * (days ? 12000 : ticks ? 500 : 1800);
                s = m.replaceFirst(units + (ticks ? "刻" : "秒"));
            }
        }
        if (s.indexOf('分') >= 0) {
            s = s.replace("半分钟", "30秒");
            Matcher m = MINUTES.matcher(s);
            if (m.find()) {
                int min = Utterance.integer(m.group(1));
                String tail = m.group(2);
                if (tail != null && tail.length() > 1 && tail.startsWith("零")) tail = tail.substring(1);
                int sec = tail == null ? 30 : Utterance.integer(tail);
                if (min < 0 || min > 1000000 || sec < 0 || sec > 59) return null;
                s = m.replaceFirst((min * 60 + sec) + "秒");
            }
        }
        if (SECOND_UNITS.matcher(s).find()) {
            s = SECONDS.matcher(s.replace("一刻钟", "900秒")).replaceAll("秒");
            s = SECOND_COUNT.matcher(s).replaceAll("$1秒");
        }
        return s;
    }

    private static String clock(Matcher m) {
        String period = m.group(1);
        int hour = Utterance.integer(period == null ? m.group(4) : m.group(2));
        String minutes = m.group(3);
        int min = period == null ? Integer.parseInt(m.group(5)) : minutes == null ? 0 :
                "半".equals(minutes) ? 30 : "一刻".equals(minutes) ? 15 :
                        Utterance.integer(minutes.substring(0, minutes.length() - 1));
        if (hour < 0 || hour >= 24 || min < 0 || min > 59 || min % 3 != 0) return null;
        if (period != null) {
            if (hour > 12) return null;
            if (period.equals("凌晨") || period.equals("午夜") || period.equals("半夜")) {
                if (hour == 12) hour = 0;
                if (min == 0 && hour == 0) return "午夜";
            } else if (period.equals("中午") || period.equals("正午")) {
                if (hour == 12 && min == 0) return "正午";
                if (hour < 4) hour += 12;
            } else if (period.equals("下午") || period.equals("傍晚") || period.equals("晚上") || period.equals("夜里")) {
                if (hour == 12 && (period.equals("晚上") || period.equals("夜里"))) hour = 0;
                else if (hour < 12) hour += 12;
            }
        }
        return ((hour + 18) % 24 * 1000 + min * 1000 / 60) + "刻";
    }
}

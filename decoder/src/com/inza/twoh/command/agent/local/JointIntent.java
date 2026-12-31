package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Locale;

/**
 * The contrastive head is never a command emitter. Verify its action and
 * the independently compiled plan agree down to direction and unit. The
 * name, item, coordinates, counts, level and duration are not model output.
 */
final class JointIntent {
    private JointIntent() {}

    static SemanticModel.Prediction read(SemanticModel.Network model, String request) {
        if (model == null || request == null || request.length()>88) return null;
        String s=Normalizer.normalize(request, Normalizer.Form.NFKC);
        return model.predict(java.util.Arrays.asList(model.actions).contains("DOZEN")
                ? DirectiveModel.boundaryView(s, model.tracksAliases()) : DirectiveModel.surfaceView(s));
    }

    static boolean accepts(SemanticModel.Prediction p, LocalPlan plan, float threshold) {
        if (p==null || plan==null || !p.accepts(threshold) || p.unknown>5) return false;
        String a=p.action;
        if (plan.kind==LocalPlan.Kind.ARMOR) return "GIVE".equals(a);
        if (plan.kind==LocalPlan.Kind.SUMMON) return "SUMMON".equals(a);
        if (plan.kind!=LocalPlan.Kind.SINGLE) return false;
        String command=plan.value;
        String[] parts=command.split(" ");
        if (parts.length<2) return false;
        String upper=parts[1].toUpperCase(Locale.ROOT);
        switch(parts[0]) {
            case "enchant": case "give": case "spawnpoint": case "summon":
                return a.equals(parts[0].toUpperCase(Locale.ROOT));
            case "gamemode": case "difficulty": case "weather":
                return a.equals(upper);
            case "experience":
                if (parts.length!=5) return false;
                String verb="SET".equals(upper)?"SET":parts[3].startsWith("-")?"SUB":"ADD";
                return a.equals("XP_"+verb+"_"+parts[4].toUpperCase(Locale.ROOT));
            case "effect":
                return a.equals("GIVE".equals(upper)?"EFFECT":parts.length==3?"CLEAR_EFFECTS":"CURE");
            case "tp":
                if (parts.length==5) return a.equals("TP_COORD") || a.equals("MOVE") && command.indexOf('~')>=0;
                return parts.length==3 && a.equals("@s".equals(parts[2])?"TP_HERE":"TP_TO");
            case "time":
                if (parts.length!=3) return false;
                if ("ADD".equals(upper)) return a.equals("TIME_ADD");
                if (a.equals("TIME_SET")) return Character.isDigit(parts[2].charAt(0));
                if (a.equals("DAWN")) return parts[2].equals("0");
                if (a.equals("DUSK")) return parts[2].equals("12000");
                return a.equals(parts[2].toUpperCase(Locale.ROOT));
            case "gamerule":
                if (parts.length!=3) return false;
                String name="keepInventory".equals(parts[1])?"KEEP":"doDaylightCycle".equals(parts[1])?"SUN":
                        "doWeatherCycle".equals(parts[1])?"SKY":"";
                return a.equals(name+(Boolean.parseBoolean(parts[2])?"_ON":"_OFF"));
            default:
                return false;
        }
    }
}

package com.inza.twoh.command.agent.local;

import java.util.Arrays;

/**
 * Optional typed and surface students. A label is a hypothesis, never permission to
 * interpolate text. The independent type checker either consumes that
 * hypothesis exactly or abstains. Models through v4 still use the old path.
 */
final class DirectiveModel {
    private static final String[] ACTIONS = ("REMOTE ADVENTURE CLEAR CLEAR_EFFECTS CREATIVE CURE DAWN DAY DUSK EASY "
            + "EFFECT ENCHANT GIVE HARD KEEP_OFF KEEP_ON MIDNIGHT MOVE NIGHT NOON NORMAL PEACEFUL RAIN SKY_OFF SKY_ON "
            + "SPAWNPOINT SPECTATOR SUMMON SUN_OFF SUN_ON SURVIVAL THUNDER TIME_ADD TIME_SET TP_COORD TP_HERE TP_TO "
            + "XP_ADD_LEVELS XP_ADD_POINTS XP_SET_LEVELS XP_SET_POINTS XP_SUB_LEVELS XP_SUB_POINTS").split(" ");

    private DirectiveModel() {}

    static boolean compatible(String[] names) { return Arrays.equals(ACTIONS,names); }

    private static final java.util.regex.Pattern WORD = java.util.regex.Pattern.compile("[a-zA-Z_][a-zA-Z_0-9]*");
    private static final java.util.regex.Pattern DIGITS = java.util.regex.Pattern.compile("[0-9]+");
    private static final java.util.regex.Pattern SPACE = java.util.regex.Pattern.compile("\\s+");
    private static final java.util.regex.Pattern PAUSE = java.util.regex.Pattern.compile("[。!、]+");
    private static final java.util.regex.Pattern EDGE = java.util.regex.Pattern.compile("^,+|,+$");
    // Newer literal readers were trained with identifier boundaries.
    // Mask before whitespace removal: "Lee7 4" => A0 but "Lee74" => A.
    static String boundaryView(String normalized, boolean aliases) {
        String s = aliases ? AliasInput.literal(normalized) : WORD.matcher(normalized).replaceAll("A");
        s = SPACE.matcher(DIGITS.matcher(s).replaceAll("0")).replaceAll("");
        return EDGE.matcher(PAUSE.matcher(s).replaceAll(",")).replaceAll("");
    }

    static String surfaceView(String normalized) {
        String s=WORD.matcher(SPACE.matcher(normalized).replaceAll("")).replaceAll("A");
        s=PAUSE.matcher(DIGITS.matcher(s).replaceAll("0")).replaceAll(",");
        return EDGE.matcher(s).replaceAll("");
    }

    static LocalPlan resolve(String raw, IntentModel fast, SemanticModel.Network model, SemanticModel.Network surface, SemanticModel.Network spans) {
        DirectiveSlots f=DirectiveSlots.read(raw,fast);
        if (f==null) return null;
        SemanticModel.Prediction p=model.predict(f.u.modelInput());
        if (p==null) return null;
        SemanticModel.Prediction q=surface==null ? null : surface.predict(surfaceView(f.raw));
        String b=q==null ? "REMOTE" : q.action;
        LocalPlan selected=select(f,p.action,p.probability*p.direct,b,q==null?0:q.probability*q.direct);
        if (selected==null) selected=recover(f,model);
        if (selected==null && spans!=null && !p.action.equals(b)
                && ("REMOTE".equals(p.action) || "REMOTE".equals(b))) {
            // One uncertain head needs a confident vote for a complete,
            // unsplit request from the independently trained span model.
            SemanticModel.Prediction weak="REMOTE".equals(p.action)?q:p;
            if (weak!=null && weak.accepts(.38f) && !f.from("提示","行提示","一会","N会","条件","先把","再调","一旦","时候","就会","后放","目前是","问","后切","然后","先要","以前","命令","之前","要先","原话")) {
                SemanticModel.Prediction whole=spans.predict(f.u.modelInput());
                if (whole!=null && whole.action.equals("S00") && whole.accepts(.93f))
                    selected=checked(f,weak.action);
            }
        }
        return selected!=null ? selected : DirectiveSpan.resolve(f,model,surface,spans,p,q);
    }

    // The trained heads see different views of the same message. They never
    // construct a command. Competing non-equivalent interpretations abstain.
    static LocalPlan select(DirectiveSlots f,String a,float x,String b,float y) {
        if ("REMOTE".equals(a) && "REMOTE".equals(b)) return null;
        if (a.equals(b)) return Math.max(x,y)<.18f ? null : group(f,a);
        if (RequestQualifiers.forBow(f.raw) && ("ENCHANT".equals(a) && x>.55f || "ENCHANT".equals(b) && y>.62f)) return checked(f,"ENCHANT");
        LocalPlan first=x>=.55f && !"REMOTE".equals(a) ? group(f,a) : null;
        LocalPlan second=y>=.62f && !"REMOTE".equals(b) ? group(f,b) : null;
        if (first!=null && second!=null && (first.kind!=second.kind || !first.value.equals(second.value)
                || first.count!=second.count)) return null;
        return first!=null ? first : second;
    }

    private static final String[] EXPERIENCE={"XP_ADD_LEVELS","XP_ADD_POINTS","XP_SUB_LEVELS","XP_SUB_POINTS","XP_SET_LEVELS","XP_SET_POINTS"};
    private static final String[] CLOCK={"DAY","NIGHT","NOON","MIDNIGHT","TIME_ADD","TIME_SET","DUSK","DAWN"};
    private static final String[] SKY={"CLEAR","THUNDER","RAIN"};
    private static final String[] LEVEL={"EASY","NORMAL","HARD","PEACEFUL"};
    private static final String[] MODE={"CREATIVE","ADVENTURE","SURVIVAL","SPECTATOR"};
    private static final String[] TRAVEL={"TP_TO","TP_HERE","TP_COORD","MOVE"};
    private static final String[] GRANT={"GIVE","SUMMON"};
    private static final String[] EFFECTS={"CURE","EFFECT","ENCHANT","CLEAR_EFFECTS"};
    private static final String[][] FAMILIES={EXPERIENCE,CLOCK,SKY,LEVEL,MODE,TRAVEL,GRANT,EFFECTS,
            {"KEEP_ON","KEEP_OFF"},{"SUN_ON","SUN_OFF"},{"SKY_ON","SKY_OFF"}};
    private static LocalPlan group(DirectiveSlots f,String label) {
        LocalPlan best=checked(f,label);
        if (best!=null) return best;
        for (String[] options:FAMILIES) {
            if (!Arrays.asList(options).contains(label)) continue;
            for (String option:options) {
                if (option.equals(label)) continue;
                if (options==GRANT && (!f.from("刷","召","生物","生成","变出","弄出","出来") || option.equals("GIVE"))) continue;
                if (options==EFFECTS && !option.equals("ENCHANT") && !option.equals("CLEAR_EFFECTS")) continue;
                if (option.equals("ENCHANT") && !f.from("附","拿","手","装备","弓","盔","镐","剑","弩","靴")) continue;
                LocalPlan alternative=checked(f,option);
                if (alternative==null) continue;
                if (best!=null) return null;
                best=alternative;
            }
            break;
        }
        return best;
    }

    static LocalPlan recover(DirectiveSlots f, SemanticModel.Network model) {
        String text=DirectiveFocus.view(f);
        if (text.length()<3 || text.equals(f.u.modelInput())) return null;
        SemanticModel.Prediction p=model.predict(text);
        return p!=null && p.accepts(.7f) ? group(f,p.action) : null;
    }

    static LocalPlan checked(DirectiveSlots f,String a) {
        f=StateChoice.resolve(f,a);
        LocalPlan primary=compile(f,a);
        if (primary!=null || a.equals("REMOTE")) return primary;
        DirectiveSlots core=ClauseFrame.core(f);
        return core==f ? null : compile(core,a);
    }

    private static LocalPlan compile(DirectiveSlots f,String a) {
        LocalPlan p=bind(f,a);
        if (p==null || !DirectiveCoverage.full(f,a) || !DirectiveSafety.permitted(f,a)
                || !DirectiveSafety.direction(f.raw,p) || !TypedOrders.valid(f.raw,p,f.fast.lexicon)
                || !CommandEvidence.valid(f.raw,p.value)
                || p.value.startsWith("effect give ") && RequestQualifiers.forBow(f.raw)) return null;
        return p;
    }

    static LocalPlan bind(DirectiveSlots f,String action) {
        LocalPlan result=arguments(f,action);
        if (result!=null || "REMOTE".equals(action)) return result;
        DirectiveSlots core=DirectiveContext.core(f);
        return core==f ? null : arguments(core,action);
    }

    private static LocalPlan arguments(DirectiveSlots f,String action) {
        switch (action) {
            case "GIVE": return InventorySlots.give(f);
            case "SUMMON": return InventorySlots.summon(f);
            case "ENCHANT": return InventorySlots.enchant(f);
            case "XP_ADD_LEVELS": case "XP_ADD_POINTS": case "XP_SUB_LEVELS": case "XP_SUB_POINTS":
            case "XP_SET_LEVELS": case "XP_SET_POINTS": return PlayerSlots.experience(f,action);
            case "EFFECT": case "CURE": case "CLEAR_EFFECTS": return PlayerSlots.effects(f,action);
            case "TP_COORD": case "MOVE": case "TP_TO": case "TP_HERE": case "SPAWNPOINT":
                return PositionSlots.resolve(f,action);
            case "REMOTE": return null;
            default: return WorldSlots.resolve(f,action);
        }
    }
}

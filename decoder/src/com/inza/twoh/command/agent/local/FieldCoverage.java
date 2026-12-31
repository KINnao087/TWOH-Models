package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * Postconditions on the server ABI. These can only discard a plan. In
 * particular a vanilla give has one recipient and transfers newly created,
 * unmodified items. It can't pick a relative of a player, split a transfer,
 * configure a hatchling or perform a second action.
 */
final class FieldCoverage {
    private FieldCoverage() {}

    private static final Pattern ASSOCIATE = Pattern.compile(
            "(?i)[a-z0-9_]+的(?:朋友|队友|队长|同伴|搭档|伙伴|家人|兄弟|妹妹|弟弟|姐姐|哥哥|师傅|师父|徒弟|同学|宠物|同盟|邻居|队伍|小队|公会|搭子|手下)");
    private static final Pattern CONTAINER = Pattern.compile(
            "(?:放|塞|丢|摆|存|留)(?:到|入|回|往|去|在|进|到我|到我的|进我|进我的)?(?:箱子|储物箱|末影箱|木桶|盒子|潜影盒|漏斗|容器)");
    private static final Pattern OFFSET = Pattern.compile(
            "(?:的|往|向)(?:正|更|斜|左|右)?(?:上方|下方|前方|后方|左侧|右侧|正中间|身后|背后|头顶|脚下|面前)"
            + "|(?:朝向|偏移|相隔|隔着|间隔|错开|远处|屋里|家里|家的|住处|离线时|上线前|原来的|之前站|最后站)");
    // "tp A B" moves a player to another player. The referent of
    // "B's X" is normally not B, except for a co-location or apposition.
    private static final Pattern OWNED = Pattern.compile(
            "(?i)(?<![a-z0-9_])([a-z0-9_]{2,16})的(?!(?:当前|现在|此刻)?(?:坐标|位置|所在位置|所在地|身旁|身边|旁边)"
            + "|(?:那|这)?(?:个|位|名)?(?:玩家|人)(?!的)|(?:那|这)位(?!的))");
    // A give has no conditional recipient, refusal branch or redelivery.
    private static final Pattern ALTERNATIVE = Pattern.compile(
            "(?:否则|不然|万一|倘若|要是|如果|拒收|收不下|不肯收)[^,。!?;]{0,16}"
            + "(?:改给|再给|给我|给他|给她|给玩家|给[A-Za-z0-9_]|转给|退给|分给|转交|发给|退回|收回|还给)");
    private static final Pattern RELAY = Pattern.compile(
            "(?:给我|发我|送我|交给我|交给[a-zA-Z_])[^,。!?]{1,24}(?:再|随后|之后|然后)(?:转给|发给|分给|转交|交给|分发|送给|给他|给她)");
    private static final Pattern OTHER_RANK = Pattern.compile(
            "(?:战令|通行证|战斗等级|武器熟练|技能树|替身等级|职业等级|技能等级|药水等级|附魔等级|药水效果)"
            + "|(?:药效|状态|效果|伤害|装备|宝石|职业|技能)(?:的)?(?:等级|升|降|提|加|减)");
    private static final Pattern NUMERIC = Pattern.compile("[0-9零〇一二三四五六七八九十百千两俩仨]");
    private static final Pattern VISUAL = Pattern.compile(
            "(?:屏幕|画面|视野|图标|界面|右上角)(?:上|里|中|都|也)?(?:不|别|只|要|得|应|需)"
            + "|(?:别|不许|不要|不能|不让|只让|只给)[^,。!?]{1,10}(?:看到|显示|看见)(?:粒子|特效|图标)");
    // effect give has one boolean for particle visibility. It cannot
    // request the visuals without the status, nor schedule later changes.
    private static final Pattern VISUAL_ONLY = Pattern.compile(
            "(?:只|仅|单独|光)(?:想|需要|要|保留|留|给|看|播放|弄|做|显示){0,3}(?:对应的|这个|那个|它的)?(?:粒子|特效|图标)(?!也|和)");
    private static final Pattern VISUAL_PHASES = Pattern.compile(
            "(?:隐藏|关掉|关闭|显示|打开|开启|看见|看到|可见|不可见).{0,16}"
            + "(?:再|然后|随后|改为|改成|接着|又|之后|以后|秒后|分钟后).{0,8}"
            + "(?:隐藏|关掉|关闭|显示|打开|开启|看见|看到|可见|不可见)");
    private static final Pattern EGG = Pattern.compile("(?:刷怪|生成|孵化)蛋");
    private static final Pattern EGG_OPTION = Pattern.compile("孵出|孵出来|孵化成|生出|生出来|生出来的|生成时|出生时|自带|带有");
    private static final Pattern EXCLUDES_EGG = Pattern.compile(
            "(?:别|不要|不发|不想要|不用|不必|不是|没要)[^,。!?]{0,12}(?:刷怪|生成|孵化)蛋");

    // A name in a preservation clause is not the object of clear.
    // Bind the exclusion to that registry entry, not to the whole request:
    // removing a different, explicitly named effect can still be valid.
    private static final Pattern KEEP = Pattern.compile(
            "(?:保留|留下|留住|留着|只留|除了|除开|别动|别去掉|不要去掉|不用清|别清|不能清|不清除|不要移除)");
    private static final Pattern BEFORE = Pattern.compile(
            KEEP.pattern() + "(?:我|玩家|本人|P|身上|的|那个|这个|原有|原来|当前|一直|现有|已有|自带|和|跟|以及){0,7}$");
    private static final Pattern AFTER = Pattern.compile(
            "^(?:效果|药效|状态|这个|这一项|先|给我|要|记得|必须|继续|请|得|给他|你){0,4}" + KEEP.pattern());

    private static boolean protectedEffect(String text, String command, SlotLexicon lexicon) {
        if (!KEEP.matcher(text).find()) return false;
        SlotSequence seq = RecipientEvidence.read(text,lexicon);
        if (seq == null) return true;
        boolean clearAll = command.split(" ").length == 3;
        for (int i = 1; i <= seq.input.length(); i++) {
            SlotLexicon.Entry word = seq.entries[i];
            if (word == null || word.effect == null || !clearAll && !command.endsWith(":" + word.effect)) continue;
            if (BEFORE.matcher(seq.input.substring(0, i - 1)).find()
                    || AFTER.matcher(seq.input.substring(i)).find()) return true;
        }
        return false;
    }

    // A mode has an actor but no item or quantity. If every mention of
    // the proposed actor belongs to a measured inventory clause and a
    // different clause has the speaker as its actor, the name must not
    // migrate between those clauses. This cannot supply a new recipient.
    private static boolean displacedActor(String raw, String name, SlotLexicon lexicon) {
        if (name.startsWith("@")) return false;
        SlotSequence seq=RecipientEvidence.read(raw,lexicon);
        if (seq==null || seq.input.indexOf(',')<0) return false;
        boolean owner=false, speaker=false, item=false, number=false, target=false, self=false;
        for (int i=1;i<=seq.input.length()+1;i++) {
            if (i>seq.input.length() || seq.input.charAt(i-1)==',') {
                if (target && !(item && number)) return false;
                owner |= target;
                speaker |= self && !target;
                item=number=target=self=false;
                continue;
            }
            item |= seq.entries[i]!=null && seq.entries[i].item!=null;
            number |= seq.numbers[i]>=0;
            target |= name.equalsIgnoreCase(seq.words[i]);
            self |= seq.input.charAt(i-1)=='我';
        }
        return owner && speaker;
    }

    static boolean compatible(String raw, String text, LocalPlan plan, SlotLexicon lexicon) {
        boolean spawn = plan.kind == LocalPlan.Kind.SUMMON || plan.value.startsWith("summon ");
        boolean grant = plan.kind == LocalPlan.Kind.ARMOR || plan.value.startsWith("give ");
        if (grant && (ASSOCIATE.matcher(text).find() || RELAY.matcher(text).find()
                || CONTAINER.matcher(text).find() || ALTERNATIVE.matcher(text).find())) return false;
        // The catalog can have turned a mob alias plus a suffix into
        // a namespaced item ID. Its output still lacks entity properties.
        // Enforce the same coverage check for a literal and a derived egg.
        boolean egg = grant && plan.value.contains("_spawn_egg ");
        if ((grant || spawn) && (egg || EGG.matcher(text).find())) {
            boolean denied = EXCLUDES_EGG.matcher(text).find();
            if (spawn) return denied;
            if (!denied && !egg) return false;
            if (EGG_OPTION.matcher(text).find()) return false;
        }
        if (plan.kind != LocalPlan.Kind.SINGLE) return true;
        String c = plan.value;
        if (c.startsWith("gamemode ") && text.indexOf('我')>=0
                && displacedActor(raw,c.substring(c.lastIndexOf(' ')+1),lexicon)) return false;
        if (c.startsWith("effect ") && (VISUAL.matcher(text).find() || VISUAL_ONLY.matcher(text).find()
                || text.contains("粒子") && VISUAL_PHASES.matcher(text).find())) return false;
        if (c.startsWith("effect clear ") && protectedEffect(raw,c,lexicon)) return false;
        if (c.startsWith("experience ") && OTHER_RANK.matcher(text).find()) {
            // A motive in a separate clause (e.g. not enough levels to
            // enchant) is not the domain of the numeric operand.
            for (String part : text.split("[,。!?;]"))
                if (OTHER_RANK.matcher(part).find() && NUMERIC.matcher(part).find()) return false;
        }
        if (c.startsWith("tp ") && c.split(" ").length == 3) {
            if (OFFSET.matcher(text).find()) return false;
            String[] args = c.split(" ");
            java.util.regex.Matcher ref = OWNED.matcher(text);
            while (ref.find()) {
                String name = ref.group(1);
                if (name.equalsIgnoreCase(args[1]) || name.equalsIgnoreCase(args[2])) return false;
            }
        }
        if (c.startsWith("tp ") && c.contains(" @s") && c.split(" ").length == 3
                && !text.contains("我") && !text.contains("自己") && !text.contains("本人")) {
            // Source and destination are both explicit names. A one-player
            // interpretation would silently introduce the sender.
            SlotSequence phrases = RecipientEvidence.read(raw,lexicon);
            if (phrases == null) return false;
            String first = null;
            for (int i=1;i<=phrases.input.length();i++) {
                if (phrases.input.charAt(i-1) != 'P') continue;
                String token = phrases.words[i];
                if (token.equalsIgnoreCase("tp") || token.equalsIgnoreCase("teleport")) continue;
                if (first != null && !first.equalsIgnoreCase(token)) return false;
                first = token;
            }
        }
        return true;
    }
}

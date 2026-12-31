package com.inza.twoh.command.agent.local;

import java.io.IOException;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

/** GPU-trained joint parser and specialist readers for older or ambiguous requests. */
final class SpokenInterpreter {
    private static final Pattern DOUBTFUL = Pattern.compile(
            "我俩|我们俩|咱俩|俩人|俩玩家|他俩|她俩|好几|你们|(?:只|别|先|还|就|再|等|然后|顺便|接着|此外|另外|同时|就要|赶明|到时|才|后)(?:给|把|让|来|送|传|加|带|调|弄|设|开|关|换|改|切|打|降|杀|召|清|附|刷|拉|用|劈|做|执行|升|帮)|以后|的时候|不要|拒绝|之前|一下再|后再|才行|的话|别动|要是|假如|如果|不确定|继续刚才|这是|原话|你说|不如|教我|还想|撤销|我自己来|一起|自己做|我跟|我和|跟我|他们");
    private static final Pattern SAFE_PUNCTUATION = Pattern.compile("[\\p{IsHan}a-zA-Z0-9_~^ +.(),!?。:：=-]{1,100}");
    // An outer courtesy form is a wrapper, not an argument. Only strip
    // complete edge tokens, never a name, "给我", a clause or a time condition.
    private static final Pattern COURTESY = Pattern.compile(
            "^(?:(?:(?:能不能|可以|能)帮(?:我|忙)|麻烦(?:你|您|一下|下)?|劳烦你|请你|请|我希望你|我想让你|帮忙|帮个忙|劳驾|拜托|辛苦你|烦请|马上|立刻执行|立即生效|立即执行|立刻|立即|直接执行|当场执行|就现在|现在就|赶紧|快点|赶快|抓紧),? *){1,4}");
    private static final Pattern POLITE_QUESTION = Pattern.compile("^(?:能不能|可以|能)帮(?:我|忙)");
    private static final Pattern THANKS = Pattern.compile(
            "(?: *,?(?:非常感谢|感谢你|多谢了?|谢谢你|谢谢|谢啦|谢了|拜托了|有劳了|麻烦了|就行了|就可以了|就行|就好|当场执行|立刻执行|直接执行|立即执行|马上执行|现在执行|立刻生效|立即生效|吧|呀|啦|啊|呗|哈)){1,3}$");
    final SemanticModel.RoleReader parser;
    final SemanticModel.Network observer;
    final SemanticModel.Network binding;
    private final IntentModel fast;
    private final SemanticModel.Projection pointer;
    private final SemanticModel.Network context;
    final SemanticModel.Network outer;
    final SemanticModel.Network realization;
    private final char[] nounEdges;
    private final String[] nounEndings;
    private final EffectBoundary effectBoundary;
    private final long[] grantEdges;
    private final char[] articleUnits;
    final String[] stockContexts;
    final SemanticModel.Network scope;
    final char[] topicEdges;
    final SemanticModel.ContextReaders scenes;
    private final SemanticModel.Network intent, frame, verifier, slots, directives, surface, spans, roles, approval, commitment;

    // A known word can be a fragment of a longer, unknown object. Check
    // the two nearest contiguous Han characters on each side, not the
    // entire request. Typed names, numbers and punctuation stop the scan.
    private boolean novelEdge(String input, int offset, int direction) {
        for (int n = 0; n < 2 && offset >= 0 && offset < input.length(); n++, offset += direction) {
            char c = input.charAt(offset);
            if (!Character.isIdeographic(c)) break;
            if (!parser.seen(c)) return true;
        }
        return false;
    }

    // The longest complete registry alias wins. A new compound may have
    // a known prefix but no local ID. Giving just the prefix would change
    // the object being requested. Only decline: never guess an alternative.
    private boolean isFragment(String request, String id) {
        if (nounEndings == null) return false;
        String text = java.text.Normalizer.normalize(request,java.text.Normalizer.Form.NFKC).replace(" ","");
        for (int pos = 0; pos < text.length();) {
            if (!Character.isIdeographic(text.charAt(pos))) { pos++; continue; }
            int end = fast.lexicon.longest(text,pos);
            if (end == pos) { pos++; continue; }
            SlotLexicon.Entry term = fast.lexicon.byId(text.substring(pos,end));
            if (term != null && id.equals(term.item)) {
                for (int stop = end+1; stop <= Math.min(text.length(),end+8); stop++) {
                    if (!Character.isIdeographic(text.charAt(stop-1))) break;
                    if (Arrays.binarySearch(nounEndings,text.substring(end,stop)) >= 0) return true;
                }
            }
            pos = end;
        }
        return false;
    }

    // If a measured object is far from its amount, an ordinary word
    // in a different clause may also have a registry entry. Require a
    // supported left boundary for the literal item. An implicit amount
    // or a computed stack size has no direct attachment to check.
    private boolean detached(SlotSequence s, int item, String amount) {
        if (ClauseEvidence.incidental(this,s,item,amount)) return true;
        if (grantEdges == null || item < 4) return false;
        char last = s.input.charAt(item-2);
        if (!Character.isIdeographic(last)) return false;
        long pair = ((long)s.input.charAt(item-3) << 16) | last;
        if (Arrays.binarySearch(grantEdges, pair) >= 0 || Arrays.binarySearch(grantEdges, (long)last) >= 0)
            return false;
        boolean literal = false;
        for (int i = 1; i <= s.input.length(); i++) {
            if (s.numbers[i] <= 0 || !amount.equals(Integer.toString(s.numbers[i]))) continue;
            if (item - i <= 2) return false;
            // A discourse article elsewhere does not by itself override
            // a supported singular classifier on the noun.
            if (s.input.charAt(i-1) == 'U' && Arrays.binarySearch(articleUnits,last) >= 0) return false;
            literal = true;
        }
        return literal;
    }

    boolean grounded(String text, LocalPlan plan) {
        if (nounEdges == null || parser == null || plan == null) return true;
        if (realization != null && realization.actions.length == 13
                && plan.kind == LocalPlan.Kind.SINGLE && plan.value.startsWith("tp ") && plan.value.contains(" ~"))
            return MotionPhrase.entire(text,RecipientEvidence.read(text,fast.lexicon),this);
        String id;
        char type;
        if (plan.kind == LocalPlan.Kind.SUMMON) {
            id = plan.value;
            type = 'M';
        } else if (plan.kind == LocalPlan.Kind.SINGLE) {
            String[] words = plan.value.split(" ");
            type = words[0].equals("summon") ? 'M' : words[0].equals("give") ? 'I'
                    : words[0].equals("effect") ? 'S' : words[0].equals("enchant") ? 'H' : 0;
            if (type == 0) return true;
            int slot = type == 'M' ? 1 : type == 'S' ? 3 : 2;
            if (slot >= words.length || !words[slot].startsWith("minecraft:")) return true;
            id = words[slot].substring(10);
        } else return true;
        if (type == 'I' && isFragment(text,id)) return false;
        SlotSequence sequence = SlotSequence.tokenize(text, fast.lexicon);
        if (sequence == null) return true;
        boolean mentioned = false, clear = false;
        for (int i = 1; i <= sequence.input.length(); i++) {
            SlotLexicon.Entry e = sequence.entries[i];
            if (e == null || !id.equals(type == 'M' ? e.mob : type == 'I' ? e.item
                    : type == 'S' ? e.effect : e.enchant)) continue;
            mentioned = true;
            if (type == 'I' && detached(sequence,i,plan.value.substring(plan.value.lastIndexOf(' ') + 1))) continue;
            if (type == 'S' && effectBoundary != null && !sequence.words[i].startsWith("minecraft:")
                    && !effectBoundary.consistent(sequence.input,i)) continue;
            if (type == 'M' && i > 1) {
                char prev = sequence.input.charAt(i - 2);
                if (Character.isIdeographic(prev) && Arrays.binarySearch(nounEdges, prev) < 0) return false;
            }
            if (!novelEdge(sequence.input, i - 2, -1) && !novelEdge(sequence.input, i, 1)) clear = true;
        }
        // Coordinates, technical IDs and derived inventory objects can
        // be supported by their own compilers without a surface alias.
        return !mentioned || clear;
    }

    static SpokenInterpreter load(IntentModel fast) {
        if (fast == null) return null;
        try {
            return new SpokenInterpreter(fast, SemanticModel.read(
                    ModelFiles.open(SemanticModel.RESOURCE)));
        } catch (IOException | RuntimeException failure) {
            Logger.getLogger("TWOH").log(Level.WARNING, "Spoken model unavailable; retaining primary router.", failure);
            return null;
        }
    }

    private SpokenInterpreter(IntentModel fast, SemanticModel students) throws IOException {
        this.fast = fast;
        parser = students.roles;
        observer = students.observer;
        binding = students.binding;
        pointer=students.projection;
        outer = students.outer;
        realization = students.realization;
        nounEdges = students.nounEdges;
        nounEndings = students.nounEndings;
        effectBoundary = students.effectBoundary;
        grantEdges = students.grantEdges;
        articleUnits = students.articleUnits;
        stockContexts = students.stockContexts;
        scope = students.scope;
        topicEdges = students.topicEdges;
        scenes = students.scenes;
        context=students.networks.length==11 ? students.networks[10] : null;
        if (context!=null && (context.actions.length!=2 || !"DIRECT".equals(context.actions[1])))
            throw new IOException("incompatible context vocabulary");
        if ((students.networks.length < 2 || students.networks.length > 11) || students.networks[1].actions.length != 2
                || !"ASIDE".equals(students.networks[1].actions[1])) throw new IOException("spoken heads");
        Set<String> labels = new HashSet<>(Arrays.asList(fast.actions));
        labels.add("REMOTE");
        if (labels.size() != students.networks[0].actions.length
                || !labels.equals(new HashSet<>(Arrays.asList(students.networks[0].actions))))
            throw new IOException("incompatible spoken vocabulary");
        intent = students.networks[0];
        frame = students.networks[1];
        verifier = students.networks.length >= 3 ? students.networks[2] : null;
        if (verifier != null && !Arrays.equals(intent.actions, verifier.actions))
            throw new IOException("incompatible verification vocabulary");
        slots = students.networks.length >= 4 ? students.networks[3] : null;
        if (slots != null && !GroundedSlots.compatible(slots.actions))
            throw new IOException("incompatible operand vocabulary");
        directives = students.networks.length >= 5 ? students.networks[4] : null;
        surface = students.networks.length >= 6 ? students.networks[5] : null;
        spans = students.networks.length >= 7 ? students.networks[6] : null;
        roles = students.networks.length >= 8 ? students.networks[7] : null;
        approval = students.networks.length >= 9 ? students.networks[8] : null;
        commitment = students.networks.length >= 10 ? students.networks[9] : null;
        if (commitment != null && !DirectiveModel.compatible(commitment.actions))
            throw new IOException("incompatible commitment vocabulary");
        if (approval != null && !ApprovalEnvelope.compatible(approval.actions))
            throw new IOException("incompatible approval vocabulary");
        if (roles != null && !ClauseRoles.compatible(roles.actions))
            throw new IOException("incompatible clause roles");
        if (spans != null && !DirectiveSpan.compatible(spans.actions))
            throw new IOException("incompatible boundary vocabulary");
        if (directives != null && (!DirectiveModel.compatible(directives.actions)
                || surface != null && !DirectiveModel.compatible(surface.actions)))
            throw new IOException("incompatible directive vocabulary");
    }

    // Boundary prediction alone is not permission to act. Used only
    // for comparing an already specified whole clause, never slicing.
    boolean locates(String raw, String body, String action) {
        CommandSpan span = CommandSpan.read(raw,pointer);
        return span != null && !span.before.isEmpty() && span.after.isEmpty()
                && span.body.equals(body) && span.wholeSlots(fast.lexicon)
                && ClauseEvidence.strong(span.intent,action,.90f);
    }

    CommandSpan learnedSpan(String raw) {
        CommandSpan span = CommandSpan.read(raw,pointer);
        return span != null && span.wholeSlots(fast.lexicon) && FrameConsent.supports(raw,span,context,pointer)
                ? span : null;
    }

    CommandSpan confirmedBoundary(String text) {
        if (outer == null) return null;
        CommandSpan span = CommandSpan.read(text,pointer);
        return span != null && span.wholeSlots(fast.lexicon)
                && FrameConsent.additional(text,span,outer,context,pointer) ? span : null;
    }

    boolean confirmedContext(String view) {
        SemanticModel.Prediction p = context == null ? null : context.predict(view);
        return p != null && p.unknown <= 1 && p.accepts(.96f);
    }

    boolean hasCommitment() {
        return commitment!=null;
    }

    SemanticModel.Prediction interpretation(String raw) {
        return JointIntent.read(commitment,raw);
    }

    boolean recognizes(String raw,LocalPlan p) {
        return JointIntent.accepts(interpretation(raw),p,.66f)
                || JointIntent.accepts(JointIntent.read(surface,raw),p,.84f);
    }

    CommandSpan instruction(String raw, boolean withheld) {
        if(withheld && context==null)return null;
        CommandSpan v=CommandSpan.read(raw,pointer);
        if(v==null || v.body.length()<3 || !v.wholeSlots(fast.lexicon))return null;
        if(!withheld) {
            if(ContextLicense.accepts(v))return v;
            if(v!=null && v.intent.accepts(.91f) && ContextLicense.accepts(v,true)
                    && v.confirmed(raw,pointer))return v;
        }
        return FrameConsent.agrees(raw,v,context,pointer) ? v:null;
    }

    boolean supported(CommandSpan v, LocalPlan plan) {
        return JointIntent.accepts(v.intent,plan,.85f)
                && (JointIntent.accepts(JointIntent.read(commitment,v.body),plan,.57f)
                || JointIntent.accepts(JointIntent.read(surface,v.body),plan,.82f));
    }

    boolean consistent(String raw, String core, LocalPlan plan) {
        SemanticModel.Prediction a=JointIntent.read(commitment,raw);
        if (!JointIntent.accepts(a,plan,.81f)) return false;
        return JointIntent.accepts(JointIntent.read(commitment,core),plan,.57f)
                || JointIntent.accepts(JointIntent.read(surface,core),plan,.82f);
    }

    boolean permits(String raw, String core, LocalPlan plan) {
        if (commitment==null) return false;
        SemanticModel.Prediction p=JointIntent.read(commitment,raw);
        if (JointIntent.accepts(p,plan,.68f))return true;
        return p!=null && !p.accepts(.4f) && p.unknown<=6
                && JointIntent.accepts(JointIntent.read(commitment,core),plan,.86f)
                && ApprovalEnvelope.supported(raw,core,approval);
    }

    String confirmedCommand(String request) {
        return ApprovalEnvelope.extract(request,approval);
    }

    LocalPlan completeDirective(String request) {
        if (directives==null) return null;
        LocalPlan exact=DirectiveModel.resolve(request,fast,directives,surface,spans);
        if (exact!=null || request==null) return exact;
        String raw=Normalizer.normalize(request,Normalizer.Form.NFKC).trim();
        String rewritten=DirectiveSyntax.rewrite(raw);
        if (!raw.equals(rewritten)) exact=DirectiveModel.resolve(rewritten,fast,directives,surface,spans);
        return exact!=null || roles==null ? exact : ClauseRoles.resolve(raw,fast,directives,surface,spans,roles);
    }

    LocalPlan completeSlots(String request) {
        return slots == null ? null : GroundedSlots.plan(request, fast, slots);
    }

    LocalPlan verifyRequest(String request) {
        return verifier == null ? null : VerifiedRequest.plan(request, fast, intent, verifier);
    }

    LocalPlan resolveSlots(String request) {
        return SlotAgreement.resolve(request, fast, intent);
    }

    LocalPlan plan(String request) {
        String text = Normalizer.normalize(request, Normalizer.Form.NFKC).trim();
        if (text.contains("/kill")) text = text.replace("用 /kill ", "用击杀").replace("用/kill ", "用击杀");
        text = text.replace('、', ',');
        if (!SAFE_PUNCTUATION.matcher(text).matches()) return null;
        int end = text.length();
        while (end > 0 && " 。!".indexOf(text.charAt(end - 1)) >= 0) end--;
        text = text.substring(0, end);
        if (text.isEmpty()) return null;
        // A sentence break may separate an aside, but is never permission to
        // ignore a second instruction. Both sides still go through the frame checks.
        if (text.indexOf('。') >= 0 || text.indexOf('!') >= 0) {
            text = text.replace('。', ',').replace('!', ',');
            if (RequestIntegrity.blocked(text)) return null;
        }
        boolean polite = POLITE_QUESTION.matcher(text).find();
        if (text.endsWith("吗?") && polite) text = text.substring(0, text.length() - 1);
        LocalPlan found = resolve(text);
        if (found != null) return found;
        String inner = COURTESY.matcher(text).replaceFirst("");
        if (inner.endsWith("吗") && polite) {
            inner = inner.substring(0, inner.length() - 1);
        }
        inner = THANKS.matcher(inner).replaceFirst("").trim();
        if (inner.length() < 2 || inner.equals(text) || RequestIntegrity.blocked(inner)
                || RequestIntegrity.reportsAction(inner)) return null;
        // No recursion: the inner request is evaluated exactly once.
        found = LocalInterpreter.primary(inner);
        if (found == null) found = resolve(inner);
        return found != null && found.kind != LocalPlan.Kind.NOTICE ? found : null;
    }

    private LocalPlan resolve(String text) {
        LocalPlan action = propose(text);
        if (action != null) return action;
        int comma = text.indexOf(',');
        if (comma < 0) {
            // A single space can separate two clauses, but is also routinely
            // used between names, numbers and coordinates. Require independent
            // frame and intent agreement on this weaker boundary.
            int space = text.indexOf(' ');
            if (space < 3 || space + 3 > text.length() || space != text.lastIndexOf(' ')) return null;
            String left = text.substring(0, space), right = text.substring(space + 1);
            if (!SpokenScope.isAside(left, frame) || SpokenScope.isAside(right, frame)
                    || !agrees(left + "," + right, right)) return null;
            text = left + "," + right;
            comma = space;
        }
        if (comma < 2 || comma != text.lastIndexOf(',') || comma + 2 >= text.length()) return null;
        String lhs = text.substring(0, comma).trim(), rhs = text.substring(comma + 1).trim();
        boolean before = SpokenScope.isAside(lhs, frame), after = SpokenScope.isAside(rhs, frame);
        boolean crossCheck = !before && !after;
        if (crossCheck) {
            // A less familiar anecdote needs agreement of BOTH trained networks:
            // one on the clause role, the other on intent with and without that clause.
            before = SpokenScope.potentialAside(lhs, frame);
            after = SpokenScope.potentialAside(rhs, frame);
            if (!before && !after) {
                before = SpokenScope.conversation(lhs, frame);
                after = SpokenScope.conversation(rhs, frame);
            }
            if (!before && !after) {
                before = SpokenScope.personal(lhs, frame);
                after = SpokenScope.personal(rhs, frame);
            }
            if (!before && !after) {
                before = SpokenScope.event(lhs, rhs, frame, fast);
                after = SpokenScope.event(rhs, lhs, frame, fast);
            }
            if (!before && !after) {
                before = SpokenScope.picture(lhs, rhs, frame, fast);
                after = SpokenScope.picture(rhs, lhs, frame, fast);
            }
            if (!before && !after) {
                before = SpokenScope.observation(lhs, frame, fast);
                after = SpokenScope.observation(rhs, frame, fast);
            }
        }
        if (before == after) return null;
        String core = before ? rhs : lhs;
        String clause = core.replaceFirst("^(?:现在就|就现在|我现在就要|麻烦马上|现在请你|请你现在|现在就请你|这次请你|马上就|这就|请立刻|赶紧|马上|立即|直接)", "");
        if (DOUBTFUL.matcher(clause).find() || RequestIntegrity.blocked(core) || RequestIntegrity.reportsAction(core)) return null;
        if (crossCheck && !agrees(text, core)) return null;
        LocalPlan plan = LocalInterpreter.primary(core);
        if (plan == null) plan = propose(core);
        if (plan == null && !core.equals(clause) && !RequestIntegrity.blocked(clause) && !RequestIntegrity.reportsAction(clause)) {
            plan = LocalInterpreter.primary(clause);
            if (plan == null) plan = propose(clause);
        }
        return plan == null || plan.kind == LocalPlan.Kind.NOTICE ? null : plan;
    }

    private boolean agrees(String text, String core) {
        Utterance entire = Utterance.scan(text, fast.lexicon), clause = Utterance.scan(core, fast.lexicon);
        if (entire == null || clause == null || entire.player != null && !entire.player.equals(clause.player)) return false;
        SemanticModel.Prediction a = intent.predict(entire.modelInput()), b = intent.predict(clause.modelInput());
        return a != null && b != null && a.accepts(.72f) && b.accepts(.72f) && a.action.equals(b.action);
    }

    private LocalPlan propose(String text) {
        if (RequestIntegrity.reportsAction(text)) return null;
        String alt = SpokenInput.alternate(text);
        String spread = DistributedStrikes.normalize(alt);
        if (!spread.equals(alt)) {
            // This pass can only yield a bounded storm. A failed rewrite must
            // not accidentally become a different intent, target or command.
            Utterance typed = Utterance.scan(spread, fast.lexicon);
            if (typed != null && !typed.ambiguous && typed.player == null && typed.position == null
                    && typed.subject == null && typed.amounts.size() >= 2 && !RequestIntegrity.blocked(spread)) {
                SemanticModel.Prediction d = intent.predict(typed.modelInput());
                if (d != null && "LIGHTNING".equals(d.action) && d.accepts(.20f)) {
                    LocalPlan disk = SpokenTargets.disk(typed);
                    if (disk != null) return disk;
                }
            }
        }
        String phrasing = ItemPhrasing.normalize(alt, fast.lexicon);
        if (phrasing == null) return null;
        Utterance u = Utterance.scan(phrasing, fast.lexicon);
        if (u == null || u.ambiguous || Targeting.has(text, "我俩", "我们俩", "咱俩", "他俩", "她俩")) return null;
        SemanticModel.Prediction p = intent.predict(u.modelInput());
        if (p == null) return null;
        if (!p.accepts(.20f)) {
            String first = fast.decide(fast.scores(u));
            if ("LIGHTNING".equals(first) && u.player == null && u.position == null
                    && u.amounts.size() == 2 && p.unknown <= 1 && Targeting.has(u.text, "随机", "随机选")
                    && Targeting.has(u.text, "周围", "附近", "半径", "方圆") && Targeting.has(u.text, "点", "位置", "地方")
                    && Targeting.has(u.text, "雷", "闪电") && !DOUBTFUL.matcher(text).find())
                return SpokenTargets.disk(u);
            if (!p.accepts(.08f) || !p.action.equals(first)) return null;
        }
        if (p.accepts(.42f)) {
            LocalPlan order = PlayerOrder.decode(u, p.action);
            if (order == null) order = SpokenAmounts.decode(u, p.action);
            if (order == null) order = SpokenLocation.decode(u, p.action);
            if (order != null) return order;
        }
        if ("KILL".equals(p.action)) return SpokenTargets.named(u);
        if ("KILL_MOB".equals(p.action)) return SpokenTargets.mob(u);
        if ("LIGHTNING".equals(p.action) && u.player == null && u.amounts.size() > 1)
            return SpokenTargets.disk(u);
        LocalPlan anchored = SpokenBindings.decode(u, p.action, fast);
        if (anchored != null) return anchored;
        if (p.accepts(.82f) && p.unknown <= 1 && SpokenOrder.permits(u, p.action)) {
            // A licensed paraphrase may be missing from the old bigram table.
            // Keep all existing checks on direction, type, unit, scope and bounds.
            return LocalInterpreter.checked(u, p.action, true);
        }
        if (p.unknown == 0 && p.accepts(.985f)
                && (SpokenOrder.direct(u, p.action) || SpokenOrder.consensus(u, p.action, fast))) {
            LocalPlan direct = LocalInterpreter.checked(u, p.action, true);
            if (direct != null) return direct;
        }
        if (DOUBTFUL.matcher(text).find() || text.contains(",") || text.contains("!") || text.contains("(") || text.contains(")") || p.unknown != 0) return null;
        if (u.position != null && Targeting.has(text, "分钟", "小时", "钟头", "秒", "游戏日", "点半", "一轮", "一次一")) return null;
        if (!p.accepts(.92f) || !p.action.equals(fast.decide(fast.scores(u)))) return null;
        return LocalInterpreter.checked(u, p.action, false);
    }
}

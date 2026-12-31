package com.inza.twoh.command.agent.local;

import java.util.Arrays;
import com.inza.twoh.command.agent.local.SemanticModel.Committee.Scope;

/**
 * Describe whole-utterance hypotheses for the learned selector. Neither the
 * selector nor these features have access to item IDs, player spellings,
 * numerical values or the words of an individual training example.
 *
 * One family was trained on general requests; the other also saw paired
 * corrections, background participants, and non-executable speech. Both
 * assess the SAME proposed bindings. Only a compiled frame can be scored.
 */
final class ContextVotes {
    final LearnedCommand plain, scene;
    final LocalPlan primary, secondary;
    private final SemanticModel.ContextReaders readers;
    private final SpokenInterpreter heads;
    private final SemanticModel.Prediction original, literal, aspect, intro, speech;
    private final SemanticModel.Prediction[] neutral = new SemanticModel.Prediction[2];
    private final String text;
    private final IntentModel model;
    private final LocalPlan current;
    private final boolean withheld, reported, veto, pending;
    private final int[] spares = new int[3];

    private ContextVotes(String text, IntentModel model, SpokenInterpreter heads, NeuralOrder first,
                         LocalPlan current, LearnedCommand second, SemanticModel.Prediction raw) {
        this.text = text;
        this.model = model;
        this.heads = heads;
        this.current = current;
        readers = heads.scenes;
        plain = first.roles;
        scene = second;
        original = first.literalVote();
        literal = raw;
        primary = plain.compile();
        secondary = scene.compile();
        aspect = ClauseEvidence.aspect(heads,plain.tokens);
        intro = ClauseEvidence.introduction(heads,plain.tokens);
        speech = heads.realization.predict(plain.tokens.input.replace('B','O').replace('I','O').replace('M','O'));
        withheld = RequestQualifiers.unsupported(text.replace(" ",""));
        reported = RequestIntegrity.reportsAction(text);
        veto = RequestIntegrity.blocked(text);
        pending = FrameConsent.pending(text);
    }

    static ContextVotes read(String text, IntentModel model, SpokenInterpreter heads,
                             NeuralOrder first, LocalPlan current) {
        if (first == null || heads == null || heads.scenes == null) return null;
        SemanticModel.ContextReaders readers = heads.scenes;
        LearnedCommand next = LearnedCommand.predict(text, model.lexicon, readers.parser);
        if (next == null || !next.encoded.equals(first.roles.encoded)) return null;
        SemanticModel.Prediction raw = JointIntent.read(readers.literal, text);
        return raw == null ? null : new ContextVotes(text,model,heads,first,current,next,raw);
    }

    // Reject a pair which mixes the noun of one offer with the
    // quantity of another. Both neural readings must predict the same
    // operation; only an intact argument pair can be considered.
    LocalPlan ratified() {
        if (!hasScope() || !ArgumentScope.competing(plain.tokens) || !ArgumentScope.active(plain.tokens)
                || withheld || reported || pending || veto || ExecutionScope.blocked(text)
                || SpeechCommitment.withheld(text) || jointDecline()
                || !(scope(Scope.DIRECT)>.85f && audible("SUMMON")>.80f
                     || scope(Scope.DIRECT)>.20f && audible("SUMMON")>.995f)) return null;
        ReviewEncoder.Scores a=firstReading();
        LearnedCommand x=plain.decoded(heads.parser,a);
        if (x==null || !"SUMMON".equals(x.operation)) return null;
        ReviewEncoder.Scores b=secondReading();
        LearnedCommand y=plain.decoded(heads.parser,b);
        if (y==null || !x.operation.equals(y.operation)) return null;
        int label=x.reading.intent.choice;
        if (a.direct*a.action[label]<=.85f || b.direct*b.action[label]<=.85f) return null;
        LocalPlan p=approved(x,a,b);
        if (p==null) p=approved(y,b,a);
        return p!=null && verified(p) ? p : null;
    }

    private LocalPlan approved(LearnedCommand f, ReviewEncoder.Scores a, ReviewEncoder.Scores b) {
        float score=a.support(f);
        if (score<=.60f || b.support(f)<=.10f && score<=.95f) return null;
        LocalPlan p=f.compile();
        return p!=null && ArgumentScope.chosen(f,p) ? p : null;
    }

    // A verifier may correct the direction of a single status change,
    // never its subject, recipient, duration, amplifier or set size.
    LocalPlan removal() {
        if (current==null || !hasScope() || current.kind!=LocalPlan.Kind.SINGLE
                || !current.value.startsWith("effect give ") || !current.value.endsWith(" 30 0")) return null;
        boolean self=current.value.startsWith("effect give @s ");
        if (scope(self ? Scope.ONE : Scope.ONE_TO)<=.97f || audible("CURE")<=.95f) return null;
        ReviewEncoder.Scores a=firstReading();
        LearnedCommand f=plain.decoded(heads.parser,a);
        if (f==null || !"CURE".equals(f.operation) || a.support(f)<=.95f) return null;
        LocalPlan p=f.compile();
        if (p==null || !p.value.startsWith("effect clear ")
                || !current.value.equals("effect give "+p.value.substring(13)+" 30 0")
                || !licensed(f,p,false)) return null;
        ReviewEncoder.Scores b=secondReading();
        return b!=null && b.support(f)>.95f ? p : null;
    }

    // For a transcript without punctuation, check the speaker boundary
    // independently instead of treating the first account as the subject.
    // No object or amount may be dropped or moved across this boundary.
    LocalPlan subject() {
        if (!hasScope() || current==null || current.kind!=LocalPlan.Kind.SINGLE
                || current.value.contains("@") || !(current.value.startsWith("gamemode ")
                    || current.value.startsWith("effect give ") || current.value.startsWith("experience ")
                    || current.value.startsWith("give "))) return current;
        String seq=plain.tokens.input;
        int person=seq.indexOf('P'),speaker=seq.lastIndexOf('我');
        if (person<0 || speaker<person+2 || seq.lastIndexOf('P')!=person || speaker+2>=seq.length()
                || seq.indexOf('他',speaker)>=0 || seq.indexOf('她',speaker)>=0) return current;
        ReviewEncoder.Scores slow=secondReading();
        LearnedCommand f=plain.decoded(heads.parser,slow);
        if (f==null) {
            if (slow!=null && slow.decline()>.5f && scope(Scope.REMOTE)>.95f) {
                ReviewEncoder.Scores relative=firstReading();
                ReviewEncoder.Scores words=surface();
                if (relative!=null && relative.decline()>.90f && words!=null && words.decline()>.5f)
                    return null;
            }
            return current;
        }
        if (f.reading.index[2]!=0) return current;
        LocalPlan self=f.compile();
        if (!SceneChoice.sameExceptOwner(current,f,self)) return current;
        int start=speaker;
        if ("帮给替让".indexOf(seq.charAt(start-1))>=0) start--;
        float intent=audible(f.operation);
        ReviewEncoder.Scores fast=firstReading();
        boolean corroborated=fast!=null && fast.support(f)>.50f;
        // The two encoders may agree on a complete self-directed
        // alternative even when either minimum pointer score is low.
        // Check exact joint decoding before considering that alternative.
        LearnedCommand alt=corroborated ? plain.decoded(heads.parser,fast) : null;
        boolean joint=start<speaker && alt!=null && scope(Scope.SELF)>.60f
                && LocalInterpreter.identical(self,alt.compile());
        if (!joint && slow.support(f)<=.65f) return current;
        boolean explicit=start<speaker && (scope(Scope.SELF)>.80f || intent>.98f);
        if (!joint && !explicit && (intent<=.8f || scope(Scope.NAMED)>.20f || !corroborated)) return current;
        StringBuilder body=new StringBuilder();
        for(int i=start+1;i<=seq.length();i++) body.append(plain.tokens.words[i]);
        if (!LocalInterpreter.sameInstruction(body.toString(),self)) return corroborated || scope(Scope.SELF)>.90f ? null : current;
        // Even if an isolated first-person instruction is clear, a
        // non-request or a disputed binding must NOT affect a bystander.
        if (!licensed(f,self,true)) return null;
        if (joint && intent>.30f && slow.support(f)>.15f
                && Math.max(slow.support(f),fast.support(f))>.60f) return self;
        if (intent<=.8f || !corroborated &&
                !(explicit && slow.support(f)>.90f && intent>.99f && scope(Scope.SELF)>.50f)) return null;
        if (slow.support(f)>.90f || start<speaker && scope(Scope.SELF)>.8f) {
            if (scope(Scope.SELF)>.75f || intent>.98f && scope(Scope.REMOTE)<.75f) return self;
        }
        return null;
    }

    // A previously compiled plan may come from a legacy grammar. In this
    // case there need not be a frame for the selector. Require agreement
    // from the readers of the entire utterance before treating a valid
    // plan as reported speech rather than a new instruction.
    boolean jointDecline() {
        float p = plain.reading.intent.support("REMOTE"), q = scene.reading.intent.support("REMOTE");
        float u = original.support("REMOTE"), v = literal.support("REMOTE");
        boolean unanimous = p > .5f && q > .5f && u + v >= 1.4f;
        // An observation about an inventory or status may still compile
        // into a valid plan. A dedicated speech-act rejection can also
        // corroborate the surface readers when one typed view is unsure.
        boolean report = p > .70f && Math.min(u,v) > .90f
                && (rejects(aspect,"UNASKED") || rejects(intro,"UNASKED") || rejects(speech,"DECLINE"));
        if (!unanimous && !report) return false;
        SemanticModel.Prediction a = BindingReader.review(heads.binding,plain.encoded,0,null);
        SemanticModel.Prediction b = BindingReader.review(readers.binding,scene.encoded,0,null);
        return a != null && b != null && Math.min(a.support("REMOTE"),b.support("REMOTE")) >= (report ? .35f : .8f);
    }

    private static void vote(float[] x, int index, SemanticModel.Prediction p, String label) {
        x[index]=p==null ? 0f : p.support(label);
        x[index+1]=p==null ? .5f : p.direct;
    }

    // A specialist can assemble a valid command from a description, e.g. a
    // report about mobs the player has just seen. Test the speech act separately.
    private ReviewEncoder.Scores first, second;
    ReviewEncoder.Scores firstReading() {
        if (first == null && readers.review != null) first = readers.review.relative.predict(plain.encoded);
        return first;
    }
    ReviewEncoder.Scores secondReading() {
        if (second == null && readers.review != null) second = readers.review.absolute.predict(plain.encoded);
        return second;
    }

    private ReviewEncoder.Scores hearing;
    private ReviewEncoder.Scores surface() {
        SemanticModel.Committee jury = readers.review;
        if (jury==null || jury.literal==null) return null;
        if (hearing==null) {
            String norm=java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFKC);
            hearing=jury.literal.predict(DirectiveModel.boundaryView(norm,readers.literal.tracksAliases()));
        }
        return hearing;
    }

    float audible(String operation) {
        ReviewEncoder.Scores v=surface();
        if (v==null) return 0f;
        String family=group(operation);
        for (int i=1;i<heads.observer.actions.length;i++)
            if (family.equals(heads.observer.actions[i])) return v.action[i]*v.direct;
        return 0f;
    }

    private ReviewEncoder.Scores extent;
    boolean hasScope() { return readers.review!=null && readers.review.whole!=null; }

    float scope(Scope category) {
        if (!hasScope()) return 0f;
        if (extent==null) extent=readers.review.whole.predict(plain.encoded);
        if (extent==null) return 0f;
        return category==Scope.REMOTE ? extent.decline() : extent.direct*extent.action[category.ordinal()];
    }

    // A mention of an effect may be an example of the set, not the
    // ID to erase. The whole-utterance and literal readers must support
    // a clearing request. The Java verifier still requires a universal
    // quantifier for a broader operation, never an exception or filter.
    LocalPlan effectSet() {
        if (!hasScope() || current!=null && (current.kind!=LocalPlan.Kind.SINGLE
                || !current.value.startsWith("effect clear "))) return null;
        SlotSequence seq=plain.tokens;
        int who=0, effect=0;
        for(int i=1;i<=seq.input.length();i++) {
            char c=seq.input.charAt(i-1);
            if (c=='P') {
                if (who!=0 && !seq.words[i].equals(seq.words[who])) return null;
                who=i;
            } else if (seq.entries[i]!=null) {
                String id=seq.entries[i].effect;
                if (id!=null) {
                    if (effect!=0 && !id.equals(seq.entries[effect].effect)) return null;
                    effect=i;
                } else if (!"药水".equals(seq.words[i]) ||
                        !seq.input.startsWith("效果",i) && !seq.input.startsWith("状态",i)) return null;
            } else if (c=='N' || c=='K') return null;
        }
        // Clearing the speaker's current status is not cancelling a
        // previous directive. Restore the actual scope only if a complete
        // clause can be parsed on its own to the exact same plan.
        int end=seq.input.length()-(seq.input.endsWith(",") ? 2 : 1);
        int sep=seq.input.lastIndexOf(',',end);
        boolean explicit=effect>sep+1 && who>0 && who<=sep
                && ArgumentScope.speaker(seq.input.substring(sep+1));
        if (effect==0 || withheld || reported || veto || pending && !explicit || ExecutionScope.blocked(text)
                || SpeechCommitment.withheld(text)) return null;
        if (explicit) {
            LocalPlan self=plain.clearFrame(0,effect);
            StringBuilder fragment=new StringBuilder(),prefix=new StringBuilder();
            for (int i=1;i<=seq.input.length();i++) (i<=sep ? prefix : fragment).append(seq.words[i]);
            if (self!=null && !FrameConsent.pending(prefix.toString())
                    && scope(Scope.ONE)>.85f && audible("CURE")>.75f
                    && verified(self) && LocalInterpreter.sameInstruction(fragment.toString(),self)) {
                ReviewEncoder.Scores fast=firstReading();
                LearnedCommand f=fast==null ? null : plain.decoded(heads.parser,fast);
                if (f!=null && fast.support(f)>.70f && LocalInterpreter.identical(self,f.compile())) return self;
                ReviewEncoder.Scores slow=secondReading();
                f=slow==null ? null : plain.decoded(heads.parser,slow);
                if (f!=null && slow.support(f)>.85f && LocalInterpreter.identical(self,f.compile())) return self;
            }
            return null;
        }
        boolean all=scope(who==0 ? Scope.ALL : Scope.ALL_TO)>.90f;
        if (!all && scope(who==0 ? Scope.ONE : Scope.ONE_TO)<=.99f) return null;
        String operation=all ? "CLEAR_EFFECTS" : "CURE";
        if (all && !ExecutionScope.allStates(text.replace(" ",""))) return null;
        LocalPlan corrected=plain.clearFrame(who,all ? 0 : effect);
        if ((all && scope(who==0 ? Scope.ALL : Scope.ALL_TO)<=.98f)
                || (audible(operation)<=.75f && scene.reading.intent.support(operation)<=.9f
                && plain.reading.intent.support(operation)<=.9f)) {
            // Weaker set evidence requires a second, independently decoded
            // frame including the same exact beneficiary and set arity.
            ReviewEncoder.Scores typed=secondReading();
            LearnedCommand frame=typed==null ? null : plain.decoded(heads.parser,typed);
            if (frame==null || typed.support(frame)<=.99f || !operation.equals(frame.operation)
                    || corrected==null || !LocalInterpreter.identical(corrected,frame.compile())) return null;
        }
        if (corrected==null || ExecutionScope.wrongExtent(text,corrected)) return null;
        if (current!=null && !current.value.split(" ")[2].equals(corrected.value.split(" ")[2])) return null;
        return verified(corrected) ? corrected : null;
    }

    boolean notAnOrder() {
        if (current!=null && current.kind==LocalPlan.Kind.SINGLE && current.value.startsWith("give ")
                && StockReference.countsOnly(plain.tokens.input)) return true;
        float distant=scope(Scope.REMOTE);
        if (distant<=.90f) return false;
        // Independent input channels: the literal words and the
        // participant-masked sentence. When they both reject an order,
        // require either two identical initial compilations or a strong
        // full-frame endorsement. Keep a strong absolute veto in both cases.
        ReviewEncoder.Scores audio=surface();
        if (audio!=null && audio.decline()>.90f) {
            if (current==null) return true;
            ReviewEncoder.Scores critic=secondReading();
            if (critic==null || critic.decline()>.80f) return true;
            if (!LocalInterpreter.identical(current,primary)
                    || !LocalInterpreter.identical(current,secondary)) {
                // A high-confidence reading of the operation and *all*
                // operand positions is stronger than a topic-only vote.
                LearnedCommand frame=plain.decoded(heads.parser,critic);
                if (frame==null || critic.support(frame)<=.93f
                        || !LocalInterpreter.identical(current,frame.compile())) return true;
            }
        }
        if (distant<=.99f) return false;
        ReviewEncoder.Scores relative=firstReading();
        if (relative==null || relative.decline()<=.50f) return false;
        ReviewEncoder.Scores absolute=secondReading();
        if (absolute==null || absolute.decline()<=.50f) return false;
        // All three see the same masked slot sequence. On a marginal
        // decision require support from both a separate pointer model
        // and an independent reading of the original words. A specialised
        // quantity can look impossible after masking its item or unit.
        if (absolute.decline()>.90f) return true;
        return Math.max(plain.reading.intent.support("REMOTE"),scene.reading.intent.support("REMOTE"))>.50f
                && Math.max(original.support("REMOTE"),literal.support("REMOTE"))>.50f;
    }

    boolean reportedToCommittee() {
        SemanticModel.Committee jury = readers.review;
        if (jury == null) return false;
        // A denial read directly from the spoken words is checked
        // against a separate typed encoder before revoking a plan.
        ReviewEncoder.Scores spokenWords=surface();
        if (spokenWords!=null && spokenWords.decline()>.5f) {
            ReviewEncoder.Scores typed=secondReading();
            if (typed!=null && typed.decline()>.995f) return true;
        }
        float[] x = new float[18];
        vote(x,0,plain.reading.intent,"REMOTE");
        vote(x,2,scene.reading.intent,"REMOTE");
        vote(x,4,original,"REMOTE");
        vote(x,6,literal,"REMOTE");
        vote(x,8,BindingReader.review(heads.binding,plain.encoded,0,null),"REMOTE");
        vote(x,10,BindingReader.review(readers.binding,scene.encoded,0,null),"REMOTE");
        vote(x,12,aspect,"UNASKED");
        vote(x,14,intro,"UNASKED");
        vote(x,16,speech,"DECLINE");
        // Do not ask the typed encoders to veto an imperative based
        // solely on an ambiguous opcode. Require a speech-act signal or
        // two corroborating readings of the unmasked utterance first.
        boolean spoken = Math.max(x[12],Math.max(x[14],x[16])) > .5f;
        if (!spoken && (Math.min(x[4],x[6]) <= .66f || jury.rejection(x) <= .40f)) return false;
        ReviewEncoder.Scores first = firstReading();
        if (first == null || first.decline() <= .97f) return false;
        ReviewEncoder.Scores second = secondReading();
        return second != null && second.decline() > .99f;
    }

    private static boolean rejects(SemanticModel.Prediction p, String label) {
        return p != null && p.support(label) > .90f;
    }

    // Shared command families in the surface vocabulary. The role reader
    // retains the exact duration unit, effect property and stack arithmetic.
    private static String group(String op) {
        if (!op.startsWith("EFFECT_")) return RolePolicy.group(op);
        if (op.endsWith("_MIN")) return op.substring(0,op.length()-4);
        if (op.endsWith("_SPAN")) return op.substring(0,op.length()-5);
        return op;
    }
    static final int SIZE = 104;
    static final class Input {
        final float[] data = new float[SIZE];
        int flags;
        boolean unboundObject, competing, repeatedUnit, extraQuantity;
        float leastBinding = 1f, leastSupport = 1f;
        private int n;
        private void add(float x) { data[n++] = x; }
        private void add(boolean flag) { add(flag ? 1f : 0f); }
        private void flag(boolean flag, int bit) {
            if (flag) flags |= 1 << bit;
            add(flag);
        }
        private static float logit(float p) {
            return (float)(Math.log((p + 1e-6) / (1.000001 - p)) / 13.82);
        }
        private void confidence(float value) {
            add(value);
            add(logit(value));
        }
        private void vote(SemanticModel.Prediction v, String want) {
            leastSupport = Math.min(leastSupport, v.support(want));
            confidence(v.support(want));
            add(logit(v.direct));
            add(logit(v.support("REMOTE")));
            add(v.action.equals(want));
            add(Math.min(v.unknown,5) * .2f);
        }
        private void hears(SemanticModel.Prediction v, String against) {
            add(v != null);
            add(v == null ? 0f : logit(v.support(against)));
            add(v == null ? 0f : logit(v.direct));
        }
        private void marked(SemanticModel.Prediction v) {
            confidence(v.support("MATCH"));
            add(logit(v.support("CONFLICT")));
            add(logit(v.direct));
        }
    }
    private static boolean canSupply(int role, char kind, String op) {
        if (role == 0) return "IMBSKH".indexOf(kind)>=0;
        if (role == 2 || role == 3 && op.startsWith("TP_")) return "PRT".indexOf(kind)>=0;
        return kind == 'N' || kind == 'U';
    }

    // A counterfactual is used only as evidence against the candidate.
    // It is never compiled, even if the reviewer prefers it.
    private static float rival(SemanticModel.Network net, LearnedCommand c, int role, int at) {
        int[] ptr = c.reading.index.clone();
        ptr[role] = at;
        SemanticModel.Prediction v = BindingReader.review(net,c.encoded,c.reading.intent.choice,ptr);
        return v == null ? 1f : v.support("MATCH");
    }

    private void review(Input f, LearnedCommand c, int i) {
        LearnedCommand actor = i == 0 ? plain : scene;
        SemanticModel.Network critic = i == 0 ? heads.binding : readers.binding;
        SemanticModel.Prediction raw = i == 0 ? original : literal;
        f.vote(actor.reading.intent,c.operation);
        f.vote(raw,group(c.operation));
        if (neutral[i] == null) neutral[i] = BindingReader.review(critic,c.encoded,0,null);
        f.marked(neutral[i]);
        int[] ids = c.reading.index;
        SemanticModel.Prediction binding = BindingReader.review(critic,c.encoded,c.reading.intent.choice,ids);
        f.marked(binding);
        f.leastBinding = Math.min(f.leastBinding,binding.support("MATCH"));
        f.add(Input.logit(actor.reading.minimum()));
        for (int k=0;k<4;k++) {
            float support = actor.reading.confidence[k];
            f.add(Input.logit(support) * (actor.reading.index[k] == ids[k] ? 1f : -1f));
        }
    }

    // A bare one often functions as an article and does not count as
    // a spare operand. If it has the same unit as another quantity the
    // two can be alternatives, even when the first is an exact integer.
    // Compare token positions; no knowledge of the particular unit.
    private static boolean repeatedUnit(SlotSequence s, int[] ids) {
        int n = s.input.length();
        for (int i=1;i<n;i++) {
            if (s.numbers[i]<0 || i==ids[1] || i==ids[3]) continue;
            for (int j=1;j<n;j++) {
                if (i!=j && s.numbers[j]>=0 && s.words[i+1].equals(s.words[j+1])) return true;
            }
        }
        return false;
    }

    // A new independently read frame must pass the same whole-request,
    // direction, type, scalar and registry checks as an earlier reading.
    // With an existing plan, only an unbound background player is allowed.
    boolean licensed(LearnedCommand c, LocalPlan plan, boolean self) {
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE || plan.kind == LocalPlan.Kind.LIGHTNING
                || withheld || reported || veto || pending || ExecutionScope.blocked(text)
                || SpeechCommitment.withheld(text)) return false;
        long unused = RolePolicy.unbound(c);
        if (unused < 0 || !self && unused != 0) return false;
        for (int j=1; unused!=0 && j<=c.tokens.input.length(); j++)
            if ((unused & (1L<<j))!=0 && c.tokens.input.charAt(j-1)!='P') return false;
        for (int k=0; k<4; k++) {
            int i=c.reading.index[k];
            if (i!=0 && !canSupply(k,c.encoded.charAt(i-1),c.operation)) return false;
        }
        return verified(plan);
    }

    // The scope classifier is trained against these role families. It
    // is not an opcode source: the four pointers are decoded independently.
    private static Scope family(LearnedCommand command) {
        String op=command.operation;
        boolean named=command.reading.index[2]>0;
        if ("CURE".equals(op)) return named ? Scope.ONE_TO : Scope.ONE;
        if ("CLEAR_EFFECTS".equals(op)) return named ? Scope.ALL_TO : Scope.ALL;
        if (op.startsWith("EFFECT") || op.startsWith("XP_") || op.startsWith("GIVE")
                || op.startsWith("PACK") || op.startsWith("DOZEN") || op.startsWith("HALF_")
                || "ARMOR".equals(op) || "EGG".equals(op) || "ENCHANT".equals(op)
                || "CREATIVE".equals(op) || "SURVIVAL".equals(op) || "SPECTATOR".equals(op)
                || "ADVENTURE".equals(op)) return named ? Scope.NAMED : Scope.SELF;
        return Scope.DIRECT;
    }

    // Reconcile a legacy specialist with independent readings of the entire
    // request. The reviewer cannot change a registry key, magnitude, unit,
    // player or duration here. Choose a complete compiled frame or abstain.
    private static boolean sameArguments(String previous, String proposed) {
        String[] a=previous.split(" "), b=proposed.split(" ");
        if (a.length != b.length || !a[0].equals(b[0])) return false;
        switch (a[0]) {
            case "time": return a.length==3 && !a[1].equals(b[1]) && a[2].equals(b[2]);
            case "weather": return a.length==2 || a.length==3 && a[2].equals(b[2]);
            case "gamerule": return a.length==3 && a[1].equals(b[1]);
            case "experience":
                return a.length==5 && "add".equals(a[1]) && a[1].equals(b[1])
                        && "@s".equals(a[2]) && a[2].equals(b[2]) && a[4].equals(b[4])
                        && (a[3].equals("-"+b[3]) || b[3].equals("-"+a[3]));
            default: return false;
        }
    }

    // A named argument must survive an independent comparison with
    // an explicit first-person instruction in a later clause. A conflict
    // is grounds to abstain, not permission to change a beneficiary.
    boolean contraryOwner() {
        String key=plain.tokens.input;
        int at=key.indexOf('P');
        if (at<0 || at!=key.lastIndexOf('P') || key.lastIndexOf('我')<at
                || key.indexOf(',',at)<0 || key.indexOf('我',key.indexOf(',',at))<0) return false;
        ReviewEncoder.Scores b=secondReading();
        LearnedCommand self=plain.decoded(heads.parser,b);
        if (self==null || self.reading.index[2]!=0 || b.support(self)<=.98f
                || audible(self.operation)<=.95f) return false;
        LocalPlan option=self.compile();
        if (!SceneChoice.sameExceptOwner(current,self,option)) return false;
        long gap=RolePolicy.unbound(self);
        if (gap<0 || (gap&(1L<<(at+1)))==0) return false;
        ReviewEncoder.Scores a=firstReading();
        if (a==null || a.support(self)<=.60f && a.decline()<=.90f) return false;
        return scope(family(self))>.9f || consistentClause(self,option,gap,true);
    }

    // An older local reader must not lose a named target, weather
    // type or duration against a high-confidence, grounded alternative.
    // This only rejects a disputed result. Never redirect from @s to
    // someone else or add a missing operand here.
    boolean disputed() {
        if (!hasScope() || current==null || current.kind!=LocalPlan.Kind.SINGLE
                || current.heldItem!=null) return false;
        boolean weather=current.value.startsWith("weather ");
        if (weather) {
            if (plain.tokens.input.indexOf(',')<0) return false;
        } else if (plain.tokens.input.indexOf('P')<0 || !current.value.contains(" @s")
                || scope(Scope.NAMED)<=.985f) return false;
        ReviewEncoder.Scores b=secondReading();
        LearnedCommand f=plain.decoded(heads.parser,b);
        if (f==null || b.support(f)<=.985f || audible(f.operation)<=.935f) return false;
        LocalPlan other=f.compile();
        if (other==null || other.kind!=LocalPlan.Kind.SINGLE || other.heldItem!=null
                || LocalInterpreter.identical(other,current)) return false;
        if (weather) {
            if (!other.value.startsWith("weather ") || scope(Scope.DIRECT)<=.985f) return false;
            // A reading which cannot represent the units is not evidence
            // against an already grounded duration for that same weather.
            if (RolePolicy.unbound(f)<0 && current.value.startsWith(other.value+" ")
                    && ScalarEvidence.valid(text,current,model.lexicon)) return false;
        } else {
            int target=f.reading.index[2];
            if (target<=0 || family(f)!=Scope.NAMED || !formalOwner(other,current,target)) return false;
        }
        ReviewEncoder.Scores a=firstReading();
        return a!=null && (a.support(f)>.94f || weather && a.decline()>.95f);
    }
    private boolean formalOwner(LocalPlan other,LocalPlan source,int at) {
        String id=plain.tokens.words[at];
        if (!ArgumentScope.named(text,id) || "@s".equals(id)) return false;
        String bound=source.value.replace(" @s"," "+id);
        return other.value.equals(bound);
    }

    // A signed quantity is indivisible. Both typed readers must agree
    // on the exact magnitude, operation, recipient, and units. Never
    // synthesize a minus sign or modify another player's balance here.
    private LocalPlan signedQuantity() {
        if (!current.value.startsWith("experience add @s ") || scope(Scope.SELF)<=.95f) return current;
        ReviewEncoder.Scores a=firstReading();
        LearnedCommand f=plain.decoded(heads.parser,a);
        if (f==null || a.support(f)<=.98f || !f.operation.startsWith("XP_")) return current;
        LocalPlan alternative=f.compile();
        if (alternative==null || !sameArguments(current.value,alternative.value)
                || !licensed(f,alternative,false)) return current;
        ReviewEncoder.Scores b=secondReading();
        if (b==null) return current;
        float support=b.support(f), intent=audible(f.operation);
        if (support>.98f) return intent>.73f ? alternative : null;
        // Permit a lower minimum for an otherwise identical signed frame
        // only with another independent, matching read of the operation.
        if (support>.75f && intent>.98f
                || support>.90f && intent>.75f && LocalInterpreter.identical(primary,alternative))
            return alternative;
        return current;
    }

    LocalPlan reconcile(boolean named) {
        if (!hasScope() || current==null || current.heldItem!=null) return current;
        if (current.kind==LocalPlan.Kind.SUMMON)
            return ArgumentScope.disavowed(plain.tokens,current) ? null : current;
        if (current.kind!=LocalPlan.Kind.SINGLE || !named &&
                !(current.value.startsWith("time ") || current.value.startsWith("weather ")
                || current.value.startsWith("experience add @s ") || current.value.startsWith("gamerule ")))
            return current;
        if (!named && current.value.startsWith("experience add @s ")) {
            LocalPlan sign=signedQuantity();
            if (sign!=current) return sign;
        }
        if (!named && (current.value.startsWith("weather ") || current.value.startsWith("gamerule ")) && plain.tokens.input.indexOf(',')>0
                && (veto || scope(Scope.REMOTE)>.75f)) {
            ReviewEncoder.Scores other=secondReading();
            LearnedCommand vote=plain.decoded(heads.parser,other);
            if (vote!=null && other.support(vote)>.80f) {
                LocalPlan option=vote.compile();
                if (option!=null && !LocalInterpreter.identical(current,option)
                        && (current.value.startsWith("weather ") && option.value.startsWith("weather ")
                            || current.value.startsWith("gamerule ") && sameArguments(current.value,option.value))
                        && (veto || audible(vote.operation)>.90f)) return null;
            }
        }
        if (!named && LocalInterpreter.identical(current, primary)
                && LocalInterpreter.identical(current, secondary)) return current;
        ReviewEncoder.Scores fast=firstReading();
        if (fast==null) return current;
        LearnedCommand f=plain.decoded(heads.parser,fast);
        if (f==null || fast.support(f)<=(named ? .65f : .90f)) return current;
        LocalPlan replacement=f.compile();
        if (replacement==null || replacement.kind!=current.kind || replacement.heldItem!=null
                || LocalInterpreter.identical(current,replacement)) return current;

        if (named) {
            if (!SceneChoice.sameExceptOwner(current,f,replacement)) return current;
            return narrowRecipient(f,replacement,fast);
        }
        if (audible(f.operation)<=.90f || scope(family(f))<=.90f) return current;
        if (!sameArguments(current.value,replacement.value) || !licensed(f,replacement,false))
            return current;
        ReviewEncoder.Scores slow=secondReading();
        return slow!=null && slow.support(f)>.90f ? replacement : current;
    }

    // A named observer and possibly a registry mention in the background
    // can confound an earlier parser. The self-contained action must also
    // compile to the exact same plan as the two complete-frame readers.
    private LocalPlan narrowRecipient(LearnedCommand f, LocalPlan plan, ReviewEncoder.Scores fast) {
        String seq=f.tokens.input;
        int person=seq.indexOf('P');
        if (person<0 || person!=seq.lastIndexOf('P') || seq.lastIndexOf(',')<=person) return current;
        long gap=RolePolicy.unbound(f);
        if (gap<0 || (gap&(1L<<(person+1)))==0) return current;
        ReviewEncoder.Scores slow=secondReading();
        if (slow==null || slow.support(f)<=.80f) return current;
        boolean strong=fast.support(f)>.95f && slow.support(f)>.95f
                && scope(family(f))>.95f && audible(f.operation)>.90f;
        if (!consistentClause(f,plan,gap,true)) return current;
        if (strong && !pending && !veto && !reported && !withheld && !ExecutionScope.blocked(text)
                && !SpeechCommitment.withheld(text) && verified(plan)) return plan;
        // Do not issue a command to a third party when the isolated
        // request and both independent readings instead target the speaker.
        return null;
    }

    // Bound the only kind of initial negative phrase eligible for
    // corroboration: an excluded person, never a verb, condition or quote.
    private static final java.util.regex.Pattern EXCLUDED_PERSON=java.util.regex.Pattern.compile(
            "^(?:并非|不是|别管|不要管|不是给|不用给|别给|不要给)(?:我|他|她|P)(?:本人|自己|的|这边|那边|了|啊|啦|哈){0,3}(?:[,。]|(?:经验|等级|背包|物品|状态|模式|药效)(?:条|栏|值)?[,。])");
    private static final java.util.regex.Pattern EXCLUDED_OBJECT=java.util.regex.Pattern.compile(
            "^(?:别管|忽略|不用管|不用理)(?:[NU].{0,2})?[IMB](?:的事|的事情|的要求|那件事)?(?:了)?[,]");

    static boolean recipientContrast(String input) {
        return EXCLUDED_PERSON.matcher(input).find() || EXCLUDED_OBJECT.matcher(input).find();
    }

    // A non-conditional lead is admissible for a second check only.
    // It does not itself license or produce a command.
    static boolean independentClause(String input) {
        int end=input.indexOf(',');
        if (end<2 || end+3>=input.length()) return false;
        String first=input.substring(0,end);
        return !Targeting.has(first,"如果","要是","前提","假","条件","万一","仅当","除非","要等",
                "如若","提问","念","模仿","说明","话筒","台词","可能","示例","练习","测试","指令","聊天",
                "喊","说","对话","消息","引用","告诉","读","之后","一旦","等","才会","才能","做完",
                "再来","以前","的话","别","不","没","先","无须","取消","撤","否决","拒绝","暂缓",
                "完再","然后","接着","怎样","怎么","为什么","翻译","解释","描述","能否","可否","是否",
                "永远","每","还要","以外","除了","?","：",":",";");
    }

    // Removing a complete context clause may not change any field.
    // The only unbound argument may be a *different* person in a
    // separate, passive clause. Propose nothing from that clause. Keep
    // the whole-turn neural frame only if the shorter request independently
    // compiles to the very same command, including the original recipient.
    LocalPlan outsideRecipient() {
        if (current!=null || !hasScope() || withheld || reported || pending || veto) return null;
        SlotSequence s=plain.tokens;
        String key=s.input;
        int split=key.indexOf(',');
        if (split<2 || split!=key.lastIndexOf(',') || split+2>=key.length()) return null;
        int other=key.indexOf('P',split);
        boolean tail=other==split+1 && ArgumentScope.observer(key.substring(split+1));
        if (!tail) {
            if (key.charAt(0)!='P' || !ArgumentScope.observer(key.substring(0,split))) return null;
            other=0;
        }
        if (jointDecline() || reportedToCommittee()) return null;
        ReviewEncoder.Scores a=firstReading(), b=secondReading();
        if (a==null || b==null) return null;
        LearnedCommand f=plain.decoded(heads.parser,b);
        if (f==null || RolePolicy.unbound(f)!=(1L<<(other+1))) return null;
        Scope label=family(f);
        if (label!=Scope.SELF && label!=Scope.NAMED) return null;
        if (scope(label)<=.90f || audible(f.operation)<=.60f
                || Math.min(a.support(f),b.support(f))<=.70f
                || Math.max(a.support(f),b.support(f))<=.94f) return null;
        int target=f.reading.index[2];
        if (target!=0 && s.words[target].equalsIgnoreCase(s.words[other+1])) return null;
        LocalPlan proposal=f.compile();
        if (proposal==null || proposal.kind!=LocalPlan.Kind.SINGLE || proposal.heldItem!=null
                || !licensed(f,proposal,true)) return null;
        StringBuilder request=new StringBuilder();
        for (int i=tail ? 1 : split+2;i<=(tail ? split : key.length());i++)
            request.append(s.words[i]);
        return LocalInterpreter.sameInstruction(request.toString(),proposal) ? proposal : null;
    }

    // Any spare player, extra object or value in the active clause, or a
    // quantity that did not originate in that clause remains unresolved.
    // Do not infer command text from the prefix or suffix here.
    private boolean consistentClause(LearnedCommand f, LocalPlan plan, long unused) {
        return consistentClause(f,plan,unused,false);
    }

    private boolean consistentClause(LearnedCommand f, LocalPlan plan, long unused, boolean narrow) {
        SlotSequence s=f.tokens;
        int edge=s.input.length();
        if (!narrow) for (int j:f.reading.index) if (j>0) edge=Math.min(edge,j);
        int sep=narrow ? s.input.lastIndexOf(',',s.input.length()-(s.input.endsWith(",") ? 2 : 1))
                : s.input.lastIndexOf(',',edge-2);
        if (!narrow && sep<0) sep=s.input.indexOf(',');
        int period=s.input.indexOf('。');
        if (sep<0 || period>=0 && period<sep) sep=period;
        if (sep<=0 || sep+2>=s.input.length()) return false;
        int recipient=f.reading.index[2];
        boolean repeat=false;
        StringBuilder rest=new StringBuilder();
        for (int i=1;i<=s.input.length();i++) {
            if (i==sep+1) continue;
            boolean active=i>sep+1;
            if (active) rest.append(s.words[i]);
            if (s.input.charAt(i-1)=='P' && recipient!=0 && s.words[i].equals(s.words[recipient])) {
                if (active) repeat=true;
                continue;
            }
            if ((unused&(1L<<i))!=0) {
                if (active || "PIBMSNH".indexOf(s.input.charAt(i-1))<0) return false;
            } else if (!active) {
                for (int pos:f.reading.index) if (pos==i) return false;
            }
        }
        if (recipient!=0 && !repeat) return false;
        String body=rest.toString();
        return !SpeechPurpose.completedAmount(body)
                && !ExecutionScope.blocked(body) && !RequestIntegrity.blocked(body)
                && !RequestIntegrity.reportsAction(body) && !FrameConsent.pending(body)
                && LocalInterpreter.sameInstruction(body,plan);
    }

    // One exact, high-confidence absolute reading supported by both the
    // spoken operation and an independent scope prediction. This may
    // fill an abstention but never replace an existing plan.
    LocalPlan completeReading() { return completeReading(false); }

    LocalPlan completeReading(boolean contrast) {
        if (current!=null || !hasScope() || withheld || reported || pending
                || ExecutionScope.blocked(text) || SpeechCommitment.withheld(text)
                || scope(Scope.REMOTE)>.25f) return null;
        ReviewEncoder.Scores voice=surface();
        if (voice==null || voice.direct<=.75f) return null;
        float peak=0f;
        for (int i=1;i<voice.action.length;i++)
            peak=Math.max(peak,voice.direct*voice.action[i]);
        if (peak<=.75f || jointDecline()) return null;
        ReviewEncoder.Scores main=secondReading();
        if (main==null) return null;
        LearnedCommand f=plain.decoded(heads.parser,main);
        if (f==null || main.support(f)<=.90f) return null;
        Scope recipient=family(f);
        float expected=scope(recipient), spoken=audible(f.operation);
        if (f.operation.startsWith("TP_") && !contrast && expected>.90f && spoken>.90f
                && main.support(f)>.95f && !veto && RolePolicy.unbound(f)==0) {
            LocalPlan trip=f.compile();
            ReviewEncoder.Scores smaller=firstReading();
            if (smaller!=null && smaller.support(f)>.95f && licensed(f,trip,false)) return trip;
        }
        // A prior state, a bystander, or a revised destination can
        // precede an independently expressible instruction. Require all
        // four heads on the original sentence plus a second compilation
        // of the intact clause. No earlier quantity or name may override
        // a later one. Partial or unsupported plans are never completed.
        if (!veto && (f.operation.startsWith("TP_") || recipient==Scope.ONE
                || recipient==Scope.ONE_TO || recipient==Scope.ALL || recipient==Scope.ALL_TO)
                && spoken>.94f && expected>.94f && main.support(f)>.95f) {
            long spare=RolePolicy.unbound(f);
            if (spare>0 && f.tokens.input.indexOf(',')>0) {
                ReviewEncoder.Scores second=firstReading();
                LocalPlan plan=f.compile();
                if (plan!=null && plan.kind==LocalPlan.Kind.SINGLE && plan.heldItem==null
                        && second!=null && second.support(f)>.94f && verified(plan)
                        && !ExecutionScope.wrongExtent(text,plan)
                        && consistentClause(f,plan,spare)) return plan;
            }
        }
        if (expected<=.75f || spoken<=.75f || f.operation.startsWith("TP_")
                || "STORM".equals(f.operation) || "SPAWNPOINT".equals(f.operation)
                || recipient==Scope.ALL || recipient==Scope.ALL_TO
                || recipient==Scope.ONE || recipient==Scope.ONE_TO) return null;
        long gap=RolePolicy.unbound(f);
        if (gap<0) return null;
        for (int k=0;k<4;k++) {
            int i=f.reading.index[k];
            if (i!=0 && !canSupply(k,f.encoded.charAt(i-1),f.operation)) return null;
        }
        LocalPlan plan=f.compile();
        if (plan==null || plan.kind==LocalPlan.Kind.NOTICE || plan.kind==LocalPlan.Kind.LIGHTNING
                || plan.heldItem!=null || plan.value.startsWith("execute ") || plan.value.startsWith("kill ")) return null;
        boolean corrected=false;
        float support=main.support(f);
        if ((contrast || gap!=0) && !veto && expected>.85f && spoken>.90f && support>.93f
                && !plan.value.startsWith("enchant ")
                && (plan.kind==LocalPlan.Kind.SINGLE || plan.kind==LocalPlan.Kind.SUMMON)) {
            ReviewEncoder.Scores relative=firstReading();
            if (relative!=null && (relative.support(f)>.90f
                    || relative.support(f)>.85f && support>.995f && spoken>.98f)
                    && verified(plan) && consistentClause(f,plan,gap)) return plan;
        }
        if (contrast || Long.bitCount(gap)>1) return null;
        if (gap==0) {
            if (veto) return null;
            if (support<=.998f || spoken<=.90f) {
                ReviewEncoder.Scores relative=firstReading();
                if (relative==null || !(
                        spoken>.99f && support>.98f && relative.support(f)>.98f
                        // Both encoders must agree on the same action and
                        // all four argument positions, not just the intent.
                        || expected>.90f && spoken>.90f && relative.support(f)>.92f && support>.92f
                        || "SUMMON".equals(f.operation) && expected>.94f && spoken>.98f
                            && relative.support(f)>.99f && support>.95f)) return null;
            }
        } else {
            if (support<=.95f) return null;
            int spare=Long.numberOfTrailingZeros(gap);
            String seq=f.tokens.input;
            if (seq.indexOf('P')!=seq.lastIndexOf('P')) return null;
            char type=seq.charAt(spare-1);
            if (type=='P') {
                if (veto || recipient!=Scope.SELF || !plan.value.contains(" @s")
                        || support<=.99f || spoken<=.98f || expected<=.90f) return null;
            } else if (type=='N') {
                // Accept a distinct observation or an explicit revision,
                // never infer a total, duration or player from spare data.
                int amount=f.reading.index[1];
                if (amount==0 || f.reading.index[3]!=0 || spoken<=.90f || expected<=.90f) return null;
                ReviewEncoder.Scores relative=firstReading();
                if (relative==null || relative.support(f)<=.80f) return null;
                if (veto) {
                    if (spare>=amount || support<=.98f || relative.support(f)<=.98f
                            || amount>=seq.length() || !f.tokens.words[amount+1].equals(f.tokens.words[spare+1])
                            || RequestIntegrity.blocked(text,true)) return null;
                    corrected=true;
                }
            } else return null;
        }
        return verified(plan,corrected) ? plan : null;
    }

    private boolean verified(LocalPlan plan) { return verified(plan,false); }

    private boolean verified(LocalPlan plan, boolean correction) {
        String cmd=plan.kind == LocalPlan.Kind.SUMMON ? "summon minecraft:" + plan.value + " ~ ~ ~" : plan.value;
        return RequestIntegrity.preservesDirection(text,plan) && ExecutionScope.agrees(text,cmd,model)
                && CommandEvidence.valid(text,cmd) && RolePolicy.validates(text,plan,model,correction)
                && ScalarEvidence.valid(text,plan,model.lexicon) && heads.grounded(text,plan)
                && RegisteredTerms.allows(text,plan,model.lexicon);
    }

    Input encode(boolean useScene) {
        LearnedCommand c = useScene ? scene : plain;
        LocalPlan plan = useScene ? secondary : primary;
        if (plan == null || plan.kind == LocalPlan.Kind.NOTICE || plan.kind == LocalPlan.Kind.LIGHTNING) return null;
        int[] ids = c.reading.index;
        int count = 0;
        for (int k = 0; k < 4; k++) {
            if (ids[k]==0) continue;
            if (!canSupply(k,c.encoded.charAt(ids[k]-1),c.operation)) return null;
            for (int j = 0; j < k; j++) if (ids[k]==ids[j]) return null;
            count++;
        }
        Input f = new Input();
        f.flag(!withheld,0);
        f.flag(!reported,1);
        f.flag(!veto,2);
        f.flag(!pending,3);
        long extra = RolePolicy.unbound(c);
        f.flag(extra >= 0,4);
        f.flag(extra == 0,5);
        f.flag(RequestIntegrity.preservesDirection(text,plan),6);
        String cmd = plan.kind == LocalPlan.Kind.SUMMON ? "summon minecraft:" + plan.value + " ~ ~ ~" : plan.value;
        f.flag(ExecutionScope.agrees(text,cmd,model),7);
        f.flag(CommandEvidence.valid(text,cmd),8);
        f.flag(RolePolicy.validates(text,plan,model),9);
        f.flag(ScalarEvidence.valid(text,plan,model.lexicon),10);
        f.flag(heads.grounded(text,plan),11);
        f.flag(RegisteredTerms.allows(text,plan,model.lexicon),12);
        f.flag(plain.operation.equals(scene.operation),13);
        f.flag(LocalInterpreter.identical(primary,secondary),14);
        f.flag(LocalInterpreter.identical(plan,current),15);
        f.add(current != null);
        f.add(useScene);
        f.add(count * .25f);
        f.add(c.encoded.length() / 62f);
        f.add(plain.reading.intent.action.equals("REMOTE"));
        f.add(scene.reading.intent.action.equals("REMOTE"));
        f.add(literal.action.equals(original.action));
        f.add(Arrays.equals(plain.reading.index,scene.reading.index));
        for (int k = 0; k < 4; k++) {
            f.add(ids[k] != 0);
            f.add(ids[k] == 0 ? 0 : ids[k] / (float)c.encoded.length());
            f.add(plain.reading.index[k] == scene.reading.index[k]);
        }
        review(f,c,0);
        review(f,c,1);
        f.hears(aspect,"UNASKED");
        f.hears(intro,"UNASKED");
        f.hears(speech,"DECLINE");

        // Bound extra work even in a request with many numeric tokens.
        // Compare alternatives in this utterance only; no history lookups.
        Arrays.fill(spares,0);
        float[] alternatives = new float[4];
        int attempts=0;
        if (extra>0) for (int j=1;j<=c.encoded.length();j++) {
            if ((extra & (1L<<j))==0) continue;
            char code=c.encoded.charAt(j-1);
            int kind = canSupply(0,code,c.operation) ? 0 : canSupply(2,code,c.operation) ? 2 : 1;
            spares[kind]++;
            for (int k=0;k<4;k++) {
                if (!canSupply(k,code,c.operation)) continue;
                if (k==3 && ids[k]==0 || k==0 && ids[k]==0) continue;
                if (ids[k]!=0 && c.tokens.words[ids[k]].equals(c.tokens.words[j])) continue;
                if (++attempts>4) return null;
                alternatives[k]=Math.max(alternatives[k],rival(readers.binding,c,k,j));
            }
        }
        f.unboundObject = spares[0] != 0;
        f.competing = spares[1] > 0 && (ids[1] != 0 || ids[3] != 0)
                || spares[2] > 0 && (ids[2] != 0 || ids[3] != 0 && c.operation.startsWith("TP_"));
        boolean numeric = ids[1] != 0 && c.tokens.numbers[ids[1]] >= 0
                || ids[3] != 0 && c.tokens.numbers[ids[3]] >= 0;
        f.repeatedUnit = numeric && repeatedUnit(c.tokens,ids);
        f.extraQuantity = numeric && spares[1] > 0;
        for (int spare:spares) f.add(Math.min(spare,3)/3f);
        for (float a:alternatives) f.add(a);
        f.add(ids[2]==0 ? 0 : rival(readers.binding,c,2,0));
        f.add(extra < 0 ? 1f : Math.min(Long.bitCount(extra),4)*.25f);
        if (f.n!=SIZE) throw new IllegalStateException("scene feature width "+f.n);
        return f;
    }
}

package com.inza.twoh.command.agent.local;

/**
 * Resolve competing readings of the same utterance. The selector can
 * choose a compiled frame or decline it, never generate command text.
 */
final class SceneChoice {
    private SceneChoice() {}
    private static final int REQUIRED = 0x1ddf;

    private static float[] assess(ContextVotes.Input input, SemanticModel.Selector gate, boolean recovery, boolean qualified) {
        // Whole-utterance vetoes, units, direction, scalar grounding,
        // registry and compiler checks cannot be relaxed by a score.
        if (input == null || input.unboundObject || (input.flags & REQUIRED) != REQUIRED) return null;
        // When more than one explicit value can fill the same slot, both
        // independent reviewers must strongly favour this exact binding.
        if (recovery) {
            if (input.repeatedUnit || input.leastBinding < (input.competing ? .999f : .70f)) return null;
            // For a qualified request or an unused scalar, require all
            // four neural readings to support the selected operation.
            if (input.leastSupport < (input.extraQuantity ? .985f : qualified ? .95f : 0f)) return null;
        }
        return gate.evaluate(input.data);
    }

    private static float risk(float[] score) {
        return score == null ? Float.POSITIVE_INFINITY : 3f * score[1] + score[2];
    }

    private static boolean namedOperand(LocalPlan plan) {
        if (plan.kind != LocalPlan.Kind.SINGLE || plan.heldItem != null || plan.value.contains("@")) return false;
        return plan.value.startsWith("give ") || plan.value.startsWith("experience ")
                || plan.value.startsWith("effect ") || plan.value.startsWith("gamemode ");
    }

    // A specialist may bind a background name to the current action.
    // Only the complete, independently decoded alternative can be taken.
    // It may narrow the scope to the speaker, NEVER to another account,
    // and may change no other field, not even a sign or an ID.
    static boolean sameExceptOwner(LocalPlan prior, LearnedCommand frame, LocalPlan plan) {
        if (plan == null || plan.kind != LocalPlan.Kind.SINGLE || plan.heldItem != null
                || frame.reading.index[2] != 0) return false;
        String[] a = prior.value.split(" "), b = plan.value.split(" ");
        if (a.length != b.length || !a[0].equals(b[0])) return false;
        int i = "give".equals(a[0]) ? 1 : 2;
        if (i >= a.length || !"@s".equals(b[i])) return false;
        for (int n=0;n<a.length;n++) if (n!=i && !a[n].equals(b[n])) return false;
        SlotSequence s = frame.tokens;
        for (int k=1;k<=s.input.length();k++)
            if (s.input.charAt(k-1)=='P' && s.words[k].equals(a[i])) return true;
        return false;
    }

    static LocalPlan review(String text, IntentModel model, SpokenInterpreter heads,
                            NeuralOrder first, LocalPlan prior, boolean qualified) {
        boolean named = prior != null && namedOperand(prior) && first.roles.tokens.input.indexOf('P') >= 0;
        if (prior != null && (prior.kind == LocalPlan.Kind.NOTICE || prior.kind == LocalPlan.Kind.LIGHTNING
                || prior.value.startsWith("kill ") || prior.value.startsWith("execute ")
                || heads.scenes.review == null && !named && !"REMOTE".equals(first.roles.operation))) return prior;
        ContextVotes pair = ContextVotes.read(text,model,heads,first,prior);
        if (pair == null) return prior;
        // Rejection can only remove a plan. Do not run the expensive
        // independent reviewers when there is no action left to check.
        LocalPlan response=decide(text,heads,pair,prior,qualified,named);
        if (response==null || pair.notAnOrder()) return null;
        if (response==prior && (named ? pair.contraryOwner() : pair.disputed())) return null;
        return response;
    }

    private static LocalPlan decide(String text, SpokenInterpreter heads, ContextVotes pair,
                                     LocalPlan prior, boolean qualified, boolean named) {
        // Corrections require a complete, corroborated frame. No partial
        // field is ever pasted into an otherwise plausible instruction.
        LocalPlan removal=pair.removal();
        if (removal!=null && !pair.reportedToCommittee() && !pair.jointDecline()) return removal;
        if (prior==null || prior.kind==LocalPlan.Kind.SUMMON || prior.value.startsWith("summon ")) {
            if (ArgumentScope.competing(pair.plain.tokens))
                return pair.reportedToCommittee() ? null : pair.ratified();
        }
        LocalPlan set=pair.effectSet();
        if (set!=null && !pair.reportedToCommittee()) return set;
        if (prior != null) {
            if (pair.jointDecline() || pair.reportedToCommittee()) return null;
            LocalPlan aligned=pair.reconcile(named);
            if (aligned!=prior || !named) return aligned;
            LocalPlan self = unanimous(heads.scenes,pair,prior);
            if (self != null) return self;
            LocalPlan confirmed=receiver(heads.scenes,pair,prior);
            if (confirmed!=null) return confirmed;
            LocalPlan speaker=pair.subject();
            if (speaker!=prior) return speaker;
            if (!sameExceptOwner(prior,pair.scene,pair.secondary)) return prior;
        }
        if (ExecutionScope.blocked(text) || SpeechCommitment.withheld(text)) return prior;
        SemanticModel.Selector gate = heads.scenes.selector;
        boolean shared = LocalInterpreter.identical(pair.primary,pair.secondary);
        ContextVotes.Input r = pair.encode(true), l = shared ? null : pair.encode(false);
        float[] right = assess(r,gate,prior==null,qualified);
        float[] left = assess(l,gate,prior==null,qualified);
        float a = risk(left), b = risk(right);
        if (prior != null)
            return b < 1f && right[2] <= .10f && a >= .8f ? pair.secondary : prior;
        if (Math.min(a,b) <= (shared ? .48f : .20f) && Math.max(a,b) >= .70f)
            return a < b ? pair.primary : pair.secondary;
        LocalPlan verified = verifyAbstention(heads.scenes,pair,l,r);
        if (verified != null) return verified;
        LocalPlan speaker=background(heads.scenes,pair);
        if (speaker!=null) return speaker;
        LocalPlan previous=qualified ? null : unanimous(heads.scenes,pair,null);
        if (previous!=null) return previous;
        LocalPlan full=pair.completeReading();
        return full!=null ? full : pair.outsideRecipient();
    }

    // Correct a named destination only toward @s and only when the
    // explicit semantic role, action family and all other fields agree.
    private static LocalPlan receiver(SemanticModel.ContextReaders heads, ContextVotes c, LocalPlan prior) {
        if (heads.review==null || heads.review.literal==null) return null;
        if (!c.hasScope() || c.scope(SemanticModel.Committee.Scope.SELF)<=.90f) return null;
        String s=c.plain.tokens.input;
        int at=s.indexOf('P');
        if (at<0 || at!=s.lastIndexOf('P')) return null;
        ReviewEncoder.Scores v=c.secondReading();
        if (v==null) return null;
        LearnedCommand frame=c.plain.decoded(heads.parser,v);
        if (frame==null || v.support(frame)<=.80f || c.audible(frame.operation)<=.99f) return null;
        LocalPlan self=frame.compile();
        return sameExceptOwner(prior,frame,self) && c.licensed(frame,self,true) ? self : null;
    }

    // A named observer is not necessarily a recipient. Only recover
    // a self-directed, otherwise complete frame, with exactly one
    // unused player and no other spare value. The literal action and
    // both independent frame readings must also agree.
    private static LocalPlan background(SemanticModel.ContextReaders heads, ContextVotes c) {
        if (heads.review==null || heads.review.literal==null) return null;
        String seq=c.plain.tokens.input;
        int person=seq.indexOf('P');
        if (person<0 || person!=seq.lastIndexOf('P') || c.jointDecline()) return null;
        ReviewEncoder.Scores fast=c.firstReading();
        if (fast==null) return null;
        LearnedCommand frame=c.plain.decoded(heads.parser,fast);
        if (frame==null || frame.reading.index[2]!=0 || fast.support(frame)<=.99f
                || RolePolicy.unbound(frame)!=(1L << (person+1))) return null;
        LocalPlan proposal=frame.compile();
        if (proposal==null || proposal.kind!=LocalPlan.Kind.SINGLE || proposal.heldItem!=null
                || !proposal.value.contains(" @s") || proposal.value.startsWith("tp ")
                || !c.licensed(frame,proposal,true) || c.audible(frame.operation)<=.98f) return null;
        ReviewEncoder.Scores slow=c.secondReading();
        return slow!=null && slow.support(frame)>.99f ? proposal : null;
    }

    // An independent pair can agree on a complete frame even when one
    // recurrent parser lost a role. It cannot change the command for an
    // existing plan, redirect to somebody else, or introduce new operands.
    private static LocalPlan unanimous(SemanticModel.ContextReaders heads, ContextVotes c, LocalPlan prior) {
        if (heads.review == null) return null;
        boolean self = prior != null;
        ReviewEncoder.Scores fast = c.firstReading();
        if (fast == null) return null;
        float threshold = self ? .80f : .995f;
        LearnedCommand frame = c.plain.decoded(heads.parser,fast);
        if (frame == null || !(fast.support(frame) > threshold)) return null;
        LocalPlan plan = frame.compile();
        if (self && !sameExceptOwner(prior,frame,plan) || !c.licensed(frame,plan,self)) return null;
        if (!self && (c.jointDecline() || !frame.operation.equals(c.plain.operation)
                && !frame.operation.equals(c.scene.operation))) return null;
        ReviewEncoder.Scores independent = c.secondReading();
        return independent != null && independent.support(frame) > threshold ? plan : null;
    }

    private static boolean reviewable(ContextVotes.Input x, SemanticModel.Selector gate) {
        return x != null && (x.flags & REQUIRED) == REQUIRED && !x.repeatedUnit
                && risk(gate.evaluate(x.data)) < 1.30f;
    }

    // For contested frames, require the two witnesses to agree on the
    // speech act, opcode AND every pointer (including unbound roles).
    // The heavy reader is called only for promising disputed candidates.
    private static LocalPlan verifyAbstention(SemanticModel.ContextReaders heads, ContextVotes c,
                                             ContextVotes.Input l, ContextVotes.Input r) {
        SemanticModel.Committee jury = heads.review;
        if (jury == null) return null;
        boolean left = reviewable(l,heads.selector), right = reviewable(r,heads.selector);
        if (!left && !right) return null;
        ReviewEncoder.Scores first = c.firstReading();
        if (first == null) return null;
        left &= first.support(c.plain) >= .995f;
        right &= first.support(c.scene) >= .995f;
        if (left == right) return null;
        ReviewEncoder.Scores second = c.secondReading();
        if (second == null || !(second.support(left ? c.plain : c.scene) > .99f)) return null;
        return left ? c.primary : c.secondary;
    }
}

package com.inza.twoh.command.agent.local;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EN: CPU-only intent inference. An uncertain, compound or unsupported request stays intact for the API.
 * 中文：仅用 CPU。复杂、存疑、参数不全的请求保留原文，交给服务器原有的模型。
 */
public final class LocalInterpreter {
    // Recognise only a complete observation followed by a separate request. In particular,
    // never use the previous weather ("晴太久了") as the target ("直接降雨").
    private static final Pattern OBSERVATION = Pattern.compile(
            "^(?:(?:现在|目前|此刻|正好|刚好)(?:的时间|的天气|已经)?(?:是|正是|有)?"
            + "(?:正午|中午|白天|黑夜|半夜|午夜|黄昏|早晨|夜晚|晴天|雨天|雷雨天|大雨)"
            + "|(?:外面|这边|天气|天|这里)?(?:晴天|晴|雨下|下雨|雷雨|天黑|黑|白天|晚上|夜晚|黑夜|下着雨|雨|太阳)"
            + "(?:已经|实在)?(?:太久|很久|好久|太暗|太黑|太亮|太大|好大)了)[，,] *(.+)$");
    private static final Pattern CONTEXT = Pattern.compile(
            "如果|要是|假如|假设|万一|当(?!前).+时|一旦|只有|除非|条件|的话|之后|以前|之前|时候|刚才|上次|刚刚|继续刚|原来|上面|同样"
            + "|不(?!掉)|(?<!分)别|禁止执行|避免|取消执行|没|无须|无需|莫要|勿|否|想象|模拟|只是|仅|演示|撤销|撤回|停止执行"
            + "|危险|暂停执行|等N|过N(?:秒|分钟|小时)|拒绝|翻译|描述|曾|忽略|害怕|权限|学习|消息|发言|担心|重复|怕|等待|看到|玩笑"
            + "|怎么|怎样|为什么|如何|能否|是否|谁|什么|哪|多少|几|解释|指令|命令|写|已经|曾经|刚刚|告诉|知道|请问|询问|说|听|教|展示|显示|查看|意思"
            + "|然后|之后|同时|还要|并|顺便|接着|接下来|随后|及其|也要|和(?!平)|或者|但|除了|以外|每|轮流|依次|直到|无限|永久|一直|持续N[天次]"
            + "|创建|建造|建筑|搭建|修建|改造|城堡|村庄|村子|房子|房屋|农场|庄园|造个|造座|一套|整套|N套|自定义|名字|命名|附带|带有|视线|准星|看着|所在维度"
            + "|那个|这些|那些|刚才|可能|差点|好像|喜欢|讨厌|记录|仿佛|循环执行|定时|附近的玩家|所有人|全部玩家|所有玩家"
            + "|怎么办|为啥|原理|发生|后果|教程|办法|假装|想过|想起|聊聊|讨论|听说|建议|打算|计划|记得|帮忙看|查询|可以吗$"
            + "|反转|相反|消耗|介绍|只看一下|学会|昨天|之前|以前|刚好|以后|叫你|见过|影子|真好|好看|好美|挺好|有没有|吗.*吗"
            + "|下雨就|雨后|时才|后才|时再|暂停(?!昼夜|天气|日夜|时间)|清空背包|公告|清理背包|清除物品|取消清|取消移除|取消解除|取消关闭|取消开启"
            + "|^(?:持续|当我|假装)|对吗$|^(?:这|那)?是.+吗$|好玩吗$");
    private static final Pattern EXTRA_STEP = Pattern.compile(
            "(?:给我看|查(?:出|询|下)|报告|显示|查看|统计|展示|测量|检查)(?:一下|看|下|我)?(?:我的?|当前|现在|身上|目前|背包|周围|附近|经验|血量|等级|生命|装备|饥饿|时间|天气|玩家|坐标)"
            + "|(?:查询|查看|看一下|给我看|展示|显示|报告|告诉|检查|统计|看看|演示|测量|确认|测试).{0,36}(?:再|然后|接着|就|之后|(?<!往)(?<!向)后|另外|同时|并|还要)"
            + "|(?:先|首先).{1,28}(?:然后|接着|再)(?:给|加|减|升|发|送|补|切|改|调|设|打|变|用|来|杀|清|开|关|传|执行|召|建)");
    private static final IntentModel MODEL = load();
    private static final SpokenInterpreter SPOKEN = SpokenInterpreter.load(MODEL);
    private static final ExpansionModel EXPANSION = MODEL == null ? null : ExpansionModel.load();

    private LocalInterpreter() {}

    private static IntentModel load() {
        try {
            return IntentModel.read(ModelFiles.open(IntentModel.RESOURCE));
        } catch (IOException | RuntimeException failure) {
            Logger.getLogger("TWOH").log(Level.WARNING, "Local model unavailable; using configured API.", failure);
            return null;
        }
    }

    public static boolean available() {
        return MODEL != null;
    }

    private static String operative(String request) {
        if (request == null || request.length() > 128 || EXTRA_STEP.matcher(request).find()) return null;
        String text = DirectRequest.unwrap(MODEL.frames.extract(request));
        if (text == null) return null;
        String named = ItemPhrasing.normalize(text, MODEL.lexicon);
        return named == null ? null : WorldPhrasing.normalize(named);
    }

    // A trailing CJK wave after a word is written intonation. Strip only
    // terminal prosody, before width-normalization would turn it into '~'.
    // Preserve numeric ranges, questions, commands and all MC coordinates.
    private static final Pattern PROSODY = Pattern.compile(
            "(?<=[\u3400-\u9fff])[～〜]{1,3}(?=\\s*\\z)");
    public static LocalPlan plan(String request) {
        if (MODEL==null || request==null || request.length()>128) return null;
        if ((request.indexOf('～')>=0 || request.indexOf('〜')>=0)
                && request.indexOf('~')<0 && request.indexOf('^')<0 && request.indexOf('/')<0)
            request=PROSODY.matcher(request).replaceFirst("");
        if (SpeechPurpose.discussing(request)) return null;
        LocalPlan selected = OnlineRecipients.resolve(request,literal(request));
        return ArgumentScope.contradicts(request,selected,MODEL) || ExecutionScope.wrongExtent(request,selected) ? null : selected;
    }

    // Full pass, also used to confirm a unique live player/amount boundary.
    static LocalPlan literal(String request) {
        return literal(request,true);
    }

    private static LocalPlan literal(String request, boolean project) {
        if (request.length()>128) return null;
        if (!RegisteredTerms.localReferences(request,MODEL.lexicon)) return null;
        String source = RegistryConflict.join(request,MODEL.lexicon);
        request = CatalogSurface.encode(source,MODEL.lexicon);
        if (request == null) return null;
        NeuralOrder order = NeuralOrder.read(request, MODEL, SPOKEN);
        LocalPlan proposal = interpret(request, order);
        if (order != null) proposal = order.realize(request, proposal, MODEL, SPOKEN);
        LocalPlan result = verified(source, request, proposal);
        if (order == null || SPOKEN.scenes == null || EXTRA_STEP.matcher(request).find()) return result;
        // A nil-argument negation must not switch the clock operation.
        // Re-read the sole, unambiguous measured clause. No new number,
        // unit conversion, player, item or free-form command is allowed.
        if (project && source.equals(request) && (result==null || result.value.startsWith("time add "))
                && (request.contains("不") || request.contains("别"))) {
            String setting=WorldPhrase.alternative(request);
            if (setting!=null) {
                if (ExecutionScope.blocked(request) || SpeechCommitment.withheld(request)
                        || FrameConsent.pending(request) || RequestIntegrity.reportsAction(request)
                        || RequestIntegrity.blocked(request)) return null;
                LocalPlan clock=literal(setting,false);
                if (clock==null || !clock.value.startsWith("time set ")
                        || result!=null && !result.value.substring(9).equals(clock.value.substring(9))
                        || !ExecutionScope.agrees(request,clock.value,MODEL) || !CommandEvidence.valid(request,clock.value))
                    return null;
                return verified(source,request,clock);
            }
        }
        if (!source.equals(request)) {
            // A normalized unit or registry entry may not license a
            // different plan. Only a veto on the whole sentence survives.
            if (result == null || !"REMOTE".equals(order.roles.operation)) return result;
            return SceneChoice.review(request,MODEL,SPOKEN,order,result,false) == null ? null : result;
        }
        // A leading condition, retraction or report is not disposable
        // scenery; only an already licensed clause analysis may resolve it.
        Matcher clause = CONTEXT.matcher(order.roles.tokens.input);
        boolean qualified = result == null && clause.find();
        if (qualified && clause.start() == 0) {
            // An excluded beneficiary is not a licence to execute a suffix.
            // Require the *whole* request to have been parsed, then use
            // the smaller, self-contained clause as a consistency check.
            if (!ContextVotes.recipientContrast(order.roles.tokens.input)
                    && !ContextVotes.independentClause(order.roles.tokens.input)) return null;
            ContextVotes pair=ContextVotes.read(request,MODEL,SPOKEN,order,null);
            LocalPlan self=pair==null ? null : pair.completeReading(true);
            return self==null || pair.notAnOrder() ? null : verified(source,request,self);
        }
        LocalPlan reviewed = SceneChoice.review(request, MODEL, SPOKEN, order, result, qualified);
        // A minutes-and-seconds measurement can confuse the item and
        // duration tokenizers (钟 is also a registered item). A retry must
        // independently compile the entire request to the very same plan.
        // Never replace an existing decision, including a neural veto on it.
        if (project && result == null && reviewed == null && !qualified && order.roles.durationField != null) {
            LocalPlan span = compareDuration(request,order);
            if (span != null) return verified(source,request,span);
        }
        return reviewed == result || reviewed == null ? reviewed : verified(source, request, reviewed);
    }

    private static LocalPlan compareDuration(String text, NeuralOrder order) {
        LearnedCommand raw = order.roles;
        LocalPlan exact = raw.compile();
        if (exact == null || ExecutionScope.blocked(text) || SpeechCommitment.withheld(text)
                || RequestIntegrity.blocked(text) || RequestIntegrity.reportsAction(text)
                || FrameConsent.pending(text) || RequestQualifiers.unsupported(text.replace(" ",""))
                || !ExecutionScope.agrees(text,exact.value,MODEL) || !CommandEvidence.valid(text,exact.value)
                || !RequestIntegrity.preservesDirection(text,exact) || RolePolicy.unbound(raw)!=0) return null;
        // A changed time unit does not independently establish that a
        // mentioned player is the recipient. Check the *original* markers
        // with both binding readers before retrying a named action.
        if (raw.tokens.input.indexOf('P') >= 0) {
            int code = raw.reading.intent.choice;
            SemanticModel.Prediction p = BindingReader.review(SPOKEN.binding,raw.encoded,code,raw.reading.index);
            SemanticModel.Prediction q = BindingReader.review(SPOKEN.scenes.binding,raw.encoded,code,raw.reading.index);
            if (p == null || q == null || Math.min(p.support("MATCH"),q.support("MATCH")) < .70f) return null;
        }
        String seconds = raw.durationField.inSeconds(text,raw.tokens,raw.reading.index[1]);
        return seconds != null && identical(exact,literal(seconds,false)) ? exact : null;
    }

    private static LocalPlan verified(String source, String request, LocalPlan proposal) {
        return RegisteredTerms.allows(source,proposal,MODEL.lexicon)
                && ScalarEvidence.valid(request,proposal,MODEL.lexicon)
                && (SPOKEN == null || SPOKEN.grounded(request,proposal)
                       && (request.equals(source) || SPOKEN.grounded(source,proposal))) ? proposal : null;
    }

    // A second independent compilation, never a recursive search for
    // a shorter phrase. Reuse registration, scalar and grounding checks.
    static boolean sameInstruction(String body, LocalPlan complete) {
        if (complete == null || !RegisteredTerms.localReferences(body, MODEL.lexicon)
                || !body.equals(RegistryConflict.join(body, MODEL.lexicon))
                || !body.equals(CatalogSurface.encode(body, MODEL.lexicon))) return false;
        NeuralOrder inner = NeuralOrder.read(body, MODEL, SPOKEN);
        if (inner == null) return false;
        LocalPlan reading = inner.reviewOnly(body, interpret(body,inner), MODEL, SPOKEN);
        return identical(complete, verified(body,body,reading));
    }

    private static LocalPlan interpret(String request, NeuralOrder learned) {
        if (learned == null) return specialized(request);
        // A two-operand quantity must not fall through to a one-number
        // parser, even when just one of the two students suspects it.
        if (learned.stockMentioned()) return learned.stock(request, MODEL, SPOKEN);
        if (learned.propertyMentioned()) return learned.property(request, MODEL, SPOKEN);
        if (learned.unitMentioned()) return learned.unit(request, MODEL, SPOKEN);
        LocalPlan proposal = learned.direct(request, MODEL);
        if (proposal != null && learned.independent(request,proposal,SPOKEN)) return proposal;
        LocalPlan fallback = specialized(request);
        if (fallback != null) return learned.declined(fallback) ? null : learned.reconcile(fallback, request, MODEL);
        LocalPlan inspected = learned.review(request, MODEL);
        if (inspected != null) return inspected;
        LocalPlan confirmed = learned.dialogue(request,MODEL,SPOKEN);
        if (confirmed != null) return confirmed;
        // Only an independently confirmed boundary may recover an action
        // from a longer dialogue. No recursion or arbitrary string slicing.
        CommandSpan span = learned.span(request, SPOKEN);
        if (span != null) {
            LocalPlan core = specialized(span.body);
            if (learned.matches(span,core)) return learned.reconcile(core, request, MODEL);
        }
        return null;
    }

    static LocalPlan boundArguments(CommandSpan section) {
        return specialized(section.body);
    }

    static boolean corroborates(CommandSpan section, LocalPlan full) {
        return identical(specialized(section.body), full);
    }

    static boolean identical(LocalPlan core, LocalPlan full) {
        if (core == null || full == null || core.kind != full.kind || !core.value.equals(full.value)
                || core.count != full.count || core.radius != full.radius
                || !java.util.Objects.equals(core.heldItem,full.heldItem)
                || !java.util.Objects.equals(core.holder,full.holder)) return false;
        return core.kind != LocalPlan.Kind.ARMOR || core.armorCommands().equals(full.armorCommands());
    }

    // Backward-compatible reader for earlier model files, as well as
    // multi-unit arithmetic, coordinates and shape-constrained operations.
    static LocalPlan specialized(String request) {
        request=ArgumentScope.prepare(request);
        if(request.length()>128)return null;
        String active=WorldPhrase.withoutObservation(SpokenPreamble.active(request));
        if (!active.equals(request) && !ExecutionScope.blocked(request)) request=active;
        if (RequestQualifiers.unsupported(request.replace(" ",""))) return alternative(request,true);
        // A verified acknowledgement may itself contain verbs such as
        // "解除" or "收回". Do not count those towards the actual payload.
        String confirmed = SPOKEN == null ? null : SPOKEN.confirmedCommand(request);
        if (confirmed != null && !RequestQualifiers.unsupported(confirmed.replace(" ",""))) {
            LocalPlan single = parse(confirmed);
            if (single != null) return single;
        }
        LocalPlan full=parse(request);
        return full!=null ? full : alternative(request,false);
    }

    // No recursion: the enclosed request still has to pass the ordinary
    // compiler. Never slice an arbitrary rejected request around a verb.
    static LocalPlan alternative(String raw, boolean withheld) {
        if (SPOKEN==null || !SPOKEN.hasCommitment() || raw.length()>88) return null;
        if (withheld && ExecutionScope.blocked(raw)) return clauses(raw,true);
        String body=SpeechEnvelope.body(raw);
        if (body!=null && !RequestQualifiers.unsupported(body.replace(" ",""))) {
            LocalPlan single=parse(body);
            if (single!=null && SPOKEN.permits(raw,body,single)) return single;
        }
        if (withheld) {
            LocalPlan one=RequestQualifiers.fixedVeto(raw) ? null : framed(raw,true);
            return one!=null ? one : clauses(raw,true);
        }
        String focused=SceneFocus.core(raw,MODEL);
        if (focused!=null && !RequestQualifiers.unsupported(focused.replace(" ",""))) {
            LocalPlan single=parse(focused);
            if (single!=null && SPOKEN.consistent(raw,focused,single))return single;
        }
        LocalPlan granular=grammatical(raw);
        if(granular!=null)return granular;
        String purpose=PurposeFrame.focus(raw);
        if (purpose!=null && !RequestQualifiers.unsupported(purpose.replace(" ",""))) {
            LocalPlan single=parse(purpose);
            if(single==null)single=grammatical(purpose);
            if (single!=null && SPOKEN.consistent(raw,purpose,single)
                    && single.kind!=LocalPlan.Kind.NOTICE && ArgumentScope.fits(raw,single.value))return single;
        }
        LocalPlan one=ExecutionScope.blocked(raw) ? null : framed(raw,false);
        if(one!=null)return one;
        one=clauses(raw,false);
        if(one!=null)return one;
        Motivation frame=Motivation.read(raw);
        if(frame==null || RequestQualifiers.unsupported(frame.body.replace(" ","")))return null;
        one=parse(frame.body);
        if(one==null)one=grammatical(frame.body);
        return frame.accepts(raw,one,SPOKEN,MODEL)?one:null;
    }

    private static LocalPlan clauses(String raw,boolean withheld) {
        ClauseWindow turn=ClauseWindow.read(raw);
        if(turn==null || RequestQualifiers.unsupported(turn.body.replace(" ","")))return null;
        LocalPlan one=parse(turn.body);
        if(one==null)one=grammatical(turn.body);
        return turn.accepts(raw,one,SPOKEN,MODEL,withheld)?one:null;
    }

    private static LocalPlan framed(String raw,boolean withheld) {
        if (raw.length()>=7) {
            CommandSpan v=SPOKEN.instruction(raw,withheld);
            if (v!=null && !RequestQualifiers.unsupported(v.body.replace(" ",""))) {
                LocalPlan single=parse(v.body);
                if(single==null)single=grammatical(v.body);
                if (single!=null && SPOKEN.supported(v,single) && OrderProof.accepts(raw,single,MODEL))return single;
            }
        }
        return null;
    }

    private static LocalPlan grammatical(String raw) {
        if(SPOKEN==null || raw.length()>72)return null;
        String phrase=WorldPhrase.canonical(raw);
        if(phrase!=null && !phrase.equals(raw)) {
            LocalPlan plan=parse(phrase);
            if(plan!=null && SPOKEN.recognizes(phrase,plan) && OrderProof.accepts(raw,plan,MODEL))return plan;
        }
        String s=CompletePhrase.normalize(raw);
        if (Targeting.has(s,"格","方块","米") && Targeting.has(s,"东","西") && Targeting.has(s,"南","北")) {
            LocalPlan vector=MotionPhrase.exactVector(DirectiveSlots.read(s,MODEL));
            if(vector!=null && OrderProof.accepts(raw,vector,MODEL) && CommandEvidence.valid(raw,vector.value))return vector;
        }
        LocalPlan counted=CountedMob.parse(s,MODEL,EXPANSION,SPOKEN);
        if(counted!=null && OrderProof.accepts(raw,counted,MODEL))return counted;
        String mob=CompletePhrase.summon(s,MODEL);
        if(mob!=null) {
            LocalPlan herd=parse(mob);
            if(herd!=null && SPOKEN.recognizes(mob,herd) && OrderProof.accepts(raw,herd,MODEL))return herd;
        }
        if(!s.equals(java.text.Normalizer.normalize(raw,java.text.Normalizer.Form.NFKC).trim())
                && !RequestQualifiers.unsupported(s.replace(" ",""))) {
            LocalPlan retry=parse(s);
            if(retry!=null && SPOKEN.recognizes(raw,retry)
                    && OrderProof.accepts(raw,retry,MODEL))return retry;
        }
        return CompletePhrase.prove(s,MODEL,SPOKEN.interpretation(raw));
    }

    private static LocalPlan parse(String request) {
        request = RelativeMotion.vertical(request);
        if (ItemPhrasing.filledContainer(request)) {
            request = ItemPhrasing.bucket(request);
            if (request == null) return null;
        }
        LocalPlan equipment=ArmorPhrase.plan(request,EXPANSION);
        if(equipment!=null && OrderProof.accepts(request,equipment,MODEL))return equipment;
        LocalPlan result = RecipientPair.parse(request);
        if (result==null) result = StateTransition.parse(request,MODEL);
        if (result==null) result=route(request);
        if (result != null && result.kind == LocalPlan.Kind.SINGLE) {
            if (!CommandEvidence.valid(request, result.value)) result=null;
            else if (result.value.startsWith("enchant ") && InventorySlots.maximum(request)) {
                result=InventorySlots.maximumPlan(request,result,MODEL);
            } else if (result.value.equals("time set 18000") && DirectiveSlots.namedMidnight(request)) {
                result=LocalPlan.single("time set midnight");
            }
        }
        if (result != null && TypedOrders.valid(request,result,MODEL.lexicon)
                && OrderProof.accepts(request,result,MODEL)) return result;
        result=null;
        if (SPOKEN != null && request != null && request.length() <= 88
                && !EXTRA_STEP.matcher(request.replace("出来看看","出来").replace("给我看看","给我")
                .replace("演示用","实验用").replace("我想看看","我想看").replace("想看看","想看").replace("测试","实验").replace("就可以","可以").replace("就够","足够").replace("就好","足够")).find()) result = SPOKEN.completeDirective(request);
        return result != null && TypedOrders.valid(request, result, MODEL.lexicon)
                && CommandEvidence.valid(request, result.value)
                && OrderProof.accepts(request, result, MODEL) ? result : null;
    }

    private static LocalPlan route(String request) {
        if (MODEL == null || request == null || request.length() > 128) return null;
        if (RequestIntegrity.retractedQuote(request) || PersonalAside.describesOperation(request)) return null;
        // Resolve explicit polarity and replacements before a surface noun (e.g. rain)
        // can incorrectly win. These forms must match the entire message.
        if (Targeting.has(request, "雨", "锁", "时间", "循环", "取消", "死亡", "死", "挂了", "看看", "退出", "关闭", "关掉", "雷")) {
            String concrete = DialogueWorld.explicit(java.text.Normalizer.normalize(request, java.text.Normalizer.Form.NFKC).trim());
            if (concrete != null) return direct(concrete);
        }
        LocalPlan first = direct(request);
        if (first != null || RequestIntegrity.reportsAction(request) || EXTRA_STEP.matcher(request).find()) return first;
        LocalPlan named = NamedActions.parse(request, MODEL.lexicon);
        if (named != null) return named;
        if (RequestIntegrity.blocked(request) && !LinkedRequest.isAllocation(request)
                && !SlotAgreement.repeatedUnit(request)) return null;
        // Parse a complete alternative surface form once, never a prefix of a rejected request.
        String rewritten = DialogueForm.rewrite(request, MODEL.lexicon);
        LocalPlan retry = null;
        if (rewritten != null && !rewritten.equals(request) && !RequestIntegrity.blocked(rewritten))
            retry = direct(rewritten);
        if (retry == null && SPOKEN != null && request.length() <= 80
                && Targeting.has(request, "，", ",", "打", "当", "经验", "附", "手", "拿", "消", "给", "清"))
            retry = SPOKEN.resolveSlots(request);
        if (retry == null && SPOKEN != null && request.length() <= 64 && !RequestIntegrity.blocked(request)) {
            retry = SPOKEN.verifyRequest(request);
            if (retry == null) retry = TypedOrders.parse(request, MODEL);
            if (retry == null) retry = SPOKEN.completeSlots(request);
        }
        return DialogueForm.compatible(request, retry) && RequestIntegrity.preservesDirection(request, retry)
                ? retry : null;
    }

    private static LocalPlan direct(String request) {
        if (EXPANSION != null) {
            LocalPlan extra = EXPANSION.plan(request);
            if (extra != null) return extra;
            // Do not let the legacy single-item path reduce a rejected armor set to raw material.
            if (ExpansionModel.unsafeFallback(request)) return null;
            request = request.replace("凋零骷髅头颅", "凋灵骷髅头颅")
                    .replace("凋零骷髅刷怪蛋", "凋灵骷髅刷怪蛋");
        }
        LocalPlan initial = whole(request);
        if (initial != null) return initial;
        String core = DirectiveFrame.core(request);
        if (core != null) {
            LocalPlan scoped = whole(core);
            if (scoped != null) return scoped;
        }
        String source = core == null ? request : core;
        if (RequestIntegrity.blocked(source) || RequestIntegrity.reportsAction(source)) return null;
        String equivalent = ColloquialForm.rewrite(source, MODEL.lexicon);
        if (equivalent == null) return null;
        LocalPlan plan = whole(equivalent);
        return RequestIntegrity.preservesDirection(source, plan) ? plan : null;
    }

    private static LocalPlan whole(String request) {
        if (RequestIntegrity.blocked(request)) return null;
        String text = SpokenInput.normalize(request);
        LocalPlan plan = primary(text);
        if (plan == null && SPOKEN != null && !EXTRA_STEP.matcher(text).find()) plan = SPOKEN.plan(text);
        return RequestIntegrity.preservesDirection(request, plan) ? plan : null;
    }

    static LocalPlan primary(String request) {
        request = operative(request);
        if (request == null) return null;
        if (request.contains(",")) {
            Matcher status = OBSERVATION.matcher(request.trim());
            if (status.matches()) {
                LocalPlan plan = classify(status.group(1));
                // Discarding even a known observation is only allowed for a single time/weather action.
                if (plan == null || plan.kind != LocalPlan.Kind.SINGLE ||
                        !(plan.value.startsWith("time ") || plan.value.startsWith("weather ")
                        || plan.value.startsWith("gamerule doDaylightCycle ") || plan.value.startsWith("gamerule doWeatherCycle "))) return null;
                return plan;
            }
        }
        return classify(request);
    }

    /** Same feature input as plan(), for development-set calibration only. */
    static String effectiveInput(String request) {
        String text = operative(request);
        if (text == null) return null;
        Matcher status = OBSERVATION.matcher(text);
        return status.matches() ? status.group(1) : text;
    }

    private static LocalPlan classify(String request) {
        if (RequestIntegrity.reportsAction(request)) return null;
        if (request != null && (request.contains("我俩") || request.contains("我们俩") || request.contains("咱俩"))) return null;
        Utterance u = Utterance.scan(request, MODEL.lexicon);
        if (u == null || u.ambiguous) return null;
        // A unit following the last coordinate is not a fourth parameter. In particular
        // "... ~ ~ ~-5半小时一轮" must never become a jump by a converted duration.
        if (u.position != null && Targeting.has(request, "分钟", "小时", "钟头", "秒", "游戏日", "点半", "一轮", "一次一")) return null;
        String action = MODEL.decide(MODEL.scores(u));
        return checked(u, action, false);
    }

    static LocalPlan checked(Utterance u, String action, boolean licensedVocabulary) {
        if ("REMOTE".equals(action)) return null;
        if (u.heldItem != null && (!"ENCHANT".equals(action) || !MODEL.canEnchant(u.heldItem, u.subject.enchant))) return null;
        String guard = u.text.replace("能不能", "").replace("可不可以", "").replace("好不好", "").replace("行不行", "");
        if (guard.endsWith("可以不")) guard = guard.substring(0, guard.length() - 3);
        else if (guard.endsWith("成不") || guard.endsWith("行不") || guard.endsWith("行吗") && !guard.contains("可行")) guard = guard.substring(0, guard.length() - 2);
        if ("SUN".equals(action) && !guard.startsWith("我不")) {
            guard = guard.replace("不要下雨了", "停雨").replace("别下雨了", "停雨");
        }
        if ("SKY_OFF".equals(action)) guard = guard.replace("天气不再自动变化", "天气固定");
        if (action.startsWith("KEEP_")) guard = guard.replace("所有人", "全服").replace("所有玩家", "全服");
        if ("MOVE".equals(action)) guard = guard.replace("不看朝向,", "");
        if ("SPAWNPOINT".equals(action) && u.position != null) {
            guard = guard.replace("别传送我,", "").replace("不用现在过去,", "").replace("世界出生点不变", "")
                    .replace("我人先不动", "").replace("只改重生点不传送", "改重生点");
        }
        if ("SPAWNPOINT".equals(action) && u.player == null) {
            guard = guard.replace("我不换位置,", "").replace("别传我,", "").replace("不用传送,", "")
                    .replace("怕摔死,", "").replace("用指令设置", "设置").replace("位置不用输,", "");
        }
        if ("CURE".equals(action)) guard = guard.replace("其他药效保留", "").replace("别的效果不动", "");
        if (CONTEXT.matcher(guard).find() || !RequestScope.matches(guard, action, u)) return null;
        if (u.text.contains("持续") && u.amounts.isEmpty()) return null;
        // EN: Unknown modifiers must not vanish just because the classifier recognises a substring.
        // 中文：不能因为句中有熟悉的片段就忽略未知修饰。攻击和落雷另有更严格的整句约束。
        if (!action.equals("KILL") && !action.equals("KILL_MOB") && !action.equals("LIGHTNING")
                && !licensedVocabulary && !MODEL.covers(action, guard)) return null;
        return new CommandDecoder(u, MODEL.operands).decode(action);
    }
}

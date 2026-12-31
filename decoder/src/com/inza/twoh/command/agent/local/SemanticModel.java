package com.inza.twoh.command.agent.local;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.InflaterInputStream;
import java.io.ByteArrayInputStream;

/**
 * Compact bidirectional GRU students. Training uses CUDA; inference is immutable Java 8.
 * The network sees slot types, not executable values. It cannot emit a command, name or number.
 * 中文：显卡只参与训练。模型只给出语义与分流分数；指令中的参数必须从原句独立校验。
 */
final class SemanticModel {
    static final String RESOURCE = "/com/inza/twoh/command/agent/local/semantic-v2.bin";
    final Network[] networks;
    final Projection projection;
    final RoleReader roles;
    final Network observer;
    final Network binding;
    final Network outer;
    final Network realization;
    final char[] nounEdges;
    final String[] stockContexts, nounEndings;
    final EffectBoundary effectBoundary;
    final long[] grantEdges;
    final char[] articleUnits;
    final Network scope;
    final char[] topicEdges;
    final ContextReaders scenes;
    private static final int TWGA = 0x54574741, TWGB = 0x54574742;

    static SemanticModel read(InputStream stream) throws IOException {
        if (stream == null) throw new IOException("missing " + RESOURCE);
        try (DataInputStream raw = new DataInputStream(new BufferedInputStream(stream))) {
            int version = raw.readInt();
            if (version < 0x54574732 || version == 0x54574737 || version > 0x54574739 && version != TWGA && version != TWGB) throw new IOException("semantic version");
            int length = raw.readInt(), checksum = raw.readInt();
            int kibibytes = version == TWGB ? 17 * 1024 : version == TWGA ? 2048 : version >= 0x54574739 ? 1536 : version >= 0x54574736 ? 1280 : version >= 0x54574735 ? 960 : 768;
            if (length < 64 || length > kibibytes * 1024) throw new IOException("semantic size");
            byte[] data = new byte[length];
            try (DataInputStream in = new DataInputStream(new InflaterInputStream(raw))) {
                in.readFully(data);
                if (in.read() != -1) throw new IOException("semantic length");
            }
            CRC32 crc = new CRC32();
            crc.update(data);
            if ((int) crc.getValue() != checksum) throw new IOException("semantic checksum");
            return new SemanticModel(data, version);
        }
    }

    // TWG3 shares the first intent student's serialized weights with its
    // calibrated verifier. Recover exact bytes, including float scales, not
    // approximate floating-point differences. TWG4 shares a sorted Unicode
    // table. Each student keeps its own membership and independent embeddings.
    // TWG5 appends one independent jointly trained action/argument encoder.
    // TWG6 also asks an independent student to read the unmasked request.
    // TWG7 was an experimental format and is not supported.
    // TWG8 uses the selected operation plus the marked argument positions.
    // TWG9 reads the context on both sides of a candidate instruction.
    // TWGA retains the complete TWG9 record and adds at most 512 KiB
    // for the scene readers. TWGB appends an independent bounded review
    // section. Old versions keep their original size and layout checks.
    private SemanticModel(byte[] data, int version) throws IOException {
        boolean shared=version!=0x54574732;
        boolean indexed=version>=0x54574734;
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
        networks = new Network[size(in, indexed ? 11 : shared ? 10 : 9)];
        char[] symbols=null;
        if(indexed) {
            if(networks.length!=11) throw new IOException("semantic layout");
            symbols=readAlphabet(in,size(in,8192));
        }
        if (shared && networks.length < 3) throw new IOException("missing paired verifier");
        int first = in.available(), offset=data.length-first;
        networks[0] = new Network(in,symbols);
        int bytes = first - in.available();
        for (int i = 1; i < networks.length; i++) {
            if (i != 2 || !shared) {
                networks[i] = new Network(in,symbols);
                continue;
            }
            byte[] verifier = Arrays.copyOfRange(data, offset, offset + bytes);
            byte[] changed = new byte[(bytes + 7) / 8];
            in.readFully(changed);
            for (int j = 0; j < bytes; j++) {
                if ((changed[j >> 3] & (1 << (j & 7))) != 0) verifier[j] += in.readByte();
            }
            DataInputStream pair = new DataInputStream(new ByteArrayInputStream(verifier));
            networks[i] = new Network(pair,symbols);
            if (pair.read() != -1) throw new IOException("verifier length");
        }
        projection=shared && networks.length>=10 && (indexed || in.available()!=0)
                ? new Projection(in,networks[9]) : null;
        roles=version>=0x54574735 ? new RoleReader(in) : null;
        if (version >= 0x54574736) {
            if (in.readInt() != 0x4f425331) throw new IOException("unknown observer");
            observer = new Network(in, null);
            if (observer.length != SlotSequence.LIMIT + 2) throw new IOException("observer sequence length");
        } else observer = null;
        if (version >= 0x54574738) {
            if (in.readInt() != 0x424e4431) throw new IOException("unknown binding head");
            // Every operation marker is an index into this parser's exact
            // vocabulary. Never pair two networks that disagree on a label.
            if (in.readUnsignedShort() != roles.net.actions.length) throw new IOException("opcode count");
            for (String op : roles.net.actions)
                if (!op.equals(in.readUTF())) throw new IOException("opcode order");
            binding = new Network(in, null);
            if (binding.length != SlotSequence.LIMIT + 3 || !Arrays.equals(binding.actions,
                    new String[]{"REMOTE", "MATCH", "CONFLICT"})) throw new IOException("binding layout");
        } else binding = null;
        if (version >= 0x54574739) {
            if (in.readInt() != 0x53435031) throw new IOException("unknown context head");
            outer = new Network(in, null);
            if (outer.length != 50 || !Arrays.equals(outer.actions, new String[]{"REMOTE","DIRECT"})
                    || Arrays.binarySearch(outer.alphabet, '|') < 0)
                throw new IOException("context layout");
        } else outer = null;
        // Optional, train-only support for the left edge of dictionary
        // nouns. No runtime request, item name or command is serialized.
        if (version >= 0x54574738 && in.available() > 0) {
            if (in.readInt() != 0x45444731) throw new IOException("unknown lexical evidence");
            nounEdges = readAlphabet(in, size(in, 2048));
        } else nounEdges = null;
        // Optional identity-blind contrast head. Legacy TWG9 stops at the
        // dictionary evidence above; an unrecognized trailer is not ignored.
        if (version >= 0x54574739 && nounEdges != null && in.available() > 0) {
            int layout = in.readInt();
            if (layout != 0x41424931 && layout != 0x41424932 && layout != 0x41424933 && layout != 0x41424934)
                throw new IOException("unknown realization head");
            realization = new Network(in, null);
            // PLACE denotes a specified delivery site or spatial layout.
            // That intent is never executable as a plain grant or spawn.
            // DECLINE is an explicit non-execution reading. REMOTE is
            // merely a lack of evidence in this particular classifier.
            String[] names = layout == 0x41424934
                    ? new String[]{"REMOTE","GRANT","SPAWN","WEATHER","SPAN","PLACE",
                            "REMOVE","APPLY","REWARD","CHARGE","SET_XP","MOVE","DECLINE"}
                    : layout == 0x41424933
                    ? new String[]{"REMOTE","GRANT","SPAWN","WEATHER","SPAN","PLACE",
                            "REMOVE","APPLY","REWARD","CHARGE","SET_XP","DECLINE"}
                    : layout == 0x41424932
                    ? new String[]{"REMOTE","GRANT","SPAWN","WEATHER","SPAN","PLACE"}
                    : new String[]{"REMOTE","GRANT","SPAWN","WEATHER","SPAN"};
            if (realization.length != SlotSequence.LIMIT + 2 || !Arrays.equals(realization.actions,names)
                    || Arrays.binarySearch(realization.alphabet,'O') < 0)
                throw new IOException("realization layout");
        } else realization = null;
        // Optional backoff inventory contexts. They can veto an arithmetic
        // operand but contain no command strings or numerical values.
        if (realization != null && realization.actions.length == 13 && in.available() > 0) {
            if (in.readInt() != 0x53434b31) throw new IOException("unknown balance evidence");
            stockContexts = new String[size(in,2048)];
            for (int i = 0; i < stockContexts.length; i++) {
                String edge = in.readUTF();
                if (edge.isEmpty() || edge.length() > 3 || i > 0 && stockContexts[i-1].compareTo(edge) >= 0)
                    throw new IOException("balance evidence");
                stockContexts[i] = edge;
            }
        } else stockContexts = null;
        // Short, productive noun endings derived from the same shipping
        // dictionary. They carry no object IDs and cannot propose a name.
        if (stockContexts != null && in.available() > 0) {
            if (in.readInt() != 0x53465831) throw new IOException("unknown noun evidence");
            nounEndings = new String[size(in,1024)];
            for (int i = 0; i < nounEndings.length; i++) {
                int length = in.readUnsignedByte();
                if (length < 1 || length > 8) throw new IOException("noun length");
                StringBuilder term = new StringBuilder(length);
                for (int j = 0; j < length; j++) {
                    char c = in.readChar();
                    if (!Character.isIdeographic(c)) throw new IOException("noun characters");
                    term.append(c);
                }
                nounEndings[i] = term.toString();
                if (i > 0 && nounEndings[i-1].compareTo(nounEndings[i]) >= 0)
                    throw new IOException("noun order");
            }
        } else nounEndings = null;
        // Optional learned context for noun boundaries (EFB), followed
        // by the clause classifier (SCP2). Neither supplies an opcode.
        boolean more = nounEndings != null && in.available() > 0;
        int tag = more ? in.readInt() : 0;
        if (tag == 0x45464231 || tag == 0x45464232) {
            effectBoundary = new EffectBoundary(in,tag == 0x45464232);
            more = in.available() > 0;
            tag = more ? in.readInt() : 0;
        } else effectBoundary = null;
        // Learned positive support for a measured grant with intervening
        // words. Entries are ordered unsigned UTF-16 pairs, or a backoff
        // character with a zero high half. Old packs omit this section.
        if (more && tag == 0x47415032) {
            if (effectBoundary == null) throw new IOException("grant evidence layout");
            articleUnits = readAlphabet(in,size(in,64));
            for (char unit : articleUnits)
                if (!Character.isIdeographic(unit)) throw new IOException("grant unit alphabet");
            grantEdges = new long[size(in,256)];
            long last = 0;
            for (int i = 0; i < grantEdges.length; i++) {
                long edge = Integer.toUnsignedLong(in.readInt());
                char left = (char)(edge >>> 16), right = (char)edge;
                if (edge <= last || Character.isSurrogate(left) || Character.isSurrogate(right)
                        || Character.isISOControl(right) || left != 0 && Character.isISOControl(left))
                    throw new IOException("invalid grant evidence");
                grantEdges[i] = last = edge;
            }
            more = in.available() > 0;
            tag = more ? in.readInt() : 0;
        } else {
            grantEdges = null;
            articleUnits = null;
        }
        if (more) {
            if (tag != 0x53435032) throw new IOException("unknown clause evidence");
            scope = new Network(in, null);
            if (scope.length != SlotSequence.LIMIT + 2 || !Arrays.equals(scope.actions,
                    new String[]{"REMOTE","PRESENT","UNASKED","ADJUNCT","LIMIT","TARGET","EXTRA"}))
                throw new IOException("clause labels");
            for (char c : "|!#ON".toCharArray())
                if (Arrays.binarySearch(scope.alphabet,c) < 0) throw new IOException("clause vocabulary");
        } else scope = null;
        // TOP1 is optional lexical support trained on the same masked
        // topic examples. Never interpret it without that classifier.
        if (scope != null && in.available() > 0) {
            if (!scope.acceptsSymbol('=') || in.readInt() != 0x544F5031) throw new IOException("unknown topic evidence");
            topicEdges = readAlphabet(in,size(in,64));
            for (char c : topicEdges)
                if (!Character.isIdeographic(c)) throw new IOException("topic alphabet");
        } else topicEdges = null;
        if (version == TWGA || version == TWGB) {
            int remaining = in.available();
            if (topicEdges == null || data.length - remaining > 1536 * 1024
                    || version == TWGA && remaining > 512 * 1024 || in.readInt() != 0x43545831)
                throw new IOException("scene section");
            scenes = new ContextReaders(in, roles.net, observer, remaining, version == TWGB);
        } else scenes = null;
        if (in.read() != -1) throw new IOException("semantic payload");
    }

    // The final reader sees a marked utterance, not a fresh sentence.
    // Validate both the operation order and every marker at load time.
    static final class ContextReaders {
        final RoleReader parser;
        final Network literal, binding;
        final Selector selector;
        final Committee review;

        private ContextReaders(DataInputStream in, Network roles, Network observer, int remaining, boolean verify) throws IOException {
            parser = new RoleReader(in);
            if (!Arrays.equals(parser.net.actions, roles.actions) || !parser.net.tracksAliases()
                    || in.readInt() != 0x4f425331) throw new IOException("scene parser");
            literal = new Network(in, null);
            if (literal.length != observer.length || !Arrays.equals(literal.actions, observer.actions)
                    || !literal.tracksAliases() || in.readInt() != 0x424e4431
                    || in.readUnsignedShort() != roles.actions.length) throw new IOException("scene observer");
            for (String op : roles.actions)
                if (!op.equals(in.readUTF())) throw new IOException("scene opcode order");
            binding = new Network(in, null);
            char[] a = parser.net.alphabet, b = binding.alphabet;
            int n = a.length, k = roles.actions.length;
            if (binding.length != SlotSequence.LIMIT + 3 || !Arrays.equals(binding.actions,
                    new String[]{"REMOTE", "MATCH", "CONFLICT"}) || b.length != n + k + 64)
                throw new IOException("scene binding");
            for (int i = 0; i < b.length; i++) {
                int want = i < n ? a[i] : i < n + k ? 0xe000 + i - n : 0xe100 + i - n - k;
                if (b[i] != want) throw new IOException("scene marker index");
            }
            selector = new Selector(in);
            if (remaining - in.available() > 512 * 1024) throw new IOException("scene length");
            review = verify ? new Committee(in,roles.actions,observer.actions) : null;
        }
    }

    /** Learned risk of carrying out an incomplete or unintended plan.
     * These small classifiers see scores and binding geometry only.
     * Their three outputs are correct, no request, and wrong arguments. */
    static final class Selector {
        private final Rater[] raters = new Rater[3];

        Selector(DataInputStream in) throws IOException {
            if (in.readInt() != 0x53414c31 || in.readUnsignedShort() != raters.length
                    || in.readUnsignedShort() != ContextVotes.SIZE || in.readUnsignedShort() != 32
                    || in.readUnsignedShort() != 16 || in.readUnsignedShort() != 3)
                throw new IOException("selector layout");
            for (int i = 0; i < raters.length; i++) raters[i] = new Rater(in,ContextVotes.SIZE,32,16,3);
        }

        float[] evaluate(float[] input) {
            if (input.length != ContextVotes.SIZE) throw new IllegalArgumentException("selector features");
            float[] scores = new float[6];
            for (int i = 0; i < raters.length; i++) {
                float[] p = raters[i].read(input);
                for (int k = 0; k < 3; k++) scores[k] += p[k] / raters.length;
                scores[3+i] = p[0];
            }
            return scores;
        }

        private static final class Rater {
            final float[][][] weights = new float[3][][];
            final float[][] biases = new float[3][];
            Rater(DataInputStream in, int... dims) throws IOException {
                for (int i = 0; i < 3; i++) {
                    weights[i] = matrix(in,dims[i+1],dims[i]);
                    biases[i] = vector(in,dims[i+1]);
                }
            }
            float[] read(float[] x) {
                for (int i = 0; i < 3; i++) {
                    float[] z = biases[i].clone();
                    for (int j = 0; j < z.length; j++) {
                        z[j] += dot(weights[i][j],x);
                        if (i != 2) z[j] = Math.max(z[j],0f);
                    }
                    x = z;
                }
                float top = Math.max(x[0],Math.max(x[1],x[2]));
                double total = 0;
                for (int k = 0; k < 3; k++) total += x[k] = (float)Math.exp(x[k]-top);
                for (int k = 0; k < 3; k++) x[k] /= total;
                return x;
            }
        }
    }

    // A decision to decline needs two independent current-utterance
    // readings. This classifier never produces a new instruction.
    static final class Committee {
        enum Scope { REMOTE, DIRECT, SELF, NAMED, ONE, ONE_TO, ALL, ALL_TO }
        final ReviewEncoder relative, absolute, literal, whole;
        private final Selector.Rater[] speech = new Selector.Rater[3];
        private Committee(DataInputStream in, String[] actions, String[] surface) throws IOException {
            if (in.available()>15*1024*1024 || in.readInt()!=0x434e5331 || !"REMOTE".equals(actions[0]))
                throw new IOException("review section");
            relative = new ReviewEncoder(in,actions,true);
            absolute = new ReviewEncoder(in,actions,false);
            if (in.readInt()!=0x41435431 || in.readUnsignedShort()!=18 || in.readUnsignedShort()!=24
                    || in.readUnsignedShort()!=12 || in.readUnsignedShort()!=3 || in.readUnsignedShort()!=speech.length)
                throw new IOException("speech review");
            for (int i=0; i<speech.length; i++) speech[i]=new Selector.Rater(in,36,24,12,3);
            // Distribution notices travel inside the separate weights, not
            // the game jar. They are not interpreted as model parameters.
            if (in.available() == 0) {
                literal = null;
                whole = null;
            } else {
                int next = in.readInt();
                if (next==0x48454131) {
                    if (!"REMOTE".equals(surface[0])) throw new IOException("literal actions");
                    literal = ReviewEncoder.literal(in,surface);
                    next = in.readInt();
                } else literal = null;
                if (next==0x41435432 && literal!=null) {
                    String[] names=new String[Scope.values().length];
                    for (Scope choice : Scope.values()) names[choice.ordinal()]=choice.name();
                    whole = ReviewEncoder.whole(in,names);
                    next = in.readInt();
                } else whole = null;
                if (next!=0x4c494331) throw new IOException("weight notice");
                int bytes = in.readUnsignedShort();
                if (bytes==0 || bytes>4096 || bytes!=in.available() || in.skipBytes(bytes)!=bytes)
                    throw new IOException("weight notice size");
            }
        }
        float rejection(float[] evidence) {
            if (evidence.length!=18) throw new IllegalArgumentException("speech features");
            float[] x=Arrays.copyOf(evidence,36);
            for (int k=0; k<18; k++) {
                float p=Math.min(1f,Math.max(0f,x[k]));
                x[k]=p;
                x[k+18]=(float)(Math.log((p+.00001)/(1.00001-p))/11.513);
            }
            float risk=0f;
            for (Selector.Rater r : speech) risk+=r.read(x)[1];
            return risk/speech.length;
        }
    }

    private static char[] readAlphabet(DataInputStream in, int size) throws IOException {
        char[] alphabet=new char[size];
        for (int i=0;i<size;i++) {
            alphabet[i]=in.readChar();
            if(i>0 && alphabet[i]<=alphabet[i-1])throw new IOException("semantic vocabulary");
        }
        return alphabet;
    }

    private static char[] subset(DataInputStream in, char[] symbols, int n) throws IOException {
        if(symbols==null)return readAlphabet(in,n);
        if(n>symbols.length)throw new IOException("semantic alphabet");
        char[] result=new char[n];
        int count=0;
        for(int i=0;i<symbols.length;i+=8) {
            int mask=in.readUnsignedByte();
            for(int j=0;j<8;j++) {
                if((mask & (1<<j))==0)continue;
                if(i+j>=symbols.length || count>=n)throw new IOException("semantic membership");
                result[count++]=symbols[i+j];
            }
        }
        if(count!=n)throw new IOException("short semantic membership");
        return result;
    }

    /** Optional token pointers on the final student, not an extra GRU.
     * Position zero (BOS) means there was no executable command.
     * Coordinates are inclusive and refer to the same masked input. */
    static final class Projection {
        private final Network net;
        private final float[] start,end,bias;
        private Projection(DataInputStream in, Network net) throws IOException {
            if (in.readInt() != 0x4C4F4331) throw new IOException("unknown token head");
            this.net=net;
            start=vector(in,net.width*2);
            end=vector(in,net.width*2);
            bias=vector(in,2);
        }
        Prediction score(String text,float[] left,float[] right) {
            if (text==null || text.isEmpty() || text.length()+2>net.length) return null;
            int n=text.length()+1;
            float[][] positions=new float[n][2*net.width];
            Prediction p=net.infer(text,null,positions);
            for (int i=0;i<n;i++) {
                left[i]=dot(start,positions[i])+bias[0];
                right[i]=dot(end,positions[i])+bias[1];
            }
            return p;
        }
    }

    /**
     * A single pass over the uncut utterance predicts both the requested
     * operation and which input token supplies each of its arguments.
     * A pointer to the BOS position (0) means 'not supplied'. No target,
     * entity or number is reconstructed by generating free-form text.
     */
    static final class Reading {
        final Prediction intent;
        final int[] index = new int[4];
        final float[] confidence = new float[4];
        // Retain the runner-up of the object head. Only identical,
        // repeated object tokens can share this probability mass.
        int alternateObject;
        float sharedConfidence;
        float sharedMinimum(int alternate) {
            float min = alternate == alternateObject ? sharedConfidence : confidence[0];
            for (int h = 1; h < confidence.length; h++) min = Math.min(min,confidence[h]);
            return min;
        }
        Reading(Prediction intent) { this.intent = intent; }
        float minimum() {
            float min = 1;
            for (float p : confidence) min = Math.min(min, p);
            return min;
        }
    }

    static final class RoleReader {
        private final Network net;
        private final float[][] heads;
        private final float[] offset;

        private RoleReader(DataInputStream in) throws IOException {
            if (in.readInt() != 0x524f4c31) throw new IOException("unknown role head");
            net = new Network(in, null);
            if (net.length != SlotSequence.LIMIT + 2) throw new IOException("role sequence length");
            heads = matrix(in, 4, net.width * 2);
            offset = vector(in, 4);
        }
        // The vocabulary is learned on masked commands: proper registry
        // tokens and player names have already been removed from it.
        boolean seen(char c) {
            return Arrays.binarySearch(net.alphabet, c) >= 0;
        }
        int opcode(String operation) {
            for (int i=0; i<net.actions.length; i++)
                if (operation.equals(net.actions[i])) return i;
            return -1;
        }
        String input(SlotSequence seq) {
            return net.tracksAliases() ? AliasInput.typed(seq) : seq.input;
        }

        // Reuse the role ABI and opcode order verified when the committee
        // was loaded. No string, number or coordinate comes from a reader.
        Reading decode(ReviewEncoder.Scores scores) {
            if (scores == null || scores.pointers.length != 4 || scores.logits.length != net.actions.length + 1) return null;
            Reading r = new Reading(new Prediction(net.actions,scores.logits,0));
            if (r.intent.choice == 0) return null;
            for (int i=0; i<4; i++) {
                float[] p = scores.pointers[i];
                int best = 0;
                for (int j=1; j<p.length; j++) if (p[j] > p[best]) best = j;
                r.index[i]=best;
                r.confidence[i]=p[best];
            }
            return r;
        }

        Reading analyze(String text) {
            if (text == null || text.isEmpty() || text.length() + 2 > net.length) return null;
            int n = text.length() + 1;
            float[][] states = new float[n][net.width * 2];
            Reading r = new Reading(net.infer(text, null, states));
            float[] scores = new float[n];
            for (int h = 0; h < heads.length; h++) {
                int best = 0;
                for (int i = 0; i < n; i++) {
                    scores[i] = dot(heads[h], states[i]) + offset[h];
                    if (scores[i] > scores[best]) best = i;
                }
                r.index[h] = best;
                double total = 0;
                for (float v : scores) total += Math.exp(v - scores[best]);
                r.confidence[h] = (float) (1.0 / total);
                if (h == 0 && best != 0) {
                    int second = 0;
                    for (int i = 1; i < n; i++)
                        if (i != best && scores[i] > scores[second]) second = i;
                    r.alternateObject = second;
                    r.sharedConfidence = (float) ((1.0 + Math.exp(scores[second] - scores[best])) / total);
                }
            }
            return r;
        }
    }

    private static int size(DataInputStream in, int limit) throws IOException {
        int value = in.readUnsignedShort();
        if (value < 1 || value > limit) throw new IOException("semantic dimensions");
        return value;
    }

    private static float[] vector(DataInputStream in, int n) throws IOException {
        float[] values = new float[n];
        for (int i = 0; i < n; i++) {
            float v = in.readFloat();
            if (!Float.isFinite(v) || Math.abs(v) > 1024f) throw new IOException("semantic value");
            values[i] = v;
        }
        return values;
    }

    // Dequantize once on load. Matrix rows have independent scales, including embedding rows.
    private static float[][] matrix(DataInputStream in, int h, int w) throws IOException {
        if ((long) h * w + 4L * h > in.available()) throw new IOException("semantic matrix");
        float[] scale = vector(in, h);
        float[][] values = new float[h][w];
        for (int i = 0; i < h; i++) {
            if (scale[i] <= 0) throw new IOException("semantic scale");
            for (int j = 0; j < w; j++) values[i][j] = in.readByte() * scale[i];
        }
        return values;
    }

    private static float dot(float[] row, float[] x) {
        float sum = 0f;
        for (int j = 0; j < row.length; j++) sum += row[j] * x[j];
        return sum;
    }

    private static float sigmoid(float x) {
        return (float) (1.0 / (1.0 + Math.exp(-x)));
    }

    private static final class Direction {
        private final float[][] input, hidden;
        private final float[] bi, bh;

        Direction(DataInputStream in, int dim, int width) throws IOException {
            input = transposed(in, 3 * width, dim);
            hidden = transposed(in, 3 * width, width);
            bi = vector(in, 3 * width);
            bh = vector(in, 3 * width);
        }

        // Rearrange the existing rows once during loading. Accumulate
        // each output in its original order along the input dimension;
        // independent channels across the inner loop can run in parallel.
        private static float[][] transposed(DataInputStream in, int rows, int cols) throws IOException {
            float[][] source=matrix(in,rows,cols), transposed=new float[cols][rows];
            for (int i=0;i<rows;i++)
                for (int j=0;j<cols;j++) transposed[j][i]=source[i][j];
            return transposed;
        }

        private static void project(float[][] weights, float[] x, float[] dst) {
            Arrays.fill(dst, 0f);
            for (int i=0;i<x.length;i++) {
                float v=x[i];
                float[] col=weights[i];
                for (int j=0;j<dst.length;j++) dst[j]+=col[j]*v;
            }
        }

        // PyTorch GRU: reset, update, new. Reset gates the recurrent bias as well as W_hn h.
        void step(float[] x, float[] state, float[] next, float[] u, float[] v) {
            project(input,x,u);
            project(hidden,state,v);
            int n = state.length;
            for (int r = 0; r < n; r++) {
                int z = n + r, k = 2 * n + r;
                float reset = sigmoid(u[r] + bi[r] + v[r] + bh[r]);
                float update = sigmoid(u[z] + bi[z] + v[z] + bh[z]);
                float cell = (float) Math.tanh(u[k] + bi[k] + reset * (v[k] + bh[k]));
                next[r] = cell + update * (state[r] - cell);
            }
        }
    }

    static final class Prediction {
        final String action;
        final float probability;
        final float direct;
        final int unknown, choice;
        private final String[] labels;
        private final float[] scores;

        Prediction(String[] actions, float[] logits, int unknown) {
            this.unknown = unknown;
            labels = actions;
            scores = logits;
            int top = 0;
            for (int i = 1; i < actions.length; i++) if (logits[i] > logits[top]) top = i;
            double sum = 0;
            for (int i = 0; i < actions.length; i++) sum += Math.exp(logits[i] - logits[top]);
            choice = top;
            action = actions[top];
            probability = (float) (1.0 / sum);
            direct = sigmoid(logits[actions.length]);
        }

        // Relative mass of a competing reading, not just the winning label.
        // Logits are produced into a fresh buffer by normal inference.
        float support(String label) {
            for (int i = 0; i < labels.length; i++)
                if (labels[i].equals(label)) return (float) (probability * Math.exp(scores[i] - scores[choice]));
            return 0f;
        }

        boolean accepts(float threshold) {
            return !"REMOTE".equals(action) && probability * direct >= threshold;
        }
    }

    static final class Network {
        private final int length, width;
        private final char[] alphabet;
        final String[] actions;
        private final float[][] embedding, pad, pre, head;
        private final float[] preBias, headBias;
        private final Direction forward, backward;

        Network(DataInputStream in, char[] symbols) throws IOException {
            length = size(in, 128);
            int vocabulary = size(in, 8192);
            actions = new String[size(in, 96)];
            int dim = size(in, 64);
            width = size(in, 96);
            int hidden = size(in, 192);
            alphabet=subset(in,symbols,vocabulary);
            for (int i = 0; i < actions.length; i++) actions[i] = in.readUTF();
            if (!"REMOTE".equals(actions[0])) throw new IOException("semantic planner label");
            embedding = matrix(in, alphabet.length + 4, dim);
            forward = new Direction(in, dim, width);
            backward = new Direction(in, dim, width);
            pre = matrix(in, hidden, 4 * width);
            preBias = vector(in, hidden);
            head = matrix(in, actions.length + 1, hidden);
            headBias = vector(in, actions.length + 1);
            // The reverse stream sees right padding first. Cache exactly those recurrent states.
            pad = new float[length][width];
            float[] u=new float[3*width], v=new float[3*width];
            for (int i = 1; i < length; i++) backward.step(embedding[0], pad[i - 1], pad[i],u,v);
        }

        // R and T are reserved non-literal tokens. Earlier alphabets
        // collapse every name to P (or A) and must keep that encoding.
        boolean tracksAliases() {
            return Arrays.binarySearch(alphabet, 'R') >= 0 && Arrays.binarySearch(alphabet, 'T') >= 0;
        }

        boolean acceptsSymbol(char symbol) {
            return Arrays.binarySearch(alphabet,symbol)>=0;
        }

        Prediction predict(String text) {
            return predict(text, null);
        }

        Prediction predict(String text, float[] testLogits) {
            return infer(text,testLogits,null);
        }

        private Prediction infer(String text, float[] testLogits, float[][] positions) {
            if (text == null || text.isEmpty() || text.length() + 2 > length) return null;
            int n = text.length() + 2, unknown = 0;
            int[] tokens = new int[n];
            tokens[0] = 2;
            tokens[n - 1] = 3;
            for (int i = 1; i < n - 1; i++) {
                int id = Arrays.binarySearch(alphabet, text.charAt(i - 1));
                if (id < 0) unknown++;
                tokens[i] = id < 0 ? 1 : id + 4;
            }
            float[] pool = new float[4 * width];
            Arrays.fill(pool, 0, 2 * width, Float.NEGATIVE_INFINITY);
            float[] state = new float[width], tmp = new float[width];
            float[] u=new float[3*width], v=new float[3*width];
            for (int d = 0; d < 2; d++) {
                Direction rnn = d == 0 ? forward : backward;
                if (d == 1) System.arraycopy(pad[length - n], 0, state, 0, width);
                for (int i = 0; i < n; i++) {
                    int id = tokens[d == 0 ? i : n - 1 - i];
                    rnn.step(embedding[id], state, tmp,u,v);
                    float[] swap = state;
                    state = tmp;
                    tmp = swap;
                    if (positions!=null) {
                        int x=d==0 ? i : n-1-i;
                        if (x<n-1) System.arraycopy(state,0,positions[x],d*width,width);
                    }
                    for (int j = 0; j < width; j++) {
                        int k = d * width + j;
                        pool[k] = Math.max(pool[k], state[j]);
                        pool[2 * width + k] += state[j];
                    }
                }
            }
            for (int i = 2 * width; i < pool.length; i++) pool[i] /= n;
            float[] h = new float[pre.length];
            for (int i = 0; i < h.length; i++) h[i] = Math.max(0, dot(pre[i], pool) + preBias[i]);
            float[] logits = testLogits == null ? new float[head.length] : testLogits;
            for (int i = 0; i < logits.length; i++) logits[i] = dot(head[i], h) + headBias[i];
            return new Prediction(actions, logits, unknown);
        }
    }
}

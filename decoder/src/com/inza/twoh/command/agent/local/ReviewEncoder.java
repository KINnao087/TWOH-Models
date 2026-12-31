package com.inza.twoh.command.agent.local;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * A full-utterance witness, not a command generator. Input contains only
 * the typed tokens. It evaluates an operation, a speech act and the four
 * source pointers independently of the recurrent parser. The read-only
 * weights stay as signed bytes; no native code, GPU, or service is required.
 */
final class ReviewEncoder {
    private static final int FOCUS = 0x46435331;
    private static final int READER = 0x52445231;
    private static final int LITERAL = 0x4c495431;
    private static final int WHOLE = 0x41534b31;
    private static final int COMPACT = 0x52445331;
    private final int width, inner, chunk;
    private final boolean rotary;
    private final float scale;
    private final char[] alphabet;
    private final Quantized table;
    private final float[] positions, cosine, sine;
    private final Norm input;
    private final Stage[] layers = new Stage[4];
    private final Linear action, roles;

    ReviewEncoder(DataInputStream in, String[] labels, boolean relative) throws IOException {
        this(in, labels, relative, 0);
    }

    // The independent literal classifier shares the relative position
    // implementation. It cannot bind an operand or emit a command.
    static ReviewEncoder literal(DataInputStream in, String[] labels) throws IOException {
        return new ReviewEncoder(in,labels,true,LITERAL);
    }

    // Auxiliary scope classes distinguish the addressee and set size;
    // a separate logit asks whether one immediate action suffices.
    // Neither output provides an action vocabulary or argument pointers.
    static ReviewEncoder whole(DataInputStream in, String[] labels) throws IOException {
        return new ReviewEncoder(in,labels,true,WHOLE);
    }

    private ReviewEncoder(DataInputStream in, String[] labels, boolean relative, int classifier) throws IOException {
        boolean word = classifier != 0;
        int layout = in.readInt();
        if (word ? layout != classifier : relative ? layout != FOCUS : layout != READER && layout != COMPACT)
            throw new IOException("review architecture");
        rotary = relative;
        width = classifier == WHOLE ? 48 : word ? 96 : relative ? 128 : layout == COMPACT ? 192 : 512;
        inner = classifier == WHOLE ? 128 : word ? 224 : relative ? 320 : layout == COMPACT ? 512 : 2048;
        int heads = word ? 3 : relative ? 4 : layout == COMPACT ? 6 : 8;
        chunk = width / heads;
        scale = (float) (1.0 / Math.sqrt(chunk));
        int n = in.readUnsignedShort();
        if (n < 20 || n > 3072 || in.readUnsignedShort() != labels.length
                || in.readUnsignedShort() != width || in.readUnsignedShort() != layers.length
                || in.readUnsignedShort() != heads || in.readUnsignedShort() != inner)
            throw new IOException("review shape");
        alphabet = new char[n];
        for (int i=0; i<n; i++) {
            char c = in.readChar();
            if (c == 0 || Character.isSurrogate(c) || i > 0 && c <= alphabet[i-1])
                throw new IOException("review vocabulary");
            alphabet[i] = c;
        }
        for (String op : labels) if (!op.equals(in.readUTF())) throw new IOException("review actions");
        table = new Quantized(in, width, n+4, false);
        positions = relative ? null : vector(in, 64*width);
        cosine = relative ? new float[64*chunk/2] : null;
        sine = relative ? new float[64*chunk/2] : null;
        if (relative) {
            for (int t=0; t<64; t++) for (int k=0; k<chunk/2; k++) {
                float angle = t*(float)Math.pow(128., -2.*k/chunk);
                cosine[t*chunk/2+k] = (float)Math.cos(angle);
                sine[t*chunk/2+k] = (float)Math.sin(angle);
            }
        }
        input = new Norm(in);
        for (int i=0; i<layers.length; i++) layers[i] = new Stage(in);
        action = new Linear(in,width,labels.length+1);
        roles = word ? null : new Linear(in,width,4);
    }

    private static float[] vector(DataInputStream in, int n) throws IOException {
        float[] x = new float[n];
        for (int i=0; i<n; i++) {
            x[i] = in.readFloat();
            if (!Float.isFinite(x[i]) || Math.abs(x[i]) > 128f) throw new IOException("review value");
        }
        return x;
    }

    private static class Quantized {
        final byte[][] data;
        final float[] scales;
        Quantized(DataInputStream in, int cols, int rows, boolean transpose) throws IOException {
            scales = vector(in,rows);
            data = transpose ? new byte[cols][rows] : new byte[rows][cols];
            byte[] scratch = new byte[cols];
            for (int i=0; i<rows; i++) {
                if (scales[i] <= 0f || scales[i] > 1.1f) throw new IOException("review scale");
                byte[] row = transpose ? scratch : data[i];
                in.readFully(row);
                for (int j=0; j<cols; j++) {
                    if (row[j] == -128) throw new IOException("review byte");
                    if (transpose) data[j][i] = row[j];
                }
            }
        }
    }

    private final class Norm {
        final float[] weight, bias;
        Norm(DataInputStream in) throws IOException {
            weight = vector(in,width);
            bias = vector(in,width);
        }
        void apply(float[] x, float[] residual, int n) {
            for (int off=0; off<n*width; off+=width) {
                double sum=0., sq=0.;
                for (int i=off; i<off+width; i++) {
                    if (residual != null) x[i] += residual[i];
                    sum += x[i];
                    sq += (double)x[i]*x[i];
                }
                double mean = sum/width;
                double inverse = 1. / Math.sqrt((rotary ? 1.e-5 : 1.e-12) + Math.max(0.,sq/width-mean*mean));
                for (int i=0; i<width; i++)
                    x[off+i] = (float)((x[off+i]-mean)*inverse)*weight[i]+bias[i];
            }
        }
    }

    private static final class Linear extends Quantized {
        final float[] bias;
        Linear(DataInputStream in, int cols, int rows) throws IOException {
            super(in,cols,rows,true);
            bias = vector(in,rows);
        }
        // Decode four columns at a time, once per request, and share
        // those columns between tokens. Buffer lifetime is this inference.
        void apply(float[] x, float[] y, int rows, float[][] buffer) {
            int height=bias.length, size=data.length;
            float[] u=buffer[0], v=buffer[1], w=buffer[2], z=buffer[3];
            for (int t=0; t<rows; t++) System.arraycopy(bias,0,y,t*height,height);
            for (int k=0; k<size; k+=4) {
                byte[] a=data[k], b=data[k+1], c=data[k+2], d=data[k+3];
                for (int j=0; j<height; j++) {
                    u[j]=scales[j]*a[j]; v[j]=scales[j]*b[j];
                    w[j]=scales[j]*c[j]; z[j]=scales[j]*d[j];
                }
                for (int r=0; r<rows; r++) {
                    int off=r*height, p=r*size+k;
                    float e=x[p], f=x[p+1], g=x[p+2], h=x[p+3];
                    for (int j=0; j<height; j++) y[off+j] += e*u[j]+f*v[j]+g*w[j]+h*z[j];
                }
            }
        }
    }

    private static void softmax(float[] x, int n) {
        float high=x[0];
        for (int i=1; i<n; i++) high=Math.max(high,x[i]);
        double sum=0.;
        for (int i=0; i<n; i++) sum+=x[i]=(float)Math.exp(x[i]-high);
        for (int i=0; i<n; i++) x[i]/=sum;
    }

    private float gelu(float x) {
        if (rotary) return (float)(.5*x*(1.+Math.tanh(.7978845608028654*(x+.044715*x*x*x))));
        // A&S 7.1.26: erf for the absolute-position reader.
        if (x > 7f) return x;
        if (x < -7f) return 0f;
        double v=Math.abs(x)*.7071067811865476;
        double t=1./(1.+.3275911*v);
        double p=(((((1.061405429*t-1.453152027)*t)+1.421413741)*t-.284496736)*t+.254829592)*t;
        double erfc=p*Math.exp(-v*v);
        return (float)(x*(x>0f ? 1.-.5*erfc : .5*erfc));
    }

    private void rotate(float[] qkv, int t, int off) {
        int half=chunk/2;
        for (int i=0; i<half; i++) {
            float x=qkv[off+i], y=qkv[off+half+i];
            int j=t*half+i;
            qkv[off+i]=x*cosine[j]-y*sine[j];
            qkv[off+half+i]=x*sine[j]+y*cosine[j];
        }
    }

    private void attend(int n, float[] qkv, float[] y, float[] p) {
        if (rotary) for (int i=0; i<n; i++) for (int h=0; h<width; h+=chunk) {
            rotate(qkv,i,3*i*width+h);
            rotate(qkv,i,(3*i+1)*width+h);
        }
        Arrays.fill(y,0,n*width,0f);
        for (int h=0; h<width; h+=chunk) for (int i=0; i<n; i++) {
            int q=3*i*width+h;
            for (int j=0; j<n; j++) {
                int k=(3*j+1)*width+h;
                float dot=0f;
                for (int m=0; m<chunk; m++) dot+=qkv[q+m]*qkv[k+m];
                p[j]=dot*scale;
            }
            softmax(p,n);
            int dest=i*width+h;
            for (int j=0; j<n; j++) {
                int v=(3*j+2)*width+h;
                for (int m=0; m<chunk; m++) y[dest+m]+=p[j]*qkv[v+m];
            }
        }
    }

    private final class Stage {
        final Linear projection, output, up, down;
        final Norm first, second;
        Stage(DataInputStream in) throws IOException {
            projection = new Linear(in,width,3*width);
            output = new Linear(in,width,width);
            first = new Norm(in);
            up = new Linear(in,width,inner);
            down = new Linear(in,inner,width);
            second = new Norm(in);
        }
        void apply(int n, float[] x, float[] y, float[] hidden, float[] qkv, float[] p, float[][] buffer) {
            projection.apply(x,qkv,n,buffer);
            attend(n,qkv,hidden,p);
            output.apply(hidden,y,n,buffer);
            first.apply(y,x,n);
            up.apply(y,hidden,n,buffer);
            for (int i=0; i<n*inner; i++) hidden[i]=gelu(hidden[i]);
            down.apply(hidden,x,n,buffer);
            second.apply(x,y,n);
        }
    }

    static final class Scores {
        final float direct;
        final float[] action, logits;
        final float[][] pointers;
        Scores(float[] z, float[] span, int length) {
            direct=(float)(1./(1.+Math.exp(-z[z.length-1])));
            logits=z;
            action=Arrays.copyOf(z,z.length-1);
            softmax(action,action.length);
            if (span == null) { pointers = new float[0][]; return; }
            pointers = new float[4][length];
            for (int k=0; k<4; k++) {
                for (int i=0; i<length; i++) pointers[k][i]=span[i*4+k];
                softmax(pointers[k],length);
            }
        }
        float decline() {
            return Math.min(action[0],1f-direct);
        }
        float support(LearnedCommand plan) {
            if (pointers.length != 4) return 0f;
            float score = action[plan.reading.intent.choice]*direct;
            for (int k=0; k<4; k++) score=Math.min(score,pointers[k][plan.reading.index[k]]);
            return score;
        }
    }

    Scores predict(String s) {
        if (s == null || s.length()<2 || s.length()>SlotSequence.LIMIT) return null;
        int n=s.length()+2;
        float[] x=new float[n*width], y=new float[x.length];
        for (int i=0; i<n; i++) {
            int token;
            if (i==0) token=2;
            else if (i==n-1) token=3;
            else {
                int idx=Arrays.binarySearch(alphabet,s.charAt(i-1));
                token=idx < 0 ? 1 : idx+4;
            }
            byte[] row=table.data[token];
            for (int j=0;j<width;j++)
                x[i*width+j]=row[j]*table.scales[token]+(rotary ? 0f : positions[i*width+j]);
        }
        input.apply(x,null,n);
        float[][] buffer=new float[4][Math.max(Math.max(inner,3*width),action.bias.length)];
        float[] hidden=new float[n*inner], qkv=new float[3*n*width], prob=new float[n];
        for (Stage layer : layers) layer.apply(n,x,y,hidden,qkv,prob,buffer);
        float[] logits=new float[action.bias.length], span=new float[n*4];
        action.apply(x,logits,1,buffer);
        if (roles == null) return new Scores(logits,null,0);
        roles.apply(x,span,n,buffer);
        return new Scores(logits,span,n-1);
    }
}

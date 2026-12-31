package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Map delexicalized character boundaries back to the complete original slots.
 * BOS means no executable instruction. A number or player identifier is
 * always returned whole, never reconstituted from predicted characters.
 */
final class CommandSpan {
    private static final Pattern TOKENS=Pattern.compile("[a-zA-Z_][a-zA-Z_0-9]*|[0-9]+|[。!、]+|.",Pattern.DOTALL);
    final String before,body,after;
    final SemanticModel.Prediction intent;
    final float startConfidence,endConfidence;
    final int first,last;
    private CommandSpan(String text, int[] from,int[] to, int base, SemanticModel.Prediction intent,float[] a,float[] b) {
        this.intent=intent;
        first=best(a);
        last=best(b);
        startConfidence=confidence(a,first);
        endConfidence=confidence(b,last);
        if (first>0 && last>=first) {
            int start=from[base+first-1], limit=to[base+last-1];
            before=text.substring(0,start).trim();
            body=text.substring(start,limit).trim();
            after=text.substring(limit).trim();
        } else {
            before=body=after="";
        }
    }
    /** A high-confidence boundary still cannot split a lexical item such
     * as 钻石镐 into 钻石 and 镐. Inspect before removing either side. */
    boolean wholeSlots(SlotLexicon terms) {
        String left=before.replace(" ",""), core=body.replace(" ","");
        String text=left+core+after.replace(" ","");
        int a=left.length(),b=a+core.length();
        for(int i=0;i<text.length();i++) {
            if(text.charAt(i)<=127)continue;
            int end=terms.longest(text,i);
            if(i<a && a<end || i<b && b<end)return false;
        }
        return true;
    }
    private static int best(float[] logits) {
        int top=0;
        for(int i=1;i<logits.length;i++) if(logits[i]>logits[top])top=i;
        return top;
    }
    private static float confidence(float[] logits,int top) {
        double sum=0;
        for(float z:logits)sum+=Math.exp(z-logits[top]);
        return (float)(1.0/sum);
    }
    // Re-mark the proposed span and ask the shared encoder an independent
    // alignment question. Do not trust an input that already has markers.
    boolean confirmed(String raw,SemanticModel.Projection model) {
        if(model==null || first<=0 || last<first || body.isEmpty())return false;
        String view=DirectiveModel.surfaceView(Normalizer.normalize(raw,Normalizer.Form.NFKC).trim());
        if(view.length()>60 || last>view.length() || view.indexOf('[')>=0 || view.indexOf(']')>=0)return false;
        String marked=view.substring(0,first-1)+"["+view.substring(first-1,last)+"]"+view.substring(last);
        float[] left=new float[marked.length()+1],right=new float[left.length];
        SemanticModel.Prediction p=model.score(marked,left,right);
        return p!=null && intent.action.equals(p.action) && p.accepts(.88f)
                && best(left)==first+1 && best(right)==last+1
                && confidence(left,first+1)>=.76f && confidence(right,last+1)>=.76f;
    }
    // Does the authorization remain when we substitute an unrelated
    // well-formed instruction? No substitute is compiled or dispatched.
    // Compare both action and token endpoints in the joint distribution.
    float substitution(String raw,SemanticModel.Projection model,String replacement,String label,boolean bracket) {
        if(model==null || first<=0 || last<first || body.isEmpty())return 0f;
        String view=DirectiveModel.surfaceView(Normalizer.normalize(raw,Normalizer.Form.NFKC).trim());
        if(last>view.length() || view.indexOf('[')>=0 || view.indexOf(']')>=0)return 0f;
        int a=first+(bracket?1:0),b=a+replacement.length()-1;
        String marked=view.substring(0,first-1)+(bracket?"[":"")+replacement+(bracket?"]":"")+view.substring(last);
        if(marked.length()>62)return 0f;
        float[] start=new float[marked.length()+1],end=new float[start.length];
        SemanticModel.Prediction p=model.score(marked,start,end);
        if(p==null || !p.action.equals(label) || p.unknown>5 || best(start)!=a || best(end)!=b)return 0f;
        return Math.min(p.direct*p.probability,Math.min(confidence(start,a),confidence(end,b)));
    }
    static CommandSpan read(String request,SemanticModel.Projection projection) {
        if(projection==null || request==null || request.isEmpty() || request.length()>88)return null;
        String text=Normalizer.normalize(request,Normalizer.Form.NFKC).trim();
        if(text.length()>88)return null;
        StringBuilder compact=new StringBuilder(),mask=new StringBuilder();
        int[] map=new int[text.length()],from=new int[text.length()],to=new int[text.length()];
        for(int i=0;i<text.length();i++) {
            char c=text.charAt(i);
            if(Character.isSurrogate(c) || Character.isISOControl(c))return null;
            if(c!=' ') {
                map[compact.length()]=i;
                compact.append(c);
            }
        }
        Matcher token=TOKENS.matcher(compact);
        while(token.find()) {
            char c=compact.charAt(token.start());
            int j=mask.length();
            from[j]=map[token.start()];
            to[j]=map[token.end()-1]+1;
            if(c>='0' && c<='9')c='0';
            else if(c>='A' && c<='Z' || c>='a' && c<='z' || c=='_')c='A';
            else if(c=='。' || c=='!' || c=='、')c=',';
            mask.append(c);
        }
        int base=0,end=mask.length();
        while(base<end && mask.charAt(base)==',')base++;
        while(end>base && mask.charAt(end-1)==',')end--;
        String view=mask.substring(base,end);
        if(view.isEmpty() || !view.equals(DirectiveModel.surfaceView(text)))return null;
        float[] left=new float[view.length()+1],right=new float[left.length];
        SemanticModel.Prediction p=projection.score(view,left,right);
        return p==null ? null : new CommandSpan(text,from,to,base,p,left,right);
    }
}

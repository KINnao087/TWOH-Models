package com.inza.twoh.command.agent.local;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Guard against a known status embedded in a longer, unregistered name.
 * Anchors, frequent boundaries and short intervening words are learned
 * from positive training spans. There are no effect IDs or commands in
 * this model. It can only decline, never approve or replace a proposal.
 */
final class EffectBoundary {
    private final String[] left, right, common, previous, next;

    private final String[] units, shortForms, paired;

    EffectBoundary(DataInputStream in, boolean contextual) throws IOException {
        left = set(in,1);
        right = set(in,2);
        common = set(in,1);
        previous = set(in,2);
        next = set(in,2);
        units = contextual ? set(in,1) : null;
        shortForms = contextual ? set(in,2) : null;
        paired = contextual ? set(in,4) : null;
    }

    private static String[] set(DataInputStream in, int width) throws IOException {
        int n = in.readUnsignedShort();
        if (n > 512) throw new IOException("oversized status evidence");
        String[] terms = new String[n];
        for (int i=0;i<n;i++) {
            char[] chars = new char[width];
            for (int j=0;j<width;j++) {
                char c = in.readChar();
                if (!symbol(c) && !(width==4 && j>=2 && "NUP".indexOf(c)>=0))
                    throw new IOException("invalid status vocabulary");
                chars[j]=c;
            }
            terms[i]=new String(chars);
            if (i>0 && terms[i-1].compareTo(terms[i])>=0) throw new IOException("status entry order");
        }
        return terms;
    }

    private static boolean symbol(char c) {
        return c >= '\u4e00' && c <= '\u9fff' || "IMKBH".indexOf(c)>=0;
    }

    private static boolean has(String[] set,String key) {
        return Arrays.binarySearch(set,key)>=0;
    }

    private boolean suffix(String text, int start) {
        return start+2<=text.length() && has(right,text.substring(start,start+2));
    }

    boolean consistent(String view, int pos) {
        // 'pos' is the one-based slot in the delexicalized utterance.
        int end=pos-1;
        // A strong marker on the other side makes even a short
        // interloper relevant. Some frequent edges in the training
        // data only occur after a numeric slot; don't treat those
        // as blanket permission to split an unknown compound.
        boolean closed = units!=null && end>=2 &&
                (suffix(view,pos) || pos<view.length() && view.charAt(pos)=='I' && suffix(view,pos+1));
        if (closed) {
            String last=view.substring(end-1,end);
            if (has(units,last) && Character.isIdeographic(view.charAt(end-2))) return false;
            if (has(left,view.substring(end-2,end-1)) && Character.isIdeographic(view.charAt(end-1))
                    && !has(common,last) && !has(shortForms,view.substring(end-2,end))) return false;
        }
        if (end>=3 && !has(common,view.substring(end-1,end))) {
            int width=closed ? 4 : 3;
            for (int n=1;n<=width && n<end;n++) {
                int j=end-n;
                if (!symbol(view.charAt(j)) || has(left,view.substring(j,j+1))) break;
                if (n>1 && has(right,view.substring(j,j+2))) break;
                if (n>1 && has(left,view.substring(j-1,j))) {
                    if (!has(previous,view.substring(end-2,end))) return false;
                    break;
                }
            }
        }
        for (int i=pos;i<pos+3 && i+2<view.length();i++) {
            if (!symbol(view.charAt(i)) || has(right,view.substring(i,i+2))) break;
            if (i>pos && suffix(view,i+1)) {
                // Repetitions of a single context are not independent
                // evidence for the same suffix in arbitrary contexts.
                String term=view.substring(pos,pos+2);
                return has(next,term) || paired!=null && end>=2 && has(paired,term+view.substring(end-2,end));
            }
        }
        return true;
    }
}

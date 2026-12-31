package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lossless lexical grounding for the learned parser. There are no verbs,
 * request frames or command labels here. An entity, a player name or a number
 * is a single token with a pointer to its original value. E.g. a wool block
 * is one registry word, not a sheep followed by a stray character.
 */
final class SlotSequence {
    private static final Pattern NUM = Pattern.compile("[0-9]+|[零〇一二两三四五六七八九十百千万]+|[俩仨]");
    private static final Pattern NAME = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]{0,15}+");
    private static final Pattern ID = Pattern.compile("minecraft:[a-z0-9_]+");
    private static final Pattern TRIVIA = Pattern.compile("[。!！,，?？:：;；、…]+");
    static final int LIMIT = 62;
    final String input;
    final String[] words;
    final int[] numbers;
    final SlotLexicon.Entry[] entries;

    private SlotSequence(String s,String[] words,int[] numbers,SlotLexicon.Entry[] entries) {
        input=s;
        this.words=words;
        this.numbers=numbers;
        this.entries=entries;
    }
    private static char type(SlotLexicon.Entry v) {
        int kinds=(v.mob!=null?1:0)+(v.item!=null?1:0)+(v.enchant!=null?1:0)+(v.effect!=null?1:0);
        if(kinds>1)return 'B';
        return v.mob!=null?'M':v.item!=null?'I':v.effect!=null?'S':'H';
    }
    private static boolean roman(char c) {
        return c>='A' && c<='Z' || c>='a' && c<='z' || c=='_';
    }
    static SlotSequence tokenize(String raw,SlotLexicon lexicon) {
        if (raw==null || raw.length()>128)return null;
        String text=Normalizer.normalize(raw,Normalizer.Form.NFKC).trim();
        int n=text.length();
        if(n<2 || n>128)return null;
        StringBuilder tokens=new StringBuilder();
        String[] parts=new String[Math.min(n,LIMIT)+1];
        int[] values=new int[parts.length];
        Arrays.fill(values,-1);
        SlotLexicon.Entry[] matches=new SlotLexicon.Entry[parts.length];
        Matcher num=NUM.matcher(text), id=ID.matcher(text), name=NAME.matcher(text), punct=TRIVIA.matcher(text);
        for(int i=0;i<n;) {
            char c=text.charAt(i);
            if(c==' '){i++;continue;}
            int at=tokens.length()+1;
            if(at>LIMIT || Character.isISOControl(c) || Character.isSurrogate(c))return null;
            int j=i+1;
            SlotLexicon.Entry e=null;
            if(punct.region(i,n).lookingAt()){
                j=punct.end();
                c=c=='?'?'?':',';
            }else if(id.region(i,n).lookingAt()){
                j=id.end();
                e=lexicon.byId(text.substring(i+10,j));
                if(e==null)return null;
                c=type(e);
            }else if(roman(c)){
                if(!name.region(i,n).lookingAt())return null;
                j=name.end();
                if(j<n && (roman(text.charAt(j)) || Character.isDigit(text.charAt(j))))return null;
                c='P';
            }else{
                int end=c>127?lexicon.longest(text,i):i;
                j=c>127?RoleVocabulary.end(text,i,end):i;
                String spelling=text.substring(i,j);
                String alias=j>i?RoleVocabulary.id(spelling):null;
                if(j>i)e=lexicon.byId(j>end?alias:spelling);
                if(e!=null)c=alias!=null && alias.endsWith("_chestplate") && alias.equals(e.item)?'K':type(e);
                else if(num.region(i,n).lookingAt()){
                    j=num.end();
                    int value=c=='俩'?2:c=='仨'?3:Utterance.integer(text.substring(i,j));
                    if(value<0)return null;
                    values[at]=value;
                    c=value==1?'U':'N';
                }else{
                    j=i+1;
                    if(Character.UnicodeScript.of(c)!=Character.UnicodeScript.HAN && "“”「」『』()~^+-.".indexOf(c)<0)return null;
                }
            }
            tokens.append(c);
            parts[at]=text.substring(i,j);
            matches[at]=e;
            i=j;
        }
        if(tokens.length()<2)return null;
        return new SlotSequence(tokens.toString(),parts,values,matches);
    }
}

package com.inza.twoh.command.agent.local;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Match a short sentence against whole, licensed morphemes. Dynamic
 * programming avoids exponential backtracking on repeated polite prefixes. */
final class PhraseCover {
    private final Map<Character,List<String>> terms=new HashMap<>();
    PhraseCover(String... dictionaries) {
        for(String list:dictionaries)for(String t:list.split(" ")) {
            if(t.isEmpty())continue;
            List<String> options=terms.computeIfAbsent(t.charAt(0),k->new ArrayList<>());
            if(!options.contains(t))options.add(t);
        }
    }
    boolean covers(String s) {
        if(s.length()>88)return false;
        boolean[] ok=new boolean[s.length()+1];
        ok[0]=true;
        for(int i=0;i<s.length();i++) {
            if(!ok[i])continue;
            List<String> candidates=terms.get(s.charAt(i));
            if(candidates==null)continue;
            for(String word:candidates)if(s.startsWith(word,i))ok[i+word.length()]=true;
        }
        return ok[s.length()];
    }
}

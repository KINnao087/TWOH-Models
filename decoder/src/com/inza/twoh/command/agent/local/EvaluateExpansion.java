package com.inza.twoh.command.agent.local;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Locale;

/** Compare the complete decoded command(s), not just the intent. */
public final class EvaluateExpansion {
    static String target(LocalPlan p) {
        if (p == null) return "@api";
        switch (p.kind.name()) {
            case "NOTICE": return "@notice";
            case "ARMOR": return "give @s minecraft:" + p.value + "_helmet 1|give @s minecraft:" + p.value
                    + "_chestplate 1|give @s minecraft:" + p.value + "_leggings 1|give @s minecraft:" + p.value + "_boots 1";
            case "SUMMON": return "@repeat " + p.count + " summon minecraft:" + p.value + " ~ ~ ~";
            case "LIGHTNING": return "@storm " + p.radius + " " + p.count;
            default: return p.value;
        }
    }
    public static void main(String[] args) throws Exception {
        ModelFiles.useServerDirectory(Paths.get(args[0]));
        if (!LocalInterpreter.available()) throw new AssertionError("no model");
        for (int i=1;i<args.length;i+=2) {
            long[] durations=new long[300000];
            int local=0, exact=0, wrong=0, deferred=0, n=0, positives=0;
            try(BufferedReader reader=Files.newBufferedReader(Paths.get(args[i]),StandardCharsets.UTF_8);
                BufferedWriter output=Files.newBufferedWriter(Paths.get(args[i+1]),StandardCharsets.UTF_8)) {
                for(String text;(text=reader.readLine())!=null;){
                    String[] cols=text.split("\t",-1);
                    if(cols[0].equals("source"))continue;
                    String source=cols.length==7?cols[3]:cols[1];
                    String gold=cols.length==7?cols[4]:cols[2];
                    if(gold.equals("@remote"))gold="@api";
                    long t=System.nanoTime();
                    LocalPlan plan=LocalInterpreter.plan(source);
                    durations[n++]=System.nanoTime()-t;
                    String got=target(plan);
                    if(!got.equals("@api"))local++;
                    if(!gold.equals("@api"))positives++;
                    if(gold.equals(got))exact++;
                    else if(got.equals("@api"))deferred++;
                    else wrong++;
                    output.write(source+"\t"+gold+"\t"+got+"\n");
                }
            }
            Arrays.sort(durations,0,n);
            System.out.printf(Locale.ROOT,"%s n=%d local=%d positives=%d exact=%d deferred=%d wrong=%d p95=%.3fms%n",
                    args[i],n,local,positives,exact,deferred,wrong,durations[(int)(n*0.95)]/1e6);
        }
    }
}

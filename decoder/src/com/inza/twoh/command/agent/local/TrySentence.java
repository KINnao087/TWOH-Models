package com.inza.twoh.command.agent.local;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * Human acceptance console, not a command source. Do not invoke Minecraft,
 * read a save, make network requests, store input, or use a shell for input.
 */
public final class TrySentence {
    private TrySentence() {}
    private static void display(PrintWriter out, LocalPlan plan) {
        if (plan == null) {
            out.println("转交上层：本地未执行。试句工具不调用 API。");
            return;
        }
        switch (plan.kind) {
            case NOTICE:
                out.println("提示：" + plan.value);
                break;
            case ARMOR:
                out.println("本地计划：发放四件防具");
                for (String line: plan.armorCommands()) out.println("  /" + line);
                break;
            case LIGHTNING:
                out.printf("本地计划：以发起者为中心，半径 %d 格，落雷 %d 次。落点须在游戏内检查。%n",plan.radius,plan.count);
                break;
            case SUMMON:
                out.printf("本地计划：重复 %d 次  /summon minecraft:%s ~ ~ ~%n", plan.count, plan.value);
                break;
            case SINGLE:
                out.println("本地计划：/" + plan.value);
                if (plan.heldItem!=null) out.println("还需检查手持物品：" + plan.heldItem);
                break;
            default: throw new AssertionError(plan.kind);
        }
    }
    public static void main(String[] args) throws Exception {
        if (args.length!=1) throw new IllegalArgumentException("Expected a local model directory");
        Console cli=System.console();
        PrintWriter out=cli==null
            ? new PrintWriter(new OutputStreamWriter(System.out,StandardCharsets.UTF_8),true)
            : cli.writer();
        BufferedReader reader=cli==null
            ? new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8)) : null;
        out.println("TWOH 现实覆写 · 离线试句");
        out.println("只显示本地计划，不进入游戏、不执行、不联网。@s 指发起者。");
        out.println("此处不加载存档、在线玩家或其它模组的注册表。空行回车退出。");
        long start=System.nanoTime();
        ModelFiles.useServerDirectory(Paths.get(args[0]));
        if (!LocalInterpreter.available()) throw new IllegalStateException("未找到配套的本地模型");
        out.printf(Locale.ROOT,"模型初始化 %.1f ms%n",(System.nanoTime()-start)*1.0e-6);
        out.flush();
        for (;;) {
            String input=reader==null ? cli.readLine("%n> ") : reader.readLine();
            if (input==null || input.trim().isEmpty()) break;
            if (input.length()>128 || input.indexOf('\t')>=0) {
                out.println("请每行输入一句，不超过 128 个字符，不含制表符。");
                out.flush();
                continue;
            }
            long t=System.nanoTime();
            LocalPlan plan=LocalInterpreter.plan(input);
            double elapsed=(System.nanoTime()-t)*1.0e-6;
            out.printf(Locale.ROOT,"[%.1f ms] ",elapsed);
            display(out,plan);
            out.flush();
        }
    }
}

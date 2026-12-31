package com.inza.twoh.command.agent.local;

/**
 * EN: A single bounded server action. A null plan means "delegate", never "already executed".
 * 中文：本地只产出一项明确操作。空计划表示交给已有 API，绝不表示已执行。
 */
public final class LocalPlan {
    public enum Kind { SINGLE, LIGHTNING, NOTICE, ARMOR, SUMMON }

    public final Kind kind;
    public final String value;
    public final int radius;
    public final int count;
    public final String heldItem, holder;
    private final String kitRecipient;

    private LocalPlan(Kind kind, String value, int radius, int count) {
        this(kind, value, radius, count, null, null);
    }

    private LocalPlan(Kind kind, String value, int radius, int count, String heldItem, String holder) {
        this(kind,value,radius,count,heldItem,holder,"@s");
    }

    private LocalPlan(Kind kind,String value,int radius,int count,String heldItem,String holder,String recipient) {
        this.kitRecipient=recipient;
        this.kind = kind;
        this.value = value;
        this.radius = radius;
        this.count = count;
        this.heldItem = heldItem;
        this.holder = holder;
    }

    static LocalPlan single(String command) {
        return new LocalPlan(Kind.SINGLE, command, 0, 1);
    }

    static LocalPlan armor(String material) {
        return new LocalPlan(Kind.ARMOR, material, 0, 4);
    }

    static LocalPlan armor(String material,String recipient) {
        if (recipient==null || !recipient.matches("[a-zA-Z0-9_]{2,16}")) return null;
        return new LocalPlan(Kind.ARMOR,material,0,4,null,null,recipient);
    }

    static LocalPlan summon(String mob, int count) {
        return new LocalPlan(Kind.SUMMON, mob, 0, count);
    }

    public boolean isBatch() {
        return kind == Kind.LIGHTNING || kind == Kind.ARMOR || kind == Kind.SUMMON;
    }

    public java.util.List<String> armorCommands() {
        if (kind != Kind.ARMOR) throw new IllegalStateException();
        String prefix = "give " + kitRecipient + " minecraft:" + value + "_";
        return java.util.Arrays.asList(prefix + "helmet 1", prefix + "chestplate 1",
                prefix + "leggings 1", prefix + "boots 1");
    }

    static LocalPlan enchant(String command, String heldItem, String holder) {
        return new LocalPlan(Kind.SINGLE, command, 0, 1, heldItem, holder);
    }

    static LocalPlan storm(int radius, int count) {
        // Even the bounding square cannot contain more distinct block centres.
        // The exact disk and loaded terrain are checked later at the player's position.
        int side = radius * 2 + 1;
        if (count > side * side) return notice("落雷半径过小，无法容纳这么多不同的落点。");
        return new LocalPlan(Kind.LIGHTNING, "", radius, count);
    }

    static LocalPlan notice(String text) {
        return new LocalPlan(Kind.NOTICE, text, 0, 0);
    }
}

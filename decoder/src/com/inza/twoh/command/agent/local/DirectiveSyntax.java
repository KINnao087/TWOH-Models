package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/** Normalize nominal clock expressions and request morphology without
 * removing any target, negation, condition, or sequencing operator. */
final class DirectiveSyntax {
    private DirectiveSyntax() {}
    private static final String HOUR="(?:太阳刚?升起|太阳刚?落山|太阳下山|日出|日落|黎明|黄昏|破晓|天亮|白天|晚上|夜晚|午夜|半夜|正午|中午|深夜|夕阳西下)";
    private static final Pattern CLOCK_NOUN=Pattern.compile(
            "(到|成|为|要|选|定在|调回|改回|切回|用|按|调至)("+HOUR+")(?:的时候|的?那(?:一)?刻|的?时分)(?=$|就|可|[吧啊呀呢哈啦,。!？?])");
    private static final Pattern TOPIC=Pattern.compile(
            "((?:游戏|世界|当前|现在|这个世界的|这个档的)?(?:天气|时间|难度|模式|日夜交替|天气循环|死亡不掉落))(?:这(?:一)?项|这一栏|这个选项|这一项设置)(?=[,调改设开关切])");
    private static final Pattern REQUEST=Pattern.compile(
            "(?:^|(?<=,))(?:请问)?能否(?=帮|给|替|把|将|为|让|帮忙|调|改|设置|切换|换成|清除|去掉|传送|来|附|发|送|刷|召|下场雨|下上|开|关)");
    private static final Pattern CLEAR_ALL=Pattern.compile(
            "^(?:一个也?都?|一个都|一个也)别留[,，](?=.*(?:全部|所有|全身|一切).{0,8}(?:药效|药水|状态|效果))");
    private static final Pattern DESCRIPTOR=Pattern.compile(
            "(?:下次(?:我|自己)?(?:死亡|死了|阵亡|挂了|重生|复活)(?:时|后)?[,，]?)(?=.{0,16}(?:复活点|重生点|在.{1,20}(?:重生|复活)))");
    private static final Pattern POSITION_ALIAS=Pattern.compile("(?<=我)(?:的)?(?:脚边|脚底下|现在这块|脚下这边|眼下的位置|踩着的这块|踩的这块|站的这个格子)");
    private static final Pattern QUESTION=Pattern.compile(
            "(?<![可就才这会如想能也还行])(?:可以吗|行吗|好吗|好不好|可以不|成不|行不行|可以么)(?:[呀啊呢嘛])?[。!?？]*$");
    private static final Pattern IMPERATIVE=Pattern.compile(
            "(?:给|帮|拜托|请|麻烦|改|设|调|切|换|拨|下场|拉|复活点|重生点|召|刷|传|拿|弄|加|减|清|去掉|发|移除|停|附|开|关|禁用|启用|取消|让)");
    private static final Pattern LEARN=Pattern.compile(
            "是不|能不|可不|会不|能否|是吗|能吗|为什么|怎么|如何|是否|告诉|原理|解释|演示|意思|知道|请教|测试一下能|有什么|能用|支持|假设|如果|要是|之后|的话|别|不要|不能|说的|你会|你的|这样做|有办法|有可能|提示|命令|指令|适合|比如|例子|听说|需要什么|用法|介绍");
    static String rewrite(String raw) {
        String t=CLOCK_NOUN.matcher(raw).replaceAll("$1$2")
                .replace("夕阳西下","日落").replace("存档时间","世界时间")
                .replace("个小时","小时").replace("钟头","小时")
                .replace("正面和负面状态","全部状态").replace("负面和正面状态","全部状态")
                .replace("药效清零","药效清空").replace("状态清零","状态清空").replace("效果清零","效果清空")
                .replace("药效全解","药效清除").replace("状态全解","状态清除").replace("效果全解","效果清除")
                .replace("一共召","总共召").replace("一次性放","生成").replace("我踩的这块","我脚下这块")
                .replace("大伙儿要看","镜头要看").replace("大伙要看","镜头要看")
                .replace("个人重生点请落在","个人重生点请设置在").replace("传送一次,","传送,").replace("传一次,","传,");
        t=POSITION_ALIAS.matcher(t).replaceAll("脚下");
        t=TOPIC.matcher(t).replaceAll("$1");
        t=CLEAR_ALL.matcher(t).replaceFirst("");
        if (t.contains("复活") || t.contains("重生")) {
            t=DESCRIPTOR.matcher(t).replaceFirst("");
            t=t.replace("个人复活位置","个人复活点").replace("个人重生位置","个人重生点")
                    .replace("复活位置","复活点").replace("重生位置","重生点")
                    .replace("复活落点","复活点").replace("复活地点","复活点").replace("复活点放","复活点设在")
                    .replace("重生点放","重生点设在").replace("坐标写","坐标是");
        }
        if (t.contains("经验")) {
            t=t.replace("经验级数","经验等级").replace("多算了","多发了").replace("漏算了","少发了")
                    .replace("经验进度条","经验条").replace("经验往下调","经验扣").replace("经验往上调","经验加")
                    .replace("给我自己来","给我来").replace("手动扣","扣").replace("帮我调好","帮我设好");
        }
        if (t.contains("难度") || t.contains("模式")) {
            t=t.replace("我说的是世界难度","指的是难度").replace("我说的是游戏难度","指的是难度")
                    .replace("难度我说错了,是","难度请调成").replace("再帮我调回","帮我调回");
        }
        if (t.contains("传") || t.contains("拉") || t.contains("瞬移")) {
            t=t.replace("的玩家拉过来","拉过来").replace("传他那边","传到他那边").replace("丢到","传到")
                    .replace("拉一下掉队的","拉一下").replace("那边瞅瞅","那边").replace("会合","集合");
        }
        t=REQUEST.matcher(t).replaceAll("请");
        if (IMPERATIVE.matcher(t).find() && !LEARN.matcher(t).find()) t=QUESTION.matcher(t).replaceFirst("");
        return t;
    }
}

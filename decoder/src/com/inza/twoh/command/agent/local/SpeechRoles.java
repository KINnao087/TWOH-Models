package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Context-dependent meanings of words that can also introduce a question,
 * a quotation or a multi-step task. This view is only for role checks. All
 * quantities, recipients, IDs and coordinates still bind to the original.
 */
final class SpeechRoles {
    private SpeechRoles() {}
    private static final Pattern INSTRUMENT=Pattern.compile(
            "(?:拍摄?|录制?|制作|做|为了?)((?:[\\p{IsHan}]{0,4})教程)(?!里|中|上|的文字|上说)");
    private static final Pattern EXAMINE=Pattern.compile(
            "(?:这(?:次|回)是为了|方便|用来|以便|为|为了|我想|我要|我得|我准备|我现在要)(?:检查|确认|测量|观察|查看)(?:落点|视野|方块|位置|距离|站位|终点|坐标轴|区块范围|位移|位移距离|偏移|目标位置|传送范围)");
    private static final Pattern MAP_LABEL=Pattern.compile(
            "(?:检查点|交易所|补给站|传送门|农场|旅店|城门|广场|落点|测试间|展示厅|演示区|练习场|安全区|村口|铁匠铺|起点|入口|营地|集合点|坐标轴)");
    private static final Pattern WEATHER_CORRECTION=Pattern.compile(
            "^(?:这次|我|刚才|之前|现在|天气)?(?:别搞错了|点错天气了|弄错了|选错天气了|天气选错了|改主意了)[,]");
    private static final Pattern EFFECT_PURPOSE=Pattern.compile(
            "(需要S|需要S效果|需要S状态)才能(?=观察|验证|对比|测试|看|拍|录|试|游|跑|检查|生存|对照)");
    private static final Pattern REWARD=Pattern.compile(
            "(?:按|根据)(?:平时|刚才|刚刚|刚|之前|昨天)?(?:核准|确认|分配|计算|商定|决定|约定)(?:好)?的(?:数量|份额|量|奖励|数目|金额)");
    private static final Pattern REPETITION=Pattern.compile(
            "(?:按)?连续(?:失误|犯规|赢了|战败|违规|迟到|获胜|失败|闯关)");
    private static final Pattern AUTHOR=Pattern.compile(
            "(^|,)(?:我|我本人|玩家)?(?:需要|准备|得|想|要)(?:用来)?(?:演示|测试|看|展示|验证|试试|复原)(?:效果|数据|药效|强度|药水|存档|配置|功能|时长|变化|动画|视野|等级)(?:了)?(?=,|$)");

    static String neutral(String text,String action) {
        String s=text;
        if (has(s,"按规定","核准","商定","约定","按刚","按之前")) s=REWARD.matcher(s).replaceAll("按指定量");
        if (s.contains("教程")) s=INSTRUMENT.matcher(s).replaceAll("拍教学片").replace("教学片","视频");
        if (s.contains("用来") || s.contains("验证") || s.contains("测试")) s=AUTHOR.matcher(s).replaceAll("$1试用");
        if (action.startsWith("TP_") || action.equals("MOVE") || action.equals("SPAWNPOINT")) {
            if (has(s,"C","格","坐标","位置","脚下","来到","传到","送到")) {
                s=EXAMINE.matcher(s).replaceAll("为了实验");
                s=MAP_LABEL.matcher(s).replaceAll("地点");
                s=s.replace("具体位置是C","落点C").replace("具体位置是","位置是").replace("确认区块范围","核对区块");
            }
        } else if (action.equals("EFFECT")) {
            s=EFFECT_PURPOSE.matcher(s).replaceAll("$1以便");
            s=s.replace("模拟战","训练赛").replace("装备测评","性能试验").replace("竞技场模拟","竞技场演示");
        } else if (action.equals("CURE") || action.equals("CLEAR_EFFECTS")) {
            s=s.replace("取消给我加的","去除给我加的").replace("取消给P加的","去除给P加的");
        } else if (action.equals("GIVE")) {
            s=s.replace("说好的N","约定的N").replace("上一批","前批").replace("队里补给还没发完","队里需要补给")
                    .replace("这批货由队友保管","这批货有人保管").replace("这一份留给同队的人","这份是队友的");
        } else if (action.equals("SUMMON")) {
            s=s.replace("批量召","召").replace("批量生成","生成").replace("连刷N","刷N")
                    .replace("我已经走到指定位置","我已经到场").replace("同一格","原地").replace("同N格","原地");
        } else if (action.startsWith("XP_")) {
            s=REPETITION.matcher(s).replaceAll("比赛结果");
            s=s.replace("经验写入","经验设成").replace("经验值写入","经验值设成").replace("要显示N级","设成N级")
                    .replace("按规定扣","扣").replace("原因是影响比赛","原因是犯规");
        } else if (action.equals("RAIN") || action.equals("THUNDER") || action.equals("CLEAR")) {
            s=WEATHER_CORRECTION.matcher(s).replaceFirst("");
        } else if (action.startsWith("TIME_")) {
            s=s.replace("不是要往后加","以此为准").replace("这是我要的","这是目标的").replace("我说的是","我指的是");
        }
        return s;
    }
}

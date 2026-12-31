package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

/**
 * The disk sampler only emits distinct block centres. "落点不重复" is therefore
 * an exact constraint we implement, not a general license to discard negation.
 * These rewrites feed the intent network AND the bounded two-slot parser.
 */
final class DistributedStrikes {
    private static final String N = "(?:[0-9]{1,4}|[零〇一二两三四五六七八九十百千]{1,7})";
    private static final String PLACE = "(?:格子?|方块|处|位置|地点|落点|坐标|地方|点位|点)";
    private static final String DISTINCT = "(?:随机落点|随机位置|随机选点且|每发位置|每道位置|每个点位|落点|位置|坐标|格子?|点位|点|地方|地点|每(?:一)?(?:道|个落点|个位置)|所有(?:落点|位置|坐标))?"
            + "(?:要|必须|都要|都|全要|保证|要保证|互相|互|全|随机且)?"
            + "(?:(?:不要|别|不能|不许|禁止|不得|不可|不)(?:有|出现|再)?(?:打重复的点|劈重复的点|重复位置|重复落点|重复劈|重复|重号|重样|重合|重叠|叠点|叠在一起|相同|撞点|打重了?|劈重了?|重了?)"
            + "|(?:别|不要|不许|不能|不准|不可|禁止)(?:都)?(?:集中|劈|打|落|落到|落在|挤|放|选|打在|劈在)?(?:到|在)?同(?:一|1)个?" + PLACE
            + "|(?:各|互|都|完全)?(?:不同|不一样|不相同)|去重|分开落|分开打|分开劈|岔开|分散开|分开|唯一)";
    private static final Pattern UNIQUE_CLAUSE = Pattern.compile(
            "(?:^|,)(?:" + DISTINCT + "|(?:每道|每个落点|每个坐标)(?:都)?(?:占一个位置|只能用一次|只用一次)|"
            + "(?:各自?|每一?道)(?:随机)?(?:选|找|挑|占|用|换)(?:一|1)个?(?:不同的?|不重复的?|新的?)" + PLACE + "|"
            + "(?:每个落点|(?:每个?点|每个?格|每个位置|一格|一点|一个点|一个位置)(?:最多|只|至多))(?:打|劈|落)?(?:一|1)(?:次|发|道|下)|每个(?:位置|落点|格子?|方块)(?:都)?只(?:准|能)?(?:劈|落|打)?(?:一|1)(?:次|发|道|下)|一(?:个)?(?:点|格|地|地方|处)一(?:道|发|下|次)(?:别重合|别重复)?|每道随机一个新落点|抽过的点去掉|同一(?:个)?(?:地方|格子?)只落一次)"
            + "(?:吧|啊|呀|哈|哦|哇|呗|啦)?(?=,|$)");
    // A single strike at each of N distinct random locations is exactly N strikes.
    // Do not generalise this to arbitrary multipliers, rings, entities or a grid.
    private static final Pattern ONE_AT_EACH = Pattern.compile(
            "(?:随机|随便|任意)?(?:找|选|取|选择|选取|抽|抽取|挑|挑选|选出|找出|挑出|点|打|劈|轰|落)"
            + "(" + N + ")(?:个)?(?:不重复的?随机|随机的?|不重复的?|不重样的?|不一样的?|不同的?|分散的?)?" + PLACE
            + "(?:打雷|落雷|降雷|召唤闪电|落下闪电|打闪电|放闪电|劈雷)?(?:,)?"
            + "(?:各自?|分别|每一?个?" + PLACE + "|一(?:个)?(?:点|格|处))"
            + "(?:都|各自?|分别)?(?:只)?(?:召唤|召|降下|降|落下|落|招|劈下|打下|来|劈|打|放)?"
            + "(?:一|1)(?:道|发|记|下|次|个|束)(?:天雷|雷电|闪电|雷)?(?![0-9零一二两三四五六七八九十百千])");
    private static final Pattern DISTINCT_ADJECTIVE = Pattern.compile(
            "(?:不重复|不重叠|不重样|不重合|不同落点|不同位置|各不相同的落点)的(?=闪电|天雷|雷击|雷电|落雷)");
    private static final Pattern TOSS = Pattern.compile("(?:投|甩|炸)(?=" + N + "(?:发|个|束|道|下|记|次)(?:天雷|雷电|落雷|雷|闪电))");
    private static final Pattern LOCATION = Pattern.compile(
            "(" + N + "个)(?:不同的?|不重复的?|不重样的?|各不相同的?)(?:落点|地方|地点|点位|格子?|方块|位置|点|坐标)");
    private static final Pattern RADIUS = Pattern.compile("(?<![A-Za-z0-9_])(?:[Rr]=|半径=)(?=[0-9])");
    private static final Pattern TIMES = Pattern.compile("((?:闪电|落雷|雷电|天雷|雷击|雷))[xX×](?=[0-9])");
    // Repetition of the location constraint is harmless. Never discard
    // "每秒", "每格" or a count attached to an additional target.
    private static final Pattern RANDOM_EACH = Pattern.compile(
            "(?:^|,)(?:每次|每发|每道|每一下|每一道)(?:都)?随机(?:落点|选点|找位置|选位置|选择位置|选择落点|找落点|挑位置|换位置|选择落点位置)(?:吧|啊)?(?=,|$)");
    private static final Pattern SINGLE_POINT = Pattern.compile(
            "(?:随机|随便|任意)(?:挑|找|选择|选|抽)(?:一|1)个(?:点|位置|地方|落点|坐标)(?:,)?(?:劈|来|打|降下|放|召唤|落下)(?:一|1)(?:次|道|记|发|个)(?:天雷|雷电|闪电|雷)");
    private static final Pattern NEEDED = Pattern.compile("半径|方圆|周围|附近|周边|离我|距我|距离我|[Rr]=|范围|格内|米内|以我|我身边|我这儿");
    private static final Pattern WRONG_AXIS = Pattern.compile("每隔|每秒|每次|外圈|圆周|圆环|边缘|直径|同心|最少|至少|间距|相距|间隔|坐标为|直线|排成|附近的|每人|每只|每头|都劈在|都打在");

    private DistributedStrikes() {}

    static String normalize(String text) {
        if (text.contains("半径") && (text.contains("闪电") || text.contains("雷"))) {
            text = text.replace("取我当前坐标为", "以我为").replace("以我当前坐标为", "以我为")
                    .replace("取我的位置为", "以我为").replace("取我所在位置为", "以我为")
                    .replace("作用半径", "半径").replace("半径设到", "半径为");
        }
        if (text.contains("我的坐标为") || text.contains("我当前的坐标为")) {
            text = text.replace("以我的坐标为中心", "以我为中心").replace("以我当前的坐标为中心", "以我为中心")
                    .replace("以我的坐标为圆心", "以我为圆心").replace("以我当前的坐标为圆心", "以我为圆心");
        }
        if (text.contains("随机") && text.contains("每")) text = RANDOM_EACH.matcher(text).replaceAll("");
        if ((!text.contains("雷") && !text.contains("闪电") && !text.contains("劈"))
                || !NEEDED.matcher(text).find() || WRONG_AXIS.matcher(text).find()) return text;
        // Preserve numeric boundaries. A space between two digits is never a multiplier.
        if (text.matches(".*[0-9零一二两三四五六七八九十百千] +[0-9零一二两三四五六七八九十百千].*")) return text;
        String s = SpokenEnvelope.trim(text.replace(" ", ""));
        s = SINGLE_POINT.matcher(s).replaceAll("随机召唤1道闪电");
        s = s.replace("以施法者为中心", "以我为中心").replace("以施法者为圆心", "以我为圆心")
                .replace("释放者所在位置为圆心", "以我为圆心").replace("施法者所在位置为中心", "以我为中心")
                .replace("以我的当前位置为中心", "以我为中心").replace("以我的位置为中心", "以我为中心")
                .replace("以我的位置为圆心", "以我为圆心").replace("把我当作圆心", "以我为圆心")
                .replace("以我本人为中心", "以我为中心").replace("在我身边的半径", "我周围半径")
                .replace("水平半径", "半径").replace("圆形区域", "范围").replace("我的周边", "我周围")
                .replace("附近范围内", "周围").replace("的半径之内", "以内").replace("格的范围里", "格内")
                .replace("随机选择打哪儿", "随机落点").replace("随机选择位置", "随机选点")
                .replace("随机挑选落点", "随机选点").replace("随机打在地表", "随机落在地表")
                .replace("闪电实体", "闪电").replace("地表落雷点", "落点").replace("布置", "放")
                .replace("道数是", "数量是").replace("落雷数", "雷数").replace("雷击数", "雷数")
                .replace("落雷数量", "数量").replace("闪电数量", "数量").replace("凑够", "总共")
                .replace("放进我附近", "放在我周围").replace("全打在我周围", "都在我周围");
        s = s.replace("以我这儿为圆心", "以我为圆心").replace("以我这里为中心", "以我为中心")
                .replace("选点且别劈同一处", "选点").replace("随机打在不同地方", "随机")
                .replace("以我的坐标为中心", "以我为中心")
                .replace("以我为中心往外", "以我为中心半径").replace("想看闪电雨,", "")
                .replace("画个半径", "划个半径").replace("画一个半径", "划个半径")
                .replace("离我最多", "离我不超过").replace("离我最远", "离我不超过")
                .replace("圈子按我为中心", "以我为中心").replace("圈子以我为中心", "以我为中心")
                .replace("我站的这个位置", "我站的位置").replace("往外算起", "算起")
                .replace("我这里往外", "我这里周围").replace("我这儿往外", "我这里周围")
                .replace("我脚底下往外", "我脚下周围").replace("我脚下往外", "我脚下周围")
                .replace("个不同的位置", "个位置").replace("不重复的落雷点", "落点")
                .replace("不同的落点", "落点");
        s = DISTINCT_ADJECTIVE.matcher(s).replaceAll("");
        s = TOSS.matcher(s).replaceAll("召唤");
        s = RADIUS.matcher(s).replaceAll("半径");
        s = TIMES.matcher(s).replaceAll("$1数量");
        s = ONE_AT_EACH.matcher(s).replaceAll("随机召唤$1道闪电");
        s = UNIQUE_CLAUSE.matcher(s).replaceAll("");
        s = LOCATION.matcher(s).replaceAll("$1位置");
        return s.replace("选点不放回", "选点").replace("的不同位置", "的位置").replace("分散开来", "分散")
                .replace("随机分到", "随机落到").replace("随机散布", "随机分布")
                .replace("随机铺开", "随机分散").replace("随机摊到", "随机落到")
                .replace("范围半径", "半径").replace("半径不要超过", "半径")
                .replace("距离限制在", "距离我不超过").replace("离我不远于", "离我不超过")
                .replace("半径以内", "半径内").replace("距离我最多", "距离我不超过")
                .replace("我站这儿", "我这里").replace("就用我当圆心吧", "以我为圆心")
                .replace("在我这儿开个", "以我为中心").replace("往外算半径", "半径")
                .replace("随机打散", "随机分散").replace("随机撒开", "随机分散")
                .replace("随机雷阵", "随机落雷").replace("雷击次数", "雷数")
                .replace("随机雷暴", "随机落雷").replace("随机分在", "随机落在")
                .replace("位置分开", "分散").replace("落点分开", "分散")
                .replace("落雷点", "落点").replace("随机找点", "随机找位置");
    }
}

package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Parse the subject, count and place in different orders. No radius, delay,
 * group names, player selectors, extra entities or conditions here. A mob
 * ID must come from exactly one recognized noun, never from the logits.
 */
final class CountedMob {
    private CountedMob(){}
    private static final Pattern CREATE=Pattern.compile("召唤|召(?!唤物|唤师)|呼唤|刷(?!怪蛋|怪笼)|生成|叫出|叫来|变出|放出|弄出|招来|招出");
    private static final Pattern SIZE_WORDS=Pattern.compile("N(?:只|匹|头|个|条|名|位|艘|辆|M)|(?:数量|总数|数量为|数量是|数量定|数目|数量定为|数量定在|总共|总量|总数是|定为|一共|共计|数量要|要刷|要召唤|来|召唤|刷|生成|只要|按|要|共|M)N(?:$|[,。!]|就好|就行|就够|出来|为准)");
    private static final Pattern AMBIGUOUS=Pattern.compile(
            "看|等着|过后|接着|就会|刷新点|生成点|刷怪|出现在|之前|别的|别再|以后|持续|原有|变成|变为|不是|只有|只剩|先刷.+再|先召.+再|一个接一个|每|分次|分批|重来|重置|已经|起来|群体|单独|第二|试试能|怎么|行不行|够不够|有了|加到|凑到|补到|总数达到|地上已有|变成|叫做|名字|命名|召唤蛋|原地的|这里的|这儿的|M的|M变|M来|M给|M要|M吃|M在|脚下的|放进|有几|循环|现有|放到我身上|送到我|拿到|这次也|死了|一直|先来.+再来|每次|一秒|组|场|地上掉");
    private static final PhraseCover SENTENCE=new PhraseCover(
            "N M 的 了 是 好 吗 吧 哈 啊 呀 嘛 啦 哦 呗 谢谢 就 就好 就行 就可以 就够 就够了 行 够了 , 。 ! 我 我自己 自己 这边 我这边 这回 这次 这波 这一回 这一波 这次要 现在 目前 当前 此刻 眼下 立刻 马上 赶紧 直接 先 新 新的 要 想要 想 我要 我想 我需要 需要 缺 想来 这 把 请 请你 你 帮忙 麻烦 帮我 帮忙给我 给 给我 替我 为我 劳驾 快 一个 一共 总共 共计 一下 全部 全 全要 全都 都 都要 正好 源头",
            "一块 一起 一并 一口气 一下子 一次 一次性 只要 就要 再 再来 还要 一样 种 全是 清一色 是指 我说的是 我要的是 我想要的是 指的是 就是 数量 数量定 数量定在 数量定为 数目 总量 总数 定 定为 指定 就定 按 有 就按 为 来 连着 个 只 匹 头 名 位 条 艘 辆 刷 刷出 刷新 刷出来 召 召唤 召唤出 召唤出来 召出 召出来 刷到 召来 生成 生成出 生成出来 呼唤 叫出 叫来 弄出 放出 变出 变出来 产生 招出 招来 叫出来 全部放 全部刷 全刷 都放 放 放到 放在 放进 在 到 让 出来 新刷 新生成 出现",
            "这里 这儿 这格 原地 此地 此处 这个位置 这个地点 脚下 脚底 站着 站 站的地方 所在 站着的地方 所站 现在的位置 当前坐标 位置 的位置 当前位置 所在地 这点 地点 坐标 地方 点 就地 脚边 落在 这地方 这块地 这格里");
    static LocalPlan parse(String input, IntentModel registry, ExpansionModel expansion, SpokenInterpreter spoken) {
        if(expansion==null || input.length()>58 || !CREATE.matcher(input).find()) return null;
        String s=input.replace(" ","");
        if(has(s,"?","？","吗","无论","哪","如果","可能","吧能","了吧","吗吧","不能","多少","几个","他","她","这只","那只","@"))return null;
        s=s.replaceFirst("^(?:不要|不用|不想要|别来)(?:一大群|一群|一堆|成群的|一批)[,，]?","")
             .replaceFirst("[,，]?(?:别多刷|不要多刷|别多召|别多召唤|不用多刷|别多了|不要更多|别增加数量|数量要准|不要分散|别多生成)[吧了。!！]*$","")
             .replace("一块刷","一起刷").replace("一块召","一起召").replace("一次性","一起").replace("一次就","就")
             .replace("一下子","").replace("一口气","一起").replace("一共","总共");
        DirectiveSlots f=DirectiveSlots.read(s,registry);
        if(f==null || f.indices.length!=1 || f.named() || f.u.position!=null || f.numbers.size()!=1
                || !SENTENCE.covers(f.text) || AMBIGUOUS.matcher(f.text).find() || !SIZE_WORDS.matcher(f.text).find())return null;
        SlotLexicon.Entry e=f.entry(0);
        if(e.mob==null || e.mob.equals("wither") || e.mob.equals("ender_dragon") || e.mob.equals("lightning_bolt"))return null;
        int n=f.numbers.get(0).value;
        if(n<1 || n>128 || n==1 && f.from("连续","连着","一批","分开"))return null;
        if(!CREATE.matcher(f.text).find())return null;
        LocalPlan plan=n==1 ? LocalPlan.single("summon minecraft:"+e.mob+" ~ ~ ~"):LocalPlan.summon(e.mob,n);
        return expansion.spawnReading(f.text) || spoken.recognizes(s,plan) ? plan:null;
    }
}

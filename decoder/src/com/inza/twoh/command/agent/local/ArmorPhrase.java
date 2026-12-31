package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A kit has one material, one recipient and four slots. It is a grant,
 * never equipping, topping up missing parts, or giving raw materials.
 * All actual registry names still come from the expansion model.
 */
final class ArmorPhrase {
    private ArmorPhrase(){}
    private static final Pattern MATERIAL=Pattern.compile(
            "(?:钻石|铁质?|纯铁|黄金|金质?|锁链|链甲|皮革?|下界合金|狱髓)(?:盔甲|护甲|战甲|铠甲|防具|套装|甲)"
            + "|皮甲|金甲|钻石套|铁套|金套|锁链套|皮革套|下界合金套");
    private static final Pattern WHOLE=Pattern.compile(
            "(?:(?:一|1)?(?:整|全)?套(?:完整的|全新|完整|的)?|(?:整|一|1)(?:套|身|副)|(?:[四4]件套|[四4]件全套|全套|整身))");
    private static final Pattern ID=Pattern.compile("[a-zA-Z0-9_]{2,16}+");
    private static final Pattern PERSON=Pattern.compile(
            "(?:发给|送给|给|给到|发到|送到|塞给|往|在|让|帮|替|为|发|送|奖励给|递给|交给|放到|放进|准备给|对)(?:那位|这位|名叫|叫|玩家|朋友|队友|这位玩家|那位玩家)?P|P(?:这边|本人|现在|他|她)?(?:想要|要|需要|想拿|想领|想来|想整)");
    private static final Pattern TO_SELF=Pattern.compile("给我|发我|发到我|送我|塞我|交给我|拿给我|我的|我自己|自己|本人|我包里|我这边要|我要|我想要|我的背包");
    private static final Pattern BAD=Pattern.compile(
            "(?:[2-9两二三四五六七八九十百千万])(?:套|身|整套|副)|[五5六6]件|\\d[0-9]+(?:件|套)|还差|缺少|补齐|凑齐|穿好|穿上|装备上|装备到|装备栏|护甲栏|掉落|现有|换掉|剩下|自动换|强化|附魔|回收|拿走|现成|我原来|转交|发了|给了|可以吗|他给|给他|给她|给你|[;:?/@{}\\[\\]\"“”]");
    private static final PhraseCover WORDS=new PhraseCover(
            "¤ § 玩家 队友 朋友 这位 那位 这个人 我 吧 哈 啦 啊 哦 呢 呗 了 一下 一次 一副 直接 就 这次 这回 现在 立刻 马上 当场 赶紧 快 谢谢 谢了 拜托 请 麻烦 辛苦 你 请你 帮忙 我想 我要 我想要 我需要 我自己 想 要 需要 想要 想拿 想领 想来 想整",
            "给我 帮我 帮 替我 给 发 发到 给到 发放 送 交给 递给 提供 拿 领 领取 备 备用 给个 拿到 发给 送给 准备 奖励 赠送 来 来套 整 弄 搞 准备好 先 往 为 替 把 让 将 放 放在 在 塞 塞进 塞到 放到 放入 放进 送到 安排 配 发一下 直接发 发一套 放背包",
            "全套 整套 一套 1套 一整套 1整套 一身 1身 全身 整身 从头到脚 一整身 全部 完整 完整的 整套的 一套完整 全新的 这一套 四件套 4件套 四件全套 4件全套 的 套",
            "这边 里 里面 包 背包 物品栏 物资 东西 只给 就好 就可以 就行 全部发全 就发 只发 , ! 。 别自动穿 不要自动穿 不用自动穿 放包里就行 不用穿上去");
    private static final Pattern OWNED=Pattern.compile(
            "(?:[,。!])(?:我的?|身上|身上这|身上那|现有|全|整|一|这|那|身|这套|那套|穿的){1,5}[^,。!]{1,8}(?:甲|装备|防具)(?:都|已经|正|又|还|早|快|马上){0,3}"
            + "(?:等着修|等着维修|要修理|需要维修|快坏了|破了|用旧了|耐久不够|没耐久了|太旧了|快碎了|已经坏了)[。!]*$");
    static boolean background(String s) {return OWNED.matcher(s).find();}
    static boolean outfit(String s) {
        return has(s,"套","一身","1身","整身","一副","四件","4件","全身") && MATERIAL.matcher(s).find();
    }
    // Shared postcondition: neither command source can equip, enchant or
    // repair an outfit by issuing four plain give commands.
    static boolean permits(String raw) {
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","");
        return outfit(s) && !BAD.matcher(s).find() && !has(s,"¤","§")
                && !raw.matches(".*[a-zA-Z0-9_] +[a-zA-Z0-9_].*")
                && (!has(s,"朋友","队友","玩家","那位","这位","这个人") || s.matches(".*[a-zA-Z_][a-zA-Z0-9_]+.*"));
    }
    static LocalPlan plan(String raw,ExpansionModel expansion) {
        if(expansion==null || raw==null || raw.length()>64 || !permits(raw))return null;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","");
        Matcher material=MATERIAL.matcher(s);
        if(!material.find())return null;
        String term=material.group();
        String frame=s.substring(0,material.start())+"¤"+s.substring(material.end());
        if(material.find() || !WHOLE.matcher(frame).find() && !term.endsWith("套"))return null;
        if(!has(frame,"给","发","送","放","想要","需要","塞","来","整","领取","拿","领","准备","备","奖励","配"))return null;
        String target="@s";
        Matcher player=ID.matcher(frame);
        while(player.find()) {
            String name=player.group();
            if(!name.matches(".*[a-zA-Z_].*"))continue;
            if(!target.equals("@s") || !name.matches("[a-zA-Z_][a-zA-Z_0-9]{1,15}") || !s.contains(name))return null;
            target=name;
        }
        if(!target.equals("@s")) {
            frame=frame.replace(target,"P");
            String actors=frame.replaceAll("(?:玩家|队友|朋友|这位|那位|这位玩家|那位玩家)(?=P)","");
            if(has(actors,"玩家","队友","朋友","那位","这位","这个人")
                    || TO_SELF.matcher(frame).find() || !PERSON.matcher(frame).find()
                    || has(frame,"P给","P帮","P发","P让我","我来领","我来拿","他俩","他们"))return null;
        }
        if(!target.equals("@s"))frame=frame.replace("P","§");
        if(!WORDS.covers(frame))return null;
        String modelTerm=term;
        if(term.startsWith("钻石"))modelTerm="钻石甲";
        else if(term.startsWith("铁") || term.startsWith("纯铁"))modelTerm="铁甲";
        else if(term.startsWith("金") || term.startsWith("黄金"))modelTerm="金甲";
        else if(term.startsWith("锁链"))modelTerm="锁链甲";
        else if(term.startsWith("皮"))modelTerm="皮甲";
        else if(term.startsWith("下界合金") || term.startsWith("狱髓"))modelTerm="下界合金甲";
        else return null;
        LocalPlan kit=expansion.plan("给我一套"+modelTerm);
        if(kit==null || kit.kind!=LocalPlan.Kind.ARMOR)return null;
        return target.equals("@s")?kit:LocalPlan.armor(kit.value,target);
    }
}

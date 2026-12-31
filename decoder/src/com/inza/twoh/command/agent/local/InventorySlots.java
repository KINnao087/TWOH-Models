package com.inza.twoh.command.agent.local;

import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/** Registry membership, stack sizes and enchant caps are authoritative, including ambiguous aliases. */
final class InventorySlots {
    private InventorySlots() {}

    private static final String UNIT = "个件组份张只封本枚面辆支把瓶根顶副双粒颗块盏片碗套柄段扇棵朵捆对条盒捧株壶桶枝盘串束卷截幅滴艘团台座架";
    private static final Pattern DIRECT = Pattern.compile(
            "给|送|发|刷|补|分|来|拿|弄|要|整|备|塞|放|打到P包里|打到P的背包|安排|赏|添|领|交|丢|加|装进|开给|装上|配|扔|填|寄|派|赏|搞|提供|投进|生成");
    private static final Pattern PLACE = Pattern.compile(
            "(?:附近|面前|周围|身边|地上|半径|方圆|身旁|旁边|头顶|眼前|上空|前方|背后|四周|地面|上方|下方|正下|正上|视野|那边|那里|高空|空中|远处|圈里|一圈|范围|墙边|屋内|群系|村里|家里|水里|水中|平台上|笼子|农场里)"
            + "|(?:在|往|去|到|从)P|P(?:这里|那里|位置|坐标|背后|家里|身边|脚下)|[MIP]旁|间距|方块内|N格|N米");
    private static final Pattern SPECIAL = Pattern.compile(
            "附魔的|附过|带(?:有|着|上|个|名字|装备|附魔|标签|颜色|I|S|H)|幼崽|幼年|小宝宝|染色|彩色|幼小|发光|骑|属性|标签|耐久度|损耗|材质|皮肤|职业|商人等级|交易|装备着|穿|鞍|骑乘|手持|驯化|驯服|隐身|有名字|命名|攻击我|不会|无敌|分散|排成|围住");
    private static final Pattern SUMMON = Pattern.compile(
            "刷|召|生成|生出|生N|生个|刷新|招|出生在|整N|(?:整|叫|搞|喊|弄|变).{1,9}(?:出来|看看|出现|试试)|变出|叫出|出现|放|出N[只条名头匹个][IM]|弄出|找来|喊出|搞出|造出|叫来|弄.{0,8}(?:出来|看看)|变.{0,8}出来|变N[只头条匹个名位][IM]|来N[只头条匹个名位][IM]");
    private static final Pattern EQUIP = Pattern.compile("附|打(?:在|个|上|到)|上个|加(?:上|在|个|到)|主手|拿着|手里|手中|手上|正拿|手持|手握|当前拿|拿的|握着|拿好|上的是|附的是");
    private static final Pattern SOURCE = Pattern.compile(
            "N套|整套|套装|全套|N箱|一箱|大箱|一背包|个背包|箱子里|盔甲栏|物品框|展示框|末影箱|快捷栏第|槽位|制作台|合成出|扔在|摆放|放置|扔出来|放在地|捡起来|扣掉|丢弃|拿走|清掉|用掉|替换|移除|删|复制|消耗|借走|提取|从P|从我|扣除|卖给|购买|花费|交换|改名|改成|强化|打包|盔甲架|物品栏第");
    private static final Pattern PURPOSE = Pattern.compile(
            "(?:打算|想|要|得|准备|在|拿去|拿来|能|方便|好|急着|回头|等会儿|待会|留着|用来|用去|用于|去|为了|需要|好去)(?:做|弄|搭|造|合|堆|摆|打|剪|孵|挡|钓|养|抓|砍|拉|杀|喂|挖|烧|驯|捉|搭建|制作|合成|建|种|装|对付|采|堵|挖|开|烤|修|抓|换|买|挖|封|点|打掉)?[^,]{0,6}$");
    private static final Pattern LEVEL = Pattern.compile("满级|最高(?:等)?级|等级(?:选|用|调成|要|设成|为)?最高|最高(?!处)|顶阶|等级上限|最大等级|顶级|最大(?:等)?级|拉满|附满|附到顶|升满|最高档|最高阶|(?:正常|原版|默认|生存|附魔|到|按|合法|常规)(?:的)?上限");

    static boolean maximum(String raw) { return LEVEL.matcher(raw).find(); }
    static LocalPlan maximumPlan(String raw,LocalPlan prior,IntentModel model) {
        DirectiveSlots f=DirectiveSlots.read(raw,model);
        if (f==null) return null;
        LocalPlan bound=enchant(f);
        if (bound==null) return null;
        String prev=prior.value.substring(0,prior.value.lastIndexOf(' '));
        return bound.value.startsWith(prev+" ")?bound:null;
    }

    private static boolean unit(char c) { return UNIT.indexOf(c) >= 0; }
    private static boolean unit(DirectiveSlots f, int p) {
        return p >= 0 && p < f.text.length() && unit(f.text.charAt(p));
    }
    private static boolean filler(DirectiveSlots f, Utterance.Amount n) {
        return n.value == 1 && f.at(n.index+1, "次发","次给","次来","次刷","次召","次性","次补","次弄","次领");
    }
    private static boolean noun(DirectiveSlots f, int i, boolean item) {
        String s = f.text;
        boolean left = i == 0 || s.charAt(i-1) == ',' || f.before(i,"P","N","我","原版","普通的","完整的","物品","下","给","送","来","弄","用得上","用到","得用","还差","需要用","最缺","想要","要","是","缺","少","用","拿","差","发","补","没","没有","点","些","个","出","刷","召","召唤","生成","试","看","安排","的确缺","需要","准备","来点","弄点","就","请","有","吧","想看","看看","试试","这一种","还有","这个","还有点","这种","那种","呢","的数量","帮忙","材料","一点","加","奖励","交","带","想试试","留","试下","顶","带上","再来","数量是","数量为","选择","麻烦","放","放进","搞","整","备","分","叫","喊","变","种","追加","直接","抽","换","装","添","翻","劳驾","现在","就要","趁手的","需要点","放好","一下子","只","头","匹","条","名","位","个","新","新的","一块","点儿","还剩","用完","正好","正缺","囤","领","物资","材料","物品是","选","只要","选用","交给","给我的","领的","那份是","波","批","发放","颁发","增发","领一下","物品为","留出","再领","采购","类型","指定","就是","用得着","拿到");
        if (i > 0 && unit(s.charAt(i-1))) left = true;
        if (!left) return false;
        return !f.at(i+1, "剑","帽","战斧","镐","弓","斧","套装","盔甲","甲","头盔","铲","枪","锤","靴","王","骑士","币","碎片","粉","晶体","巨人","宝宝","盔","戒指","药剂","锭","弹","翅膀","匕首","块砖","杖","刀","精华","粉末","人偶","套","刷怪蛋","生成蛋","怪物","的蛋","头颅","的头","盔甲","长剑","法杖","背包","种子","宝宝","祭坛","大王","幼崽","复制品","幼体","头目","幼仔","幼儿","首领","首饰","币","法术")
                && (item || !f.at(i+1,"人","蛋","肉","怪","小怪","群","刷怪笼"));
    }

    private static int object(DirectiveSlots f) {
        int selected = -1, best = -1;
        for (int j = 0; j < f.indices.length; j++) {
            if (f.entry(j).item == null) continue;
            int i = f.indices[j];
            int rank = f.directObject(i) ? 2 : 1;
            if (f.before(i,"N","N组","N整组","半组","用得上","需要用","少了","最缺") || unit(f,i-1) && f.before(i-1,"N")) rank = 4;
            else if (f.at(i+1,"用得上","需要用") || PURPOSE.matcher(f.text.substring(f.left(i),i)).find()) rank = 0;
            if (rank > best) { best = rank; selected = j; }
            else if (rank == best) selected = -1;
        }
        if (selected < 0) return -1;
        for (int j=0; j<f.indices.length; j++) {
            if (j == selected) continue;
            int i = f.indices[j];
            if (f.at(i+1,"用得上","需要用") && f.indices[selected]>i) continue;
            // Another noun can be a purpose ("拿去喂马"), never a second object.
            if (!PURPOSE.matcher(f.text.substring(f.left(i),i)).find() || f.before(i,"N","给","再给","要","想要")
                    || f.directObject(i) || f.clause(i).contains("和")) return -1;
        }
        return selected;
    }

    static LocalPlan give(DirectiveSlots f) {
        String s = f.text;
        if (f.u.position != null || SOURCE.matcher(s).find() || !DIRECT.matcher(s).find()
                || f.from("变成","附魔的","生物","召唤","打上","附横扫","附魔给","放在脚下","刷在","脚下掉","刷到地","刷出来","丢出来","带有","绑定的","指定位置","整组半组")) return null;
        if (PLACE.matcher(s).find() && !f.from("背包","物品栏","包里")) return null;
        int j = object(f);
        if (j < 0 || !noun(f, f.indices[j], true)) return null;
        SlotLexicon.Entry obj = f.entry(j);
        if (obj.mob != null && !f.from("包","物品栏","道具","物品","发给","N组","送给","给我","发我","N整组","N辆","辆I","个I","I给","I帮","N件")) return null;
        if (f.from("生成") && (!f.from("生成N","生成个","生成I") || obj.mob!=null || f.indices.length!=1)) return null;
        int size = obj.stack;
        long count = -1;
        boolean grouped = false;
        for (Utterance.Amount n : f.numbers) {
            int i=n.index;
            if (filler(f,n)) continue;
            if (n.value < 1 || f.seconds(n)!=0 || f.at(i+1,"级","点","轮","天","箱","格","小时","人","类","种","次","米","包","倍","层","套")) return null;
            if (count >= 0) {
                if (!grouped || n.value>=size || !f.before(i,"组","组加","组再加","组多","组零","组又","组外加","组另加")) return null;
                count += n.value;
                grouped = false;
                continue;
            }
            if (!unit(f,i+1) && !f.at(i+1,"I","整组") && !f.assertedQuantity(i)
                    && !f.before(i, "总数","总共","总计","数量给","往我包里放","我背包里放","数量填","数量定为","数量就","数量要","正好","总数要","总量","总共要","总量是","总量就","份量","合计","要发","按")) return null;
            grouped = f.at(i+1,"组","整组");
            if (grouped && size == 1) return null;
            count = (long) n.value * (grouped ? size : 1);
        }
        if (s.contains("半")) {
            if (count < 0 && s.contains("半组") && size % 2 == 0) count = size / 2;
            else if (grouped && s.contains("组半") && size % 2 == 0) count += size / 2;
            else return null;
        }
        if (count == -1) {
            if (!unit(f,f.indices[j]-1) && !f.from("给个","来个","发个","补个","弄个","要个","一件","就一个")) return null;
            count=1;
        }
        if (count < 1 || count > size*16L || obj.mob!=null && f.from("生成","叫出","变出","刷出","召唤","放出","出来","头I","只I")) return null;
        return f.single("give", " minecraft:" + obj.item + " " + count);
    }

    static LocalPlan summon(DirectiveSlots f) {
        String s = f.text;
        if (!CommandEvidence.maySummon(f.raw) || f.named() || f.indices.length != 1 || f.u.position != null || !SUMMON.matcher(s).find()
                || SPECIAL.matcher(s).find() || PLACE.matcher(s.replace("同N格","原地").replace("这N格","这格")).find() || f.from("变成","召唤物","召唤师","刷怪笼","召唤蛋","放生","掉落","一群","一堆","一批","N群","N堆","身上","脚边","挪","传送","移动","只在M","在M","给M","让M","给I吃","给I用","N次出现")) return null;
        SlotLexicon.Entry obj = f.entry(0);
        if (obj.mob == null || "wither".equals(obj.mob) || "ender_dragon".equals(obj.mob) || "lightning_bolt".equals(obj.mob) || !noun(f,f.indices[0],false)) return null;
        int size=0;
        for (Utterance.Amount n : f.numbers) {
            if (filler(f,n)) continue;
            if (size!=0 || n.value<1 || n.value>128 || !f.at(n.index+1,"只","条","头","匹","名","位","个","辆","艘","M","I")
                    && !f.before(n.index,"数量","数量为","数量是","总共","总数","总量","总共有","按","M","I")) return null;
            size=n.value;
        }
        if (size == 0) {
            if (f.from("N批","N波","一批","一波","批量")) return null;
            if (!f.from("数量是个","数量就只","数量一只") && !f.before(f.indices[0],"个","条","只","头","匹","位","名") && f.from("些","多","群","批","几个","数量","全部","够","点儿","很多")) return null;
            size=1;
        }
        return size == 1 ? LocalPlan.single("summon minecraft:" + obj.mob + " ~ ~ ~") : LocalPlan.summon(obj.mob, size);
    }

    static LocalPlan enchant(DirectiveSlots f) {
        String s=f.text;
        if (!EQUIP.matcher(s).find() || f.u.position!=null || f.from("解除","去掉","消除","附魔台","耐久度","附魔书","脚上","身上","副手","背包","护甲栏","所有","手持以外","掉落物","取消","从","消耗","时长","永久","脱下","换成","扔掉","穿上")) return null;
        String held=null;
        SlotLexicon.Entry book=null;
        int i=-1;
        for (int j=0; j<f.indices.length; j++) {
            SlotLexicon.Entry ref=f.entry(j);
            if (ref.enchant!=null && book==null) { book=ref; i=f.indices[j]; }
            else if (ref.item!=null && held==null) held=ref.item;
            else return null;
        }
        if (book==null || held!=null && !f.fast.canEnchant(held,book.enchant)
                || book.effect!=null && !f.from("附","手","拿","弓","盔","握","装备","I","H","武器","镐","剑","护甲","靴")) return null;
        if (i>0 && !f.before(i,"把","将","N","级","个","的","附","附上","附魔","上","选","加","来","要","打","为","是","装","强化","给","想要","弄","附满","满级的","个满级","顶级","最高级","满级","最高等级","最高","下","成",",","效果","属性","用","到","贴","附加","换成","选择","I","P","我")) return null;
        int level=0;
        for (Utterance.Amount n:f.numbers) {
            if (n.value==1 && f.at(n.index+1,"个","道","次","项") && !f.at(n.index+1,"次次")) continue;
            if (level!=0 || n.value<1 || n.value>book.level || f.seconds(n)!=0) return null;
            if (!f.at(n.index+1,"级","阶","H","S") && !f.before(n.index,"H","S","等级","等级为","等级是","等级选","设为","改成","定在","就是","等级填","等级定","等级定在","等级定为","级数是","级数为","级别是","级别为","附魔等级")) return null;
            level=n.value;
        }
        boolean max=LEVEL.matcher(s).find();
        if (max && level>0 && level!=book.level) return null;
        if (level==0) level=max?book.level:1;
        return LocalPlan.enchant("enchant "+ f.target +" minecraft:"+book.enchant+" "+level,held,f.target);
    }
}

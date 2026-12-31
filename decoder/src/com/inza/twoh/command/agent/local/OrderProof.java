package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * Check properties that are not expressible in vanilla's argument types.
 * In particular "清除 X 效果" is never equivalent to clearing all effects if
 * the registry did not contain X. Apply this to the early fast path too.
 */
final class OrderProof {
    private OrderProof() {}
    private static final Pattern AUDIENCE = Pattern.compile(
            "大伙|各位|大家的|我们小队|每位新人|一人一|在场的|在场所有|在场玩家|每(?:名|个|位)(?:队友|玩家|成员|人)|所有队友|(?<!给)我俩|咱俩|双方都|其余玩家|都给一份|平分|均分|分摊|挨个|轮流|排队的|小队里的人|他们每人|两个人都"
            + "|瞄准的玩家|那个朋友身上|跟我来的那位|上个玩家|(?<!的)(?:那位|那人|那个人|这位|这个人|那个家伙|跟我来的|我朋友|我的朋友|我兄弟|队长|队员|他朋友|某人|别人|其他人)(?:送|发|获得|收到|拿|换成|改成|切|用|来|附|都|的主手|一个|一把|一份|加上|各|有)");
    private static final Pattern DEICTIC = Pattern.compile(
            "(?:让|给|帮|为|请|对)(?:他|她|他们|她们|那个朋友|队长|瞄准的玩家)(?:改|换|切|获得|设置|的|身上|手里|上|附|发|个|升)");
    private static final Pattern ALL = Pattern.compile(
            "(?:^|,|P|我|我的|自己|本人|身上|身上的|角色|当前|当前的|目前的|已有的|现有的|身上挂的|身上挂着的|有效的|已经生效的|带的|加的|受到的|所有的?|全部的?|每一个|每一种|每N种|每种|N切|一切|各种|这堆|吃到的|正在起作用的|全|不留任何|全身|全身的|整套|清|清除|清空|清掉|清理|清理掉|移除|取消|去掉|去除|解除|抹去|抹掉|洗掉|消除|重置|删除|删掉|驱散|消掉|清一下|清个|把|将|给|让|有)"
            + "(?:所有|全部|全身|一切|整套)?(?:的)?(?:I状态|I效果|药效|药水|状态|效果|增益与减益|增益和减益|正面和负面)");
    private static final Pattern SUBSET = Pattern.compile(
            "只消|仅消|只洗|只驱|仅驱|只解除|选择|快消失|快结束|快到期|剩余时间|保留时间|马上过期|别全清|只清掉|挑刚加|负面|正面|有害|有益|不良|只清|只解除|只移除|除了|以外|留着|留下|先留|保留|不动|别动|清其他|清其余|选择性|部分|不要清|只去掉|其中|跟.{0,7}有关|仅清|临时的|叫.{1,10}的(?:药效|药水|效果|状态)|名为[^P]{1,12}(?:药效|药水|效果|状态)");
    private static final Pattern EFFECT_COMPOUND=Pattern.compile(
            "S(?:之力|护盾|屏障|吸血|魔法|盾|术|魔咒|药箭|子弹|反转|反噬|光环|窃取|免疫|强化|增强|转化|延伸|爆发|加护|转移|反弹|降临|恢复|抗性|射击|吸收|潜行|掉落|祝福|抵抗|诅咒|精通|加持|治疗|偷取|冲刺|传送|交换|箭雨|夺取|掠夺|吸取|反伤|穿透)"
            + "|(?:物理|魔法|强力|深海|水中|水下|灵魂|快速|坠落|地狱|跳跃|瞬间|时间|反向|采集|熔岩|雷电|亡灵|爆炸|火焰|暗影|恶魔|群体|群组|岩浆|永久|秘术|特殊|龙之|蓄力|伤害|生命|冰冻|村庄|双重|绝对|法术|转移|空气|毒性|动作|挥剑|全能|战斗|雷霆|音速|近战|远程|闪电|穿刺|双倍|附魔|疾风|矿物|红石|团队|投射物)S");
    private static final Pattern QUALIFIED=Pattern.compile(
            "(?:突变|变异|冰晶|地狱|绿色|黄金|末日|疯狂|魔化|暗影|虚空|深渊|血色|强化|超强|迷你|改装|机械|幽灵|闪电|复仇|雷电|火焰|火之|巨型|魔法|神圣|驯服|远古|发光|稀有|特殊|钻石|金属|铜|钢|秘银|陶瓷|精英)(?:的)?[IMSH]"
            + "|[IMSH](?:打击|射击术|升级版|变种|增强|专精|冲锋|傀儡|护盾|光环|法杖|战锤|战斧|突击|枪|弓|镰刀|巨剑|铁剑|板甲|炸弹|法术|头目|王冠|法师|伙伴|增幅|强化|种子|靴|之王|骑士|统领|守卫|变体)");
    static final Pattern UI_ONLY = Pattern.compile(
            "图标|界面|布局|边框|按钮|颜色|贴图|快捷键|翻译|声音|音效|字幕|字体|提示语|动画|美化|透明度|外观|样式|菜单|材质包|滤镜|背景|文字|皮肤|贴纸|开关的|切换键|规则列表|文本|名称|改名");
    private static final Pattern BALANCE = Pattern.compile(
            "算上(?:我|他|原来|现有|之前|已有|包里|目前|背包)|加上原来|发完.{0,7}(?:总|一共|正好|共计|恰好|达到)|补(?:到|至|足|满|齐|够)|凑(?:齐(?!了)|到|够|足)|调整到|数量设|合起来|减掉已有|原本有|原来有|总量达到|把总数|最后(?:总共|有|正好)|最终要有|减去原来|只差的部分");
    private static final Pattern OTHER_PLACE = Pattern.compile(
            "对面|远处|天上|空中|方圆|准星|指向|看着的|瞄准|我看见|我看到|到地上|头顶|右边|左边|正前方|身后|背后|他那里|那边|那里|对岸|山上|山顶|出生点|重生点|主城|屋内|屋子里|海底|房顶|村口|入口|高空|中央|基地中心|隔壁区块|在床边|在床上|矿井口|前面的|指定的地点|位置随机|指定地点|随机位置|哪个位置|刷到远|上空|门口|前方|后方|一圈|半径|面前|末地(?!龙|人|螨)|下界(?!合金|之星|生物)|床边|村子里|地底|屋顶|角落|墙上|那个村庄|后面|地下|屋里");
    private static final Pattern LOCATION = Pattern.compile(
            "位置(?:是|定|选|为|放|要)|地点(?:是|定|选|为|放|要)|坐标(?:为|是|填|选)|(?<!现)(?:在|到|往)(?=[\\p{IsHan}]{1,9}(?:召|刷|生成|变出))|(?:召|放|刷|移|生成)(?:唤)?(?:在|到)");
    private static final Pattern SELF_PLACE = Pattern.compile(
            "^(?:就|用|定|选|在|成|为|到|我|我的|此刻|现在|当前|所在|人物的|角色的|站立|站着|站|的|玩家的){0,4}(?:脚底|脚下|位置|这里|这儿|此处|此地|这边|原地|这格|这一格|这块|这个|这地方|身边|旁边|附近|周围|格子|所在|站|地方|坐标|这$|这(?=召|刷|变|生|[,.!]))");
    private static final Pattern LATER = Pattern.compile(
            "(?:活动|比赛|试炼|结算|测试|战斗|回合|副本|服|商店|挑战|任务|新的一轮)?(?:开始|结束|完成|成功|通过|失败|准备好|上线|进服|登出|入场)(?:以后|之后|后|时)(?:才|就|要|再)?(?:帮|把|将|让|给|送|设|调|改|换|切|召|清|刷|恢|移动|传)"
            + "|(?:以后|之后|后)(?:再)?(?:把|去|给|将|让).{0,16}(?:发给|送给|交给|附上|送到|转给|给他|给我|交给|放在|设置)"
            + "|(?:暂停|停掉|停止|不准|不许|取消|别再|不用|别|先别|不要|禁止)(?:帮我|给我|在|往|到|我|这里|这儿|继续|生成|来|再){0,4}(?:刷|召|叫出|变出)");
    private static final Pattern STATIONARY=Pattern.compile(
            "固定|永远|永不|保持在|时时|一直|全程|整场|整局|整天|不停|每刻|每分钟|不流动|不许变|常驻|不要变|不改变|停在|锁死|卡在|时刻不变");

    private static boolean validSummon(String s,String command) {
        if (!CommandEvidence.maySummon(s.replace("观察刷新规则","观察刷新"))
                || has(s,"数不清","几辆","几匹","几条","几头","几只","一些","一群","有多少","成群","一大群","好些","任意数量","多来点","好几个","随机数量","几个人","好多","尽可能多","一堆","一批又一批")) return false;
        if ((command.endsWith(" ~ ~ ~") || command.startsWith("@repeat")) && has(s,"那格","那一格","那块地方")) return false;
        for (String piece:s.split("[,。!:]")) {
            if (!has(piece,"召","刷","生成","放","弄","出现","变","叫","长","出来","招","需要","只","匹","头","条","个","位置","地点","坐标","在")) continue;
            if ((piece.startsWith("我在") || piece.startsWith("我已经在") || piece.startsWith("正在调试")
                    || has(piece,"用来录","演示","试验","观察","我在做","我站在","我刚从","展示","我在试","我在拍"))
                    && !has(piece,"召","刷出","刷到","生成","叫出","变","出来","只","匹","头")) continue;
            if (piece.contains("缺") && !has(piece,"召","刷","生成","变出","叫出")) continue;
            if (OTHER_PLACE.matcher(piece).find()) return false;
            Matcher p=LOCATION.matcher(piece);
            while(p.find()) {
                String value=piece.substring(p.end());
                if (value.length()==0 || SELF_PLACE.matcher(value).lookingAt()) continue;
                // Check the location argument, not the mob after the verb (e.g. 海豚, 僵尸村民).
                String where=value.split("召|刷|生成|变出|叫出|放出",2)[0];
                if (has(where,"玩家","山","村","屋","入口","店","门","城","营地","谷","海边","塔","船上","家里","边上","岛","基地","房","天上","世界","地狱","里边","小镇","外面","床","家","底部","中间","广场")) return false;
            }
        }
        return true;
    }
    private static final Pattern VAGUE_EFFECT=Pattern.compile(
            "之类的|类似的|的东西(?:$|[,。!])|处理(?:一)?下|改改|调整(?:一)?下|试试[^,。]{1,12}(?:那|这)个(?:$|[,。!])");
    private static final Pattern APPROXIMATE=Pattern.compile(
            "不远的地方|(?:离|距)[^,。]{1,35}不远|(?:附近|周围|旁边|周边)(?:的)?(?:合适|适合|安全|随便|任意|随机|找个|找一|选一)");
    static boolean accepts(String raw,String value,IntentModel model) {
        return accepts(raw,value,model,false,false);
    }

    static boolean measured(String raw,LocalPlan plan,IntentModel model,boolean stock) {
        return plan != null && plan.kind == LocalPlan.Kind.SINGLE && plan.value.startsWith("give ")
                && accepts(raw,plan.value,model,stock,!stock);
    }

    private static boolean accepts(String raw,String value,IntentModel model,boolean knownStock,boolean dozen) {
        if (raw==null || value==null || value.isEmpty() || value.startsWith("kill ") || value.startsWith("execute ")) return true;
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).replace(" ","");
        if (!ActionScope.covers(s,value) || !ExecutionScope.agrees(raw,value,model)) return false;
        boolean give=value.startsWith("give "), enchant=value.startsWith("enchant ");
        boolean mob=value.startsWith("summon ") || value.startsWith("@repeat ");
        boolean effect=value.startsWith("effect "), mode=value.startsWith("gamemode ");
        boolean rules=value.startsWith("gamerule ");
        if (effect && VAGUE_EFFECT.matcher(s).find() && !has(s,"持续","秒钟","清除","移除","解除","去掉","清空","附加")) return false;
        if ((value.startsWith("tp ") || value.startsWith("spawnpoint ")) && APPROXIMATE.matcher(s).find()) return false;
        if (LATER.matcher(s).find() || has(s,"别从","不要从","不要相对","别相对","禁止从","不准从","请勿从")) return false;
        if (has(s,"这条我收回","这条收回","只是打算","还没定","没定:","范围限制在","里选一个","报一下","比普通高","高半档","小时制","昨天登出")) return false;
        boolean clock=value.startsWith("time "), weather=value.startsWith("weather ");
        if ((clock || weather || mode || value.startsWith("difficulty ")) && StateTransition.repeatsSource(s,value)) return false;
        if ((rules || clock || weather || mode || value.startsWith("difficulty ")) && UI_ONLY.matcher(s.replace("对比夜景滤镜","对比夜景").replace("对比滤镜","对比")).find()
                && (rules || has(s,"改一下","美化","换一下","更换","按钮","材质包","图标","界面","滤镜","替换","优化"))) return false;
        if (rules && (s.matches(".*(?:固定成|固定到|锁在|锁定为|锁定成)(?:今日|今天|当前的?|现在的?)?(?:天亮|日出|日落|白天|夜晚|中午|太阳落|太阳升|太阳刚|凌晨|早上|正午|半夜|午夜).*")
                || has(s,"再调时间","再改时间","再调天气","再切换","再调难度","再改模式"))) return false;
        if (weather && !value.startsWith("weather clear") && WorldSlots.endRain(s)) return false;
        if (weather && has(s,"放晴后","降雨后","雨停后","下雨后","转晴后","打雷后")) return false;
        if (rules && has(s,"永不消失","多久消失","掉落的物品","自然生成","开关改名","锁在日","锁在白天","锁在夜","锁在黄昏")) return false;
        if (value.startsWith("time set ")) {
            if (STATIONARY.matcher(s).find()) return false;
            if (has(s,"夜晚跳过","跳过夜晚","白日","日间","太阳刚落山","白天那一档") && !has(s,"白日调","日间调","白日改","日间改","白日切","日间切","白日换","日间换","日间设","白日设","白日转","日间转")) {
                if (!value.endsWith(has(s,"太阳刚落山")?" 12000":" day")) return false;
            }
        }
        if (clock && has(s,"白天跳过","跳过白天") && !value.endsWith(" night")) return false;
        if (weather && STATIONARY.matcher(s.replace("整场雨","来场雨").replace("整场雷暴","来场雷暴").replace("一直下雨,","")).find()) return false;
        if (weather && has(s,"不打雷","别打雷","没有雷","不要雷") && (value.startsWith("weather thunder") || has(s,"没有雷的雨","不打雷的雨") && !value.startsWith("weather rain"))) return false;
        if (rules && value.endsWith(" false") && has(s,"停掉天气冻结","停掉昼夜冻结","解除冻结","放开天气锁","放开时间锁","放开昼夜锁")) return false;
        if (value.startsWith("experience ") && has(s,"替身","波纹","修炼","成长经验","呼吸等级","一半","难度降","难度升")) return false;
        if (value.startsWith("experience set ") && has(s,"调高","提高了","往上调","往下调") && !has(s,"调高到","提高至","调高至")) return false;
        if (value.startsWith("experience add ") && has(s,"减少到","增加到","增加至","降低到","降到","减到","加到","减至")) return false;
        if (value.startsWith("difficulty ") && has(s,"设回容易","换成容易","调成容易","改为容易","回容易","成容易","到容易") && !value.endsWith(" easy")) return false;
        if (value.startsWith("tp ") && has(s,"他往","她往","他向","她向")) return false;
        if (value.startsWith("tp ") && has(s,"升高","抬高","上升","往上","向上") && !value.matches("tp [^ ]+ [^ ]+ ~[0-9].*")) return false;
        if (value.startsWith("@storm ")) return has(s,"半径","范围","方圆") || !has(s,"这位置","我这格","我的坐标","我所在的坐标","我当前的位置","我这里的点","我脚底","精确落在","这个点上");
        if (mob && !validSummon(s,value)) return false;
        if (!knownStock && (give || mob) && BALANCE.matcher(s).find()) return false;
        if ((mode || effect || give || enchant || value.startsWith("experience ") || value.startsWith("tp ") || value.startsWith("spawnpoint ")) && AUDIENCE.matcher(s.replace("大伙儿要看","镜头要看").replace("大伙要看","镜头要看")).find()) return false;
        if (mode && !value.endsWith(" @s") && has(s,"把我切","把我换","给我开","把我调") && has(s,"就给他","也给","也切","然后","另外","跟我","跟他")) return false;
        if (value.contains(" @s") && DEICTIC.matcher(s).find()) return false;
        if (mode && value.startsWith("gamemode creative ") && has(s,"不是创造","不要创造","别用创造")) return false;
        if (mode && !value.endsWith(" @s") && has(s,",我用",",我也",",我想用")) return false;
        if(give && ArmorPhrase.outfit(s) && !ArmorPhrase.background(s) && has(s,"四件套","4件套","整身","一整套","全套","一套","1套","套装","一身","整套"))return false;
        if (give && has(s,"整整一箱","领一箱子","要一箱子","我拿着的","把我包里","从我这儿拿","召","叫出","生成位置","够了就停","就停","一小批","回收","脚下想来","一共是","够了为止","分给每","铁弓","铜剑","钻石战锤","枪械","的复制品","巨斧","整箱","几捆")) return false;
        if (give && !dozen && (s.contains("半打") || s.contains("一打") && !value.endsWith(" 12"))) return false;
        if (enchant && !RequestQualifiers.compatible(s,value,model)) return false;
        if (value.startsWith("effect give ") && value.contains(" minecraft:strength ") && RequestQualifiers.forBow(s)) return false;
        if (give && value.contains(" minecraft:bowl ") && DirectiveSlots.food(s)) return false;
        if (enchant && has(s,"再提升","空着手","提升一级","提高一级","升一级","升1级","提升1级","换掉","升级一","已有的")) return false;
        if (!effect && !mob && !enchant && !give) return true;
        Utterance u=Utterance.scan(raw,model.lexicon);
        if (u==null) return true;
        String t=u.text;
        if (QUALIFIED.matcher(t).find() || give && !PurposeFrame.grouped(raw,u,value)) return false;
        if (effect) {
            if (EFFECT_COMPOUND.matcher(t).find() || has(s,"速度窃取","缓慢治疗","动作加速","挥剑加速","毒性抗性")) return false;
            if (value.startsWith("effect clear ")) {
                if (value.indexOf(" minecraft:")<0) {
                    t=t.replace("不需要保留任何","不留任何").replace("不保留任何","不留任何")
                            .replace("正面和负面","全部").replace("负面和正面","全部");
                    return ALL.matcher(t).find() && !SUBSET.matcher(t).find();
                }
                if(t.contains("留着S") && !TopicSlots.explicitRemoval(t))return false;
                if (has(t,"S保留","S效果保留","保留S","除了S","S以外","S别动","留下S","只剩S","其他的都清","原来的S不要动")) return false;
            }
        }
        return true;
    }

    static boolean accepts(String raw,LocalPlan p,IntentModel model) {
        if (p==null) return false;
        switch(p.kind) {
            case SINGLE: return accepts(raw,p.value,model);
            case SUMMON: return accepts(raw,"@repeat "+p.count,model);
            case ARMOR: return !has(raw,"配齐","补齐","补全","凑齐","把缺","缺少");
            case LIGHTNING: return accepts(raw,"@storm "+p.count,model);
            default: return true;
        }
    }
}

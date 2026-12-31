package com.inza.twoh.command.agent.local;

import java.text.Normalizer;
import java.util.regex.Pattern;
import static com.inza.twoh.command.agent.local.Targeting.has;

/**
 * A second proof for fully bound requests with unfamiliar word order.
 * The GRU proposes an operation. The existing slot compiler must bind it
 * and this path must account for the entire typed sentence (no substrings).
 */
final class CompletePhrase {
    private CompletePhrase(){}
    private static final String COMMON="我 我自己 自己 本人 这个号 我这边 这个角色 角色 玩家 P 这名玩家 这位玩家 的 人物 当前 现在 目前 此刻 此时 现有 这次 这就 这回 先 立刻 马上 就 直接 正式 立即 实际 真的 一下 一次 一遍 请 请你 您 你 麻烦 麻烦你 劳驾 劳烦 帮忙 给 给我 帮 帮我 请帮忙 请帮我 为 替 对 让 将 把 要 是 我想 想要 需要 就是 想 好 这 这件 这个 这条 这边 这把 这双 这顶 这张 这根 这块 那个 那件 那把 那顶 那双 那根 那块 里 上 那边 呢 吧 啊 哈 呗 呀 啦 哦 谢谢 了 就可以 就行 就好 够了 就够了 行 , ! 。 N";
    private static final String SET="安排 弄 来 上 加 加个 加上 补 加一下 套 放 放上 设 设为 设置 设成 设置为 改为 改成 改到 变成 定为 选 选择 定 定成 换成 写成 搞 给个 设定";
    private static final String ALL="全部 全部的 所有 统统 全 全身 全都 都 所有的 一切 N切 整套 每N种 一个也别留 N个也别留 一个不留 N个不留 N个也不留 N个都不要 N个都不留 全部清掉 干净 不管有几种";
    private static final String REMOVE="清除 清掉 清空 消除 去除 去掉 清理 清理掉 解除 取消 洗掉 删掉 归零 清零 解除掉 清 洗 消掉 结束 消去 移除 清除掉 清了 清掉了 全部去掉 把它 清干净 清一下 去掉了 解 解掉 抹掉 拿掉 驱散 擦掉 撤掉";
    private static final String EFFECT="身上 受到 生效 吃到 带着 挂着 已有 存在 现在有 还在 戴着 当前有 持有 身体 带 有 添加 药水 药水状态 状态 状态效果 药水效果 药效 效果 药水附带 药水附加 药水带来 药水附加 附带 附加 增益和减益 正面和负面 正面与负面 增益与减益 从 状态栏";
    private static final String TOOL="拿着 正在拿 正在拿着 手 手上 手中 手里 手持 拿 主手 握着 握 装备 工具 武器 防具 用的 这件装备 那件装备 目前拿着 所持 主手里 放在手里 给它 个 一道 道 N道 个 N个";
    private static final PhraseCover GRANT=new PhraseCover(COMMON,SET,
            "I 拿 添 发 发给 发到 放到 交给 给到 塞 塞进 备 准备 提供 放进 送进 送 送到 交 领 收货 收到 要发 接收 发放 补上 提供 分给 奖励 获得 追加 奖励给 交付 提供 拿到 赠送 送给 发过去 领东西 送过去 放在 物资 东西 补给 物品 道具 货 物品栏 包 背包 背包里 包里 就送 具体 具体是 数量 数量是 一共 总共 个 块 组 条 只 架 段 株 支 瓶 叠 份 双 根 张 片 顶 件 枚 颗 捆 把 本 桶 碗 辆 半 整组 按 再 多些 点 N点 再来");
    private static final PhraseCover MOB=new PhraseCover(COMMON,SET,
            "M I 召唤 召唤出 呼唤 召 生成 刷 刷新 刷出 刷出来 叫 叫来 叫出 召出 放出 变出 变出来 召出来 接连 连续 连着 一次性 N次性 N次 N下子 N口气 连刷 总共 数量 一共 数量是 数量为 总数 总数为 就地 全部 只 个 头 匹 条 名 位 只要 当前位置 当前坐标 站在 站着 站 所在 在 原地 这里 这儿 此处 此地 脚下 我这格 这点 这个点 这一格 这N格 这格 此刻所在 位置 地方 落在 所站 我说的是");
    private static final PhraseCover EQUIPMENT=new PhraseCover(COMMON,TOOL,SET,
            "I H S 附 附上 附个 附魔 附个魔 附加 打 打上 上个 给它 加上 加到 加在 打个 加个 附到 附在 强化到 级 阶 等级 最高 最高级 顶级 满级 最高等级 满级的 满 原版 上限 最大 允许 原版上限 正常上限 最高档 就选 等级设为");
    private static final PhraseCover WASH=new PhraseCover(COMMON,EFFECT,REMOVE,ALL);
    private static final PhraseCover CURE=new PhraseCover(COMMON,EFFECT,REMOVE,"S 其中 只 一种 N种 个 单独 具体 叫 这个状态 名为 除掉");
    private static final PhraseCover BOOST=new PhraseCover(COMMON,EFFECT,SET,
            "S 持续 维持 挂 挂上 添加 给予 套上 生效 来个 获得 施加 开 开个 加持 整 整个 上个 时长 持续时间 时间 强度 等级 保持 个 秒 秒钟 分 分钟 小时 一共 时长为 级 阶");
    private static final PhraseCover ACCOUNT=new PhraseCover(COMMON,SET,
            "经验 经验值 经验等级 等级 级别 当前级 当前这级 当前这一级 当前等级内 经验条 经验条进度 经验点 经验点数 数值 原值 进度 个 点 级 格 级内 这一级 总等级 经验级别 减 减去 减掉 惩罚 罚扣 增加 提高 提升 涨 扣 扣除 扣掉 降 降低 拿走 减少 调低 调高 掉 降级 赏 奖 奖励 发 发给 再发 再加 追加 多加 替换 覆盖 覆盖原值 取代 用 从 按 至 到 为 改 改至 设定为 设定成 校正 修正 调为 调成 调到 直接设为 归零");
    private static final Pattern HIDDEN=Pattern.compile(
            "你再|还要|点半|一共是|然后|传送|最后要|还有|再把|别|不|必须|要是|否则|给他|给她|对他|给你|每人|人手|装到|自己的给|收回|替身|成长|技能|离开|扣掉后|到期|换成其他|生效后|命令|权限|问题|倒计时|等级上限|还差|物品数量|材料数量|减半|负数|两种|每秒|多次|两次|都要|也要|你说|听说|语音|刚才|其实|如果|一起|的附魔书|附魔台|不是|转移|多次|补到|提高到|不能|下次|别的|其他");
    // A named agent of a past action is not the recipient of an order.
    private static final Pattern REPORTED=Pattern.compile(
            "P(?:刚才|刚|现在|刚刚|已经|还|正|要|想|叫|会)?(?:帮我|替我|给我|给了|让我|叫我|请我|发了|送了|交给我|派我|吩咐我|要我)|(?:解除|解掉|清除|取消|移除|清空|删掉|消除|清掉|扣掉|拿走|给|发给|附上|生成|召唤)了(?:我|P|N|[吧啊呀吗]?$)");
    private static final Pattern FUSED=Pattern.compile("([0-9零〇一二两三四五六七八九十百千万]+)个经验点(?:数)?");
    // Topic fronting ("这几只羊" is not enough): only normalize a
    // positive, fully counted species with a distinct imperative clause.
    private static final Pattern TOPIC=Pattern.compile(
            "^(?:我说的是|我要的是|数量是|要的是|我想要的是|我指的是|具体是|就是|我要|我想要)? *("+TimeExpressions.NUMBER+") *(?:只|头|匹|条|个|位|名) *([\\p{IsHan}]{1,10}) *, *(?:请|请你|帮我)?(?:全部|统统|全都|都)?(?:在)?(?:原地|这里|我这里|我脚下|此地|这儿|当前位置|现在的位置)(?:给我|帮我)?(?:生成|召唤|刷出来|刷出|召唤出来|生成出来|召出来)(?:吧|就好|一下|就行|啊|!|。){0,2}$");
    static String summon(String raw,IntentModel model) {
        if(raw.indexOf(',')<0 || !has(raw,"生","刷","召"))return null;
        java.util.regex.Matcher m=TOPIC.matcher(raw);
        if(!m.matches())return null;
        int n=Utterance.integer(m.group(1));
        String mob=m.group(2);
        if(n<=0 || n>100)return null;
        Utterance u=Utterance.scan(mob,model.lexicon);
        if(u==null || !u.text.equals("M") || u.subjects.size()!=1 || u.subjects.get(0).mob==null)return null;
        return "在原地召唤"+n+"只"+mob;
    }
    static String normalize(String original) {
        String s=Normalizer.normalize(original,Normalizer.Form.NFKC).trim();
        if(s.indexOf('@')>=0)s=s.replaceAll("(?<![a-zA-Z0-9_])@s(?![a-zA-Z0-9_])","我");
        if(s.contains("个经验点"))s=FUSED.matcher(s).replaceAll("$1点经验");
        if(s.contains("附") || s.contains("手") || s.contains("效果"))s=s.replace("正在拿的","拿着的").replace("附一下","附上").replace("手持的","手里的");
        if(s.contains("经验"))s=s.replace("当前这级的经验条","经验条").replace("当前等级内的经验值","经验值");
        return s;
    }
    static LocalPlan prove(String raw,IntentModel model,SemanticModel.Prediction vote) {
        if(raw.length()>60 || vote==null || vote.unknown>4)return null;
        if(vote.accepts(.48f) && has(raw,"模式","经验","等级","效果","状态","级数","附","本人","给他","给她","取消","清除")) {
            LocalPlan split=TopicSlots.resolve(DirectiveSlots.read(raw,model),vote);
            if(split!=null)return split;
        }
        if(!vote.accepts(.81f))return null;
        String a=vote.action;
        if(a.equals("MOVE") || a.equals("TP_COORD")) {
            DirectiveSlots fields=DirectiveSlots.read(raw,model);
            if(fields==null)return null;
            LocalPlan p=MotionPhrase.resolve(fields,a);
            return JointIntent.accepts(vote,p,.81f) && OrderProof.accepts(raw,p,model)?p:null;
        }
        String stripped=raw.replace("一个也别留","").replace("一个不留","").replace("一个也不留","").replace("不管有几种","");
        if(HIDDEN.matcher(stripped).find())return null;
        PhraseCover terms;
        switch(a) {
            case "SUMMON": terms=MOB;break;
            case "GIVE": terms=GRANT;break;
            case "ENCHANT":terms=EQUIPMENT;break;
            case "EFFECT":terms=BOOST;break;
            case "CURE":terms=CURE;break;
            case "CLEAR_EFFECTS":terms=WASH;break;
            default: if(!a.startsWith("XP_"))return null;
                terms=ACCOUNT;break;
        }
        DirectiveSlots f=DirectiveSlots.read(raw,model);
        if(f==null || f.u.position!=null || REPORTED.matcher(f.text).find() || !terms.covers(f.text) || f.text.indexOf('P')!=f.text.lastIndexOf('P'))return null;
        if(f.named() && f.from("给我","给自己","给本人","发我","发给我","送给我","为我","把我","让自己","帮他","给他","我自己"))return null;
        if(terms==ACCOUNT && (!f.from("经验","等级","级别") || f.numbers.size()!=1))return null;
        if((terms==GRANT || terms==MOB || terms==BOOST || terms==CURE) && f.indices.length!=1)return null;
        if(terms==EQUIPMENT && (!f.from("附","加上","打上","上个","加到","加个","强化到") || f.indices.length>2 || f.indices.length==0))return null;
        if(terms==WASH && !f.from("所有","每N种","全部","全身","统统","清空","清零","都解除","都清","N个也","全去","全清","全解","全删","都去掉","全消","全移","N切","全都","正面和负面","整个","整套"))return null;
        if(terms==BOOST && !f.from("秒","分钟","小时"))return null;
        if(terms==MOB && f.from("我说的是") && !f.from("全部","都刷","都召"))return null;
        if(terms==MOB && f.from("连续","连着","接连","连刷") && (f.numbers.isEmpty() || f.numbers.get(0).value<=1))return null;
        LocalPlan plan=DirectiveModel.bind(f,a);
        if(!JointIntent.accepts(vote,plan,.81f) || !DirectiveSafety.direction(f.raw,plan)
                || !TypedOrders.valid(raw,plan,model.lexicon) || !CommandEvidence.valid(raw,plan.value)
                || !OrderProof.accepts(raw,plan,model))return null;
        return plan;
    }
}

package top.ctnstudio.ringingoodfortune.data.client.lang;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFCreativeModeTabs;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public final class ZhCnLanguageProvider extends LanguageProvider {
	public ZhCnLanguageProvider(PackOutput output) {
		super(output, RingInGoodFortune.MOD_ID, "zh_cn");
	}

	@Override
	protected void addTranslations() {
		add(RGFBlocks.BIG_FIREWORK.get(), "大烟花");
		add(RGFBlocks.BIG_RED_CRACKER.get(), "大地红");
		add(RGFBlocks.CAISHEN_PRINT.get(), "财神门画");
		add(RGFBlocks.CAISHEN_STATUE.get(), "财神像");
		add(RGFBlocks.COUPLET_BANNER.get(), "横批");
		add(RGFBlocks.VERTICAL_COUPLET.get(), "竖联");
		add(RGFBlocks.EXPLOSIVE_BAMBOO.get(), "爆竹");
		add(RGFBlocks.FAST_FUSE.get(), "快速引线");
		add(RGFBlocks.FESTIVAL_FIREWORK.get(), "烟花");
		add(RGFBlocks.FESTIVAL_LANTERN.get(), "灯笼");
		add(RGFBlocks.MEDIUM_RED_LANTERN.get(), "中号灯笼");
		add(RGFBlocks.LARGE_RED_LANTERN.get(), "大号灯笼");
		add(RGFBlocks.MEDIUM_FESTIVAL_LANTERN.get(), "中号灯笼");
		add(RGFBlocks.LARGE_FESTIVAL_LANTERN.get(), "大号灯笼");
		add(RGFBlocks.FIRECRACKER.get(), "鞭炮");
		add(RGFBlocks.FIRECRACKER_STRING.get(), "挂鞭");
		add(RGFBlocks.FU.get(), "福");
		add(RGFBlocks.FUSE.get(), "引线");
		add(RGFBlocks.GUZHENG_STAND.get(), "琴架");
		add(RGFBlocks.DIAMOND_PAINTING.get(), "菱形字画");
		add(RGFBlocks.KITCHEN_GOD_ALTAR.get(), "祭灶台");
		add(RGFItems.LIGHTER.get(), "打火机");
		add(RGFBlocks.MATCH_CRACKER.get(), "擦炮");
		add(RGFBlocks.PAPER_CUT.get(), "窗花");
		add(RGFBlocks.POON_CHOI.get(), "盆菜");
		add(RGFBlocks.QIN_QIONG_PRINT.get(), "秦琼门画");
		add(RGFBlocks.RED_LANTERN.get(), "灯笼");
		add(RGFBlocks.RICE_CAKE.get(), "年糕");
		add(RGFBlocks.STRONG_FUSE.get(), "强力引线");
		add(RGFBlocks.TWO_STAGE_FIRECRACKER.get(), "二踢脚");
		add(RGFBlocks.WHOLE_FISH.get(), "整鱼");
		add(RGFBlocks.YUCHI_GONG_PRINT.get(), "尉迟恭门画");
		add(RGFBlocks.ZHONG_KUI_PRINT.get(), "钟馗门画");

		add(RGFItems.BAODING_BRAISED_CHICKEN.get(), "保定家常扒鸡");
		add(RGFItems.BEIJING_SAUCE_PORK.get(), "京酱肉丝");
		add(RGFItems.BRAISED_LIONS_HEAD.get(), "红烧狮子头（四喜丸子）");
		add(RGFItems.CANDIED_SWEET_POTATO.get(), "拔丝地瓜");
		add(RGFItems.CANDY.get(), "糖果");
		add(RGFItems.COPPER_COIN.get(), "铜钱");
		add(RGFItems.CRISPY_PORK.get(), "小酥肉");
		add(RGFItems.DUMPLING.get(), "饺子");
		add(RGFItems.FESTIVAL_GUIDE.get(), "年俗指南");
		add(RGFItems.GINGER_COLA.get(), "姜丝可乐");
		add(RGFItems.GOLD_INGOT_SYCEE.get(), "金元宝");
		add(RGFItems.GRANDMAS_PICKLED_GREENS.get(), "外婆菜");
		add(RGFItems.GUZHENG.get(), "古筝");
		add(RGFItems.IRON_BASIN.get(), "铁盆");
		add(RGFItems.JIANFU_PORK.get(), "健腐肉");
		add(RGFItems.KITCHEN_GOD_CANDY.get(), "糖瓜");
		add(RGFItems.LABA_GARLIC.get(), "腊八蒜");
		add(RGFItems.LABA_PORRIDGE.get(), "腊八粥");
		add(RGFItems.LANGFANG_PORK_GARLIC_SCAPES.get(), "廊坊肉炒蒜苔");
		add(RGFItems.LION_DANCE_TOKEN.get(), "醒狮印记");
		add(RGFItems.LUCKY_MONEY.get(), "小孩压岁钱");
		add(RGFItems.PINE_NUT_CORN.get(), "松仁玉米");
		add(RGFItems.RED_DATE.get(), "红枣");
		add(RGFItems.RED_ENVELOPE.get(), "拜年红包");
		add(RGFItems.RED_PAPER.get(), "红纸");
		add(RGFItems.ROAST_CHICKEN.get(), "烧鸡");
		add(RGFItems.SHEET_MUSIC.get(), "乐谱");
		add(RGFItems.SNAP_CRACKER.get(), "摔炮");
		add(RGFItems.SPARKLER.get(), "仙女棒");
		add(RGFItems.TANGYUAN.get(), "汤圆");
		add(RGFItems.WRITING_BRUSH.get(), "毛笔");
		add(RGFItems.YUANXIAO.get(), "元宵");

		add(RGFEntityTypes.EXPLOSIVE_BAMBOO.get(), "爆竹");
		add(RGFEntityTypes.FESTIVAL_FIREWORK.get(), "烟花");
		add(RGFEntityTypes.THROWN_FIRECRACKER.get(), "鞭炮");
		add(RGFEntityTypes.FIRECRACKER_STRING.get(), "挂鞭");
		add(RGFEntityTypes.FLYING_BASIN.get(), "铁盆");
		add(FlyingBasinEntity.BUCKET_NAME_KEY, "铁桶");
		add(RGFEntityTypes.PHYSICS_ITEM.get(), "物理物品");
		add(RGFEntityTypes.RIDEABLE_FIREWORK.get(), "大烟花");
		add(RGFEntityTypes.THROWN_SNAP_CRACKER.get(), "摔炮");
		add(RGFEntityTypes.TWO_STAGE_FIRECRACKER.get(), "二踢脚");

		add(ModAdvancementProvider.descriptionKey("basin_head"), "让炸飞的铁盆或铁桶精准扣在玩家脑袋上");
		add(ModAdvancementProvider.titleKey("basin_head"), "盆从天降");
		add(ModAdvancementProvider.descriptionKey("blast_fishing"), "在水下用鞭炮震飞游鱼");
		add(ModAdvancementProvider.titleKey("blast_fishing"), "年年有鱼");
		add(ModAdvancementProvider.descriptionKey("bow_shot"), "用弓把副手中的鞭炮或摔炮发射出去");
		add(ModAdvancementProvider.titleKey("bow_shot"), "穿杨送福");
		add(ModAdvancementProvider.descriptionKey("chest_prank"), "在容器里引爆一根点燃的鞭炮");
		add(ModAdvancementProvider.titleKey("chest_prank"), "开箱大吉");
		add(ModAdvancementProvider.descriptionKey("kitchen_god_blessing"), "持糖瓜右键烟熏炉，向灶王献上供品");
		add(ModAdvancementProvider.titleKey("kitchen_god_blessing"), "祭灶赐福");
		add(ModAdvancementProvider.descriptionKey("laba_prep"), "制作并品尝腊八粥或腊八蒜");
		add(ModAdvancementProvider.titleKey("laba_prep"), "腊月备年");
		add(ModAdvancementProvider.descriptionKey("root"), "获得节庆烟火、腊八粥或腊八蒜");
		add(ModAdvancementProvider.titleKey("root"), "年声送福");
		add(ModAdvancementProvider.descriptionKey("sky_rider"), "骑乘大烟花一路升空直到顶点绽放");
		add(ModAdvancementProvider.titleKey("sky_rider"), "一飞冲天");
		add(ModAdvancementProvider.descriptionKey("snap_pop"), "丢出一颗摔炮并让它清脆炸响");
		add(ModAdvancementProvider.titleKey("snap_pop"), "一摔即响");
		add(ModAdvancementProvider.descriptionKey("sparkler_night"), "在手中点燃一根仙女棒");
		add(ModAdvancementProvider.titleKey("sparkler_night"), "星火点岁");

		add("screen.ring_in_good_fortune.paper.width", "笔刷大小 %s");
		add("screen.ring_in_good_fortune.paper.undo", "撤销");
		add("screen.ring_in_good_fortune.paper.redo", "重做");
		add("screen.ring_in_good_fortune.paper.clear", "清空");
		add("screen.ring_in_good_fortune.paper.cancel", "取消");
		add("screen.ring_in_good_fortune.paper.save", "保存");
		add("screen.ring_in_good_fortune.paper.save_failed", "无法保存，请检查纸张、毛笔和距离");
		add("screen.ring_in_good_fortune.paper.help", "左键书写 · 右键擦除 · 中键平移 · 滚轮缩放 · Ctrl+Z/Y");
		add("screen.ring_in_good_fortune.paper.paint", "画笔");
		add("screen.ring_in_good_fortune.paper.text", "文字");
		add("screen.ring_in_good_fortune.paper.text_help", "回车换行 · 左拖移动 · 拖角旋转 · 滚轮缩放");
		add("screen.ring_in_good_fortune.paper.input", "输入文字");
		add("screen.ring_in_good_fortune.paper.local_font", "选择本地字体…");
		add("screen.ring_in_good_fortune.paper.opacity", "不透明度 %s%%");
		add("screen.ring_in_good_fortune.paper.import", "滚轮选择字体 · 拖入 TTF / OTF 导入");
		add("screen.ring_in_good_fortune.paper.invalid_font", "导入失败：请使用 24 MiB 以内的 TTF / OTF（最多 8 个）");
		add("screen.ring_in_good_fortune.paper.limit", "最多输入 256 个字符、24 行");

		add("tooltip.ring_in_good_fortune.drawn", "已绘制");
		add(RGFItems.BIG_FIRECRACKERS.get(), "大鞭炮");
		add(RGFEntityTypes.BIG_FIRECRACKERS.get(), "大鞭炮");
		add(RGFEntityTypes.FIREWORK_ROCKET.get(), "烟花火箭");
		add(RGFBlocks.INCENSE_BURNER.get(), "香炉");
		add(RGFBlocks.INCENSE.get(), "香");
		add("tooltip.ring_in_good_fortune.incense_lit", "已点燃");
		add(CreativeTabLayout.ALL_TITLE_KEY, "全部");
		add(CreativeTabLayout.SELECT_CATEGORY_KEY, "选择分类");
		add("creative.ring_in_good_fortune.filter.fireworks", "烟花爆竹");
		add("creative.ring_in_good_fortune.filter.food", "食物");
		add("creative.ring_in_good_fortune.filter.decoration", "装饰");
		add("creative.ring_in_good_fortune.filter.next_page", "下一组筛选");
		add("creative.ring_in_good_fortune.filter.previous_page", "上一组筛选");
		add(CreativeTabLayout.OTHER_TITLE_KEY, "其他");
		add(RGFCreativeModeTabs.TITLE_KEY, "年声送福");

		add("item.ring_in_good_fortune.festival_guide.decorate", "除夕守岁 · 祭灶赐福已完成，可以开始布新。");
		add("item.ring_in_good_fortune.festival_guide.offer", "腊月祭灶 · 持糖瓜右键烟熏炉，向灶王献上供品。");
		add("item.ring_in_good_fortune.festival_guide.prepare", "腊月备年 · 制作并品尝腊八粥或腊八蒜。");
		add("jei.ring_in_good_fortune.world_waxing", "世界交互：上蜡 / 去蜡");
		add("jei.ring_in_good_fortune.world_waxing.unwax_hint", "手持任意斧头右键已放置的物品");
		add("jei.ring_in_good_fortune.world_waxing.wax_hint", "手持蜜脾右键已放置的物品");
		add("message.ring_in_good_fortune.offering.already_blessed", "你已经获得灶王赐福。");
		add("message.ring_in_good_fortune.offering.blessed", "灶王收下了糖瓜，为你赐福。布新阶段已解锁。");
		add("message.ring_in_good_fortune.offering.prepare_first", "先制作并品尝腊八粥或腊八蒜，再来祭灶。");
		add(FirecrackerWaterproof.COATING_HINT, "可上蜡");
		add(FirecrackerWaterproof.COATED_TOOLTIP, "已上蜡");
	}
}

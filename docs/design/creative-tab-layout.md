# 创造栏布局 API

`CreativeTabLayout` 可以绑定任何模组的创造页。通过 `displayItems` 添加真实物品，需要搜索框时可选用 `withSearchBar()`。注册页签时用 holder 的 `getKey()` 绑定布局。客户端按页签实例查找布局，外部模组可直接接入。

```java
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

// 在自己的注册入口中调用。FESTIVAL_TAB、LANTERN 和 FESTIVE_ITEMS 是本模组的声明。
CreativeTabLayout.register(FESTIVAL_TAB.getKey(), CreativeTabLayout.builder()
        .category(ResourceLocation.fromNamespaceAndPath("example", "festival"),
                Component.translatable("creative.example.festival"), CreativeTabLayout.tag(FESTIVE_ITEMS))
        .group(ResourceLocation.fromNamespaceAndPath("example", "lanterns"),
                Component.translatable("creative.example.lanterns"), 10,
                ResourceLocation.fromNamespaceAndPath("example", "creative/lanterns"), true,
                CreativeTabLayout.item(LANTERN))
        .build());
```

- 分类按声明顺序。组按 `priority` 从小到大，同级保持声明顺序。多个组命中时取首个匹配组，未匹配条目进入 `CreativeTabLayout.UNGROUPED`。该 ID 保留给框架。分类和分组 ID 应使用自己的命名空间，标题通过语言文件本地化。
- 年声送福主页左侧依次显示「烟花」「食物」「装饰」「其他」。初次打开显示全部，点击标签筛选，再点同一标签取消筛选。物品展示顺序与所属分类由 `RGFCreativeModeTabs.Entries` 统一定义，不依赖物品是否可食用或可上蜡。
- `toggleFilters()` 启用上述宽标签和再次点击取消筛选的行为。其他布局默认保留「全部」按钮。每页最多显示 5 个 `filter` 标签，只有存在相邻标签页时才显示对应的上下箭头。翻页保留当前筛选和物品滚动位置，切换或取消筛选时才回到首行。
- 匹配参数按任意一项命中处理。可混用 `item(Holder<Item>)`、`tag(TagKey<Item>)` 和普通 `Predicate<ItemStack>`，也可用 `Predicate.and` 组合条件。回调应无副作用，在 UI 读取真实条目时执行。
- 物品列表以原版菜单或搜索结果为输入，按筛选和组顺序一次提交全部命中项。滚轮、滚动条、空槽和取物交互由原版处理，不分页、不补空槽。
- 未提供物品贴图时，DataGen 使用 `block/unfinished` 黑紫棋盘贴图。添加对应的 `textures/item/<id>.png` 后重新运行 `runData` 即可替换；特殊模型单独生成。
- `sprite` 可传 `null` 使用默认组头。传入 `example:creative/lanterns` 时，资源路径为 `assets/example/textures/gui/sprites/creative/lanterns.png`。组的 `defaultExpanded` 指定首次显示的展开状态。

烟花与灯笼以真实图标副本作为组头，默认折叠。组头右下角显示 7×7 黑边白色加减号。按当前可见的九列网格消除同组相邻格之间的分隔线，不跨行首尾、其他分组或快捷栏。烟花展开后可分别打开爆竹类与礼花类。点击组头切换状态，物品放入、丢弃和数字键取物不会把组头带出。搜索页仍使用原版完整物品集合。`childGroup` 先声明父组，再声明子组，父组匹配范围须包含子组成员。

侧栏绘制与鼠标命中共用 `CreativeSidebar` 的按钮列表与坐标。创造页、烟花工作台和毛笔编辑器运行时引用原版按钮、滑轨和容器纹理，跟随资源包。展开格的连接底色在容器背景阶段绘制，组头加减号在容器局部坐标的前景阶段绘制，两者均不得覆盖物品提示框。

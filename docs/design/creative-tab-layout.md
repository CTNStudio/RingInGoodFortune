# 创造栏布局 API

`CreativeTabLayout` 可以绑定任何模组的创造页。用 `withSearchBar()` 创建页签，照常通过 `displayItems` 添加真实物品。注册页签时用 holder 的 `getKey()` 绑定布局。客户端按页签实例查找布局，外部模组可直接接入。

```java
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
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
- 年声送福主页的「节庆用品」筛选本模组命名空间内的页签条目。「鞭炮」组只匹配小鞭炮和摔炮，仙女棒和烟花归入「其他」。
- 匹配参数按任意一项命中处理。可混用 `item(Holder<Item>)`、`tag(TagKey<Item>)` 和普通 `Predicate<ItemStack>`，也可用 `Predicate.and` 组合条件。回调应无副作用，在 UI 读取真实条目时执行。
- 分类和折叠只影响显示。搜索使用原版结果，命中项以真实物品平铺。组头和占位属于视图，`displayItems` 只提供可获取的物品。
- `sprite` 可传 `null` 使用默认组头。传入 `example:creative/lanterns` 时，资源路径为 `assets/example/textures/gui/sprites/creative/lanterns.png`。组的 `defaultExpanded` 指定首次显示的展开状态。

维护横幅尺寸、滚动行或鼠标命中时，统一使用 `io.github.ctnstudio.ringingoodfortune.util.client.creative.CreativeTabBannerUtil` 的坐标换算。

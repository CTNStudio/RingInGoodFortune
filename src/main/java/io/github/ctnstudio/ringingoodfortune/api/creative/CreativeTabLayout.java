package io.github.ctnstudio.ringingoodfortune.api.creative;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabLayout {
    public static final ResourceLocation UNGROUPED = ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "ungrouped");
    public static final String ALL_TITLE_KEY = "creative.ring_in_good_fortune.all";
    public static final String OTHER_TITLE_KEY = "creative.ring_in_good_fortune.other";
    public static final String SELECT_CATEGORY_KEY = "creative.ring_in_good_fortune.category.select";

    private static final Map<ResourceKey<CreativeModeTab>, CreativeTabLayout> LAYOUTS = new ConcurrentHashMap<>();

    private final List<Category> categories;
    private final List<Group> groups;
    private final List<Filter> filters;

    private CreativeTabLayout(List<Category> categories, List<Group> groups, List<Filter> filters) {
        this.categories = List.copyOf(categories);
        this.groups = groups.stream().sorted(Comparator.comparingInt(Group::priority)).toList();
        this.filters = List.copyOf(filters);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static void register(ResourceKey<CreativeModeTab> tab, CreativeTabLayout layout) {
        if (LAYOUTS.putIfAbsent(tab, layout) != null) {
            throw new IllegalStateException("A creative tab layout is already registered for " + tab.location());
        }
    }

    public static @Nullable CreativeTabLayout find(CreativeModeTab tab) {
        return BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).map(LAYOUTS::get).orElse(null);
    }

    public List<Category> categories() {
        return categories;
    }

    public List<Group> groups() {
        return groups;
    }

    public List<Filter> filters() {
        return filters;
    }

    public static Predicate<ItemStack> item(Holder<Item> item) {
        Objects.requireNonNull(item);
        return stack -> stack.is(item);
    }

    public static Predicate<ItemStack> tag(TagKey<Item> tag) {
        Objects.requireNonNull(tag);
        return stack -> stack.is(tag);
    }

    private static Predicate<ItemStack> anyOf(List<Predicate<ItemStack>> members) {
        if (members.isEmpty()) {
            throw new IllegalArgumentException("A creative tab category or group requires at least one matcher");
        }
        return stack -> {
            for (Predicate<ItemStack> member : members) {
                if (member.test(stack)) {
                    return true;
                }
            }
            return false;
        };
    }

    public static final class Builder {
        private final List<Category> categories = new ArrayList<>();
        private final List<Group> groups = new ArrayList<>();
        private final List<Filter> filters = new ArrayList<>();
        private final HashSet<ResourceLocation> categoryIds = new HashSet<>();
        private final HashSet<ResourceLocation> groupIds = new HashSet<>();

        private Builder() {}

        @SafeVarargs
        public final Builder category(ResourceLocation id, Component title, Predicate<ItemStack>... members) {
            Category category = new Category(id, title, anyOf(List.of(members)));
            if (!categoryIds.add(id)) {
                throw new IllegalArgumentException("Duplicate creative tab category: " + id);
            }
            categories.add(category);
            return this;
        }

        @SafeVarargs
        public final Builder group(ResourceLocation id, Component title, int priority, @Nullable ResourceLocation sprite,
                                   boolean defaultExpanded, Predicate<ItemStack>... members) {
            if (UNGROUPED.equals(id)) {
                throw new IllegalArgumentException("Reserved creative tab group ID: " + id);
            }
            Group group = new Group(id, title, priority, sprite, defaultExpanded, anyOf(List.of(members)));
            if (!groupIds.add(id)) {
                throw new IllegalArgumentException("Duplicate creative tab group: " + id);
            }
            groups.add(group);
            return this;
        }

        public Builder filter(Component label, Component title, Predicate<ItemStack> matcher) {
            filters.add(new Filter(label, title, matcher));
            return this;
        }

        public CreativeTabLayout build() {
            return new CreativeTabLayout(categories, groups, filters);
        }
    }

    public static final class Filter {
        private final Component label;
        private final Component title;
        private final Predicate<ItemStack> matcher;

        private Filter(Component label, Component title, Predicate<ItemStack> matcher) {
            this.label = label.copy();
            this.title = title.copy();
            this.matcher = matcher;
        }

        public Component label() {
            return label.copy();
        }

        public Component title() {
            return title.copy();
        }

        public boolean matches(ItemStack stack) {
            return matcher.test(stack);
        }
    }

    public static final class Category {
        private final ResourceLocation id;
        private final Component title;
        private final Predicate<ItemStack> matcher;

        private Category(ResourceLocation id, Component title, Predicate<ItemStack> matcher) {
            this.id = Objects.requireNonNull(id);
            this.title = title.copy();
            this.matcher = matcher;
        }

        public ResourceLocation id() {
            return id;
        }

        public Component title() {
            return title.copy();
        }

        public boolean matches(ItemStack stack) {
            return matcher.test(stack);
        }
    }

    public static final class Group {
        private final ResourceLocation id;
        private final Component title;
        private final int priority;
        private final @Nullable ResourceLocation sprite;
        private final boolean defaultExpanded;
        private final Predicate<ItemStack> matcher;

        private Group(ResourceLocation id, Component title, int priority, @Nullable ResourceLocation sprite,
                      boolean defaultExpanded, Predicate<ItemStack> matcher) {
            this.id = Objects.requireNonNull(id);
            this.title = title.copy();
            this.priority = priority;
            this.sprite = sprite;
            this.defaultExpanded = defaultExpanded;
            this.matcher = matcher;
        }

        public ResourceLocation id() {
            return id;
        }

        public Component title() {
            return title.copy();
        }

        public int priority() {
            return priority;
        }

        public @Nullable ResourceLocation sprite() {
            return sprite;
        }

        public boolean defaultExpanded() {
            return defaultExpanded;
        }

        public boolean matches(ItemStack stack) {
            return matcher.test(stack);
        }
    }
}

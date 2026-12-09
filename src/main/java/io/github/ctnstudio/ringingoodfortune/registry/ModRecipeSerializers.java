package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<WaxingRecipe>> WAXING =
            SERIALIZERS.register("waxing", () -> new SimpleCraftingRecipeSerializer<>(WaxingRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<UnwaxingRecipe>> UNWAXING =
            SERIALIZERS.register("unwaxing", () -> new SimpleCraftingRecipeSerializer<>(UnwaxingRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<FireworkInheritanceRecipe>> FIREWORK_INHERITANCE =
            SERIALIZERS.register("firework_inheritance", () -> new SimpleCraftingRecipeSerializer<>(FireworkInheritanceRecipe::new));

    private ModRecipeSerializers() {}

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}

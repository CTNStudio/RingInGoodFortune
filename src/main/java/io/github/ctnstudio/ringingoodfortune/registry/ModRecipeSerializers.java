package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeSerializers {
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
			DeferredRegister.create(Registries.RECIPE_SERIALIZER, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WaxingRecipe>> WAXING =
			SERIALIZERS.register("waxing", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(WaxingRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new WaxingRecipe())));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<UnwaxingRecipe>> UNWAXING =
			SERIALIZERS.register("unwaxing", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(UnwaxingRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new UnwaxingRecipe())));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FireworkInheritanceRecipe>> FIREWORK_INHERITANCE =
			SERIALIZERS.register("firework_inheritance", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(FireworkInheritanceRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new FireworkInheritanceRecipe())));
}

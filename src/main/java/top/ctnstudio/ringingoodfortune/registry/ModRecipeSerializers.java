package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.recipe.StickyFirecrackerRecipe;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeSerializers {
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
			DeferredRegister.create(Registries.RECIPE_SERIALIZER, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StickyFirecrackerRecipe>> STICKY_FIRECRACKER =
			SERIALIZERS.register("sticky_firecracker", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(StickyFirecrackerRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new StickyFirecrackerRecipe())));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WaxingRecipe>> WAXING =
			SERIALIZERS.register("waxing", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(WaxingRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new WaxingRecipe())));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<UnwaxingRecipe>> UNWAXING =
			SERIALIZERS.register("unwaxing", () -> new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(UnwaxingRecipe::new), net.minecraft.network.codec.StreamCodec.unit(new UnwaxingRecipe())));
}

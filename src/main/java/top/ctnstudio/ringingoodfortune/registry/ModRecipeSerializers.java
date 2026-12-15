package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.recipe.StickyFirecrackerRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;

public final class ModRecipeSerializers {
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
			DeferredRegister.create(Registries.RECIPE_SERIALIZER, RingInGoodFortune.MOD_ID);

	public static final RegistryObject<SimpleCraftingRecipeSerializer<StickyFirecrackerRecipe>> STICKY_FIRECRACKER =
			SERIALIZERS.register("sticky_firecracker", () -> new SimpleCraftingRecipeSerializer<>(StickyFirecrackerRecipe::new));
	public static final RegistryObject<SimpleCraftingRecipeSerializer<WaxingRecipe>> WAXING =
			SERIALIZERS.register("waxing", () -> new SimpleCraftingRecipeSerializer<>(WaxingRecipe::new));
	public static final RegistryObject<SimpleCraftingRecipeSerializer<UnwaxingRecipe>> UNWAXING =
			SERIALIZERS.register("unwaxing", () -> new SimpleCraftingRecipeSerializer<>(UnwaxingRecipe::new));
}

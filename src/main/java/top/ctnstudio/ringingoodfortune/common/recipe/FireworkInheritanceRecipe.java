package top.ctnstudio.ringingoodfortune.common.recipe;

import top.ctnstudio.ringingoodfortune.registry.ModCommonItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.gameplay.firework.Fireworks;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;

import java.util.ArrayList;
import java.util.List;

public final class FireworkInheritanceRecipe extends CustomRecipe {
	private static final int MAX_INHERITED_EXPLOSIONS = 7;
	private static final int MAX_FLIGHT_DURATION = 3;

	public FireworkInheritanceRecipe(ResourceLocation id, CraftingBookCategory category) {
		super(id, category);
	}

	public static boolean isInheritableFirework(ItemStack stack) {
		return stack.is(ModItemTags.FIREWORK_TUBES);
	}

	@Override
	public boolean matches(CraftingContainer input, @NotNull Level level) {
		ItemStack target = ItemStack.EMPTY;
		int gunpowderCount = 0;

		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (isInheritableFirework(stack)) {
				if (!target.isEmpty()) {
					return false;
				}
				target = stack;
			} else if (stack.is(ModCommonItemTags.GUNPOWDERS)) {
				gunpowderCount++;
				if (gunpowderCount > MAX_FLIGHT_DURATION) {
					return false;
				}
			} else if (!stack.is(Items.FIREWORK_ROCKET) && !stack.is(Items.FIREWORK_STAR)) {
				return false;
			}
		}
		return !target.isEmpty() && (input.getItems().stream().filter(stack -> !stack.isEmpty()).count() > 1 || ModDataComponents.FIREWORKS.has(target));
	}

	@Override
	public @NotNull ItemStack assemble(CraftingContainer input, @NotNull RegistryAccess registries) {
		ItemStack target = ItemStack.EMPTY;
		List<ItemStack> rockets = new ArrayList<>();
		List<ItemStack> stars = new ArrayList<>();
		int gunpowderCount = 0;

		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (isInheritableFirework(stack)) {
				if (!target.isEmpty()) {
					return ItemStack.EMPTY;
				}
				target = stack;
			} else if (stack.is(Items.FIREWORK_ROCKET)) {
				rockets.add(stack);
			} else if (stack.is(Items.FIREWORK_STAR)) {
				stars.add(stack);
			} else if (stack.is(ModCommonItemTags.GUNPOWDERS)) {
				gunpowderCount++;
				if (gunpowderCount > MAX_FLIGHT_DURATION) {
					return ItemStack.EMPTY;
				}
			} else {
				return ItemStack.EMPTY;
			}
		}

		if (target.isEmpty()) {
			return ItemStack.EMPTY;
		}

		ItemStack result = target.copyWithCount(1);
		if (input.getItems().stream().filter(stack -> !stack.isEmpty()).count() == 1) {
			if (!ModDataComponents.FIREWORKS.has(target)) {
				return ItemStack.EMPTY;
			}
			ModDataComponents.FIREWORKS.remove(result);
			return result;
		}

		int flightDuration = 0;
		List<CompoundTag> explosions = new ArrayList<>();
		for (ItemStack rocket : rockets) {
			Fireworks rocketData = ModDataComponents.FIREWORKS.get(rocket);
			if (rocketData != null) {
				flightDuration = Math.max(flightDuration, rocketData.flightDuration());
				for (CompoundTag explosion : rocketData.explosions()) {
					if (explosions.size() < MAX_INHERITED_EXPLOSIONS) {
						explosions.add(explosion);
					}
				}
			} else {
				flightDuration = Math.max(flightDuration, 1);
			}
		}

		for (ItemStack star : stars) {
			CompoundTag explosion = ModDataComponents.EXPLOSION.get(star);
			if (explosion != null && explosions.size() < MAX_INHERITED_EXPLOSIONS) {
				explosions.add(explosion);
			}
		}

		flightDuration = Mth.clamp(flightDuration + gunpowderCount, 1, MAX_FLIGHT_DURATION);
		ModDataComponents.FIREWORKS.set(result, new Fireworks(flightDuration, List.copyOf(explosions)));
		return result;
	}

	@Override
	public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingContainer input) {
		NonNullList<ItemStack> remaining = super.getRemainingItems(input);
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (isInheritableFirework(stack)) {
				Fireworks existing = ModDataComponents.FIREWORKS.get(stack);
				if (existing != null) {
					ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
					ModDataComponents.FIREWORKS.set(rocket, existing);
					remaining.set(slot, rocket);
				}
			}
		}
		return remaining;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 1;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer() {
		return ModRecipeSerializers.FIREWORK_INHERITANCE.get();
	}
}

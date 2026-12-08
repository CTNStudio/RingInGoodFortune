package io.github.ctnstudio.ringingoodfortune.common.recipe;

import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class FireworkInheritanceRecipe extends CustomRecipe {
    private static final int MAX_INHERITED_EXPLOSIONS = 7;
    private static final int MAX_FLIGHT_DURATION = 3;

    public FireworkInheritanceRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static boolean isInheritableFirework(ItemStack stack) {
        return stack.is(ModItems.FESTIVAL_FIREWORK.get())
                || stack.is(ModItems.BIG_FIREWORK.get())
                || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get());
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean hasTarget = false;
        boolean hasModifier = false;
        int gunpowderCount = 0;

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (isInheritableFirework(stack)) {
                if (hasTarget) {
                    return false;
                }
                hasTarget = true;
            } else if (stack.is(Items.FIREWORK_ROCKET) || stack.is(Items.FIREWORK_STAR)) {
                hasModifier = true;
            } else if (stack.is(Items.GUNPOWDER)) {
                gunpowderCount++;
                if (gunpowderCount > MAX_FLIGHT_DURATION) {
                    return false;
                }
                hasModifier = true;
            } else {
                return false;
            }
        }
        return hasTarget && hasModifier;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack target = ItemStack.EMPTY;
        List<ItemStack> rockets = new ArrayList<>();
        List<ItemStack> stars = new ArrayList<>();
        int gunpowderCount = 0;

        for (int slot = 0; slot < input.size(); slot++) {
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
            } else if (stack.is(Items.GUNPOWDER)) {
                gunpowderCount++;
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (target.isEmpty() || (rockets.isEmpty() && stars.isEmpty() && gunpowderCount == 0)) {
            return ItemStack.EMPTY;
        }

        Fireworks existing = target.get(DataComponents.FIREWORKS);
        int flightDuration = existing != null ? existing.flightDuration() : 0;
        List<FireworkExplosion> explosions = new ArrayList<>();
        if (existing != null) {
            explosions.addAll(existing.explosions());
        }

        for (ItemStack rocket : rockets) {
            Fireworks rocketData = rocket.get(DataComponents.FIREWORKS);
            if (rocketData != null) {
                flightDuration = Math.max(flightDuration, rocketData.flightDuration());
                for (FireworkExplosion explosion : rocketData.explosions()) {
                    if (explosions.size() < MAX_INHERITED_EXPLOSIONS) {
                        explosions.add(explosion);
                    }
                }
            } else {
                flightDuration = Math.max(flightDuration, 1);
            }
        }

        for (ItemStack star : stars) {
            FireworkExplosion explosion = star.get(DataComponents.FIREWORK_EXPLOSION);
            if (explosion != null && explosions.size() < MAX_INHERITED_EXPLOSIONS) {
                explosions.add(explosion);
            }
        }

        if (gunpowderCount > 0) {
            int base = flightDuration == 0 ? 0 : flightDuration;
            flightDuration = Math.min(MAX_FLIGHT_DURATION, base + gunpowderCount);
        }
        flightDuration = Math.clamp(flightDuration == 0 ? 1 : flightDuration, 1, MAX_FLIGHT_DURATION);

        ItemStack result = target.copyWithCount(1);
        result.set(DataComponents.FIREWORKS, new Fireworks(flightDuration, List.copyOf(explosions)));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.FIREWORK_INHERITANCE.get();
    }
}

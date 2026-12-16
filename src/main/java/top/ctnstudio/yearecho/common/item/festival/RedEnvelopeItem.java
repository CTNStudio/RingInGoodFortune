package top.ctnstudio.yearecho.common.item.festival;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import top.ctnstudio.yearecho.common.inventory.RedEnvelopeMenu;
import top.ctnstudio.yearecho.registry.ModItems;

import java.util.List;

public final class RedEnvelopeItem extends Item {
	private static final String WISH = "yearecho_wish";

	public RedEnvelopeItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	public static boolean accepts(ItemStack gift) {
		return !gift.isEmpty() && gift.getCount() <= gift.getMaxStackSize()
				&& !(gift.getItem() instanceof RedEnvelopeItem) && gift.canFitInsideContainerItems()
				&& !gift.has(DataComponents.CONTAINER) && !gift.has(DataComponents.BUNDLE_CONTENTS);
	}

	public static boolean sealed(ItemStack stack) {
		return stack.has(DataComponents.CONTAINER);
	}

	public static ItemStack gift(ItemStack stack) {
		if (!stack.is(ModItems.RED_ENVELOPE.get())) return ItemStack.EMPTY;
		var contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		if (contents.getSlots() != 1) return ItemStack.EMPTY;
		ItemStack gift = contents.getStackInSlot(0);
		return accepts(gift) ? gift.copy() : ItemStack.EMPTY;
	}

	public static ItemStack seal(ItemStack blank, ItemStack gift, String wish) {
		ItemStack sealed = blank.copyWithCount(1);
		sealed.set(DataComponents.MAX_STACK_SIZE, 1);
		sealed.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(gift)));
		CustomData.update(DataComponents.CUSTOM_DATA, sealed, tag -> tag.putString(WISH, wish));
		return sealed;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer server && !player.isSpectator()) {
			ItemStack reward;
			if (stack.is(ModItems.LUCKY_MONEY.get())) {
				reward = level.getRandom().nextInt(10) == 0
						? new ItemStack(ModItems.GOLD_INGOT_SYCEE.get())
						: new ItemStack(ModItems.COPPER_COIN.get(), 1 + level.getRandom().nextInt(5));
			} else if (!sealed(stack)) {
				server.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
						new RedEnvelopeMenu(id, inventory, hand), stack.getHoverName()));
				return InteractionResult.SUCCESS;
			} else {
				reward = gift(stack);
				if (reward.isEmpty()) return InteractionResult.FAIL;
				String wish = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(WISH, "");
				if (!wish.isBlank()) server.sendSystemMessage(Component.translatable("message.yearecho.envelope.wish", wish));
			}
			if (stack.getCount() == 1) return InteractionResult.SUCCESS.heldItemTransformedTo(reward);
			stack.shrink(1);
			player.getInventory().placeItemBackInInventory(reward);
		}
		return InteractionResult.SUCCESS;
	}
}

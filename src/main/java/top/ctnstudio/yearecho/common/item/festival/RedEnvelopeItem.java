package top.ctnstudio.yearecho.common.item.festival;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import top.ctnstudio.yearecho.common.inventory.RedEnvelopeMenu;
import top.ctnstudio.yearecho.registry.ModItems;

public final class RedEnvelopeItem extends Item {
	private static final String GIFT = "yearecho_gift";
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
				&& !(gift.getItem() instanceof RedEnvelopeItem) && gift.getItem().canFitInsideContainerItems()
				&& !gift.is(Items.BUNDLE);
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return sealed(stack) ? 1 : super.getMaxStackSize(stack);
	}

	public static boolean sealed(ItemStack stack) {
		return stack.getTagElement(GIFT) != null;
	}

	public static ItemStack gift(ItemStack stack) {
		if (!stack.is(ModItems.RED_ENVELOPE.get())) return ItemStack.EMPTY;
		CompoundTag contents = stack.getTagElement(GIFT);
		if (contents == null) return ItemStack.EMPTY;
		ItemStack gift = ItemStack.of(contents);
		return accepts(gift) ? gift : ItemStack.EMPTY;
	}

	public static ItemStack seal(ItemStack blank, ItemStack gift, String wish) {
		ItemStack sealed = blank.copyWithCount(1);
		sealed.getOrCreateTag().put(GIFT, gift.save(new CompoundTag()));
		sealed.getOrCreateTag().putString(WISH, wish);
		return sealed;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer server && !player.isSpectator()) {
			ItemStack reward;
			if (stack.is(ModItems.LUCKY_MONEY.get())) {
				reward = level.random.nextInt(10) == 0
						? new ItemStack(ModItems.GOLD_INGOT_SYCEE.get())
						: new ItemStack(ModItems.COPPER_COIN.get(), 1 + level.random.nextInt(5));
			} else if (!sealed(stack)) {
				server.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
						new RedEnvelopeMenu(id, inventory, hand), stack.getHoverName()));
				return InteractionResultHolder.success(stack);
			} else {
				reward = gift(stack);
				if (reward.isEmpty()) return InteractionResultHolder.fail(stack);
				String wish = stack.getOrCreateTag().getString(WISH);
				if (!wish.isBlank()) server.sendSystemMessage(Component.translatable("message.yearecho.envelope.wish", wish));
			}
			// Forge restores the original count and damage on the returned stack in creative mode.
			if (server.isCreative()) {
				if (stack.getCount() == 1) server.setItemInHand(hand, reward);
				else {
					server.setItemInHand(hand, stack.copyWithCount(stack.getCount() - 1));
					server.getInventory().placeItemBackInInventory(reward);
				}
				server.inventoryMenu.sendAllDataToRemote();
				return InteractionResultHolder.success(stack);
			}
			if (stack.getCount() == 1) return InteractionResultHolder.success(reward);
			stack.shrink(1);
			player.getInventory().placeItemBackInInventory(reward);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}

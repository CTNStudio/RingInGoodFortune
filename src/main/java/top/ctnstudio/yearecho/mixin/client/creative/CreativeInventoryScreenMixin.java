package top.ctnstudio.yearecho.mixin.client.creative;

import top.ctnstudio.yearecho.client.creative.CreativeTabScreenRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.yearecho.api.creative.CreativeTabLayout;
import top.ctnstudio.yearecho.client.creative.CreativeTabScreenState;

import java.util.Collection;

@Mixin(value = CreativeModeInventoryScreen.class, priority = 900)
public abstract class CreativeInventoryScreenMixin implements CreativeTabScreenState.Access {
	@Shadow
	private static CreativeModeTab selectedTab;
	@Unique
	private final CreativeTabScreenState yearEcho$creativeState = new CreativeTabScreenState();
	@Shadow
	private float scrollOffs;

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void yearEcho$background(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick, CallbackInfo callback) {
		CreativeTabScreenRenderer.render((CreativeModeInventoryScreen)(Object)this, this, graphics, mouseX, mouseY);
	}

	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void yearEcho$group(@Nullable Slot slot, int index, int button, ContainerInput click, CallbackInfo callback) {
		if (slot == null || yearEcho$creativeState.marker(slot.getItem()).isEmpty()) return;
		callback.cancel();
		if (click == ContainerInput.PICKUP && yearEcho$menu().getCarried().isEmpty()
				&& yearEcho$creativeState.toggle(slot.getItem())) {
			yearEcho$showLayout(false);
		}
	}

	@Inject(method = "selectTab", at = @At("HEAD"))
	private void yearEcho$clearCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
		yearEcho$creativeState.deactivate();
	}

	@Inject(method = "selectTab", at = @At("TAIL"))
	private void yearEcho$activateCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
		if (!tab.hasSearchBar()) {
			yearEcho$refreshCreativeLayout();
		}
	}

	@Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
	private void yearEcho$refreshCreativeTabContents(Collection<ItemStack> items, CallbackInfo callback) {
		if (!selectedTab.hasSearchBar()) {
			yearEcho$refreshCreativeLayout();
		}
	}

	@Inject(method = "refreshSearchResults", at = @At("TAIL"))
	private void yearEcho$refreshCreativeSearch(CallbackInfo callback) {
		yearEcho$refreshCreativeLayout();
	}

	@Unique
	private void yearEcho$refreshCreativeLayout() {
		CreativeTabLayout layout = yearEcho$findLayout();
		if (layout == null) {
			yearEcho$creativeState.deactivate();
			return;
		}

		yearEcho$creativeState.activate(selectedTab, layout, yearEcho$menu().items);
		yearEcho$showLayout(false);
	}

	@WrapOperation(method = {"refreshCurrentTabContents", "resize"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getScrollForRowIndex(I)F"))
	private float yearEcho$normalizeScroll(ItemPickerMenu menu, int firstRow, Operation<Float> original) {
		return yearEcho$findLayout() != null && !menu.canScroll() ? 0.0F : original.call(menu, firstRow);
	}

	@Override
	public CreativeTabScreenState yearEcho$creativeState() {
		return yearEcho$creativeState;
	}

	@Override
	public void yearEcho$showLayout(boolean resetScroll) {
		if (!yearEcho$creativeState.isActive()) {
			return;
		}

		var menu = yearEcho$menu();
		var items = yearEcho$creativeState.visibleItems();
		if (!resetScroll && menu.items.equals(items)) {
			return;
		}
		menu.items.clear();
		menu.items.addAll(items);
		if (resetScroll || !menu.canScroll()) {
			scrollOffs = 0.0F;
		}
		menu.scrollTo(scrollOffs);
	}

	@Unique
	private @Nullable CreativeTabLayout yearEcho$findLayout() {
		return selectedTab.getType() == CreativeModeTab.Type.CATEGORY
				? CreativeTabLayout.find(selectedTab) : null;
	}

	@Unique
	private ItemPickerMenu yearEcho$menu() {
		return ((CreativeModeInventoryScreen) (Object) this).getMenu();
	}
}

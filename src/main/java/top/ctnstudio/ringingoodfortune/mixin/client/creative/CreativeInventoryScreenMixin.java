package top.ctnstudio.ringingoodfortune.mixin.client.creative;

import top.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenRenderer;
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
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import top.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenState;

import java.util.Collection;

@Mixin(value = CreativeModeInventoryScreen.class, priority = 900)
public abstract class CreativeInventoryScreenMixin implements CreativeTabScreenState.Access {
	@Shadow
	private static CreativeModeTab selectedTab;
	@Unique
	private final CreativeTabScreenState ringInGoodFortune$creativeState = new CreativeTabScreenState();
	@Shadow
	private float scrollOffs;

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void ringInGoodFortune$background(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick, CallbackInfo callback) {
		CreativeTabScreenRenderer.render((CreativeModeInventoryScreen)(Object)this, this, graphics, mouseX, mouseY);
	}

	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void ringInGoodFortune$group(@Nullable Slot slot, int index, int button, ContainerInput click, CallbackInfo callback) {
		if (slot == null || ringInGoodFortune$creativeState.marker(slot.getItem()).isEmpty()) return;
		callback.cancel();
		if (click == ContainerInput.PICKUP && ringInGoodFortune$menu().getCarried().isEmpty()
				&& ringInGoodFortune$creativeState.toggle(slot.getItem())) {
			ringInGoodFortune$showLayout(false);
		}
	}

	@Inject(method = "selectTab", at = @At("HEAD"))
	private void ringInGoodFortune$clearCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
		ringInGoodFortune$creativeState.deactivate();
	}

	@Inject(method = "selectTab", at = @At("TAIL"))
	private void ringInGoodFortune$activateCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
		if (!tab.hasSearchBar()) {
			ringInGoodFortune$refreshCreativeLayout();
		}
	}

	@Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
	private void ringInGoodFortune$refreshCreativeTabContents(Collection<ItemStack> items, CallbackInfo callback) {
		if (!selectedTab.hasSearchBar()) {
			ringInGoodFortune$refreshCreativeLayout();
		}
	}

	@Inject(method = "refreshSearchResults", at = @At("TAIL"))
	private void ringInGoodFortune$refreshCreativeSearch(CallbackInfo callback) {
		ringInGoodFortune$refreshCreativeLayout();
	}

	@Unique
	private void ringInGoodFortune$refreshCreativeLayout() {
		CreativeTabLayout layout = ringInGoodFortune$findLayout();
		if (layout == null) {
			ringInGoodFortune$creativeState.deactivate();
			return;
		}

		ringInGoodFortune$creativeState.activate(selectedTab, layout, ringInGoodFortune$menu().items);
		ringInGoodFortune$showLayout(false);
	}

	@WrapOperation(method = {"refreshCurrentTabContents", "resize"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getScrollForRowIndex(I)F"))
	private float ringInGoodFortune$normalizeScroll(ItemPickerMenu menu, int firstRow, Operation<Float> original) {
		return ringInGoodFortune$findLayout() != null && !menu.canScroll() ? 0.0F : original.call(menu, firstRow);
	}

	@Override
	public CreativeTabScreenState ringInGoodFortune$creativeState() {
		return ringInGoodFortune$creativeState;
	}

	@Override
	public void ringInGoodFortune$showLayout(boolean resetScroll) {
		if (!ringInGoodFortune$creativeState.isActive()) {
			return;
		}

		var menu = ringInGoodFortune$menu();
		var items = ringInGoodFortune$creativeState.visibleItems();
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
	private @Nullable CreativeTabLayout ringInGoodFortune$findLayout() {
		return selectedTab.getType() == CreativeModeTab.Type.CATEGORY
				? CreativeTabLayout.find(selectedTab) : null;
	}

	@Unique
	private ItemPickerMenu ringInGoodFortune$menu() {
		return ((CreativeModeInventoryScreen) (Object) this).getMenu();
	}
}

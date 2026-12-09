package io.github.ctnstudio.ringingoodfortune.mixin.client.creative;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenState;
import io.github.ctnstudio.ringingoodfortune.util.client.creative.CreativeTabBannerUtil;
import java.util.Collection;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CreativeModeInventoryScreen.class, priority = 900)
public abstract class CreativeInventoryScreenMixin implements CreativeTabScreenState.Access {
    @Shadow private static CreativeModeTab selectedTab;
    @Shadow private float scrollOffs;
    @Unique private final CreativeTabScreenState ringInGoodFortune$creativeState = new CreativeTabScreenState();

    @Inject(method = "selectTab", at = @At("HEAD"))
    private void ringInGoodFortune$clearCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
        ringInGoodFortune$creativeState.deactivate();
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void ringInGoodFortune$activateCreativeLayout(CreativeModeTab tab, CallbackInfo callback) {
        ringInGoodFortune$refreshCreativeLayout();
    }

    @Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
    private void ringInGoodFortune$refreshCreativeTabContents(Collection<ItemStack> items, CallbackInfo callback) {
        ringInGoodFortune$refreshCreativeLayout();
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

        ringInGoodFortune$creativeState.activate(selectedTab, layout, selectedTab.getDisplayItems());
        ringInGoodFortune$showLayout();
    }

    @WrapOperation(method = {"refreshCurrentTabContents", "resize"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getScrollForRowIndex(I)F"))
    private float ringInGoodFortune$normalizeScroll(ItemPickerMenu menu, int firstRow, Operation<Float> original) {
        return ringInGoodFortune$findLayout() != null && !menu.canScroll() ? 0.0F : original.call(menu, firstRow);
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void ringInGoodFortune$protectPadding(@Nullable Slot slot, int slotId, int button, ClickType type,
                                                 CallbackInfo callback) {
        var view = ringInGoodFortune$creativeState.view();
        if (view == null || slot == null || slot.index < 0 || slot.index >= CreativeTabBannerUtil.VISIBLE_SLOTS || slot.hasItem()
                || slot != ringInGoodFortune$menu().getSlot(slot.index)) {
            return;
        }

        if (view.isPadding(slot.index)) {
            callback.cancel();
        }
    }

    @Override
    public CreativeTabScreenState ringInGoodFortune$creativeState() {
        return ringInGoodFortune$creativeState;
    }

    @Override
    public void ringInGoodFortune$showLayout() {
        var view = ringInGoodFortune$creativeState.view();
        if (view == null) {
            return;
        }

        var menu = ringInGoodFortune$menu();
        menu.items.clear();
        menu.items.addAll(view.slots());
        scrollOffs = 0.0F;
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

package io.github.ctnstudio.ringingoodfortune.events.client;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenRenderer;
import io.github.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class CreativeInventoryEvents {
    @SubscribeEvent
    public static void tagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.screen instanceof CreativeTabScreenState.Access access) {
                int firstRow = access.ringInGoodFortune$firstRow();
                if (access.ringInGoodFortune$creativeState().refreshAfterTagUpdate()) {
                    access.ringInGoodFortune$showLayout(firstRow);
                }
            }
        });
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen screen
                && screen instanceof CreativeTabScreenState.Access access) {
            CreativeTabScreenRenderer.render(screen, access, event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
        }
    }

    @SubscribeEvent
    public static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)
                || !(screen instanceof CreativeTabScreenState.Access access)) {
            return;
        }

        var banner = CreativeTabScreenRenderer.bannerAt(screen, access, event.getMouseX(), event.getMouseY());
        boolean actionable = banner != null
                || CreativeTabScreenRenderer.overCategory(screen, access, event.getMouseX(), event.getMouseY());
        if (actionable || CreativeTabScreenRenderer.paddingAt(screen, access, event.getMouseX(), event.getMouseY())) {
            access.ringInGoodFortune$creativeState().press(event.getButton(), actionable, banner == null ? null : banner.id());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void mouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if (event.getScreen() instanceof CreativeTabScreenState.Access access
                && access.ringInGoodFortune$creativeState().isPressed(event.getMouseButton())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void mouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)
                || !(screen instanceof CreativeTabScreenState.Access access)) {
            return;
        }

        var state = access.ringInGoodFortune$creativeState();
        int button = event.getButton();
        if (!state.isPressed(button)) {
            return;
        }

        event.setCanceled(true);
        var banner = CreativeTabScreenRenderer.bannerAt(screen, access, event.getMouseX(), event.getMouseY());
        boolean overControl = banner != null
                || CreativeTabScreenRenderer.overCategory(screen, access, event.getMouseX(), event.getMouseY());
        if (!state.release(button, overControl, banner == null ? null : banner.id()) || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }

        if (banner == null) {
            state.cycleCategory();
            access.ringInGoodFortune$showLayout(0);
        } else if (screen.getMenu().getCarried().isEmpty()) {
            access.ringInGoodFortune$showLayout(state.toggle(banner.id(), access.ringInGoodFortune$firstRow()));
        }
    }
}

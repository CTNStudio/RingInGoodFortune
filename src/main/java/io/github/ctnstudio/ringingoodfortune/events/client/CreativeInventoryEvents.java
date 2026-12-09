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
                if (access.ringInGoodFortune$creativeState().refreshAfterTagUpdate()) {
                    access.ringInGoodFortune$showLayout();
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

        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || !screen.getMenu().getCarried().isEmpty()) {
            return;
        }
        var state = access.ringInGoodFortune$creativeState();
        int control = CreativeTabScreenRenderer.controlAt(screen, state, event.getMouseX(), event.getMouseY());
        if (control >= 0) {
            state.press(control);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void mouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if (event.getScreen() instanceof CreativeTabScreenState.Access access
                && event.getMouseButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && access.ringInGoodFortune$creativeState().isPressed()) {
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
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || !state.isPressed()) {
            return;
        }

        event.setCanceled(true);
        int control = CreativeTabScreenRenderer.controlAt(screen, state, event.getMouseX(), event.getMouseY());
        if (state.release(control) && screen.getMenu().getCarried().isEmpty()) {
            CreativeTabScreenRenderer.activateControl(state, control);
            access.ringInGoodFortune$showLayout();
        }
    }
}

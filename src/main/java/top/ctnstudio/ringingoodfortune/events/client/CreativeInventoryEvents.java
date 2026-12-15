package top.ctnstudio.ringingoodfortune.events.client;

import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenRenderer;
import top.ctnstudio.ringingoodfortune.client.creative.CreativeTabScreenState;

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
				access.ringInGoodFortune$showLayout(false);
			}
		});
	}

	@SubscribeEvent
	public static void render(ContainerScreenEvent.Render.Background event) {
		if (event.getContainerScreen() instanceof CreativeModeInventoryScreen screen
				&& screen instanceof CreativeTabScreenState.Access access) {
			CreativeTabScreenRenderer.render(screen, access, event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
		}
	}

	@SubscribeEvent
	public static void renderMarkers(ContainerScreenEvent.Render.Foreground event) {
		if (event.getContainerScreen() instanceof CreativeModeInventoryScreen screen
				&& screen instanceof CreativeTabScreenState.Access access) {
			CreativeTabScreenRenderer.markers(screen, access, event.getGuiGraphics());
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
		if (state.release(control) && screen.getMenu().getCarried().isEmpty() && state.activateControl(control)) {
			access.ringInGoodFortune$showLayout(true);
		}
	}
}

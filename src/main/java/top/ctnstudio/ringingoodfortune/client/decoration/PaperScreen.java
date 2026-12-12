package top.ctnstudio.ringingoodfortune.client.decoration;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;
import top.ctnstudio.ringingoodfortune.common.decoration.Ink;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperBlock;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperPayload;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperRun;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperSurface;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PaperScreen extends Screen {
	private static final String KEY = "screen.ring_in_good_fortune.paper.";
	private final BlockPos pos;
	private final PaperRun run;
	private final boolean horizontal;
	private final Identifier[] paper;
	private final ArrayDeque<List<String>> undo = new ArrayDeque<>();
	private final ArrayDeque<List<String>> redo = new ArrayDeque<>();
	private List<String> tiles;
	private List<String> baseline;
	private Ink.Stroke[] strokes;
	private int dragging = -1;
	private double left, top, scale, lastX, lastY;
	private boolean full;

	public PaperScreen(BlockPos pos, PaperRun run) {
		super(run.state.getBlock().getName());
		this.pos = pos;
		this.run = run;
		this.tiles = run.tiles;
		this.horizontal = run.state.is(ModBlocks.COUPLET_BANNER.get());
		paper = new Identifier[tiles.size()];
		for (int index = 0; index < paper.length; index++) {
			BlockState state = run.state;
			if (state.hasProperty(PaperBlock.PART)) {
				state = state.setValue(PaperBlock.PART, PaperBlock.part(index > 0, index + 1 < paper.length));
			}
			paper[index] = InkTextures.paper(PaperSurface.texture(state));
		}
	}

	@Override
	protected void init() {
		int columns = horizontal ? paper.length : 1;
		int rows = horizontal ? 1 : paper.length;
		scale = Math.min((width - 36.0) / columns, (height - 76.0) / rows);
		left = (width - scale * columns) / 2;
		top = (height - scale * rows) / 2;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, width, height, 0xED20171A);
		graphics.enableScissor(0, 30, width, height - 26);
		for (int index = 0; index < paper.length; index++) {
			int column = horizontal ? index : 0;
			int row = horizontal ? 0 : index;
			int startX = (int) Math.round(left + column * scale);
			int startY = (int) Math.round(top + row * scale);
			int tileWidth = (int) Math.round(left + (column + 1) * scale) - startX;
			int tileHeight = (int) Math.round(top + (row + 1) * scale) - startY;
			if (startX + tileWidth < 0 || startX >= width || startY + tileHeight < 30 || startY >= height - 26) continue;
			blit(graphics, paper[index], startX, startY, tileWidth, tileHeight);
			String tile = tiles.get(index);
			if (!tile.isEmpty()) blit(graphics, InkTextures.ink(tile), startX, startY, tileWidth, tileHeight);
		}
		graphics.disableScissor();
		graphics.fill(0, 0, width, 29, 0xFF43232B);
		graphics.fill(0, 28, width, 29, 0xFFBE9055);
		graphics.text(font, title, 10, 10, 0xFFFFE3AF);
		button(graphics, 0, "undo", !undo.isEmpty(), mouseX, mouseY);
		button(graphics, 1, "redo", !redo.isEmpty(), mouseX, mouseY);
		button(graphics, 2, "clear", true, mouseX, mouseY);
		button(graphics, 3, "cancel", true, mouseX, mouseY);
		button(graphics, 4, "save", true, mouseX, mouseY);
		graphics.centeredText(font, Component.translatable(KEY + (full ? "full" : "help")),
				width / 2, height - 17, full ? 0xFFFF7777 : 0xFFECD7BD);
	}

	private static void blit(GuiGraphicsExtractor graphics, Identifier image, int left, int top, int width, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, image, left, top, 0.0F, 0.0F, width, height, width, height);
	}

	private int buttonLeft(int index) {
		return width - 6 - (5 - index) * 46;
	}

	private boolean over(int index, double mouseX, double mouseY) {
		return mouseY >= 5 && mouseY < 23 && mouseX >= buttonLeft(index) && mouseX < buttonLeft(index) + 43;
	}

	private void button(GuiGraphicsExtractor graphics, int index, String key, boolean enabled, int mouseX, int mouseY) {
		int start = buttonLeft(index);
		int color = enabled && over(index, mouseX, mouseY) ? 0xFFB6584F : index == 4 ? 0xFF943638 : 0xFF653C41;
		graphics.fill(start, 5, start + 43, 23, color);
		graphics.centeredText(font, Component.translatable(KEY + key), start + 21, 10, enabled ? 0xFFFFE3AF : 0xFF927A78);
	}

	private void history(ArrayDeque<List<String>> from, ArrayDeque<List<String>> to) {
		if (from.isEmpty() || dragging != -1) return;
		to.push(tiles);
		tiles = from.pop();
		full = false;
	}

	private void remember(List<String> previous) {
		if (tiles.equals(previous)) return;
		undo.push(previous);
		if (undo.size() > 64) undo.removeLast();
		redo.clear();
	}

	private void action(int index) {
		switch (index) {
			case 0 -> history(undo, redo);
			case 1 -> history(redo, undo);
			case 2 -> {
				var previous = tiles;
				tiles = Collections.nCopies(paper.length, "");
				remember(previous);
				full = false;
			}
			case 3 -> onClose();
			case 4 -> {
				if (!tiles.equals(run.tiles)) {
					ClientPacketDistributor.sendToServer(new PaperPayload(pos, run.revision(), String.join(".", tiles)));
				}
				onClose();
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int button = event.button();
		double mouseX = event.x();
		double mouseY = event.y();
		if (dragging != -1) return false;
		for (int index = 0; index < 5; index++) {
			if (button == 0 && over(index, mouseX, mouseY)) {
				action(index);
				return true;
			}
		}
		if (button < 0 || button > 2 || mouseY < 30 || mouseY >= height - 26) return false;
		dragging = button;
		lastX = mouseX;
		lastY = mouseY;
		if (button != 2) {
			baseline = tiles;
			strokes = new Ink.Stroke[paper.length];
			for (int index = 0; index < strokes.length; index++) strokes[index] = new Ink.Stroke(button == 1);
			full = false;
			draw(mouseX, mouseY);
		}
		return true;
	}

	private void draw(double mouseX, double mouseY) {
		if (full) return;
		double distance = Math.hypot(mouseX - lastX, mouseY - lastY);
		int steps = Math.max(1, Math.min(1024, (int) Math.ceil(distance * 12 / scale)));
		for (int step = 1; step <= steps; step++) {
			double horizontalPos = (lastX + (mouseX - lastX) * step / steps - left) / scale;
			double verticalPos = (lastY + (mouseY - lastY) * step / steps - top) / scale;
			if (run.state.is(ModBlocks.DIAMOND_PAINTING.get())
					&& Math.abs(horizontalPos - 0.5) + Math.abs(verticalPos - 0.5) > 0.5) horizontalPos = -1;
			for (int index = 0; index < strokes.length; index++) {
				strokes[index].point(horizontalPos - (horizontal ? index : 0), verticalPos - (horizontal ? 0 : index));
			}
		}
		List<String> next = new ArrayList<>(paper.length);
		for (int index = 0; index < strokes.length; index++) {
			String value = strokes[index].appendTo(baseline.get(index));
			if (value == null) {
				full = true;
				tiles = baseline;
				return;
			}
			next.add(value);
		}
		tiles = next;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		int button = event.button();
		double mouseX = event.x();
		double mouseY = event.y();
		if (dragging != button) return false;
		if (button == 2) {
			left += deltaX;
			top += deltaY;
		} else {
			draw(mouseX, mouseY);
		}
		lastX = mouseX;
		lastY = mouseY;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		int button = event.button();
		if (dragging != button) return false;
		if (button != 2) remember(baseline);
		dragging = -1;
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (dragging != -1) return false;
		double next = Math.max(8, Math.min(1536, scale * Math.pow(1.2, scrollY)));
		left = mouseX - (mouseX - left) * next / scale;
		top = mouseY - (mouseY - top) * next / scale;
		scale = next;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int modifiers = event.modifiers();
		int keyCode = event.key();
		if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && (keyCode == GLFW.GLFW_KEY_Z || keyCode == GLFW.GLFW_KEY_Y)) {
			action(keyCode == GLFW.GLFW_KEY_Z ? 0 : 1);
			return true;
		}
		return super.keyPressed(event);
	}
}

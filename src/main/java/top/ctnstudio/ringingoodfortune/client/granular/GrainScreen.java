package top.ctnstudio.ringingoodfortune.client.granular;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

import java.util.function.IntConsumer;

public final class GrainScreen extends Screen {
	private static final String KEY = "options.ring_in_good_fortune.granular.";
	private static final int[] BUDGETS = {0, 4096, 8192, 16384, 32768, 65536, 131072, 262144,
			524288, 786432, 1048576, 1572864, 2097152, 3145728, GrainOptions.MAX_BUDGET};
	private final Screen parent;
	private int detail, budget, range;
	private boolean gpu, adaptive;
	private Button gpuButton, adaptiveButton;
	private Slider budgetSlider, rangeSlider;

	public GrainScreen(Screen parent) {
		super(Component.translatable(KEY + "title"));
		this.parent = parent;
		load(GrainConfig.current());
	}

	public static void addShortcut(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof OptionsScreen options)) return;
		for (var child : event.getListenersList()) {
			if (child instanceof AbstractWidget widget && widget.getX() < 96 && widget.getY() < 25
					&& widget.getY() + widget.getHeight() > 5) return;
		}
		event.addListener(Button.builder(Component.translatable(KEY + "title"), button ->
				Minecraft.getInstance().setScreen(new GrainScreen(options))).bounds(5, 5, 90, 20).build());
	}

	private void load(GrainOptions options) {
		detail = options.detail;
		gpu = options.gpu;
		budget = options.budget;
		range = options.range;
		adaptive = options.adaptive;
	}

	private GrainOptions draft() { return new GrainOptions(detail, gpu, budget, range, adaptive); }

	@Override
	protected void init() {
		int span = Math.min(width - 20, 300);
		int left = (width - span) / 2;
		int top = Math.max(2, (height - 180) / 2);
		addRenderableWidget(new StringWidget(left, top, span, 14, title, font));
		addRenderableWidget(new Slider(left, top + 20, span, "detail", detail - 1, 7, step -> detail = step + 1));
		gpuButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			gpu = !gpu;
			refresh();
		}).bounds(left, top + 44, span, 20).tooltip(tip("gpu")).build());
		int closest = 0;
		for (int index = 1; index < BUDGETS.length; index++) {
			if (Math.abs(BUDGETS[index] - budget) < Math.abs(BUDGETS[closest] - budget)) closest = index;
		}
		budgetSlider = addRenderableWidget(new Slider(left, top + 68, span, "budget", closest,
				BUDGETS.length - 1, step -> budget = BUDGETS[step]));
		rangeSlider = addRenderableWidget(new Slider(left, top + 92, span, "range", range,
				GrainOptions.MAX_RANGE, step -> range = step));
		adaptiveButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
			adaptive = !adaptive;
			refresh();
		}).bounds(left, top + 116, span, 20).tooltip(tip("adaptive")).build());
		int third = (span - 8) / 3;
		addRenderableWidget(Button.builder(Component.translatable(KEY + "reset"), button -> {
			load(GrainOptions.DEFAULT);
			rebuildWidgets();
		}).bounds(left, top + 151, third, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
				.bounds(left + third + 4, top + 151, third, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
			GrainConfig.save(draft());
			onClose();
		}).bounds(left + 2 * third + 8, top + 151, third, 20).build());
		refresh();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void onClose() { Minecraft.getInstance().setScreen(parent); }

	private static Tooltip tip(String name) { return Tooltip.create(Component.translatable(KEY + name + ".tip")); }

	private void refresh() {
		boolean enabled = gpu && detail > 1;
		gpuButton.active = detail > 1;
		gpuButton.setMessage(Component.translatable(KEY + "gpu", gpu && detail > 1 ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF));
		adaptiveButton.setMessage(Component.translatable(KEY + "adaptive", adaptive ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF));
		adaptiveButton.active = budgetSlider.active = rangeSlider.active = enabled;
		budgetSlider.updateMessage();
		rangeSlider.updateMessage();
	}

	private final class Slider extends AbstractSliderButton {
		private final String name;
		private final int steps;
		private final IntConsumer change;

		Slider(int left, int top, int span, String name, int initial, int steps, IntConsumer change) {
			super(left, top, span, 20, Component.empty(), (double) initial / steps);
			this.name = name;
			this.steps = steps;
			this.change = change;
			setTooltip(tip(name));
			updateMessage();
		}

		@Override
		protected void applyValue() {
			change.accept((int) Math.round(value * steps));
			refresh();
		}

		@Override
		protected void updateMessage() {
			Object label = switch (name) {
				case "budget" -> budget == 0 ? Component.translatable(KEY + "auto", draft().limit()) : budget;
				case "range" -> range == 0 ? Component.translatable(KEY + "auto", draft().distance()) : range;
				default -> detail;
			};
			setMessage(Component.translatable(KEY + name, label));
		}
	}
}

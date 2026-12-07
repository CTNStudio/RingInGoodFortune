package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.util.client.creative.CreativeTabBannerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabScreenRenderer {
    private static final int FILTER_TOP = 4;
    private static final int FILTER_HEIGHT = 12;
    private static final int MIN_FILTER_WIDTH = 22;
    private static final int COMPACT_FILTER_LEFT = 174;

    public static void render(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                              GuiGraphics graphics, int mouseX, int mouseY) {
        var state = access.ringInGoodFortune$creativeState();
        var view = state.view();
        if (view == null) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        int left = CreativeTabBannerUtil.left(screen);
        int firstRow = access.ringInGoodFortune$firstRow();
        for (int row = 0; row < CreativeTabBannerUtil.VISIBLE_ROWS; row++) {
            var banner = view.banner(CreativeTabBannerUtil.logicalRow(firstRow, row));
            if (banner != null) {
                drawBanner(graphics, font, banner, left, CreativeTabBannerUtil.top(screen, row));
            }
        }

        Component category = state.categoryTitle();
        if (category != null) {
            drawCategory(screen, access, graphics, font, category, mouseX, mouseY);
        }
    }

    public static @Nullable CreativeTabView.Banner bannerAt(CreativeModeInventoryScreen screen,
                                                          CreativeTabScreenState.Access access,
                                                          double mouseX, double mouseY) {
        var view = access.ringInGoodFortune$creativeState().view();
        int slot = CreativeTabBannerUtil.visibleSlotAt(screen, mouseX, mouseY);
        if (view == null || slot < 0) {
            return null;
        }

        int row = CreativeTabBannerUtil.visibleRow(slot);
        return view.banner(CreativeTabBannerUtil.logicalRow(access.ringInGoodFortune$firstRow(), row));
    }

    public static boolean paddingAt(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                                    double mouseX, double mouseY) {
        int slot = CreativeTabBannerUtil.visibleSlotAt(screen, mouseX, mouseY);
        if (slot < 0 || !access.ringInGoodFortune$creativeState().isPadding(access.ringInGoodFortune$firstRow(), slot)) {
            return false;
        }

        return !screen.getMenu().getSlot(slot).hasItem();
    }

    public static boolean overCategory(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                                       double mouseX, double mouseY) {
        int left = filterLeft(screen, access);
        int top = screen.getGuiTop() + FILTER_TOP;
        return access.ringInGoodFortune$creativeState().categoryTitle() != null
                && mouseX >= left && mouseX < left + filterWidth(screen, access)
                && mouseY >= top && mouseY < top + FILTER_HEIGHT;
    }

    private static void drawBanner(GuiGraphics graphics, Font font, CreativeTabView.Banner banner, int left, int top) {
        int right = left + CreativeTabBannerUtil.WIDTH;
        int bottom = top + CreativeTabBannerUtil.ROW_HEIGHT;
        graphics.fill(left, top, right, bottom, 0xFF342630);
        if (banner.sprite() != null) {
            graphics.blitSprite(banner.sprite(), left, top, CreativeTabBannerUtil.WIDTH, CreativeTabBannerUtil.ROW_HEIGHT);
            graphics.fill(left, top, right, bottom, 0xA0251820);
        }
        graphics.fill(left, bottom - 2, right, bottom, 0xFFB78246);
        graphics.drawString(font, banner.collapsed() ? "+" : "−", left + 5, top + 4, 0xFFFFD998, false);
        drawClipped(graphics, font, banner.title(), left + 17, top + 4, right - 4);
    }

    private static void drawCategory(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                                     GuiGraphics graphics, Font font, Component title, int mouseX, int mouseY) {
        int left = filterLeft(screen, access);
        int top = screen.getGuiTop() + FILTER_TOP;
        int right = left + filterWidth(screen, access);
        boolean hovered = overCategory(screen, access, mouseX, mouseY);
        graphics.fill(left, top, right, top + FILTER_HEIGHT, hovered ? 0xFF684654 : 0xFF49313C);
        graphics.drawString(font, ">", right - 8, top + 2, 0xFFFFD998, false);
        drawClipped(graphics, font, title, left + 3, top + 2, right - 10);
        if (hovered) {
            graphics.renderTooltip(font, title, mouseX, mouseY);
        }
    }

    private static void drawClipped(GuiGraphics graphics, Font font, Component title, int left, int top, int right) {
        graphics.enableScissor(left, top, right, top + font.lineHeight);
        graphics.drawString(font, title, left, top, 0xFFFFF4E1, true);
        graphics.disableScissor();
    }

    private static int filterLeft(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access) {
        int left = CreativeTabBannerUtil.left(screen);
        return access.ringInGoodFortune$searchLeft() - left - 3 >= MIN_FILTER_WIDTH
                ? left : screen.getGuiLeft() + COMPACT_FILTER_LEFT;
    }

    private static int filterWidth(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access) {
        int left = filterLeft(screen, access);
        return left == screen.getGuiLeft() + COMPACT_FILTER_LEFT ? 18 : access.ringInGoodFortune$searchLeft() - left - 3;
    }
}

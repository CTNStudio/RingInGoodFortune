package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;

public final class CreativeTabScreenRenderer {
    private static final int SIDEBAR_WIDTH = 24;
    private static final int SIDEBAR_HEIGHT = 17;
    private static final int PREVIOUS_ITEMS = 8;
    private static final int NEXT_ITEMS = 9;

    public static void render(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                              GuiGraphics graphics, int mouseX, int mouseY) {
        var state = access.ringInGoodFortune$creativeState();
        if (!state.isActive()) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        drawSidebar(screen, access, graphics, font, mouseX, mouseY);
    }

    public static int controlAt(CreativeModeInventoryScreen screen, CreativeTabScreenState state,
                                double mouseX, double mouseY) {
        if (!state.isActive()) {
            return -1;
        }
        int sidebarLeft = sidebarLeft(screen);
        int sidebarTop = screen.getGuiTop() + 18;
        for (int index = 0; index < PREVIOUS_ITEMS; index++) {
            if (state.sidebarButtonVisible(index)
                    && overButton(sidebarLeft, sidebarTop + index * (SIDEBAR_HEIGHT + 1), mouseX, mouseY)) {
                return index;
            }
        }
        int pageLeft = screen.getGuiLeft() + 185;
        int pageTop = screen.getGuiTop() + 110;
        if (state.itemPage() > 0 && overButton(pageLeft, pageTop, mouseX, mouseY)) {
            return PREVIOUS_ITEMS;
        }
        if (state.itemPage() + 1 < state.itemPageCount()
                && overButton(pageLeft + SIDEBAR_WIDTH + 2, pageTop, mouseX, mouseY)) {
            return NEXT_ITEMS;
        }
        return -1;
    }

    public static void activateControl(CreativeTabScreenState state, int control) {
        if (control == PREVIOUS_ITEMS || control == NEXT_ITEMS) {
            state.changeItemPage(control == PREVIOUS_ITEMS ? -1 : 1);
        } else if (control == 6 || control == 7) {
            state.changeFilterPage(control == 6 ? -1 : 1);
        } else {
            state.selectFilter(control == 0 ? -1 : state.filterPage() * CreativeTabScreenState.FILTERS_PER_PAGE + control - 1);
        }
    }

    private static int sidebarLeft(CreativeModeInventoryScreen screen) {
        return Math.max(0, screen.getGuiLeft() - SIDEBAR_WIDTH - 3);
    }

    private static boolean overButton(int left, int top, double mouseX, double mouseY) {
        return mouseX >= left && mouseX < left + SIDEBAR_WIDTH
                && mouseY >= top && mouseY < top + SIDEBAR_HEIGHT;
    }

    private static void drawSidebar(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
                                    GuiGraphics graphics, Font font, int mouseX, int mouseY) {
        var state = access.ringInGoodFortune$creativeState();
        int left = sidebarLeft(screen);
        int top = screen.getGuiTop() + 18;
        int hovered = controlAt(screen, state, mouseX, mouseY);
        drawButton(graphics, font, left, top, Component.literal("*"), hovered == 0,
                state.selectedFilter() == -1, Component.translatable(CreativeTabLayout.ALL_TITLE_KEY), mouseX, mouseY);
        int start = state.filterPage() * CreativeTabScreenState.FILTERS_PER_PAGE;
        var filters = state.visibleFilters();
        for (int index = 0; index < filters.size(); index++) {
            var filter = filters.get(index);
            drawButton(graphics, font, left, top + (index + 1) * (SIDEBAR_HEIGHT + 1),
                    filter.label(), hovered == index + 1, state.selectedFilter() == start + index,
                    filter.title(), mouseX, mouseY);
        }
        if (state.sidebarButtonVisible(6)) {
            drawButton(graphics, font, left, top + 6 * (SIDEBAR_HEIGHT + 1), Component.literal("▲"), hovered == 6,
                    false, Component.translatable("creative.ring_in_good_fortune.filter.previous_page"), mouseX, mouseY);
        }
        if (state.sidebarButtonVisible(7)) {
            drawButton(graphics, font, left, top + 7 * (SIDEBAR_HEIGHT + 1), Component.literal("▼"), hovered == 7,
                    false, Component.translatable("creative.ring_in_good_fortune.filter.next_page"), mouseX, mouseY);
        }
        int pageLeft = screen.getGuiLeft() + 185;
        int pageTop = screen.getGuiTop() + 110;
        if (state.itemPageCount() > 1) {
            if (state.itemPage() > 0) {
                drawButton(graphics, font, pageLeft, pageTop, Component.literal("‹"), hovered == PREVIOUS_ITEMS, false,
                        Component.translatable("creative.ring_in_good_fortune.filter.previous_items"), mouseX, mouseY);
            }
            if (state.itemPage() + 1 < state.itemPageCount()) {
                drawButton(graphics, font, pageLeft + SIDEBAR_WIDTH + 2, pageTop, Component.literal("›"),
                        hovered == NEXT_ITEMS, false,
                        Component.translatable("creative.ring_in_good_fortune.filter.next_items"), mouseX, mouseY);
            }
            graphics.drawString(font, (state.itemPage() + 1) + "/" + state.itemPageCount(), pageLeft + 8,
                    pageTop + SIDEBAR_HEIGHT + 2, 0xFFFFFFFF, false);
        }
    }

    private static void drawButton(GuiGraphics graphics, Font font, int left, int top, Component label,
                                   boolean hovered, boolean selected, Component tooltip, int mouseX, int mouseY) {
        graphics.fill(left, top, left + SIDEBAR_WIDTH, top + SIDEBAR_HEIGHT,
                selected ? 0xFF83505B : hovered ? 0xFF684654 : 0xFF49313C);
        graphics.fill(left, top + SIDEBAR_HEIGHT - 2, left + SIDEBAR_WIDTH, top + SIDEBAR_HEIGHT,
                selected ? 0xFFFFD998 : 0xFFB78246);
        int textWidth = font.width(label);
        graphics.drawString(font, label, left + (SIDEBAR_WIDTH - textWidth) / 2, top + 4, 0xFFFFF4E1, true);
        if (hovered) {
            graphics.renderTooltip(font, tooltip, mouseX, mouseY);
        }
    }

}

package dev.ironium.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Responsive Ironium settings screen.
 * The layout adapts to Minecraft's logical GUI size, including GUI Scale 4 / Auto.
 */
public final class IroniumScreen extends Screen {
    private static final int BG = 0xFF090E14;
    private static final int SIDEBAR = 0xFF0E1721;
    private static final int PANEL = 0xFF121E2A;
    private static final int PANEL_HOVER = 0xFF1A2A38;
    private static final int EDGE = 0xFF263746;
    private static final int TEXT = 0xFFEAF2F7;
    private static final int MUTED = 0xFF91A4B3;
    private static final int ACCENT = 0xFF54D6C5;
    private static final int ACCENT_DARK = 0xFF1B807B;
    private static final int LINE_HEIGHT = 9;

    private final Screen parent;
    private int selectedPage = 0;

    private static final String[] PAGES = {
            "ironium.gui.tab.overview",
            "ironium.gui.tab.performance",
            "ironium.gui.tab.visuals",
            "ironium.gui.tab.animations",
            "ironium.gui.tab.advanced"
    };

    private record CardData(
            String eyebrowKey,
            String titleKey,
            String descriptionKey,
            String stateKey,
            int stateColor
    ) {}

    public IroniumScreen(Screen parent) {
        super(Component.literal("Ironium"));
        this.parent = parent;
    }

    private boolean compactLayout() {
        return this.width < 620;
    }

    private int sidebarWidth() {
        // At GUI Scale 4, a 1080p display is commonly around 480 logical GUI pixels wide.
        return this.width < 560 ? 132 : 190;
    }

    private int contentX() {
        return sidebarWidth() + (compactLayout() ? 16 : 24);
    }

    private int contentWidth() {
        return Math.max(80, this.width - contentX() - 14);
    }

    private int navY(int index) {
        return (compactLayout() ? 75 : 91) + index * (compactLayout() ? 31 : 39);
    }

    private void applyLowVramPreset() {
        Minecraft mc = Minecraft.getInstance();
        int current = mc.options.mipmapLevels().get();
        if (current == 0) {
            return;
        }
        mc.options.mipmapLevels().set(0);
        mc.options.save();
        mc.updateMaxMipLevel(0);
        mc.delayTextureReload();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, this.width, this.height, BG);
        drawBackdrop(graphics);
        drawSidebar(graphics, mouseX, mouseY);
        drawHeader(graphics);
        drawPage(graphics);
        drawFooter(graphics);
    }

    private void drawBackdrop(GuiGraphicsExtractor g) {
        g.fill(0, 0, 3, this.height, ACCENT_DARK);
        g.fill(3, 0, this.width, 1, EDGE);
        g.fill(3, this.height - 1, this.width, this.height, EDGE);
    }

    private void drawSidebar(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int side = sidebarWidth();
        g.fill(3, 1, side, this.height - 1, SIDEBAR);
        g.fill(side - 1, 1, side, this.height - 1, EDGE);

        int logoX = compactLayout() ? 14 : 20;
        g.fill(logoX, 17, logoX + 26, 43, ACCENT_DARK);
        g.outline(logoX, 17, 26, 26, ACCENT);
        drawText(g, "I", logoX + 9, 21, TEXT, true);

        int brandX = compactLayout() ? 49 : 56;
        drawText(g, "IRONIUM", brandX, 19, TEXT, true);
        if (!compactLayout()) {
            drawTextFit(g, tr("ironium.gui.brand.subtitle"), brandX, 33,
                    side - brandX - 12, MUTED, false);
        }
        g.fill(logoX, 55, side - 16, 56, EDGE);

        drawTextFit(g, tr("ironium.gui.sidebar.workspace"), 16, 65,
                side - 30, MUTED, true);

        int navX = 10;
        int navRight = side - 10;
        int navWidth = navRight - navX;
        for (int i = 0; i < PAGES.length; i++) {
            int y = navY(i);
            boolean selected = selectedPage == i;
            boolean hovered = mouseX >= navX && mouseX <= navRight
                    && mouseY >= y && mouseY <= y + 27;

            if (selected) {
                g.fill(navX, y, navRight, y + 27, 0xFF1B343B);
                g.fill(navX, y + 4, navX + 3, y + 23, ACCENT);
            } else if (hovered) {
                g.fill(navX, y, navRight, y + 27, PANEL_HOVER);
            }

            drawText(g, pageGlyph(i), navX + 9, y + 7, selected ? ACCENT : MUTED, true);
            drawTextFit(g, tr(PAGES[i]), navX + 30, y + 8,
                    navWidth - 37, selected ? TEXT : MUTED, selected);
        }

        if (!compactLayout()) {
            int bottomY = this.height - 48;
            g.fill(20, bottomY - 12, side - 18, bottomY - 11, EDGE);
            drawTextFit(g, "BUILD 0.1.0-ALPHA", 22, bottomY,
                    side - 38, MUTED, false);
            drawTextFit(g, "FORGE 26.3 / OPENGL", 22, bottomY + 13,
                    side - 38, ACCENT, true);
        }
    }

    private void drawHeader(GuiGraphicsExtractor g) {
        int x = contentX();
        int right = this.width - 14;
        int maxWidth = Math.max(70, right - x);

        String breadcrumb = tr("ironium.gui.header.client_settings") + " / "
                + tr(PAGES[selectedPage]).toUpperCase(Locale.ROOT);
        drawTextFit(g, breadcrumb, x, 14, maxWidth, MUTED, true);
        drawTextFit(g, pageTitle(), x, 31, maxWidth, TEXT, true);
        drawTextFit(g, pageSubtitle(), x, 48, maxWidth, MUTED, false);

        // The preview badge is intentionally hidden at compact sizes so it cannot
        // overlap the breadcrumb or translated page title.
        if (!compactLayout()) {
            int badgeX = this.width - 132;
            g.fill(badgeX, 14, this.width - 22, 36, 0xFF172B31);
            g.outline(badgeX, 14, 110, 22, ACCENT_DARK);
            drawTextFit(g, "●  " + tr("ironium.gui.badge.preview"), badgeX + 8, 21,
                    94, ACCENT, true);
        }
    }

    private List<CardData> pageCards() {
        String planned = "ironium.gui.status.planned";
        if (selectedPage == 0) {
            return List.of(
                    new CardData("ironium.gui.card.renderer.label", "ironium.gui.card.renderer.title", "ironium.gui.card.renderer.description", "ironium.gui.status.selected", ACCENT),
                    new CardData("ironium.gui.card.stage.label", "ironium.gui.card.stage.title", "ironium.gui.card.stage.description", "ironium.gui.status.in_progress", ACCENT),
                    new CardData("ironium.gui.card.core.label", "ironium.gui.card.core.title", "ironium.gui.card.core.description", planned, MUTED),
                    new CardData("ironium.gui.card.hardware.label", "ironium.gui.card.hardware.title", "ironium.gui.card.hardware.description", planned, MUTED)
            );
        }
        if (selectedPage == 1) {
            return List.of(
                    new CardData("ironium.gui.card.chunk.label", "ironium.gui.card.chunk.title", "ironium.gui.card.chunk.description", planned, MUTED),
                    new CardData("ironium.gui.card.draw.label", "ironium.gui.card.draw.title", "ironium.gui.card.draw.description", planned, MUTED),
                    new CardData("ironium.gui.card.visibility.label", "ironium.gui.card.visibility.title", "ironium.gui.card.visibility.description", planned, MUTED),
                    new CardData("ironium.gui.card.frametime.label", "ironium.gui.card.frametime.title", "ironium.gui.card.frametime.description", planned, MUTED)
            );
        }
        if (selectedPage == 2) {
            return List.of(
                    new CardData("ironium.gui.card.quality.label", "ironium.gui.card.quality.title", "ironium.gui.card.quality.description", planned, MUTED),
                    new CardData("ironium.gui.card.detail.label", "ironium.gui.card.detail.title", "ironium.gui.card.detail.description", planned, MUTED)
            );
        }
        if (selectedPage == 3) {
            return List.of(
                    new CardData("ironium.gui.card.particles.label", "ironium.gui.card.particles.title", "ironium.gui.card.particles.description", planned, MUTED),
                    new CardData("ironium.gui.card.animations.label", "ironium.gui.card.animations.title", "ironium.gui.card.animations.description", planned, MUTED)
            );
        }
        return List.of(
                new CardData("ironium.gui.card.opengl.label", "ironium.gui.card.opengl.title", "ironium.gui.card.opengl.description", planned, MUTED),
                new CardData("ironium.gui.card.diagnostics.label", "ironium.gui.card.diagnostics.title", "ironium.gui.card.diagnostics.description", planned, MUTED)
        );
    }

    private void drawPage(GuiGraphicsExtractor g) {
        int x = contentX();
        int y = compactLayout() ? 77 : 82;
        int availableW = contentWidth();
        int columnGap = compactLayout() ? 9 : 14;
        int columns = availableW >= 285 ? 2 : 1;
        int cardW = (availableW - columnGap * (columns - 1)) / columns;

        List<CardData> cards = pageCards();
        int rows = (cards.size() + columns - 1) / columns;
        int rowGap = compactLayout() ? 8 : 14;
        int bottomReserve = compactLayout() ? 39 : 48;
        int availableH = Math.max(60, this.height - y - bottomReserve);
        int cardH = Math.max(58, Math.min(112,
                (availableH - rowGap * (rows - 1)) / Math.max(1, rows)));

        for (int i = 0; i < cards.size(); i++) {
            int col = i % columns;
            int row = i / columns;
            int cardX = x + col * (cardW + columnGap);
            int cardY = y + row * (cardH + rowGap);
            CardData card = cards.get(i);
            drawCard(g, cardX, cardY, cardW, cardH,
                    card.eyebrowKey(), card.titleKey(), card.descriptionKey(),
                    card.stateKey(), card.stateColor());
        }
    }

    private void drawCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                          String eyebrowKey, String titleKey, String descriptionKey,
                          String stateKey, int stateColor) {
        String eyebrow = tr(eyebrowKey);
        String title = tr(titleKey);
        String description = tr(descriptionKey);
        String state = tr(stateKey);

        g.fill(x, y, x + w, y + h, PANEL);
        g.outline(x, y, w, h, EDGE);
        g.fill(x + 9, y + 9, x + 12, y + h - 9, ACCENT_DARK);

        int textX = x + 19;
        int textW = Math.max(32, w - 29);
        drawTextFit(g, eyebrow, textX, y + 7, textW, MUTED, true);

        int titleY = y + 19;
        int maxTitleLines = h >= 68 ? 2 : 1;
        int titleLines = drawWrappedText(g, title, textX, titleY, textW,
                TEXT, maxTitleLines);

        int tagY = y + h - 17;
        int descriptionY = titleY + titleLines * LINE_HEIGHT + 1;
        int descriptionLines = Math.max(1,
                Math.min(2, (tagY - descriptionY - 2) / LINE_HEIGHT));
        drawWrappedText(g, description, textX, descriptionY, textW,
                MUTED, descriptionLines);

        int tagMaxW = Math.max(36, w - 29);
        String fittedState = fitText(state, tagMaxW - 16);
        int tagW = Math.min(tagMaxW, Math.max(52, this.font.width(fittedState) + 16));
        int tagX = textX;
        g.fill(tagX, tagY, tagX + tagW, tagY + 14, 0xFF1C2D38);
        drawTextFit(g, fittedState, tagX + 8, tagY + 3,
                tagW - 12, stateColor, true);
    }

    private void drawFooter(GuiGraphicsExtractor g) {
        if (!compactLayout()) {
            drawTextFit(g, tr("ironium.gui.footer.work_in_progress"), contentX(),
                    this.height - 19, Math.max(80, this.width - contentX() - 68), MUTED, false);
        }
        int closeX = this.width - 37;
        int closeY = this.height - 27;
        g.fill(closeX, closeY, closeX + 22, closeY + 20, PANEL);
        g.outline(closeX, closeY, 22, 20, EDGE);
        drawText(g, "×", closeX + 7, closeY + 3, TEXT, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 1) { // SDL3 left mouse button in Minecraft 26.3
            int side = sidebarWidth();
            if (mouseX >= 10 && mouseX <= side - 10) {
                for (int i = 0; i < PAGES.length; i++) {
                    int y = navY(i);
                    if (mouseY >= y && mouseY <= y + 27) {
                        selectedPage = i;
                        return true;
                    }
                }
            }
            if (mouseX >= this.width - 37 && mouseY >= this.height - 27) {
                onClose();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(parent);
        }
    }

    private void drawText(GuiGraphicsExtractor g, String text, int x, int y,
                          int color, boolean bold) {
        g.text(this.font, text, x, y, color, false);
    }

    private void drawTextFit(GuiGraphicsExtractor g, String text, int x, int y,
                             int maxWidth, int color, boolean bold) {
        if (maxWidth <= 0) {
            return;
        }
        g.text(this.font, fitText(text, maxWidth), x, y, color, false);
    }

    private String fitText(String text, int maxWidth) {
        if (text == null || text.isEmpty() || this.font.width(text) <= maxWidth) {
            return text == null ? "" : text;
        }
        String ellipsis = "…";
        if (this.font.width(ellipsis) > maxWidth) {
            return "";
        }
        int end = text.length();
        while (end > 0 && this.font.width(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end).stripTrailing() + ellipsis;
    }

    /** Draws up to maxLines and shortens the final line rather than drawing over adjacent UI. */
    private int drawWrappedText(GuiGraphicsExtractor g, String text, int x, int y,
                                int maxWidth, int color, int maxLines) {
        if (text == null || text.isBlank() || maxWidth <= 0 || maxLines <= 0) {
            return 0;
        }

        String[] words = text.trim().split("\\s+");
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            String candidate = line.isEmpty() ? word : line + " " + word;

            if (this.font.width(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }

            if (lines.size() == maxLines - 1) {
                StringBuilder remainder = new StringBuilder(line);
                for (int j = i; j < words.length; j++) {
                    if (!remainder.isEmpty()) remainder.append(' ');
                    remainder.append(words[j]);
                }
                lines.add(fitText(remainder.toString(), maxWidth));
                line.setLength(0);
                break;
            }

            if (!line.isEmpty()) {
                lines.add(line.toString());
            }
            line.setLength(0);
            line.append(fitText(word, maxWidth));
        }

        if (!line.isEmpty() && lines.size() < maxLines) {
            lines.add(line.toString());
        }

        for (int i = 0; i < lines.size(); i++) {
            g.text(this.font, lines.get(i), x, y + i * LINE_HEIGHT, color, false);
        }
        return lines.size();
    }

    private String pageTitle() {
        String key = switch (selectedPage) {
            case 1 -> "ironium.gui.page.performance.title";
            case 2 -> "ironium.gui.page.visuals.title";
            case 3 -> "ironium.gui.page.animations.title";
            case 4 -> "ironium.gui.page.advanced.title";
            default -> "ironium.gui.page.overview.title";
        };
        return tr(key);
    }

    private String pageSubtitle() {
        String key = switch (selectedPage) {
            case 1 -> "ironium.gui.page.performance.subtitle";
            case 2 -> "ironium.gui.page.visuals.subtitle";
            case 3 -> "ironium.gui.page.animations.subtitle";
            case 4 -> "ironium.gui.page.advanced.subtitle";
            default -> "ironium.gui.page.overview.subtitle";
        };
        return tr(key);
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private static String pageGlyph(int page) {
        return switch (page) {
            case 1 -> "↗";
            case 2 -> "◈";
            case 3 -> "✧";
            case 4 -> "⚙";
            default -> "⌂";
        };
    }
}

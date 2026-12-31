package dev.uncandango.alltheleaks.screen;

import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.utils.Messages;
//? if <=1.20.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.Set;

/** The options of config/alltheleaks.json that are on or off */
public class SettingsScreen extends Screen {
    private static final int WIDTH = 310, HALF = 150, ROW = 18, TOP = 32, BOTTOM = 28;

    /** Options with another value than the one the game started with */
    private static final Set<String> CHANGED = new HashSet<>();

    private final Screen parent;
    private int page;

    public SettingsScreen(Screen parent) {
        super(Messages.of("settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2, y = TOP;
        var heading = new StringWidget(title, font);
        heading.setPosition((width - font.width(title)) / 2, 8);
        addRenderableWidget(heading);
        var notice = new StringWidget(notice(), font);
        notice.setY(19);
        showNotice(notice);
        addRenderableWidget(notice);
        var options = ATLProperties.switches();
        // As many as fit, small windows have more pages
        int rows = Math.max(1, (height - TOP - BOTTOM) / ROW), pages = (options.size() + rows - 1) / rows;
        page %= pages;
        for (var option : options.subList(page * rows, Math.min(options.size(), (page + 1) * rows))) {
            var restart = ATLProperties.needsRestart(option);
            addRenderableWidget(Checkboxes.create(left, y, Messages.of("settings." + option).append(restart ? " *" : ""),
                    Messages.of(restart ? "settings.restart" : "settings.now"), ATLProperties.isOn(option),
                    value -> {
                        ATLProperties.set(option, value);
                        // Changed back when it was in there already
                        if (restart && !CHANGED.remove(option))
                            CHANGED.add(option);
                        showNotice(notice);
                    }, font));
            y += ROW;
        }
        if (pages > 1) {
            addRenderableWidget(Button.builder(Messages.of("settings.page", page + 1, pages), button -> {
                page++;
                rebuildWidgets();
            }).bounds(left, height - 24, HALF, 20).build());
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(pages > 1 ? left + WIDTH - HALF : (width - HALF) / 2, height - 24, HALF, 20).build());
    }

    /** In the center, newer versions of the game no longer do that in a wider widget */
    private void showNotice(StringWidget widget) {
        var text = notice();
        widget.setMessage(text);
        widget.setWidth(font.width(text));
        widget.setX((width - font.width(text)) / 2);
    }

    private static Component notice() {
        return CHANGED.isEmpty() ? Messages.of("settings.marked").withStyle(ChatFormatting.GRAY)
                : Messages.of("settings.restart_now").withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    //? if <=1.20.1 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    *///?}
}

package dev.uncandango.alltheleaks.screen;

import dev.uncandango.alltheleaks.commands.ATLCommands;
import dev.uncandango.alltheleaks.heap.FindLeaks;
import dev.uncandango.alltheleaks.utils.Messages;
//? if <=1.20.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Looks for leaks without the commands, so also from the main menu */
public class LeakScreen extends Screen {
    private static final int WIDTH = 300, HALF = 148, MAX_LINES = 8;

    // Kept until the game closes. The search ends long after the screen was closed
    private static final List<Component> MESSAGES = new ArrayList<>();
    private static boolean force, dominators, deleteDump;
    private static int changes;

    @Nullable
    private final Screen parent;
    private int shownChanges;

    public LeakScreen(@Nullable Screen parent) {
        super(Messages.of("screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        shownChanges = changes;
        int left = (width - WIDTH) / 2, right = left + WIDTH - HALF, y = 8;
        var heading = new StringWidget(title, font);
        // Newer versions of the game no longer center the text in a wider widget
        heading.setPosition((width - font.width(title)) / 2, y);
        addRenderableWidget(heading);
        y += 16;
        addRenderableWidget(Checkboxes.create(left, y, Messages.of("screen.force"), Messages.of("screen.force.tooltip"),
                force, value -> force = value, font));
        y += 22;
        addRenderableWidget(Checkboxes.create(left, y, Messages.of("screen.dominators"),
                Messages.of("screen.dominators.tooltip"), dominators, value -> dominators = value, font));
        y += 22;
        addRenderableWidget(Checkboxes.create(left, y, Messages.of("screen.delete_dump"),
                Messages.of("screen.delete_dump.tooltip"), deleteDump, value -> deleteDump = value, font));
        y += 24;

        boolean idle = !FindLeaks.isRunning();
        button(left, y, "screen.check", idle, this::check);
        var find = button(right, y, "screen.find", idle, this::find);
        var space = FindLeaks.space();
        if (space != null)
            find.setTooltip(Tooltip.create(space));
        y += 22;
        button(left, y, "screen.folder", true, () -> Links.open(FindLeaks.reportsFolder()));
        button(right, y, "screen.prune", idle, () -> {
            MESSAGES.clear();
            FindLeaks.pruneOnClient(LeakScreen::receive);
            changes++;
        });
        y += 22;
        var report = FindLeaks.lastReport();
        var link = FindLeaks.lastLink();
        button(left, y, "screen.report", report != null, () -> Links.open(report));
        button(right, y, "screen.link", link != null, () -> {
            minecraft.keyboardHandler.setClipboard(link);
            Toasts.show(Messages.of("toast.copied"));
        });
        y += 22;
        button(left, y, "screen.settings", true, () -> minecraft.setScreen(new SettingsScreen(this)));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(right, y, HALF, 20).build());
        y += 24;

        if (!MESSAGES.isEmpty()) {
            // The latest ones that fit
            int rows = Math.max(1, (height - y) / 9), first = MESSAGES.size() - 1;
            int used = font.split(MESSAGES.get(first), WIDTH).size();
            while (first > 0 && (used += font.split(MESSAGES.get(first - 1), WIDTH).size()) <= rows)
                first--;
            var text = Component.empty();
            for (int i = first; i < MESSAGES.size(); i++)
                text.append(i == first ? "" : "\n").append(MESSAGES.get(i));
            addRenderableWidget(new MultiLineTextWidget(left, y, text, font).setMaxWidth(WIDTH).setMaxRows(rows));
        }
    }

    private Button button(int x, int y, String text, boolean active, Runnable action) {
        var button = Button.builder(Messages.of(text), pressed -> action.run()).bounds(x, y, HALF, 20).build();
        button.active = active;
        return addRenderableWidget(button);
    }

    private void check() {
        MESSAGES.clear();
        ATLCommands.refreshAndCheck(LeakScreen::receive);
        changes++;
    }

    private void find() {
        var risk = ATLCommands.riskOnClient();
        if (risk == null) {
            startSearch();
            return;
        }
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            minecraft.setScreen(this);
            if (confirmed)
                startSearch();
        }, Messages.of("screen.find"), risk));
    }

    private void startSearch() {
        check();
        FindLeaks.runOnClient(LeakScreen::receive, !deleteDump, force, dominators);
        changes++;
    }

    /** On the main thread */
    private static void receive(Component message) {
        if (MESSAGES.size() == MAX_LINES)
            MESSAGES.remove(0);
        MESSAGES.add(message);
        changes++;
        Toasts.showFor(message);
    }

    @Override
    public void tick() {
        // The search changes them from outside, and its buttons work again when it ends
        if (shownChanges != changes)
            rebuildWidgets();
    }

    /** The search has ended */
    static void refresh() {
        changes++;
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

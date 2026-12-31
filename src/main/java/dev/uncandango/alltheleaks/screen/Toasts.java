package dev.uncandango.alltheleaks.screen;

import dev.uncandango.alltheleaks.heap.FindLeaks;
import dev.uncandango.alltheleaks.utils.Messages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.Nullable;

/** Short versions of the messages of a search that was started from the screen, which can be closed meanwhile */
public final class Toasts {
    private static final String PREFIX = "alltheleaks.message.";
    // Toasts hide after five seconds
    private static final int REPEAT = 60;

    //? if >1.20.1 {
    private static final SystemToast.SystemToastId ID = new SystemToast.SystemToastId();
    //?}
    // Stays until the search ends
    @Nullable
    private static Component progress;
    private static int ticks;

    private Toasts() {
    }

    static void showFor(Component message) {
        if (!(message.getContents() instanceof TranslatableContents contents) || !contents.getKey().startsWith(PREFIX))
            return;
        var key = "toast." + contents.getKey().substring(PREFIX.length());
        if (!Messages.exists(key))
            return;
        progress = Messages.of(key);
        ticks = 0;
        show(progress);
    }

    static void show(Component text) {
        var minecraft = Minecraft.getInstance();
        //? if <=1.20.1 {
        /*SystemToast.addOrUpdate(minecraft.getToasts(), SystemToast.SystemToastIds.PERIODIC_NOTIFICATION,
                Messages.of("screen.title"), text);
        *///?} else if <=1.21.1 {
        /*SystemToast.addOrUpdate(minecraft.getToasts(), ID, Messages.of("screen.title"), text);
        *///?} else {
        SystemToast.addOrUpdate(minecraft.getToastManager(), ID, Messages.of("screen.title"), text);
        //?}
    }

    /** Every client tick */
    public static void tick() {
        if (progress == null)
            return;
        if (!FindLeaks.isRunning()) {
            progress = null;
            LeakScreen.refresh();
        } else if (++ticks % REPEAT == 0) {
            show(progress);
        }
    }
}

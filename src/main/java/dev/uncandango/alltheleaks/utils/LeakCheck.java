package dev.uncandango.alltheleaks.utils;

import dev.uncandango.alltheleaks.AllTheLeaks;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * For what a mod only keeps for a while and releases by itself, like statistics of the last minutes. It is no leak, but
 * a check for leaks would find it. What stays until the game closes is not for this, that has to be fixed.
 */
public class LeakCheck {
    private static final List<Runnable> BEFORE = new CopyOnWriteArrayList<>();

    /**
     * Runs when a command checks for leaks, on the thread of the client or the server. Call it in the constructor of the
     * issue, after its static block proved what is used, and set {@code onLeakCheck} there too.
     */
    public static void before(Runnable clear) {
        BEFORE.add(clear);
    }

    public static void clearTemporaryData() {
        for (var clear : BEFORE) {
            try {
                clear.run();
            } catch (RuntimeException | LinkageError e) {
                AllTheLeaks.LOGGER.error("Could not clear temporary data before checking for leaks", e);
            }
        }
    }
}

package dev.uncandango.alltheleaks.leaks.client.mods.reactive;

import dev.hyperlynx.reactive.integration.jei.ReactiveJEIPlugin;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "reactive", versionRange = "[1.21.1-10.2.0,)", extraModDep = "jei", extraModDepVersions = "*", description = "Clears `ReactiveJEIPlugin#HELPERS` on logout. It keeps the helpers of the first world, with all recipe categories and what they cached")
public class UntrackedIssue001 {
    public static final VarHandle HELPERS;

    static {
        HELPERS = ReflectionHelper.getFieldFromClass(ReactiveJEIPlugin.class, "HELPERS", IJeiHelpers.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearHelpers);
    }

    // It is only set when it is null, so JEI sets the new ones when the next world is joined
    private void clearHelpers(ClientPlayerNetworkEvent.LoggingOut event) {
        HELPERS.set((IJeiHelpers) null);
    }
}

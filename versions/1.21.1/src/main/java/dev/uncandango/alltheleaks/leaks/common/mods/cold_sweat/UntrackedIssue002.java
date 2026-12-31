package dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat;

import com.google.common.collect.MapMaker;
import com.momosoftworks.coldsweat.api.event.vanilla.BlockStateChangedEvent;
import com.momosoftworks.coldsweat.common.blockentity.HearthBlockEntity;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.util.Collections;
import java.util.Set;

@Issue(modId = "cold_sweat", versionRange = "[2.4.5,)", mixins = { "main.HearthBlockEntityMixin",
        "main.BlockTempModifierMixin" }, description = "Uses one listener for all `HearthBlockEntity` instead of one for each that is never unregistered, and clears `BlockTempModifier#chunks` after it is used")
public class UntrackedIssue002 {
    // Compares by identity. The client and the server use it at once
    private static final Set<HearthBlockEntity> HEARTHS = Collections
            .newSetFromMap(new MapMaker().weakKeys().makeMap());

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(HearthBlockEntity.class, "onBlockUpdate",
                MethodType.methodType(void.class, BlockStateChangedEvent.class), false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updateHearths);
    }

    /** Called by the mixin instead of adding a listener. The mod tries to unregister it, but with the wrong object */
    public static void addHearth(HearthBlockEntity hearth) {
        HEARTHS.add(hearth);
    }

    private void updateHearths(BlockStateChangedEvent event) {
        for (var hearth : HEARTHS)
            hearth.onBlockUpdate(event);
    }
}

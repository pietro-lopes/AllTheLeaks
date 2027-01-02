package dev.uncandango.alltheleaks.leaks.client.mods.forestry;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import forestry.core.engine.genetics.BreedingTracker;
import forestry.core.engine.genetics.root.BreedingTrackerManager;
import forestry.core.engine.genetics.root.ClientBreedingHandler;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "forestry", versionRange = "[3.0.0-alpha6,)", description = "Clears `BreedingTracker#level` of the trackers in `ClientBreedingHandler#trackerByUID` on client level update, the mod sets it again each time it gets a tracker")
public class UntrackedIssue001 {
    private static final VarHandle BREEDING_HANDLER;
    private static final VarHandle TRACKER_BY_UID;

    static {
        BREEDING_HANDLER = ReflectionHelper.getFieldFromClass(BreedingTrackerManager.class, "BREEDING_HANDLER",
                ReflectionHelper.getPrivateClass(BreedingTrackerManager.class,
                        "forestry.core.engine.genetics.root.BreedingTrackerManager$SidedHandler"),
                true);
        TRACKER_BY_UID = ReflectionHelper.getFieldFromClass(ClientBreedingHandler.class, "trackerByUID", Map.class,
                false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(BreedingTracker.class, "setLevel",
                MethodType.methodType(void.class, Level.class), false);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearLevel);
    }

    private void clearLevel(UpdateableLevel.RenderEnginesUpdated event) {
        // Not the trackers themselves, they have what the server sent
        if ((Object) BREEDING_HANDLER.get() instanceof ClientBreedingHandler handler) {
            for (var tracker : ((Map<?, ?>) TRACKER_BY_UID.get(handler)).values()) {
                if (tracker instanceof BreedingTracker breedingTracker)
                    breedingTracker.setLevel(null);
            }
        }
    }
}

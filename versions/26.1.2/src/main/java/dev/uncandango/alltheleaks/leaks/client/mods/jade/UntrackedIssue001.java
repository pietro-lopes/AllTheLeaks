package dev.uncandango.alltheleaks.leaks.client.mods.jade;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import snownee.jade.impl.ObjectDataCenter;

import java.lang.invoke.VarHandle;

@Issue(modId = "jade", versionRange = "[26.1.12,)", description = "Clears `ObjectDataCenter#lastObject` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle LAST_OBJECT;

    static {
        LAST_OBJECT = ReflectionHelper.getFieldFromClass(ObjectDataCenter.class, "lastObject", Object.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastObject);
    }

    // Jade only clears it on disconnect. After changing dimension it stays until the player looks at something else
    private void clearLastObject(UpdateableLevel.RenderEnginesUpdated event) {
        LAST_OBJECT.set((Object) null);
    }
}

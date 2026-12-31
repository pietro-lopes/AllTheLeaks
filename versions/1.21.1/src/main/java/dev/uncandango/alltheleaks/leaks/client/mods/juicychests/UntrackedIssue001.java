package dev.uncandango.alltheleaks.leaks.client.mods.juicychests;

import dev.vitral.juicychests.VaultFx;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "juicychests", versionRange = "[0.2.1,)", description = "Clears `VaultFx#lastLevel` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle LAST_LEVEL;

    static {
        LAST_LEVEL = ReflectionHelper.getFieldFromClass(VaultFx.class, "lastLevel", Level.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastLevel);
    }

    // The next vault sets it again and forgets the ones of the old level
    private void clearLastLevel(UpdateableLevel.RenderEnginesUpdated event) {
        LAST_LEVEL.set((Level) null);
    }
}

package dev.uncandango.alltheleaks.leaks.client.mods.diegesis;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "diegesis", versionRange = "[1.0.0-beta.29,)", description = "Clears `FocusScreen#compactFor` on level update")
public class UntrackedIssue001 {
    private static final VarHandle COMPACT_FOR = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.pockyl.diegesis.impl.client.focus.FocusScreen"), "compactFor",
            ReflectionHelper.getClass("com.pockyl.diegesis.impl.client.ClientStation"), true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearStation);
    }

    private void clearStation(UpdateableLevel.RenderEnginesUpdated event) {
        COMPACT_FOR.set((Object) null);
    }
}

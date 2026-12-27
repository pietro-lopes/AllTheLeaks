package dev.uncandango.alltheleaks.leaks.client.mods.undead_revamp2;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.HashMap;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "undead_revamp2", versionRange = "[1.0.1,)", description = "Clears the buttons of closed screens in `BlackpetalblockMenu#guistate` on level update")
public class UntrackedIssue001 {
    private static final VarHandle GUI_STATE = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("net.mcreator.undeadrevamp.world.inventory.BlackpetalblockMenu"), "guistate",
            HashMap.class, true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearState);
    }

    private void clearState(UpdateableLevel.RenderEnginesUpdated event) {
        ((HashMap<?, ?>) GUI_STATE.get()).clear();
    }
}

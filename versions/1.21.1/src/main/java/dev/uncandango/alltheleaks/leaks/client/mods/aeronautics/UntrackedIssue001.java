package dev.uncandango.alltheleaks.leaks.client.mods.aeronautics;

import dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.util.HashMap;

@Issue(modId = "aeronautics", versionRange = "[1.3.3,)", description = "Removes the contraptions of old levels from `LevititeShaderManager#managers` when the client level changes")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(LevititeShaderManager.class, "managers", HashMap.class, true);
        ReflectionHelper.getMethodFromClass(ClientSubLevel.class, "getLevel",
                MethodType.methodType(ClientLevel.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldContraptions);
    }

    // The mod only removes the ones that are marked as removed, the ones of an old level are not
    private void removeOldContraptions(UpdateableLevel.RenderEnginesUpdated event) {
        LevititeShaderManager.managers.keySet().removeIf(contraption -> contraption.getLevel() != event.getLevel());
    }
}

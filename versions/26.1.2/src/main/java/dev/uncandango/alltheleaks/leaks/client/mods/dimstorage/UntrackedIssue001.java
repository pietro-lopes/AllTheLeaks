package dev.uncandango.alltheleaks.leaks.client.mods.dimstorage;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import edivad.dimstorage.manager.DimStorageManager;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "dimstorage", versionRange = "[10.0.2,)", description = "Clears `DimStorageManager#CLIENT_MANAGER` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CLIENT_MANAGER;

    static {
        CLIENT_MANAGER = ReflectionHelper.getFieldFromClass(DimStorageManager.class, "CLIENT_MANAGER",
                DimStorageManager.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearClientManager);
    }

    // It is created again when it is needed, and the server sends its content after a login or a dimension change
    private void clearClientManager(UpdateableLevel.RenderEnginesUpdated event) {
        CLIENT_MANAGER.set((DimStorageManager) null);
    }
}

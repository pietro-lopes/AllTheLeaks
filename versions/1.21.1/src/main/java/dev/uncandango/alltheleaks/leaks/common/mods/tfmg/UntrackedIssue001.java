package dev.uncandango.alltheleaks.leaks.common.mods.tfmg;

import com.drmangotea.tfmg.content.machinery.oil_processing.surface_scanner.SurfaceScannerBlockEntity;
import com.drmangotea.tfmg.integration.sable.SurfaceScannerSable;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "tfmg", versionRange = "[1.3.3a-community,)", extraModDep = "sable", extraModDepVersions = "*", description = "Clears `SurfaceScannerSable#cachedScanner` and `cachedSubLevel` when their level unloads")
public class UntrackedIssue001 {
    public static final VarHandle CACHED_SCANNER;
    public static final VarHandle CACHED_SUB_LEVEL;

    static {
        CACHED_SCANNER = ReflectionHelper.getFieldFromClass(SurfaceScannerSable.class, "cachedScanner",
                SurfaceScannerBlockEntity.class, true);
        CACHED_SUB_LEVEL = ReflectionHelper.getFieldFromClass(SurfaceScannerSable.class, "cachedSubLevel",
                ReflectionHelper.getClass("dev.ryanhcode.sable.companion.SubLevelAccess"), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearScanner);
    }

    // The client and the server share the cache, so it can belong to a level of either
    private void clearScanner(LevelEvent.Unload event) {
        var scanner = (SurfaceScannerBlockEntity) CACHED_SCANNER.get();
        if (scanner != null && scanner.getLevel() == event.getLevel()) {
            CACHED_SCANNER.set((SurfaceScannerBlockEntity) null);
            CACHED_SUB_LEVEL.set((Object) null);
        }
    }
}

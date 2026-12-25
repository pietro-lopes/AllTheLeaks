package dev.uncandango.alltheleaks.leaks.common.mods.elementalcraft;

import com.google.common.collect.Multimap;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import sirttas.elementalcraft.block.shrine.enderlock.EnderLockHandler;

import java.lang.invoke.VarHandle;

@Issue(modId = "elementalcraft", versionRange = "[1.20.1-6.0.1,)", description = "Removes the level from `EnderLockHandler#ENDER_LOCK_SHRINES` on level unload")
public class UntrackedIssue001 {
    public static final VarHandle ENDER_LOCK_SHRINES;

    static {
        ENDER_LOCK_SHRINES = ReflectionHelper.getFieldFromClass(EnderLockHandler.class, "ENDER_LOCK_SHRINES",
                Multimap.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnLevelUnload);
    }

    private void clearOnLevelUnload(LevelEvent.Unload event) {
        ((Multimap<?, ?>) ENDER_LOCK_SHRINES.get()).removeAll(event.getLevel());
    }
}

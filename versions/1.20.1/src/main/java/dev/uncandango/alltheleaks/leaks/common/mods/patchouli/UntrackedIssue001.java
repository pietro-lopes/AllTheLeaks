package dev.uncandango.alltheleaks.leaks.common.mods.patchouli;

import com.google.common.collect.MapMaker;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Issue(modId = "patchouli", versionRange = "[1.20.1-85-FORGE,)", mixins = "main.AbstractMultiblockMixin", description = "Clears `AbstractMultiblock#world` and its block entities on level unload, also in the multiblocks of other mods")
public class UntrackedIssue001 {
    // Compared by identity
    private static final Set<LevelHolder> HOLDERS = Collections
            .newSetFromMap(new MapMaker().weakKeys().makeMap());

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnLevelUnload);
    }

    public static void track(LevelHolder holder) {
        HOLDERS.add(holder);
    }

    private void clearOnLevelUnload(LevelEvent.Unload event) {
        List.copyOf(HOLDERS).forEach(holder -> holder.atl$forgetLevel(event.getLevel()));
    }

    public interface LevelHolder {
        void atl$forgetLevel(LevelAccessor level);
    }
}

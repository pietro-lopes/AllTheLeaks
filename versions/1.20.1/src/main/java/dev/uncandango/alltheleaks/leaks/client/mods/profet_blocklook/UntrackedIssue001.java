package dev.uncandango.alltheleaks.leaks.client.mods.profet_blocklook;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.core.accessor.LayerLightSectionStorageAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "profet_blocklook", versionRange = "[0.1.25,)", mixins = "accessor.LayerLightSectionStorageAccessor", description = "Clears `LightHold#skyStorage` and `LightHold#blockStorage` of the old level on client level update. The mod only replaces them, and dimensions without a sky never do that")
public class UntrackedIssue001 {
    public static final VarHandle SKY_STORAGE;
    public static final VarHandle BLOCK_STORAGE;

    static {
        var lightHold = ReflectionHelper.getClass("io.github.profetgit.blocklook.LightHold");
        var storage = ReflectionHelper.getClass("io.github.profetgit.blocklook.LightHold$Storage");
        SKY_STORAGE = ReflectionHelper.getFieldFromClass(lightHold, "skyStorage", storage, true);
        BLOCK_STORAGE = ReflectionHelper.getFieldFromClass(lightHold, "blockStorage", storage, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldStorages);
    }

    private void clearOldStorages(UpdateableLevel.RenderEnginesUpdated event) {
        clearOld(SKY_STORAGE, event.getLevel());
        clearOld(BLOCK_STORAGE, event.getLevel());
    }

    // The one of the new level can already be there
    private static void clearOld(VarHandle field, ClientLevel level) {
        if ((Object) field.get() instanceof LayerLightSectionStorageAccessor storage
                && storage.atl$getChunkSource().getLevel() != level)
            field.set((Object) null);
    }
}

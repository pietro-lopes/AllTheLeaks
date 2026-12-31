package dev.uncandango.alltheleaks.leaks.client.mods.sounds;

import dev.imb11.sounds.util.MixinStatics;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "sounds", versionRange = "[2.2.1,)", description = "Clears `MixinStatics#CURRENT_SLOT` when the client level or player changes")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(MixinStatics.class, "CURRENT_SLOT", Slot.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        MixinStatics.CURRENT_SLOT = null;
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        MixinStatics.CURRENT_SLOT = null;
    }
}

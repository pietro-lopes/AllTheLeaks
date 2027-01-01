package dev.uncandango.alltheleaks.leaks.client.mods.puzzleslib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

@Issue(modId = "puzzleslib", versionRange = "[8.1.28,)", description = "Replaces `ForgeCapabilityKey#fallback` when its holder was removed or is from an old client level")
public class UntrackedIssue001 {
    private int ticks;

    static {
        // runtime integrity check
        ReflectionHelper.getClass(
                dev.uncandango.alltheleaks.leaks.common.mods.puzzleslib.UntrackedIssue001.class.getName());
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::releaseOld);
    }

    // Also at the main menu, where the players of the last world are not marked as removed
    private void releaseOld(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || ++ticks % dev.uncandango.alltheleaks.leaks.common.mods.puzzleslib.UntrackedIssue001.INTERVAL != 0)
            return;
        var level = Minecraft.getInstance().level;
        dev.uncandango.alltheleaks.leaks.common.mods.puzzleslib.UntrackedIssue001.release(
                entity -> entity.isRemoved() || entity.level().isClientSide() && entity.level() != level);
    }
}

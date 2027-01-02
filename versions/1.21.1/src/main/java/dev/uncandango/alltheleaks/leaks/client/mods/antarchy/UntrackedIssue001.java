package dev.uncandango.alltheleaks.leaks.client.mods.antarchy;

import com.craisinlord.antarchy.content.client.LucidSoundHandler;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

@Issue(modId = "antarchy", versionRange = "[2.6.0,)", description = "Stops the sounds of `LucidSoundHandler` when the client level changes. The entities of an old level are not marked as removed, so the mod keeps them", suspects = {
        "com.craisinlord.antarchy.content.client.LucidSoundHandler#ACTIVE_LOOPS",
        "com.craisinlord.antarchy.content.client.LucidSoundHandler$LucidLoopSound#entity" })
public class UntrackedIssue001 {
    public static final MethodHandle RESET_ALL;

    static {
        RESET_ALL = ReflectionHelper.getMethodFromClass(LucidSoundHandler.class, "resetAll",
                MethodType.methodType(void.class, Minecraft.class), true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::stopSounds);
    }

    private void stopSounds(UpdateableLevel.RenderEnginesUpdated event) {
        try {
            RESET_ALL.invoke(Minecraft.getInstance());
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to stop the sounds of Antarchy", e);
        }
    }
}

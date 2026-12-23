package dev.uncandango.alltheleaks.leaks.client.mods.structurize;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "structurize", versionRange = "[1.20.1-1.0.806-snapshot,)", description = "Clears level and player from `WorldEventRenderContext#INSTANCE` on client level update")
public class UntrackedIssue001 {
    private static final VarHandle INSTANCE;
    private static final VarHandle CLIENT_LEVEL;
    private static final VarHandle CLIENT_PLAYER;

    static {
        var context = ReflectionHelper
                .getClass("com.ldtteam.structurize.client.rendercontext.WorldEventRenderContext");
        INSTANCE = ReflectionHelper.getFieldFromClass(context, "INSTANCE", context, true);
        CLIENT_LEVEL = ReflectionHelper.getFieldFromClass(context, "clientLevel", ClientLevel.class, false);
        CLIENT_PLAYER = ReflectionHelper.getFieldFromClass(context, "clientPlayer", LocalPlayer.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearContext);
    }

    private void clearContext(UpdateableLevel.RenderEnginesUpdated event) {
        Object context = INSTANCE.get();
        CLIENT_LEVEL.set(context, (ClientLevel) null);
        CLIENT_PLAYER.set(context, (LocalPlayer) null);
    }
}

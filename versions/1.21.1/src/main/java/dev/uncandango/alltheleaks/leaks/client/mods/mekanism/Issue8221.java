package dev.uncandango.alltheleaks.leaks.client.mods.mekanism;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mekanism.common.Mekanism;
import mekanism.common.base.PlayerState;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.MethodType;

import static mekanism.common.Mekanism.playerState;

@Issue(modId = "mekanism", issueId = "#8221", versionRange = "(,10.7.5]", description = "Clears the level of `PlayerState` on client level unload")
public class Issue8221 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(Mekanism.class, "playerState", PlayerState.class, true);
        ReflectionHelper.getMethodFromClass(PlayerState.class, "init",
                MethodType.methodType(void.class, LevelAccessor.class), false);
    }

    public Issue8221() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearPlayerState);
    }

    private void clearPlayerState(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            playerState.init(null);
        }
    }
}

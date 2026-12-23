package dev.uncandango.alltheleaks.leaks.client.mods.difficultylock;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

// Same as UntrackedIssue001, after the mod moved to com.serilum
@Issue(modId = "difficultylock", versionRange = "[5.0,5.3)", description = "Clears `Util` buttons on server stop")
public class UntrackedIssue002 {
    public static final VarHandle GAME_MODE_BUTTON;
    public static final VarHandle ALLOW_CHEATS_BUTTON;
    public static final VarHandle DIFFICULTY_BUTTON;

    static {
        var util = ReflectionHelper.getClass("com.serilum.difficultylock_common_forge.util.Util");
        GAME_MODE_BUTTON = ReflectionHelper.getFieldFromClass(util, "gameModeButton", CycleButton.class, true);
        ALLOW_CHEATS_BUTTON = ReflectionHelper.getFieldFromClass(util, "allowCheatsButton", CycleButton.class, true);
        DIFFICULTY_BUTTON = ReflectionHelper.getFieldFromClass(util, "difficultyButton", CycleButton.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearGameButtons);
    }

    private void clearGameButtons(ServerStoppedEvent event) {
        GAME_MODE_BUTTON.set((CycleButton) null);
        ALLOW_CHEATS_BUTTON.set((CycleButton) null);
        DIFFICULTY_BUTTON.set((CycleButton) null);
    }
}

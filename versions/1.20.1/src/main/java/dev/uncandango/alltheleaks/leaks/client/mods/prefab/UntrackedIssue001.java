package dev.uncandango.alltheleaks.leaks.client.mods.prefab;

import com.wuest.prefab.proxy.ClientProxy;
import com.wuest.prefab.structures.gui.GuiStructure;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.HashMap;

@Issue(modId = "prefab", versionRange = "[1.10.0.0,)", description = "Clears `GuiStructure#player` of the screens in `ClientProxy#ModGuis` on client level update and clone", suspects = "com.wuest.prefab.proxy.ClientProxy#ModGuis")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER;

    static {
        PLAYER = ReflectionHelper.getFieldFromClass(GuiStructure.class, "player", Player.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ClientProxy.class, "ModGuis", HashMap.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clearPlayers();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearPlayers();
    }

    // The screens set it again when they open
    private void clearPlayers() {
        for (var screen : ClientProxy.ModGuis.values())
            PLAYER.set(screen, null);
    }
}

package dev.uncandango.alltheleaks.leaks.client.mods.crawlondemand;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import me.thecraftycoder.minecraft.crawlondemand.client.ClientCrawlHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "crawlondemand", versionRange = "[1.3.0,)", description = "Clears `ClientCrawlHandler#player` on client level update and clone")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER;

    static {
        PLAYER = ReflectionHelper.getFieldFromClass(ClientCrawlHandler.class, "player", Player.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    // The mod sets it again before each use
    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        PLAYER.set(null);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        PLAYER.set(null);
    }
}

package dev.uncandango.alltheleaks.leaks.client.mods.pneumaticcraft;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonArmorHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.UUID;

@Issue(modId = "pneumaticcraft", versionRange = "[6.0.0,)", description = "Removes other players from `CommonArmorHandler#playerHandlers` of the client when they leave the level and on client level update")
public class UntrackedIssue002 {
    private static final VarHandle CLIENT_HANDLER;
    private static final VarHandle PLAYER_HANDLERS;

    static {
        CLIENT_HANDLER = ReflectionHelper.getFieldFromClass(CommonArmorHandler.class, "clientHandler",
                CommonArmorHandler.class, true);
        PLAYER_HANDLERS = ReflectionHelper.getFieldFromClass(CommonArmorHandler.class, "playerHandlers", HashMap.class,
                false);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeLeaving);
        gameBus.addListener(this::removeOnLevelUpdate);
    }

    private void removeLeaving(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof RemotePlayer player)
            playerHandlers().remove(player.getUUID());
    }

    // The mod gives the handler of our own player the new one when it joins the level, and it has what is turned on
    private void removeOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        var player = Minecraft.getInstance().player;
        if (event.getLevel() == null || player == null) {
            playerHandlers().clear();
        } else {
            playerHandlers().keySet().removeIf(id -> !id.equals(player.getUUID()));
        }
    }

    private static HashMap<UUID, CommonArmorHandler> playerHandlers() {
        return (HashMap<UUID, CommonArmorHandler>) PLAYER_HANDLERS.get((CommonArmorHandler) CLIENT_HANDLER.get());
    }
}

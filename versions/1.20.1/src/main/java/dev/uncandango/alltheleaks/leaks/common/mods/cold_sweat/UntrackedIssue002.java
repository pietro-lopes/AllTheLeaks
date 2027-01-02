package dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "cold_sweat", versionRange = "[2.4.1,2.5-b01a)", description = "Clears the `FoodData#STORED_PLAYER` mixin field when the server stops, every tick of a player sets it again")
public class UntrackedIssue002 {
    public static final VarHandle STORED_PLAYER;

    static {
        STORED_PLAYER = ReflectionHelper.getFieldFromClass(FoodData.class, "STORED_PLAYER", Player.class, true);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::clearPlayer);
    }

    private void clearPlayer(ServerStoppedEvent event) {
        STORED_PLAYER.set((Player) null);
    }
}

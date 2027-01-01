package dev.uncandango.alltheleaks.leaks.common.mods.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.api.traders.TraderAPI;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.common.impl.MoneyAPIImpl;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Issue(modId = "lightmanscurrency", versionRange = "[1.20.1-2.3.0.4,)", suspects = "io.github.lightman314.lightmanscurrency.api.traders.TraderData#currentUsers", description = "Removes the old player from `MoneyAPIImpl#serverPlayerCache`, `MoneyAPIImpl#serverPlayerUnsafeCache` and `TraderData#currentUsers` after a respawn, and from the last one when a player leaves")
public class UntrackedIssue001 {
    private static final VarHandle CACHE;
    private static final VarHandle UNSAFE_CACHE;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(MoneyAPIImpl.class, "serverPlayerCache", Map.class, false);
        UNSAFE_CACHE = ReflectionHelper.getFieldFromClass(MoneyAPIImpl.class, "serverPlayerUnsafeCache", Map.class,
                false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(MoneyAPIImpl.class, "INSTANCE", MoneyAPIImpl.class, true);
        ReflectionHelper.getMethodFromClass(TraderAPI.class, "getApi", MethodType.methodType(TraderAPI.class), true);
        ReflectionHelper.getMethodFromClass(TraderAPI.class, "GetAllTraders",
                MethodType.methodType(List.class, boolean.class), false);
        ReflectionHelper.getMethodFromClass(TraderData.class, "getUsers", MethodType.methodType(List.class), false);
        ReflectionHelper.getMethodFromClass(TraderData.class, "userClose",
                MethodType.methodType(void.class, Player.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeOnRespawn);
        gameBus.addListener(this::removeOnLeave);
    }

    private void removeOnRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // The mod makes them again when it needs them
        var id = event.getEntity().getUUID();
        ((Map<?, ?>) CACHE.get(MoneyAPIImpl.INSTANCE)).remove(id);
        ((Map<?, ?>) UNSAFE_CACHE.get(MoneyAPIImpl.INSTANCE)).remove(id);
        closeTraders(id, event.getEntity());
    }

    private void removeOnLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        closeTraders(event.getEntity().getUUID(), null);
    }

    // The player stays there when the block is gone before its menu is closed
    private static void closeTraders(UUID id, @Nullable Player newPlayer) {
        for (var trader : TraderAPI.getApi().GetAllTraders(false)) {
            for (var user : trader.getUsers()) {
                if (user != newPlayer && user.getUUID().equals(id))
                    trader.userClose(user);
            }
        }
    }
}

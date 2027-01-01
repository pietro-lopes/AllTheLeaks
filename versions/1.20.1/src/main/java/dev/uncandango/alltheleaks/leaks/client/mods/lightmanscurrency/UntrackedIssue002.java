package dev.uncandango.alltheleaks.leaks.client.mods.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.api.traders.TraderAPI;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.common.impl.MoneyAPIImpl;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "lightmanscurrency", versionRange = "[1.20.1-2.3.0.4,)", suspects = {
        "io.github.lightman314.lightmanscurrency.api.traders.TraderData#currentUsers",
        "io.github.lightman314.lightmanscurrency.common.data.ClientCustomDataCache#clientDataCache" }, description = "Clears `MoneyAPIImpl#clientPlayerCache` and `MoneyAPIImpl#clientPlayerUnsafeCache`, and removes the old player from `TraderData#currentUsers`, on client player clone and when leaving")
public class UntrackedIssue002 {
    private static final VarHandle CACHE;
    private static final VarHandle UNSAFE_CACHE;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(MoneyAPIImpl.class, "clientPlayerCache", Map.class, false);
        UNSAFE_CACHE = ReflectionHelper.getFieldFromClass(MoneyAPIImpl.class, "clientPlayerUnsafeCache", Map.class,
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

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLeave);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear(event.getOldPlayer());
    }

    private void clearOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear(event.getPlayer());
    }

    private static void clear(@Nullable Player oldPlayer) {
        // The mod makes them again when it needs them
        ((Map<?, ?>) CACHE.get(MoneyAPIImpl.INSTANCE)).clear();
        ((Map<?, ?>) UNSAFE_CACHE.get(MoneyAPIImpl.INSTANCE)).clear();
        // They stay there when the block is gone before its menu is closed
        for (var trader : TraderAPI.getApi().GetAllTraders(true)) {
            for (var user : trader.getUsers()) {
                if (user == oldPlayer)
                    trader.userClose(user);
            }
        }
    }
}

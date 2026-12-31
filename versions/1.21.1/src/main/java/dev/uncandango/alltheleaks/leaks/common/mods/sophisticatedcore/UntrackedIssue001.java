package dev.uncandango.alltheleaks.leaks.common.mods.sophisticatedcore;

import com.google.common.cache.Cache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.impl.ExpandedSimpleContainer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.p3pp3rf1y.sophisticatedcore.inventory.StorageWrapperRepository;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Issue(modId = "sophisticatedcore", versionRange = "[0.6.23,)", extraModDep = "accessories", extraModDepVersions = "*", description = "Removes the equipped accessories of players that log out from `StorageWrapperRepository#stackStorageWrappers`, and clears it on server stopped")
public class UntrackedIssue001 {
    public static final VarHandle STACK_STORAGE_WRAPPERS;

    static {
        STACK_STORAGE_WRAPPERS = ReflectionHelper.getFieldFromClass(StorageWrapperRepository.class,
                "stackStorageWrappers", Cache.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(AccessoriesCapability.class, "get",
                MethodType.methodType(AccessoriesCapability.class, LivingEntity.class), true);
        ReflectionHelper.getMethodFromClass(AccessoriesCapability.class, "getContainers",
                MethodType.methodType(Map.class), false);
        ReflectionHelper.getMethodFromClass(AccessoriesContainer.class, "getAccessories",
                MethodType.methodType(ExpandedSimpleContainer.class), false);
        ReflectionHelper.getMethodFromClass(AccessoriesContainer.class, "getCosmeticAccessories",
                MethodType.methodType(ExpandedSimpleContainer.class), false);
        ReflectionHelper.getMethodFromClass(StorageWrapperRepository.class, "clearCache",
                MethodType.methodType(void.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOnLogout);
        gameBus.addListener(this::clearOnServerStopped);
    }

    // Accessories makes the equipped stacks hold their player. Only those are removed, the backpacks of other players
    // can be open. Done after the logout, saving the player can add them again
    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;
        var capability = AccessoriesCapability.get(player);
        if (capability == null)
            return;
        var stacks = new ArrayList<ItemStack>();
        for (var container : capability.getContainers().values()) {
            addStacks(container.getAccessories(), stacks);
            addStacks(container.getCosmeticAccessories(), stacks);
        }
        if (stacks.isEmpty())
            return;
        var server = player.server;
        server.tell(new TickTask(server.getTickCount() + 1,
                () -> ((Cache<?, ?>) STACK_STORAGE_WRAPPERS.get()).invalidateAll(stacks)));
    }

    private static void addStacks(Container container, List<ItemStack> stacks) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            var stack = container.getItem(i);
            if (!stack.isEmpty())
                stacks.add(stack);
        }
    }

    private void clearOnServerStopped(ServerStoppedEvent event) {
        StorageWrapperRepository.clearCache();
    }
}

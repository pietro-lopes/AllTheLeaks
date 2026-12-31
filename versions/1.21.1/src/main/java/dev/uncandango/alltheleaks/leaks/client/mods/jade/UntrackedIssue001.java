package dev.uncandango.alltheleaks.leaks.client.mods.jade;

import com.google.common.cache.Cache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import snownee.jade.JadeClient;
import snownee.jade.api.Accessor;
import snownee.jade.impl.ObjectDataCenter;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "jade", versionRange = "[15.1.8,)", description = "Clears the accessor of `ObjectDataCenter` on client level unload and clone and when its entity leaves the level, and `JadeClient#hideModName` on client level unload",
        suspects = "snownee.jade.impl.ObjectDataCenter#lastObject")
public class UntrackedIssue001 {
    private static final VarHandle HIDE_MOD_NAME;

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearAccessor);
        gameBus.addListener(this::clearAccessorFromClone);
        gameBus.addListener(this::clearAccessorOfEntity);
    }

    private void clearAccessor(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ObjectDataCenter.set(null);
            var cache = (Cache) HIDE_MOD_NAME.get();
            cache.invalidateAll();
        }
    }

    private void clearAccessorFromClone(ClientPlayerNetworkEvent.Clone event) {
        ObjectDataCenter.set(null);
    }

    // It is kept while the player looks at nothing
    private void clearAccessorOfEntity(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide())
            return;
        var accessor = ObjectDataCenter.get();
        if (accessor != null && accessor.getTarget() == event.getEntity())
            ObjectDataCenter.set(null);
    }

    static {
        HIDE_MOD_NAME = ReflectionHelper.getFieldFromClass(JadeClient.class, "hideModName", Cache.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ObjectDataCenter.class, "set",
                MethodType.methodType(void.class, Accessor.class), true);
        ReflectionHelper.getMethodFromClass(Accessor.class, "getTarget",
                MethodType.methodType(Object.class), false);
        ReflectionHelper.getMethodFromClass(ObjectDataCenter.class, "get",
                MethodType.methodType(Accessor.class), true);
    }
}

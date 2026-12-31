package dev.uncandango.alltheleaks.leaks.client.mods.jade;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import snownee.jade.api.Accessor;
import snownee.jade.impl.ObjectDataCenter;

import java.lang.invoke.MethodType;

@Issue(modId = "jade", versionRange = "[11.0.3,)", description = "Clears the accessor of `ObjectDataCenter` on client level unload and clone and when its entity leaves the level", suspects = {
        "snownee.jade.impl.ObjectDataCenter#accessor", "snownee.jade.impl.ObjectDataCenter#lastObject",
        "snownee.jade.api.AccessorImpl#player", "snownee.jade.api.AccessorImpl#level" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ObjectDataCenter.class, "set",
                MethodType.methodType(void.class, Accessor.class), true);
        ReflectionHelper.getMethodFromClass(ObjectDataCenter.class, "get", MethodType.methodType(Accessor.class), true);
        ReflectionHelper.getMethodFromClass(Accessor.class, "getTarget", MethodType.methodType(Object.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearAccessor);
        gameBus.addListener(this::clearAccessorFromClone);
        gameBus.addListener(this::clearAccessorOfEntity);
    }

    private void clearAccessor(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            ObjectDataCenter.set(null);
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
}

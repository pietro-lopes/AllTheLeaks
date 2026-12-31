package dev.uncandango.alltheleaks.leaks.client.mods.draconicevolution;

import com.brandon3055.draconicevolution.client.render.item.RenderModularBow;
import com.brandon3055.draconicevolution.client.render.item.RenderModularStaff;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "draconicevolution", versionRange = "[3.1.1.565,)", mixins = "main.DraconicToolRendererMixin", description = "Clears the last entity and level of `RenderModularStaff` and `RenderModularBow` on client level update and clone")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(RenderModularStaff.class, "entity", LivingEntity.class, false);
        ReflectionHelper.getFieldFromClass(RenderModularStaff.class, "world", ClientLevel.class, false);
        ReflectionHelper.getFieldFromClass(RenderModularBow.class, "entity", LivingEntity.class, false);
        ReflectionHelper.getFieldFromClass(RenderModularBow.class, "world", ClientLevel.class, false);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldPlayer);
    }

    // The level stays the same when the player respawns in it
    private void clearOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        synchronized (UpdateableLevel.INSTANCES) {
            for (var reference : UpdateableLevel.INSTANCES) {
                var renderer = reference.get();
                if (renderer instanceof RenderModularStaff || renderer instanceof RenderModularBow)
                    renderer.atl$onClientLevelUpdated(null);
            }
        }
    }
}

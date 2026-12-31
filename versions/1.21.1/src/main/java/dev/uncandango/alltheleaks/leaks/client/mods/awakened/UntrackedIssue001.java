package dev.uncandango.alltheleaks.leaks.client.mods.awakened;

import com.awakenedmod.awakened.client.render.HeadAnchor;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "awakened", versionRange = "[1.26.3,)", description = "Clears `HeadAnchor#level` when the client level changes and `LivingEntityRenderer#awakened$rendering` after the entity is rendered")
public class UntrackedIssue001 {
    public static final VarHandle LEVEL;
    public static final VarHandle RENDERING;

    static {
        LEVEL = ReflectionHelper.getFieldFromClass(HeadAnchor.class, "level", ClientLevel.class, true);
        // Added by a mixin of the mod
        RENDERING = ReflectionHelper.getFieldFromClass(LivingEntityRenderer.class, "awakened$rendering",
                LivingEntity.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
        gameBus.addListener(this::clearAfterRender);
    }

    // The next player that is rendered sets it again and forgets the heads of the old level
    private void clearLevel(UpdateableLevel.RenderEnginesUpdated event) {
        LEVEL.set((ClientLevel) null);
    }

    // Only used while the entity is rendered
    private void clearAfterRender(RenderLivingEvent.Post<?, ?> event) {
        RENDERING.set((LivingEntityRenderer<?, ?>) event.getRenderer(), (LivingEntity) null);
    }
}

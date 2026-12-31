package dev.uncandango.alltheleaks.leaks.client.mods.cold_sweat;

import com.momosoftworks.coldsweat.client.renderer.entity.ChameleonEntityRenderer;
import com.momosoftworks.coldsweat.client.renderer.model.entity.ChameleonModel;
import com.momosoftworks.coldsweat.common.entity.Chameleon;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "cold_sweat", versionRange = "[2.4.5,)", description = "Clears `ChameleonModel#chameleon` when the client level changes")
public class UntrackedIssue002 {
    public static final VarHandle RENDERERS;
    public static final VarHandle CHAMELEON;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        CHAMELEON = ReflectionHelper.getFieldFromClass(ChameleonModel.class, "chameleon", Chameleon.class, false);
        // runtime integrity check
        ReflectionHelper.getClass("com.momosoftworks.coldsweat.client.renderer.entity.ChameleonEntityRenderer");
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearChameleon);
    }

    private void clearChameleon(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        for (var renderer : renderers.values()) {
            if (renderer instanceof ChameleonEntityRenderer<?> chameleon)
                CHAMELEON.set(chameleon.getModel(), (Chameleon) null);
        }
    }
}

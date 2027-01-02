package dev.uncandango.alltheleaks.leaks.client.mods.citadel;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.util.Map;

@Issue(modId = "citadel", versionRange = "[2.4.2,)", description = "Clears `EntityLinkButton#renderedEntites` when the client level changes, the entities of the buttons in books")
public class UntrackedIssue004 {
    private static final Map<?, ?> RENDERED_ENTITIES;

    static {
        var owner = ReflectionHelper.getClass("com.github.alexthe666.citadel.client.gui.EntityLinkButton");
        RENDERED_ENTITIES = (Map<?, ?>) ReflectionHelper.getFieldFromClass(owner, "renderedEntites", Map.class, true)
                .get();
    }

    public UntrackedIssue004() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldLevel);
    }

    private void clearOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        RENDERED_ENTITIES.clear();
    }
}

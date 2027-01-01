package dev.uncandango.alltheleaks.leaks.client.mods.create;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Objects;

@Issue(modId = "create", versionRange = "[6.0.8,)", suspects = {
        "com.simibubi.create.content.schematics.client.SchematicHandler#renderers" }, description = "Clears `SchematicHandler#renderers` on client level update")
public class UntrackedIssue001 {
    private static final VarHandle SCHEMATIC_HANDLER;
    private static final VarHandle RENDERERS;
    private static final VarHandle ACTIVE;

    static {
        var handler = ReflectionHelper.getClass("com.simibubi.create.content.schematics.client.SchematicHandler");
        SCHEMATIC_HANDLER = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.simibubi.create.CreateClient"), "SCHEMATIC_HANDLER", handler, true);
        RENDERERS = ReflectionHelper.getFieldFromClass(handler, "renderers",
                ReflectionHelper.getClass("com.simibubi.create.content.schematics.client.SchematicRenderer")
                        .arrayType(),
                false);
        ACTIVE = ReflectionHelper.getFieldFromClass(handler, "active", boolean.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearRenderers);
    }

    private void clearRenderers(UpdateableLevel.RenderEnginesUpdated event) {
        var handler = (Object) SCHEMATIC_HANDLER.get();
        var renderers = (Object[]) RENDERERS.get(handler);
        if (Arrays.stream(renderers).allMatch(Objects::isNull))
            return;
        Arrays.fill(renderers, null);
        // With a schematic in the hand, the next tick makes them again for the new level
        ACTIVE.set(handler, false);
    }
}

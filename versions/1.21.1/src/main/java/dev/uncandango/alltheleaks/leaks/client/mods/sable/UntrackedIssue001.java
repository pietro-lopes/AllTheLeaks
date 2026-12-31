package dev.uncandango.alltheleaks.leaks.client.mods.sable;

import dev.ryanhcode.sable.sublevel.render.SubLevelRenderer;
import dev.ryanhcode.sable.sublevel.render.dispatcher.ReachAroundSubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.dispatcher.SubLevelRenderDispatcher;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "sable", versionRange = "[2.0.5,)", description = "Updates the level of `ReachAroundSubLevelRenderDispatcher#sectionRenderDispatcher` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle DISPATCHER;
    public static final VarHandle SECTION_RENDER_DISPATCHER;

    static {
        DISPATCHER = ReflectionHelper.getFieldFromClass(SubLevelRenderer.class, "dispatcher",
                SubLevelRenderDispatcher.class, true);
        SECTION_RENDER_DISPATCHER = ReflectionHelper.getFieldFromClass(ReachAroundSubLevelRenderDispatcher.class,
                "sectionRenderDispatcher", SectionRenderDispatcher.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updateLevel);
    }

    // The mod only does this when the new level has a contraption
    private void updateLevel(UpdateableLevel.RenderEnginesUpdated event) {
        if (DISPATCHER.get() instanceof ReachAroundSubLevelRenderDispatcher dispatcher) {
            var sections = (SectionRenderDispatcher) SECTION_RENDER_DISPATCHER.get(dispatcher);
            if (sections != null)
                sections.setLevel(event.getLevel());
        }
    }
}

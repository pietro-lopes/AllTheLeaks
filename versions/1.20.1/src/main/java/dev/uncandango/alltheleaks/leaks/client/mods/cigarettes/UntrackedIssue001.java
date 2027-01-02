package dev.uncandango.alltheleaks.leaks.client.mods.cigarettes;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "cigarettes", versionRange = "[1.0.4,)", description = "Clears `RecipeScreen#infoLevel` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle INFO_LEVEL;

    static {
        var screen = ReflectionHelper.getClass("ru.cigarettes.client.screen.RecipeScreen");
        INFO_LEVEL = ReflectionHelper.getFieldFromClass(screen, "infoLevel", Object.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearLevel);
    }

    // The mod only compares it with the current level, to forget what it knew about the recipes
    private void clearLevel(UpdateableLevel.RenderEnginesUpdated event) {
        INFO_LEVEL.set((Object) null);
    }
}

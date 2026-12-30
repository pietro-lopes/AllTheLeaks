package dev.uncandango.alltheleaks.leaks.client.mods.neiaddon;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

@Issue(modId = "neiaddon", versionRange = "[1.4.1,)", extraModDep = "emi", extraModDepVersions = "*", description = "Clears `EmiRecipeSearch#screen` when the client level changes")
public class UntrackedIssue003 {
    public static final MethodHandle FORGET;

    static {
        FORGET = ReflectionHelper.getMethodFromClass(ReflectionHelper.getClass("neiaddon.emi.EmiRecipeSearch"),
                "forget", MethodType.methodType(void.class), true);
    }

    public UntrackedIssue003() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::forgetScreen);
    }

    private void forgetScreen(UpdateableLevel.RenderEnginesUpdated event) {
        try {
            FORGET.invoke();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}

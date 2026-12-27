package dev.uncandango.alltheleaks.leaks.client.mods.craftingtweaks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.blay09.mods.craftingtweaks.client.CraftingTweaksClient;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "craftingtweaks", versionRange = "[18.2.9,)", description = "Clears `CraftingTweaksClient#unpleasantButton` on clone and logout")
public class UntrackedIssue001 {
    public static final VarHandle UNPLEASANT_BUTTON;

    static {
        UNPLEASANT_BUTTON = ReflectionHelper.getFieldFromClass(CraftingTweaksClient.class, "unpleasantButton",
                AbstractWidget.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        UNPLEASANT_BUTTON.set((AbstractWidget) null);
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        UNPLEASANT_BUTTON.set((AbstractWidget) null);
    }
}

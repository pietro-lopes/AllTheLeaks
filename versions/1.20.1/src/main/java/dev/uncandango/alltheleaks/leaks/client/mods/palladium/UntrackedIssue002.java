package dev.uncandango.alltheleaks.leaks.client.mods.palladium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.ButtonAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.threetag.palladium.client.screen.power.PowerTab;
import net.threetag.palladium.client.screen.power.PowersScreen;

import java.lang.invoke.VarHandle;
import java.util.List;

@Issue(modId = "palladium", versionRange = "[4.5.11,)", mixins = "main.accessor.ButtonAccessor", description = "Clears `PowersScreen#tabs`, `PowersScreen#selectedTab`, `PowersScreen#overlayScreen` and what the buttons do after the screen is closed. KubeJS scripts of its addons keep the last screen and their buttons")
public class UntrackedIssue002 {
    public static final VarHandle TABS;

    static {
        TABS = ReflectionHelper.getFieldFromClass(PowersScreen.class, "tabs", List.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(PowersScreen.class, "selectedTab", PowerTab.class, false);
        ReflectionHelper.getFieldFromClass(PowersScreen.class, "overlayScreen", Screen.class, false);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearClosedScreen);
    }

    private void clearClosedScreen(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof PowersScreen screen) {
            var minecraft = Minecraft.getInstance();
            // Later, a click that closes the screen still uses the tab. When it is opened again, it makes new tabs
            minecraft.tell(() -> {
                if (minecraft.screen == screen)
                    return;
                ((List<?>) TABS.get(screen)).clear();
                screen.selectedTab = null;
                screen.overlayScreen = null;
                for (var child : screen.children()) {
                    if (child instanceof Button button) {
                        ((ButtonAccessor) button).atl$setOnPress(pressed -> {
                        });
                    }
                }
            });
        }
    }
}

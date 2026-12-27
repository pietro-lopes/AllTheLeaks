package dev.uncandango.alltheleaks.leaks.client.mods.fancymenu;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "fancymenu", versionRange = "[3.11.2,)", description = "Clears the widgets and elements of closed screens in `ScreenCustomizationLayerHandler#LAYERS` on level update")
public class UntrackedIssue001 {
    private static final Class<?> LAYER = ReflectionHelper.getClass(
            "de.keksuccino.fancymenu.customization.layer.ScreenCustomizationLayer");
    private static final Class<?> HANDLER = ReflectionHelper.getClass(
            "de.keksuccino.fancymenu.customization.layer.ScreenCustomizationLayerHandler");
    private static final VarHandle LAYERS = ReflectionHelper.getFieldFromClass(HANDLER, "LAYERS", Map.class, true);
    private static final VarHandle WIDGETS = ReflectionHelper.getFieldFromClass(LAYER, "cachedScreenWidgetMetas",
            List.class, false);
    private static final VarHandle ELEMENTS = ReflectionHelper.getFieldFromClass(LAYER, "allElements", List.class,
            false);
    private static final VarHandle WIDGET_ELEMENTS = ReflectionHelper.getFieldFromClass(LAYER, "vanillaWidgetElements",
            List.class, false);
    private static final VarHandle TAB_BAR = ReflectionHelper.getFieldFromClass(LAYER, "cachedTabNavigationBar",
            TabNavigationBar.class, false);
    private static final MethodHandle LAYER_OF_SCREEN = ReflectionHelper.getMethodFromClass(HANDLER,
            "getLayerOfScreen", MethodType.methodType(LAYER, Screen.class), true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearClosedScreens);
    }

    // FancyMenu destroyed the elements when the screen closed, and creates all of it again when it opens
    private void clearClosedScreens(UpdateableLevel.RenderEnginesUpdated event) {
        Object open = null;
        var screen = Minecraft.getInstance().screen;
        if (screen != null) {
            try {
                open = (Object) LAYER_OF_SCREEN.invoke(screen);
            } catch (Throwable e) {
                AllTheLeaks.LOGGER.error("Failed to get the FancyMenu layer of the open screen.", e);
                return;
            }
        }
        for (Object layer : ((Map<?, ?>) LAYERS.get()).values()) {
            if (layer == open)
                continue;
            // New lists, FancyMenu can use the old ones somewhere else
            WIDGETS.set(layer, (List<?>) new ArrayList<>());
            ELEMENTS.set(layer, (List<?>) new ArrayList<>());
            WIDGET_ELEMENTS.set(layer, (List<?>) new ArrayList<>());
            TAB_BAR.set(layer, (TabNavigationBar) null);
        }
    }
}

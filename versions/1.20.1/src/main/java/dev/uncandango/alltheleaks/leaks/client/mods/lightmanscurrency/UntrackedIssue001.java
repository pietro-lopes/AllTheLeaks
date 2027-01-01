package dev.uncandango.alltheleaks.leaks.client.mods.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.client.gui.widget.button.ChestCoinCollectButton;
import io.github.lightman314.lightmanscurrency.client.gui.widget.ItemEditWidget;
import io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.EjectionMenuButton;
import io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.NotificationButton;
import io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.TeamManagerButton;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.List;

@Issue(modId = "lightmanscurrency", versionRange = "[1.20.1-2.1.2.4,)", suspects = {
        "io.github.lightman314.lightmanscurrency.client.gui.widget.ItemEditWidget#latestInstance",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.ChestCoinCollectButton#lastButton",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.ChestCoinCollectButton#screen",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.EjectionMenuButton#lastButton",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.NotificationButton#lastButton",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.TeamManagerButton#lastButton",
        "io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.InventoryButton#inventoryScreen" }, description = "Clears the last buttons and widget of the mod, which hold the last screen, on client player clone and when leaving")
public class UntrackedIssue001 {
    private static final List<VarHandle> LAST_WIDGETS;

    static {
        LAST_WIDGETS = List.of(
                ReflectionHelper.getFieldFromClass(ChestCoinCollectButton.class, "lastButton",
                        ChestCoinCollectButton.class, true),
                ReflectionHelper.getFieldFromClass(ItemEditWidget.class, "latestInstance", ItemEditWidget.class, true),
                ReflectionHelper.getFieldFromClass(EjectionMenuButton.class, "lastButton", EjectionMenuButton.class,
                        true),
                ReflectionHelper.getFieldFromClass(NotificationButton.class, "lastButton", NotificationButton.class,
                        true),
                ReflectionHelper.getFieldFromClass(TeamManagerButton.class, "lastButton", TeamManagerButton.class,
                        true));
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLeave);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    private void clearOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        // The screens set them again when they are opened
        for (var widget : LAST_WIDGETS)
            widget.set((Object) null);
    }
}

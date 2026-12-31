package dev.uncandango.alltheleaks.leaks.common.mods.railcraft;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.ChargeProviderImplAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mods.railcraft.charge.ChargeProviderImpl;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

@Issue(solved = true, issueId = "#241", modId = "railcraft", versionRange = "(,1.2.1]", mixins = "main.accessor.ChargeProviderImplAccessor", description = "Clears level from `ChargeProviderImpl.DISTRIBUTION#networks` on level unload")
public class Issue241 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ChargeProviderImpl.class, "DISTRIBUTION", ChargeProviderImpl.class, true);
    }

    public Issue241() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevelFromNetwork);
    }

    private void clearLevelFromNetwork(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if ((Object) ChargeProviderImpl.DISTRIBUTION instanceof ChargeProviderImplAccessor accessor) {
                accessor.getNetworks().remove(level);
            }
        }
    }
}

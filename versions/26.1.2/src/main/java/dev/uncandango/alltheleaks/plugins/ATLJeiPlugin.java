package dev.uncandango.alltheleaks.plugins;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

@JeiPlugin
public class ATLJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.parse("jei:alltheleaks");
    }

    @Override
    public void onRuntimeUnavailable() {
        NeoForge.EVENT_BUS.post(new RuntimeUnavailableEvent());
    }

    public static class RuntimeUnavailableEvent extends Event {

    }
}

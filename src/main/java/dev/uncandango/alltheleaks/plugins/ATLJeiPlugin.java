package dev.uncandango.alltheleaks.plugins;

import dev.uncandango.alltheleaks.feature.client.mods.jei.TrackRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
//? if <=1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}
//? if forge {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
*///?} else {
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;
//?}

@JeiPlugin
public class ATLJeiPlugin implements IModPlugin {
    @Override
    //? if <=1.20.1 {
    /*public ResourceLocation getPluginUid() {
        return new ResourceLocation("jei:alltheleaks");
    *///?} else if <=1.21.1 {
    /*public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("jei:alltheleaks");
    *///?} else {
    public Identifier getPluginUid() {
        return Identifier.parse("jei:alltheleaks");
    //?}
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        TrackRuntime.onAvailable(runtime);
    }

    @Override
    public void onRuntimeUnavailable() {
        TrackRuntime.onUnavailable();
        //? if forge {
        /*MinecraftForge.EVENT_BUS.post(new RuntimeUnavailableEvent());
        *///?} else {
        NeoForge.EVENT_BUS.post(new RuntimeUnavailableEvent());
        //?}
    }

    public static class RuntimeUnavailableEvent extends Event {

    }
}

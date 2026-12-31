package dev.uncandango.alltheleaks.events;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.screen.LeakScreen;
//? if forge {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//?}

// Of the mod bus
//? if <=1.20.1 {
/*@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = AllTheLeaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
*///?} else {
@EventBusSubscriber(value = Dist.CLIENT, modid = AllTheLeaks.MOD_ID)
//?}
public class ClientScreenEvents {
    /** The button Config in the list of mods */
    @SubscribeEvent
    public static void registerConfigScreen(FMLClientSetupEvent event) {
        var mod = ModList.get().getModContainerById(AllTheLeaks.MOD_ID).orElseThrow();
        //? if forge {
        /*mod.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new LeakScreen(parent)));
        *///?} else {
        mod.registerExtensionPoint(IConfigScreenFactory.class, (container, parent) -> new LeakScreen(parent));
        //?}
    }
}

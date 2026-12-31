package dev.uncandango.alltheleaks.leaktest;

import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.contents.TranslatableContents;
//? if <=1.20.1 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModList;
*///?} else {
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//?}
//? if >1.21.1
import net.minecraft.client.input.KeyEvent;

/** Uses the screen of the mod like a player does */
class ScreenSteps {
    private ScreenSteps() {
    }

    /** From the list of mods */
    static void open() {
        var minecraft = Minecraft.getInstance();
        var mod = ModList.get().getModContainerById(AllTheLeaks.MOD_ID).orElseThrow();
        //? if <=1.20.1 {
        /*var factory = ConfigScreenHandler.getScreenFactoryFor(mod.getModInfo()).orElseThrow();
        minecraft.setScreen(factory.apply(minecraft, minecraft.screen));
        *///?} else {
        var factory = IConfigScreenFactory.getForMod(mod.getModInfo()).orElseThrow();
        minecraft.setScreen(factory.createScreen(mod, minecraft.screen));
        //?}
    }

    /** @param key of the text of a button or checkbox */
    static void press(String key) {
        var screen = Minecraft.getInstance().screen;
        for (var child : screen.children()) {
            if (child instanceof AbstractButton button && button.getMessage().getContents() instanceof TranslatableContents text
                    && text.getKey().equals("alltheleaks.message." + key)) {
                if (!button.active)
                    throw new IllegalStateException(key + " can't be pressed");
                //? if <=1.21.1 {
                /*button.onPress();
                *///?} else {
                button.onPress(new KeyEvent(257, 0, 0));
                //?}
                return;
            }
        }
        throw new IllegalStateException("There is no " + key + " in " + screen);
    }

    static void shot(String name) {
        var minecraft = Minecraft.getInstance();
        //? if <=1.21.1 {
        /*Screenshot.grab(minecraft.gameDirectory, "atl-" + name + ".png", minecraft.getMainRenderTarget(), message -> {
        });
        *///?} else {
        Screenshot.grab(minecraft.gameDirectory, "atl-" + name + ".png", minecraft.getMainRenderTarget(), 1, message -> {
        });
        //?}
    }
}

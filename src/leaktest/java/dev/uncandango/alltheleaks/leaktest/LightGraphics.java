package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Graphics settings that need less memory, only while the game runs. They find the same leaks as the normal ones */
final class LightGraphics {
    private static final Path OPTIONS = Path.of("options.txt");
    // Still there at the start when the game crashed or was killed, then the current ones are not the original
    private static final Path ORIGINAL = Path.of("atltest-options.txt");

    private LightGraphics() {
    }

    /** Before the textures are loaded, so that they have no mipmaps */
    static void apply() {
        try {
            if (Files.exists(OPTIONS) && !Files.exists(ORIGINAL))
                Files.copy(OPTIONS, ORIGINAL);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // After the last time that the game saves them
        Runtime.getRuntime().addShutdownHook(new Thread(LightGraphics::restore));

        var options = Minecraft.getInstance().options;
        set(options.mipmapLevels(), 0);
        // The least that the check of the test accepts
        set(options.renderDistance(), 8);
        set(options.simulationDistance(), 8);
        set(options.framerateLimit(), 30);
        set(options.enableVsync(), false);
        set(options.entityShadows(), false);
        set(options.cloudStatus(), CloudStatus.OFF);
        //? if <26 {
        /*set(options.graphicsMode(), net.minecraft.client.GraphicsStatus.FAST);
        *///?}
        LeakTest.log("light graphics, mipmaps " + options.mipmapLevels().get());
    }

    /** OptionInstance#set tells the renderer, which does not exist yet when the mods are loaded */
    private static <T> void set(OptionInstance<T> option, T value) {
        //? if forge {
        /*net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(OptionInstance.class, option, value,
                "f_231481_"); // value
        *///?} else {
        try {
            var field = OptionInstance.class.getDeclaredField("value");
            field.setAccessible(true);
            field.set(option, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        //?}
    }

    private static void restore() {
        try {
            if (Files.exists(ORIGINAL))
                Files.move(ORIGINAL, OPTIONS, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

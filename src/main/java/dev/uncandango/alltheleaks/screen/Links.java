package dev.uncandango.alltheleaks.screen;

//? if <=1.21.1 {
/*import net.minecraft.Util;
*///?} else {
import net.minecraft.util.Util;
//?}

import java.nio.file.Path;

final class Links {
    private Links() {
    }

    static void open(Path path) {
        Util.getPlatform().openFile(path.toFile());
    }
}

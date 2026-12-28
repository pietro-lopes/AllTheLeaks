package dev.uncandango.alltheleaks;

//? if forge {
/*import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
*///?} else {
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
//?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

// Refer to dev.uncandango.alltheleaks.events for Events
@Mod(AllTheLeaks.MOD_ID)
public class AllTheLeaks {
	public static final String MOD_ID = "alltheleaks";
	public static final Logger LOGGER = LoggerFactory.getLogger("AllTheLeaks");
	public static final boolean INDEV = Boolean.getBoolean("alltheleaks.indev");
	private static final Path LOCAL = FMLPaths.GAMEDIR.get().resolve("local").resolve(MOD_ID);

	public static Path getLocal(){
		return LOCAL;
	}
}

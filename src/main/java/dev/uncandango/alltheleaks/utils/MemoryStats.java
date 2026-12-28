package dev.uncandango.alltheleaks.utils;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.api.windows.ProcessMemoryCounter;
import dev.uncandango.alltheleaks.api.windows.PsApi;
//? if <=1.21.1 {
/*import net.minecraft.Util;
*///?} else {
import net.minecraft.util.Util;
//?}
//? if <=1.20.1 {
/*import net.minecraftforge.fml.loading.FMLEnvironment;
*///?} else {
import net.neoforged.fml.loading.FMLEnvironment;
//?}
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.Platform;

import java.util.Locale;

public class MemoryStats {
    public static final boolean ENABLED;
    public static long lastUpdateTime = Util.getMillis();
    public static volatile String memoryString = "OS Used Memory: Fetching...";

    static {
        var status = false;
        //? if <=1.21.1 {
        /*if (!FMLEnvironment.dist.isDedicatedServer()) {
        *///?} else {
        if (!FMLEnvironment.getDist().isDedicatedServer()) {
        //?}
            status = Platform.get() == Platform.WINDOWS;
            if (status) {
                try {
                    PsApi.getLibrary();
                    PsApi.GetCurrentProcess();
                } catch (Throwable e) {
                    AllTheLeaks.LOGGER.error("Error while instancing PsApi: {}", e.getMessage());
                    status = false;
                }
            }
        }
        ENABLED = status;
    }

    public static String getMemoryWorkingSetSize() {
        var timeNow = Util.getMillis();
        if ((timeNow - lastUpdateTime) > 1000) {
            lastUpdateTime = timeNow;
            memoryString = String.format(Locale.ROOT, "OS Used Memory: %03dMB",
                    MemoryStats.fetchMemorySize() / 1024 / 1024);
        }
        return memoryString;
    }

    private static long fetchMemorySize() {
        try (var stack = MemoryStack.stackPush()) {
            var report = ProcessMemoryCounter.malloc(stack);
            PsApi.GetProcessMemoryInfo(PsApi.GetCurrentProcess(), report.address(), report.sizeof());
            return report.workingSetSize();
        }
    }
}

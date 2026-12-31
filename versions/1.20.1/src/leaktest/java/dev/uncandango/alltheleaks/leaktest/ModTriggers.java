package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

/** What the passes of {@link LeakTest} can't do by themselves: leaks that need special input */
final class ModTriggers {
    private ModTriggers() {
    }

    static void trigger(String modId) {
        guarded(modId, switch (modId) {
            // Makes the textures of its addons for the player and opens the screen with the powers
            case "palladium" -> () -> {
                var minecraft = Minecraft.getInstance();
                var textures = "net.threetag.palladium.client.dynamictexture.";
                var contextClass = Class.forName("net.threetag.palladium.util.context.DataContext");
                var context = contextClass.getMethod("forEntity", Entity.class).invoke(null, minecraft.player);
                var manager = Class.forName(textures + "DynamicTextureManager").getField("INSTANCE").get(null);
                var getTexture = Class.forName(textures + "DynamicTexture").getMethod("getTexture", contextClass);
                for (var texture : ((Map<?, ?>) get(manager, "byName")).values())
                    getTexture.invoke(texture, context);
                minecraft.setScreen((Screen) Class.forName("net.threetag.palladium.client.screen.power.PowersScreen")
                        .getConstructor().newInstance());
            };
            // It only counts packets of real connections. One goes to the last minute, the other to the current one
            case "connectivity" -> () -> {
                var stats = Class.forName("com.connectivity.networkstats.NetworkStatGatherer");
                var add = stats.getMethod("add", String.class, Packet.class, int.class);
                var player = Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers().get(0);
                add.invoke(null, "atltest", new HoldingPacket(player), 1000);
                stats.getMethod("saveData").invoke(null);
                add.invoke(null, "atltest", new HoldingPacket(player), 1000);
            };
            // Same as F3 + T
            case "resources" -> () -> Minecraft.getInstance().reloadResourcePacks();
            // Only logs what these mods hold now, so that a run without leaks is not one where nothing happened
            case "held" -> () -> {
                logHeld("palladium", () -> {
                    var transformed = Class.forName(
                            "net.threetag.palladium.client.dynamictexture.transformer.TransformedTexture");
                    var textures = field(TextureManager.class, "byPath").get(Minecraft.getInstance().getTextureManager());
                    return ((Map<?, ?>) textures).values().stream().filter(transformed::isInstance).count();
                });
                var screen = Minecraft.getInstance().screen;
                if (screen != null && screen.getClass().getSimpleName().equals("PowersScreen"))
                    logHeld("palladium", () -> "screen with " + ((Collection<?>) get(screen, "tabs")).size() + " tabs");
                var fauna = "net.magister.liberanimalium.render.";
                logHeld("faunaengine", () -> field(Class.forName(fauna + "FaunaRenderer"), "memoEntity").get(null));
                logHeld("faunaengine", () -> field(Class.forName(fauna + "layer.StuckArrowLayer"), "shown").get(null));
                logHeld("faunaengine", () -> {
                    var levels = new StringBuilder("batches");
                    var batches = (Map<?, ?>) field(Class.forName(fauna + "gpu.GpuParticles"), "BATCHES").get(null);
                    for (var batch : batches.values())
                        levels.append(' ').append(identity(get(batch, "level")));
                    return levels;
                });
                logHeld("apoli", () -> {
                    var players = (Collection<?>) field(Class.forName(
                            "io.github.edwinmindcraft.apoli.common.power.ModifyPlayerSpawnPower"), "PLAYERS_TO_RESPAWN").get(null);
                    return "players " + players.stream().map(ModTriggers::identity).toList();
                });
                for (var map : new String[]{"areaObjects", "enteredAreas"})
                    logHeld("areas", () -> {
                        var areas = Class.forName("com.serilum.areas_common_forge.data.AreaVariables").getField(map).get(null);
                        return map + " " + (areas instanceof Map<?, ?> levels
                                ? levels.keySet().stream().map(ModTriggers::identity).toList()
                                : ((Collection<?>) areas).size());
                    });
                for (var map : new String[]{"ENTITY_MAP", "ENTITY_MAP2"})
                    logHeld("cardinal", () -> {
                        var entities = (Map<?, ?>) Class.forName("net.jaijorlon.cardinal.util.GCUtil").getField(map).get(null);
                        return map + " " + entities.size() + ", of the client "
                                + entities.values().stream().filter(entity -> ((Entity) entity).level().isClientSide()).count();
                    });
            };
            default -> throw new IllegalArgumentException("no trigger for " + modId);
        });
    }

    private static void logHeld(String modId, Held held) {
        if (!ModList.get().isLoaded(modId))
            return;
        try {
            var value = held.get();
            LeakTest.log("HELD " + modId + " " + (value instanceof Entity ? identity(value) : value));
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED held " + modId, e);
        }
    }

    private static String identity(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(value));
    }

    private static void guarded(String modId, Trigger trigger) {
        if (!modId.equals("held") && !modId.equals("resources") && !ModList.get().isLoaded(modId))
            return;
        try {
            trigger.run();
            LeakTest.log("TRIGGERED " + modId);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED trigger " + modId, e);
        }
    }

    private static Object get(Object object, String name) throws ReflectiveOperationException {
        return field(object.getClass(), name).get(object);
    }

    private static Field field(Class<?> clazz, String name) throws ReflectiveOperationException {
        for (var current = clazz; current != null; current = current.getSuperclass()) {
            try {
                var field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // In a super class
            }
        }
        throw new NoSuchFieldException(clazz.getName() + "." + name);
    }

    /** Like the packets of mods that keep the object they were made from */
    private record HoldingPacket(Entity entity) implements Packet<PacketListener> {
        @Override
        public void write(FriendlyByteBuf buffer) {
        }

        @Override
        public void handle(PacketListener listener) {
        }
    }

    private interface Held {
        Object get() throws ReflectiveOperationException;
    }

    private interface Trigger {
        void run() throws ReflectiveOperationException;
    }
}

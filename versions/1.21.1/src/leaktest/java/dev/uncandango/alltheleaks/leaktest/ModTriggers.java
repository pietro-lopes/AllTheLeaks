package dev.uncandango.alltheleaks.leaktest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.function.Consumer;

/** What the passes of {@link LeakTest} can't do by themselves: a second player, and leaks that need special input */
final class ModTriggers {
    private static final String BOT = "AtlBot";
    private static final CommonListenerCookie COOKIE = CommonListenerCookie.createInitial(
            new GameProfile(UUIDUtil.createOfflinePlayerUUID(BOT), BOT), false);

    private static final Consumer<RenderPlayerEvent.Post> RENDER_LISTENER = ModTriggers::onRenderPlayer;
    private static final Consumer<ClientTickEvent.Post> OVERLAY_LISTENER = ModTriggers::logOverlayMessage;
    private static Component overlayMessage;
    private static boolean botRendered;

    private ModTriggers() {
    }

    private static void onRenderPlayer(RenderPlayerEvent.Post event) {
        if (!botRendered && event.getEntity().getGameProfile().getName().equals(BOT)) {
            botRendered = true;
            LeakTest.log("BOT rendered");
        }
    }

    /** What is shown above the hotbar, such as why something can't be used. It is not in the log of the game */
    private static void logOverlayMessage(ClientTickEvent.Post event) {
        try {
            var message = (Component) get(Minecraft.getInstance().gui, "overlayMessageString");
            if (message != null && message != overlayMessage)
                LeakTest.log("OVERLAY " + message.getString());
            overlayMessage = message;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A player without a client, the same as in game tests. The client sees it as any other remote player */
    static void botJoin() {
        botRendered = false;
        NeoForge.EVENT_BUS.unregister(RENDER_LISTENER);
        NeoForge.EVENT_BUS.addListener(RENDER_LISTENER);
        NeoForge.EVENT_BUS.unregister(OVERLAY_LISTENER);
        NeoForge.EVENT_BUS.addListener(OVERLAY_LISTENER);
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> {
            var host = server.getPlayerList().getPlayers().getFirst();
            var bot = new ServerPlayer(server, host.serverLevel(), COOKIE.gameProfile(), COOKIE.clientInformation());
            var connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            // Without it, a mod that sends its own packets during the login stops it
            NetworkRegistry.configureMockConnection(connection);
            server.getPlayerList().placeNewPlayer(connection, bot, COOKIE);
            // The host looks at it, so that it is rendered
            host.teleportTo(host.serverLevel(), host.getX(), host.getY(), host.getZ(), 0, 0);
            bot.teleportTo(host.serverLevel(), host.getX(), host.getY(), host.getZ() + 3, 180, 0);
            LeakTest.log("BOT joined");
            guarded("diorama", () -> {
                // What its client sends when it has the mod
                var listening = Class.forName("dev.diorama.share.OperatorWaypoints").getDeclaredMethod("listening",
                        ServerPlayer.class);
                listening.setAccessible(true);
                listening.invoke(null, bot);
            });
            // What it does when the player uses its items or vehicles
            guarded("mts", () -> Class.forName("mcinterface1211.WrapperPlayer").getMethod("getWrapperFor", Player.class)
                    .invoke(null, bot));
            guarded("sophisticatedbackpacks", () -> {
                if (!ModList.get().isLoaded("accessories"))
                    return;
                var backpack = new ItemStack(BuiltInRegistries.ITEM.get(
                        ResourceLocation.parse("sophisticatedbackpacks:backpack")));
                // Nothing happens when it still wears the one of an earlier run
                AccessoriesCapability.get(bot).attemptToEquipAccessory(backpack);
                var worn = AccessoriesCapability.get(bot).getAllEquipped();
                LeakTest.log("worn accessories " + worn.size());
                for (var entry : worn) {
                    // Only a backpack that was used before is cached
                    setStorageId(entry.stack());
                    Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper").getMethod(
                            "fromStack", ItemStack.class).invoke(null, entry.stack());
                }
            });
        });
    }

    @SuppressWarnings("unchecked")
    private static void setStorageId(ItemStack stack) {
        var type = (DataComponentType<UUID>) BuiltInRegistries.DATA_COMPONENT_TYPE.getOrThrow(ResourceKey.create(
                Registries.DATA_COMPONENT_TYPE, ResourceLocation.parse("sophisticatedcore:storage_uuid")));
        stack.set(type, UUID.randomUUID());
    }

    static void botLeave() {
        if (!botRendered)
            LeakTest.log("BOT WAS NEVER RENDERED");
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> {
            var bot = server.getPlayerList().getPlayerByName(BOT);
            if (bot == null) {
                LeakTest.log("BOT IS MISSING");
                return;
            }
            // The same as when its connection is lost, some mods only clean up when the connection closes
            var connection = bot.connection.getConnection();
            connection.disconnect(Component.literal("bot leave"));
            connection.handleDisconnection();
            if (server.getPlayerList().getPlayerByName(BOT) != null)
                LeakTest.log("BOT IS STILL HERE");
            LeakTest.log("BOT left");
        });
    }

    static void trigger(String modId) {
        guarded(modId, switch (modId) {
            // Set while the key to pause the recipe cycling is held in a screen
            case "jei" -> () -> {
                var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
                var controller = get(get(get(runtime, "guiRuntime"), "bookmarkOverlay"), "previewTooltipController");
                field(controller, "lastScreen").set(controller, new InventoryScreen(Minecraft.getInstance().player));
            };
            // A step sound with a delay, which some blocks have
            case "presencefootsteps" -> () -> {
                var mod = Class.forName("eu.ha3.presencefootsteps.PresenceFootsteps").getMethod("getInstance").invoke(
                        null);
                var player = get(get(get(get(mod, "engine"), "isolator"), "acoustics"), "soundPlayer");
                var optionsClass = Class.forName("eu.ha3.presencefootsteps.sound.Options");
                var options = Proxy.newProxyInstance(optionsClass.getClassLoader(), new Class<?>[]{optionsClass},
                        (proxy, method, args) -> switch (method.getName()) {
                            case "containsKey" -> ((String) args[0]).startsWith("delay_");
                            case "get" -> args[0].equals("delay_max") ? 200F : 100F;
                            case "getOrDefault" -> args[1];
                            default -> null;
                        });
                player.getClass().getMethod("playSound", LivingEntity.class, String.class, float.class, float.class,
                        optionsClass).invoke(player, Minecraft.getInstance().player, "block.stone.step", 0F, 1F,
                                options);
            };
            // Hits the closest entity, the player and the target of the last hit are kept
            case "hephaestus_tools" -> () -> {
                var minecraft = Minecraft.getInstance();
                var player = minecraft.player;
                var target = minecraft.level.getEntities(player, player.getBoundingBox().inflate(8),
                        entity -> entity instanceof LivingEntity).getFirst();
                minecraft.gameMode.attack(player, target);
            };
            // The player that it uses to measure the temperature of a position
            case "cold_sweat" -> () -> {
                var getDummyPlayer = Class.forName("com.momosoftworks.coldsweat.util.world.WorldHelper").getMethod(
                        "getDummyPlayer", Level.class);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> getDummyPlayer.invoke(null, server.overworld())));
            };
            // The same calls as when a corpse and armor are drawn, and as when the screen to create a world is opened
            case "remains" -> () -> {
                var minecraft = Minecraft.getInstance();
                var client = "dev.jonas.remains.client.";
                Class.forName(client + "MobLook").getMethod("puppet", Object.class, Level.class, String.class,
                        CompoundTag.class).invoke(null, BOT, minecraft.level, "minecraft:pig", new CompoundTag());
                var wearer = Class.forName(client + "ArmourLayers").getDeclaredMethod("wearer", ItemStack.class,
                        EquipmentSlot.class);
                wearer.setAccessible(true);
                wearer.invoke(null, new ItemStack(Items.IRON_CHESTPLATE), EquipmentSlot.CHEST);
                CreateWorldScreen.openFresh(minecraft, null);
            };
            // Opens the map, the waypoint world is set when a block is under the mouse
            case "xaeroworldmap" -> () -> {
                for (var mapping : Minecraft.getInstance().options.keyMappings) {
                    if (mapping.getName().equals("gui.xaero_open_map"))
                        KeyMapping.click(mapping.getKey());
                }
            };
            // Assembles the augmenter close to the player with a click. Without one, the portal of its augment, which the
            // player walks into
            case "oritech" -> () -> {
                var minecraft = Minecraft.getInstance();
                var augmenter = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("oritech:augment_application_block"));
                for (var pos : BlockPos.withinManhattan(minecraft.player.blockPosition(), 4, 1, 4)) {
                    if (minecraft.level.getBlockState(pos).is(augmenter)) {
                        minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND,
                                new BlockHitResult(pos.getCenter(), Direction.SOUTH, pos.immutable(), false));
                        return;
                    }
                }
                var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("oritech:portal_entity"));
                var target = Class.forName("rearth.oritech.util.PortalEntity").getField("target");
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var host = server.getPlayerList().getPlayers().getFirst();
                    var portal = type.create(host.serverLevel());
                    target.set(portal, GlobalPos.of(host.serverLevel().dimension(), host.blockPosition()));
                    portal.setPos(host.position());
                    host.serverLevel().addFreshEntity(portal);
                }));
            };
            default -> throw new IllegalArgumentException("no trigger for " + modId);
        });
    }

    private interface Trigger {
        void run() throws ReflectiveOperationException;
    }

    private static void guarded(String modId, Trigger trigger) {
        if (!ModList.get().isLoaded(modId))
            return;
        try {
            trigger.run();
            LeakTest.log("TRIGGERED " + modId);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED trigger " + modId, e);
        }
    }

    private static Object get(Object object, String name) throws ReflectiveOperationException {
        return field(object, name).get(object);
    }

    private static Field field(Object object, String name) throws NoSuchFieldException {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            for (var field : clazz.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        throw new NoSuchFieldException(object.getClass() + " " + name);
    }
}

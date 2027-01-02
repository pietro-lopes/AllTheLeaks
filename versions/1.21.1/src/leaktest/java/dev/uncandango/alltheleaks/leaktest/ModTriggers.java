package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.Vec3;
import java.util.stream.Collectors;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Collection;
import java.lang.reflect.Method;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import com.google.common.cache.Cache;
import com.mojang.authlib.GameProfile;
import dev.uncandango.alltheleaks.leaktest.mixin.EntityRenderDispatcherAccessor;
import io.netty.channel.embedded.EmbeddedChannel;
import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.LockSupport;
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

    private static final List<Mob> CITIZENS = new ArrayList<>();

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

    @SuppressWarnings("unchecked")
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
                var options = Proxy.newProxyInstance(optionsClass.getClassLoader(), new Class<?>[] { optionsClass },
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
                // The mod reads the old player during a respawn. Here it is always the last one that is read
                var getCap = Class
                        .forName("com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager")
                        .getMethod("getTemperatureCap", Entity.class);
                NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerEvent.Clone event) -> guarded(modId, () -> {
                    getCap.invoke(null, event.getEntity());
                    getCap.invoke(null, event.getOriginal());
                }));
            };
            // Logs the players it holds, and adds the one of the client. It is there on a server, or with Ars Affinity
            // Fix,
            // which has other keys for the client too
            case "ars_affinity" -> () -> {
                var player = Minecraft.getInstance().player;
                var cache = (Map<UUID, Object>) staticField(
                        "com.github.ars_affinity.capability.PlayerAffinityDataProvider", "playerDataCache").get(null);
                for (var data : cache.values())
                    LeakTest.log("HELD ars_affinity " + identity(get(data, "player")));
                LeakTest.log("HELD ars_affinity, now " + identity(player) + " and " + Minecraft.getInstance()
                        .getSingleplayerServer().getPlayerList().getPlayers().stream().map(ModTriggers::identity)
                        .toList());
                var key = new UUID(0, player.getUUID().getLeastSignificantBits());
                if (!cache.containsKey(key)) {
                    var data = Class.forName("com.github.ars_affinity.capability.PlayerAffinityData").getConstructor()
                            .newInstance();
                    data.getClass().getMethod("setPlayer", Player.class).invoke(data, player);
                    cache.put(key, data);
                }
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
            // Assembles the augmenter close to the player with a click. Without one, the portal of its augment, which
            // the
            // player walks into
            case "oritech" -> () -> {
                var minecraft = Minecraft.getInstance();
                var augmenter = BuiltInRegistries.BLOCK
                        .get(ResourceLocation.parse("oritech:augment_application_block"));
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
            // Assembles the mechanical bearings close to the player. Without one, opens the Ponder scenes of the
            // redstone
            // link, their levels are kept by the networks of Create and its addons
            case "create" -> () -> {
                var minecraft = Minecraft.getInstance();
                var bearing = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:mechanical_bearing"));
                for (var pos : BlockPos.withinManhattan(minecraft.player.blockPosition(), 4, 1, 4)) {
                    if (minecraft.level.getBlockState(pos).is(bearing)) {
                        var target = pos.immutable();
                        var server = minecraft.getSingleplayerServer();
                        server.execute(() -> guarded(modId, () -> {
                            var level = server.getPlayerList().getPlayers().getFirst().serverLevel();
                            var blockEntity = level.getBlockEntity(target);
                            blockEntity.getClass().getMethod("assemble").invoke(blockEntity);
                            LeakTest.log("bearing moves " + get(blockEntity, "movedContraption") + ", error "
                                    + get(blockEntity, "lastException"));
                        }));
                        return;
                    }
                }
                minecraft
                        .setScreen((Screen) Class.forName("net.createmod.ponder.foundation.ui.PonderUI").getMethod("of",
                                ResourceLocation.class).invoke(null, ResourceLocation.parse("create:redstone_link")));
            };
            // Opens the inventory and moves nothing, but the mod remembers the menu like for a click
            // A sound that is bound to the player and ends by itself
            case "tacz_mechanics" -> () -> {
                var minecraft = Minecraft.getInstance();
                minecraft.getSoundManager().play(new EntityBoundSoundInstance(SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS, 1F, 1F, minecraft.player, 0L));
            };
            // What the crawlers remember of a player that they hunted. Without an AI they do not forget it by
            // themselves
            case "evilcrawler" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    var crawlers = (List<?>) Class.forName("com.ir3dn4x.evilcrawler.entity.EvilCrawler")
                            .getMethod("all", Level.class).invoke(null, player.level());
                    for (var crawler : crawlers) {
                        for (var name : List.of("hunted", "closing", "grudge"))
                            field(crawler, name).set(crawler, player);
                    }
                    LeakTest.log("crawlers: " + crawlers.size());
                }));
            };
            // The level in the cache of the scripts, and an NPC that says something
            case "customnpcs_level" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded("customnpcs_level", () -> {
                    var api = Class.forName("noppes.npcs.api.NpcAPI");
                    api.getMethod("getIWorld", ServerLevel.class).invoke(api.getMethod("Instance").invoke(null),
                            server.overworld());
                    for (var entity : server.overworld().getAllEntities()) {
                        if (entity.getClass().getName().equals("noppes.npcs.entity.EntityCustomNpc"))
                            LeakTest.log(
                                    "NPC speaks as " + entity.getClass().getMethod("getFakeChatPlayer").invoke(entity));
                    }
                }));
            };
            // Like when a schematic is in the hand that was already placed
            case "create_schematic" -> () -> {
                var level = Minecraft.getInstance().level;
                var schematics = "com.simibubi.create.content.schematics.";
                var schematic = Class.forName("net.createmod.catnip.levelWrappers.SchematicLevel");
                var handler = Class.forName("com.simibubi.create.CreateClient").getField("SCHEMATIC_HANDLER").get(null);
                var renderers = handler.getClass().getDeclaredField("renderers");
                renderers.setAccessible(true);
                ((Object[]) renderers.get(handler))[0] = Class.forName(schematics + "client.SchematicRenderer")
                        .getConstructor(schematic)
                        .newInstance(schematic.getConstructor(Level.class).newInstance(level));
            };
            // The same call as when a storage boat or minecart is drawn in a slot
            case "sophisticatedstorageinmotion" -> () -> {
                var client = "net.p3pp3rf1y.sophisticatedstorageinmotion.client.";
                var getMovingStorage = Class.forName(client + "MovingStorageItemRenderer").getDeclaredMethod(
                        "getMovingStorage", Minecraft.class);
                getMovingStorage.setAccessible(true);
                for (var name : List.of("storage_boat", "storage_minecart")) {
                    var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(
                            "sophisticatedstorageinmotion", name));
                    getMovingStorage.invoke(IClientItemExtensions.of(item).getCustomRenderer(),
                            Minecraft.getInstance());
                }
            };
            // A chestplate with an augment, and how many players of the client have one in the cache
            case "mysticalagriculture" -> () -> {
                var registry = Class.forName("com.blakebr0.mysticalagriculture.registry.AugmentRegistry");
                var augment = registry.getMethod("getAugmentById", ResourceLocation.class).invoke(
                        registry.getMethod("getInstance").invoke(null),
                        ResourceLocation.parse("mysticalagriculture:health_boost_i"));
                var chestplate = new ItemStack(
                        BuiltInRegistries.ITEM.get(ResourceLocation.parse("mysticalagriculture:inferium_chestplate")));
                Class.forName("com.blakebr0.mysticalagriculture.api.util.AugmentUtils").getMethod("addAugment",
                        ItemStack.class, Class.forName("com.blakebr0.mysticalagriculture.api.tinkering.Augment"),
                        int.class).invoke(null, chestplate, augment, 0);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> server.getPlayerList().getPlayers().forEach(player -> player.setItemSlot(
                        EquipmentSlot.CHEST, chestplate.copy())));
                var abilities = Class.forName("com.blakebr0.mysticalagriculture.handler.AugmentHandler")
                        .getDeclaredField(
                                "ABILITY_CACHE");
                abilities.setAccessible(true);
                var cache = (Map<?, ?>) get(abilities.get(null), "cache");
                LeakTest.log("augments " + cache.values().stream().map(players -> ((Map<?, ?>) players).keySet())
                        .toList());
            };
            // What the guide reads
            case "woot_revived" -> () -> {
                var entities = (Map<?, ?>) Class.forName("wootrevived.woot.events.client.GuideCacheLivingEntities")
                        .getMethod("getLivingEntities").invoke(null);
                LeakTest.log(
                        "guide has " + entities.size() + " mobs, of this level " + entities.values().stream().filter(
                                entity -> ((Entity) entity).level() == Minecraft.getInstance().level).count());
            };
            // Opens a chest, only on the client
            case "unium" -> () -> {
                // Like the chunk builder threads of Embeddium and Sodium, which hold the level and stop with it
                class Builder extends Thread {
                    private final ClientLevel level = Minecraft.getInstance().level;

                    @Override
                    public void run() {
                        level.getBiome(BlockPos.ZERO);
                    }
                }
                var builder = new Builder();
                builder.start();
                try {
                    builder.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            };
            case "lightmanscurrency_chest" -> () -> {
                var inventory = Minecraft.getInstance().player.getInventory();
                Minecraft.getInstance().setScreen(new ContainerScreen(ChestMenu.threeRows(0, inventory), inventory,
                        Component.literal("Chest")));
            };
            // The buttons that the inventory and a chest have made last, null after a respawn until they are opened
            // again
            case "lightmanscurrency" -> () -> {
                var buttons = "io.github.lightman314.lightmanscurrency.client.gui.widget.button.";
                for (var name : List.of("ChestCoinCollectButton", "inventory.EjectionMenuButton",
                        "inventory.NotificationButton", "inventory.TeamManagerButton")) {
                    var field = Class.forName(buttons + name).getDeclaredField("lastButton");
                    field.setAccessible(true);
                    LeakTest.log("last button " + field.get(null));
                }
            };
            // It is set again with every frame
            case "connectiblechains" -> () -> {
                var field = Class.forName("com.evandev.connectiblechains.client.ChainWobble")
                        .getDeclaredField("trackedPlayer");
                field.setAccessible(true);
                LeakTest.log("chain player " + field.get(null));
            };
            // The bank of the client, which has to keep its accounts
            case "sweconm" -> () -> {
                var economy = Class.forName("com.alaharranhonor.sweconm.client.economy.ClientEconomy").getMethod("get")
                        .invoke(null);
                var bank = getter(economy, "getBank");
                LeakTest.log("bank " + System.identityHashCode(bank) + " of this level: " + (get(bank,
                        "level") == Minecraft.getInstance().level) + ", account " + System.identityHashCode(
                                getter(economy, "getAccount")));
            };
            // Shows or hides the minimap like its key, it keeps the level of the last time that it was drawn
            case "xaerominimap" -> () -> {
                var toggle = Class.forName("xaero.hud.minimap.controls.key.function.ToggleMapFunction");
                var constructor = toggle.getDeclaredConstructor();
                constructor.setAccessible(true);
                toggle.getMethod("onPress").invoke(constructor.newInstance());
            };
            // It remembers the player when another slot is selected
            case "ntgl" -> () -> {
                var inventory = Minecraft.getInstance().player.getInventory();
                inventory.selected = (inventory.selected + 1) % 9;
            };
            // Only logs how many chunks the paths still keep and how many of them are not in the level anymore
            case "citadel_held", "uranus_held" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    for (var level : server.getAllLevels()) {
                        for (var entity : level.getAllEntities()) {
                            if (!EntityType.getKey(entity.getType()).toString().equals(pathMob(modId)))
                                continue;
                            var result = get(((Mob) entity).getNavigation(), "pathResult");
                            if (result == null) {
                                LeakTest.log("citadel held: no path");
                                continue;
                            }
                            var chunks = Arrays.stream((LevelChunk[][]) get(get(get(result, "job"), "world"),
                                    "chunkArray")).flatMap(Arrays::stream).filter(Objects::nonNull).toList();
                            var loaded = chunks.stream().map(LevelChunk::getPos)
                                    .filter(pos -> level.getChunkSource().getChunkNow(pos.x, pos.z) != null)
                                    .toList();
                            LeakTest.log("citadel held: " + chunks.size() + " chunks, unloaded "
                                    + (chunks.size() - loaded.size()));
                            // The game keeps the chunks around these, the search finds no leak then
                            for (var pos : loaded) {
                                LeakTest.log("citadel still loaded: " + pos + " " + level.getChunkSource()
                                        .getChunkDebugData(pos) + " mob at " + entity.chunkPosition());
                            }
                        }
                    }
                }));
            };
            // The mobs calculate a path and then stand still in the middle of it
            case "citadel", "uranus" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var level = server.getPlayerList().getPlayers().getFirst().serverLevel();
                    for (var entity : level.getAllEntities()) {
                        if (!(entity instanceof Mob mob) || !EntityType.getKey(entity.getType()).toString()
                                .equals(pathMob(modId)))
                            continue;
                        var navigation = mob.getNavigation();
                        navigation.stop();
                        navigation.moveTo(mob.getX() + 70, mob.getY(), mob.getZ(), 1);
                        var result = get(navigation, "pathResult");
                        try {
                            if (get(result, "pathCalculation") instanceof Future<?> calculation)
                                calculation.get(5, TimeUnit.SECONDS);
                        } catch (InterruptedException | ExecutionException | TimeoutException e) {
                            throw new IllegalStateException(e);
                        }
                        navigation.tick();
                        if (get(navigation, "pathResult") == null)
                            throw new IllegalStateException("The path is finished already");
                        mob.setNoAi(true);
                        // Far away from its path, the game keeps the chunks around a loaded one. A teleport would stop
                        // it
                        mob.setPos(mob.getX() + 2000, mob.getY(), mob.getZ());
                        LeakTest.log("citadel keeps " + chunksOfPath(get(result, "job")) + " chunks");
                    }
                }));
            };
            // What a right click on a block does while the player can guard
            case "epicfight" -> () -> {
                var fakeLevel = Class.forName("yesman.epicfight.client.world.util.FakeLevel");
                var minecraft = Minecraft.getInstance();
                fakeLevel.getMethod("getFakeLevel", ClientLevel.class).invoke(null, minecraft.level);
                fakeLevel.getMethod("getFakePlayer", GameProfile.class).invoke(null, minecraft.player.getGameProfile());
            };
            // The quests that the server sends. The glow of entities needs nothing, the server updates it for all
            // players
            case "townstead" -> () -> {
                var payload = Class.forName("com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload");
                Class.forName("com.aetherianartificer.townstead.client.story.StoryClient").getMethod("setQuests",
                        payload).invoke(null, payload.getConstructor(List.class).newInstance(List.of()));
            };
            // The villager that stands in for players without data of their own
            case "mca" -> () -> Class.forName("net.conczin.mca.MCAClient").getMethod("resolveVillager", Entity.class)
                    .invoke(null, Minecraft.getInstance().player);
            // Logs for two minutes if the mod is connecting to Discord and if it has a server, also after leaving
            case "discord_chat_mod" -> () -> {
                var mod = Class.forName("com.denisnumb.discord_chat_mod.DiscordChatMod");
                var connecting = mod.getDeclaredField("discordConnecting");
                connecting.setAccessible(true);
                var server = mod.getField("server");
                var watcher = new Thread(() -> guarded("discord_chat_mod", () -> {
                    for (var i = 0; i < 60; i++) {
                        LeakTest.log("DISCORD connecting " + connecting.get(null) + ", server " + identity(server.get(
                                null)));
                        LockSupport.parkNanos(2_000_000_000L);
                    }
                }), "Leak test Discord");
                watcher.setDaemon(true);
                watcher.start();
            };
            // All Ponder scenes of these mods, the last one stays open until the step "close"
            case "roboleg", "tfmg" -> () -> ponder(modId);
            // Only logs how many levels of old Ponder scenes these mods still have
            case "ponder_held" -> () -> {
                for (var name : List.of("dev.moddew.roboleg.ModuleNetwork#LOADED",
                        "dev.moddew.roboleg.HoseNetwork#FLUIDS",
                        "com.drmangotea.tfmg.content.electricity.base.ElectricNetworkManager#networks")) {
                    var map = Class.forName(name.split("#")[0]).getDeclaredField(name.split("#")[1]);
                    map.setAccessible(true);
                    var levels = ((Map<?, ?>) map.get(null)).keySet().stream().collect(Collectors.groupingBy(
                            level -> level.getClass().getSimpleName(), Collectors.counting()));
                    LeakTest.log("HELD " + name + " " + levels);
                }
            };
            // A shield of the client, as if one was near the player
            case "shieldgrid" -> () -> {
                var player = Minecraft.getInstance().player;
                var type = Class.forName("com.munur35.modum.block.entity.KalkanBlockEntity");
                var markActive = Class.forName("com.munur35.modum.shield.ShieldRegistry").getMethod("markActive",
                        Level.class, BlockPos.class, Vec3.class, int.class, boolean.class, type);
                for (var block : BuiltInRegistries.BLOCK) {
                    if (!(block instanceof EntityBlock entityBlock) || !BuiltInRegistries.BLOCK.getKey(block)
                            .getNamespace().equals(modId))
                        continue;
                    var shield = entityBlock.newBlockEntity(player.blockPosition(), block.defaultBlockState());
                    if (type.isInstance(shield)) {
                        shield.setLevel(player.level());
                        markActive.invoke(null, player.level(), player.blockPosition(), player.position(), 5, false,
                                shield);
                        LeakTest.log("SHIELD of " + block);
                        return;
                    }
                }
                throw new IllegalStateException("No block has a shield");
            };
            // What the tooltip of its items asks for
            case "cigarettes" -> () -> {
                var item = BuiltInRegistries.ITEM.stream().filter(each -> BuiltInRegistries.ITEM.getKey(each)
                        .getNamespace().equals(modId)).findFirst().orElseThrow();
                Class.forName("ru.cigarettes.client.screen.RecipeScreen").getMethod("hasInfo", ItemStack.class,
                        ClientLevel.class).invoke(null, new ItemStack(item), Minecraft.getInstance().level);
            };
            // A book with buttons of entities from Citadel. Open until the step "close"
            case "citadel_book" -> () -> Minecraft.getInstance().setScreen((Screen) Class.forName(
                    "com.github.alexthe666.alexsmobs.client.gui.GUIAnimalDictionary").getConstructor(ItemStack.class)
                    .newInstance(new ItemStack(Items.BOOK)));
            // Its farms use this player for the loot of mobs
            case "easy_mob_farm" -> () -> {
                var getFakePlayer = Class.forName("de.markusbordihn.easymobfarm.loot.LootManager").getDeclaredMethod(
                        "getFakePlayer", ServerLevel.class, BlockPos.class);
                getFakePlayer.setAccessible(true);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> getFakePlayer.invoke(null, server.overworld(),
                        BlockPos.ZERO)));
            };
            // Open until the step "close"
            case "antos" -> () -> Minecraft.getInstance().setScreen((Screen) Class.forName(
                    "com.craisinlord.antos.content.client.screen.ComputerScreen").getConstructor().newInstance());
            case "antos_archive" -> () -> {
                var level = staticField("com.craisinlord.antos.content.client.screen.ComputerScreen",
                        "archivePreviewLevel");
                level.set(null, Minecraft.getInstance().level);
            };
            // A punch in the client
            case "thematic" -> () -> {
                var facts = Class.forName("bond.thematic.api.content.ability.event.HookFacts");
                facts.getMethod("swingBegan", Player.class).invoke(null, Minecraft.getInstance().player);
                facts.getMethod("swingEnded").invoke(null);
            };
            // The sound of flying fast
            case "viltrumiteflight" -> () -> {
                var minecraft = Minecraft.getInstance();
                var sound = (SoundInstance) Class.forName(
                        "dev.baranhan.viltrumiteflight.client.sound.FlightWindSoundInstance").getConstructors()[0]
                        .newInstance(minecraft.player, SoundEvents.ELYTRA_FLYING);
                staticField("dev.baranhan.viltrumiteflight.client.FlightInputHandler", "windSound").set(null, sound);
                minecraft.getSoundManager().play(sound);
            };
            // Like pressing a key with a jetpack on, once in the client and once in the server
            case "simplyjetpacks" -> () -> {
                var update = Class.forName("tomson124.simplyjetpacks.handlers.CommonJetpackHandler").getMethod("update",
                        Player.class, boolean.class, boolean.class, boolean.class, boolean.class, boolean.class,
                        boolean.class, boolean.class);
                var minecraft = Minecraft.getInstance();
                update.invoke(null, minecraft.player, false, true, false, false, false, false, false);
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> update.invoke(null,
                        server.getPlayerList().getPlayers().getFirst(), false, true, false, false, false, false,
                        false)));
            };
            // What the screens of the mod look up
            case "forestry" -> () -> {
                var minecraft = Minecraft.getInstance();
                var api = Class.forName("forestry.api.IForestryApi");
                var genetics = api.getMethod("getGeneticManager").invoke(api.getField("INSTANCE").get(null));
                var types = (Collection<?>) method(genetics, "getSpeciesTypes").invoke(genetics);
                var manager = Class.forName("forestry.core.engine.genetics.root.BreedingTrackerManager").getField(
                        "INSTANCE").get(null);
                for (var type : types)
                    method(manager, "getTracker").invoke(manager, type, minecraft.level,
                            minecraft.player.getGameProfile());
                LeakTest.log("forestry trackers " + types.size());
            };
            // The weather of a Pokemon next to the player
            case "livelierpokemon" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    var level = player.serverLevel();
                    for (var entity : level.getAllEntities()) {
                        if (!EntityType.getKey(entity.getType()).toString().equals("cobblemon:pokemon"))
                            continue;
                        var weathers = "necro.livelier.pokemon.common.weather.";
                        var weather = Class.forName(weathers + "weathers.Sandstorm").getConstructors()[0].newInstance(
                                entity, player.blockPosition(), level, 16, 600);
                        method(Class.forName(weathers + "WeatherManager"), "addWeather").invoke(null, weather);
                        LeakTest.log("weather players " + get(weather, "players"));
                        return;
                    }
                    throw new IllegalStateException("No Pokemon");
                }));
            };
            // An event with the player, like the ones that data packs listen to
            case "cobblemon" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().getFirst();
                    var type = Class.forName("com.cobblemon.mod.common.api.molang.ObjectValue");
                    var value = Arrays.stream(type.getConstructors()).filter(each -> each.getParameterCount() == 5)
                            .findFirst().orElseThrow().newInstance(player, null, null, 6, null);
                    var callbacks = Class.forName("com.cobblemon.mod.common.CobblemonCallbacks").getField("INSTANCE")
                            .get(
                                    null);
                    var event = ResourceLocation.fromNamespaceAndPath("atltest", "event");
                    for (var field : callbacks.getClass().getDeclaredFields()) {
                        if (field.getType() != HashMap.class)
                            continue;
                        field.setAccessible(true);
                        @SuppressWarnings("unchecked")
                        var map = (Map<Object, Object>) field.get(callbacks);
                        map.put(event, new ArrayList<>());
                    }
                    method(callbacks, "run").invoke(callbacks, event, Map.of("atl_player", value), Map.of(), null);
                }));
            };
            // A child that visits a hut keeps its last path. Without a colony it would be removed, so it is not in the
            // level
            case "minecolonies" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    CITIZENS.clear();
                    var level = server.getPlayerList().getPlayers().getFirst().serverLevel();
                    visitHut(level, false);
                    visitHut(level, true);
                }));
            };
            // The same lookup that ParCool does next to a wall
            case "parcoolxsable" -> () -> {
                var lookup = Class.forName("dev.parcoolxsable.ship.Ships").getMethod("frameFor", LivingEntity.class);
                var minecraft = Minecraft.getInstance();
                lookup.invoke(null, minecraft.player);
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> guarded(modId,
                        () -> lookup.invoke(null, server.getPlayerList().getPlayers().getFirst())));
            };
            case "tidypockets" -> () -> {
                var minecraft = Minecraft.getInstance();
                minecraft.setScreen(new InventoryScreen(minecraft.player));
                var animations = Class.forName("io.github.profetgit.tidypockets.anim.FlyAnims");
                animations.getMethod("begin", AbstractContainerMenu.class).invoke(null, minecraft.player.containerMenu);
                animations.getMethod("end", AbstractContainerMenu.class).invoke(null, minecraft.player.containerMenu);
            };
            // The same as when a shrink ray is held
            case "pocket" -> () -> Class.forName("com.misterblusky9.pocket.compression.EntityCompressionTargeting")
                    .getMethod("find", Player.class, double.class).invoke(null, Minecraft.getInstance().player, 16D);
            // Two docking connectors only pair on moving structures, so this adds the pair by itself
            case "simulated" -> () -> {
                var blocks = "dev.simulated_team.simulated.content.blocks.";
                var level = Minecraft.getInstance().level;
                var pos = Minecraft.getInstance().player.blockPosition();
                var controller = staticField(blocks + "docking_connector.DockingConnectorBlockEntity",
                        "MAGNET_CONTROLLER").get(null);
                var newPair = Class.forName(blocks + "docking_connector.DockingConnectorPair").getConstructors()[0];
                var consumer = Class.forName(blocks + "redstone_magnet.MagnetConsumer");
                controller.getClass().getMethod("tryAddPair", Level.class, BlockPos.class, BlockPos.class, consumer)
                        .invoke(controller, level, pos, pos.above(), Proxy.newProxyInstance(consumer.getClassLoader(),
                                new Class<?>[] { consumer }, (proxy, method, args) -> newPair.newInstance(args)));
            };
            // Only logs what these mods hold now
            case "celestisynth" -> () -> {
                for (var data : List.of("animationData", "otherAnimationData", "mirroredAnimationData"))
                    logHeld("celestisynth", "org.thecelestialworkshop.celestisynth.api.animation.player.CSAnimator",
                            data);
                logHeld("juicychests", "dev.vitral.juicychests.VaultFx", "lastLevel");
                logHeld("tidypockets", "io.github.profetgit.tidypockets.anim.FlyAnims", "snapMenu");
                logHeld("tidypockets", "io.github.profetgit.tidypockets.lock.ContainerLocks", "openMenu");
                logHeld("tidypockets", "io.github.profetgit.tidypockets.tools.ContainerTools", "placedScreen");
                logHeld("awakened", "com.awakenedmod.awakened.client.render.HeadAnchor", "level");
                logHeld("pocket", "com.misterblusky9.pocket.compression.EntityCompressionTargeting", "cachedLevel");
                logHeld("pocket", "com.misterblusky9.pocket.compression.EntityCompressionTargeting", "cachedPlayer");
                logHeld("simulated",
                        "dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBlockEntity",
                        "MAGNET_CONTROLLER", "pairMap");
                logHeld("create", "dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl", "MANAGERS",
                        "cache");
                logRendered("olympusmythology", "olympus$renderedEntity");
                logRendered("awakened", "awakened$rendering");
                LeakTest.log("HELD now " + identity(Minecraft.getInstance().level) + ", "
                        + identity(Minecraft.getInstance().player));
            };
            // Only logs what these mods hold now, so that a run without leaks is not one where nothing happened
            case "sable" -> () -> {
                logHeld("create", "com.simibubi.create.Create", "REDSTONE_LINK_NETWORK_HANDLER", "connections");
                logHeld("create", "com.simibubi.create.Create", "TORQUE_PROPAGATOR", "networks");
                logHeld("create_connected",
                        "com.hlysine.create_connected.content.redstonelinkwildcard.LinkWildcardNetworkHandler",
                        "receiver_connections");
                logHeld("dashpanels", "moth.boxxed.panels.api.network.ModulesNetworkManager", "ALL");
                logHeld("create_submarine", "com.maxenonyme.highseas.sail.BoatClassifier", "CACHE");
                logHeld("aeronautics", "dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager",
                        "managers");
                logHeld("simulated", "dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer", "CAMERA",
                        "level");
                logHeld("sable", "dev.ryanhcode.sable.sublevel.render.SubLevelRenderer", "dispatcher",
                        "sectionRenderDispatcher", "level");
                logHeld("createthrusters", "com.rieno.gadgetsandgizmos.neoforge.client.CTPhysicsGogglesClient",
                        "diagramRenderer", "clientSubLevel");
                logHeld("jadeaddons", "snownee.jade.addon.create.ContraptionExactBlockProvider", "INSTANCE",
                        "accessorCache");
            };
            default -> throw new IllegalArgumentException("no trigger for " + modId);
        });
    }

    /** Follows the fields from a static one, the levels are the keys of the maps */
    private static void logHeld(String modId, String className, String... fields) {
        if (!ModList.get().isLoaded(modId))
            return;
        var path = className.substring(className.lastIndexOf('.') + 1) + "." + String.join(".", fields);
        try {
            var clazz = Class.forName(className);
            var first = clazz.getDeclaredField(fields[0]);
            first.setAccessible(true);
            var value = first.get(null);
            for (int i = 1; i < fields.length && value != null; i++)
                value = get(value, fields[i]);
            if (value instanceof Cache<?, ?> cache)
                value = cache.asMap();
            if (value instanceof Map<?, ?> map)
                value = map.size() + " keys " + map.keySet().stream().map(ModTriggers::identity).toList();
            else
                value = identity(value);
            LeakTest.log("HELD " + path + " = " + value);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED held " + path, e);
        }
    }

    /** The entities in a field that a mixin of the mod adds to the renderers */
    private static void logRendered(String modId, String name) {
        if (!ModList.get().isLoaded(modId))
            return;
        var minecraft = Minecraft.getInstance();
        var held = new ArrayList<String>();
        try {
            var renderers = new ArrayList<Object>(((EntityRenderDispatcherAccessor) minecraft
                    .getEntityRenderDispatcher()).atlleaktest$getRenderers().values());
            renderers.addAll(minecraft.getEntityRenderDispatcher().getSkinMap().values());
            for (var renderer : renderers) {
                if (renderer instanceof LivingEntityRenderer<?, ?> && get(renderer, name) != null)
                    held.add(identity(get(renderer, name)));
            }
            LeakTest.log("HELD " + name + " = " + held);
        } catch (ReflectiveOperationException e) {
            LeakTest.logError("FAILED held " + name, e);
        }
    }

    private static String identity(Object object) {
        return object == null ? "null"
                : object.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(object));
    }

    private interface Trigger {
        void run() throws ReflectiveOperationException;
    }

    private static void visitHut(ServerLevel level, boolean cancelled) throws ReflectiveOperationException {
        var pathfinding = "com.minecolonies.core.entity.pathfinding.";
        var citizen = (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("minecolonies:citizen"))
                .create(level);
        citizen.setPos(2.5, 200, 2.5);
        var ai = Class.forName("com.minecolonies.core.entity.ai.minimal.EntityAICitizenChild").getConstructor(
                citizen.getClass()).newInstance(citizen);
        var job = Class.forName(pathfinding + "pathjobs.PathJobMoveToLocation").getConstructor(Level.class,
                BlockPos.class, BlockPos.class, int.class, Mob.class).newInstance(level, new BlockPos(2, 200, 2),
                        new BlockPos(14, 200, 14), 100, citizen);
        var result = job.getClass().getMethod("getResult").invoke(job);
        field(ai, "visitingPath").set(ai, result);
        CITIZENS.add(citizen);
        LeakTest.log("path before: chunks " + chunksOfPath(job));
        if (cancelled) {
            // The only thread is busy, so the search never starts
            var executor = Executors.newSingleThreadExecutor();
            var busy = new CountDownLatch(1);
            executor.submit(() -> {
                busy.await();
                return null;
            });
            result.getClass().getMethod("startJob", ExecutorService.class).invoke(result, executor);
            result.getClass().getMethod("cancel").invoke(result);
            busy.countDown();
            executor.shutdown();
            LeakTest.log("path cancelled: chunks " + chunksOfPath(job));
            return;
        }
        Class.forName(pathfinding + "Pathfinding").getMethod("enqueue", Class.forName(
                pathfinding + "pathjobs.AbstractPathJob")).invoke(null, job);
        var isDone = result.getClass().getMethod("isDone");
        for (int i = 0; i < 1000 && !(boolean) isDone.invoke(result); i++)
            LockSupport.parkNanos(10_000_000);
        var path = (Path) result.getClass().getMethod("getPath").invoke(result);
        LeakTest.log("path done: chunks " + chunksOfPath(job) + ", reaches "
                + result.getClass().getMethod("isPathReachingDestination").invoke(result) + ", nodes "
                + (path == null ? "none" : path.getNodeCount() + " to " + path.getEndNode()));
    }

    private static long chunksOfPath(Object job) throws ReflectiveOperationException {
        return Arrays.stream((Object[][]) get(get(job, "world"), "chunkArray")).flatMap(Arrays::stream).filter(
                Objects::nonNull).count();
    }

    private static String pathMob(String modId) {
        return modId.startsWith("uranus") ? "iceandfire:hippogryph" : "alexsmobs:leafcutter_ant";
    }

    private static Method method(Object object, String name) {
        return method(object.getClass(), name);
    }

    private static Method method(Class<?> clazz, String name) {
        var method = Arrays.stream(clazz.getMethods()).filter(each -> each.getName().equals(name) && !each.isBridge())
                .findFirst().orElseThrow();
        method.setAccessible(true);
        return method;
    }

    private static void ponder(String modId) throws ReflectiveOperationException {
        var scenes = Class.forName("net.createmod.ponder.foundation.PonderIndex").getMethod("getSceneAccess").invoke(
                null);
        var access = Class.forName("net.createmod.ponder.api.registration.SceneRegistryAccess");
        var scene = Class.forName("net.createmod.ponder.foundation.PonderScene");
        var ids = new LinkedHashSet<ResourceLocation>();
        for (var entry : (Collection<?>) access.getMethod("getRegisteredEntries").invoke(scenes)) {
            var id = (ResourceLocation) ((Map.Entry<?, ?>) entry).getKey();
            if (id.getNamespace().equals(modId))
                ids.add(id);
        }
        var count = 0;
        for (var id : ids) {
            for (var compiled : (List<?>) access.getMethod("compile", ResourceLocation.class).invoke(scenes, id)) {
                scene.getMethod("begin").invoke(compiled);
                for (var tick = 0; tick < 40; tick++)
                    scene.getMethod("tick").invoke(compiled);
                count++;
            }
        }
        LeakTest.log("PONDER " + count + " scenes of " + ids.size() + " items of " + modId);
        Minecraft.getInstance().setScreen((Screen) Class.forName("net.createmod.ponder.foundation.ui.PonderUI")
                .getMethod("of", ResourceLocation.class).invoke(null, ids.getLast()));
    }

    private static void guarded(String modId, Trigger trigger) {
        var required = switch (modId) {
            case "antos_archive" -> "antos";
            case "citadel_held" -> "citadel";
            case "citadel_book" -> "alexsmobs";
            case "uranus_held" -> "uranus";
            case "create_schematic" -> "create";
            case "ponder_held" -> "ponder";
            case "customnpcs_level" -> "customnpcs";
            case "lightmanscurrency_chest" -> "lightmanscurrency";
            default -> modId;
        };
        if (!ModList.get().isLoaded(required))
            return;
        try {
            trigger.run();
            LeakTest.log("TRIGGERED " + modId);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED trigger " + modId, e);
        }
    }

    private static Field staticField(String className, String name) throws ReflectiveOperationException {
        var field = Class.forName(className).getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object getter(Object object, String name) throws ReflectiveOperationException {
        return object.getClass().getMethod(name).invoke(object);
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

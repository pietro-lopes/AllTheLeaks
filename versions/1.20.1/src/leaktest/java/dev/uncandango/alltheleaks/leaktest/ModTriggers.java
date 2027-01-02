package dev.uncandango.alltheleaks.leaktest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.UUID;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;

/** What the passes of {@link LeakTest} can't do by themselves: leaks that need special input */
final class ModTriggers {
    private static final List<Mob> CITIZENS = new ArrayList<>();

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
            // Adds a layer that uses GeckoLib, as its addons do, and renders it once. The model is one of TROL Armor
            case "palladium_geckolib" -> () -> {
                var minecraft = Minecraft.getInstance();
                var client = "net.threetag.palladium.client.";
                var typed = Class.forName("net.threetag.palladium.util.SkinTypedValue");
                var newTyped = typed.getConstructor(Object.class);
                var newTexture = Class.forName(client + "dynamictexture.SimpleDynamicTexture").getConstructor(
                        ResourceLocation.class);
                var managerClass = Class.forName(client + "renderer.renderlayer.PackRenderLayerManager");
                var typeClass = Class.forName(client + "renderer.renderlayer.RenderTypeFunction");
                var layerClass = Class.forName("net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayer");
                var layer = layerClass.getConstructor(typed, typed, ResourceLocation.class, List.class, typeClass,
                        Class.forName(client + "renderer.DynamicColor"), boolean.class).newInstance(
                                newTyped.newInstance(newTexture.newInstance(
                                        new ResourceLocation("textures/block/stone.png"))),
                                newTyped.newInstance(newTexture.newInstance(
                                        new ResourceLocation("trol_armor:geo/light.geo.json"))),
                                null, List.of(), managerClass.getMethod("getRenderType", ResourceLocation.class).invoke(
                                        null, new ResourceLocation("solid")),
                                null, false);
                var layers = field(managerClass, "renderLayers");
                var manager = managerClass.getMethod("getInstance").invoke(null);
                var withLayer = new HashMap<Object, Object>((Map<?, ?>) layers.get(manager));
                withLayer.put(new ResourceLocation("atlleaktest:layer"), layer);
                layers.set(manager, withLayer);
                var context = Class.forName("net.threetag.palladium.util.context.DataContext");
                var buffers = minecraft.renderBuffers().bufferSource();
                var playerRenderer = (LivingEntityRenderer<?, ?>) minecraft.getEntityRenderDispatcher().getRenderer(
                        minecraft.player);
                layerClass.getMethod("render", context, PoseStack.class, MultiBufferSource.class, EntityModel.class,
                        int.class, float.class, float.class, float.class, float.class, float.class, float.class).invoke(
                                layer, context.getMethod("forEntity", Entity.class).invoke(null, minecraft.player),
                                new PoseStack(), buffers, playerRenderer.getModel(), 0, 0F, 0F, 0F, 0F, 0F, 0F);
                buffers.endBatch();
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
            // Waits with a sound that never plays, as the delayed steps of golems and wings
            case "presencefootsteps" -> () -> {
                var mod = Class.forName("eu.ha3.presencefootsteps.PresenceFootsteps").getMethod("getInstance")
                        .invoke(null);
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
                        optionsClass)
                        .invoke(player, Minecraft.getInstance().player, "block.stone.step", 0F, 1F, options);
                // Only in the other port of the mod
                if (footstepsOfOtherPort())
                    Class.forName("eu.ha3.presencefootsteps.sound.StepSoundSource$Helper").getMethod("get",
                            LivingEntity.class).invoke(null, Minecraft.getInstance().player);
            };
            // A path that is longer than what stays loaded around a chunk of forceload
            case "customnpcs" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded("customnpcs", () -> {
                    var npc = customNpc(server);
                    npc.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64);
                    var path = npc.getNavigation().createPath(npc.blockPosition().east(6), 0);
                    LeakTest.log("Path of the NPC: " + path + ", follows it: " + npc.getNavigation().moveTo(path, 1));
                }));
            };
            // Moves the NPC away from its path and freezes it, or it would soon make a new one. It has to forget the
            // block
            // it stood on, it asks for that one each tick and that would keep the old chunks loaded
            case "customnpcs_moved" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded("customnpcs", () -> {
                    var npc = customNpc(server);
                    npc.setNoAi(true);
                    npc.getNavigation().stop();
                    npc.teleportTo(6000.5, 200, 0.5);
                    npc.setOnGround(false);
                }));
            };
            // A renderer that failed to start stays registered. This one has the level like the real one
            case "eclipticseasons_voxycompact" -> () -> {
                var client = "com.teamtea.eclipticseasons_voxycompact.compat.voxy.client.";
                var type = Class.forName(client + "IVoxyAsyncNodeManager");
                var level = Minecraft.getInstance().level;
                Class.forName(client + "VoxyGeometryRefreshManager").getMethod("register", type).invoke(null,
                        Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
                                (proxy, method, args) -> switch (method.getName()) {
                                    case "hashCode" -> System.identityHashCode(proxy);
                                    case "equals" -> proxy == args[0];
                                    case "toString" -> identity(level);
                                    case "eclipticseasons$canRefreshGeometry" -> false;
                                    default -> null;
                                }));
            };
            // The same as when a player joins
            case "voxyworldgenv2" -> () -> trackedByVoxyWorldGen().addAll(
                    Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers());
            // Builds the hive of a queen, the ones of the world need luck and have to be far from the spawn
            case "iceandfire" -> () -> {
                var type = Class.forName("com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive");
                var place = type.getMethod("placeSmallGen", WorldGenLevel.class, RandomSource.class, BlockPos.class);
                var feature = ForgeRegistries.FEATURES.getValues().stream().filter(type::isInstance).findFirst()
                        .orElseThrow();
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().get(0);
                    place.invoke(feature, player.serverLevel(), player.getRandom(),
                            player.blockPosition().offset(48, 0, 48));
                }));
            };
            // A chunk that changes while the level unloads, it is saved after the event
            case "dynamictrees" -> () -> {
                var listener = new Consumer<LevelEvent.Unload>() {
                    @Override
                    public void accept(LevelEvent.Unload event) {
                        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
                            level.getChunk(level.getSharedSpawnPos()).setUnsaved(true);
                            MinecraftForge.EVENT_BUS.unregister(this);
                        }
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LevelEvent.Unload.class, listener);
            };
            // Opens the screen of the houses, as a click with their item. Others need more than a position
            case "prefab" -> () -> {
                var screens = (Map<?, ?>) Class.forName("com.wuest.prefab.proxy.ClientProxy").getField("ModGuis")
                        .get(null);
                var screen = screens.values().stream()
                        .filter(value -> value.getClass().getSimpleName().equals("GuiHouseAdvanced")).findFirst()
                        .orElseThrow();
                var minecraft = Minecraft.getInstance();
                field(screen.getClass(), "pos").set(screen, minecraft.player.blockPosition());
                minecraft.setScreen((Screen) screen);
            };
            // The same call as when the server sends the state
            case "crawlondemand" -> () -> Class
                    .forName("me.thecraftycoder.minecraft.crawlondemand.client.ClientCrawlHandler")
                    .getMethod("handleServerStateSync", boolean.class).invoke(null, false);
            // A chest that opens where chunks are not rendered
            case "enhancedblockentities" -> () -> {
                var player = Minecraft.getInstance().player;
                Class.forName("foundationgames.enhancedblockentities.util.WorldUtil")
                        .getMethod("rebuildChunkAndThen", Level.class, BlockPos.class, Runnable.class)
                        .invoke(null, player.level(), player.blockPosition().offset(800, 0, 0),
                                (Runnable) player::isAlive);
            };
            // The same call as when a tooltip is rendered
            case "legendarytooltips" -> () -> {
                var config = Class.forName("com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig");
                config.getMethod("getFrameDefinition", ItemStack.class).invoke(config.getField("INSTANCE").get(null),
                        Minecraft.getInstance().player.getMainHandItem());
            };
            // Something asks for the season of a level after its unload event
            case "eclipticseasons" -> () -> {
                var getMaps = Class.forName("com.teamtea.eclipticseasons.common.core.map.MapChecker")
                        .getMethod("getMapsListOrCreate", Level.class);
                var listener = new Consumer<LevelEvent.Unload>() {
                    @Override
                    public void accept(LevelEvent.Unload event) {
                        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
                            guarded(modId, () -> getMaps.invoke(null, level));
                            MinecraftForge.EVENT_BUS.unregister(this);
                        }
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LevelEvent.Unload.class, listener);
            };
            // The same call as when an item with its own renderer is drawn in the hand
            case "punchy" -> () -> Class.forName("punchy.client.api.ItemDraws")
                    .getMethod("draw", Object.class, Object.class, boolean.class, float.class, Object.class,
                            Object.class, int.class, int.class, String.class)
                    .invoke(null, new ItemStack(Items.STICK), Minecraft.getInstance().player, false, 0F,
                            new PoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(), 0, 0, "");
            case "immersiveparticles" -> () -> {
                var player = Minecraft.getInstance().player;
                var ember = Class.forName("dev.moreparticles.fx.FireEffects").getMethod("emberFrom", ClientLevel.class,
                        double.class, double.class, double.class, double.class, double.class, double.class,
                        boolean.class);
                for (var i = 0; i < 10; i++)
                    ember.invoke(null, Minecraft.getInstance().level, player.getX(), player.getEyeY(),
                            player.getZ() + 3, 0D, 0.05D, 0D, false);
            };
            // The same as when another mod cancels the rendering of the item after the mod has saved it
            case "munch" -> () -> Class.forName("dev.munch.client.Hook")
                    .getMethod("enter", LivingEntity.class, ItemStack.class)
                    .invoke(null, Minecraft.getInstance().player, new ItemStack(Items.APPLE));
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
                    var item = ForgeRegistries.ITEMS
                            .getValue(new ResourceLocation("sophisticatedstorageinmotion", name));
                    getMovingStorage.invoke(IClientItemExtensions.of(item).getCustomRenderer(),
                            Minecraft.getInstance());
                }
            };
            // A chestplate with an augment, and how many players of the client have one in the cache
            case "mysticalagriculture" -> () -> {
                var registry = Class.forName("com.blakebr0.mysticalagriculture.registry.AugmentRegistry");
                var augment = registry.getMethod("getAugmentById", ResourceLocation.class).invoke(
                        registry.getMethod("getInstance").invoke(null),
                        new ResourceLocation("mysticalagriculture:health_boost_i"));
                var chestplate = new ItemStack(ForgeRegistries.ITEMS
                        .getValue(new ResourceLocation("mysticalagriculture:inferium_chestplate")));
                Class.forName("com.blakebr0.mysticalagriculture.api.util.AugmentUtils").getMethod("addAugment",
                        ItemStack.class, Class.forName("com.blakebr0.mysticalagriculture.api.tinkering.Augment"),
                        int.class).invoke(null, chestplate, augment, 0);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> server.getPlayerList().getPlayers().forEach(player -> player.setItemSlot(
                        EquipmentSlot.CHEST, chestplate.copy())));
                var cache = (Map<?, ?>) get(field(Class.forName(
                        "com.blakebr0.mysticalagriculture.handler.AugmentHandler"), "ABILITY_CACHE").get(null),
                        "cache");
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
            // The bank of the client, which has to keep its accounts
            case "sweconm" -> () -> {
                var economy = Class.forName("com.alaharranhonor.sweconm.client.economy.ClientEconomy").getMethod("get")
                        .invoke(null);
                var bank = getter(economy, "getBank");
                LeakTest.log("bank " + System.identityHashCode(bank) + " of this level: " + (get(bank,
                        "level") == Minecraft.getInstance().level) + ", account " + System.identityHashCode(
                                getter(economy, "getAccount")));
            };
            // Another player next to ours, or removes it again. Only on the client, where the mods see it like any
            // other
            case "remote_player" -> () -> {
                var minecraft = Minecraft.getInstance();
                var others = minecraft.level.players().stream().filter(RemotePlayer.class::isInstance).toList();
                if (others.isEmpty()) {
                    var other = new RemotePlayer(minecraft.level, new GameProfile(new UUID(0, 7), "AtlOther"));
                    other.setPos(minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ() + 3);
                    other.setItemSlot(EquipmentSlot.CHEST, minecraft.player.getItemBySlot(EquipmentSlot.CHEST).copy());
                    other.setId(-7000);
                    minecraft.level.addPlayer(other.getId(), other);
                } else {
                    others.forEach(other -> minecraft.level.removeEntity(other.getId(),
                            Entity.RemovalReason.DISCARDED));
                }
                LeakTest.log("other players were " + others.size());
            };
            // The armor of every player that the client has seen
            case "pneumaticcraft" -> () -> LeakTest.log("armor of " + ((Map<?, ?>) get(field(Class.forName(
                    "me.desht.pneumaticcraft.common.pneumatic_armor.CommonArmorHandler"), "clientHandler").get(null),
                    "playerHandlers")).keySet());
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
            // The same call as when a player is drawn
            case "mca" -> () -> {
                var player = Minecraft.getInstance().player;
                Class.forName("forge.net.conczin.mca.client.model.CommonVillagerModel").getMethod("getVillager",
                        Level.class, UUID.class).invoke(null, player.level(), player.getUUID());
            };
            // The library itself has no tabs with buttons, so this adds one while the creative inventory is open
            case "fluffy_fur" -> () -> {
                var buttons = (Collection<Object>) Class.forName(
                        "mod.maxbogomol.fluffy_fur.client.event.FluffyFurClientEvents").getField(
                                "subCreativeTabButtons")
                        .get(null);
                // Without the constructor, which needs a tab
                var type = Class.forName("mod.maxbogomol.fluffy_fur.client.gui.components.SubCreativeTabButton");
                var unsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                unsafe.setAccessible(true);
                var button = ((sun.misc.Unsafe) unsafe.get(null)).allocateInstance(type);
                type.getField("screen").set(button, Minecraft.getInstance().screen);
                buttons.add(button);
                // It can't be drawn without a tab
                Minecraft.getInstance().setScreen(null);
            };
            // A quest of the player on the server that waits for a biome
            case "questlog_server" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded("questlog_server", () -> {
                    var objective = new JsonObject();
                    objective.addProperty("type", "questlog:visit_biome");
                    objective.addProperty("biome", "minecraft:the_void");
                    var objectives = new JsonArray();
                    objectives.add(objective);
                    var json = new JsonObject();
                    json.addProperty("title", "Test");
                    json.addProperty("description", "Test");
                    json.add("objectives", objectives);
                    var players = Class.forName("org.infernalstudios.questlog.core.ServerPlayerManager");
                    var manager = players.getMethod("getManagerByPlayer", Player.class).invoke(
                            players.getField("INSTANCE").get(null), server.getPlayerList().getPlayers().get(0));
                    var quest = Class.forName("org.infernalstudios.questlog.core.quests.Quest");
                    manager.getClass().getMethod("addQuest", quest).invoke(manager, quest.getMethod("create",
                            JsonObject.class, ResourceLocation.class, manager.getClass()).invoke(null, json,
                                    new ResourceLocation("atltest", "biome"), manager));
                }));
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
                        server.getPlayerList().getPlayers().get(0), false, true, false, false, false, false, false)));
            };
            // What the screens of the mod look up
            case "forestry" -> () -> {
                var minecraft = Minecraft.getInstance();
                var api = Class.forName("forestry.api.IForestryApi");
                var genetics = api.getMethod("getGeneticManager").invoke(api.getField("INSTANCE").get(null));
                var types = (Collection<?>) method(genetics, "getSpeciesTypes").invoke(genetics);
                var manager = Class.forName("forestry.core.genetics.root.BreedingTrackerManager").getField(
                        "INSTANCE").get(null);
                for (var type : types)
                    method(manager, "getTracker").invoke(manager, type, minecraft.level,
                            minecraft.player.getGameProfile());
                LeakTest.log("forestry trackers " + types.size());
            };
            // A child that visits a hut keeps its last path. Without a colony it would be removed, so it is not in the
            // level
            case "minecolonies" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    CITIZENS.clear();
                    var level = server.getPlayerList().getPlayers().get(0).serverLevel();
                    visitHut(level, false);
                    visitHut(level, true);
                }));
            };
            // The mobs calculate a path and then stand still in the middle of it
            case "citadel", "iceandfire_path" -> () -> {
                var server = Minecraft.getInstance().getSingleplayerServer();
                var owner = modId.equals("citadel") ? "citadel" : "iceandfire";
                server.execute(() -> guarded(owner, () -> {
                    var mobs = pathMobs(owner, server);
                    if (mobs.isEmpty())
                        throw new IllegalStateException("No mobs");
                    for (var mob : mobs) {
                        var navigation = mob.getNavigation();
                        navigation.stop();
                        navigation.moveTo(mob.getX() + 24, mob.getY(), mob.getZ(), 1);
                        var result = get(navigation, "pathResult");
                        if (result == null)
                            throw new IllegalStateException("No path");
                        var calculation = (Future<?>) get(result, "pathCalculation");
                        try {
                            if (calculation != null)
                                calculation.get(5, TimeUnit.SECONDS);
                        } catch (InterruptedException | ExecutionException | TimeoutException e) {
                            throw new IllegalStateException(e);
                        }
                        navigation.tick();
                        mob.setNoAi(true);
                    }
                }));
            };
            // A notification of a quest
            case "questlog" -> () -> {
                var json = new JsonObject();
                json.addProperty("title", "Test");
                json.addProperty("description", "Test");
                var manager = Class.forName("org.infernalstudios.questlog.QuestlogClient").getMethod("getLocal")
                        .invoke(null);
                var quest = Class.forName("org.infernalstudios.questlog.core.quests.Quest")
                        .getMethod("create", JsonObject.class, ResourceLocation.class, manager.getClass())
                        .invoke(null, json, new ResourceLocation("atltest", "quest"), manager);
                Class.forName("org.infernalstudios.questlog.QuestlogClientEvents")
                        .getField("mostRecentNotificationQuest").set(null, quest);
            };
            // Its farms use this player for the loot of mobs
            case "easy_mob_farm" -> () -> {
                var getFakePlayer = Class.forName("de.markusbordihn.easymobfarm.loot.LootManager").getDeclaredMethod(
                        "getFakePlayer", ServerLevel.class, BlockPos.class);
                getFakePlayer.setAccessible(true);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> getFakePlayer.invoke(null, server.overworld(),
                        BlockPos.ZERO)));
            };
            // Sends something to the links of the player, and shows what they have. It has to be there after a respawn
            case "hexal", "hexal_links" -> () -> {
                var links = Class.forName("ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler")
                        .getMethod("getLinkstore", ServerPlayer.class);
                var iota = Class.forName("at.petrak.hexcasting.api.casting.iota.DoubleIota")
                        .getConstructor(double.class).newInstance(5D);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().get(0);
                    var store = links.invoke(null, player);
                    if (modId.equals("hexal"))
                        method(store, "receiveIota").invoke(store, store, iota);
                    LeakTest.log("hexal has " + getter(store, "numRemainingIota") + " of the player, its player is "
                            + (getter(store, "getPlayer") == player ? "this one" : "an old one"));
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
            // As if the preview key was held in the player's inventory
            case "jei" -> () -> {
                var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
                var controller = get(get(runtime, "bookmarkOverlay"), "previewTooltipController");
                field(controller.getClass(), "lastScreen").set(controller,
                        new InventoryScreen(Minecraft.getInstance().player));
            };
            // As if the player was at a station with a small inventory and a book
            case "diegesis" -> () -> {
                var unsafe = field(Class.forName("sun.misc.Unsafe"), "theUnsafe").get(null);
                var allocate = unsafe.getClass().getMethod("allocateInstance", Class.class);
                var station = allocate.invoke(unsafe, Class.forName("com.pockyl.diegesis.impl.client.ClientStation"));
                field(station.getClass(), "follows").set(station, Minecraft.getInstance().player);
                field(station.getClass(), "level").set(station, Minecraft.getInstance().level);
                field(Class.forName("com.pockyl.diegesis.impl.client.focus.FocusScreen"), "compactFor").set(null,
                        station);
                var book = allocate.invoke(unsafe, Class.forName("com.pockyl.diegesis.api.client.book.Book"));
                field(book.getClass(), "station").set(book, station);
                field(Class.forName("com.pockyl.diegesis.api.client.book.Book"), "worked").set(null, book);
            };
            // The same call as when a recipe with a mob is shown
            case "hexcasting" -> () -> {
                var getEntity = Class.forName(
                        "at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient")
                        .getDeclaredMethod("getCachedExampleEntity", EntityType.class, Level.class);
                getEntity.setAccessible(true);
                getEntity.invoke(null, EntityType.ALLAY, Minecraft.getInstance().level);
            };
            // More particles than the limit, which is lowered for it
            case "smart_particles" -> () -> {
                var config = Class.forName("sp.SPConfig");
                config.getField("particleLimit").setInt(config.getField("instance").get(null), 50);
                var minecraft = Minecraft.getInstance();
                for (var i = 0; i < 200; i++)
                    minecraft.particleEngine.createParticle(ParticleTypes.FLAME, minecraft.player.getX() + i % 10,
                            minecraft.player.getEyeY(), minecraft.player.getZ() + 5, 0, 0, 0);
            };
            // The same call as when the client sends its state with the statistics of WATUT
            case "bandwidthoptimizer" -> () -> {
                var type = Class.forName("com.PinkCats.bandwidthoptimizer.gate.IdleGateStatePayload");
                var state = type.getMethod("active").invoke(null);
                var accept = Class.forName("com.PinkCats.bandwidthoptimizer.gate.IdleGateServerState")
                        .getMethod("accept", ServerPlayer.class, type);
                var acceptStats = Class
                        .forName("com.PinkCats.bandwidthoptimizer.integration.watut.ServerWatutClientStats")
                        .getMethod("accept", Object.class, int.class, long.class, long.class, long.class);
                var server = Minecraft.getInstance().getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    for (var player : server.getPlayerList().getPlayers()) {
                        accept.invoke(null, player, state);
                        acceptStats.invoke(null, player, 1, 1L, 1L, 1L);
                    }
                }));
            };
            // The next player that dies has no drops, as with some grave mods
            case "corpse" -> () -> {
                var listener = new Consumer<LivingDropsEvent>() {
                    @Override
                    public void accept(LivingDropsEvent event) {
                        if (event.getEntity() instanceof Player) {
                            event.setCanceled(true);
                            MinecraftForge.EVENT_BUS.unregister(this);
                        }
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingDropsEvent.class, listener);
            };
            // Opens the spell wheel. It closes by itself without spells
            case "irons_spellbooks" -> () -> {
                var overlay = Class.forName("io.redspace.ironsspellbooks.gui.overlays.SpellWheelOverlay");
                overlay.getMethod("open").invoke(overlay.getField("instance").get(null));
            };
            // The same call as when a log is hit, on both sides
            case "treeharvester" -> () -> {
                var start = Class.forName("com.serilum.treeharvester_common_forge.util.Util").getMethod(
                        "getOrStartHarvestAttempt", Level.class, Player.class, BlockPos.class, Block.class);
                var minecraft = Minecraft.getInstance();
                start.invoke(null, minecraft.level, minecraft.player, minecraft.player.blockPosition(), Blocks.OAK_LOG);
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> guarded(modId, () -> {
                    var player = server.getPlayerList().getPlayers().get(0);
                    start.invoke(null, player.level(), player, player.blockPosition(), Blocks.OAK_LOG);
                }));
            };
            // Opens the map with its key
            case "xaeroworldmap" -> () -> {
                for (var mapping : Minecraft.getInstance().options.keyMappings) {
                    if (mapping.getName().equals("gui.xaero_open_map"))
                        KeyMapping.click(mapping.getKey());
                }
            };
            // Clicks an empty slot of the creative inventory
            case "sounds" -> () -> {
                var minecraft = Minecraft.getInstance();
                var player = minecraft.player;
                var screen = new CreativeModeInventoryScreen(player, player.connection.enabledFeatures(), false);
                minecraft.setScreen(screen);
                var clicked = CreativeModeInventoryScreen.class.getDeclaredMethod("slotClicked", Slot.class, int.class,
                        int.class, ClickType.class);
                clicked.setAccessible(true);
                clicked.invoke(screen, player.inventoryMenu.getSlot(9), 9, 0, ClickType.PICKUP);
            };
            // Same as F3 + T
            case "resources" -> () -> Minecraft.getInstance().reloadResourcePacks();
            // Only logs what these mods hold now, so that a run without leaks is not one where nothing happened
            case "held" -> () -> {
                logHeld("palladium", () -> {
                    var transformed = Class.forName(
                            "net.threetag.palladium.client.dynamictexture.transformer.TransformedTexture");
                    var textures = field(TextureManager.class, "byPath")
                            .get(Minecraft.getInstance().getTextureManager());
                    return ((Map<?, ?>) textures).values().stream().filter(transformed::isInstance).count();
                });
                logHeld("presencefootsteps", () -> "cache " + (footstepsOfOtherPort()
                        ? identities(((Map<?, ?>) field(Class.forName(
                                "eu.ha3.presencefootsteps.sound.StepSoundSource$Helper"), "cache").get(null)).keySet())
                        : "none") + ", current " + identity(Minecraft.getInstance().player));
                logHeld("customnpcs", () -> {
                    var npc = customNpc(Minecraft.getInstance().getSingleplayerServer());
                    var region = ObfuscationReflectionHelper.findField(NodeEvaluator.class, "f_77312_")
                            .get(npc.getNavigation().getNodeEvaluator());
                    return "region " + (region == null ? "none" : chunksOf(region, (ServerLevel) npc.level())) + ", at "
                            + npc.position() + ", path done "
                            + npc.getNavigation().isDone();
                });
                logHeld("eclipticseasons_voxycompact", () -> "renderers of " + field(Class.forName(
                        "com.teamtea.eclipticseasons_voxycompact.compat.voxy.client.VoxyGeometryRefreshManager"),
                        "INSTANCES").get(null) + ", current " + identity(Minecraft.getInstance().level));
                logHeld("voxyworldgenv2", () -> "players " + identities(trackedByVoxyWorldGen()) + ", current "
                        + identities(Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers()));
                logHeld("apugli", () -> {
                    var host = Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers().get(0);
                    var item = host.getInventory().items.stream().filter(stack -> !stack.isEmpty()).findFirst();
                    return "item of " + (item.isEmpty() ? "none"
                            : identity(get(item.get(), "apugli$entity")) + " or "
                                    + identity(getter(item.get(), "apugli$getEntity")) + ", its copy of "
                                    + identity(getter(item.get().copy(), "apugli$getEntity")))
                            + ", current " + identity(host);
                });
                logHeld("palladium", () -> {
                    var managerClass = Class.forName(
                            "net.threetag.palladium.client.renderer.renderlayer.PackRenderLayerManager");
                    var layer = ((Map<?, ?>) get(managerClass.getMethod("getInstance").invoke(null), "renderLayers"))
                            .get(new ResourceLocation("atlleaktest:layer"));
                    return "layer of " + (layer == null ? "none" : identity(get(get(layer, "model"), "currentEntity")));
                });
                logHeld("apoli", () -> {
                    var host = Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers().get(0);
                    var capability = (Capability<?>) Class.forName(
                            "io.github.edwinmindcraft.apoli.common.registry.ApoliCapabilities").getField(
                                    "ENTITY_LINKED_ITEM_STACK")
                            .get(null);
                    var item = host.getInventory().items.stream().filter(stack -> !stack.isEmpty()).findFirst();
                    return "item of " + (item.isEmpty() ? "none"
                            : identity(get(item.get().getCapability(capability).resolve()
                                    .orElseThrow(), "entity")) + " or "
                                    + identity(getter(item.get().getCapability(capability).resolve()
                                            .orElseThrow(), "getEntity")))
                            + ", current " + identity(host);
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
                            "io.github.edwinmindcraft.apoli.common.power.ModifyPlayerSpawnPower"), "PLAYERS_TO_RESPAWN")
                            .get(null);
                    return "players " + players.stream().map(ModTriggers::identity).toList();
                });
                for (var map : new String[] { "areaObjects", "enteredAreas" })
                    logHeld("areas", () -> {
                        var areas = Class.forName("com.serilum.areas_common_forge.data.AreaVariables").getField(map)
                                .get(null);
                        return map + " " + (areas instanceof Map<?, ?> levels
                                ? levels.keySet().stream().map(ModTriggers::identity).toList()
                                : ((Collection<?>) areas).size());
                    });
                logHeld("corpse", () -> {
                    var players = new StringBuilder("dead players");
                    for (var listener : ((Map<?, ?>) get(MinecraftForge.EVENT_BUS, "listeners")).keySet()) {
                        if (listener.getClass().getName().equals("de.maxhenkel.corpse.corelib.death.DeathEvents"))
                            players.append(' ').append(identities(((Map<?, ?>) get(listener, "deathMap")).keySet()));
                    }
                    return players;
                });
                logHeld("cclayer", () -> {
                    var rules = get(
                            Class.forName("io.wispforest.cclayer.DeathWrapperEventsImpl").getField("INSTANCE")
                                    .get(null),
                            "latestDropRules");
                    return "drop rules of " + (rules == null ? "none" : identity(((LivingEvent) rules).getEntity()));
                });
                logHeld("irons_spellbooks", () -> {
                    var selection = get(Class.forName("io.redspace.ironsspellbooks.gui.overlays.SpellWheelOverlay")
                            .getField("instance").get(null), "swsm");
                    return "wheel of " + (selection == null ? "none" : identity(get(selection, "player")));
                });
                logHeld("treeharvester", () -> {
                    var attempts = (Map<?, ?>) Class.forName("com.serilum.treeharvester_common_forge.data.Variables")
                            .getField("harvestAttempts").get(null);
                    return "players " + identities(
                            attempts.keySet().stream().map(key -> ((Pair<?, ?>) key).getSecond()).toList());
                });
                logHeld("lostcities", () -> {
                    var feature = ForgeRegistries.FEATURES.getValue(new ResourceLocation("lostcities", "lostcity"));
                    return "dimensions " + ((Map<?, ?>) get(feature, "dimensionInfo")).keySet();
                });
                logHeld("mekanism", () -> {
                    var registry = Class.forName("mekanism.common.lib.transmitter.TransmitterNetworkRegistry");
                    var levels = new StringBuilder("client networks");
                    for (var network : ((Map<?, ?>) get(registry.getMethod("getInstance").invoke(null),
                            "clientNetworks")).values()) {
                        for (var transmitter : (Collection<?>) get(network, "transmitters"))
                            levels.append(' ').append(identity(((BlockEntity) get(transmitter, "transmitterTile"))
                                    .getLevel()));
                    }
                    return levels;
                });
                logHeld("draconicevolution", () -> {
                    var players = new StringBuilder("tools of");
                    var models = (Map<?, ?>) field(ModelManager.class, "bakedRegistry")
                            .get(Minecraft.getInstance().getModelManager());
                    for (var model : models.values()) {
                        var name = model.getClass().getSimpleName();
                        if (name.equals("RenderModularStaff") || name.equals("RenderModularBow"))
                            players.append(' ').append(identity(get(model, "entity")));
                    }
                    return players;
                });
                logHeld("jade", () -> {
                    var accessor = Class.forName("snownee.jade.impl.ObjectDataCenter").getMethod("get").invoke(null);
                    return "accessor of " + (accessor == null ? "none" : identity(get(accessor, "player")));
                });
                logHeld("elenaidodge2", () -> "players " + identities(((Map<?, ?>) Class.forName(
                        "com.elenai.elenaidodge2.client.animation.DodgeAnimator").getField("animationData").get(null))
                        .keySet()));
                logHeld("dynamiclights", () -> "players " + identities(((Map<?, ?>) get(get(field(
                        Class.forName("atomicstryker.dynamiclights.server.DynamicLights"), "instance").get(null),
                        "playerSelfLightSource"), "playerLightsMap")).keySet()));
                logHeld("radiantgear", () -> {
                    var players = new StringBuilder("players");
                    for (var listener : ((Map<?, ?>) get(MinecraftForge.EVENT_BUS, "listeners")).keySet()) {
                        if (listener.getClass().getSimpleName().equals("CuriosLightSource"))
                            players.append(' ')
                                    .append(identities(((Map<?, ?>) get(listener, "playerLightsMap")).keySet()));
                    }
                    return players;
                });
                logHeld("prefab", () -> {
                    var players = new StringBuilder("screens of");
                    var screens = (Map<?, ?>) Class.forName("com.wuest.prefab.proxy.ClientProxy").getField("ModGuis")
                            .get(null);
                    for (var structure : screens.values()) {
                        var player = get(structure, "player");
                        if (player != null)
                            players.append(' ').append(identity(player));
                    }
                    return players;
                });
                logHeld("crawlondemand", () -> field(
                        Class.forName("me.thecraftycoder.minecraft.crawlondemand.client.ClientCrawlHandler"), "player")
                        .get(null));
                logHeld("enhancedblockentities", () -> "tasks " + ((Map<?, ?>) Class.forName(
                        "foundationgames.enhancedblockentities.util.WorldUtil").getField("CHUNK_UPDATE_TASKS")
                        .get(null)).size());
                logHeld("legendarytooltips", () -> "stacks " + ((Map<?, ?>) field(Class.forName(
                        "com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig"), "frameDefinitionCache")
                        .get(null)).keySet());
                logHeld("eclipticseasons", () -> "levels " + identities(((Map<?, ?>) Class.forName(
                        "com.teamtea.eclipticseasons.common.core.map.MapChecker").getField("REGION_LIST_COLLECTOR")
                        .get(null)).keySet()));
                logHeld("punchy", () -> "player " + identity(get(
                        field(Class.forName("punchy.client.api.ItemDraws"), "NOW").get(null), "player")) + ", current "
                        + identity(Minecraft.getInstance().player));
                logHeld("immersiveparticles", () -> "levels " + ((Collection<?>) field(
                        Class.forName("dev.moreparticles.fx.FireEffects"), "LIVE").get(null)).stream()
                        .map(ModTriggers::levelOf).distinct().toList() + ", current "
                        + identity(Minecraft.getInstance().level));
                logHeld("islandwaves", () -> {
                    var loader = field(Class.forName("cozy.IslandWaves"), "loader").get(null);
                    var coast = get(get(loader, "waves"), "coast");
                    return "level " + (coast == null ? "none" : identity(get(coast, "level"))) + ", current "
                            + identity(Minecraft.getInstance().level);
                });
                logHeld("roundabout", () -> {
                    var stored = new StringBuilder("last rendered");
                    var renderers = (Map<?, ?>) field(EntityRenderDispatcher.class, "renderers")
                            .get(Minecraft.getInstance().getEntityRenderDispatcher());
                    for (var layer : (Collection<?>) get(renderers.get(EntityType.ZOMBIE), "layers")) {
                        if (layer instanceof ItemInHandLayer<?, ?>)
                            stored.append(' ').append(identity(get(layer, "stored$Ent")));
                    }
                    return stored;
                });
                logHeld("upgrade_aquatic", () -> {
                    var renderers = (Map<?, ?>) field(EntityRenderDispatcher.class, "renderers")
                            .get(Minecraft.getInstance().getEntityRenderDispatcher());
                    var type = ForgeRegistries.ENTITY_TYPES
                            .getValue(new ResourceLocation("upgrade_aquatic", "thrasher"));
                    return "last rendered "
                            + identity(get(((LivingEntityRenderer<?, ?>) renderers.get(type)).getModel(), "entity"));
                });
                for (var owner : List.of("citadel", "iceandfire")) {
                    logHeld(owner, () -> {
                        var chunks = new StringBuilder("chunks in paths");
                        for (var mob : pathMobs(owner, Minecraft.getInstance().getSingleplayerServer())) {
                            var result = get(mob.getNavigation(), "pathResult");
                            var job = result == null ? null : get(result, "job");
                            chunks.append(' ').append(job == null ? "none"
                                    : Arrays.stream((Object[][]) get(get(job, "world"), "chunkArray"))
                                            .flatMap(Arrays::stream).filter(Objects::nonNull).count());
                        }
                        return chunks;
                    });
                }
                logHeld("munch", () -> {
                    var hook = Class.forName("dev.munch.client.Hook");
                    return "depth " + field(hook, "depth").get(null) + ", entities "
                            + Arrays.stream((Object[]) field(hook, "ENTITIES").get(null)).filter(Objects::nonNull)
                                    .map(ModTriggers::identity).toList()
                            + ", current " + identity(Minecraft.getInstance().player);
                });
                logHeld("profet_blocklook", () -> {
                    var lightHold = Class.forName("io.github.profetgit.blocklook.LightHold");
                    var levels = new StringBuilder("levels");
                    for (var name : List.of("skyStorage", "blockStorage")) {
                        var storage = field(lightHold, name).get(null);
                        levels.append(' ').append(name).append(' ').append(storage == null ? "null"
                                : identity(((LightChunkGetter) ObfuscationReflectionHelper
                                        .findField(LayerLightSectionStorage.class, "f_75739_").get(storage))
                                        .getLevel()));
                    }
                    return levels + ", current " + identity(Minecraft.getInstance().level);
                });
                logHeld("dotf", () -> {
                    var mobs = (Collection<?>) field(Class.forName("net.teamabyssalofficial.registry.EntityRegistry"),
                            "FLOOD_FORMS").get(null);
                    var held = new StringBuilder("mobs " + mobs.size() + ", removed "
                            + mobs.stream().filter(mob -> ((Entity) mob).isRemoved()).count() + ", levels "
                            + mobs.stream().map(mob -> ((Entity) mob).level()).distinct().map(ModTriggers::identity)
                                    .toList()
                            + ", rendered");
                    for (var renderer : Minecraft.getInstance().getEntityRenderDispatcher().renderers.values()) {
                        if (!renderer.getClass().getName().startsWith("net.teamabyssalofficial."))
                            continue;
                        for (var field : renderer.getClass().getDeclaredFields()) {
                            if (!Entity.class.isAssignableFrom(field.getType()))
                                continue;
                            field.setAccessible(true);
                            if (field.get(renderer) != null)
                                held.append(' ').append(identity(field.get(renderer)));
                        }
                    }
                    return held;
                });
                logHeld("apoli", () -> {
                    var held = new StringBuilder("elytra of");
                    var renderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers
                            .get(EntityType.ARMOR_STAND);
                    for (var layer : (Collection<?>) get(renderer, "layers")) {
                        if (layer instanceof ElytraLayer<?, ?>)
                            held.append(' ').append(identity(get(layer, "livingEntity")));
                    }
                    return held;
                });
                logHeld("trol_armor", () -> {
                    var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("trol_armor", "lowexo_chestplate"));
                    var renderer = get(item.getRenderPropertiesInternal(), "renderer");
                    return renderer == null ? "not rendered"
                            : "stack " + get(renderer, "currentStack") + ", entity "
                                    + identity(get(renderer, "currentEntity"));
                });
                logHeld("vss",
                        () -> "levels " + identities((Collection<?>) field(
                                Class.forName("dev.xantha.vss.common.BlockEntityTickerCompactor"), "REQUESTED_LEVELS")
                                .get(null))
                                + ", current " + identity(Minecraft.getInstance().level));
                logHeld("questlog", () -> {
                    var manager = field(Class.forName("org.infernalstudios.questlog.QuestlogClient"),
                            "QUEST_MANAGER_INSTANCE").get(null);
                    return "player " + identity(manager == null ? null : get(manager, "player")) + ", current "
                            + identity(Minecraft.getInstance().player);
                });
                logHeld("hexcasting", () -> {
                    var entities = (Map<?, ?>) field(Class.forName(
                            "at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient"),
                            "cachedExampleEntity").get(null);
                    return "levels " + identities(
                            entities.values().stream().map(entity -> ((Entity) entity).level()).distinct().toList())
                            + ", current " + identity(Minecraft.getInstance().level);
                });
                logHeld("smart_particles", () -> {
                    var particles = (Object[]) get(Minecraft.getInstance().particleEngine, "spHeapParticles");
                    var levels = new HashSet<String>();
                    if (particles != null) {
                        for (var particle : particles) {
                            if (particle != null)
                                levels.add(identity(get(particle, "level")));
                        }
                    }
                    return "levels " + levels + ", current " + identity(Minecraft.getInstance().level);
                });
                var server = Minecraft.getInstance().getSingleplayerServer();
                if (server != null) {
                    var players = server.getPlayerList().getPlayers();
                    logHeld("irons_restrictions", () -> {
                        var getData = Class.forName("com.relimer.ironsrestrictions.network.RarityData")
                                .getMethod("getPlayerRarityData", LivingEntity.class);
                        var held = new StringBuilder("players");
                        for (var player : players) {
                            var data = get(getData.invoke(null, player), "syncedRarityData");
                            held.append(' ').append(identity(data == null ? null : get(data, "livingEntity")));
                        }
                        return held + ", current " + identities(players);
                    });
                    logHeld("bandwidthoptimizer", () -> "players " + identities(((Map<?, ?>) field(
                            Class.forName("com.PinkCats.bandwidthoptimizer.integration.watut.ServerWatutClientStats"),
                            "CLIENTS").get(null)).keySet()) + ", current " + identities(players));
                }
                logHeld("sanitydim", () -> "players " + identities(((Map<?, ?>) Class.forName(
                        "croissantnova.sanitydim.entity.InnerEntitySpawner").getField("PLAYER_TO_SPAWN_TIMEOUT")
                        .get(null)).keySet()));
                logHeld("dynamictrees", () -> {
                    var levels = new StringBuilder("providers");
                    var providers = (Map<?, ?>) get(
                            Class.forName("com.ferreusveritas.dynamictrees.worldgen.DynamicTreeFeature")
                                    .getField("DISC_PROVIDER").get(null),
                            "providerMap");
                    for (var provider : providers.entrySet())
                        levels.append(' ').append(provider.getKey()).append(' ')
                                .append(identity(get(get(provider.getValue(), "radiusCoordinator"), "level")));
                    return levels;
                });
                logHeld("iceandfire", () -> {
                    var type = Class.forName("com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive");
                    var hives = new StringBuilder("levels of hives");
                    for (var feature : ForgeRegistries.FEATURES) {
                        if (type.isInstance(feature)) {
                            var hive = get(feature, "hive");
                            hives.append(' ').append(hive == null ? "none" : identity(get(hive, "world")));
                        }
                    }
                    return hives;
                });
                logHeld("simplybows", () -> "levels " + identities(((Map<?, ?>) field(Class.forName(
                        "net.sweenus.simplybows.world.EarthChaosSunderManager"), "NEXT_ORPHAN_VISUAL_CLEANUP_TICK")
                        .get(null)).keySet()));
                logHeld("simplybows", () -> {
                    var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("simplybows", "bee_arrow"));
                    var renderers = (Map<?, ?>) field(EntityRenderDispatcher.class, "renderers")
                            .get(Minecraft.getInstance().getEntityRenderDispatcher());
                    return "bee " + identity(get(renderers.get(type), "renderBee"));
                });
                logHeld("geckolib", () -> "synced " + identities(((Map<?, ?>) field(Class.forName(
                        "software.bernie.geckolib.network.GeckoLibNetwork"), "SYNCED_ANIMATABLES").get(null)).values()
                        .stream().filter(Entity.class::isInstance).toList()));
                logHeld("immersivescreens", () -> "screens " + identities(((Map<?, ?>) field(Class.forName(
                        "dev.vitral.immersivescreens.ScreenFx"), "STATES").get(null)).keySet()));
                logHeld("sounds", () -> "slot " + identity(Class.forName("dev.imb11.sounds.util.MixinStatics")
                        .getField("CURRENT_SLOT").get(null)));
                logHeld("presencefootsteps", () -> {
                    var engine = get(
                            Class.forName("eu.ha3.presencefootsteps.PresenceFootsteps").getMethod("getInstance")
                                    .invoke(null),
                            "engine");
                    var pending = get(get(get(get(engine, "isolator"), "acoustics"), "soundPlayer"), "pending");
                    return "pending " + ((Collection<?>) pending).size() + ", cached "
                            + ((Map<?, ?>) get(get(engine, "solver"), "associationCache")).size();
                });
                logHeld("xaeroworldmap", () -> {
                    var support = Class.forName("xaero.map.mods.SupportMods").getField("xaeroMinimap").get(null);
                    return "waypoint world " + identity(get(support, "mouseBlockWaypointWorld"));
                });
                logHeld("musketmod", () -> {
                    var models = new StringBuilder("last rendered");
                    var renderers = (Map<?, ?>) field(EntityRenderDispatcher.class, "renderers")
                            .get(Minecraft.getInstance().getEntityRenderDispatcher());
                    for (var type : new EntityType<?>[] { EntityType.ZOMBIE, EntityType.SKELETON }) {
                        var model = ((LivingEntityRenderer<?, ?>) renderers.get(type)).getModel();
                        models.append(' ').append(identity(get(model, "entity")));
                    }
                    return models;
                });
                for (var map : new String[] { "ENTITY_MAP", "ENTITY_MAP2" })
                    logHeld("cardinal", () -> {
                        var entities = (Map<?, ?>) Class.forName("net.jaijorlon.cardinal.util.GCUtil").getField(map)
                                .get(null);
                        return map + " " + entities.size() + ", of the client "
                                + entities.values().stream().filter(entity -> ((Entity) entity).level().isClientSide())
                                        .count();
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

    /** The mobs that use the paths of Citadel, or of the copy in Ice and Fire */
    private static List<Mob> pathMobs(String modId, MinecraftServer server) {
        var type = modId.equals("citadel") ? "alexsmobs:leafcutter_ant" : "iceandfire:myrmex_worker";
        var mobs = new ArrayList<Mob>();
        if (server == null)
            return mobs;
        for (var level : server.getAllLevels()) {
            for (var entity : level.getAllEntities()) {
                if (entity instanceof Mob mob && EntityType.getKey(entity.getType()).toString().equals(type))
                    mobs.add(mob);
            }
        }
        return mobs;
    }

    private static String levelOf(Object particle) {
        try {
            return identity(get(particle, "level"));
        } catch (ReflectiveOperationException e) {
            return e.toString();
        }
    }

    private static Collection<String> identities(Collection<?> values) {
        return values.stream().map(ModTriggers::identity).toList();
    }

    private static String identity(Object value) {
        return value == null ? "null"
                : value.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(value));
    }

    private static void visitHut(ServerLevel level, boolean cancelled) throws ReflectiveOperationException {
        var pathfinding = "com.minecolonies.core.entity.pathfinding.";
        var citizen = (Mob) BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation("minecolonies:citizen"))
                .create(level);
        citizen.setPos(2.5, 200, 2.5);
        var ai = Class.forName("com.minecolonies.core.entity.ai.minimal.EntityAICitizenChild").getConstructor(
                citizen.getClass()).newInstance(citizen);
        var job = Class.forName(pathfinding + "pathjobs.PathJobMoveToLocation").getConstructor(Level.class,
                BlockPos.class, BlockPos.class, int.class, Mob.class).newInstance(level, new BlockPos(2, 200, 2),
                        new BlockPos(14, 200, 14), 100, citizen);
        var result = job.getClass().getMethod("getResult").invoke(job);
        field(ai.getClass(), "visitingPath").set(ai, result);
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

    private static Method method(Object object, String name) {
        return method(object.getClass(), name);
    }

    private static Method method(Class<?> clazz, String name) {
        var method = Arrays.stream(clazz.getMethods()).filter(each -> each.getName().equals(name) && !each.isBridge())
                .findFirst().orElseThrow();
        method.setAccessible(true);
        return method;
    }

    private static void guarded(String modId, Trigger trigger) {
        var required = switch (modId) {
            case "iceandfire_path" -> "iceandfire";
            case "customnpcs_level", "customnpcs_moved" -> "customnpcs";
            case "create_schematic" -> "create";
            case "questlog_server" -> "questlog";
            case "hexal_links" -> "hexal";
            case "citadel_book" -> "alexsmobs";
            case "palladium_geckolib" -> "palladium";
            case "lightmanscurrency_chest" -> "lightmanscurrency";
            default -> modId;
        };
        if (!modId.equals("held") && !modId.equals("resources") && !modId.equals("remote_player")
                && !ModList.get().isLoaded(required))
            return;
        try {
            trigger.run();
            LeakTest.log("TRIGGERED " + modId);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LeakTest.logError("FAILED trigger " + modId, e);
        }
    }

    private static boolean footstepsOfOtherPort() {
        return ModList.get().getModContainerById("presencefootsteps").orElseThrow().getModInfo().getVersion()
                .toString().startsWith("1.0.");
    }

    // How many chunks of the region of a path are not the ones of the level anymore
    private static String chunksOf(Object region, ServerLevel level) throws IllegalAccessException {
        var rows = (ChunkAccess[][]) ObfuscationReflectionHelper.findField(PathNavigationRegion.class, "f_47160_")
                .get(region);
        var chunks = Arrays.stream(rows).flatMap(Arrays::stream).filter(LevelChunk.class::isInstance).toList();
        var loaded = ObfuscationReflectionHelper.findField(LevelChunk.class, "f_62775_");
        int unloaded = 0;
        for (var chunk : chunks) {
            if (!loaded.getBoolean(chunk))
                unloaded++;
        }
        return "with " + chunks.size() + " chunks from " + (chunks.isEmpty() ? "nowhere" : chunks.get(0).getPos())
                + ", " + unloaded + " unloaded, tickets " + ticketsNear(chunks, level);
    }

    // What keeps these chunks loaded, a ticket also loads the chunks around it
    private static List<String> ticketsNear(List<ChunkAccess> chunks, ServerLevel level) throws IllegalAccessException {
        if (chunks.isEmpty())
            return List.of();
        var center = chunks.get(chunks.size() / 2).getPos();
        var tickets = (Map<Long, ?>) ObfuscationReflectionHelper.findField(DistanceManager.class, "f_140761_")
                .get(level.getChunkSource().chunkMap.getDistanceManager());
        return level.getServer().submit(() -> tickets.entrySet().stream()
                .filter(entry -> center.getChessboardDistance(new ChunkPos(entry.getKey())) < 24)
                .map(entry -> new ChunkPos(entry.getKey()) + " " + entry.getValue()).limit(6).toList()).join();
    }

    private static Mob customNpc(MinecraftServer server) {
        for (var entity : server.overworld().getAllEntities()) {
            if (entity instanceof Mob mob && entity.getClass().getName().equals("noppes.npcs.entity.EntityCustomNpc"))
                return mob;
        }
        throw new IllegalStateException("No NPC");
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> trackedByVoxyWorldGen() throws ReflectiveOperationException {
        return (Collection<Object>) get(field(Class.forName("com.ethan.voxyworldgenv2.core.PlayerTracker"), "INSTANCE")
                .get(null), "players");
    }

    private static Object getter(Object object, String name) throws ReflectiveOperationException {
        return object.getClass().getMethod(name).invoke(object);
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

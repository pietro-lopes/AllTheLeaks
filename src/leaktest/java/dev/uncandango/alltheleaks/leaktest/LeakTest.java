package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
//? if forge {
/*import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.ForgeConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
//?}
//? if 1.21.1 {
/*import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.neoforged.neoforge.common.NeoForgeConfig;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

/**
 * Goes through a list of steps, one after the other. They come from {@code /atltest run} or from the lines of
 * {@code atltest.txt} in the game directory, which also works from the title screen. The steps are in {@link #run}.
 * <p>
 * It only touches the world it created itself, see {@link #inTestWorld}.
 */
//? if forge {
/*@Mod("atlleaktest")
*///?} else {
@Mod(value = "atlleaktest", dist = Dist.CLIENT)
//?}
public class LeakTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("AtlLeakTest");
    private static final String WORLD = "atl-leaktest";
    private static final String MARKER = "created-by-atlleaktest";
    private static final Path STEPS_FILE = Path.of("atltest.txt");
    private static final String FTB_BYPASS = "ftbchunks admin bypass_protection";
    //? if <=1.20.1 {
    /*private static final String BYPASS_ANSWER = "bypass_protection = ";
    private static final String BYPASS_ON = "true";
    private static final String BYPASS_OFF = "false";
    *///?} else {
    private static final String BYPASS_ANSWER = "Bypass Protection:";
    private static final String BYPASS_ON = "Enabled";
    private static final String BYPASS_OFF = "Disabled";
    //?}
    //? if <=1.21.1 {
    /*private static final String TOLERANT = "tolerant\n";
    private static final String MOB_SPAWNING = "doMobSpawning";
    *///?} else {
    private static final String TOLERANT = "";
    private static final String MOB_SPAWNING = "spawn_mobs";
    //?}
    // These work outside of the test world
    private static final Set<String> ANYWHERE = Set.of("run", "wait", "world", "create", "joined", "leave", "release",
            "stop", "screen", "press", "shot", "searched", "connect");
    // What also works on the server of the "connect" step
    private static final Set<String> ON_LOCAL_SERVER = Set.of("c", "inventory", "close");
    private static final String LOCAL_SERVER = "127.0.0.1";

    private static final String REJOIN = """
            wait 200
            leave
            wait 100
            world
            joined
            wait 200
            tp minecraft:the_nether
            tp minecraft:overworld
            tp minecraft:the_nether
            wait 600
            """;
    // Mods such as BetterF3 keep what they showed
    //? if 1.21.1 {
    /*private static final String DEBUG_SCREEN = """
            hud on
            f3
            wait 40
            f3
            """;
    *///?} else {
    private static final String DEBUG_SCREEN = "";
    //?}
    private static final String SETUP = """
            leave
            wait 100
            world
            joined
            """ + TOLERANT + """
            wait 200
            s gamemode creative @a
            tp minecraft:overworld
            bypass
            """ + DEBUG_SCREEN + "s gamerule " + MOB_SPAWNING + " false\n" + """
            inventory
            wait 40
            close
            check
            """;
    private static final String PASSES = """
            tour
            tp minecraft:overworld
            platform
            wait 40
            entities
            wait 100
            platform
            wait 40
            blocks
            recipes
            """;
    private static final String SCOUT_PASSES = PASSES.replace("tour", "scout tour").replace("entities",
            "scout entities").replace("blocks", "scout blocks").replace("recipes", "scout recipes") + "scouted\n";
    // Another player that joins and leaves, they meet on the platform. Last, a new local player can replace what still holds the other one
    //? if 1.21.1 {
    /*private static final String REMOTE_PLAYER = """
            platform
            wait 100
            bot join
            settle
            wait 100
            bot leave
            wait 100
            """;
    *///?} else {
    private static final String REMOTE_PLAYER = "";
    //?}
    // Further than the chunks that the client keeps, so it leaves all of them behind in the same level.
    // They are only replaced once the new chunks are generated. More than once, so what grows each time stands out
    // From above the roof of the Nether, or the players end up in lava
    private static final String TELEPORT = "platform\nwait 40\n" + """
            s execute as @a at @s run tp @s ~1000 ~ ~
            wait 600
            """.repeat(3) + "wait 600\n";
    // The player leaves and joins again before the search, what is replaced by then is not a leak
    private static final String SEARCH = REJOIN + "check\n" + TELEPORT + REMOTE_PLAYER + "settle\nc atl find_leaks delete_dump\n";

    private static final ArrayDeque<String> STEPS = new ArrayDeque<>();
    private static int ticks;
    private static int pause;
    private static int waited;
    private static CompletableFuture<Void> reload;
    private static long reloadStart;
    private static int jeiStarts;
    private static int jeiWaited;
    private static int deadTicks;
    private static int screenRounds;
    // How many times the server still has to catch up, and what it answered
    private static int settleRounds;
    private static int settleTicks;
    private static volatile boolean serverAnswered;
    private static volatile int answerTick;
    private static int screenTicks;
    private static Screen lastScreen;
    private static String lastServerError;
    private static String targetDimension;
    private static String bypassAnswer = "";
    private static boolean creating;
    private static boolean started;
    // The scouting began in an earlier start of the game
    private static boolean resumed;
    private static boolean resetOverworld;
    private static ItemPass pass;
    // A leak on purpose, to test find_leaks itself
    private static Object held;

    public LeakTest() {
        //? if forge {
        /*if (FMLEnvironment.dist != Dist.CLIENT)
            return;
        LightGraphics.apply();
        var gameBus = MinecraftForge.EVENT_BUS;
        *///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        //? if 1.21.1
        /*LightGraphics.apply();*/
        gameBus.addListener(LeakTest::tick);
        gameBus.addListener(LeakTest::readBypassAnswer);
        gameBus.addListener(LeakTest::registerCommands);
        //? if 1.21.1 {
        /*gameBus.addListener(LeakTest::fixDatabankRace);
        *///?}
    }

    public static void log(String message) {
        LOGGER.info(message);
    }

    static void logError(String message, Throwable error) {
        LOGGER.error(message, error);
    }

    /** The same error can come back every tick until its block is removed, so it is only logged once in a row */
    public static void serverError(RuntimeException error) {
        var cause = String.valueOf(error.getCause() == null ? error : error.getCause());
        if (!cause.equals(lastServerError))
            logError("SERVER ERROR", error);
        lastServerError = cause;
    }

    static String dimensionId(ResourceKey<Level> dimension) {
        //? if <=1.21.1 {
        /*return dimension.location().toString();
        *///?} else {
        return dimension.identifier().toString();
        //?}
    }

    /** Whether there are steps left or a pass is going on, after that the test world can be played as any other */
    public static boolean isRunning() {
        return !STEPS.isEmpty() || pass != null || targetDimension != null || creating;
    }

    /** True only in the world that has the marker file, which is written when this mod creates the world */
    public static boolean inTestWorld() {
        var server = Minecraft.getInstance().getSingleplayerServer();
        return server != null && Files.exists(server.getWorldPath(LevelResource.ROOT).resolve(MARKER));
    }

    private static boolean onLocalServer() {
        var server = Minecraft.getInstance().getCurrentServer();
        return server != null && server.ip.equals(LOCAL_SERVER);
    }

    static void serverCommand(String command) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(), command));
    }

    // Not with the kill command, an entity that throws when it dies would keep it from killing the others
    static void killEntities() {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> {
            for (var level : server.getAllLevels()) {
                var entities = new ArrayList<Entity>();
                level.getAllEntities().forEach(entities::add);
                for (var entity : entities) {
                    if (entity instanceof Player || !entity.isAlive())
                        continue;
                    try {
                        //? if <=1.21.1 {
                        /*entity.kill();
                        *///?} else {
                        entity.kill(level);
                        //?}
                    } catch (RuntimeException e) {
                        log("CAN'T KILL " + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()) + ", removed it: "
                                + e);
                        entity.discard();
                    }
                }
            }
        });
    }

    /** Goes back to the dimension the pass runs in */
    static void waitForDimension(String dimension) {
        targetDimension = dimension;
        waited = 0;
    }

    static void pause(int ticks) {
        pause = ticks;
    }

    static void stop(String reason) {
        STEPS.clear();
        endPass();
        targetDimension = null;
        settleRounds = 0;
        pause = 0;
        log("STOPPED " + reason);
    }

    private static void endPass() {
        if (pass != null)
            Progress.forgetCurrent();
        pass = null;
    }

    private static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("atltest").then(Commands.literal("run").executes(context -> {
            STEPS.add("run");
            return 1;
        })).then(Commands.literal("skip").executes(context -> {
            endPass();
            return 1;
        })).then(Commands.literal("abort").executes(context -> {
            stop("by command");
            return 1;
        })));
    }

    private static void addFirst(String steps) {
        var lines = steps.lines().toList();
        for (int i = lines.size() - 1; i >= 0; i--)
            STEPS.addFirst(lines.get(i));
    }

    private static void readStepsFile() throws IOException {
        if (!started) {
            started = true;
            // There is no game yet when the mods are made
            //? if >1.21.1
            LightGraphics.apply();
            // Goes on by itself after a crash
            if (Progress.interrupted() && !Files.exists(STEPS_FILE))
                STEPS.add("run");
        }
        if (!Files.exists(STEPS_FILE))
            return;
        var lines = Files.readAllLines(STEPS_FILE).stream().map(String::trim).filter(line -> !line.isEmpty()).toList();
        boolean busy = !STEPS.isEmpty() || pass != null;
        if (lines.equals(List.of("abort"))) {
            // Not a crash, so what was tested is not skipped the next time
            Progress.forgetCurrent();
            stop("by file");
        } else if (lines.equals(List.of("skip"))) {
            endPass();
        } else if (busy) {
            return;
        } else {
            STEPS.addAll(lines);
            log("read " + lines.size() + " steps");
        }
        Files.delete(STEPS_FILE);
    }

    //? if <=1.20.1 {
    /*private static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;
    *///?} else {
    private static void tick(ClientTickEvent.Post event) {
    //?}
        var minecraft = Minecraft.getInstance();
        try {
            if (ticks++ % 20 == 0)
                readStepsFile();
            if (STEPS.isEmpty() && pass == null && targetDimension == null && !creating)
                return;

            minecraft.options.pauseOnLostFocus = false;
            boolean joined = minecraft.player != null && minecraft.level != null;
            if (!joined) {
                if (pass != null) {
                    // Kicked out of the world by what was tested
                    log("LEFT THE WORLD during a test");
                    pass = null;
                    STEPS.clear();
                    // When the server crashed, the game ends a moment later and goes on after the next start
                    STEPS.add("wait 200");
                    STEPS.add("run");
                }
                targetDimension = null;
                if (minecraft.getOverlay() != null)
                    return;
                confirmScreens(minecraft);
            } else if (creating) {
                creating = false;
                Files.createFile(
                        minecraft.getSingleplayerServer().getWorldPath(LevelResource.ROOT).resolve(MARKER));
                log("created " + WORLD);
            }
            if (joined && inTestWorld() && minecraft.player.isDeadOrDying()) {
                if (++deadTicks == 40) {
                    log("respawn");
                    minecraft.player.respawn();
                    minecraft.setScreen(null);
                }
                return;
            }
            deadTicks = 0;
            if (pause > 0) {
                pause--;
                return;
            }
            if (targetDimension != null) {
                if (dimensionId(minecraft.level.dimension()).equals(targetDimension)) {
                    pause = 100;
                } else if (++waited < 2400) {
                    return;
                } else {
                    log("NEVER ARRIVED in " + targetDimension);
                }
                targetDimension = null;
                return;
            }
            if (settleRounds > 0) {
                settle(minecraft.getSingleplayerServer());
                return;
            }
            if (pass != null) {
                if (pass.tick(minecraft))
                    pass = null;
                return;
            }
            if (!STEPS.isEmpty())
                run(minecraft, joined, STEPS.poll());
        } catch (Throwable e) {
            LOGGER.error("Step failed", e);
            // The server can be crashing right now, so what is tested is not forgotten
            pass = null;
            stop("because of an error");
        }
    }

    /** Its tasks run in order, so everything that waited before is done once it answers. Then it gets a few ticks */
    private static void askServer(MinecraftServer server) {
        serverAnswered = false;
        server.execute(() -> {
            answerTick = server.getTickCount();
            serverAnswered = true;
        });
    }

    private static void settle(MinecraftServer server) {
        if (server == null) {
            settleRounds = 0;
        } else if (++settleTicks > 12000) {
            log("STILL BEHIND, the search can find what is not a leak");
            settleRounds = 0;
        } else if (serverAnswered && server.getTickCount() - answerTick >= 3) {
            if (--settleRounds > 0)
                askServer(server);
            else
                log("settled after " + settleTicks + " ticks");
        }
    }

    private static void run(Minecraft minecraft, boolean joined, String line) throws IOException {
        // The scout variant of a step leaves out what passed before, and writes down what passes
        boolean scouting = line.startsWith("scout ");
        if (scouting)
            line = line.substring("scout ".length());
        var parts = line.split(" ", 2);
        var step = parts[0];
        var argument = parts.length > 1 ? parts[1] : "";
        if (!ANYWHERE.contains(step) && !inTestWorld() && !(ON_LOCAL_SERVER.contains(step) && onLocalServer())) {
            throw new IllegalStateException("\"" + line + "\" only runs in the test world");
        }
        if (!step.equals("passed") && !step.equals("reloaded") && !step.equals("searched") && !step.equals("joined") && !step.equals("create") && !step.equals("bypassed"))
            log("step " + (scouting ? "scout " : "") + line);
        switch (step) {
            // Scouts the pack first when that was not done yet
            case "run" -> {
                if (Progress.interrupted()) {
                    Progress.skipCulprit();
                    resetOverworld = true;
                }
                resumed = !Progress.passed().isEmpty();
                addFirst(SETUP + (Progress.scouted() ? PASSES : SCOUT_PASSES) + SEARCH);
            }
            // When nothing crashed, everything was tested since the game started and there is nothing to repeat
            case "scouted" -> {
                Progress.scoutingDone();
                log("SCOUTING DONE" + (resumed ? ", now everything in one go" : ""));
                if (resumed)
                    addFirst(PASSES);
            }
            case "wait" -> pause = Integer.parseInt(argument);
            // A slow server is behind, and what waits in its queue looks like a leak
            case "settle" -> {
                settleRounds = 3;
                settleTicks = 0;
                askServer(minecraft.getSingleplayerServer());
            }
            // Opens the test world, creates it when there is none
            case "world" -> {
                var folder = minecraft.gameDirectory.toPath().resolve("saves").resolve(WORLD);
                if (joined) {
                    throw new IllegalStateException("leave the world first");
                } else if (minecraft.getSingleplayerServer() != null) {
                    // Still saving
                    STEPS.addFirst(line);
                    pause = 20;
                } else if (Files.exists(folder.resolve(MARKER))) {
                    if (resetOverworld)
                        resetOverworld(folder);
                    //? if <=1.20.1 {
                    /*minecraft.createWorldOpenFlows().loadLevel(new TitleScreen(), WORLD);
                    *///?} else {
                    minecraft.createWorldOpenFlows().openWorld(WORLD, () -> log("open cancelled"));
                    //?}
                } else if (Files.exists(folder)) {
                    throw new IllegalStateException(folder + " was not created by this mod");
                } else {
                    //? if <=1.21.1 {
                    /*CreateWorldScreen.openFresh(minecraft, new TitleScreen());
                    *///?} else {
                    CreateWorldScreen.openFresh(minecraft, () -> log("create cancelled"));
                    //?}
                    STEPS.addFirst("create");
                }
            }
            case "create" -> {
                if (minecraft.screen instanceof CreateWorldScreen screen) {
                    var state = screen.getUiState();
                    state.setName(WORLD);
                    state.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
                    //? if <=1.20.1 {
                    /*state.setAllowCheats(true);
                    *///?} else {
                    state.setAllowCommands(true);
                    //?}
                    var button = findButton(screen, Component.translatable("selectWorld.create").getString());
                    if (button == null) {
                        // Vaskar's Remains locks the button until its box is ticked
                        tickBoxes(screen);
                        STEPS.addFirst(line);
                        pause = 20;
                        return;
                    }
                    creating = true;
                    press(button);
                } else {
                    STEPS.addFirst(line);
                    pause = 20;
                }
            }
            // Joins the dedicated server on this computer, it has to run already
            case "connect" -> {
                if (joined) {
                    throw new IllegalStateException("leave the world first");
                } else if (minecraft.getSingleplayerServer() != null) {
                    // Still saving
                    STEPS.addFirst(line);
                    pause = 20;
                } else {
                    //? if <=1.20.1 {
                    /*ConnectScreen.startConnecting(new TitleScreen(), minecraft, ServerAddress.parseString(LOCAL_SERVER),
                            new ServerData("Leak test", LOCAL_SERVER, false), false);
                    *///?} else {
                    ConnectScreen.startConnecting(new TitleScreen(), minecraft, ServerAddress.parseString(LOCAL_SERVER),
                            new ServerData("Leak test", LOCAL_SERVER, ServerData.Type.OTHER), false, null);
                    //?}
                }
            }
            case "joined" -> {
                if (joined && minecraft.screen != null && inTestWorld() && ++screenRounds > 15) {
                    // Some mods greet the player with a screen that stays open
                    log("CLOSED " + minecraft.screen.getClass().getName());
                    minecraft.setScreen(null);
                }
                if (!joined || minecraft.screen != null) {
                    STEPS.addFirst(line);
                    pause = 20;
                } else {
                    screenRounds = 0;
                }
            }
            case "leave" -> {
                if (joined) {
                    //? if <=1.21.1 {
                    /*// Same as the button of the pause menu
                    minecraft.level.disconnect();
                    *///?} else {
                    minecraft.disconnectFromWorld(Component.literal("Leak test"));
                    //?}
                    //? if 1.21.1 {
                    /*minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
                    *///?}
                    //? if <=1.20.1 {
                    /*minecraft.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
                    *///?}
                    //? if <=1.21.1 {
                    /*minecraft.setScreen(new TitleScreen());
                    *///?}
                }
            }
            // Same as /reload, but goes on when it is done: first the server, then JEI, which starts last on the client
            case "reload" -> {
                var server = minecraft.getSingleplayerServer();
                reload = CompletableFuture.supplyAsync(
                        () -> server.reloadResources(server.getPackRepository().getSelectedIds()), server)
                        .thenCompose(future -> future);
                reloadStart = System.currentTimeMillis();
                jeiStarts = ModList.get().isLoaded("jei") ? JeiRecipes.starts : -1;
                STEPS.addFirst("reloaded");
            }
            case "reloaded" -> {
                // Throws when the reload failed
                boolean server = reload.isDone() && reload.join() == null;
                long seconds = (System.currentTimeMillis() - reloadStart) / 1000;
                if (server && (jeiStarts < 0 || JeiRecipes.starts > jeiStarts)) {
                    log("RELOADED after " + seconds + " s");
                    reload = null;
                } else if (seconds > 900) {
                    throw new IllegalStateException("The reload is not done on the " + (server ? "client" : "server"));
                } else {
                    STEPS.addFirst(line);
                    pause = 20;
                }
            }
            case "s" -> serverCommand(argument);
            case "c" -> minecraft.player.connection.sendCommand(argument);
            case "tp" -> {
                serverCommand("execute in " + argument + " run tp @a 8 120 8");
                waitForDimension(argument);
            }
            // High in the air, on the ground there can be water, which washes blocks away. Entities can't break bedrock
            case "platform" -> {
                var dimension = dimensionId(minecraft.level.dimension());
                serverCommand("execute in " + dimension + " run fill 0 199 0 16 199 16 bedrock");
                serverCommand("execute in " + dimension + " run fill 0 200 0 16 206 16 air");
                serverCommand("execute in " + dimension + " run tp @a 8 200 8");
            }
            // Every dimension once
            case "tour" -> {
                var skipped = Progress.skipped("");
                var passed = scouting ? Progress.passed() : Set.of();
                var dimensions = new TreeSet<String>();
                STEPS.addFirst("toured");
                minecraft.getSingleplayerServer().levelKeys().forEach(
                        key -> dimensions.add(dimensionId(key)));
                dimensions.stream().map(dimension -> "dimension " + dimension).filter(
                        key -> !skipped.test(key) && !passed.contains(key)).forEach(
                                key -> STEPS.addFirst((scouting ? "scout " : "") + key));
            }
            case "dimension" -> {
                Progress.started(line);
                serverCommand("execute in " + argument + " run tp @a 8 120 8");
                waitForDimension(argument);
                if (scouting)
                    STEPS.addFirst("passed " + line);
            }
            case "passed" -> Progress.addPassed(argument);
            case "toured" -> Progress.forgetCurrent();
            // FTB Chunks protects the spawn. The command is a toggle, so it is sent again when it turned the bypass off
            case "bypass" -> {
                if (ModList.get().isLoaded("ftbchunks")) {
                    bypassAnswer = "";
                    waited = 0;
                    minecraft.player.connection.sendCommand(FTB_BYPASS);
                    STEPS.addFirst("bypassed");
                }
            }
            case "bypassed" -> {
                if (bypassAnswer.contains(BYPASS_ON))
                    return;
                if (++waited > 60)
                    throw new IllegalStateException("no bypass: " + bypassAnswer);
                STEPS.addFirst(line);
                pause = 20;
            }
            //? if forge {
            /*// What fails to tick is removed, instead of crashing the game. It is a server config, so only of this world
            case "tolerant" -> {
                ForgeConfig.SERVER.removeErroringEntities.set(true);
                ForgeConfig.SERVER.removeErroringBlockEntities.set(true);
            }
            *///?}
            //? if 1.21.1 {
            /*// What fails to tick is removed, instead of crashing the game. The config is shared by all worlds, so this
            // is not saved and only lasts until the game is closed
            case "tolerant" -> {
                NeoForgeConfig.SERVER.removeErroringEntities.set(true);
                NeoForgeConfig.SERVER.removeErroringBlockEntities.set(true);
            }
            *///?}
            // An earlier run can leave the world or the game in a state in which the passes do less than they should
            case "check" -> {
                var problems = new ArrayList<String>();
                if (!minecraft.player.isCreative())
                    problems.add("the player is not in creative");
                if (!minecraft.player.isAlive())
                    problems.add("the player is dead");
                if (minecraft.options.hideGui)
                    problems.add("the HUD is hidden");
                if (minecraft.options.renderDistance().get() < 8)
                    problems.add("the render distance is " + minecraft.options.renderDistance().get());
                if (!problems.isEmpty())
                    throw new IllegalStateException("The test would not be valid: " + String.join(", ", problems));
                log("CHECK passed");
            }
            case "inventory" -> minecraft.setScreen(new InventoryScreen(minecraft.player));
            case "close" -> {
                minecraft.player.closeContainer();
                minecraft.setScreen(null);
            }
            case "blocks", "entities" -> pass = new ItemPass(minecraft, step.equals("blocks"), scouting,
                    argument);
            // Every category of JEI once, only the first page
            case "recipes" -> {
                if (!ModList.get().isLoaded("jei")) {
                    log("no JEI, no recipes");
                } else if (JeiRecipes.isReady()) {
                    jeiWaited = 0;
                    // Also when only this step is run again after a crash
                    if (Progress.interrupted())
                        Progress.skipCulprit();
                    var skipped = Progress.skipped(argument);
                    var passed = scouting ? Progress.passed() : Set.of();
                    var categories = JeiRecipes.categories().stream().map(id -> "recipe " + id).filter(
                            key -> !skipped.test(key) && !passed.contains(key)).toList();
                    log("recipes " + categories.size());
                    STEPS.addFirst("toured");
                    STEPS.addFirst("close");
                    for (int i = categories.size() - 1; i >= 0; i--)
                        STEPS.addFirst((scouting ? "scout " : "") + categories.get(i));
                } else if (++jeiWaited > 180) {
                    jeiWaited = 0;
                    log("JEI NEVER STARTED, no recipes");
                } else {
                    STEPS.addFirst(scouting ? "scout " + line : line);
                    pause = 20;
                }
            }
            case "recipe" -> {
                Progress.started(line);
                try {
                    JeiRecipes.show(argument);
                    if (minecraft.screen == null)
                        log("NOT SHOWN " + line);
                } catch (RuntimeException e) {
                    logError("FAILED " + line, e);
                }
                // Long enough for a few frames
                pause = 5;
                if (scouting)
                    STEPS.addFirst("passed " + line);
            }
            // Same as F1
            case "hud" -> minecraft.options.hideGui = argument.equals("off");
            //? if 1.21.1 {
            /*case "bot" -> {
                if (argument.equals("join"))
                    ModTriggers.botJoin();
                else
                    ModTriggers.botLeave();
            }
            // Shows or hides the debug screen
            case "f3" -> minecraft.getDebugOverlay().toggleOverlay();
            *///?}
            //? if <=1.21.1 {
            /*case "trigger" -> ModTriggers.trigger(argument);
            *///?}
            case "screen" -> ScreenSteps.open();
            case "press" -> ScreenSteps.press(argument);
            case "shot" -> ScreenSteps.shot(argument);
            case "searched" -> {
                if (dev.uncandango.alltheleaks.heap.FindLeaks.isRunning()) {
                    STEPS.addFirst(line);
                    pause = 20;
                }
            }
            case "distance" -> minecraft.options.renderDistance().set(Integer.parseInt(argument));
            case "hold" -> held = minecraft.level;
            case "release" -> held = null;
            case "stop" -> minecraft.stop();
            default -> throw new IllegalArgumentException("unknown step " + line);
        }
    }

    //? if 1.21.1 {
    /*// Databank shares this map between the client and the server. When both use it at once, the player never gets
    // into the world and the game waits forever. The data packs, which replace the map, are loaded by now
    @SuppressWarnings("unchecked")
    private static void fixDatabankRace(ServerAboutToStartEvent event) {
        if (!creating && !inTestWorld())
            return;
        if (!ModList.get().isLoaded("databank"))
            return;
        try {
            var field = Class.forName("com.cmdpro.databank.hidden.HiddenManager").getField("hidden");
            var map = (Map<Object, Object>) field.get(null);
            if (!(map instanceof ConcurrentHashMap)) {
                field.set(null, new ConcurrentHashMap<>(map));
                log("made the hidden map of Databank concurrent");
            }
        } catch (ReflectiveOperationException e) {
            logError("could not fix the race of Databank", e);
        }
    }
    *///?}

    // What crashed can be saved in the chunks and would crash the game again
    private static void resetOverworld(Path world) throws IOException {
        log("reset the overworld of the test world");
        //? if <=1.21.1 {
        /*var overworld = world;
        *///?} else {
        var overworld = world.resolve("dimensions/minecraft/overworld");
        //?}
        for (var name : List.of("region", "entities", "poi")) {
            var folder = overworld.resolve(name);
            if (!Files.isDirectory(folder))
                continue;
            try (var files = Files.list(folder)) {
                for (var file : files.toList())
                    Files.delete(file);
            }
        }
        resetOverworld = false;
    }

    private static void readBypassAnswer(ClientChatReceivedEvent event) {
        var message = event.getMessage().getString();
        if (STEPS.isEmpty() || !message.contains(BYPASS_ANSWER) || !inTestWorld())
            return;
        bypassAnswer = message;
        if (message.contains(BYPASS_OFF)) {
            var minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.player.connection.sendCommand(FTB_BYPASS));
        }
    }

    // The warnings about experimental settings and the like, their first button goes on
    private static void confirmScreens(Minecraft minecraft) {
        var screen = minecraft.screen;
        if (screen != lastScreen) {
            lastScreen = screen;
            screenTicks = 0;
        }
        if (screen == null || !screen.getClass().getName().matches(".*(Confirm|Warning|Backup|Experimental).*"))
            return;
        if (++screenTicks != 40)
            return;
        var button = findButton(screen, null);
        if (button != null) {
            log("press " + button.getMessage().getString());
            press(button);
        }
    }

    private static void press(Button button) {
        //? if <=1.21.1 {
        /*button.onPress();
        *///?} else {
        button.onPress(null);
        //?}
    }

    private static void tickBoxes(ContainerEventHandler parent) {
        for (var child : parent.children()) {
            if (child instanceof Checkbox box && box.active && !box.selected()) {
                log("tick " + box.getMessage().getString());
                //? if <=1.21.1 {
                /*box.onPress();
                *///?} else {
                box.onPress(null);
                //?}
            }
        }
    }

    private static Button findButton(ContainerEventHandler parent, String text) {
        for (var child : parent.children()) {
            if (child instanceof Button button && button.active
                    && (text == null || button.getMessage().getString().equals(text))) {
                return button;
            }
            if (child instanceof ContainerEventHandler container) {
                var button = findButton(container, text);
                if (button != null)
                    return button;
            }
        }
        return null;
    }
}

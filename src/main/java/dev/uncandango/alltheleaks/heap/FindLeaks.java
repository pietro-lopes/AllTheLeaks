package dev.uncandango.alltheleaks.heap;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.sun.management.HotSpotDiagnosticMXBean;
import com.sun.management.OperatingSystemMXBean;
import dev.uncandango.alltheleaks.utils.Messages;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.heapleaks.HeapLeaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if forge {
/*import net.minecraftforge.fml.ModList;
*///?} else {
import net.neoforged.fml.ModList;
//?}

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.ClassReader;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.Config;
import org.spongepowered.asm.util.Annotations;

import javax.management.JMException;
import javax.management.ObjectName;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * The find_leaks command: dumps the heap and runs {@link HeapLeaks} on it in another process, so its memory and its
 * crashes stay out of the game. The report is uploaded to pastes.dev, to share it with a link. The dump and its index are kept to query them later, prune_dumps deletes them.
 * process_dump makes the report of an existing dump: one that has none, because the game was closed or the analysis failed, or
 * again to add what dominators found in it. dominators shows what
 * uses the memory of a dump, leaked or not, find_leaks dominators does both with one dump.
 */
public final class FindLeaks {
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final String DUMP = "temporary.hprof", INDEX = "temporary-index";
    private static final String KEPT_DUMP = "heap.hprof", KEPT_INDEX = "index";
    private static final String HISTOGRAM = "class_histogram.txt", LOG = "process.log", MODULES = "modules.txt", MIXINS = "mixins.txt", REPORT = "report.md";
    private static final String DOMINATORS = "dominators.md", DOMINATORS_DATA = "dominators.tsv", DOMINATORS_LOG = "dominators.log";
    private static final long MAX_MEMORY = 4096; // MB
    // The viewer renders the Markdown of a paste, pastes.dev only shows its source
    private static final String UPLOAD = "https://api.pastes.dev/post", VIEWER = "https://mods.uncandango.dev/pastes/";

    // Of the last run in this session, the next one compares its own with it
    private static volatile Path lastHistogram;

    private final Consumer<Component> receiver;
    private final Executor mainThread;
    private final boolean keepDump;

    // Of the last run in this session
    @Nullable
    private static volatile Path lastReport;
    @Nullable
    private static volatile String lastLink;

    private FindLeaks(CommandSourceStack source, Executor mainThread, boolean keepDump) {
        this(receiver(source, mainThread), mainThread, keepDump);
    }

    /** @param receiver must not hold the player, a level or a screen */
    private FindLeaks(Consumer<Component> receiver, Executor mainThread, boolean keepDump) {
        this.receiver = receiver;
        this.mainThread = mainThread;
        this.keepDump = keepDump;
    }

    // The source holds the player, who can die or change the dimension before the search ends. We would be the leak
    private static Consumer<Component> receiver(CommandSourceStack source, Executor mainThread) {
        if (!(mainThread instanceof MinecraftServer server)) return OnClient::send;
        if (!(source.getEntity() instanceof ServerPlayer player)) return source::sendSystemMessage;
        var id = player.getUUID();
        return message -> {
            var current = server.getPlayerList().getPlayer(id);
            if (current != null) current.sendSystemMessage(message);
        };
    }

    // Its own class, a dedicated server does not have the classes that it uses
    private static class OnClient {
        private static void send(Component message) {
            var player = Minecraft.getInstance().player;
            if (player != null) player.sendSystemMessage(message);
        }
    }

    /**
     * Has to be called after a refresh, it only looks at what is tracked now.
     *
     * @param mainThread runs the messages, they are sent minutes later from another thread
     * @param maxTickTime of the watchdog of a dedicated server, which also counts the time of the heap dump. 0 when there is none
     * @param risk who can lose the connection while the heap is dumped, null when nobody can or when it was confirmed
     * @param force makes the report also when nothing leaked
     * @param withDominators also looks for what uses the memory, for the same report
     */
    public static int run(CommandSourceStack source, Executor mainThread, long maxTickTime, boolean keepDump, Component risk, boolean force, boolean withDominators) {
        if (!force && Trackable.getSummary().values().stream().allMatch(Map::isEmpty)) return 1;
        if (maxTickTime > 0) {
            source.sendFailure(Messages.of("watchdog", maxTickTime / 1000));
            return 0;
        }
        if (risk != null) {
            askToConfirm(source, risk, "/atl find_leaks " + (force ? "force " : "") + (withDominators ? "dominators " : "") + (keepDump ? "" : "delete_dump ") + "confirm");
            return 0;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Messages.of("already_looking"));
            return 0;
        }
        var search = new FindLeaks(source, mainThread, keepDump);
        start(() -> search.search(force, withDominators));
        return 1;
    }

    /** The same for the screen of the client, which asks for the confirmation by itself. Also has to be called after a refresh */
    public static void runOnClient(Consumer<Component> receiver, boolean keepDump, boolean force, boolean withDominators) {
        if (!force && Trackable.getSummary().values().stream().allMatch(Map::isEmpty)) return;
        startOnClient(receiver, keepDump, search -> search.search(force, withDominators));
    }

    public static void pruneOnClient(Consumer<Component> receiver) {
        startOnClient(receiver, true, FindLeaks::pruneDumps);
    }

    private static void startOnClient(Consumer<Component> receiver, boolean keepDump, Consumer<FindLeaks> task) {
        if (!RUNNING.compareAndSet(false, true)) {
            receiver.accept(Messages.of("already_looking"));
            return;
        }
        var search = new FindLeaks(receiver, Minecraft.getInstance(), keepDump);
        start(() -> task.accept(search));
    }

    public static boolean isRunning() {
        return RUNNING.get();
    }

    @Nullable
    public static Path lastReport() {
        return lastReport;
    }

    /** Of the last report, null when it was not uploaded */
    @Nullable
    public static String lastLink() {
        return lastLink;
    }

    /** The folder with the reports */
    public static Path reportsFolder() {
        var root = root();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            AllTheLeaks.LOGGER.warn("Failed to create {}", root, e);
        }
        return root;
    }

    /** How much space a heap dump needs now, null when that is unknown */
    @Nullable
    public static Component space() {
        try {
            var dir = dumpDir(newRun(root())).getParent();
            while (dir != null && !Files.exists(dir)) dir = dir.getParent();
            if (dir == null) return null;
            var used = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
            return Messages.of("screen.space", gb(neededSpace(used)), gb(Files.getFileStore(dir).getUsableSpace()));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static void askToConfirm(CommandSourceStack source, Component risk, String command) {
        source.sendSystemMessage(Messages.of("confirm", risk, commandLink(command)).withStyle(ChatFormatting.GOLD));
    }

    /** Points to the command after a refresh, when there is something to find */
    public static void suggest(CommandSourceStack source) {
        if (Trackable.getSummary().values().stream().allMatch(Map::isEmpty)) return;
        source.sendSystemMessage(Messages.of("suggest_find_leaks", commandLink("/atl find_leaks")).withStyle(ChatFormatting.GOLD));
    }

    /** Only fills in the chat, sending it is up to the player */
    private static Component commandLink(String command) {
        //? if <=1.21.1 {
        /*var click = new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command);
        *///?} else {
        var click = new ClickEvent.SuggestCommand(command);
        //?}
        return Component.literal(command).withStyle(style -> style.withClickEvent(click).withColor(ChatFormatting.AQUA).withUnderlined(true));
    }

    /** Deletes the heap dumps and indexes of earlier runs, the reports stay */
    public static int prune(CommandSourceStack source, Executor mainThread) {
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Messages.of("looking_now"));
            return 0;
        }
        start(new FindLeaks(source, mainThread, true)::pruneDumps);
        return 1;
    }

    /** The argument of upload_report, for reports that were not uploaded because it failed or the game was closed */
    public static RequiredArgumentBuilder<CommandSourceStack, String> reportArgument(Function<CommandSourceStack, Executor> mainThread) {
        return Commands.argument("report", StringArgumentType.greedyString())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(reports(), builder))
                .executes(context -> upload(context.getSource(), mainThread.apply(context.getSource()), StringArgumentType.getString(context, "report")));
    }

    private static int upload(CommandSourceStack source, Executor mainThread, String report) {
        // Only what is suggested, the path must not reach any other file
        if (!reports().contains(report)) {
            source.sendFailure(Messages.of("no_report", report, shown(root())));
            return 0;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Messages.of("looking_now"));
            return 0;
        }
        var upload = new FindLeaks(source, mainThread, true);
        start(() -> upload.upload(root().resolve(report)));
        return 1;
    }

    /** The argument of process_dump: any heap dump, also of another instance. Suggests those without a report, and those with dominators to add to it */
    public static RequiredArgumentBuilder<CommandSourceStack, String> dumpArgument(Function<CommandSourceStack, Executor> mainThread) {
        return Commands.argument("dump", StringArgumentType.greedyString())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(dumps(run -> !Files.exists(run.resolve(REPORT)) || Files.exists(run.resolve(DOMINATORS))), builder))
                .executes(context -> process(context.getSource(), mainThread.apply(context.getSource()), StringArgumentType.getString(context, "dump")));
    }

    /** The argument of dominators: any heap dump, also of another instance. Suggests those that were kept */
    public static RequiredArgumentBuilder<CommandSourceStack, String> dominatorsArgument(Function<CommandSourceStack, Executor> mainThread) {
        return Commands.argument("dump", StringArgumentType.greedyString())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(dumps(run -> true), builder))
                .executes(context -> startWithDump(context.getSource(), mainThread.apply(context.getSource()), StringArgumentType.getString(context, "dump"), FindLeaks::dominators));
    }

    private static int process(CommandSourceStack source, Executor mainThread, String text) {
        return startWithDump(source, mainThread, text, FindLeaks::process);
    }

    private static int startWithDump(CommandSourceStack source, Executor mainThread, String text, BiConsumer<FindLeaks, Path> task) {
        Path dump;
        try {
            // Windows copies paths with quotes
            dump = AllTheLeaks.getGameDir().resolve(text.strip().replaceAll("^\"|\"$", "")).normalize();
        } catch (InvalidPathException e) {
            source.sendFailure(Messages.of("not_a_path", text));
            return 0;
        }
        if (!isHeapDump(dump)) {
            source.sendFailure(Messages.of("no_heap_dump", shown(dump)));
            return 0;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Messages.of("already_looking"));
            return 0;
        }
        // Kept, so that nothing deletes it
        var process = new FindLeaks(source, mainThread, true);
        start(() -> task.accept(process, dump));
        return 1;
    }

    private static boolean isHeapDump(Path file) {
        if (!Files.isRegularFile(file)) return false;
        try (var in = Files.newInputStream(file)) {
            return new String(in.readNBytes(12), StandardCharsets.US_ASCII).equals("JAVA PROFILE");
        } catch (IOException e) {
            AllTheLeaks.LOGGER.warn("Failed to read {}", file, e);
            return false;
        }
    }

    private static List<String> dumps(Predicate<Path> ofRun) {
        try {
            return runs(root()).stream().filter(ofRun).flatMap(run -> dumpDirs(run).stream())
                    .flatMap(dir -> Stream.of(dir.resolve(KEPT_DUMP), dir.resolve(DUMP))).filter(Files::isRegularFile).map(FindLeaks::shown).sorted().toList();
        } catch (IOException e) {
            AllTheLeaks.LOGGER.warn("Failed to list the heap dumps", e);
            return List.of();
        }
    }

    /** Paths of the reports, from the folder with all runs */
    private static List<String> reports() {
        try {
            return runs(root()).stream().filter(run -> Files.isRegularFile(run.resolve(REPORT))).map(FindLeaks::reportName).sorted().toList();
        } catch (IOException e) {
            AllTheLeaks.LOGGER.warn("Failed to list the reports", e);
            return List.of();
        }
    }

    private static String reportName(Path run) {
        return run.getFileName() + "/" + REPORT;
    }

    private static void start(Runnable task) {
        var thread = new Thread(() -> {
            try {
                task.run();
            } finally {
                RUNNING.set(false);
            }
        }, "AllTheLeaks find leaks");
        thread.setDaemon(true);
        thread.start();
    }

    private static Path root() {
        return AllTheLeaks.getLocal().resolve("find_leaks").toAbsolutePath();
    }

    /**
     * The folder with the dump and index of a run. With heapDumpDirectory set they are in a folder of our own in there,
     * under the name of the run, so that only dumps with a report in this instance are ever deleted.
     */
    private static Path dumpDir(Path run) {
        var configured = ATLProperties.get().heapDumpDirectory.strip();
        if (configured.isEmpty()) return run;
        return Path.of(configured).toAbsolutePath().resolve("alltheleaks_find_leaks").resolve(run.getFileName());
    }

    /** Also the folder of the run itself, for the dumps from before heapDumpDirectory was set */
    private static List<Path> dumpDirs(Path run) {
        return Stream.of(run, dumpDir(run)).distinct().filter(Files::isDirectory).toList();
    }

    private void pruneDumps() {
        var root = root();
        long before = 0, after = 0;
        int count = 0;
        try {
            for (var run : runs(root)) {
                var size = dumpSize(run);
                if (size == 0) continue;
                count++;
                before += size;
                try {
                    deleteDumps(run, DUMP, INDEX);
                    deleteDumps(run, KEPT_DUMP, KEPT_INDEX);
                } catch (IOException e) {
                    AllTheLeaks.LOGGER.warn("Failed to delete the heap dump in {}", run, e);
                }
                after += dumpSize(run);
            }
        } catch (IOException | RuntimeException e) {
            AllTheLeaks.LOGGER.error("Failed to delete the heap dumps in {}", root, e);
            say(ChatFormatting.RED, Messages.of("prune.failed", e));
            return;
        }
        if (count == 0) say(ChatFormatting.GREEN, Messages.of("prune.none"));
        else say(ChatFormatting.GREEN, Messages.of("prune.done", gb(before - after), count, shown(root)));
        if (after > 0) say(ChatFormatting.RED, Messages.of("prune.left", gb(after)));
    }

    private void search(boolean force, boolean withDominators) {
        Path dir = null;
        try {
            var root = root();
            Files.createDirectories(root);
            deleteLeftovers(root);
            warnAboutDumps(root);

            var run = newRun(root);
            var dumpDir = dumpDir(run);
            var dumpRoot = Files.createDirectories(dumpDir.getParent());
            var used = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
            var needed = neededSpace(used) + (withDominators ? used / 3 : 0);
            var free = Files.getFileStore(dumpRoot).getUsableSpace();
            if (free < needed) {
                say(ChatFormatting.RED, Messages.of(writesDumpTwice() ? "disk.dump_twice" : "disk.dump", shown(dumpRoot), gb(needed), gb(free)));
                return;
            }

            //? if <=1.20.1 {
            /*bakeNames();
            *///?}

            dir = Files.createDirectories(run);
            Files.createDirectories(dumpDir);
            var dump = dumpDir.resolve(keepDump ? KEPT_DUMP : DUMP);
            var index = dumpDir.resolve(keepDump ? KEPT_INDEX : INDEX);
            var report = dir.resolve(REPORT);
            say(ChatFormatting.YELLOW, Messages.of("dumping"));
            Thread.sleep(1500); // let the message show up

            writeClassHistogram(dir.resolve(HISTOGRAM));

            var start = System.nanoTime();
            ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class).dumpHeap(dump.toString(), true);
            say(ChatFormatting.YELLOW, Messages.of("dumped", gb(Files.size(dump)), seconds(start)));

            if (withDominators) {
                // First, so that the report has them. It is also made without them
                var memory = dominatorsMemory(Files.size(dump));
                var freeMemory = freeMemory() >> 20;
                if (freeMemory < memory) say(ChatFormatting.GOLD, Messages.of("dominators.skipped", memory, freeMemory));
                else {
                    say(ChatFormatting.YELLOW, Messages.of("stage.dominators"));
                    if (!dominate(dir, dump, index, dir.getFileName().toString(), memory)) HeapLeaks.delete(index);
                    say(ChatFormatting.YELLOW, Messages.of("stage.leaks"));
                }
            }
            lastReport = null;
            lastLink = null;
            if (!report(dir, dump, index, report, info(LocalDate.now(ZoneOffset.UTC)), true, force)) return;
            lastReport = report;
            if (keepDump) say(ChatFormatting.GRAY, Messages.of("dump_kept", gb(dumpSize(dir)), shown(dumpDir)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            AllTheLeaks.LOGGER.error("Error while looking for leaks", e);
            say(ChatFormatting.RED, Messages.of("find_leaks.failed", e));
        } finally {
            try {
                if (dir != null && !keepDump) deleteDumps(dir, DUMP, INDEX);
            } catch (IOException e) {
                AllTheLeaks.LOGGER.error("Failed to delete the heap dump in {}", dir, e);
            }
        }
    }

    private static Path newRun(Path root) {
        return root.resolve(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.now()));
    }

    /** The run that wrote a dump when it has no report yet, or a new one */
    private static Path runOf(Path dump, Path root) throws IOException {
        for (var run : runs(root)) {
            if (Files.exists(run.resolve(REPORT))) continue;
            for (var dir : dumpDirs(run)) if (Files.isSameFile(dir, dump.getParent())) return run;
        }
        return newRun(root);
    }

    private void process(Path dump) {
        try {
            var root = Files.createDirectories(root());
            var run = runOf(dump, root);
            var dumpDir = Files.createDirectories(dumpDir(run));
            var index = dumpDir.resolve(KEPT_INDEX);
            // Of an analysis that did not finish. On Windows this fails when it is still running
            HeapLeaks.delete(index);
            var needed = indexSpace(Files.size(dump));
            var free = Files.getFileStore(dumpDir).getUsableSpace();
            if (free < needed) {
                say(ChatFormatting.RED, Messages.of("disk.index", shown(dumpDir), gb(needed), gb(free)));
                return;
            }
            //? if <=1.20.1 {
            /*bakeNames();
            *///?}
            Files.createDirectories(run);
            say(ChatFormatting.YELLOW, Messages.of("process.start", gb(Files.size(dump))));

            // The modules and versions can only be those of this game
            var info = info(LocalDate.ofInstant(Files.getLastModifiedTime(dump).toInstant(), ZoneOffset.UTC));
            info.put("Processed later", "yes, the versions are of the game that processed it");
            if (!report(run, dump, index, run.resolve(REPORT), info, false, false)) return;
            say(ChatFormatting.GRAY, Messages.of(Files.isSameFile(dumpDir, dump.getParent()) ? "index_kept_with_dump" : "index_kept", shown(dumpDir)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            AllTheLeaks.LOGGER.error("Error while processing {}", dump, e);
            say(ChatFormatting.RED, Messages.of("process.failed", e));
        }
    }

    /**
     * A run of dominators. Its report goes into the next ones of find_leaks, and the next run compares with its data
     *
     * @param before what it was compared with, null for the first one
     */
    private record Dominated(Path dump, String name, Path report, Path data, Dominated before) { }

    // Of the last run in this session
    private static volatile Dominated lastDominators;

    private void dominators(Path dump) {
        try {
            var root = Files.createDirectories(root());
            Path run = null;
            for (var each : runs(root)) for (var dir : dumpDirs(each)) if (Files.isSameFile(dir, dump.getParent())) run = each;
            if (run == null) run = newRun(root);
            var size = Files.size(dump);
            var heap = dominatorsMemory(size);
            var free = freeMemory() >> 20;
            if (free < heap) {
                say(ChatFormatting.RED, Messages.of("dominators.memory", heap, free,
                        "java -Xmx" + heap + "m -jar heapleaks-<version>.jar dominators \"" + dump + "\""));
                return;
            }
            var dumpDir = Files.createDirectories(dumpDir(run));
            var index = dumpDir.resolve(KEPT_INDEX);
            var needed = indexSpace(size) + size / 3;
            var usable = Files.getFileStore(dumpDir).getUsableSpace();
            if (usable < needed) {
                say(ChatFormatting.RED, Messages.of("disk.index", shown(dumpDir), gb(needed), gb(usable)));
                return;
            }
            //? if <=1.20.1 {
            /*bakeNames();
            *///?}
            Files.createDirectories(run);
            say(ChatFormatting.YELLOW, Messages.of("dominators.start", gb(size)));

            // Reports are shared, so nothing about where another heap dump is
            var name = Files.isSameFile(dumpDir, dump.getParent()) ? run.getFileName().toString()
                    : DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.ofInstant(Files.getLastModifiedTime(dump).toInstant(), ZoneId.systemDefault()));
            if (!dominate(run, dump, index, name, heap)) return;
            send(Messages.of("dominators.done", fileLink(run.resolve(DOMINATORS))).withStyle(ChatFormatting.GREEN));
            say(ChatFormatting.GRAY, Messages.of(Files.isSameFile(dumpDir, dump.getParent()) ? "index_kept_with_dump" : "index_kept", shown(dumpDir)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            AllTheLeaks.LOGGER.error("Error while looking for what uses the memory in {}", dump, e);
            say(ChatFormatting.RED, Messages.of("dominators.failed", e));
        }
    }

    /** In MB. 20 bytes for each object, the smallest ones take about 50 in the dump. It can't do with less, unlike the search for leaks */
    private static long dominatorsMemory(long dump) {
        return Math.max(1536, 800 + (dump * 2 / 5 >> 20));
    }

    /** @return false when it failed */
    private boolean dominate(Path run, Path dump, Path index, String name, long heap) throws IOException, InterruptedException {
        var start = System.nanoTime();
        var report = run.resolve(DOMINATORS);
        // The same dump again compares with the same one as before
        var before = lastDominators;
        if (before != null && before.dump.equals(dump)) before = before.before;
        if (before != null && !Files.exists(before.data)) before = null;
        var modules = run.resolve(MODULES);
        Files.write(modules, modules());
        int exit;
        try {
            var arguments = new ArrayList<>(List.of("dominators", dump.toString(), report.toString(), "--index", index.toString(),
                    "--modules", modules.toString(), "--threads", threads(), "--name", name));
            if (before != null) arguments.addAll(List.of("--previous", before.data.toString(), "--previous-name", before.name));
            if (Files.exists(names())) arguments.addAll(List.of("--names", names().toString()));
            exit = runAnalyzer(run, heap, run.resolve(DOMINATORS_LOG), arguments);
        } finally {
            Files.delete(modules);
        }
        if (exit != 0) {
            say(ChatFormatting.RED, Messages.of("analysis_failed", shown(run.resolve(DOMINATORS_LOG))));
            return false;
        }
        // Only the one before, or the whole session would be kept
        lastDominators = new Dominated(dump, name, report, run.resolve(DOMINATORS_DATA), before == null ? null : new Dominated(before.dump, before.name, before.report, before.data, null));
        AllTheLeaks.LOGGER.info("Dominators: done in {}, wrote {}", seconds(start), report);
        return true;
    }

    /**
     * Analyses a dump and uploads its report.
     *
     * @param now if the dump was just taken, only then its histogram can be compared with the one before
     * @param always uploads the report also when nothing leaked
     * @return false when it failed
     */
    private boolean report(Path dir, Path dump, Path index, Path report, Map<String, String> info, boolean now, boolean always) throws IOException, InterruptedException {
        var start = System.nanoTime();
        var exit = analyse(dir, dump, index, report, info, now);
        if (exit != 0) {
            say(ChatFormatting.RED, now && keepDump ? Messages.of("analysis_failed_retry", shown(dir.resolve(LOG)), shown(dump))
                    : Messages.of("analysis_failed", shown(dir.resolve(LOG))));
            return false;
        }
        // Decoded like this it can't fail, the JVM can write its own warnings to it in another charset
        var log = new String(Files.readAllBytes(dir.resolve(LOG)), StandardCharsets.UTF_8);
        log.lines().filter(line -> line.startsWith("FIX") || line.startsWith("LEAKED")).forEach(AllTheLeaks.LOGGER::info);
        AllTheLeaks.LOGGER.info("Find leaks: analysed in {}, wrote {}", seconds(start), report);
        if (log.lines().anyMatch(line -> line.startsWith("LEAKED 0 "))) {
            say(ChatFormatting.GREEN, Messages.of("nothing_leaked"));
            if (!always) return true;
        }
        upload(report);
        return true;
    }

    /** Only 1.20.1 has names to translate */
    private static Path names() {
        return AllTheLeaks.getLocal().resolve("minecraft_1_20_1.map").toAbsolutePath();
    }

    //? if <=1.20.1 {
    /*private void bakeNames() {
        // The dev runs already have readable names
        if (AllTheLeaks.INDEV || Files.exists(names())) return;
        say(ChatFormatting.YELLOW, Messages.of("names.start"));
        try {
            AllTheLeaks.LOGGER.info("Wrote {} names to {}", dev.uncandango.heapleaks.SrgNames.bake(names()), names());
        } catch (IOException e) {
            // Not worth stopping for, the report is only harder to read
            AllTheLeaks.LOGGER.warn("Failed to get the names of Minecraft's fields", e);
            say(ChatFormatting.GOLD, Messages.of("names.failed"));
        }
    }
    *///?}

    /** Same as jcmd GC.class_histogram: instances and bytes of each class, only of what is still reachable */
    private static void writeClassHistogram(Path file) {
        try {
            var histogram = (String) ManagementFactory.getPlatformMBeanServer().invoke(
                    new ObjectName("com.sun.management:type=DiagnosticCommand"), "gcClassHistogram",
                    new Object[] { new String[0] }, new String[] { String[].class.getName() });
            Files.writeString(file, histogram);
        } catch (JMException | IOException | RuntimeException e) {
            // Not worth losing the heap dump
            AllTheLeaks.LOGGER.warn("Failed to save the class histogram", e);
        }
    }

    private int analyse(Path dir, Path dump, Path index, Path report, Map<String, String> info, boolean now) throws IOException, InterruptedException {
        // The analyzer searches as far as its memory allows. It is only a maximum, and half of what is free now at most,
        // the game still runs
        var minimum = Math.max(1024, 512 + (Files.size(dump) >> 30) * 64);
        var heap = Math.max(minimum, Math.min(MAX_MEMORY, (freeMemory() >> 20) / 2));
        var command = new ArrayList<>(List.of("report", dump.toString(), index.toString(), report.toString(), "--threads", threads()));
        // The process deletes them itself, the game can be closed before it is done
        if (!keepDump) command.add("--delete");
        var histogram = now ? dir.resolve(HISTOGRAM) : ofDump(dump, HISTOGRAM);
        var previous = lastHistogram;
        if (histogram != null && Files.exists(histogram)) {
            command.addAll(List.of("--histogram", histogram.toString()));
            if (now) {
                if (previous != null) command.addAll(List.of("--previous", previous.toString()));
                lastHistogram = histogram;
            }
        }
        // A new dump has none yet, so it gets those of the last one
        var last = lastDominators;
        var dominators = last != null && (now || last.dump.equals(dump)) ? last.report : now ? null : ofDump(dump, DOMINATORS);
        if (dominators != null) command.addAll(List.of("--dominators", dominators.toString()));
        var modules = dir.resolve(MODULES);
        Files.write(modules, modules());
        var mixins = dir.resolve(MIXINS);
        Files.write(mixins, mixinFields());
        command.addAll(List.of("--modules", modules.toString(), "--mixins", mixins.toString()));
        info.forEach((name, value) -> command.addAll(List.of("--info", name + "=" + value)));
        if (Files.exists(names())) command.addAll(List.of("--names", names().toString()));
        try {
            return runAnalyzer(dir, heap, dir.resolve(LOG), command);
        } finally {
            Files.delete(modules);
            Files.delete(mixins);
        }
    }

    /** A file of the run that wrote this dump, null when it has none or the dump is from somewhere else */
    private static Path ofDump(Path dump, String file) throws IOException {
        for (var run : runs(root())) {
            if (!Files.exists(run.resolve(file))) continue;
            for (var dir : dumpDirs(run)) if (Files.isSameFile(dir, dump.getParent())) return run.resolve(file);
        }
        return null;
    }

    private static String threads() {
        return String.valueOf(Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)));
    }

    /**
     * Runs the analyzer in its own process and waits for it.
     *
     * @param heap most memory it can use, in MB
     */
    private static int runAnalyzer(Path dir, long heap, Path log, List<String> arguments) throws IOException, InterruptedException {
        // It is a jar nested in ours, which a process can't have in its classpath, so it gets its own copy
        var classes = dir.resolve("classes");
        var pack = Files.createDirectories(classes.resolve(HeapLeaks.class.getPackageName().replace('.', '/')));
        for (var file : HeapLeaks.classFiles()) {
            try (var in = HeapLeaks.class.getResourceAsStream(file)) {
                if (in == null) throw new IOException("Missing " + file);
                Files.copy(in, pack.resolve(file), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        var bin = Path.of(System.getProperty("java.home"), "bin");
        var java = Files.exists(bin.resolve("java.exe")) ? bin.resolve("java.exe") : bin.resolve("java");
        var command = new ArrayList<>(List.of(java.toString(), "-Xmx" + heap + "m", "-cp", classes.toString(), HeapLeaks.class.getName()));
        command.addAll(arguments);
        try {
            return new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start().waitFor();
        } finally {
            HeapLeaks.delete(pack);
            for (var p = pack.getParent(); !p.equals(dir); p = p.getParent()) Files.delete(p);
        }
    }

    /**
     * Lines of package=module@version, for every module the game can see. Mods and most libraries are modules. Then lines of
     * @module=Full Name, for the mods
     */
    private static List<String> modules() {
        var found = new LinkedHashMap<String, String>();
        var layers = new ArrayDeque<ModuleLayer>();
        var own = FindLeaks.class.getModule().getLayer();
        if (own != null) layers.add(own);
        layers.add(ModuleLayer.boot());
        var seen = new HashSet<ModuleLayer>();
        while (!layers.isEmpty()) {
            var layer = layers.remove();
            if (!seen.add(layer)) continue;
            layers.addAll(layer.parents());
            for (var module : layer.modules()) {
                var name = module.getName() + module.getDescriptor().rawVersion().map(version -> "@" + version).orElse("");
                for (var pack : module.getPackages()) found.putIfAbsent(pack, name);
            }
        }
        var lines = new ArrayList<String>();
        found.forEach((pack, name) -> lines.add(pack + "=" + name));
        for (var file : ModList.get().getModFiles()) {
            if (file.getMods().isEmpty()) continue;
            lines.add("@" + file.getMods().get(0).getModId() + "=" + file.getMods().get(0).getDisplayName().replaceAll("\\R", " "));
        }
        return lines;
    }

    /**
     * Lines of full.Name.field=full.name.of.Mixin, for the fields that mixins added. Not all mods put their id in the name,
     * and a missing SRG name is no proof on 1.20.1, as Forge adds fields too
     */
    private static List<String> mixinFields() {
        var found = new ArrayList<String>();
        try {
            // Mixins.getConfigs() only has the ones that are not loaded yet
            var configs = Config.class.getDeclaredField("allConfigs");
            configs.setAccessible(true);
            for (var config : ((Map<?, ?>) configs.get(null)).values()) {
                // Target class -> its mixins. The public getAppliedMixins() of a target is always empty, Mixin fills in the
                // one of the mixin class
                var mixinConfig = ((Config) config).getConfig();
                var mapping = mixinConfig.getClass().getDeclaredField("mixinMapping");
                mapping.setAccessible(true);
                for (var entry : ((Map<?, ?>) mapping.get(mixinConfig)).entrySet()) {
                    for (var each : (Iterable<?>) entry.getValue()) {
                        var mixin = (IMixinInfo) each;
                        for (var field : mixin.getClassNode(ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG).fields) {
                            // A shadow is a field that was already there
                            if (Annotations.getVisible(field, Shadow.class) == null && Annotations.getInvisible(field, Shadow.class) == null)
                                found.add(entry.getKey().toString().replace('/', '.') + "." + field.name + "=" + mixin.getClassName());
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            // Internals of Mixin, and the game still runs. The report is only less exact
            AllTheLeaks.LOGGER.warn("Failed to get all the fields that mixins added", e);
        }
        AllTheLeaks.LOGGER.info("Find leaks: mixins added {} fields", found.size());
        return found;
    }

    /** The table at the top of the report. It gets public, so nothing about the player or the computer */
    private static Map<String, String> info(LocalDate date) {
        var info = new LinkedHashMap<String, String>();
        info.put("Minecraft", version("minecraft"));
        //? if forge {
        /*info.put("Forge", version("forge"));
        *///?} else {
        info.put("NeoForge", version("neoforge"));
        //?}
        info.put("AllTheLeaks", version(AllTheLeaks.MOD_ID));
        var config = ATLProperties.get();
        if (config.disableAllFixes) info.put("Fixes", "all off, disableAllFixes is on in the config");
        else if (!config.skipMods.isEmpty()) info.put("Fixes", "off for " + String.join(", ", new TreeSet<>(config.skipMods)));
        info.put("Java", String.valueOf(Runtime.version().feature()));
        info.put("Date (UTC)", date.toString());
        return info;
    }

    private static String version(String mod) {
        return ModList.get().getModContainerById(mod).map(container -> container.getModInfo().getVersion().toString()).orElse("unknown");
    }

    /** The player asked for the report with the command, pastes.dev does not allow automatic uploads */
    private void upload(Path report) {
        try {
            var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
            var request = HttpRequest.newBuilder(URI.create(UPLOAD)).timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "text/markdown")
                    .header("User-Agent", "AllTheLeaks/" + version(AllTheLeaks.MOD_ID) + " (https://github.com/pietro-lopes/AllTheLeaks)")
                    .POST(HttpRequest.BodyPublishers.ofFile(report)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            var key = response.headers().firstValue("Location").orElse("");
            if (response.statusCode() / 100 != 2 || !key.matches("[A-Za-z0-9]{1,64}"))
                throw new IOException("HTTP " + response.statusCode() + ", key \"" + key + "\"");
            var link = VIEWER + key;
            lastLink = link;
            AllTheLeaks.LOGGER.info("Find leaks: uploaded the report to {}", link);
            send(Messages.of("uploaded", webLink(link)).withStyle(ChatFormatting.GREEN));
        } catch (IOException e) {
            AllTheLeaks.LOGGER.warn("Failed to upload the report, it can be uploaded by hand at {}", VIEWER, e);
            // The website also takes the file, a browser can work where the game can't connect
            send(Messages.of("upload_failed", reportName(report.getParent()), webLink(VIEWER), fileLink(report)).withStyle(ChatFormatting.GOLD));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Shorter when it is in the folder of the game. The commands also take it like this */
    private static String shown(Path path) {
        return path.startsWith(AllTheLeaks.getGameDir()) ? AllTheLeaks.getGameDir().relativize(path).toString().replace('\\', '/') : path.toString();
    }

    private static Component webLink(String url) {
        //? if <=1.21.1 {
        /*var click = new ClickEvent(ClickEvent.Action.OPEN_URL, url);
        *///?} else {
        var click = new ClickEvent.OpenUrl(URI.create(url));
        //?}
        return Component.literal(url).withStyle(style -> style.withClickEvent(click).withColor(ChatFormatting.AQUA).withUnderlined(true));
    }

    private Component fileLink(Path file) {
        var text = Component.literal(shown(file));
        // The file of a server is not on the computer of the player, and servers can't send links to files
        if (mainThread instanceof MinecraftServer) return text;
        //? if <=1.21.1 {
        /*var click = new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toString());
        *///?} else {
        var click = new ClickEvent.OpenFile(file.toString());
        //?}
        return text.withStyle(style -> style.withClickEvent(click).withColor(ChatFormatting.AQUA).withUnderlined(true));
    }

    private void say(ChatFormatting color, MutableComponent message) {
        AllTheLeaks.LOGGER.info("Find leaks: {}", Messages.english(message));
        send(message.withStyle(color));
    }

    private void send(Component message) {
        mainThread.execute(() -> receiver.accept(message));
    }

    /** Bytes of memory another process can get now */
    private static long freeMemory() {
        var system = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        var free = system.getFreeMemorySize();
        try {
            // Linux counts the file cache as used, and the heap dump was just written. In a container this file is of the
            // whole machine, so it only counts when the total is the same
            var info = Path.of("/proc/meminfo");
            if (Files.exists(info)) {
                long total = 0, available = 0;
                for (var line : Files.readAllLines(info)) {
                    if (line.startsWith("MemTotal:")) total = kilobytes(line);
                    if (line.startsWith("MemAvailable:")) available = kilobytes(line);
                }
                if (total <= system.getTotalMemorySize()) free = Math.max(free, available);
            }
        } catch (IOException | RuntimeException e) {
            AllTheLeaks.LOGGER.warn("Failed to read the available memory", e);
        }
        return free;
    }

    private static long kilobytes(String line) {
        return Long.parseLong(line.replaceAll("\\D", "")) << 10;
    }

    private void warnAboutDumps(Path root) throws IOException {
        long size = 0;
        int count = 0;
        for (var run : runs(root)) {
            var bytes = dumpSize(run);
            size += bytes;
            if (bytes > 0) count++;
        }
        if (count > 0) say(ChatFormatting.GOLD, Messages.of("old_dumps", count, gb(size)));
    }

    private static List<Path> runs(Path root) throws IOException {
        if (!Files.isDirectory(root)) return List.of();
        try (var runs = Files.list(root)) {
            return runs.filter(Files::isDirectory).toList();
        }
    }

    private static void deleteLeftovers(Path root) throws IOException {
        for (var run : runs(root)) {
            try {
                deleteDumps(run, DUMP, INDEX);
            } catch (IOException e) {
                AllTheLeaks.LOGGER.warn("An old heap dump in {} is still in use", run);
            }
        }
    }

    /** The files of a dump, also the parts of an unfinished one */
    private static List<Path> dumpFiles(Path run, String dump) throws IOException {
        try (var files = Files.list(run)) {
            return files.filter(file -> file.getFileName().toString().startsWith(dump)).toList();
        }
    }

    private static long dumpSize(Path run) throws IOException {
        var files = new ArrayList<Path>();
        for (var dir : dumpDirs(run)) {
            files.addAll(dumpFiles(dir, DUMP));
            files.addAll(dumpFiles(dir, KEPT_DUMP));
            for (var index : List.of(dir.resolve(INDEX), dir.resolve(KEPT_INDEX))) {
                if (!Files.isDirectory(index)) continue;
                try (var parts = Files.list(index)) {
                    files.addAll(parts.toList());
                }
            }
        }
        long size = 0;
        for (var file : files) size += Files.size(file);
        return size;
    }

    private static void deleteDumps(Path run, String dump, String index) throws IOException {
        for (var dir : dumpDirs(run)) {
            HeapLeaks.delete(dir.resolve(index));
            for (var file : dumpFiles(dir, dump)) Files.delete(file);
            if (dir.equals(run)) continue;
            // Outside of the instance nothing else is left in it, the report is in the folder of the run
            try (var files = Files.list(dir)) {
                if (files.findAny().isPresent()) continue;
            }
            Files.delete(dir);
        }
    }

    /** They write it in parts first and merge them after, even when there is only one part */
    private static boolean writesDumpTwice() {
        return Runtime.version().feature() >= 22;
    }

    /** @return the most bytes that the dump and its index use at any time */
    private static long neededSpace(long usedHeap) {
        // References take 8 bytes in the dump, usually 4 in the heap
        var dump = usedHeap * 2;
        // The second copy of the dump is bigger than the index, and gone by then
        return dump + (writesDumpTwice() ? dump + (1L << 29) : indexSpace(dump));
    }

    /** Dumps of modpacks needed 25 to 56% of their size while the index was written */
    private static long indexSpace(long dump) {
        return dump * 2 / 3 + (1L << 29);
    }

    private static String gb(long bytes) {
        return String.format("%.1f GB", bytes / 1e9);
    }

    private static String seconds(long start) {
        return (System.nanoTime() - start) / 1_000_000_000 + "s";
    }
}

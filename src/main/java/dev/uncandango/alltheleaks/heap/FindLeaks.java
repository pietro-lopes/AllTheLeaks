package dev.uncandango.alltheleaks.heap;

import com.sun.management.HotSpotDiagnosticMXBean;
import com.sun.management.OperatingSystemMXBean;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.heapleaks.HeapLeaks;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import javax.management.JMException;
import javax.management.ObjectName;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * The find_leaks command: dumps the heap and runs {@link HeapLeaks} on it in another process, so its memory and its
 * crashes stay out of the game. The dump and its index are kept to query them later, prune_dumps deletes them.
 */
public final class FindLeaks {
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final String DUMP = "temporary.hprof", INDEX = "temporary-index";
    private static final String KEPT_DUMP = "heap.hprof", KEPT_INDEX = "index";
    private static final int MAX_LINES = 10;
    private static final long MAX_MEMORY = 4096; // MB

    private final CommandSourceStack source;
    private final Executor mainThread;
    private final boolean keepDump;

    private FindLeaks(CommandSourceStack source, Executor mainThread, boolean keepDump) {
        this.source = source;
        this.mainThread = mainThread;
        this.keepDump = keepDump;
    }

    /**
     * Has to be called after a refresh, it only looks at what is tracked now.
     *
     * @param mainThread runs the messages, they are sent minutes later from another thread
     * @param maxTickTime of the watchdog of a dedicated server, which also counts the time of the heap dump. 0 when there is none
     */
    public static int run(CommandSourceStack source, Executor mainThread, long maxTickTime, boolean keepDump) {
        if (Trackable.getSummary().values().stream().allMatch(Map::isEmpty)) return 1;
        if (maxTickTime > 0) {
            source.sendFailure(Component.literal("The heap dump freezes the server, and its watchdog would stop it after "
                    + maxTickTime / 1000 + "s. Set max-tick-time=-1 in server.properties and restart to use this command."));
            return 0;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Component.literal("Already looking for leaks, wait for its result."));
            return 0;
        }
        start(new FindLeaks(source, mainThread, keepDump)::search);
        return 1;
    }

    /** Deletes the heap dumps and indexes of earlier runs, the reports stay */
    public static int prune(CommandSourceStack source, Executor mainThread) {
        if (!RUNNING.compareAndSet(false, true)) {
            source.sendFailure(Component.literal("Looking for leaks right now, wait for its result."));
            return 0;
        }
        start(new FindLeaks(source, mainThread, true)::pruneDumps);
        return 1;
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
            say(ChatFormatting.RED, "Failed to delete the heap dumps: " + e);
            return;
        }
        if (count == 0) say(ChatFormatting.GREEN, "There are no heap dumps to delete.");
        else say(ChatFormatting.GREEN, "Deleted " + gb(before - after) + " of " + count + " heap dump(s), the reports are still in " + root);
        if (after > 0) say(ChatFormatting.RED, gb(after) + " could not be deleted, see the log.");
    }

    private void search() {
        Path dir = null;
        try {
            var root = root();
            Files.createDirectories(root);
            deleteLeftovers(root);
            warnAboutDumps(root);

            var run = root.resolve(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.now()));
            var dumpDir = dumpDir(run);
            var dumpRoot = Files.createDirectories(dumpDir.getParent());
            var needed = neededSpace(ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
            var free = Files.getFileStore(dumpRoot).getUsableSpace();
            if (free < needed) {
                say(ChatFormatting.RED, "Not enough disk space in " + dumpRoot + ": up to " + gb(needed) + " are needed for a while, "
                        + gb(free) + " are free." + (writesDumpTwice() ? " Java 22 and newer write the heap dump twice." : "")
                        + " Set heapDumpDirectory in config/alltheleaks.json to a folder on another drive and restart the game.");
                return;
            }

            //? if <=1.20.1 {
            /*bakeNames();
            *///?}

            dir = Files.createDirectories(run);
            Files.createDirectories(dumpDir);
            var dump = dumpDir.resolve(keepDump ? KEPT_DUMP : DUMP);
            var index = dumpDir.resolve(keepDump ? KEPT_INDEX : INDEX);
            var report = dir.resolve("report.txt");
            say(ChatFormatting.YELLOW, "Dumping the heap, the game FREEZES until it is done. This can take minutes on a slow disk.");
            Thread.sleep(1500); // let the message show up

            writeClassHistogram(dir.resolve("class_histogram.txt"));

            var start = System.nanoTime();
            ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class).dumpHeap(dump.toString(), true);
            say(ChatFormatting.YELLOW, "Heap dump of " + gb(Files.size(dump)) + " done in " + seconds(start)
                    + ". You can keep playing while it is analysed.");

            start = System.nanoTime();
            var exit = analyse(dir, dump, index, report);
            if (exit != 0) {
                say(ChatFormatting.RED, "The analysis failed, see " + report + " and process.log next to it.");
                return;
            }
            show(Files.readAllLines(report), report, seconds(start));
            if (keepDump) say(ChatFormatting.GRAY, "The heap dump and its index were kept, they use " + gb(dumpSize(dir)) + " in " + dumpDir + ". Delete them with /atl prune_dumps");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            AllTheLeaks.LOGGER.error("Error while looking for leaks", e);
            say(ChatFormatting.RED, "Failed to look for leaks: " + e);
        } finally {
            try {
                if (dir != null && !keepDump) deleteDumps(dir, DUMP, INDEX);
            } catch (IOException e) {
                AllTheLeaks.LOGGER.error("Failed to delete the heap dump in {}", dir, e);
            }
        }
    }

    /** Only 1.20.1 has names to translate */
    private static Path names() {
        return AllTheLeaks.getLocal().resolve("minecraft_1_20_1.map").toAbsolutePath();
    }

    //? if <=1.20.1 {
    /*private void bakeNames() {
        // The dev runs already have readable names
        if (AllTheLeaks.INDEV || Files.exists(names())) return;
        say(ChatFormatting.YELLOW, "Downloading the names of Minecraft's fields, only needed once.");
        try {
            AllTheLeaks.LOGGER.info("Wrote {} names to {}", dev.uncandango.heapleaks.SrgNames.bake(names()), names());
        } catch (IOException e) {
            // Not worth stopping for, the report is only harder to read
            AllTheLeaks.LOGGER.warn("Failed to get the names of Minecraft's fields", e);
            say(ChatFormatting.GOLD, "Failed to download them, fields of Minecraft show up as f_12345_. See the log.");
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

    private int analyse(Path dir, Path dump, Path index, Path report) throws IOException, InterruptedException {
        // The analyzer is a jar nested in ours, which a process can't have in its classpath, so it gets its own copy
        var classes = dir.resolve("classes");
        var pack = Files.createDirectories(classes.resolve(HeapLeaks.class.getPackageName().replace('.', '/')));
        var copies = new ArrayList<Class<?>>(List.of(HeapLeaks.class.getDeclaredClasses()));
        copies.add(HeapLeaks.class);
        for (var c : copies) {
            var file = c.getName().substring(c.getPackageName().length() + 1) + ".class";
            try (var in = HeapLeaks.class.getResourceAsStream(file)) {
                if (in == null) throw new IOException("Missing " + file);
                Files.copy(in, pack.resolve(file));
            }
        }
        var bin = Path.of(System.getProperty("java.home"), "bin");
        var java = Files.exists(bin.resolve("java.exe")) ? bin.resolve("java.exe") : bin.resolve("java");
        // The analyzer searches as far as its memory allows. It is only a maximum, and half of what is free now at most,
        // the game still runs
        var minimum = Math.max(1024, 512 + (Files.size(dump) >> 30) * 64);
        var heap = Math.max(minimum, Math.min(MAX_MEMORY, (freeMemory() >> 20) / 2));
        var command = new ArrayList<>(List.of(java.toString(), "-Xmx" + heap + "m", "-cp", classes.toString(),
                HeapLeaks.class.getName(), "report", dump.toString(), index.toString(), report.toString(), "--threads",
                String.valueOf(Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)))));
        // The process deletes them itself, the game can be closed before it is done
        if (!keepDump) command.add("--delete");
        if (Files.exists(names())) command.addAll(List.of("--names", names().toString()));
        try {
            return new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(dir.resolve("process.log").toFile()).start().waitFor();
        } finally {
            HeapLeaks.delete(pack);
            for (var p = pack.getParent(); !p.equals(dir); p = p.getParent()) Files.delete(p);
        }
    }

    private void show(List<String> lines, Path report, String time) {
        lines.stream().filter(line -> line.startsWith("FIX") || line.startsWith("LEAKED")).forEach(AllTheLeaks.LOGGER::info);
        var fixes = lines.stream().filter(line -> line.startsWith("FIX ")).map(line -> line.substring(4)).toList();
        var incomplete = lines.stream().anyMatch(line -> line.startsWith("FIXLIST") && line.contains("INCOMPLETE"));
        if (fixes.isEmpty() && incomplete) {
            say(ChatFormatting.RED, "The search stopped at its limit before it found what holds the leaked objects (" + time + "). It goes further with more free memory.");
        } else if (fixes.isEmpty()) {
            say(ChatFormatting.GREEN, "Nothing holds the leaked objects any more (" + time + ").");
        } else {
            say(ChatFormatting.YELLOW, "What to fix, analysed in " + time + ". These are GUESSES, each one only counts if the ones before it are right:");
            fixes.stream().limit(MAX_LINES).forEach(fix -> say(ChatFormatting.WHITE, fix));
            if (fixes.size() > MAX_LINES) say(ChatFormatting.WHITE, "... and " + (fixes.size() - MAX_LINES) + " more");
            if (incomplete)
                say(ChatFormatting.RED, "The search stopped at a limit, there can be more.");
        }
        say(ChatFormatting.GRAY, "Full paths: " + report);
    }

    private void say(ChatFormatting color, String text) {
        AllTheLeaks.LOGGER.info("Find leaks: {}", text);
        mainThread.execute(() -> source.sendSystemMessage(Component.literal(text).withStyle(color)));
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
        if (count > 0) say(ChatFormatting.GOLD, count + " heap dump(s) of earlier runs use " + gb(size) + ". Delete them with /atl prune_dumps");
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
        // Dumps of modpacks needed 25 to 54% of their size while the index was written. The second copy of the dump is
        // bigger, and gone by then
        var rest = writesDumpTwice() ? dump : dump * 2 / 3;
        return dump + rest + (1L << 29);
    }

    private static String gb(long bytes) {
        return String.format("%.1f GB", bytes / 1e9);
    }

    private static String seconds(long start) {
        return (System.nanoTime() - start) / 1_000_000_000 + "s";
    }
}

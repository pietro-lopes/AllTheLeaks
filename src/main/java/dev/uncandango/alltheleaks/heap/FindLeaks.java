package dev.uncandango.alltheleaks.heap;

import com.sun.management.HotSpotDiagnosticMXBean;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.heapleaks.HeapLeaks;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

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

/**
 * The find_leaks command: dumps the heap and runs {@link HeapLeaks} on it in another process, so its memory and its
 * crashes stay out of the game.
 */
public final class FindLeaks {
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final String DUMP = "temporary.hprof", INDEX = "temporary-index";
    private static final int MAX_LINES = 10;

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
        var thread = new Thread(() -> {
            try {
                new FindLeaks(source, mainThread, keepDump).search();
            } finally {
                RUNNING.set(false);
            }
        }, "AllTheLeaks find leaks");
        thread.setDaemon(true);
        thread.start();
        return 1;
    }

    private void search() {
        Path dir = null;
        try {
            var root = AllTheLeaks.getLocal().resolve("find_leaks").toAbsolutePath();
            Files.createDirectories(root);
            deleteLeftovers(root);

            // A dump is up to about twice the used heap. Java 22 and newer write it twice, older ones leave room for the index
            var used = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
            var needed = used * 4 + (1L << 29);
            var free = Files.getFileStore(root).getUsableSpace();
            if (free < needed) {
                say(ChatFormatting.RED, "Not enough disk space: up to " + gb(needed) + " are needed for a while, " + gb(free) + " are free.");
                return;
            }

            dir = Files.createDirectories(root.resolve(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.now())));
            var dump = dir.resolve(keepDump ? "heap.hprof" : DUMP);
            var index = dir.resolve(keepDump ? "index" : INDEX);
            var report = dir.resolve("report.txt");
            say(ChatFormatting.YELLOW, "Dumping the heap, the game FREEZES until it is done. This can take minutes on a slow disk.");
            Thread.sleep(1500); // let the message show up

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
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            AllTheLeaks.LOGGER.error("Error while looking for leaks", e);
            say(ChatFormatting.RED, "Failed to look for leaks: " + e);
        } finally {
            try {
                if (dir != null && !keepDump) deleteTemporary(dir);
            } catch (IOException e) {
                AllTheLeaks.LOGGER.error("Failed to delete the heap dump in {}", dir, e);
            }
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
        var heap = Math.max(1024, 512 + (Files.size(dump) >> 30) * 64);
        var command = new ArrayList<>(List.of(java.toString(), "-Xmx" + heap + "m", "-cp", classes.toString(),
                HeapLeaks.class.getName(), "report", dump.toString(), index.toString(), report.toString(), "--threads",
                String.valueOf(Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)))));
        // The process deletes them itself, the game can be closed before it is done
        if (!keepDump) command.add("--delete");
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
        if (fixes.isEmpty()) {
            say(ChatFormatting.GREEN, "Nothing holds the leaked objects any more (" + time + ").");
        } else {
            say(ChatFormatting.YELLOW, "What to fix, analysed in " + time + ". These are GUESSES, each one only counts if the ones before it are right:");
            fixes.stream().limit(MAX_LINES).forEach(fix -> say(ChatFormatting.WHITE, fix));
            if (fixes.size() > MAX_LINES) say(ChatFormatting.WHITE, "... and " + (fixes.size() - MAX_LINES) + " more");
            if (lines.stream().anyMatch(line -> line.startsWith("FIXLIST") && line.contains("INCOMPLETE")))
                say(ChatFormatting.RED, "The search stopped at a limit, there can be more.");
        }
        say(ChatFormatting.GRAY, "Full paths: " + report);
    }

    private void say(ChatFormatting color, String text) {
        AllTheLeaks.LOGGER.info("Find leaks: {}", text);
        mainThread.execute(() -> source.sendSystemMessage(Component.literal(text).withStyle(color)));
    }

    private static void deleteLeftovers(Path root) throws IOException {
        try (var runs = Files.list(root)) {
            for (var run : runs.filter(Files::isDirectory).toList()) {
                try {
                    deleteTemporary(run);
                } catch (IOException e) {
                    AllTheLeaks.LOGGER.warn("An old heap dump in {} is still in use", run);
                }
            }
        }
    }

    private static void deleteTemporary(Path run) throws IOException {
        HeapLeaks.delete(run.resolve(INDEX));
        try (var files = Files.list(run)) {
            // also the parts of an unfinished dump
            for (var file : files.filter(f -> f.getFileName().toString().startsWith(DUMP)).toList()) Files.delete(file);
        }
    }

    private static String gb(long bytes) {
        return String.format("%.1f GB", bytes / 1e9);
    }

    private static String seconds(long start) {
        return (System.nanoTime() - start) / 1_000_000_000 + "s";
    }
}

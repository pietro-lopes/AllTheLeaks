package dev.uncandango.alltheleaks.leaktest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * What the test has to remember when the game crashes, in files in the game directory. The first time, a pack is
 * scouted: what passes is written down, so that the next start goes on after what crashed.
 */
class Progress {
    // They crash, hang or send the player away when a command places them
    private static final String ALWAYS_SKIPPED = "ae2:debug_.*|evilcraft:display_stand|rftoolsbase:information_screen"
            + "|industrialforegoing:(infinity_backpack_block|mycelial_.*)|minecraft:.*(portal|gateway).*"
            // Come back when a command removes them, nothing else can be placed there after that
            + "|tombstone:.*grave.*";
    // One regex for each line
    private static final Path SKIP_FILE = Path.of("atltest-skip.txt");
    // What is tested right now, then what was tested just before it
    private static final Path CURRENT_FILE = Path.of("atltest-current.txt");
    // Only while the pack is scouted, after that its only line is DONE
    private static final Path PASSED_FILE = Path.of("atltest-passed.txt");
    private static final String DONE = "scouting done";
    private static final int REMEMBERED = 5;

    private static final ArrayDeque<String> RECENT = new ArrayDeque<>();

    static boolean scouted() throws IOException {
        return passed().contains(DONE);
    }

    static Set<String> passed() throws IOException {
        return Files.exists(PASSED_FILE) ? new HashSet<>(Files.readAllLines(PASSED_FILE)) : Set.of();
    }

    static void scoutingDone() throws IOException {
        Files.writeString(PASSED_FILE, DONE + "\n");
    }

    static void addPassed(String key) throws IOException {
        append(PASSED_FILE, key);
    }

    static Predicate<String> skipped(String extraRegex) throws IOException {
        var regexes = new ArrayList<>(List.of(ALWAYS_SKIPPED));
        if (!extraRegex.isEmpty())
            regexes.add(extraRegex);
        if (Files.exists(SKIP_FILE)) {
            Files.readAllLines(SKIP_FILE).stream().filter(line -> !line.isBlank()).forEach(regexes::add);
        }
        return id -> regexes.stream().anyMatch(id::matches);
    }

    static void started(String id) throws IOException {
        RECENT.remove(id);
        RECENT.addFirst(id);
        if (RECENT.size() > REMEMBERED)
            RECENT.removeLast();
        Files.write(CURRENT_FILE, RECENT);
    }

    /** The game is fine, so what is tested right now is not the culprit of anything */
    static void forgetCurrent() {
        RECENT.clear();
        try {
            Files.deleteIfExists(CURRENT_FILE);
        } catch (IOException e) {
            LeakTest.log("could not delete " + CURRENT_FILE + ": " + e);
        }
    }

    /** True when the game ended during a test */
    static boolean interrupted() {
        return Files.exists(CURRENT_FILE);
    }

    static void skip(String id) throws IOException {
        append(SKIP_FILE, Pattern.quote(id));
    }

    static void skipCulprit() throws IOException {
        var candidates = Files.readAllLines(CURRENT_FILE);
        var report = crashReport();
        // A crash can come a little late, then the report can name what was tested before
        var culprit = candidates.stream().filter(id -> isNamed(report, id)).findFirst().orElse(candidates.getFirst());
        LeakTest.log("SKIPPING " + culprit + " from now on, the game ended while " + candidates.getFirst()
                + " was tested. See " + SKIP_FILE);
        skip(culprit);
        forgetCurrent();
    }

    private static boolean isNamed(String report, String id) {
        return Pattern.compile("(?<![a-z0-9_.-])" + Pattern.quote(id) + "(?![a-z0-9_/.-])").matcher(report).find();
    }

    private static String crashReport() throws IOException {
        var folder = Path.of("crash-reports");
        if (!Files.isDirectory(folder))
            return "";
        long testedAt = Files.getLastModifiedTime(CURRENT_FILE).toMillis();
        try (var files = Files.list(folder)) {
            for (var file : files.filter(Files::isRegularFile).toList()) {
                if (Files.getLastModifiedTime(file).toMillis() >= testedAt) {
                    // Some mods write bytes that are not UTF-8
                    return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
                }
            }
        }
        return "";
    }

    private static void append(Path file, String line) throws IOException {
        Files.writeString(file, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}

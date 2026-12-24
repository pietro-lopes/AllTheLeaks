package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Places every block with a block entity and opens its menu, or summons every entity, one at a time. The argument is
 * {@code [from-to] [regex of ids to skip]}.
 */
class ItemPass {
    // They crash, hang or send the player away when a command places them
    private static final String ALWAYS_SKIPPED = "ae2:debug_.*|evilcraft:display_stand|rftoolsbase:information_screen"
            + "|industrialforegoing:(infinity_backpack_block|mycelial_.*)|minecraft:.*(portal|gateway).*";
    // One regex for each line. An id is added when the game ended while it was tested
    private static final Path SKIP_FILE = Path.of("atltest-skip.txt");
    private static final Path CURRENT_FILE = Path.of("atltest-current.txt");
    private static final String KILL = "kill @e[type=!minecraft:player]";
    private static final int GIVE_UP_TICKS = 200;

    private final boolean blocks;
    private final List<String> items;
    private final Set<String> retried = new HashSet<>();
    private final BlockPos pos;
    private final Vec3 home;
    private final String dimension;
    private int index;
    private int step;
    private int slowTicks;
    private int missedInRow;
    private int menus;
    private int openTicks;
    private int syncedTicks;
    private boolean opened;
    private volatile boolean serverSynced;

    ItemPass(Minecraft minecraft, boolean blocks, String argument) throws IOException {
        this.blocks = blocks;
        home = minecraft.player.position();
        pos = minecraft.player.blockPosition().offset(2, 0, 0);
        dimension = minecraft.level.dimension().identifier().toString();

        int from = 0;
        int to = Integer.MAX_VALUE;
        var range = Pattern.compile("(\\d+)-(\\d+) ?(.*)").matcher(argument);
        if (range.matches()) {
            from = Integer.parseInt(range.group(1));
            to = Integer.parseInt(range.group(2));
            argument = range.group(3);
        }
        var skipped = new ArrayList<>(List.of(ALWAYS_SKIPPED));
        if (!argument.isEmpty())
            skipped.add(argument);
        if (Files.exists(CURRENT_FILE)) {
            var culprit = Files.readString(CURRENT_FILE).trim();
            LeakTest.log("SKIPPING " + culprit + " from now on, the game ended while it was tested. See " + SKIP_FILE);
            Files.writeString(SKIP_FILE, Pattern.quote(culprit) + "\n", StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
            Files.delete(CURRENT_FILE);
        }
        if (Files.exists(SKIP_FILE)) {
            Files.readAllLines(SKIP_FILE).stream().filter(line -> !line.isBlank()).forEach(skipped::add);
        }

        var all = blocks ? blocksToTest() : entitiesToTest();
        all.removeIf(id -> skipped.stream().anyMatch(id::matches));
        items = new ArrayList<>(all.subList(Math.min(from, all.size()), Math.min(to, all.size())));
        LeakTest.log((blocks ? "blocks " : "entities ") + items.size() + " of " + all.size() + " from " + from);

        inDimension(
                "fill " + coordinates(pos.offset(-3, -1, -3)) + " " + coordinates(pos.offset(3, -1, 3)) + " bedrock");
        LeakTest.serverCommand(KILL);
    }

    // One block for each block entity type and block class, the colours and tiers of a block are not repeated
    private static List<String> blocksToTest() {
        var ids = new LinkedHashSet<String>();
        var seen = new HashSet<List<Object>>();
        BuiltInRegistries.BLOCK_ENTITY_TYPE.forEach(type -> {
            for (var block : type.getValidBlocks()) {
                if (block.asItem() != Items.AIR && seen.add(List.of(type, block.getClass()))) {
                    ids.add(BuiltInRegistries.BLOCK.getKey(block).toString());
                }
            }
        });
        return new ArrayList<>(ids);
    }

    private static List<String> entitiesToTest() {
        var ids = new ArrayList<String>();
        BuiltInRegistries.ENTITY_TYPE.stream().filter(EntityType::canSummon).forEach(
                type -> ids.add(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
        return ids;
    }

    /** The game is fine, so the item that is tested right now is not the culprit of anything */
    static void forgetCurrent() {
        try {
            Files.deleteIfExists(CURRENT_FILE);
        } catch (IOException e) {
            LeakTest.log("could not delete " + CURRENT_FILE + ": " + e);
        }
    }

    /** @return true when the pass is over */
    boolean tick(Minecraft minecraft) throws IOException {
        if (index >= items.size()) {
            LeakTest.log((blocks ? "blocks" : "entities") + " done " + index + ", menus or screens opened: " + menus);
            LeakTest.serverCommand(KILL);
            forgetCurrent();
            return true;
        }
        var id = items.get(index);
        // A block or an entity can send the player to another dimension
        var current = minecraft.level.dimension().identifier().toString();
        if (!current.equals(dimension)) {
            LeakTest.log("DIMENSION CHANGED to " + current + " by " + id + ", back to " + dimension);
            closeMenu(minecraft);
            clear();
            goHome();
            LeakTest.waitForDimension(dimension);
            next();
            return false;
        }
        // The server can be behind. A click before the block is there would open the menu of the previous one
        if (blocks && step == 3 && !id.equals(clientBlock(minecraft))) {
            if (++slowTicks >= GIVE_UP_TICKS)
                missed(minecraft, id);
            return false;
        }

        int now = step++;
        if (now == 0) {
            start(minecraft, id);
        } else if (now == 3) {
            missedInRow = 0;
            if (blocks) {
                minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(pos), Direction.WEST, pos, false));
            }
            waitForServer(minecraft);
        }
        if (now < 3)
            return false;

        boolean menuOpen = minecraft.player.containerMenu != minecraft.player.inventoryMenu;
        if (!opened && (menuOpen || minecraft.screen != null)) {
            opened = true;
            menus++;
            LeakTest.log(
                    "menu " + id + " " + (minecraft.screen == null ? null : minecraft.screen.getClass().getName()));
        }
        if (serverSynced)
            syncedTicks++;
        if (opened)
            openTicks++;
        // A menu that arrives after its block is gone disconnects the client
        if (opened ? openTicks >= 3 && syncedTicks >= 3 : now >= 7 && syncedTicks >= 4) {
            closeMenu(minecraft);
            clear();
            next();
        }
        return false;
    }

    private void start(Minecraft minecraft, String id) throws IOException {
        LeakTest.log("item " + id);
        Files.writeString(CURRENT_FILE, id);
        opened = false;
        openTicks = 0;
        if (blocks)
            StuckSections.repair(minecraft, pos, id);
        // Picked up items, such as spawn eggs, would be used on the block
        LeakTest.serverCommand("clear @a");
        if (blocks && index % 5 == 0) {
            int entities = 0;
            for (var entity : minecraft.level.entitiesForRendering()) {
                if (!(entity instanceof Player))
                    entities++;
            }
            if (entities > 20)
                LeakTest.log("ENTITIES " + entities + " before " + id);
            LeakTest.serverCommand(KILL);
        }
        if (minecraft.player.position().distanceTo(home) > 0.7)
            goHome();
        inDimension(blocks ? "setblock " + coordinates(pos) + " " + id : "summon " + id + " " + coordinates(pos));
    }

    private void missed(Minecraft minecraft, String id) {
        LeakTest.log("NEVER PLACED " + id + ", the client sees " + clientBlock(minecraft));
        closeMenu(minecraft);
        clear();
        if (retried.add(id))
            items.add(id);
        next();
        LeakTest.pause(60);
        if (++missedInRow >= 8)
            LeakTest.stop("because " + missedInRow + " blocks in a row never appeared");
    }

    private void next() {
        index++;
        step = 0;
        slowTicks = 0;
    }

    // Twice, so that what the click started on the server is done too
    private void waitForServer(Minecraft minecraft) {
        serverSynced = false;
        syncedTicks = 0;
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> server.execute(() -> serverSynced = true));
    }

    private void clear() {
        if (blocks) {
            inDimension("setblock " + coordinates(pos) + " air");
        } else {
            LeakTest.serverCommand(KILL);
        }
    }

    private void goHome() {
        inDimension("tp @a " + home.x + " " + home.y + " " + home.z);
    }

    private void inDimension(String command) {
        LeakTest.serverCommand("execute in " + dimension + " run " + command);
    }

    private String clientBlock(Minecraft minecraft) {
        return BuiltInRegistries.BLOCK.getKey(minecraft.level.getBlockState(pos).getBlock()).toString();
    }

    private static void closeMenu(Minecraft minecraft) {
        if (minecraft.player.containerMenu != minecraft.player.inventoryMenu)
            minecraft.player.closeContainer();
        if (minecraft.screen != null)
            minecraft.setScreen(null);
    }

    private static String coordinates(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }
}

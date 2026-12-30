package dev.uncandango.alltheleaks.leaktest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if <=1.21.1 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Block;
*///?}
//? if 1.21.1 {
/*import dev.uncandango.alltheleaks.leaktest.mixin.EntityRenderDispatcherAccessor;
*///?}
//? if forge {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.Map;
*///?}

import java.io.IOException;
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
    private static final int GIVE_UP_TICKS = 200;
    // The part of the platform around the block that is kept clean, the platform is a little bigger
    private static final int RADIUS = 6;
    private static final int HEIGHT = 6;
    private static final int DEPTH = 3;

    private final boolean blocks;
    private final boolean scouting;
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

    ItemPass(Minecraft minecraft, boolean blocks, boolean scouting, String argument) throws IOException {
        this.blocks = blocks;
        this.scouting = scouting;
        home = minecraft.player.position();
        pos = minecraft.player.blockPosition().offset(2, 0, 0);
        dimension = LeakTest.dimensionId(minecraft.level.dimension());

        int from = 0;
        int to = Integer.MAX_VALUE;
        var range = Pattern.compile("(\\d+)-(\\d+) ?(.*)").matcher(argument);
        if (range.matches()) {
            from = Integer.parseInt(range.group(1));
            to = Integer.parseInt(range.group(2));
            argument = range.group(3);
        }
        var all = blocks ? blocksToTest() : entitiesToTest();
        all.removeIf(Progress.skipped(argument));
        if (scouting) {
            var passed = Progress.passed();
            all.removeIf(id -> passed.contains(key(id)));
        }
        items = new ArrayList<>(all.subList(Math.min(from, all.size()), Math.min(to, all.size())));
        LeakTest.log((scouting ? "scout " : "") + (blocks ? "blocks " : "entities ") + items.size() + " of "
                + all.size() + " from " + from);

        fill(-1, -1, "bedrock");
        LeakTest.killEntities();
    }

    // One block for each block entity type and block class, the colours and tiers of a block are not repeated
    private static List<String> blocksToTest() {
        var ids = new LinkedHashSet<String>();
        var seen = new HashSet<List<Object>>();
        BuiltInRegistries.BLOCK_ENTITY_TYPE.forEach(type -> {
            //? if forge {
            /*Set<Block> blocks = ObfuscationReflectionHelper.getPrivateValue(BlockEntityType.class, type, "f_58915_"); // validBlocks
            *///?} else {
            var blocks = type.getValidBlocks();
            //?}
            for (var block : blocks) {
                if (block.asItem() != Items.AIR && seen.add(List.of(type, block.getClass()))) {
                    ids.add(BuiltInRegistries.BLOCK.getKey(block).toString());
                }
            }
        });
        return new ArrayList<>(ids);
    }

    private static List<String> entitiesToTest() {
        var ids = new ArrayList<String>();
        // The game crashes when it renders an entity that has no renderer
        //? if forge {
        /*Map<EntityType<?>, EntityRenderer<?>> renderers = ObfuscationReflectionHelper.getPrivateValue(
                EntityRenderDispatcher.class, Minecraft.getInstance().getEntityRenderDispatcher(), "f_114362_"); // renderers
        *///?}
        //? if 1.21.1 {
        /*var dispatcher = (EntityRenderDispatcherAccessor) Minecraft.getInstance().getEntityRenderDispatcher();
        var renderers = dispatcher.atlleaktest$getRenderers();
        *///?}
        BuiltInRegistries.ENTITY_TYPE.stream().filter(EntityType::canSummon).forEach(type -> {
            var id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            //? if <=1.21.1 {
            /*if (!renderers.containsKey(type)) {
                LeakTest.log("NO RENDERER " + id);
                return;
            }
            *///?}
            ids.add(id);
        });
        return ids;
    }

    /** @return true when the pass is over */
    boolean tick(Minecraft minecraft) throws IOException {
        if (index >= items.size()) {
            LeakTest.log((blocks ? "blocks" : "entities") + " done " + index + ", menus or screens opened: " + menus);
            LeakTest.killEntities();
            Progress.forgetCurrent();
            return true;
        }
        var id = items.get(index);
        try {
            test(minecraft, id);
        } catch (RuntimeException e) {
            // An error on the client, such as one in the click handler of the block, does not end the game
            LeakTest.logError("FAILED " + id, e);
            // The click was not sent, so the server never confirms it and the client would not update this position
            // again
            minecraft.level.handleBlockChangedAck(Integer.MAX_VALUE);
            closeMenu(minecraft);
            clear();
            pass(id);
        }
        return false;
    }

    private void test(Minecraft minecraft, String id) throws IOException {
        // A block or an entity can send the player to another dimension
        var current = LeakTest.dimensionId(minecraft.level.dimension());
        if (!current.equals(dimension)) {
            LeakTest.log("DIMENSION CHANGED to " + current + " by " + id + ", back to " + dimension);
            closeMenu(minecraft);
            clear();
            goHome();
            LeakTest.waitForDimension(dimension);
            pass(id);
            return;
        }
        // The server can be behind. A click before the block is there would open the menu of the previous one
        if (blocks && step == 3 && !id.equals(clientBlock(minecraft))) {
            if (++slowTicks >= GIVE_UP_TICKS)
                missed(minecraft, id);
            return;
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
            return;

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
            pass(id);
        }
    }

    private void start(Minecraft minecraft, String id) throws IOException {
        LeakTest.log("item " + id);
        Progress.started(id);
        opened = false;
        openTicks = 0;
        if (blocks)
            StuckSections.repair(minecraft, pos, id);
        // Picked up items, such as spawn eggs, would be used on the block
        LeakTest.serverCommand("clear @a");
        // Spawners, nests and the like release entities, and the next blocks should not be tested among them
        if (blocks) {
            int entities = 0;
            for (var entity : minecraft.level.entitiesForRendering()) {
                if (!(entity instanceof Player))
                    entities++;
            }
            if (entities > 20)
                LeakTest.log("ENTITIES " + entities + " before " + id);
            LeakTest.killEntities();
        }
        if (minecraft.player.position().distanceTo(home) > 0.7)
            goHome();
        repairPlatform(minecraft, id);
        inDimension(blocks ? "setblock " + coordinates(pos) + " " + id : "summon " + id + " " + coordinates(pos));
    }

    // Some blocks and entities place others next to them or replace the bedrock. A falling block becomes sand right where
    // the next entity is summoned
    private void repairPlatform(Minecraft minecraft, String id) {
        var damaged = BlockPos.betweenClosedStream(pos.offset(-RADIUS, -DEPTH, -RADIUS), pos.offset(RADIUS, HEIGHT, RADIUS))
                // The previous block was only just removed, the client may not know that yet
                .filter(near -> !near.equals(pos)).filter(near -> {
                    var state = minecraft.level.getBlockState(near);
                    return near.getY() == pos.getY() - 1 ? !state.is(Blocks.BEDROCK) : !state.isAir();
                }).map(near -> BuiltInRegistries.BLOCK.getKey(minecraft.level.getBlockState(near).getBlock()).toString())
                .distinct().toList();
        if (damaged.isEmpty())
            return;
        LeakTest.log("REPAIRED the platform before " + id + ", there was " + damaged);
        fill(0, HEIGHT, "air");
        fill(-DEPTH, -2, "air");
        fill(-1, -1, "bedrock");
    }

    private void fill(int fromY, int toY, String block) {
        inDimension("fill " + coordinates(pos.offset(-RADIUS, fromY, -RADIUS)) + " "
                + coordinates(pos.offset(RADIUS, toY, RADIUS)) + " " + block);
    }

    private void missed(Minecraft minecraft, String id) throws IOException {
        LeakTest.log("NEVER PLACED " + id + ", the client sees " + clientBlock(minecraft));
        closeMenu(minecraft);
        clear();
        if (retried.add(id)) {
            items.add(id);
            missedInRow++;
            next();
        } else {
            // It removes itself or can't be placed there
            Progress.skip(id);
            pass(id);
        }
        LeakTest.pause(60);
        if (missedInRow >= 8)
            LeakTest.stop("because " + missedInRow + " blocks in a row never appeared");
    }

    private String key(String id) {
        return (blocks ? "block " : "entity ") + id;
    }

    private void pass(String id) throws IOException {
        if (scouting)
            Progress.addPassed(key(id));
        next();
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
            //? if <=1.21.1 {
            /*var level = Minecraft.getInstance().level.dimension();
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (LeakTest.dimensionId(level).equals(dimension))
                server.execute(() -> removeBlock(server.getLevel(level)));
            else
                inDimension("setblock " + coordinates(pos) + " air");
            *///?} else {
            inDimension("setblock " + coordinates(pos) + " air");
            //?}
        } else {
            LeakTest.killEntities();
        }
    }

    //? if <=1.21.1 {
    /*// Same as the setblock command, which leaves the block there when its container throws while it is emptied
    private void removeBlock(ServerLevel level) {
        try {
            Clearable.tryClear(level.getBlockEntity(pos));
        } catch (RuntimeException e) {
            LeakTest.log(
                    "CAN'T EMPTY " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()) + ": " + e);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.blockUpdated(pos, Blocks.AIR);
        // Some blocks leave their block entity behind, and the next block would get it
        if (level.getBlockEntity(pos) != null) {
            LeakTest.log("LEFT ITS BLOCK ENTITY " + level.getBlockEntity(pos).getClass().getName());
            level.removeBlockEntity(pos);
        }
    }
    *///?}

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

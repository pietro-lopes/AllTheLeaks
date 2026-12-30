package dev.uncandango.heapleaks;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipInputStream;

/**
 * What uses the memory of a heap dump, leaked or not. An object dominates another one when every way from the roots to that one
 * goes through it, so without it the other one would be free too. Each object has one closest dominator, which makes a tree, and
 * what an object keeps in memory is the size of everything below it.
 * <p>
 * The nodes are the objects with their number in the index, then the classes, which hold what is in their static fields, and then the
 * root of all. The tree is made with the Semi-NCA algorithm and saved next to the index. It needs 20 bytes of memory for each node, and some more to have room for the arrays.
 */
final class Dominators {
    private static final int MAGIC = 0x444F4D31, BYTES_PER_NODE = 20;
    private static final int LINES = 100, ROWS = 100, GREW = 20, SAME_CLASS = 3;
    /** Files of the tree, the others are only there while it is made */
    private static final String PARENTS = "dominators", RETAINED = "retained", OBJECTS = "objects", META = "dominators-meta";
    private static final String OUT = "out.tmp", OUT_STARTS = "out-starts.tmp", TREE = "tree.tmp";

    private final HeapLeaks x;
    private final int n, classes, root, nodes;
    private int reached;
    private long total, garbage;

    // From the roots and the classes to objects. The ones of node i, from the first class on, start at extraFirst[i - n]
    private int[] extraFirst, extraTo;
    private long[] extraIn; // target << 32 | node that points to it, sorted

    private Dominators(HeapLeaks x) {
        this.x = x;
        n = x.n;
        classes = x.classList.size();
        root = Math.addExact(n, classes);
        nodes = root + 1;
    }

    // ---- files ----
    /** A file in the memory of the system, for reads all over it. For one thread at a time or many */
    private static final class Mapped {
        static final int SHIFT = 30;
        final MappedByteBuffer[] parts;

        Mapped(Path file) throws IOException {
            try (var ch = FileChannel.open(file, StandardOpenOption.READ)) {
                parts = new MappedByteBuffer[(int) ((ch.size() + (1L << SHIFT) - 1) >>> SHIFT)];
                for (int i = 0; i < parts.length; i++) {
                    long from = (long) i << SHIFT;
                    parts[i] = ch.map(FileChannel.MapMode.READ_ONLY, from, Math.min(1L << SHIFT, ch.size() - from));
                }
            }
        }
        /** @param i position in values of 4 bytes, which never cross two parts */
        int get(long i) { return parts[(int) (i >>> SHIFT - 2)].getInt((int) (i << 2) & (1 << SHIFT) - 1); }

        /** Windows does not delete files that are mapped, and there is no other way to end that before Java 22 */
        void close() {
            try {
                var type = Class.forName("sun.misc.Unsafe");
                var field = type.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                var clean = type.getMethod("invokeCleaner", ByteBuffer.class);
                for (var part : parts) clean.invoke(field.get(null), part);
            } catch (ReflectiveOperationException | RuntimeException e) {
                System.out.println("The temporary files stay until the process ends: " + e);
            }
            Arrays.fill(parts, null);
        }
    }

    private Path file(String name) { return x.dir.resolve(name); }

    private DataInputStream open(String name) throws IOException {
        return new DataInputStream(new BufferedInputStream(Files.newInputStream(file(name)), 1 << 20));
    }
    private DataOutputStream create(String name) throws IOException {
        return new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file(name)), 1 << 20));
    }

    private interface Ints { int get(int i); }
    private interface IntsTo { void set(int i, int value); }

    private void write(String name, int count, Ints values) throws IOException {
        try (var out = FileChannel.open(file(name), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            var b = ByteBuffer.allocateDirect(1 << 20);
            for (int i = 0; i < count;) {
                b.clear();
                for (; i < count && b.hasRemaining(); i++) b.putInt(values.get(i));
                for (b.flip(); b.hasRemaining();) out.write(b);
            }
        }
    }
    private void read(String name, int count, IntsTo to) throws IOException {
        try (var in = FileChannel.open(file(name), StandardOpenOption.READ)) {
            var b = ByteBuffer.allocateDirect(1 << 20);
            for (int i = 0; i < count;) {
                b.clear().limit((int) Math.min(b.capacity(), 4L * (count - i)));
                while (b.hasRemaining()) if (in.read(b) < 0) throw new IOException(name + " is too short");
                for (b.flip(); b.hasRemaining(); i++) to.set(i, b.getInt());
            }
        }
    }

    private interface Each { void node(int node, long retained); }

    /** Only the nodes that something holds */
    private void eachRetained(Each each) throws IOException {
        try (var in = open(RETAINED)) {
            for (int i = 0; i < nodes; i++) { long bytes = in.readLong(); if (bytes >= 0) each.node(i, bytes); }
        }
    }

    // ---- the tree ----
    static Dominators of(HeapLeaks x, int threads) throws Exception {
        var d = new Dominators(x);
        d.readRoots();
        if (!d.load()) d.make(threads);
        System.out.printf("DOMINATORS %d bytes in %d objects and classes, %d bytes of garbage%n", d.total, d.reached - 1, d.garbage);
        return d;
    }

    private boolean load() throws IOException {
        if (!Files.exists(file(META))) return false;
        try (var in = open(META)) {
            if (in.readInt() != MAGIC || in.readInt() != nodes) return false;
            reached = in.readInt(); total = in.readLong(); garbage = in.readLong();
        }
        HeapLeaks.phase("load dominators");
        return true;
    }

    private void make(int threads) throws Exception {
        System.gc(); // what making the index left behind would count as used
        // a quarter more, each array needs a free area as big as itself
        long needed = ((long) nodes * BYTES_PER_NODE * 5 / 4 >> 20) + HeapLeaks.used() + 200, allowed = Runtime.getRuntime().maxMemory() >> 20;
        if (needed > allowed)
            throw new IllegalStateException("not enough memory for " + n + " objects, run it again with java -Xmx" + needed + "m. Now it can only use " + allowed + " MB. The index is kept");
        writeOut(threads);
        try {
            tree();
        } finally {
            for (var name : List.of(OUT, OUT_STARTS, TREE)) Files.deleteIfExists(file(name));
        }
        try (var out = create(META)) {
            out.writeInt(MAGIC); out.writeInt(nodes); out.writeInt(reached); out.writeLong(total); out.writeLong(garbage);
        }
    }

    private void readRoots() {
        var to = new ArrayList<HeapLeaks.LongList>();
        for (int i = 0; i <= classes; i++) to.add(null);
        for (int r = 0; r < x.rootObj.n; r++) {
            int i = x.ix(x.rootObj.a[r]);
            var k = x.rootA.a[r] == 0 ? null : x.classes.get(x.rootA.a[r]);
            if (i >= 0) add(to, k == null ? classes : k.num, i);
        }
        // the loader, signers and protection domain of a class
        for (int c = 0; c < classes; c++) for (int at = 21; at <= 37; at += 8) { int i = x.ix(x.d.i8(x.classPos.a[c] + at)); if (i >= 0) add(to, c, i); }
        // nothing in the index points to classes, so all of them count as held by the root
        for (int c = 0; c < classes; c++) add(to, classes, n + c);
        extraFirst = new int[classes + 2];
        for (int i = 0; i <= classes; i++) extraFirst[i + 1] = extraFirst[i] + (to.get(i) == null ? 0 : to.get(i).n);
        extraTo = new int[extraFirst[classes + 1]];
        extraIn = new long[extraTo.length];
        for (int i = 0, at = 0; i <= classes; i++) for (int j = extraFirst[i]; j < extraFirst[i + 1]; j++, at++) {
            extraTo[at] = (int) to.get(i).a[j - extraFirst[i]];
            extraIn[at] = (long) extraTo[at] << 32 | n + i;
        }
        Arrays.sort(extraIn);
    }
    private static void add(List<HeapLeaks.LongList> to, int from, int target) {
        if (to.get(from) == null) to.set(from, new HeapLeaks.LongList());
        to.get(from).add(target);
    }
    /** Where the ones that point to a node start in extraIn */
    private int extraIn(int node) {
        int at = Arrays.binarySearch(extraIn, (long) node << 32);
        return at < 0 ? -at - 1 : at;
    }

    /** The index only has who points to an object. Writes where it points to, and its class and size */
    private void writeOut(int threads) throws Exception {
        var m = x.new Marker(1);
        m.close();
        var in = HeapLeaks.readers(x.dump, threads);
        var out = HeapLeaks.writers(file(OUT), threads);
        var starts = HeapLeaks.writers(file(OUT_STARTS), threads);
        var objects = HeapLeaks.writers(file(OBJECTS), threads);
        int per = 1 << 10;
        var end = new AtomicLong(1); // 0 is for objects that point to nothing
        HeapLeaks.parallel(threads, (x.sample.length + per - 1) / per, (t, job) -> {
            var d = in[t];
            var w = x.new Walker(d, x.sample[job * per]);
            long first = (long) job * per << HeapLeaks.SAMPLE;
            int count = (int) Math.min((long) per << HeapLeaks.SAMPLE, n - first);
            int[] list = new int[1 << 18], me = new int[count], at = new int[count];
            int size = 0;
            for (int i = 0; i < count; i++, w.skip()) {
                long o = w.object(), bytes;
                int tag = d.u1(o), kind, start = size++;
                me[i] = x.ix(d.i8(o + 1));
                if (tag == 0x23) {
                    int type = d.u1(o + 17);
                    kind = classes + type;
                    bytes = HeapLeaks.Marker.align(16 + (long) d.i4(o + 13) * HeapLeaks.size(type));
                } else {
                    var k = x.classes.get(d.i8(o + (tag == 0x22 ? 17 : 13)));
                    kind = k.num;
                    int slots = tag == 0x22 ? d.i4(o + 13) : k.refs.length;
                    if (size + slots >= list.length) list = Arrays.copyOf(list, (int) Math.min(Integer.MAX_VALUE - 8, Math.max(list.length * 2L, size + slots + 1L)));
                    for (int j = 0; j < slots; j++) { int to = x.ix(d.i8(o + (tag == 0x22 ? 25 + 8L * j : k.refs[j]))); if (to >= 0) list[size++] = to; }
                    bytes = tag == 0x22 ? HeapLeaks.Marker.align(16 + (long) slots * m.refSize) : m.sizes[k.num];
                }
                objects[t].put8(8L * me[i], (long) kind << 32 | bytes >>> 3);
                if (size == start + 1) { at[i] = -1; size--; }
                else { at[i] = start; list[start] = size - start - 1; }
                if (size + 1 >= list.length) list = Arrays.copyOf(list, list.length * 2);
            }
            long base = end.getAndAdd(size);
            if (base + size >= 1L << 32) throw new IllegalStateException("too many references");
            for (int i = 0; i < size; i++) out[t].put4(4 * (base + i), list[i]);
            for (int i = 0; i < count; i++) starts[t].put4(4L * me[i], at[i] < 0 ? 0 : (int) (base + at[i]));
        });
        for (int t = 0; t < threads; t++) { in[t].close(); out[t].close(); starts[t].close(); objects[t].close(); }
        HeapLeaks.phase("write where objects point to");
    }

    // Nodes have the numbers in which a depth first search found them, 1 is the root and 0 is for nodes that it did not find
    private int[] number, node, ancestor, label, path = new int[1 << 10];

    private void tree() throws IOException {
        number = new int[nodes];
        node = new int[nodes + 1];
        ancestor = new int[nodes + 1];
        int[] semi = new int[nodes + 1]; // first how many of its references were followed
        search(semi);
        HeapLeaks.phase("search depth first");

        // the parents are needed again after ancestor was changed
        write(TREE, reached + 1, i -> ancestor[i]);
        label = new int[reached + 1];
        for (int i = 0; i <= reached; i++) label[i] = i;
        var edges = new Mapped(file("edges"));
        var starts = new Mapped(file("starts"));
        try {
            for (int i = reached; i > 1; i--) {
                int v = node[i], best = ancestor[i];
                if (v < n) {
                    int b = x.bucketOf(v);
                    long from = x.bucketBase[b] + starts.get(v);
                    long to = v + 1 < n && x.bucketOf(v + 1) == b ? x.bucketBase[b] + starts.get(v + 1) : x.bucketBase[b + 1];
                    for (; from < to; from++) {
                        int p = number[edges.get(from)];
                        if (p != 0) best = Math.min(best, lowest(p, i));
                    }
                }
                for (int e = extraIn(v); e < extraIn.length && (int) (extraIn[e] >>> 32) == v; e++) best = Math.min(best, lowest(number[(int) extraIn[e]], i));
                semi[i] = label[i] = best;
            }
        } finally {
            edges.close();
            starts.close();
        }
        // the arrays are used again, a new one needs a free area as big as itself and there can be none
        int[] dominator = ancestor;
        ancestor = label = path = null;
        read(TREE, reached + 1, (i, parent) -> dominator[i] = parent);
        for (int i = 2; i <= reached; i++) {
            int d = dominator[i];
            while (d > semi[i]) d = dominator[d];
            dominator[i] = d;
        }
        HeapLeaks.phase("find dominators");

        // all sizes are a multiple of 8, and without a sign that is enough for 32 GB
        int[] retained = semi;
        Arrays.fill(retained, 0);
        try (var in = open(OBJECTS)) {
            for (int i = 0; i < n; i++) {
                int eighths = (int) in.readLong();
                if (number[i] == 0) garbage += (eighths & 0xffffffffL) << 3;
                else { retained[number[i]] = eighths; total += (eighths & 0xffffffffL) << 3; }
            }
        }
        if (total >= 1L << 35) throw new IllegalStateException("only for heap dumps with less than 32 GB of objects");
        for (int i = reached; i > 1; i--) retained[dominator[i]] += retained[i];
        write(PARENTS, nodes, i -> i == root || number[i] == 0 ? -1 : node[dominator[number[i]]]);
        try (var out = create(RETAINED)) { for (int i = 0; i < nodes; i++) out.writeLong(number[i] == 0 ? -1 : (retained[number[i]] & 0xffffffffL) << 3); }
        number = node = null;
        HeapLeaks.phase("add up sizes");
    }

    private void search(int[] followed) throws IOException {
        var out = new Mapped(file(OUT));
        var starts = new Mapped(file(OUT_STARTS));
        try {
            int found = 1, now = 1;
            number[root] = 1;
            node[1] = root;
            while (now != 0) {
                int v = node[now], next = -1, i = followed[now];
                if (v < n) {
                    long at = starts.get(v) & 0xffffffffL;
                    for (int count = at == 0 ? 0 : out.get(at); i < count && next < 0;) { int to = out.get(at + 1 + i++); if (number[to] == 0) next = to; }
                } else {
                    for (int at = extraFirst[v - n], count = extraFirst[v - n + 1] - at; i < count && next < 0;) { int to = extraTo[at + i++]; if (number[to] == 0) next = to; }
                }
                followed[now] = i;
                if (next < 0) { now = ancestor[now]; continue; }
                number[next] = ++found;
                node[found] = next;
                ancestor[found] = now;
                now = found;
            }
            reached = found;
        } finally {
            out.close();
            starts.close();
        }
    }

    /** The lowest label between v and its last ancestor above i. Shortens the way there for the next time */
    private int lowest(int v, int i) {
        if (ancestor[v] <= i) return label[v];
        int size = 0;
        do {
            if (size == path.length) path = Arrays.copyOf(path, size * 2);
            path[size++] = v;
            v = ancestor[v];
        } while (ancestor[v] > i);
        int low = label[v], top = ancestor[v];
        while (size > 0) {
            v = path[--size];
            ancestor[v] = top;
            low = label[v] = Math.min(low, label[v]);
        }
        return low;
    }

    // ---- names ----
    private int kind(int node) throws IOException {
        if (objects == null) objects = HeapLeaks.Reader.random(file(OBJECTS));
        return objects.i4(8L * node);
    }
    private HeapLeaks.Reader objects;

    private String kindName(int kind) { return kind < classes ? x.className(x.classList.get(kind).id) : "[" + "ZCFDBSIJ".charAt(kind - classes - 4); }

    /** The mod of a class, or its package when no mod has it. Empty for those of Java, everyone uses them */
    private String owner(String cls) {
        int start = 0;
        while (cls.startsWith("[", start)) start++;
        if (start > 0 && !cls.startsWith("L", start)) return "";
        if (start > 0) start++;
        var name = cls.substring(start);
        if (name.matches("(java|javax|jdk|sun|com\\.sun)\\..*")) return "";
        var module = x.module(cls);
        if (!module.isEmpty()) return module.matches("(java|jdk)\\..*") ? "" : module;
        var parts = name.split("\\.");
        int deep = name.startsWith("net.minecraft.") || name.startsWith("com.mojang.") ? 2 : 3;
        return parts.length == 1 ? "(no package)" : String.join(".", Arrays.copyOf(parts, Math.min(deep, parts.length - 1))) + ".*";
    }

    private final Map<Long, Long> statics = new HashMap<>(); // class number << 32 | object to the name of the field

    /** How the dominator points to a node, empty when it only does so through others */
    private String via(int dominator, int node) {
        if (dominator == root || node >= n) return "";
        if (dominator >= n) {
            if (statics.isEmpty()) for (int r = 0; r < x.rootObj.n; r++) {
                var c = x.rootA.a[r] == 0 ? null : x.classes.get(x.rootA.a[r]);
                int i = c == null ? -1 : x.ix(x.rootObj.a[r]);
                if (i >= 0) statics.putIfAbsent((long) c.num << 32 | i, x.rootB.a[r]);
            }
            var name = statics.get((long) (dominator - n) << 32 | node);
            return name == null ? "" : "." + x.string(name);
        }
        for (long i = x.first(node), last = x.last(node); i < last; i++) if (x.edges.i4(4 * i) == dominator) return x.text(x.ref(dominator, node));
        return "";
    }

    // ---- report ----
    private static final class Sum {
        final String name, module;
        int classes;
        long count, own, retained;

        Sum(String name, String module) { this.name = name; this.module = module; }
        /** The same in every heap dump, unlike the address of an object */
        String key(String table) { return table + "\t" + name + "\t" + module; }
    }

    private String share(long bytes) { return String.format(Locale.ROOT, "%.1f%%", total == 0 ? 0 : 100.0 * bytes / total); }

    /**
     * Adds up what the objects of each class and of each mod keep in memory. One that is below another of the same class or mod
     * is already part of that one, so it is left out
     */
    private void sums(List<Sum> byClass, List<Sum> byOwner) throws IOException {
        int kinds = classes + 12;
        int[] classOf = new int[kinds], ownerOf = new int[kinds];
        var classIds = new HashMap<String, Integer>();
        var ownerIds = new HashMap<String, Integer>();
        for (int k = 0; k < kinds; k++) {
            if (k >= classes && k < classes + 4) continue;
            var raw = kindName(k);
            var name = HeapLeaks.withoutNumber(raw);
            var owner = owner(raw);
            classOf[k] = classIds.computeIfAbsent(name + " " + owner, z -> { byClass.add(new Sum(name, owner)); return byClass.size() - 1; });
            byClass.get(classOf[k]).classes++;
            ownerOf[k] = owner.isEmpty() ? -1 : ownerIds.computeIfAbsent(owner, z -> { byOwner.add(new Sum(owner, "")); return byOwner.size() - 1; });
            if (ownerOf[k] >= 0 && k < classes) byOwner.get(ownerOf[k]).classes++;
        }
        int[] parent = new int[nodes], child = new int[nodes], sibling = new int[nodes], kind = new int[nodes];
        read(PARENTS, nodes, (i, p) -> {
            parent[i] = p;
            if (p >= 0) { sibling[i] = child[p]; child[p] = i + 1; }
        });
        try (var in = open(OBJECTS)) {
            for (int i = 0; i < n; i++) {
                long o = in.readLong();
                kind[i] = (int) (o >>> 32);
                if (parent[i] < 0) continue;
                var sum = byClass.get(classOf[kind[i]]);
                sum.count++;
                sum.own += (o & 0xffffffffL) << 3;
                if (ownerOf[kind[i]] < 0) continue;
                sum = byOwner.get(ownerOf[kind[i]]);
                sum.count++;
                sum.own += (o & 0xffffffffL) << 3;
            }
        }
        // a class is no instance of itself, but what is in its static fields belongs to its mod
        for (int c = 0; c < classes; c++) kind[n + c] = c;
        BitSet topOfClass = new BitSet(nodes), topOfOwner = new BitSet(nodes);
        int[] aboveClass = new int[byClass.size()], aboveOwner = new int[byOwner.size()];
        for (int i = child[root] - 1, next; i >= 0; i = next) {
            // enter it
            if (i < n && aboveClass[classOf[kind[i]]]++ == 0) topOfClass.set(i);
            if (ownerOf[kind[i]] >= 0 && aboveOwner[ownerOf[kind[i]]]++ == 0) topOfOwner.set(i);
            next = child[i] - 1;
            // leave all that are done
            while (next < 0 && i != root) {
                if (i < n) aboveClass[classOf[kind[i]]]--;
                if (ownerOf[kind[i]] >= 0) aboveOwner[ownerOf[kind[i]]]--;
                next = sibling[i] - 1;
                i = parent[i];
            }
        }
        eachRetained((i, bytes) -> {
            if (topOfClass.get(i)) byClass.get(classOf[kind[i]]).retained += bytes;
            if (topOfOwner.get(i)) byOwner.get(ownerOf[kind[i]]).retained += bytes;
        });
        for (var sums : List.of(byClass, byOwner)) {
            sums.removeIf(sum -> sum.count == 0 && sum.retained == 0);
            sums.sort(Comparator.comparingLong((Sum sum) -> sum.retained).reversed());
        }
        HeapLeaks.phase("add up classes and mods");
    }

    private static final class Line {
        final int node, run; // run: how many in a row above it have the same class
        final long retained;
        final List<Line> below = new ArrayList<>();
        final Map<Integer, long[]> others = new HashMap<>(); // class to count and size of the ones without a line

        Line(int node, long retained, int run) { this.node = node; this.retained = retained; this.run = run; }
    }

    /** A line that waits for its turn. FindLeaks only copies member classes, so it can't be local */
    private record Next(Line above, Line line) { }

    // The nodes that keep the most, and what they dominate of them
    private final Map<Integer, Long> big = new HashMap<>();
    private final Map<Integer, List<Integer>> bigBelow = new HashMap<>();
    private long bigLeast = 1 << 16;
    /** Names of big nodes that mean the same in another heap dump: the class and the fields from there to the object */
    private final Map<Integer, String> paths = new HashMap<>();

    private void findBig() throws IOException {
        while (true) {
            var found = new BitSet();
            long limit = bigLeast;
            eachRetained((i, bytes) -> { if (bytes >= limit) found.set(i); });
            // a long list has many that hold nearly all of it
            if (found.cardinality() > 200_000) { bigLeast *= 2; continue; }
            eachRetained((i, bytes) -> { if (found.get(i)) big.put(i, bytes); });
            break;
        }
        read(PARENTS, nodes, (i, p) -> { if (p >= 0 && big.containsKey(i)) bigBelow.computeIfAbsent(p, z -> new ArrayList<>()).add(i); });

        var nodesOf = new HashMap<String, Integer>();
        var twice = new HashSet<String>();
        var queue = new ArrayDeque<Integer>();
        for (int i : bigBelow.getOrDefault(root, List.of())) if (i >= n) { paths.put(i, x.className(x.classList.get(i - n).id)); queue.add(i); }
        while (!queue.isEmpty()) {
            int i = queue.remove();
            var path = paths.get(i);
            // classes of two class loaders, or two fields with the same name
            if (nodesOf.putIfAbsent(path, i) != null) twice.add(path);
            if (path.length() > 400) continue; // a long list
            for (int below : bigBelow.getOrDefault(i, List.of())) {
                var via = via(i, below);
                // the slot of an array can have something else the next time
                if (!via.startsWith(".")) continue;
                paths.put(below, path + via);
                queue.add(below);
            }
        }
        paths.values().removeIf(path -> twice.stream().anyMatch(t -> path.equals(t) || path.startsWith(t + ".")));
        HeapLeaks.phase("name the biggest");
    }

    /** Empty when it has no name to find it in the other heap dump */
    private String change(int node, long bytes) {
        var path = node == root ? "" : paths.get(node);
        if (path == null) return "";
        var old = before.get(node == root ? TOTAL : PATHS + "\t" + path + "\t");
        return old == null ? "new" : String.format(Locale.ROOT, "%+,.1f MB", (bytes - old[0]) / 1e6);
    }

    /** The biggest objects below a node, as a tree */
    private Line lines(int top, long retained) throws IOException {
        long least = Math.max(bigLeast, retained / 1000);
        var first = new Line(top, retained, 0);
        var shown = new HashMap<Integer, Line>();
        var queue = new PriorityQueue<Next>(Comparator.comparingLong((Next next) -> -next.line.retained).thenComparingInt(next -> next.line.node));
        queue.add(new Next(null, first));
        while (!queue.isEmpty() && shown.size() <= LINES) {
            var next = queue.remove();
            var line = next.line;
            shown.put(line.node, line);
            if (next.above != null) next.above.below.add(line);
            if (line.run >= SAME_CLASS) continue;
            for (int i : bigBelow.getOrDefault(line.node, List.of())) if (big.get(i) >= least)
                queue.add(new Next(line, new Line(i, big.get(i), i < n && line.node < n && kind(i) == kind(line.node) ? line.run + 1 : 0)));
        }
        var parts = new HashMap<Integer, Line>();
        var bits = new BitSet();
        shown.keySet().forEach(bits::set);
        read(PARENTS, nodes, (i, p) -> { if (p >= 0 && bits.get(p) && !bits.get(i)) parts.put(i, shown.get(p)); });
        eachRetained((i, bytes) -> {
            var line = parts.get(i);
            if (line == null) return;
            int kind;
            try { kind = i < n ? kind(i) : -1; } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
            var sum = line.others.computeIfAbsent(kind, z -> new long[2]);
            sum[0]++;
            sum[1] += bytes;
        });
        return first;
    }

    private String text(int node) throws IOException {
        if (node == root) return "everything";
        if (node >= n) return "class " + HeapLeaks.readable(HeapLeaks.simple(x.className(x.classList.get(node - n).id)));
        return HeapLeaks.readable(HeapLeaks.simple(kindName(kind(node)))) + " " + x.id(node);
    }
    private String ownerOf(int node) throws IOException {
        var owner = node == root ? "" : owner(node < n ? kindName(kind(node)) : x.className(x.classList.get(node - n).id));
        return owner.isEmpty() ? "" : "   [" + owner + "]";
    }

    private void print(PrintStream out, Line line, int above, int deep) throws IOException {
        var via = above < 0 ? "" : via(above, line.node);
        row(out, line.retained, change(line.node, line.retained), deep, (via.isEmpty() ? "" : via + " = ") + text(line.node) + ownerOf(line.node));
        // one that is nearly all of what is above it does not need another step to the right
        for (var below : line.below) print(out, below, line.node, line.below.size() == 1 && below.retained >= line.retained * 0.9 ? deep : deep + 1);
        groups(line).forEach(e -> row(out, e.getValue()[1], "", deep + 1, (e.getKey() < 0 ? "classes" : HeapLeaks.readable(HeapLeaks.simple(kindName(e.getKey())))) + String.format(Locale.ROOT, " (x%,d)", e.getValue()[0])));
    }
    /** The ones without a line that are worth one */
    private List<Map.Entry<Integer, long[]>> groups(Line line) {
        return line.others.entrySet().stream().sorted(Comparator.comparingLong(e -> -e.getValue()[1])).limit(3).filter(e -> e.getValue()[1] >= total / 1000).toList();
    }
    private void row(PrintStream out, long bytes, String change, int deep, String text) {
        out.println(String.format(Locale.ROOT, "%,10.1f MB %6s  ", bytes / 1e6, share(bytes)) + (before.isEmpty() ? "" : String.format("%13s  ", change)) + "  ".repeat(deep) + text);
    }

    // ---- the tree for programs ----
    /**
     * The same tree as JSON, in a comment that Markdown does not show. The web page of the reports makes a table of it, so fields can
     * be added, but the ones that are there have to stay as they are, or VERSION has to change
     */
    private void data(PrintStream out, Line top, String dump) throws IOException {
        out.print("<!-- alltheleaks:dominators\n{\"version\":" + DATA_VERSION + ",\"dump\":" + json(dump) + (before.isEmpty() ? "" : ",\"comparedWith\":" + json(beforeName))
                + ",\"totalBytes\":" + total + ",\"garbageBytes\":" + garbage);
        if (leakedCount > 0) {
            var old = before.get(LEAKED);
            out.print(",\"leaked\":{\"count\":" + leakedCount + ",\"bytes\":" + leakedBytes + (old == null ? "" : ",\"change\":" + (leakedBytes - old[0])) + "}");
        }
        out.print(",\"rows\":[");
        data(out, top, -1, -1, new int[1]);
        out.println("\n]}\n-->\n");
    }
    private static final int DATA_VERSION = 1;

    private void data(PrintStream out, Line line, int above, int parent, int[] ids) throws IOException {
        int node = line.node, id = ids[0]++;
        var type = node == root ? "" : node < n ? kindName(kind(node)) : x.className(x.classList.get(node - n).id);
        var via = above < 0 ? "" : via(above, node);
        var path = node == root ? "" : paths.get(node);
        out.print(row(id, parent, node == root ? "root" : node < n ? "object" : "class", line.retained)
                + (via.isEmpty() ? "" : ",\"via\":" + json(via))
                + (node == root ? "" : ",\"type\":" + json(HeapLeaks.readable(type)))
                + (node < n ? ",\"address\":" + json(x.id(node).substring(1)) : "")
                + mod(type));
        if (path != null && !before.isEmpty()) {
            var old = before.get(node == root ? TOTAL : PATHS + "\t" + path + "\t");
            out.print(",\"change\":" + (old == null ? "\"new\"" : line.retained - old[0]));
        }
        out.print("}");
        for (var below : line.below) data(out, below, node, id, ids);
        for (var e : groups(line)) {
            type = e.getKey() < 0 ? "" : kindName(e.getKey());
            out.print(row(ids[0]++, id, "group", e.getValue()[1]) + ",\"type\":" + (type.isEmpty() ? "null" : json(HeapLeaks.readable(type))) + ",\"count\":" + e.getValue()[0] + mod(type) + "}");
        }
    }
    private static String row(int id, int parent, String kind, long bytes) {
        return (id == 0 ? "\n" : ",\n") + "{\"id\":" + id + ",\"parent\":" + (parent < 0 ? "null" : parent) + ",\"kind\":\"" + kind + "\",\"bytes\":" + bytes;
    }
    private String mod(String type) {
        var owner = type.isEmpty() ? "" : owner(type);
        return owner.isEmpty() ? "" : ",\"mod\":" + json(owner);
    }
    /** Without two hyphens in a row, they would end the comment */
    static String json(String s) {
        var r = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') r.append('\\').append(c);
            else if (c < ' ' || c > '~' || c == '<' || c == '>' || c == '-' && i > 0 && s.charAt(i - 1) == '-') r.append(String.format("\\u%04x", (int) c));
            else r.append(c);
        }
        return r.append('"').toString();
    }

    /** What was kept in memory in the heap dump before, by the key of a row. Empty when there is nothing to compare with */
    private final Map<String, long[]> before = new HashMap<>();
    private String beforeName = "";

    private void readBefore(Path file, String name) throws IOException {
        for (var line : Files.readAllLines(file)) {
            var parts = line.split("\t", -1);
            if (parts.length == 5) before.put(parts[0] + "\t" + parts[1] + "\t" + parts[2], new long[] { Long.parseLong(parts[3]), Long.parseLong(parts[4]) });
        }
        beforeName = name;
    }
    private static final String TOTAL = "total\t\t", LEAKED = "leaked\t\t", MODS = "mod", CLASSES = "class", PATHS = "path";

    /** For the comparison of the next one */
    private void writeData(Path file, List<Sum> byClass, List<Sum> byOwner) throws IOException {
        var lines = new ArrayList<String>();
        lines.add(TOTAL + "\t" + total + "\t" + (reached - 1));
        lines.add(LEAKED + "\t" + leakedBytes + "\t" + leakedCount);
        for (var sum : byOwner) lines.add(sum.key(MODS) + "\t" + sum.retained + "\t" + sum.count);
        for (var sum : byClass) lines.add(sum.key(CLASSES) + "\t" + sum.retained + "\t" + sum.count);
        paths.forEach((node, path) -> lines.add(PATHS + "\t" + path + "\t\t" + big.get(node) + "\t1"));
        Files.write(file, lines);
    }

    private void table(PrintStream out, String what, List<Sum> sums, int most, String table) {
        boolean modules = table.equals(CLASSES), changes = !before.isEmpty();
        int top = Math.min(most, sums.size());
        out.println("<details>\n<summary>The " + top + " biggest of " + String.format(Locale.ROOT, "%,d", sums.size()) + "</summary>\n");
        rows(out, what, sums.subList(0, top), modules, changes, table);
        out.println("\n</details>\n");
    }

    private void rows(PrintStream out, String what, List<Sum> sums, boolean modules, boolean changes, String table) {
        out.println("| # | Keeps in memory |" + (changes ? " Change |" : "") + " Share | Own size | Instances |" + (changes ? " Change |" : "") + " " + what + " |" + (modules ? " Mod or package |" : ""));
        out.println("| ---: | ---: |" + (changes ? " ---: |" : "") + " ---: | ---: | ---: |" + (changes ? " ---: |" : "") + " --- |" + (modules ? " --- |" : ""));
        int i = 0;
        for (var sum : sums) {
            var old = before.get(sum.key(table));
            out.println("| " + ++i + " | " + HeapLeaks.size(sum.retained) + " |" + (!changes ? "" : " " + (old == null ? "new" : HeapLeaks.sizeChange(sum.retained - old[0])) + " |")
                    + " " + share(sum.retained) + " | " + HeapLeaks.size(sum.own) + " | " + String.format(Locale.ROOT, "%,d", sum.count) + " |"
                    + (!changes ? "" : " " + (old == null ? "new" : HeapLeaks.countChange(sum.count - old[1])) + " |")
                    + " " + HeapLeaks.code(modules ? HeapLeaks.readable(sum.name) : sum.name) + (modules && sum.classes > 1 ? String.format(Locale.ROOT, " (%,d classes)", sum.classes) : "")
                    + " |" + (!modules ? "" : " " + (sum.module.isEmpty() ? "" : HeapLeaks.code(sum.module)) + " |"));
        }
    }

    private long leakedBytes, leakedCount;

    /**
     * What AllTheLeaks tracked as leaked in this heap dump. One that is below another counts for itself and not for that one, so
     * the rows add up to the total: a level does not have its leaked chunks in it
     */
    private void leaked(PrintStream out) throws IOException {
        var leaked = x.tracked();
        if (leaked.isEmpty()) return;
        var bits = new BitSet();
        leaked.forEach(bits::set);
        int[] parent = new int[nodes];
        read(PARENTS, nodes, (i, p) -> parent[i] = p);
        var keeps = new HashMap<Integer, Long>();
        for (int i : leaked) {
            long bytes = retained(i);
            if (bytes < 0) continue; // garbage already
            keeps.merge(i, bytes, Long::sum);
            leakedCount++;
            int above = parent[i];
            while (above != root && !bits.get(above)) above = parent[above];
            if (above == root) leakedBytes += bytes;
            else keeps.merge(above, -bytes, Long::sum);
        }
        if (leakedCount == 0) return;
        var rows = new HashMap<String, long[]>();
        for (var e : keeps.entrySet()) {
            var row = rows.computeIfAbsent(kindName(kind(e.getKey())), z -> new long[2]);
            row[0]++;
            row[1] += e.getValue();
        }
        var old = before.get(LEAKED);
        out.println("## Leaked objects" + HeapLeaks.hover("Nothing is counted twice, one that is held by another only counts for itself. What several of them share is left out.") + "\n");
        out.println("**" + HeapLeaks.plural(leakedCount, "leaked object") + (leakedCount == 1 ? " keeps" : " keep") + " at least " + HeapLeaks.size(leakedBytes) + " in memory, " + share(leakedBytes) + " of all**"
                + (old == null ? "" : ", " + (leakedBytes == old[0] ? "no change" : HeapLeaks.sizeChange(leakedBytes - old[0])) + " since the heap dump before") + ".\n");
        out.println("| Count | Keeps in memory (at least) | Share | Class |\n| ---: | ---: | ---: | --- |");
        rows.entrySet().stream().sorted(Comparator.comparingLong(e -> -e.getValue()[1])).forEach(e -> out.println("| " + String.format(Locale.ROOT, "%,d", e.getValue()[0]) + " | " + HeapLeaks.size(e.getValue()[1])
                + " | " + share(e.getValue()[1]) + " | " + HeapLeaks.code(HeapLeaks.readable(e.getKey())) + " |"));
        out.println();
        HeapLeaks.phase("size of what leaked");
        System.out.printf("LEAKED %d objects keep %d bytes%n", leakedCount, leakedBytes);
    }

    private long grown(Sum sum) {
        var old = before.get(sum.key(CLASSES));
        return sum.retained - (old == null ? 0 : old[0]);
    }

    long retained(int node) throws IOException {
        var in = HeapLeaks.Reader.random(file(RETAINED));
        try { return in.i8(8L * node); } finally { in.close(); }
    }

    private void write(PrintStream out, int object, String name, Path data) throws IOException {
        findBig();
        out.println("# Dominators\n");
        var modpack = x.modpack();
        if (!modpack.isEmpty()) out.println("Modpack: " + HeapLeaks.cell(String.join(" ", modpack).strip()) + "\n");
        var old = before.get(TOTAL);
        out.println("**" + HeapLeaks.size(total) + "**" + (old == null ? "" : " (" + (total == old[0] ? "no change" : HeapLeaks.sizeChange(total - old[0])) + ")") + " in " + HeapLeaks.plural(reached - 1, "object and class", "objects and classes") + ", and " + HeapLeaks.size(garbage)
                + " of garbage that nothing holds. From the heap dump " + HeapLeaks.code(name) + (old == null ? "" : ", compared with " + HeapLeaks.code(beforeName)) + "."
                + HeapLeaks.hover("What an object keeps in memory is what would be free without it. Something that two objects hold counts for neither of them, only for "
                + "what holds both, so each number is the least it can be. The sizes are calculated, a heap dump does not have the exact ones.") + "\n");
        if (object >= 0) {
            out.println("## What holds " + HeapLeaks.code(text(object)) + HeapLeaks.hover("Each line would free all the ones below it.") + "\n");
            out.println("```text");
            var up = new ArrayList<Integer>();
            var parents = HeapLeaks.Reader.random(file(PARENTS));
            for (int i = object; i != root; i = parents.i4(4L * i)) up.add(i);
            parents.close();
            // a long list can have millions
            for (int i = up.size() - 1; i >= 0; i--) {
                if (up.size() > 60 && i == up.size() - 31) { out.println("    ... " + (up.size() - 60) + " more"); i = 29; }
                int above = i + 1 < up.size() ? up.get(i + 1) : root;
                var via = via(above, up.get(i));
                row(out, retained(up.get(i)), change(up.get(i), retained(up.get(i))), 0, (via.isEmpty() ? "" : via + " = ") + text(up.get(i)) + ownerOf(up.get(i)));
            }
            out.println("```\n");
        }
        if (object < 0) leaked(out);
        out.println((object >= 0 ? "## What it keeps in memory" : "## The biggest objects")
                + HeapLeaks.hover("What is further to the right is held by the line above it. Without a field name in front of it, it is held in more than one way. "
                + "A number such as (x1,234) is how many objects of a class share a line, each of them is too small for its own.") + "\n");
        if (!before.isEmpty()) out.println("With the changes since " + HeapLeaks.code(beforeName) + "." + HeapLeaks.hover("The change is of what has the same name: a static field, or a field of an object with a name. New is what was not there before, or below "
                + String.format(Locale.ROOT, "%.1f MB", bigLeast / 1e6) + ". What is in lists, maps and arrays has no name that stays the same.") + "\n");
        var top = lines(object >= 0 ? object : root, object >= 0 ? retained(object) : total);
        if (object < 0) data(out, top, name);
        out.println("<details open>\n<summary>The tree</summary>\n\n```text");
        print(out, top, -1, 0);
        out.println("```\n\n</details>\n");
        HeapLeaks.phase("find the biggest");
        if (object < 0) {
            List<Sum> byClass = new ArrayList<>(), byOwner = new ArrayList<>();
            sums(byClass, byOwner);
            writeData(data, byClass, byOwner);
            var grew = before.isEmpty() ? List.<Sum>of() : byClass.stream().filter(sum -> grown(sum) > 0).sorted(Comparator.comparingLong(this::grown).reversed()).limit(GREW).toList();
            if (!before.isEmpty()) {
                out.println("## What keeps more than before\n");
                if (grew.isEmpty()) out.println("No class keeps more in memory than before.\n");
                else {
                    out.println("<details>\n<summary>" + HeapLeaks.plural(grew.size(), "class", "classes") + "</summary>\n");
                    rows(out, "Class", grew, true, true, CLASSES);
                    out.println("\n</details>\n");
                }
            }
            out.println("## By " + (x.modules.isEmpty() ? "package" : "mod")
                    + HeapLeaks.hover("With all that its objects and static fields hold, also objects of other mods. So the rows overlap, and do not add up to the total.") + "\n");
            table(out, x.modules.isEmpty() ? "Package" : "Mod or package", byOwner, ROWS, MODS);
            out.println("## By class\n");
            table(out, "Class", byClass, ROWS, CLASSES);
        }
        out.println(ABOUT + "\n");
        out.println("<details>\n<summary>" + String.format(Locale.ROOT, "%.1fs for a heap dump of %.1f GB", (System.nanoTime() - HeapLeaks.T0) / 1e9, x.d.size / 1e9) + "</summary>\n");
        out.println("| Step | Time | Peak memory |\n| --- | ---: | ---: |");
        HeapLeaks.PHASES.forEach(out::println);
        out.println("\n</details>");
    }

    static final String ABOUT = "## About the analysis";

    /** Puts a report into the one of find_leaks, all of it collapsed */
    static void include(PrintStream out, Path report) throws IOException {
        out.println("## Dominators\n");
        boolean text = false;
        for (var line : Files.readAllLines(report)) {
            if (line.equals(ABOUT)) break;
            text |= line.startsWith("**"); // the title and the modpack are before it
            if (text) out.println(line.equals("<details open>") ? "<details>" : line.startsWith("## ") ? "#" + line : line);
        }
    }

    // ---- mods ----
    /** The packages of all jars in a folder, also of those inside of other jars. For heap dumps of a game that is not running */
    private static void readMods(Path folder, Map<String, String> modules) throws IOException {
        try (var files = Files.list(folder)) {
            for (var file : files.filter(f -> f.toString().endsWith(".jar")).sorted().toList()) {
                try (var in = Files.newInputStream(file)) {
                    readJar(new BufferedInputStream(in), file.getFileName().toString().replaceAll("\\.jar$", ""), modules);
                } catch (IOException | IllegalArgumentException e) {
                    System.out.println("Can't read " + file + ": " + e);
                }
            }
        }
    }
    private static void readJar(InputStream in, String jar, Map<String, String> modules) throws IOException {
        var packages = new HashSet<String>();
        var zip = new ZipInputStream(in);
        for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
            var name = entry.getName();
            int end = name.lastIndexOf('/');
            if (name.endsWith(".jar")) readJar(zip, name.substring(end + 1, name.length() - 4), modules);
            else if (name.endsWith(".class") && end > 0 && !name.startsWith("META-INF/")) packages.add(name.substring(0, end).replace('/', '.'));
        }
        for (var pack : packages) modules.putIfAbsent(pack, jar);
    }

    static final String USAGE = """
            dominators dump.hprof [report.md] [options]
              what uses the memory of a heap dump: the biggest objects, and how much each mod and class keeps in memory
              --index folder     where the index is or will be, by default next to the dump. It is used again the next time
              --delete-index     delete the index when done
              --mods folder      the mods folder of the instance, to show the mod of each class
              --modules file     the same as lines of package=mod
              --names file       readable names for Forge 1.20.1, made with: names file
              --previous file    compare with an earlier report, this is the .tsv file next to it
              --object @address  only what holds this object, and what it holds
              --threads number   4 by default
              It needs about 25 bytes of memory per object, 4 to 5 GB for a dump of 10 GB: java -Xmx6g -jar heapleaks.jar dominators ...""";

    static void main(String[] a) throws Exception {
        var paths = new ArrayList<Path>();
        Path dir = null, names = null;
        int threads = Math.min(4, Runtime.getRuntime().availableProcessors());
        boolean delete = false;
        String object = null, name = null, previousName = null;
        Path previous = null;
        var modules = new LinkedHashMap<String, String>();
        for (int i = 1; i < a.length; i++) switch (a[i]) {
            case "--index" -> dir = Path.of(a[++i]);
            case "--delete-index" -> delete = true;
            case "--mods" -> readMods(Path.of(a[++i]), modules);
            case "--modules" -> {
                for (var line : Files.readAllLines(Path.of(a[++i]))) { int cut = line.indexOf('='); if (cut > 0) modules.put(line.substring(0, cut), line.substring(cut + 1)); }
            }
            case "--names" -> names = Path.of(a[++i]);
            case "--previous" -> previous = Path.of(a[++i]);
            case "--previous-name" -> previousName = a[++i];
            case "--name" -> name = a[++i];
            case "--object" -> object = a[++i];
            case "--threads" -> threads = Integer.parseInt(a[++i]);
            default -> {
                if (a[i].startsWith("--")) throw new IllegalArgumentException(a[i] + "\n" + USAGE);
                paths.add(Path.of(a[i]));
            }
        }
        if (paths.isEmpty() || paths.size() > 2) { System.err.println(USAGE); System.exit(2); }
        var dump = paths.get(0).toAbsolutePath();
        var base = dump.getFileName().toString().replaceAll("\\.hprof$", "");
        if (dir == null) dir = dump.resolveSibling(base + "-index");
        var report = paths.size() > 1 ? paths.get(1).toAbsolutePath() : dump.resolveSibling(base + "-dominators.md");
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        // only delete what is certainly an index
        boolean there = Files.exists(dir.resolve("meta"));
        if (!there && Files.isDirectory(dir)) try (var files = Files.list(dir)) {
            if (files.anyMatch(f -> !f.getFileName().toString().matches("offsets|kinds|edges|edges\\.tmp|starts"))) throw new IllegalArgumentException(dir + " has other files in it, choose another folder with --index");
        }
        var x = new HeapLeaks(dump, dir);
        Dominators d = null;
        try {
            if (names != null) x.readNames(names);
            x.modules.putAll(modules);
            if (there) { x.load(); HeapLeaks.phase("load index"); }
            else x.index(threads);
            int number = -1;
            if (object != null) {
                number = x.ix(Long.parseLong(object.replaceFirst("^@", ""), 16));
                if (number < 0) throw new IllegalArgumentException("there is no object " + object);
            }
            d = of(x, threads);
            if (number >= 0 && d.retained(number) < 0) throw new IllegalArgumentException(object + " is garbage, nothing holds it");
            if (previous != null) d.readBefore(previous, previousName == null ? previous.getFileName().toString().replaceAll("\\.tsv$", "") : previousName);
            try (var out = new PrintStream(new BufferedOutputStream(Files.newOutputStream(report)), false, StandardCharsets.UTF_8)) {
                d.write(out, number, name == null ? base : name, report.resolveSibling(report.getFileName().toString().replaceAll("\\.md$", "") + ".tsv"));
            }
            System.out.printf("DONE in %.1fs, wrote %s%n", (System.nanoTime() - HeapLeaks.T0) / 1e9, report);
        } finally {
            if (d != null && d.objects != null) d.objects.close();
            x.close();
            if (delete) HeapLeaks.delete(dir);
        }
    }
}

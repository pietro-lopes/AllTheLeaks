package dev.uncandango.heapleaks;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryType;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds what holds leaked objects in an HPROF heap dump, without loading the reference graph in memory.
 *
 * index: pass 1 finds every object, pass 2 writes the strong and soft references to disk ordered by the object they point to.
 * query: walks backwards from the leaked objects to every gc root that reaches them, with the shortest path of each.
 * A root that holds the leaked objects in more than one way is only listed with one of them.
 *
 * Only uses the JDK, because /atl find_leaks of AllTheLeaks runs it in its own process. It also works by itself:
 * java -jar heapleaks.jar report dump.hprof indexDir report.md [--threads N] [--delete] [--names mapping.txt]
 *     [--histogram class_histogram.txt] [--previous class_histogram.txt] [--modules modules.txt] [--info name=value]...
 * java -jar heapleaks.jar index dump.hprof indexDir
 * java -jar heapleaks.jar query dump.hprof indexDir [--class full.Name] [--ignore reference]... [--fix-list]
 *     [--retained] [--max-nodes N] [--max-roots N] [--names mapping.txt]
 * java -jar heapleaks.jar names mapping.txt
 *
 * report writes Markdown. What it prints meanwhile is the same as index and query, with every holder and more technical details.
 * --histogram adds the biggest classes of a jcmd GC.class_histogram to it, --info a value to the table at the top.
 * AllTheLeaks, Minecraft and Forge or NeoForge are also in the YAML front matter.
 * --previous compares that histogram with an older one, the name of its folder is in the report.
 * --modules says which module each class is from, a heap dump does not have them. Its lines are package=module@version.
 * --mixins says which mixin added a field, its lines are full.Name.field=full.name.of.Mixin.
 *
 * --names makes the fields of Minecraft readable, for versions that run with SRG names such as f_19853_. Each line of the
 * file is Class@name=Class@f_19853_, the same format that the mapping plugins of Eclipse MAT read. Lines without a SRG name
 * are skipped. --ignore takes the readable names then. names downloads what is needed and writes that file for 1.20.1.
 *
 * --ignore leaves a reference out of the search, to see what else holds the leaked objects. It can be repeated:
 *   Class.field     static or instance field, in every object of the class. The package is optional
 *   @address.field  field of one object, or @address[3] for the slot of one array
 * --fix-list repeats that by itself: it blames one reference of the shortest path, ignores it and searches again until
 * nothing holds the leaked objects. It does so for the leaked servers first, then players, levels and chunks. A path that goes
 * through another leaked object, or through something that holds one directly, is left out: what holds that object is found
 * when it is its turn. When paths keep going through the same reference it goes back and blames that one instead of what it
 * blamed for each of them. A removed entity is never blamed, but what holds it. Which reference of a path to blame is a guess,
 * --ignore overrides it.
 *
 * --retained also adds up what would be free without the leaked objects, each object once with its own size. report always does.
 * What holds them, up to the suspect, is not a part of it.
 *
 * Without --class the leaked objects are the live weak references in the sets of AllTheLeaks' Trackable.
 */
public class HeapLeaks {
    static final String TRACKER_SET = "dev.uncandango.alltheleaks.mixin.Trackable$2";
    /** The order to look for suspects in, any other class comes last */
    static final List<String> SUSPECT_ORDER = List.of("net.minecraft.server.MinecraftServer", "net.minecraft.world.entity.player.Player",
            "net.minecraft.world.level.Level", "net.minecraft.world.level.chunk.ChunkAccess",
            "net.minecraft.network.Connection", "net.minecraft.server.ReloadableServerResources", "net.minecraft.world.item.crafting.RecipeManager", "net.minecraft.world.level.storage.loot.LootDataManager", "net.minecraft.server.ReloadableServerRegistries$Holder",
            "net.minecraft.commands.Commands", "net.minecraft.server.packs.resources.MultiPackResourceManager",
            "mezz.jei.library.runtime.JeiRuntime", "mezz.jei.library.recipes.RecipeManager", "mezz.jei.library.ingredients.IngredientManager");
    /** Those that are the running game when they did not leak. A player can be an old one that was never tracked */
    static final Set<Integer> WORLDS = Set.of(0, 2);
    static final int SAMPLE = 6, MAGIC = 0x41544C35;

    // ---- files ----
    // They are not memory mapped: the pages of a mapped dump pile up in the working set, and Windows takes the memory of the
    // game away to make room for them

    /** reads big endian values through a few pages of the file. For one thread */
    static final class Reader {
        static final VarHandle I4 = MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.BIG_ENDIAN),
                I8 = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.BIG_ENDIAN);
        final FileChannel ch;
        final long size;
        final int shift, mask;
        final byte[][] pages;
        final long[] numbers;
        byte[] page;
        long number = -1;

        private Reader(Path p, int shift, int count) throws IOException {
            ch = FileChannel.open(p);
            size = ch.size();
            this.shift = shift;
            mask = (1 << shift) - 1;
            pages = new byte[count][];
            numbers = new long[count];
            Arrays.fill(numbers, -1);
        }
        /** for reading all over the file, keeps up to 32 MB */
        static Reader random(Path p) throws IOException { return new Reader(p, 14, 1 << 11); }
        /** for reading forwards */
        static Reader forward(Path p) throws IOException { return new Reader(p, 20, 1); }

        byte[] page(long p) {
            long want = p >> shift;
            if (want == number) return page;
            int i = (int) want & pages.length - 1;
            if (numbers[i] != want) {
                if (p < 0 || p >= size) throw new IndexOutOfBoundsException(p + " of " + size);
                if (pages[i] == null) pages[i] = new byte[mask + 1];
                numbers[i] = -1;
                long at = want << shift;
                try {
                    read(at, ByteBuffer.wrap(pages[i], 0, (int) Math.min(mask + 1, size - at)));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                numbers[i] = want;
            }
            number = want;
            return page = pages[i];
        }
        void read(long at, ByteBuffer b) throws IOException {
            while (b.hasRemaining()) {
                int c = ch.read(b, at);
                if (c < 0) throw new IOException("the file ends at " + at);
                at += c;
            }
        }

        int u1(long p) { return page(p)[(int) p & mask] & 255; }
        int u2(long p) { return u1(p) << 8 | u1(p + 1); }
        int i4(long p) {
            int o = (int) p & mask;
            return o <= mask - 3 ? (int) I4.get(page(p), o) : u2(p) << 16 | u2(p + 2);
        }
        long i8(long p) {
            int o = (int) p & mask;
            return o <= mask - 7 ? (long) I8.get(page(p), o) : (long) i4(p) << 32 | i4(p + 4) & 0xffffffffL;
        }
        void close() throws IOException { ch.close(); }
    }

    /** collects values that follow each other in the file, any other position starts a new write. For one thread */
    static final class Writer {
        final FileChannel ch;
        final ByteBuffer b = ByteBuffer.allocateDirect(1 << 18);
        long start;

        Writer(Path p) throws IOException { ch = FileChannel.open(p, StandardOpenOption.CREATE, StandardOpenOption.WRITE); }

        void at(long p) throws IOException {
            if (p != start + b.position() || b.remaining() < 8) { flush(); start = p; }
        }
        void put4(long p, int v) throws IOException { at(p); b.putInt(v); }
        void put8(long p, long v) throws IOException { at(p); b.putLong(v); }
        void flush() throws IOException {
            b.flip();
            for (long p = start; b.hasRemaining();) p += ch.write(b, p);
            start += b.limit();
            b.clear();
        }
        void close() throws IOException { flush(); ch.close(); }
    }

    static Reader[] readers(Path p, int threads) throws IOException {
        var all = new Reader[threads];
        for (int i = 0; i < threads; i++) all[i] = Reader.forward(p);
        return all;
    }
    static Writer[] writers(Path p, int threads) throws IOException {
        Files.deleteIfExists(p);
        var all = new Writer[threads];
        for (int i = 0; i < threads; i++) all[i] = new Writer(p);
        return all;
    }

    /** long to long hash map, 0 is not a valid key */
    static final class Longs {
        long[] k = new long[1 << 12], v = new long[1 << 12];
        int n;

        static int h(long x, int len) { x *= 0x9E3779B97F4A7C15L; return (int) (x ^ x >>> 32) & len - 1; }
        void put(long x, long y) {
            if (x == 0) return;
            if (n * 2 > k.length) {
                long[] ok = k, ov = v;
                k = new long[ok.length * 2]; v = new long[k.length]; n = 0;
                for (int i = 0; i < ok.length; i++) if (ok[i] != 0) put(ok[i], ov[i]);
            }
            int i = h(x, k.length);
            while (k[i] != 0 && k[i] != x) i = i + 1 & k.length - 1;
            if (k[i] == 0) { k[i] = x; n++; }
            v[i] = y;
        }
        long get(long x) {
            if (x == 0) return -1;
            for (int i = h(x, k.length); k[i] != 0; i = i + 1 & k.length - 1) if (k[i] == x) return v[i];
            return -1;
        }
    }

    static final class LongList {
        long[] a = new long[1024];
        int n;
        void add(long x) { if (n == a.length) a = Arrays.copyOf(a, n * 2); a[n++] = x; }
        long[] trim() { return Arrays.copyOf(a, n); }
    }

    static final class Cls {
        long id, sup;
        long[] fields; // name ids
        byte[] types;
        int[] refs; // offsets of the strong object fields in an instance record, super classes included
        boolean tracker;
        int num; // position in classList
    }

    static int size(int type) {
        return switch (type) {
            case 2, 7, 11 -> 8;
            case 4, 8 -> 1;
            case 5, 9 -> 2;
            case 6, 10 -> 4;
            default -> throw new IllegalStateException("type " + type);
        };
    }

    final Path dir;
    final Path dump;
    final Reader d; // for the main thread, the others have their own
    long referenceName, trackerName; // string ids
    int n;
    // one bit for each possible object address, in pages of 32 MB of heap. The object number is the rank of its bit
    final HashMap<Long, long[]> pageMap = new HashMap<>();
    long lastPage = -1;
    long[] lastBits;
    long[] pageKey;
    long[][] pageBits;
    int[][] pageRank;
    long firstKey;
    int[] pageOf;
    boolean ascending = true;
    long[] segStart, segEnd, sample; // sample: position of every 64th object in dump order
    final Longs strings = new Longs(), classNames = new Longs();
    final HashMap<Long, Cls> classes = new HashMap<>();
    final ArrayList<Cls> classList = new ArrayList<>();
    LongList classPos = new LongList();
    // roots: object id, then class id and field name for statics, or 0 and the root type
    LongList rootObj = new LongList(), rootA = new LongList(), rootB = new LongList();
    int[] trackers = new int[0];
    Reader offs, edges, starts, kinds; // kinds: class number of every object, -1 for primitive arrays
    long[] bucketBase;
    int bucketShift;

    final Map<String, String> readableNames = new HashMap<>(); // of fields with a SRG name, which are unique

    void readNames(Path file) throws IOException {
        try (var lines = Files.lines(file)) {
            lines.forEach(line -> {
                int eq = line.indexOf('='), srg = line.lastIndexOf("@f_"), name = line.lastIndexOf('@', eq);
                if (eq > 0 && srg > eq && name >= 0) readableNames.put(line.substring(srg + 1).trim(), line.substring(name + 1, eq));
            });
        }
        if (readableNames.isEmpty()) throw new IllegalArgumentException("no SRG names in " + file);
    }

    HeapLeaks(Path dump, Path dir) throws IOException {
        this.dir = dir;
        this.dump = dump;
        d = Reader.random(dump);
    }

    String string(long id) {
        var s = rawString(id);
        return s.startsWith("f_") ? readableNames.getOrDefault(s, s) : s;
    }

    String rawString(long id) {
        long p = strings.get(id);
        if (p < 0) return "?";
        byte[] b = new byte[d.i4(p + 5) - 8];
        for (int i = 0; i < b.length; i++) b[i] = (byte) d.u1(p + 17 + i);
        return new String(b, StandardCharsets.UTF_8);
    }
    String className(long id) { return string(classNames.get(id)).replace('/', '.'); }

    // ---- pass 1 ----
    static boolean is(Reader d, long p, String s) {
        if (d.i4(p + 5) - 8 != s.length()) return false;
        for (int i = 0; i < s.length(); i++) if (d.u1(p + 17 + i) != s.charAt(i)) return false;
        return true;
    }

    void scan(Reader d) {
        long p = 0;
        while (d.u1(p) != 0) p++;
        if (d.i4(p + 1) != 8) throw new IllegalStateException("only dumps with 8 byte ids are supported");
        p += 13;
        LongList ss = new LongList(), se = new LongList(), sm = new LongList();
        long prev = 0;
        while (p < d.size) {
            int tag = d.u1(p);
            long len = d.i4(p + 5) & 0xffffffffL, q = p + 9, e = q + len;
            if (tag == 1) {
                strings.put(d.i8(q), p);
                if (is(d, p, "java/lang/ref/Reference")) referenceName = d.i8(q);
                else if (is(d, p, TRACKER_SET.replace('.', '/'))) trackerName = d.i8(q);
            }
            else if (tag == 2) classNames.put(d.i8(q + 4), d.i8(q + 16));
            else if (tag == 0x0C || tag == 0x1C) {
                ss.add(q); se.add(e);
                while (q < e) {
                    int t = d.u1(q);
                    if (t >= 0x21 && t <= 0x23) {
                        long id = d.i8(q + 1);
                        if ((n & (1 << SAMPLE) - 1) == 0) sm.add(q);
                        if (Long.compareUnsigned(id, prev) < 0) ascending = false;
                        prev = id;
                        mark(id);
                        n++;
                    } else if (t == 0x20) classPos.add(q);
                    else root(d, t, q);
                    q += recordSize(d, t, q);
                }
                if (q != e) throw new IllegalStateException("broken segment at " + p);
            }
            p = e;
        }
        segStart = ss.trim(); segEnd = se.trim(); sample = sm.trim();
    }

    void root(Reader d, int t, long q) {
        rootObj.add(d.i8(q + 1)); rootA.add(0); rootB.add(t);
    }

    long recordSize(Reader d, int t, long q) {
        switch (t) {
            case 0x21: return 25 + (d.i4(q + 21) & 0xffffffffL);
            case 0x22: return 25 + 8L * d.i4(q + 13);
            case 0x23: return 18 + (long) d.i4(q + 13) * size(d.u1(q + 17));
            case 0xFF, 5, 7: return 9;
            case 1, 2, 3, 8: return 17;
            case 4, 6: return 13;
            case 0x20: {
                long r = q + 65;
                int c = d.u2(r);
                r += 2;
                for (int i = 0; i < c; i++) r += 3 + size(d.u1(r + 2));
                c = d.u2(r);
                r += 2;
                for (int i = 0; i < c; i++) r += 9 + size(d.u1(r + 8));
                return r + 2 + 9L * d.u2(r) - q;
            }
            default: throw new IllegalStateException("unknown record " + t + " at " + q);
        }
    }

    void mark(long id) {
        if ((id & 7) != 0 || id == 0) throw new IllegalStateException("unaligned object " + id);
        long pg = id >>> 25;
        if (pg != lastPage) { lastPage = pg; lastBits = pageMap.computeIfAbsent(pg, z -> new long[1 << 16]); }
        int w = (int) (id >>> 9) & 0xffff;
        long bit = 1L << (id >>> 3);
        if ((lastBits[w] & bit) != 0) throw new IllegalStateException("duplicate object " + id);
        lastBits[w] |= bit;
    }

    void rank() {
        pageKey = pageMap.keySet().stream().mapToLong(z -> z).sorted().toArray();
        pageBits = new long[pageKey.length][];
        pageRank = new int[pageKey.length][1 << 13];
        int r = 0;
        for (int i = 0; i < pageKey.length; i++) {
            long[] b = pageBits[i] = pageMap.get(pageKey[i]);
            for (int w = 0; w < b.length; w++) {
                if ((w & 7) == 0) pageRank[i][w >> 3] = r;
                r += Long.bitCount(b[w]);
            }
        }
        if (r != n) throw new IllegalStateException("found " + n + " objects but " + r + " addresses");
        pageMap.clear();
        lastBits = null;
        firstKey = pageKey[0];
        long span = pageKey[pageKey.length - 1] - firstKey + 1;
        if (span > 1 << 24) throw new IllegalStateException("heap addresses too far apart");
        pageOf = new int[(int) span];
        Arrays.fill(pageOf, -1);
        for (int i = 0; i < pageKey.length; i++) pageOf[(int) (pageKey[i] - firstKey)] = i;
    }

    /** number of the object at an address, -1 when there is none (null or a class) */
    int ix(long id) {
        long k = (id >>> 25) - firstKey;
        if (id == 0 || k < 0 || k >= pageOf.length || (id & 7) != 0) return -1;
        int pg = pageOf[(int) k];
        if (pg < 0) return -1;
        long[] b = pageBits[pg];
        int w = (int) (id >>> 9) & 0xffff;
        long bit = 1L << (id >>> 3);
        if ((b[w] & bit) == 0) return -1;
        int r = pageRank[pg][w >> 3] + Long.bitCount(b[w] & bit - 1);
        for (int i = w & ~7; i < w; i++) r += Long.bitCount(b[i]);
        return r;
    }

    void readClasses(boolean statics) {
        for (int c = 0; c < classPos.n; c++) {
            long q = classPos.a[c];
            var k = new Cls();
            k.id = d.i8(q + 1);
            k.sup = d.i8(q + 13);
            long r = q + 65;
            int z = d.u2(r);
            r += 2;
            for (int i = 0; i < z; i++) r += 3 + size(d.u1(r + 2));
            z = d.u2(r);
            r += 2;
            for (int i = 0; i < z; i++) {
                int t = d.u1(r + 8);
                if (statics && t == 2 && d.i8(r + 9) != 0) { rootObj.add(d.i8(r + 9)); rootA.add(k.id); rootB.add(d.i8(r)); }
                r += 9 + size(t);
            }
            z = d.u2(r);
            r += 2;
            k.fields = new long[z];
            k.types = new byte[z];
            for (int i = 0; i < z; i++, r += 9) { k.fields[i] = d.i8(r); k.types[i] = (byte) d.u1(r + 8); }
            k.num = c;
            classList.add(k);
            classes.put(k.id, k);
        }
        for (var k : classes.values()) {
            int[] f = new int[16];
            int c = 0, p = 25;
            boolean keeps = false;
            for (var s = k; s != null; s = classes.get(s.sup)) {
                String name = string(classNames.get(s.id));
                keeps |= name.equals("java/lang/ref/SoftReference") || name.equals("java/lang/ref/FinalReference");
            }
            for (var s = k; s != null; s = classes.get(s.sup)) {
                // queue, next and discovered of references are not strong. The referent is only kept by soft references, until
                // memory runs out, and by those of objects that wait for their finalizer
                boolean ref = classNames.get(s.id) == referenceName;
                for (int j = 0; j < s.types.length; j++) {
                    byte t = s.types[j];
                    if (t == 2 && (!ref || keeps && string(s.fields[j]).equals("referent"))) { if (c == f.length) f = Arrays.copyOf(f, c * 2); f[c++] = p; }
                    p += size(t);
                }
            }
            k.refs = Arrays.copyOf(f, c);
            k.tracker = classNames.get(k.id) == trackerName;
        }
    }

    // ---- walking object records from a sample ----
    final class Walker {
        final Reader d;
        long p;
        int seg;

        Walker(Reader d, long start) {
            this.d = d;
            p = start;
            int i = Arrays.binarySearch(segStart, start);
            seg = i >= 0 ? i : -i - 2;
        }
        /** moves to the object record at p or after it */
        long object() {
            while (true) {
                if (p >= segEnd[seg]) { p = segStart[++seg]; continue; }
                int t = d.u1(p);
                if (t >= 0x21 && t <= 0x23) return p;
                p += recordSize(d, t, p);
            }
        }
        void skip() { p += recordSize(d, d.u1(p), p); }
    }

    long offset(int i) {
        if (!ascending) return offs.i8(8L * i);
        var w = new Walker(d, sample[i >>> SAMPLE]);
        for (int j = i & (1 << SAMPLE) - 1; j > 0; j--) { w.object(); w.skip(); }
        return w.object();
    }

    interface Block { void run(int thread, int block) throws Exception; }

    static void parallel(int threads, int blocks, Block b) throws Exception {
        var next = new AtomicInteger();
        var error = new AtomicReference<Throwable>();
        var ts = new Thread[threads];
        for (int t = 0; t < threads; t++) {
            int me = t;
            ts[t] = new Thread(() -> {
                try {
                    for (int i; error.get() == null && (i = next.getAndIncrement()) < blocks;) b.run(me, i);
                } catch (Throwable e) { error.compareAndSet(null, e); }
            });
            ts[t].start();
        }
        for (var t : ts) t.join();
        if (error.get() != null) throw new IllegalStateException(error.get());
    }

    // ---- pass 2 ----
    /** collects references by the bucket of their target, in blocks of one shared file */
    final class Out {
        final FileChannel ch;
        final ByteBuffer[][] bufs;
        final List<LongList> blocks, lens;
        final AtomicLong end;

        Out(FileChannel ch, int threads, int buckets, List<LongList> blocks, List<LongList> lens, AtomicLong end) {
            this.ch = ch;
            this.blocks = blocks;
            this.lens = lens;
            this.end = end;
            bufs = new ByteBuffer[threads][buckets];
        }

        void flush(int t, int b) throws IOException {
            var o = bufs[t][b];
            if (o == null || o.position() == 0) return;
            o.flip();
            int len = o.limit();
            long at = end.getAndAdd(len);
            synchronized (blocks.get(b)) { blocks.get(b).add(at); lens.get(b).add(len); }
            while (o.hasRemaining()) at += ch.write(o, at);
            o.clear();
        }

        long edge(int t, int s, int target) throws IOException {
            int b = bucketOf(target);
            var o = bufs[t][b];
            if (o == null) o = bufs[t][b] = ByteBuffer.allocateDirect(BUF);
            o.putInt(target).putInt(s);
            if (!o.hasRemaining()) flush(t, b);
            return mix(s, target);
        }
    }

    static final int BUF = 1 << 16, PART = Integer.getInteger("part", 1 << 23);
    int bucketOf(int target) { return target >>> bucketShift; }
    static long mix(int s, int t) { long x = ((long) s << 32 | t) * 0x9E3779B97F4A7C15L; return x ^ x >>> 29; }

    void index(int threads) throws Exception {
        Files.createDirectories(dir);
        var ds = readers(dump, threads);
        scan(ds[0]);
        phase("1 scan: find every object");
        rank();
        readClasses(true);
        if (!ascending) {
            var os = writers(dir.resolve("offsets"), threads);
            parallel(threads, sample.length, (t, b) -> {
                var w = new Walker(ds[t], sample[b]);
                for (int i = Math.min(1 << SAMPLE, n - (b << SAMPLE)); i > 0; i--) { long o = w.object(); os[t].put8(8L * ix(ds[t].i8(o + 1)), o); w.skip(); }
            });
            for (var o : os) o.close();
            offs = Reader.random(dir.resolve("offsets"));
        }
        phase("  address index and classes");

        bucketShift = Math.max(0, 32 - Integer.numberOfLeadingZeros(Math.max(1, n - 1)) - 8);
        int buckets = bucketOf(n - 1) + 1;
        var ks = writers(dir.resolve("kinds"), threads);
        var tmp = dir.resolve("edges.tmp");
        var blocks = new ArrayList<LongList>();
        var lens = new ArrayList<LongList>();
        for (int i = 0; i < buckets; i++) { blocks.add(new LongList()); lens.add(new LongList()); }
        var end = new AtomicLong();
        var sumOut = new AtomicLong();
        var found = new TreeSet<Integer>();
        int per = 1 << 12, jobs = (sample.length + per - 1) / per;
        try (var ch = FileChannel.open(tmp, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            var out = new Out(ch, threads, buckets, blocks, lens, end);
            parallel(threads, jobs, (t, job) -> {
                int from = job * per;
                long left = Math.min((long) per << SAMPLE, n - ((long) from << SAMPLE)), sum = 0;
                var d = ds[t];
                var w = new Walker(d, sample[from]);
                for (; left > 0; left--, w.skip()) {
                    long o = w.object();
                    int tag = d.u1(o);
                    int me = ix(d.i8(o + 1));
                    var k = tag == 0x23 ? null : classes.get(d.i8(o + (tag == 0x22 ? 17 : 13)));
                    ks[t].put4(4L * me, k == null ? -1 : k.num);
                    if (tag == 0x23) continue;
                    if (tag == 0x22) {
                        int c = d.i4(o + 13);
                        for (int j = 0; j < c; j++) { int x = ix(d.i8(o + 25 + 8L * j)); if (x >= 0) sum += out.edge(t, me, x); }
                    } else {
                        if (k.tracker) synchronized (found) { found.add(me); }
                        for (int f : k.refs) { int x = ix(d.i8(o + f)); if (x >= 0) sum += out.edge(t, me, x); }
                    }
                }
                sumOut.addAndGet(sum);
            });
            for (int t = 0; t < threads; t++) for (int b = 0; b < buckets; b++) out.flush(t, b);
        }
        for (var k : ks) k.close();
        for (var x : ds) x.close();
        kinds = Reader.random(dir.resolve("kinds"));
        trackers = found.stream().mapToInt(z -> z).toArray();
        phase("2 write references");

        long total = end.get() / 8;
        bucketBase = new long[buckets + 1];
        for (int b = 0; b < buckets; b++) { long s = 0; for (int i = 0; i < lens.get(b).n; i++) s += lens.get(b).a[i]; bucketBase[b + 1] = bucketBase[b] + s / 8; }
        var es = writers(dir.resolve("edges"), threads);
        var ss = writers(dir.resolve("starts"), threads);
        var in = readers(tmp, threads);
        var sumIn = new AtomicLong();
        parallel(threads, buckets, (t, b) -> {
            int lo = b << bucketShift, cnt = Math.min(1 << bucketShift, n - lo);
            long all = bucketBase[b + 1] - bucketBase[b], sum = 0;
            if (all > Integer.MAX_VALUE) throw new IllegalStateException("bucket too large");
            int[] first = new int[cnt + 1];
            LongList at = blocks.get(b), ln = lens.get(b);
            var block = ByteBuffer.allocate(BUF);
            for (int i = 0; i < at.n; i++) {
                in[t].read(at.a[i], block.clear().limit((int) ln.a[i]));
                for (block.flip(); block.hasRemaining(); block.getInt()) first[block.getInt() - lo + 1]++;
            }
            for (int i = 0; i < cnt; i++) { first[i + 1] += first[i]; ss[t].put4(4L * (lo + i), first[i]); }
            // a bucket with very popular objects is sorted in parts, reading all of it for each one
            int[] part = new int[(int) Math.min(all, PART)];
            for (long from = 0; from < all; from += PART) {
                int len = (int) Math.min(all - from, PART);
                int[] pos = first.clone();
                for (int i = 0; i < at.n; i++) {
                    in[t].read(at.a[i], block.clear().limit((int) ln.a[i]));
                    for (block.flip(); block.hasRemaining();) {
                        int x = block.getInt(), s = block.getInt();
                        long to = pos[x - lo]++ - from;
                        if (to < 0 || to >= len) continue;
                        part[(int) to] = s;
                        sum += mix(s, x);
                    }
                }
                for (int i = 0; i < len; i++) es[t].put4(4 * (bucketBase[b] + from + i), part[i]);
            }
            sumIn.addAndGet(sum);
        });
        for (int t = 0; t < threads; t++) { in[t].close(); es[t].close(); ss[t].close(); }
        edges = Reader.random(dir.resolve("edges"));
        starts = Reader.random(dir.resolve("starts"));
        Files.delete(tmp);
        if (sumIn.get() != sumOut.get()) throw new IllegalStateException("references changed while sorting");
        save();
        phase("3 sort references by target");
        references = total;
        System.out.printf("INDEX objects %d, references %d, roots %d, classes %d, ascending %s, files %.2f GB, temporary %.2f GB%n", n, total,
                rootObj.n, classes.size(), ascending, (4 * total + 8L * n + (ascending ? 0 : 8L * n) + Files.size(dir.resolve("meta"))) / 1e9, end.get() / 1e9);
    }

    static void longs(DataOutputStream o, long[] a, int n) throws IOException {
        o.writeInt(n);
        var b = ByteBuffer.allocate(8 * 8192);
        for (int i = 0; i < n; i++) { b.putLong(a[i]); if (!b.hasRemaining() || i == n - 1) { o.write(b.array(), 0, b.position()); b.clear(); } }
    }
    static long[] longs(DataInputStream in) throws IOException {
        long[] a = new long[in.readInt()];
        byte[] b = new byte[8 * 8192];
        for (int i = 0; i < a.length;) {
            int c = Math.min(8192, a.length - i);
            in.readFully(b, 0, c * 8);
            ByteBuffer.wrap(b, 0, c * 8).asLongBuffer().get(a, i, c);
            i += c;
        }
        return a;
    }

    void close() throws IOException {
        for (var m : new Reader[] { d, offs, edges, starts, kinds }) if (m != null) m.close();
    }

    public static void delete(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (var files = Files.list(dir)) { for (var f : files.toList()) Files.delete(f); }
        Files.delete(dir);
    }

    void save() throws IOException {
        try (var o = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(dir.resolve("meta")), 1 << 20))) {
            o.writeInt(MAGIC); o.writeLong(d.size); o.writeLong(referenceName); o.writeLong(trackerName); o.writeInt(n); o.writeBoolean(ascending); o.writeInt(bucketShift);
            for (var a : List.of(segStart, segEnd, sample, bucketBase, strings.k, strings.v, classNames.k, classNames.v, pageKey)) longs(o, a, a.length);
            for (var l : List.of(classPos, rootObj, rootA, rootB)) longs(o, l.a, l.n);
            longs(o, Arrays.stream(trackers).asLongStream().toArray(), trackers.length);
            for (var b : pageBits) longs(o, b, b.length);
        }
    }

    static LongList list(long[] a) { var l = new LongList(); l.a = a; l.n = a.length; return l; }

    void load() throws IOException {
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(dir.resolve("meta")), 1 << 20))) {
            if (in.readInt() != MAGIC || in.readLong() != d.size) throw new IllegalStateException("the index belongs to another dump");
            referenceName = in.readLong(); trackerName = in.readLong();
            n = in.readInt(); ascending = in.readBoolean(); bucketShift = in.readInt();
            segStart = longs(in); segEnd = longs(in); sample = longs(in); bucketBase = longs(in);
            strings.k = longs(in); strings.v = longs(in); classNames.k = longs(in); classNames.v = longs(in);
            long[] keys = longs(in);
            classPos = list(longs(in)); rootObj = list(longs(in)); rootA = list(longs(in)); rootB = list(longs(in));
            trackers = Arrays.stream(longs(in)).mapToInt(z -> (int) z).toArray();
            for (long k : keys) pageMap.put(k, longs(in));
        }
        rank();
        readClasses(false);
        references = Files.size(dir.resolve("edges")) / 4;
        edges = Reader.random(dir.resolve("edges"));
        starts = Reader.random(dir.resolve("starts"));
        kinds = Reader.random(dir.resolve("kinds"));
        if (!ascending) offs = Reader.random(dir.resolve("offsets"));
    }

    // ---- query ----
    long first(int i) { return bucketBase[bucketOf(i)] + starts.i4(4L * i); }
    long last(int i) { return i + 1 < n && bucketOf(i + 1) == bucketOf(i) ? first(i + 1) : bucketBase[bucketOf(i) + 1]; }

    String name(int i) {
        int k = kinds.i4(4L * i);
        return k < 0 ? "primitive[]" : className(classList.get(k).id);
    }
    static String simple(String s) { return s.substring(s.lastIndexOf('.') + 1);  }

    /** a field or array slot of holder, declared is null for a slot. A static has no holder */
    record Ref(int holder, Cls declared, long nameId, int slot) { }

    String text(Ref r) { return r.declared == null ? "[" + r.slot + "]" : "." + string(r.nameId); }
    String full(Ref r) { return r.holder < 0 ? className(r.declared.id) + text(r) : name(r.holder) + text(r); }
    String exact(Ref r) { return id(r.holder) + text(r); }
    /** The address of an object, unique in its heap dump. Other tools that read it show the same one */
    String id(int i) { return "@" + Long.toHexString(d.i8(offset(i) + 1)); }

    // ---- ignored references ----
    final HashMap<Integer, Set<Long>> ignoredFields = new HashMap<>(); // class number to declaring class number and name
    final HashMap<Integer, Set<String>> ignoredExact = new HashMap<>(); // object to its fields and slots
    final Set<String> ignoredRoots = new HashSet<>(); // names given by rootName, with the object when it is not a static
    final HashMap<String, Long> fieldNumbers = new HashMap<>();

    long fieldKey(Cls declared, long nameId) { return (long) declared.num << 32 | fieldNumbers.computeIfAbsent(rawString(nameId), z -> (long) fieldNumbers.size()); }

    boolean isIgnored(Ref r, Set<Long> fields, Set<String> exact) {
        return exact != null && exact.contains(text(r)) || fields != null && r.declared != null && fields.contains(fieldKey(r.declared, r.nameId));
    }

    /** the first reference from holder to target that is not ignored, or null. Checked in the dump itself */
    Ref ref(int holder, int target) {
        var fields = ignoredFields.get(kinds.i4(4L * holder));
        var exact = ignoredExact.get(holder);
        long o = offset(holder), id = d.i8(offset(target) + 1);
        boolean any = false;
        if (d.u1(o) == 0x22) {
            for (int j = 0, c = d.i4(o + 13); j < c; j++) if (d.i8(o + 25 + 8L * j) == id) {
                any = true;
                var r = new Ref(holder, null, 0, j);
                if (!isIgnored(r, fields, exact)) return r;
            }
        } else {
            long p = o + 25;
            for (var s = classes.get(d.i8(o + 13)); s != null; s = classes.get(s.sup))
                for (int j = 0; j < s.types.length; j++) {
                    if (s.types[j] == 2 && d.i8(p) == id) {
                        any = true;
                        var r = new Ref(holder, s, s.fields[j], -1);
                        if (!isIgnored(r, fields, exact)) return r;
                    }
                    p += size(s.types[j]);
                }
        }
        if (!any) throw new IllegalStateException("wrong index: " + name(holder) + " does not point to " + name(target));
        return null;
    }

    boolean blocked(int holder, int target) {
        if (ignoredFields.isEmpty() && ignoredExact.isEmpty()) return false;
        return (ignoredExact.containsKey(holder) || ignoredFields.containsKey(kinds.i4(4L * holder))) && ref(holder, target) == null;
    }

    boolean extendsFrom(Cls c, Cls base) {
        for (; c != null; c = classes.get(c.sup)) if (c == base) return true;
        return false;
    }

    void ignore(String s) {
        int cutAt = Math.max(s.lastIndexOf('.'), s.startsWith("@") ? s.indexOf('[') : -1);
        if (cutAt < 1) throw new IllegalArgumentException("not a reference: " + s);
        String owner = s.substring(0, cutAt), field = s.substring(s.charAt(cutAt) == '.' ? cutAt + 1 : cutAt);
        if (s.startsWith("@")) {
            int i = ix(Long.parseLong(owner.substring(1), 16));
            if (i < 0) throw new IllegalArgumentException("no object at " + owner);
            ignoredExact.computeIfAbsent(i, z -> new HashSet<>()).add(s.substring(cutAt));
            return;
        }
        boolean any = false;
        for (var c : classList) {
            var cn = className(c.id);
            if (!cn.equals(owner) && !simple(cn).equals(owner)) continue;
            for (int r = 0; r < rootObj.n; r++) if (rootA.a[r] == c.id && string(rootB.a[r]).equals(field)) { ignoredRoots.add(rootName(r)); any = true; }
            for (var dc = c; dc != null; dc = classes.get(dc.sup))
                for (int j = 0; j < dc.fields.length; j++) if (dc.types[j] == 2 && string(dc.fields[j]).equals(field)) { ignoreField(c, dc, dc.fields[j]); any = true; }
        }
        if (!any) throw new IllegalArgumentException("no class has a set reference " + s);
    }

    void ignoreField(Cls c, Cls declared, long nameId) {
        for (var k : classList) if (extendsFrom(k, c)) ignoredFields.computeIfAbsent(k.num, z -> new HashSet<>()).add(fieldKey(declared, nameId));
    }

    long value(int i, String field) {
        long o = offset(i), p = o + 25;
        for (var s = classes.get(d.i8(o + 13)); s != null; s = classes.get(s.sup))
            for (int j = 0; j < s.types.length; j++) { if (s.types[j] == 2 && string(s.fields[j]).equals(field)) return d.i8(p); p += size(s.types[j]); }
        throw new IllegalStateException("no field " + field + " in " + name(i));
    }

    /** where the value of a field with that type is, -1 when the object has none */
    long primitive(int i, int type, String field) {
        long o = offset(i), p = o + 25;
        for (var s = classes.get(d.i8(o + 13)); s != null; s = classes.get(s.sup))
            for (int j = 0; j < s.types.length; j++) { if (s.types[j] == type && string(s.fields[j]).equals(field)) return p; p += size(s.types[j]); }
        return -1;
    }
    int intValue(int i, String field) { long p = primitive(i, 10, field); return p < 0 ? 0 : d.i4(p); }
    int byteValue(int i, String field) { long p = primitive(i, 8, field); return p < 0 ? 0 : d.u1(p); }

    /** The object in a static field, -1 when there is none */
    int staticValue(String cls, String field) {
        for (int r = 0; r < rootObj.n; r++)
            if (rootA.a[r] != 0 && string(rootB.a[r]).equals(field) && className(rootA.a[r]).equals(cls)) return ix(rootObj.a[r]);
        return -1;
    }

    /**
     * Name and version of the modpack, from the mod Better Compatibility Checker. Empty without it. It has one BetterStatus of this
     * game, the others are of the servers in the list. Newer versions have it in another class than those of 1.20.1
     */
    List<String> modpack() {
        int status = staticValue("dev.wuffs.bcc.BetterCompatibilityChecker", "betterStatus");
        int holder = status >= 0 ? -1 : staticValue("dev.wuffs.bcc.data.BetterStatusServerHolder", "INSTANCE");
        if (holder >= 0) status = ix(value(holder, "status"));
        if (status < 0) return List.of();
        var values = new ArrayList<String>();
        for (var field : List.of("name", "version")) {
            int text = ix(value(status, field));
            var s = text < 0 ? "" : javaString(text).strip();
            // The defaults, the modpack did not set it. The name has the longer one on 1.20.1
            values.add(s.equals("CHANGE_ME") || s.equals("PLEASE_CHANGE_ME") ? "" : s);
        }
        return values.get(0).isEmpty() ? List.of() : values;
    }

    /** Text that others wrote, in a table */
    static String cell(String s) { return s.replaceAll("\\s+", " ").replaceAll("([\\\\|<>\\[\\]*_`~])", "\\\\$1"); }

    static final String EVENTS = "dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor$EventStatistics";
    static final String ERRORS = "dev.uncandango.alltheleaks.exceptions.ATLIllegalState$TYPE";

    /**
     * What AllTheLeaks counted until the heap dump: constants of enums, each with an AtomicInteger. From the dump
     * and not from the game, which can be another one than the one that wrote it. Null when it has none of them, those that are 0 are left out
     */
    Map<String, Integer> events() {
        var constants = new HashMap<String, Integer>();
        for (int r = 0; r < rootObj.n; r++) {
            if (rootA.a[r] == 0) continue;
            var owner = className(rootA.a[r]);
            int i = owner.equals(EVENTS) || owner.equals(ERRORS) ? ix(rootObj.a[r]) : -1;
            // Not the array with all of them
            if (i < 0 || !name(i).equals(owner)) continue;
            int counter = ix(value(i, owner.equals(EVENTS) ? "count" : "errorCount"));
            if (counter >= 0) constants.put(string(rootB.a[r]), intValue(counter, "value"));
        }
        if (constants.isEmpty()) return null;
        var events = new LinkedHashMap<String, Integer>();
        EVENT_NAMES.forEach((constant, text) -> {
            var count = constants.remove(constant);
            if (count != null && count > 0) events.put(text, count);
        });
        // Of a version with others
        new TreeMap<>(constants).forEach((constant, count) -> { if (count > 0) events.put(constant, count); });
        return events;
    }

    static final Map<String, String> EVENT_NAMES = new LinkedHashMap<>();
    static {
        EVENT_NAMES.put("WORLD_JOIN_SINGLEPLAYER", "Joined a singleplayer world");
        EVENT_NAMES.put("WORLD_JOIN_MULTIPLAYER", "Joined a multiplayer world");
        EVENT_NAMES.put("CLIENT_LEVEL_UPDATE", "Client level updates");
        EVENT_NAMES.put("CLIENT_PLAYER_LOGOUT", "Client player logouts");
        EVENT_NAMES.put("CLIENT_PLAYER_CLONE", "Client player clones");
        EVENT_NAMES.put("SERVER_PLAYER_CLONE", "Server player clones");
        EVENT_NAMES.put("NO_REMOVAL_REASON", "Invalid cloned players");
        EVENT_NAMES.put("SERVER_PLAYER_LOGOUT", "Server player logouts");
        EVENT_NAMES.put("SERVER_STOP", "Servers stopped");
    }

    static final String ENTITY = "net.minecraft.world.entity.Entity";

    /**
     * "removalReason=DISCARDED" for an entity that was removed, to put behind the reference to it. Empty for anything else. An entity
     * without a reason can still be an old one, left behind with its level
     */
    String state(int i) {
        if (kinds.i4(4L * i) < 0) return "";
        long o = offset(i), p = o + 25;
        if (d.u1(o) != 0x21) return "";
        for (var s = classes.get(d.i8(o + 13)); s != null; s = classes.get(s.sup)) {
            boolean entity = className(s.id).equals(ENTITY);
            for (int j = 0; j < s.types.length; j++) {
                var field = entity && s.types[j] == 2 ? rawString(s.fields[j]) : "";
                if (field.equals("removalReason") || field.equals("f_146795_")) { // the name in 1.20.1
                    int reason = ix(d.i8(p));
                    return reason < 0 ? "" : "removalReason=" + javaString(ix(value(reason, "name")));
                }
                p += size(s.types[j]);
            }
        }
        return "";
    }

    /** the text of a String object. Its bytes are Latin-1, or UTF-16 in the order of the processor, which is little endian on all that run the game */
    String javaString(int i) {
        int a = i < 0 ? -1 : ix(value(i, "value"));
        if (a < 0) return "?";
        long o = offset(a);
        if (d.u1(o) != 0x23 || d.u1(o + 17) != 8) return "?";
        byte[] b = new byte[d.i4(o + 13)];
        for (int j = 0; j < b.length; j++) b[j] = (byte) d.u1(o + 18 + j);
        return new String(b, byteValue(i, "coder") == 0 ? StandardCharsets.ISO_8859_1 : StandardCharsets.UTF_16LE);
    }

    Set<Integer> tracked() {
        var r = new TreeSet<Integer>();
        for (int s : trackers) {
            int a = ix(value(s, "key"));
            if (a < 0) continue;
            long o = offset(a);
            for (int j = 0, c = d.i4(o + 13); j < c; j++) {
                int w = ix(d.i8(o + 25 + 8L * j));
                int x = w < 0 ? -1 : ix(value(w, "referent"));
                if (x >= 0) r.add(x);
            }
        }
        return r;
    }

    Set<Integer> ofClass(String cls) throws Exception {
        long id = 0;
        for (var k : classes.values()) if (className(k.id).equals(cls)) id = k.id;
        if (id == 0) throw new IllegalStateException("no class " + cls);
        int want = classes.get(id).num;
        var r = new TreeSet<Integer>();
        for (int i = 0; i < n; i++) if (kinds.i4(4L * i) == want) r.add(i);
        return r;
    }

    static final String[] ROOTS = { "?", "JNI global", "JNI local", "stack", "native stack", "system class", "thread block", "monitor", "thread" };

    String rootName(int r) {
        long t = rootB.a[r];
        return rootA.a[r] != 0 ? "STATIC " + className(rootA.a[r]) + "." + string(t) : "ROOT " + (t < ROOTS.length ? ROOTS[(int) t] : "unknown");
    }

    Longs rootsOf; // object to its last root, prevRoot links the others
    int[] prevRoot;

    void query(String cls, List<String> ignored, boolean fixList, int maxNodes, int maxRoots) throws Exception {
        if (edges == null) load();
        ignored.forEach(this::ignore);
        phase("load index");
        var leaked = cls == null ? tracked() : ofClass(cls);
        phase("find leaked objects");
        var count = new TreeMap<String, Integer>();
        for (int i : leaked) count.merge(name(i), 1, Integer::sum);
        leakedCount = count;
        leakedIds.clear();
        for (int i : leaked) leakedIds.computeIfAbsent(name(i), z -> new ArrayList<>()).add(id(i));
        leakedObjects = leaked;
        System.out.println("LEAKED " + leaked.size() + " objects" + (cls == null ? " in " + trackers.length + " tracker sets" : ""));
        count.forEach((k, v) -> System.out.println("  " + v + " " + k));
        rootsOf = new Longs();
        prevRoot = new int[rootObj.n];
        for (int r = 0; r < rootObj.n; r++) {
            int x = ix(rootObj.a[r]);
            if (x < 0) continue;
            long old = rootsOf.get(x + 1L);
            prevRoot[r] = (int) old;
            rootsOf.put(x + 1L, r);
        }
        if (maxNodes == 0) maxNodes = limit();
        System.out.println("LIMIT " + maxNodes + " objects for each search, with " + (Runtime.getRuntime().maxMemory() >> 20) + " MB of memory");
        if (fixList) { fixList(leaked, maxNodes); return; }
        // breadth first and backwards, so the first path found to a root is the shortest one
        var seen = new Longs(); // object to its position in the queue
        int[] q = new int[1 << 12], next = new int[1 << 12]; // next: queue position one step closer to the leaked object
        int h = 0, t = 0;
        for (int i : leaked) {
            if (t == q.length) { q = Arrays.copyOf(q, t * 2); next = Arrays.copyOf(next, t * 2); }
            seen.put(i + 1L, t); next[t] = -1; q[t++] = i;
        }
        var direct = new HashSet<Integer>();
        var found = new LinkedHashMap<String, Integer>();
        // Roots that only get there through an object another root holds directly, such as the Minecraft instance
        var also = new TreeMap<Integer, Set<String>>();
        var names = new HashSet<String>();
        boolean cut = false;
        try {
            search:
            while (h < t) {
                int i = q[h];
                int via = -1;
                if (rootsOf.get(i + 1L) >= 0) for (int c = next[h]; c >= 0; c = next[c]) if (rootsOf.get(q[c] + 1L) >= 0) via = c;
                for (int r = (int) rootsOf.get(i + 1L); r >= 0; r = prevRoot[r]) {
                    var root = rootName(r) + (rootA.a[r] == 0 ? " " + name(i) : "");
                    if (ignoredRoots.contains(root) || !names.add(root)) continue;
                    if (via < 0 && !found.containsValue(h)) found.put(root, h);
                    else also.computeIfAbsent(via < 0 ? h : via, z -> new LinkedHashSet<>()).add(root);
                }
                if (found.size() >= maxRoots || names.size() >= 10 * maxRoots) { cut = true; break; }
                for (long e = first(i), z = last(i); e < z; e++) {
                    int s = edges.i4(4 * e);
                    if (h < leaked.size() && !leaked.contains(s)) direct.add(s);
                    if (seen.get(s + 1L) >= 0 || blocked(s, i)) continue;
                    if (t >= maxNodes) { cut = true; break search; }
                    if (t == q.length) { q = Arrays.copyOf(q, t * 2); next = Arrays.copyOf(next, t * 2); }
                    seen.put(s + 1L, t); next[t] = h; q[t++] = s;
                }
                h++;
            }
        } catch (OutOfMemoryError e) { // the same as reaching the limit
            cut = true;
            seen = null; // room to print what was found
        }
        phase("walk back to the roots");
        for (var f : found.entrySet()) {
            var sb = new StringBuilder();
            int steps = 0;
            for (int c = f.getValue(); c >= 0; c = next[c], steps++) {
                sb.append(steps == 0 ? "" : " -> ").append(simple(name(q[c])));
                if (next[c] >= 0) sb.append(text(ref(q[c], q[next[c]])));
            }
            System.out.println("HOLDER " + f.getKey() + "\n     " + sb);
            var more = also.getOrDefault(f.getValue(), Set.of());
            if (!more.isEmpty()) System.out.println("     also held by " + more.size() + " more: " + String.join(", ", more.stream().limit(5).toList()) + (more.size() > 5 ? ", ..." : ""));
        }
        phase("print paths");
        System.out.printf("QUERY holders %d, roots %d, direct holders %d, objects visited %d, %s%n", found.size(), names.size(), direct.size(), t,
                cut ? "STOPPED at a limit, there are more holders" : "complete: every root was found");
    }

    // ---- fix list ----
    /** the shortest path from a root to a leaked object */
    record Path1(int root, int[] objects) { }

    boolean cut;

    /**
     * From a root to one of the targets. Not through any other leaked object, nor around it: what holds one directly is only
     * followed when it holds a target directly too. Null when there is none, or when the search was cut
     */
    Path1 shortest(Set<Integer> targets, Set<Integer> leaked, int maxNodes) {
        try {
            return search(targets, leaked, maxNodes);
        } catch (OutOfMemoryError e) { // the same as reaching the limit, what was found before is still right
            cut = true;
            return null;
        }
    }

    private Path1 search(Set<Integer> targets, Set<Integer> leaked, int maxNodes) {
        cut = false;
        var seen = new Longs();
        var others = new Longs(); // what holds the other leaked objects
        for (int i : leaked) {
            seen.put(i + 1L, 0); // so the search never enters them
            if (!targets.contains(i)) for (long e = first(i), z = last(i); e < z; e++) {
                int s = edges.i4(4 * e);
                if (others.get(s + 1L) < 0 && !blocked(s, i)) others.put(s + 1L, 0);
            }
        }
        int[] q = new int[1 << 12], next = new int[1 << 12];
        int t = 0;
        for (int i : targets) {
            if (t == q.length) { q = Arrays.copyOf(q, t * 2); next = Arrays.copyOf(next, t * 2); }
            seen.put(i + 1L, t); next[t] = -1; q[t++] = i;
        }
        for (int h = 0; h < t; h++) {
            int i = q[h];
            for (int r = (int) rootsOf.get(i + 1L); r >= 0; r = prevRoot[r]) {
                if (ignoredRoots.contains(rootName(r) + (rootA.a[r] == 0 ? " " + name(i) : ""))) continue;
                int len = 0;
                for (int c = h; c >= 0; c = next[c]) len++;
                int[] path = new int[len];
                len = 0;
                for (int c = h; c >= 0; c = next[c]) path[len++] = q[c];
                return new Path1(r, path);
            }
            for (long e = first(i), z = last(i); e < z; e++) {
                int s = edges.i4(4 * e);
                if (seen.get(s + 1L) >= 0 || h >= targets.size() && others.get(s + 1L) >= 0 || blocked(s, i)) continue;
                if (t >= maxNodes) { cut = true; return null; }
                if (t == q.length) { q = Arrays.copyOf(q, t * 2); next = Arrays.copyOf(next, t * 2); }
                seen.put(s + 1L, t); next[t] = h; q[t++] = s;
            }
        }
        return null;
    }

    static final String[] LIBRARIES = { "java.", "javax.", "jdk.", "sun.", "com.sun.", "com.google.", "it.unimi.", "org.apache.", "org.joml.", "org.lwjgl.",
            "org.slf4j.", "org.spongepowered.", "com.llamalad7.", "io.netty.", "kotlin.", "kotlinx.", "scala.", "com.github.benmanes." };
    static final String[] GAME = { "net.minecraft.", "com.mojang.", "net.minecraftforge.", "net.neoforged.", "cpw.mods.", "net.fabricmc." };

    static boolean in(String s, String[] list) { for (var l : list) if (s.startsWith(l)) return true; return s.indexOf('.') < 0; }

    /** Fabric API is a mod on Forge and NeoForge, the rest of net.fabricmc is not */
    static boolean inGame(String cls) { return in(cls, GAME) && !cls.startsWith("net.fabricmc.fabric."); }

    /** 2: the field belongs to a mod, also when a mixin added it to a game class. 1: to the game. 0: to a library or an array */
    int owner(Ref r) {
        if (r.declared == null) return 0;
        String c = className(r.declared.id), f = string(r.nameId);
        if (in(c, LIBRARIES)) return 0;
        if (!inGame(c) || mixinOf(r) != null) return 2;
        // Without a list of the fields that mixins added there is only the name to go by
        return f.indexOf('$') > 0 && !f.startsWith("this$") && !f.startsWith("val$") && !f.startsWith("arg$") ? 2 : 1;
    }

    /** objects that are meant to live as long as the game, so the reference to them is not the mistake */
    boolean service(int i, int[] instances) {
        int k = kinds.i4(4L * i);
        if (k < 0) return false;
        var c = className(classList.get(k).id);
        if (!in(c, LIBRARIES) && !inGame(c) && !c.endsWith("[]") && !c.startsWith("[") && instances[k] == 1) return true;
        for (int r = (int) rootsOf.get(i + 1L); r >= 0; r = prevRoot[r])
            if (rootA.a[r] != 0 && extendsFrom(classList.get(k), classes.get(rootA.a[r]))) return true;
        return false;
    }

    static final int REGISTRY = 8; // so many different services in a list are no coincidence
    /** if an array is a list of services */
    final Map<Integer, Boolean> registries = new HashMap<>();
    /** an object of each class, its only one when there is one instance */
    int[] someOf;
    private int[] services;

    /** Without callbacks, which are often the only one of their class too. A list that collects them can be the mistake */
    int[] services(int[] instances) {
        if (services == null) services = java.util.stream.IntStream.range(0, instances.length).filter(k -> instances[k] == 1
                && !className(classList.get(k).id).contains("$$Lambda") && service(someOf[k], instances)).map(k -> someOf[k]).toArray();
        return services;
    }

    /**
     * if the object at this position of a path is a service, or a list or array of services such as the plugins of JEI. The
     * reference to such a list is not the mistake either, but what one of the services holds
     */
    boolean lasting(int at, int[] targets, int[] instances) {
        if (service(targets[at], instances)) return true;
        int i = at;
        while (i < targets.length - 2 && d.u1(offset(targets[i])) != 0x22 && in(name(targets[i]), LIBRARIES)) i++;
        long o = offset(targets[i]);
        if (i >= targets.length - 1 || d.u1(o) != 0x22 || !service(targets[i + 1], instances)) return false;
        int array = targets[i];
        return registries.computeIfAbsent(array, z -> {
            int all = 0, services = 0;
            for (int j = 0, c = d.i4(o + 13); j < c; j++) if (d.i8(o + 25 + 8L * j) != 0) all++;
            if (all < REGISTRY) return false;
            // The index only knows what points to an object, so this looks at everything that is the only one of its class
            for (int s : services(instances)) for (long e = first(s), end = last(s); e < end; e++) if (edges.i4(4 * e) == array) { services++; break; }
            return services >= REGISTRY && services >= all * 0.9;
        });
    }

    /** position of the class of an object in SUSPECT_ORDER, subclasses included. Its size for any other class */
    int order(int i) {
        int k = kinds.i4(4L * i);
        for (var c = k < 0 ? null : classList.get(k); c != null; c = classes.get(c.sup)) {
            int order = SUSPECT_ORDER.indexOf(className(c.id));
            if (order >= 0) return order;
        }
        return SUSPECT_ORDER.size();
    }

    /** position of the last server or level of a path that did not leak, or -1 */
    int lastWorld(int[] targets, Set<Integer> leaked) {
        for (int i = targets.length - 1; i >= 0; i--) if (WORLDS.contains(order(targets[i])) && !leaked.contains(targets[i])) return i;
        return -1;
    }

    /** position of the reference nearest to the leaked object that is not a part of a collection or of a library, or -1 */
    int nearest(List<Ref> refs) {
        for (int i = refs.size() - 1; i >= 0; i--) if (refs.get(i) != null && owner(refs.get(i)) > 0) return i;
        return -1;
    }

    /** position of the first removed entity after the last server or level that did not leak, or -1 */
    int removed(int[] targets, Set<Integer> leaked) {
        for (int i = lastWorld(targets, leaked) + 1; i < targets.length; i++) if (state(targets[i]).startsWith("removalReason=")) return i;
        return -1;
    }

    /**
     * position of the reference of another mod that leads into JEI, when what leaked is a part of JEI. Or -1. JEI makes all of it
     * again when it restarts, so its own references between those parts are not the mistake
     */
    int intoJei(List<Ref> refs, int[] targets) {
        if (!name(targets[targets.length - 1]).startsWith(JEI)) return -1;
        for (int i = refs.size() - 1; i >= 0; i--) {
            var r = refs.get(i);
            // The codecs of JEI are made of classes of Mojang
            if (r != null && owner(r) > 0 && !className(r.declared.id).startsWith(JEI) && !className(r.declared.id).startsWith("com.mojang."))
                return owner(r) == 2 ? i : -1;
        }
        return -1;
    }

    static final String JEI = "mezz.jei.";
    static final int REPEATS = 3; // paths through the same reference before it is blamed for all of them

    /**
     * The reference to blame instead of blamed, because the paths of earlier fixes went through it too, or null.
     * Many ways lead to one object that holds the leaked one: the reference in that object. Not when it holds a server or
     * level, everything in a level points to it and what keeps such an object is the mistake.
     * One object of a mod leads to the same leaked one in many ways: the last reference they share, also when those ways were
     * found by the rule above. Not a field of a server or level that did not leak, nor without one a reference to a service,
     * separate leaks can share those. Never a reference in a removed entity.
     */
    Repeat repeated(List<Ref> refs, int[] targets, int blamed, int[] instances, List<Fix> fixes, Set<Integer> leaked) {
        int nearest = nearest(refs), world = lastWorld(targets, leaked), end = targets[targets.length - 1], removed = removed(targets, leaked);
        boolean in = blamed < nearest && intoJei(refs, targets) < 0 && (removed < 0 || nearest <= removed) && refs.get(nearest).holder >= 0 && !WORLDS.contains(order(end))
                && 1 + fixes.stream().filter(f -> f.blamed < f.refs.indexOf(refs.get(nearest))).count() >= REPEATS;
        for (int i = (in ? nearest : blamed) - 1; i >= (world < 0 ? 0 : world + 2); i--) {
            var ref = refs.get(i);
            if (ref == null || owner(ref) != 2 || inGame(className(ref.declared.id)) || world < 0 && lasting(i, targets, instances)) continue;
            if (1 + fixes.stream().filter(f -> f.leaked == end && f.refs.contains(ref) && f.blamed > f.refs.indexOf(ref)).count() >= REPEATS) return new Repeat(i, 2);
        }
        return in ? new Repeat(nearest, 1) : null;
    }

    /** rank is 1 for many ways in and 2 for many ways out. A fix only replaces those of a lower rank, or this could go in circles */
    record Repeat(int at, int rank) { }

    /** The reference to blame. An entity that was removed should be gone, so what it holds is not the mistake but what holds it */
    int blame(List<Ref> refs, int[] targets, int[] instances, Set<Integer> leaked) {
        int blamed = guess(refs, targets, instances, leaked), removed = removed(targets, leaked);
        return removed < 0 || blamed <= removed ? blamed : Math.max(0, nearest(refs.subList(0, removed + 1)));
    }

    /**
     * The reference of a path to fix, nearest to the root. Prefers fields of mods that do not point to a service or to a list of those.
     * A server or level that did not leak is meant to be in memory, and so is what leads to it. After the last one of those it
     * is the reference nearest to the leaked object, those before it are the inside of the running game
     */
    int guess(List<Ref> refs, int[] targets, int[] instances, Set<Integer> leaked) {
        int nearest = nearest(refs), jei = intoJei(refs, targets);
        if (jei >= 0) return jei;
        if (nearest > lastWorld(targets, leaked) && lastWorld(targets, leaked) >= 0) return nearest;
        for (int want = 2; want > 0; want--) {
            int last = -1;
            for (int i = 0; i < refs.size(); i++) {
                if (refs.get(i) == null || owner(refs.get(i)) != want) continue;
                last = i;
                if (i == refs.size() - 1 || !lasting(i, targets, instances)) return i;
            }
            if (last >= 0) return last;
        }
        return refs.size() - 1;
    }

    /** rank: of the Repeat that found it, 0 for others */
    record Fix(String text, String path, Trace trace, Runnable apply, List<Ref> refs, int blamed, int leaked, int rank) {
        /** if its path is closed when the field of r is ignored */
        boolean uses(Ref r) { return refs.stream().anyMatch(o -> o != null && o.declared == r.declared && o.nameId == r.nameId && o.slot == r.slot); }
    }

    List<Ref> refs(Path1 p) {
        // refs.get(0) is the static, or null for other roots. refs.get(i) points to objects[i]
        var refs = new ArrayList<Ref>();
        refs.add(rootA.a[p.root] == 0 ? null : new Ref(-1, classes.get(rootA.a[p.root]), rootB.a[p.root], -1));
        for (int i = 1; i < p.objects.length; i++) refs.add(ref(p.objects[i - 1], p.objects[i]));
        return refs;
    }

    Fix fix(Path1 p, List<Ref> refs, int b, int rank) {
        String root = rootName(p.root) + (rootA.a[p.root] == 0 ? " " + name(p.objects[0]) : "");
        var sb = new StringBuilder(b == 0 ? "**" + root + "**" : root).append(inBrackets(state(p.objects[0])));
        int end = p.objects[p.objects.length - 1];
        var hops = new ArrayList<Hop>();
        for (int i = 1; i < p.objects.length; i++) hops.add(hop(refs.get(i), i == b, state(p.objects[i])));
        var trace = new Trace(root, b == 0, state(p.objects[0]), hops, simple(name(end)), id(p.objects[p.objects.length - 1]), module(name(p.objects[p.objects.length - 1])));
        for (int i = 1; i < p.objects.length; i++) sb.append(i == b ? " -> **" : " -> ").append(simple(name(p.objects[i - 1]))).append(text(refs.get(i))).append(i == b ? "**" : "").append(inBrackets(state(p.objects[i])));
        sb.append(" -> ").append(simple(name(end)));
        var r = refs.get(b);
        if (r == null || r.holder < 0) return new Fix(root, sb.toString(), trace, () -> ignoredRoots.add(root), refs, b, p.objects[p.objects.length - 1], rank);
        if (owner(r) == 0) return new Fix(full(r) + "  only in " + exact(r), sb.toString(), trace, () -> ignoredExact.computeIfAbsent(r.holder, z -> new HashSet<>()).add(text(r)), refs, b, p.objects[p.objects.length - 1], rank);
        return new Fix(className(r.declared.id) + text(r), sb.toString(), trace, () -> ignoreField(r.declared, r.declared, r.nameId), refs, b, p.objects[p.objects.length - 1], rank);
    }

    /** the leaked objects by their position in SUSPECT_ORDER */
    TreeMap<Integer, Set<Integer>> inOrder(Set<Integer> leaked) {
        var groups = new TreeMap<Integer, Set<Integer>>();
        for (int i : leaked) groups.computeIfAbsent(order(i), z -> new TreeSet<>()).add(i);
        return groups;
    }

    void fixList(Set<Integer> leaked, int maxNodes) {
        int[] instances = new int[classList.size()];
        someOf = new int[instances.length];
        for (int i = 0; i < n; i++) { int k = kinds.i4(4L * i); if (k >= 0) { instances[k]++; someOf[k] = i; } }
        phase("count instances");
        var fields = copy(ignoredFields);
        var exact = copy(ignoredExact);
        var roots = Set.copyOf(ignoredRoots);
        var fixes = new ArrayList<Fix>();
        int searches = 0;
        boolean stopped = false;
        // what was found for a group stays ignored for the next ones. Every path to a leaked object has a first leaked object,
        // so leaving out those through or around another one misses nothing
        for (var group : inOrder(leaked).values()) {
            while (true) {
                var p = shortest(group, leaked, maxNodes);
                searches++;
                if (p == null) { stopped |= cut; break; } // the next groups can still find something after a cut
                if (fixes.size() == 200) { stopped = true; break; }
                var refs = refs(p);
                int b = blame(refs, p.objects, instances, leaked);
                var again = repeated(refs, p.objects, b, instances, fixes, leaked);
                if (again != null) {
                    int before = fixes.size();
                    fixes.removeIf(f -> f.rank < again.rank && f.uses(refs.get(again.at)));
                    fixes.add(fix(p, refs, again.at, again.rank));
                    System.out.println("REWIND " + full(refs.get(again.at)) + " replaces " + (before + 1 - fixes.size()) + " earlier guesses");
                    reset(fields, exact, roots, fixes);
                    continue;
                }
                var f = fix(p, refs, b, 0);
                fixes.add(f);
                f.apply.run();
            }
            if (fixes.size() == 200) break;
        }
        phase("search and ignore, " + searches + " times");
        // a later fix can make an earlier one unnecessary: leave each out and see if something still gets through
        if (!stopped) for (int i = fixes.size() - 1; i >= 0 && fixes.size() > 1; i--) {
            var f = fixes.remove(i);
            reset(fields, exact, roots, fixes);
            if (shortest(leaked, leaked, maxNodes) != null || cut) fixes.add(i, f);
        }
        reset(fields, exact, roots, fixes);
        boolean free = !stopped && shortest(leaked, leaked, maxNodes) == null && !cut;
        reset(fields, exact, roots, List.of()); // the holders listed after this are all of them
        phase("leave out what is not needed");
        fixList = fixes;
        fixListComplete = free;
        threadLocals = fixes.stream().map(this::threadLocals).toList();
        int c = 0;
        System.out.println("The paths are real, but which reference to blame (between **) is a GUESS. From the second one on, each is only what");
        System.out.println("is left if the guesses before it are right. Use --ignore to try another reference.");
        for (var f : fixes) System.out.println("FIX " + ++c + (c == 1 ? " (guess) " : " (guess, if the ones before are fixed) ") + f.text + "\n     " + f.path
                + String.join("", threadLocals.get(c - 1).stream().map(line -> "\n     THREADLOCAL " + line).toList()));
        System.out.println("FIXLIST " + fixes.size() + " guessed references, " + (free ? "checked in this dump: with all of them ignored nothing holds the leaked objects"
                : "INCOMPLETE: stopped at a limit, something can still hold the leaked objects"));
    }

    List<List<String>> threadLocals = List.of(); // for each of fixList

    /**
     * A path through the values of a thread only shows the thread. For each ThreadLocal in it, this is what the path can't show:
     * the thread, what keeps the ThreadLocal and what makes its values. That is where the mod is that set the value
     */
    List<String> threadLocals(Fix f) {
        var lines = new ArrayList<String>();
        var thread = "";
        for (var r : f.refs) {
            if (r == null || r.declared == null || r.holder < 0) continue;
            var field = string(r.nameId);
            if (field.equals("threadLocals") || field.equals("inheritableThreadLocals")) thread = javaString(ix(value(r.holder, "name")));
            if (!field.equals("value") || !name(r.holder).equals("java.lang.ThreadLocal$ThreadLocalMap$Entry")) continue;
            lines.add("Value of a `ThreadLocal` in the thread " + code(thread.isEmpty() ? "?" : thread));
            int key = ix(value(r.holder, "referent"));
            if (key < 0) {
                lines.add("The `ThreadLocal` itself is gone. Its value stays until the thread ends or cleans up its map");
                continue;
            }
            var kept = keepers(key);
            lines.add(kept.isEmpty() ? "What keeps the `ThreadLocal` was not found" : "Kept by " + String.join(" -> ", kept));
            int supplier = name(key).equals("java.lang.ThreadLocal$SuppliedThreadLocal") ? ix(value(key, "supplier")) : -1;
            if (supplier >= 0) lines.add("Its first value is made by " + withModule(name(supplier), module(name(supplier))));
            else if (!name(key).equals("java.lang.ThreadLocal")) lines.add("Its class is " + withModule(name(key), module(name(key))));
        }
        return lines;
    }

    static String withModule(String text, String module) { return code(readable(text)) + (module.isEmpty() ? "" : " (" + module + ")"); }

    static final int MAX_KEEPERS = 20_000; // objects, a ThreadLocal is usually in a static field or close to one

    /** From the nearest static field to the object, without collections. From the nearest field of a mod or the game when there is no static */
    List<String> keepers(int object) {
        var seen = new HashMap<Integer, Integer>(); // object to the next one on the way to the first
        var queue = new ArrayList<Integer>();
        seen.put(object, -1);
        queue.add(object);
        int nearest = -1;
        for (int h = 0; h < queue.size(); h++) {
            int i = queue.get(h);
            for (int r = (int) rootsOf.get(i + 1L); r >= 0; r = prevRoot[r]) {
                if (rootA.a[r] == 0) continue;
                var field = className(rootA.a[r]) + "." + string(rootB.a[r]);
                var path = way(i, seen);
                path.add(0, withModule("static " + field, rootModule(rootName(r))));
                return path;
            }
            for (long e = first(i), z = last(i); e < z && queue.size() < MAX_KEEPERS; e++) {
                int s = edges.i4(4 * e);
                if (seen.putIfAbsent(s, i) != null) continue;
                queue.add(s);
                if (nearest >= 0) continue;
                var ref = ref(s, i);
                if (ref != null && owner(ref) != 0) nearest = s;
            }
        }
        return nearest < 0 ? List.of() : way(nearest, seen);
    }

    /** the fields on the way, only those of mods and the game */
    private List<String> way(int from, Map<Integer, Integer> next) {
        var path = new ArrayList<String>();
        for (int i = from, to; (to = next.get(i)) >= 0; i = to) {
            var ref = ref(i, to);
            if (ref != null && owner(ref) != 0) path.add(withModule(name(i) + text(ref), module(ref)));
        }
        return path;
    }

    static <K, V> HashMap<K, Set<V>> copy(Map<K, Set<V>> m) {
        var r = new HashMap<K, Set<V>>();
        m.forEach((k, v) -> r.put(k, new HashSet<>(v)));
        return r;
    }

    void reset(Map<Integer, Set<Long>> fields, Map<Integer, Set<String>> exact, Set<String> roots, List<Fix> fixes) {
        ignoredFields.clear(); ignoredFields.putAll(copy(fields));
        ignoredExact.clear(); ignoredExact.putAll(copy(exact));
        ignoredRoots.clear(); ignoredRoots.addAll(roots);
        for (var f : fixes) f.apply.run();
    }

    /**
     * How many objects a search can visit with the memory that is left. The table of a search has a power of two of
     * entries, at least two for each object, and takes 24 bytes for each entry while it grows. The queue takes 6 more.
     */
    static int limit() {
        System.gc();
        var r = Runtime.getRuntime();
        long left = r.maxMemory() - (r.totalMemory() - r.freeMemory()) - (64L << 20);
        return (int) Math.max(1_500_000, Math.min(1L << 29, Long.highestOneBit(Math.max(1, left / 30)) / 2));
    }

    // ---- retained size ----
    /** Bytes that only the leaked objects keep in memory, -1 when that is not known */
    long retained = -1;
    /** What those bytes are, the biggest first. Each object counts once, with its own size */
    List<Row> retainedRows = List.of();
    /** Name of a leaked class to the part of those bytes that its objects hold without another leaked object in between */
    final Map<String, Long> retainedBy = new HashMap<>();
    Set<Integer> leakedObjects = Set.of();

    /** Reads the objects of one thread, fast when their numbers go up */
    final class Cursor {
        final Reader d, offs;
        final long[] count, bytes; // by class number, primitive arrays come after the classes
        Walker walker;
        int next; // number of the object where the walker is
        int[] list = new int[1 << 10];
        int size;

        Cursor() throws IOException {
            d = new Reader(dump, 14, 1 << 10);
            offs = ascending ? null : new Reader(dir.resolve("offsets"), 14, 1 << 8);
            count = new long[classList.size() + 12];
            bytes = new long[count.length];
        }
        long at(int i) {
            if (offs != null) return offs.i8(8L * i);
            if (walker == null || i < next || i >>> SAMPLE != next >>> SAMPLE) {
                walker = new Walker(d, sample[i >>> SAMPLE]);
                next = i >>> SAMPLE << SAMPLE;
            }
            for (; next < i; next++) { walker.object(); walker.skip(); }
            return walker.object();
        }
        void add(int i) {
            if (size == list.length) list = Arrays.copyOf(list, size * 2);
            list[size++] = i;
        }
        void close() throws IOException { d.close(); if (offs != null) offs.close(); }
    }

    static final VarHandle BITS = MethodHandles.arrayElementVarHandle(long[].class);

    /**
     * Marks everything that can be reached, and adds up its size when counting. Many objects wait as one bit each and are read
     * in the order of the file, few wait in lists, or a long chain of objects would go through all bits for each of them
     */
    final class Marker {
        static final int FEW = 1 << 16;
        final long[] seen = new long[(n >>> 6) + 1], waiting = new long[seen.length];
        final Cursor[] cursors;
        final int[] sizes = new int[classList.size()]; // of the instances of each class
        final int refSize;
        boolean many, counting;
        volatile boolean spilled;

        Marker(int threads) throws IOException {
            cursors = new Cursor[threads];
            for (int i = 0; i < threads; i++) cursors[i] = new Cursor();
            refSize = compressed() ? 4 : 8;
            for (var k : classList) {
                int fields = 0;
                for (var s = k; s != null; s = classes.get(s.sup)) for (byte t : s.types) fields += t == 2 ? refSize : HeapLeaks.size(t);
                sizes[k.num] = (int) align(12 + fields);
            }
        }

        /** Whether references take 4 bytes: then the object after a big array can be closer than 8 bytes for each slot allow */
        boolean compressed() {
            var c = cursors[0];
            int arrays = 0;
            for (int i = 0; i + 1 < n && arrays < 1000; i++) {
                long o = c.at(i);
                if (c.d.u1(o) != 0x22 || c.d.i4(o + 13) < 16) continue;
                arrays++;
                long id = c.d.i8(o + 1), slots = c.d.i4(o + 13);
                if (c.d.i8(c.at(i + 1) + 1) - id < 16 + 8 * slots) return true;
            }
            return false;
        }

        static long align(long bytes) { return bytes + 7 & ~7; }

        /** @return whether it was not seen before */
        boolean see(int i) {
            long bit = 1L << i;
            return ((long) BITS.getOpaque(seen, i >>> 6) & bit) == 0 && ((long) BITS.getAndBitwiseOr(seen, i >>> 6, bit) & bit) == 0;
        }
        void later(int i) { BITS.getAndBitwiseOr(waiting, i >>> 6, 1L << i); }

        void reach(Cursor c, int i) {
            if (i < 0 || !see(i)) return;
            if (many) later(i);
            else if (c.size < FEW * 4) c.add(i);
            else { spilled = true; later(i); }
        }

        void visit(Cursor c, int i) {
            var d = c.d;
            long o = c.at(i);
            int tag = d.u1(o);
            if (tag == 0x23) {
                int type = d.u1(o + 17);
                count(c, classList.size() + type, align(16 + (long) d.i4(o + 13) * HeapLeaks.size(type)));
                return;
            }
            var k = classes.get(d.i8(o + (tag == 0x22 ? 17 : 13)));
            if (tag == 0x22) {
                int slots = d.i4(o + 13);
                count(c, k.num, align(16 + (long) slots * refSize));
                for (int j = 0; j < slots; j++) reach(c, ix(d.i8(o + 25 + 8L * j)));
            } else {
                count(c, k.num, sizes[k.num]);
                for (int f : k.refs) reach(c, ix(d.i8(o + f)));
            }
        }
        void count(Cursor c, int num, long bytes) { if (counting) { c.count[num]++; c.bytes[num] += bytes; } }

        void run() throws Exception {
            while (true) {
                int found = Arrays.stream(cursors).mapToInt(c -> c.size).sum();
                many = spilled || found > FEW;
                if (!many) {
                    if (found == 0) return;
                    int[] level = new int[found];
                    int at = 0;
                    for (var c : cursors) { System.arraycopy(c.list, 0, level, at, c.size); at += c.size; c.size = 0; }
                    if (found > 1) Arrays.sort(level);
                    if (found < 4096) for (int i : level) visit(cursors[0], i);
                    else parallel(cursors.length, (found + 1023) / 1024, (t, b) -> {
                        for (int i = b * 1024; i < Math.min(level.length, (b + 1) * 1024); i++) visit(cursors[t], level[i]);
                    });
                    continue;
                }
                for (var c : cursors) { for (int i = 0; i < c.size; i++) later(c.list[i]); c.size = 0; }
                spilled = false;
                parallel(cursors.length, (waiting.length + 63) / 64, (t, b) -> {
                    // again until none is left, those it reaches are often its neighbours
                    for (boolean any = true; any;) {
                        any = false;
                        for (int w = b * 64; w < Math.min(waiting.length, (b + 1) * 64); w++) {
                            if ((long) BITS.getOpaque(waiting, w) == 0) continue;
                            any = true;
                            for (long bits = (long) BITS.getAndSet(waiting, w, 0L); bits != 0; bits &= bits - 1) visit(cursors[t], w << 6 | Long.numberOfTrailingZeros(bits));
                        }
                    }
                });
                long left = 0;
                for (long bits : waiting) left += Long.bitCount(bits);
                if (left > FEW) { spilled = true; continue; }
                for (int w = 0; w < waiting.length; w++) {
                    for (long bits = waiting[w]; bits != 0; bits &= bits - 1) cursors[0].add(w << 6 | Long.numberOfTrailingZeros(bits));
                    waiting[w] = 0;
                }
            }
        }

        long bytes() { return Arrays.stream(cursors).mapToLong(c -> Arrays.stream(c.bytes).sum()).sum(); }
        void close() throws IOException { for (var c : cursors) c.close(); }
    }

    /**
     * What would be free without the leaked objects. First marks what the roots reach without going through one of them, the
     * rest of what they reach is only there because of them. That leaves out garbage that is in the dump too
     */
    void retained(int threads) throws Exception {
        if (leakedObjects.isEmpty()) return;
        var m = new Marker(threads);
        try {
            for (int i : leakedObjects) m.see(i); // so nothing enters them
            for (int r = 0; r < rootObj.n; r++) m.reach(m.cursors[0], ix(rootObj.a[r]));
            // the loader, signers and protection domain of a class
            for (int c = 0; c < classPos.n; c++) for (int at = 21; at <= 37; at += 8) m.reach(m.cursors[0], ix(d.i8(classPos.a[c] + at)));
            m.run();
            phase("mark what did not leak");
            m.counting = true;
            var groups = new TreeMap<Integer, Map<String, List<Integer>>>(Comparator.reverseOrder());
            for (int i : leakedObjects) groups.computeIfAbsent(order(i), z -> new TreeMap<>()).computeIfAbsent(name(i), z -> new ArrayList<>()).add(i);
            // chunks first and servers last, so what a chunk holds counts for it and not for its level
            long before = 0;
            for (var group : groups.values()) for (var e : group.entrySet()) {
                for (int i : e.getValue()) m.cursors[0].add(i);
                m.run();
                long after = m.bytes();
                retainedBy.put(e.getKey(), after - before);
                before = after;
            }
            var rows = new HashMap<String, Row>();
            for (int num = 0; num < classList.size() + 12; num++) {
                long count = 0, bytes = 0;
                for (var c : m.cursors) { count += c.count[num]; bytes += c.bytes[num]; }
                if (count == 0) continue;
                var name = num < classList.size() ? className(classList.get(num).id) : "[" + "ZCFDBSIJ".charAt(num - classList.size() - 4);
                var row = new Row(withoutNumber(name), module(name), 1, count, bytes);
                rows.merge(row.key(), row, Row::plus);
            }
            retainedRows = rows.values().stream().sorted(Comparator.comparingLong(Row::bytes).reversed()).toList();
            retained = before;
        } finally {
            m.close();
        }
        phase("size of what leaked");
        System.out.printf("RETAINED %d bytes in %d objects, references of %d bytes%n", retained, retainedRows.stream().mapToLong(Row::instances).sum(), m.refSize);
        retainedBy.forEach((k, v) -> System.out.println("  " + v + " " + k));
        retainedRows.stream().limit(TOP_RETAINED).forEach(x -> System.out.println("    " + x.bytes + " in " + x.instances + " " + x.name));
    }

    /** The report is still useful without the sizes */
    void tryRetained(int threads) {
        try {
            retained(threads);
        } catch (Exception | OutOfMemoryError e) {
            System.out.println("RETAINED failed: " + e);
            e.printStackTrace(System.out);
            retained = -1;
        }
    }

    // ---- metrics ----
    static final long T0 = System.nanoTime();
    static long last = T0;
    static final List<String> PHASES = new ArrayList<>(); // rows of the report

    static long peak() {
        long s = 0;
        for (var p : ManagementFactory.getMemoryPoolMXBeans()) if (p.getType() == MemoryType.HEAP) s += p.getPeakUsage().getUsed();
        return s >> 20;
    }
    /** MB that are used now, garbage included */
    static long used() { return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() >> 20; }

    static void phase(String s) {
        long t = System.nanoTime();
        System.out.printf("PHASE %-32s %7.1fs  peak heap %5d MB%n", s, (t - last) / 1e9, peak());
        PHASES.add(String.format(Locale.ROOT, "| %s | %.1fs | %d MB |", s.strip(), (t - last) / 1e9, peak()));
        last = t;
    }

    // ---- report ----
    /** One reference of a path. inner when it is only a part of a collection or of a library, state is of the object it points to */
    record Hop(String text, String module, boolean inner, boolean suspect, String state) { }

    record Trace(String root, boolean rootSuspect, String rootState, List<Hop> hops, String leaked, String leakedId, String leakedModule) { }

    static String inBrackets(String s) { return s.isEmpty() ? "" : " [" + s + "]"; }
    static String note(String state, boolean suspect) { return state + (state.isEmpty() || !suspect ? "" : "  ") + (suspect ? "<== SUSPECT" : ""); }

    /** In a code block, module is null for the inside of a collection. FindLeaks only copies member classes, so it can't be local */
    record Line(String text, String module, String note) { }

    static final int MAX_IDS = 9; // a class with more shows none, there can be hundreds of chunks
    Map<String, Integer> leakedCount = Map.of();
    final Map<String, List<String>> leakedIds = new HashMap<>();
    List<Fix> fixList = List.of();
    boolean fixListComplete;
    long references;

    Hop hop(Ref r, boolean suspect, String state) { return new Hop(simple(name(r.holder)) + text(r), module(r), owner(r) == 0, suspect, state); }

    final Map<String, String> modules = new HashMap<>(); // by package

    /** Full name of a mod by its module, from the lines of the modules file that start with @. Each is only shown once */
    final Map<String, String> modNames = new HashMap<>();

    /**
     * Adds the full name of the mod the first time it is in a path, the id alone is often not enough to find the mod. It
     * goes right behind the version and a comma, the website reads the rest of the label
     */
    String withName(String module) {
        int at = module.indexOf('@'), end = module.indexOf(", ");
        if (at < 0 || end >= 0 && end < at) return module;
        var id = module.substring(0, at);
        var name = modNames.remove(id);
        if (name == null) return module;
        name = name.replaceAll("\u00a7.", "").replaceAll("[\\[\\]`\\s]+", " ").strip();
        if (name.isEmpty() || plain(name).equals(plain(id))) return module;
        return end < 0 ? module + ", " + name : module.substring(0, end) + ", " + name + module.substring(end);
    }

    private static String plain(String name) { return name.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", ""); }

    void readModules(Path file) throws IOException {
        for (var line : Files.readAllLines(file)) {
            int cut = line.indexOf('=');
            if (cut <= 0) continue;
            if (line.startsWith("@")) modNames.put(line.substring(1, cut), line.substring(cut + 1));
            else modules.put(line.substring(0, cut), line.substring(cut + 1));
        }
    }

    final Map<String, String> mixinFields = new HashMap<>(); // full.Name.field that a mixin added -> class of the mixin

    /** @param file lines of "full.Name.field=full.name.of.Mixin", with the names that the game runs with */
    void readMixins(Path file) throws IOException {
        for (var line : Files.readAllLines(file)) {
            int cut = line.indexOf('=');
            if (cut > 0) mixinFields.put(line.substring(0, cut), line.substring(cut + 1));
        }
    }

    /** The mixin that added the field, or null. Its raw name, a field of the game can have the same readable name */
    String mixinOf(Ref r) { return r.declared == null ? null : mixinFields.get(className(r.declared.id) + "." + rawString(r.nameId)); }

    /** The module of a class, or of the elements of an array. Empty when it is not known */
    String module(String cls) {
        int start = 0;
        while (start < cls.length() && cls.charAt(start) == '[') start++;
        if (start > 0 && start < cls.length() && cls.charAt(start) == 'L') start++;
        int end = cls.lastIndexOf('.');
        return end < start ? "" : shortModule(modules.getOrDefault(cls.substring(start, end), ""));
    }

    /**
     * Fields that a mixin added belong to the mod of the mixin, not to the one of the class. A field that is inherited from
     * a class of another mod has both, a fix is usually made for the one that declares it
     */
    String module(Ref r) {
        var mixin = mixinOf(r);
        if (mixin == null && (owner(r) != 2 || !inGame(className(r.declared.id)))) {
            var holder = module(name(r.holder));
            var declaring = owner(r) == 2 ? module(className(r.declared.id)) : "";
            return holder.isEmpty() || declaring.isEmpty() || declaring.equals(holder) ? holder : holder + ", field of " + declaring;
        }
        return mixinModule(mixin, string(r.nameId), module(className(r.declared.id)));
    }

    /** Without the mixin, the name of the field usually starts with the id of the mod: gtceu$orePlacer */
    String mixinModule(String mixin, String field, String target) {
        var mod = mixin == null ? "" : module(mixin);
        if (mod.isEmpty() && field.indexOf('$') > 0) {
            var prefix = field.substring(0, field.indexOf('$')) + "@";
            mod = modules.values().stream().filter(m -> m.startsWith(prefix)).findFirst().orElse("");
        }
        return (mod.isEmpty() ? "unknown mod" : mod) + ", mixin" + (target.isEmpty() ? "" : " in " + target);
    }

    String rootModule(String root) {
        // STATIC full.Name.field, or ROOT kind full.Name
        if (!root.startsWith("STATIC ")) return module(root.substring(root.lastIndexOf(' ') + 1));
        String field = root.substring(7), cls = field.substring(0, field.lastIndexOf('.')), mixin = mixinFields.get(field);
        return mixin == null ? module(cls) : mixinModule(mixin, field.substring(cls.length() + 1), module(cls));
    }

    /** All modules of Java have the version of Java */
    static String shortModule(String module) { return module.replaceFirst("^((?:java|jdk)\\..*)@.*", "$1"); }

    static final int TOP_CLASSES = 100;
    static final Pattern HISTOGRAM_ROW = Pattern.compile("\\s*\\d+:\\s+(\\d+)\\s+(\\d+)\\s+(\\S+)(?:\\s+\\((.+)\\))?\\s*");

    static String code(String s) { return "`" + s.replace("`", "'").replace("|", "\\|") + "`"; }

    static String plural(long n, String one, String many) { return String.format(Locale.ROOT, "%,d %s", n, n == 1 ? one : many); }

    static String plural(long n, String word) { return String.format(Locale.ROOT, "%,d %s%s", n, word, n == 1 ? "" : "s"); }

    static String size(long bytes) {
        return bytes < 100_000 ? String.format(Locale.ROOT, "%.1f\u00a0KB", bytes / 1e3) : String.format(Locale.ROOT, "%,.1f\u00a0MB", bytes / 1e6);
    }

    /**
     * The name of a class that the JVM made while the game runs, without its number and address: Foo$$Lambda$12/0x0123,
     * LambdaForm$MH/0x0123, $Proxy12 or GeneratedMethodAccessor12. Each lambda in the code has a class of its own
     */
    static String withoutNumber(String s) {
        if (s.indexOf('$') < 0 && !s.contains("Accessor")) return s;
        return s.replaceAll("\\$\\$Lambda[^.;\\s\\[]*", Matcher.quoteReplacement("$$Lambda")).replaceAll("[/+]0x[0-9a-f]+", "")
                .replaceAll("(\\$Proxy|\\bGenerated\\w*Accessor)\\d+", "$1");
    }

    /** Names of arrays as in Java, and generated classes without their number */
    static String readable(String s) {
        s = withoutNumber(s);
        int dims = 0;
        while (dims < s.length() && s.charAt(dims) == '[') dims++;
        // simple() leaves "Node;" of "[Ljava.util.HashMap$Node;", with the slot behind it in a path
        if (dims == 0) return s.replace(";[", "[").replace(";", "[]");
        var type = s.substring(dims);
        var name = type.startsWith("L") ? type.substring(1).replace(";", "") : switch (type) {
            case "B" -> "byte";
            case "C" -> "char";
            case "D" -> "double";
            case "F" -> "float";
            case "I" -> "int";
            case "J" -> "long";
            case "S" -> "short";
            case "Z" -> "boolean";
            default -> type;
        };
        return name + "[]".repeat(dims);
    }

    static String readableRoot(String root) {
        if (root.startsWith("STATIC ")) return "static " + readable(root.substring(7));
        int space = root.lastIndexOf(' ');
        return root.substring(5, space) + " root, " + readable(root.substring(space + 1));
    }

    /** YAML for programs that read the report, it has to be the first thing in the file */
    void frontMatter(PrintStream out, Map<String, String> info, int leaked) {
        out.println("---\nreport_type: alltheleaks");
        if (info.containsKey("Minecraft")) out.println("minecraft_version: " + yaml(info.get("Minecraft")));
        if (info.containsKey("AllTheLeaks")) out.println("alltheleaks_version: " + yaml(info.get("AllTheLeaks")));
        var modpack = modpack();
        if (!modpack.isEmpty()) out.println("modpack_name: " + yaml(modpack.get(0)) + (modpack.get(1).isEmpty() ? "" : "\nmodpack_version: " + yaml(modpack.get(1))));
        for (var loader : List.of("Forge", "NeoForge")) {
            if (!info.containsKey(loader)) continue;
            out.println("mod_loader: " + yaml(loader) + "\nmod_loader_version: " + yaml(info.get(loader)));
            break;
        }
        out.println("leaked_objects: " + leaked + "\nsuspects: " + fixList.size() + (retained < 0 ? "" : "\nretained_bytes: " + retained) + "\n---\n");
    }

    /** In quotes, or a version such as 1.20 would be a number */
    static String yaml(String s) {
        return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t") + '"';
    }

    /**
     * A code block with one reference in each line, and the module of its class behind it. Those inside of collections
     * share a line, they are never the cause
     */
    void trace(PrintStream out, Trace t) {
        var lines = new ArrayList<Line>();
        lines.add(new Line(readableRoot(t.root), rootModule(t.root), note(t.rootState, t.rootSuspect)));
        var inside = new ArrayList<String>();
        var state = ""; // of what the last one inside points to
        for (var hop : t.hops) {
            if (hop.inner && !hop.suspect) {
                inside.add(readable(hop.text));
                state = hop.state;
                continue;
            }
            if (!inside.isEmpty()) lines.add(new Line("     . " + String.join(" -> ", inside), null, state));
            inside.clear();
            lines.add(new Line("  -> " + readable(hop.text), hop.module, note(hop.state, hop.suspect)));
        }
        if (!inside.isEmpty()) lines.add(new Line("     . " + String.join(" -> ", inside), null, state));
        lines.add(new Line("  => " + readable(t.leaked) + " " + t.leakedId, t.leakedModule, "(leaked)"));
        int width = lines.stream().filter(line -> line.module != null).mapToInt(line -> line.text.length()).max().orElse(0);
        out.println("```text");
        for (var line : lines) {
            var module = line.module == null || line.module.isEmpty() ? "" : "[" + withName(line.module) + "]";
            var end = module + (module.isEmpty() || line.note.isEmpty() ? "" : "  ") + line.note;
            out.println(end.isEmpty() ? line.text : line.text + " ".repeat(Math.max(0, width - line.text.length()) + 3) + end);
        }
        out.println("```");
        out.println();
    }

    static String ids(List<String> ids) {
        return ids.size() > MAX_IDS ? "" : String.join(" ", ids.stream().map(HeapLeaks::code).toList());
    }

    void writeReport(PrintStream out, Map<String, String> info, Path histogram, Path previous, Path dominators) throws IOException {
        int leaked = leakedCount.values().stream().mapToInt(i -> i).sum();
        frontMatter(out, info, leaked);
        var modpack = modpack();
        if (!modpack.isEmpty()) {
            var rest = info;
            info = new LinkedHashMap<>();
            info.put("Modpack", cell(String.join(" ", modpack).strip()));
            info.putAll(rest);
        }
        out.println("# AllTheLeaks Report\n");
        if (!info.isEmpty()) {
            out.println("| " + String.join(" | ", info.keySet()) + " |");
            out.println("|" + " --- |".repeat(info.size()));
            out.println("| " + String.join(" | ", info.values()) + " |\n");
        }
        if (leaked == 0) out.println("**No leaked object was in the heap dump.**\n");
        else {
            var found = plural(leaked, "leaked object") + (leaked == 1 ? " is" : " are") + " still in memory";
            var kept = retained < 0 ? "" : (leaked == 1 ? " It keeps at least " : " They keep at least ") + size(retained) + " in memory.";
            if (!fixList.isEmpty()) out.println("**" + found + ", held through " + plural(fixList.size(), "suspect") + "." + kept + "**\n");
            else out.println("**" + found + ", " + (fixListComplete ? "but nothing holds " + (leaked == 1 ? "it" : "them") + " any more" : "what holds "
                    + (leaked == 1 ? "it" : "them") + " was not found") + "." + kept + "**\n");
        }
        if (!fixListComplete) out.println("> The search stopped at its limit, there can be more suspects. It goes further with more free memory. The HOLDER lines of process.log, next to this report, show more of what holds them.\n");

        var events = events();
        if (events != null) {
            out.println("## Events\n");
            if (events.isEmpty()) out.println("Nothing that AllTheLeaks counts had happened before the heap dump.\n");
            else {
                out.println("<details>\n<summary>What happened from the start of the game to the heap dump</summary>\n");
                out.println("| Event | Count |\n| --- | ---: |");
                events.forEach((event, count) -> out.println("| " + event + " | " + String.format(Locale.ROOT, "%,d", count) + " |"));
                out.println("\n</details>\n");
            }
        }

        if (leaked > 0) {
            out.println("## What leaked\n");
            boolean sizes = retained >= 0;
            out.println(sizes ? "| Count | Keeps in memory (at least)" + hover("Nothing is counted twice: what a level holds through a leaked chunk is only in the row of the chunk.") + " | Class | Objects |\n| ---: | ---: | --- | --- |" : "| Count | Class | Objects |\n| ---: | --- | --- |");
            leakedCount.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(e -> out.println("| " + e.getValue() + " | " + (sizes ? size(retainedBy.get(e.getKey())) + " | " : "") + code(readable(e.getKey())) + " | " + ids(leakedIds.get(e.getKey())) + " |"));
            out.println();
        }
        if (!fixList.isEmpty()) {
            out.println("## Suspects\n");
            int c = 0;
            for (var f : fixList) {
                out.println("### " + ++c + ". " + code(readable(f.text.startsWith("ROOT ") || f.text.startsWith("STATIC ") ? readableRoot(f.text) : f.text)) + "\n");
                trace(out, f.trace);
                // Not in the code block, programs read the path from that
                threadLocals.get(c - 1).forEach(line -> out.println("- " + line));
                if (!threadLocals.get(c - 1).isEmpty()) out.println();
            }
            if (fixListComplete) out.println("Checked in this heap dump: without " + (fixList.size() == 1 ? "this reference" : "these references") + " nothing holds the leaked objects.\n");
        }
        out.println("## About the analysis\n");
        out.println("<details>\n<summary>" + String.format(Locale.ROOT, "%.1fs", (System.nanoTime() - T0) / 1e9) + " for a heap dump of " + String.format(Locale.ROOT, "%.1f GB", d.size / 1e9) + "</summary>\n");
        out.println(plural(n, "object") + ", " + plural(references, "reference") + ", " + plural(rootObj.n, "root") + ", " + String.format(Locale.ROOT, "%,d classes", classes.size()) + ".\n");
        out.println("| Step | Time | Peak memory |\n| --- | ---: | ---: |");
        PHASES.forEach(out::println);
        out.println("\n</details>\n");
        if (dominators != null && Files.exists(dominators)) Dominators.include(out, dominators);
        if (histogram != null && Files.exists(histogram)) writeHistogram(out, Files.readAllLines(histogram),
                previous != null && Files.exists(previous) ? Files.readAllLines(previous) : null, previous == null ? "" : previous.toAbsolutePath().getParent().getFileName().toString());
    }

    /** A mark that shows an explanation when the mouse is over it, on the web page of the reports. It has a space in front */
    static String hover(String text) {
        return " <abbr title=\"" + text.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;") + "\">\u24d8</abbr>";
    }

    static final int TOP_GROWTH = 20, TOP_RETAINED = 20;

    /** Lines of a class histogram. Classes with the same name share one: those of other class loaders and generated ones */
    record Row(String name, String module, int classes, long instances, long bytes) {
        String key() { return name + " " + module; }

        Row plus(Row o) { return new Row(name, module, classes + o.classes, instances + o.instances, bytes + o.bytes); }
    }

    /** The biggest first */
    static List<Row> histogramRows(List<String> lines) {
        var rows = new LinkedHashMap<String, Row>();
        for (var line : lines) {
            var m = HISTOGRAM_ROW.matcher(line);
            if (!m.matches()) continue;
            var row = new Row(withoutNumber(m.group(3)), m.group(4) == null ? "" : m.group(4), 1, Long.parseLong(m.group(1)), Long.parseLong(m.group(2)));
            rows.merge(row.key(), row, Row::plus);
        }
        return rows.values().stream().sorted(Comparator.comparingLong(Row::bytes).reversed()).toList();
    }

    static String sizeChange(long bytes) { return bytes == 0 ? "" : (bytes > 0 ? "+" : "-") + size(Math.abs(bytes)); }

    static String countChange(long count) { return count == 0 ? "" : String.format(Locale.ROOT, "%+,d", count); }

    static void histogramTable(PrintStream out, List<Row> rows, Map<String, Row> old) {
        boolean diff = !old.isEmpty();
        out.println(diff ? "| # | Size | Change | Instances | Change | Class | Module |\n| ---: | ---: | ---: | ---: | ---: | --- | --- |"
                : "| # | Size | Instances | Class | Module |\n| ---: | ---: | ---: | --- | --- |");
        int i = 0;
        for (var row : rows) {
            var last = old.get(row.key());
            var size = size(row.bytes) + (!diff ? "" : " | " + (last == null ? "new" : sizeChange(row.bytes - last.bytes)));
            var count = String.format(Locale.ROOT, "%,d", row.instances) + (!diff ? "" : " | " + (last == null ? "new" : countChange(row.instances - last.instances)));
            out.println("| " + ++i + " | " + size + " | " + count + " | " + code(readable(row.name)) + (row.classes == 1 ? "" : String.format(Locale.ROOT, " (%,d classes)", row.classes))
                    + " | " + (row.module.isEmpty() ? "" : code(shortModule(row.module))) + " |");
        }
        out.println("\n</details>\n");
    }

    /** @param before lines of the histogram to compare with, or null. compared is the name of its folder */
    static void writeHistogram(PrintStream out, List<String> lines, List<String> before, String compared) {
        var rows = histogramRows(lines);
        if (rows.isEmpty()) return;
        out.println("## Histogram\n");
        var old = new HashMap<String, Row>();
        if (before != null) for (var row : histogramRows(before)) old.put(row.key(), row);
        long bytes = rows.stream().mapToLong(Row::bytes).sum(), instances = rows.stream().mapToLong(Row::instances).sum();
        var change = "";
        if (!old.isEmpty()) {
            long bytesChange = bytes - old.values().stream().mapToLong(Row::bytes).sum();
            change = " (" + (bytesChange == 0 ? "no change" : sizeChange(bytesChange)) + ")";
            var growth = new HashMap<Row, Long>();
            for (var row : rows) {
                // Gaps that the garbage collector left, they are not objects
                if (row.name.contains("jdk.internal.vm.Filler")) continue;
                var last = old.get(row.key());
                long grown = row.bytes - (last == null ? 0 : last.bytes);
                if (grown > 0) growth.put(row, grown);
            }
            var grew = growth.entrySet().stream().sorted(Map.Entry.<Row, Long>comparingByValue().reversed()).limit(TOP_GROWTH).map(Map.Entry::getKey).toList();
            out.println("### What grew the most\n");
            out.println("Compared with " + code(compared) + ", the check before this one in the same session.\n");
            if (grew.isEmpty()) out.println("No class uses more memory than before.\n");
            else {
                out.println("<details>\n<summary>" + (grew.size() == 1 ? "1 class" : grew.size() + " classes") + "</summary>\n");
                histogramTable(out, grew, old);
            }
        }
        int top = Math.min(TOP_CLASSES, rows.size());
        out.println("### Top " + top + " classes by memory" + hover("The size is only of the objects themselves, not of what they hold."
                + (old.isEmpty() ? "" : " The changes are since " + compared + ".")) + "\n");
        out.println("<details>\n<summary>Of " + String.format(Locale.ROOT, "%,d", rows.stream().mapToInt(Row::classes).sum()) + " classes, which use " + size(bytes)
                + change + " with " + plural(instances, "instance") + "</summary>\n");
        histogramTable(out, rows.subList(0, top), old);
    }

    /** index, fix list and holders in one go, written to a Markdown file */
    static void report(String[] a) throws Exception {
        Path dump = Path.of(a[1]), dir = Path.of(a[2]);
        int threads = Math.min(4, Runtime.getRuntime().availableProcessors());
        boolean delete = false;
        Path names = null, histogram = null, previous = null, modules = null, mixins = null, dominators = null;
        var info = new LinkedHashMap<String, String>();
        for (int i = 4; i < a.length; i++) switch (a[i]) {
            case "--threads" -> threads = Integer.parseInt(a[++i]);
            case "--delete" -> delete = true;
            case "--names" -> names = Path.of(a[++i]);
            case "--histogram" -> histogram = Path.of(a[++i]);
            case "--previous" -> previous = Path.of(a[++i]);
            case "--modules" -> modules = Path.of(a[++i]);
            case "--dominators" -> dominators = Path.of(a[++i]);
            case "--mixins" -> mixins = Path.of(a[++i]);
            case "--info" -> {
                var pair = a[++i].split("=", 2);
                info.put(pair[0], pair[1]);
            }
            default -> throw new IllegalArgumentException(a[i]);
        }
        HeapLeaks x = null;
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        try {
            x = new HeapLeaks(dump, dir);
            if (names != null) x.readNames(names);
            if (modules != null) x.readModules(modules);
            if (mixins != null) x.readMixins(mixins);
            // dominators may have made it already, and the queries load it
            if (!Files.exists(dir.resolve("meta"))) x.index(threads);
            x.query(null, List.of(), true, 0, 60);
            x.query(null, List.of(), false, 0, 60);
            x.tryRetained(threads);
            try (var out = new PrintStream(new BufferedOutputStream(Files.newOutputStream(Path.of(a[3]))), false, StandardCharsets.UTF_8)) {
                x.writeReport(out, info, histogram, previous, dominators);
            }
            System.out.printf("DONE in %.1fs%n", (System.nanoTime() - T0) / 1e9);
        } finally {
            if (x != null) x.close();
            if (delete) { delete(dir); Files.deleteIfExists(dump); }
        }
    }

    /** Names of the class files that the analyzer needs to run in another process */
    public static List<String> classFiles() {
        var files = new ArrayList<String>();
        for (var c : List.of(HeapLeaks.class, Dominators.class)) {
            files.add(c.getSimpleName() + ".class");
            for (var member : c.getDeclaredClasses()) files.add(c.getSimpleName() + "$" + member.getSimpleName() + ".class");
        }
        return files;
    }

    public static void main(String[] a) throws Exception {
        if (a.length == 2 && a[0].equals("names")) {
            System.out.println(SrgNames.bake(Path.of(a[1])) + " names written to " + a[1]);
            return;
        }
        if (a.length > 0 && a[0].equals("dominators")) { Dominators.main(a); return; }
        if (a.length < 3) { System.err.println(Dominators.USAGE + "\n\nnames mapping.txt, or index|query dump.hprof indexDir [--class full.Name] [--ignore reference]... [--fix-list] [--retained] [--max-nodes N] [--max-roots N] [--names mapping.txt]"); System.exit(2); }
        if (a[0].equals("report")) { report(a); return; }
        String cls = null;
        int nodes = 0, roots = 60; // 0: as many as fit in the memory
        var ignored = new ArrayList<String>();
        boolean fixList = false, sizes = false;
        Path names = null;
        for (int i = 3; i < a.length; i++) switch (a[i]) {
            case "--class" -> cls = a[++i];
            case "--ignore" -> ignored.add(a[++i]);
            case "--fix-list" -> fixList = true;
            case "--retained" -> sizes = true;
            case "--max-nodes" -> nodes = Integer.parseInt(a[++i]);
            case "--max-roots" -> roots = Integer.parseInt(a[++i]);
            case "--names" -> names = Path.of(a[++i]);
            default -> throw new IllegalArgumentException(a[i]);
        }
        var x = new HeapLeaks(Path.of(a[1]), Path.of(a[2]));
        if (names != null) x.readNames(names);
        if (a[0].equals("index")) x.index(Math.min(4, Runtime.getRuntime().availableProcessors()));
        else if (a[0].equals("query")) {
            x.query(cls, ignored, fixList, nodes, roots);
            if (sizes) x.retained(Math.min(4, Runtime.getRuntime().availableProcessors()));
        }
        else throw new IllegalArgumentException(a[0]);
        System.out.printf("TOTAL %.1fs, max heap allowed %d MB%n", (System.nanoTime() - T0) / 1e9, Runtime.getRuntime().maxMemory() >> 20);
    }
}

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AbstractInsnNode
import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.TypeInsnNode
import org.objectweb.asm.tree.VarInsnNode
import java.util.zip.ZipFile

// Writes fixes.json, the fields that the fixes clear and the version of AllTheLeaks that has each fix. The viewer of the
// reports of /atl find_leaks reads it from GitHub, to show which suspects have a fix. The jar task updates it, and the
// publish workflow fills in the version. When a fix gets better for a field that it already had, set its version to null.
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.ow2.asm:asm-tree:9.9")
    }
}

abstract class GenerateFixes : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val classes: ConfigurableFileCollection

    @get:Classpath
    abstract val libraries: ConfigurableFileCollection

    @get:Input
    abstract val minecraft: Property<String>

    /** The version that is being published, for the fixes that were in none before */
    @get:Input
    @get:Optional
    abstract val released: Property<String>

    /** Also read, what was released with an earlier version stays */
    @get:Internal
    abstract val output: RegularFileProperty

    @get:OutputFile
    abstract val unmatched: RegularFileProperty

    private val parsed = HashMap<String, ClassNode?>()
    private val entries = HashMap<String, ZipFile>()

    @TaskAction
    fun generate() {
        val zips = libraries.files.filter { it.name.endsWith(".jar") && it.exists() }.map { ZipFile(it) }
        try {
            zips.forEach { zip -> zip.stream().forEach { entries.putIfAbsent(it.name, zip) } }
            val ours = classes.asFileTree.matching { include("$OURS**/*.class") }.map { read(it.readBytes()) }.associateBy { it.name }
            checkRanges(ours.values)
            val before = previous()
            val unknown = ArrayList<String>()
            val fixes = ours.values.filter { it.name.startsWith("${OURS}leaks/") }.sortedBy { it.name }.mapNotNull { node ->
                val issue = node.visibleAnnotations.orEmpty().find { it.desc == "L${OURS}annotation/Issue;" } ?: return@mapNotNull null
                if (issue.value("solved") == true || issue.value("devOnly") == true) return@mapNotNull null
                val id = node.name.removePrefix("${OURS}leaks/").replace("/mods/", "/")
                val mixins = (issue.value("mixins") as List<*>?).orEmpty().mapNotNull { ours["${OURS}mixin/core/" + "$it".replace('.', '/')] }
                val suspects = suspects(id, issue, node, ours.values.filter { it.name.startsWith(node.name + "$") } + mixins, ours)
                if (suspects.isEmpty()) {
                    unknown += id
                    return@mapNotNull null
                }
                linkedMapOf<String, Any?>("id" to id, "modId" to issue.value("modId"), "suspects" to suspects.associateWith { (before[id]?.suspects?.get(it)) ?: released.orNull },
                    "releases" to releases(before[id]?.releases, issue.value("versionRange") as String))
                    // The mod releases it by itself, we only do it before checking for leaks
                    .also { if (issue.value("onLeakCheck") == true) it["onLeakCheck"] = true }
                    .also { fix -> through(id, issue)?.let { fix["through"] = it } }
            }
            if (fixes.isEmpty()) throw GradleException("No fix was found in ${classes.files}")
            output.get().asFile.writeText("{\"minecraft\": ${JsonOutput.toJson(minecraft.get())}, \"fixes\": [\n" +
                    fixes.joinToString(",\n") { JsonOutput.toJson(it) } + "\n]}\n")
            unmatched.get().asFile.writeText(unknown.joinToString("\n", postfix = "\n"))
            logger.info("${fixes.size} fixes with ${fixes.sumOf { (it["suspects"] as Map<*, *>).size }} suspects, ${unknown.size} without: see ${unmatched.get()}")
        } finally {
            zips.forEach { it.close() }
        }
    }

    /** What was written before: the version that has each field and each version range */
    private data class Known(val suspects: Map<String, String?>, val releases: List<Map<String, String?>>)

    @Suppress("UNCHECKED_CAST")
    private fun previous(): Map<String, Known> {
        val file = output.get().asFile
        if (!file.exists()) return emptyMap()
        val fixes = (JsonSlurper().parse(file) as Map<String, Any>)["fixes"] as List<Map<String, Any>>
        return fixes.associate { it["id"] as String to Known(it["suspects"] as Map<String, String?>, it["releases"] as List<Map<String, String?>>) }
    }

    /** One for each version range that was released, the last one has no version until the next release */
    /** Maven takes a version without brackets as a recommendation, which any version matches */
    private fun checkRanges(ours: Collection<ClassNode>) {
        val bare = ours.flatMap { node ->
            val issue = node.visibleAnnotations.orEmpty().find { it.desc == "L${OURS}annotation/Issue;" } ?: return@flatMap emptyList()
            (listOf(issue.value("versionRange")) + (issue.value("extraModDepVersions") as List<*>?).orEmpty())
                .filter { "$it" != "*" && "$it".first() !in "[(" }.map { "${node.name.removePrefix(OURS)}: \"$it\"" }
        }
        if (bare.isNotEmpty()) throw GradleException("Use \"*\" or a range like \"[1.0.0]\", these match every version: $bare")
    }

    private fun releases(before: List<Map<String, String?>>?, range: String): List<Map<String, String?>> {
        val old = before.orEmpty().filter { it["since"] != null }
        val current = old.lastOrNull()
        if (current != null && current["versions"] == range) return old
        return old + linkedMapOf("versions" to range, "since" to released.orNull)
    }

    /** A mod id or a class, which is only useful when it exists */
    private fun through(id: String, issue: AnnotationNode): String? {
        val through = (issue.value("through") as String?)?.ifEmpty { null } ?: return null
        if ('.' in through && find(through.replace('.', '/')) == null) throw GradleException("\"$through\" of $id does not exist")
        return through
    }

    private fun suspects(id: String, issue: AnnotationNode, node: ClassNode, others: List<ClassNode>, ours: Map<String, ClassNode>): List<String> {
        val found = LinkedHashSet<String>()
        // Written by hand, so a mistake must not go unnoticed
        for (name in (issue.value("suspects") as List<*>?).orEmpty()) {
            val (owner, field) = "$name".split('#').takeIf { it.size == 2 } ?: throw GradleException("\"$name\" of $id is not like com.example.Class#field")
            // Like in the reports, com.example.Class$$Lambda#arg$1. Only the class around the lambda can be checked
            val lambda = owner.takeIf { it.endsWith(LAMBDA) && find(it.removeSuffix(LAMBDA).replace('.', '/')) != null }
            found += lambda?.let { "$it.$field" } ?: declared(owner.replace('.', '/'), field) ?: throw GradleException("\"$name\" of $id does not exist")
        }
        val all = listOf(node) + others
        val known = all.flatMap { mentioned(it) }.toSet()
        for (match in DESCRIBED.findAll(issue.value("description") as String? ?: "")) {
            val (simple, field) = match.destructured
            // The version of the mod that we compile with can be without it, and other mods add fields to Minecraft
            val named = known.filter { it.endsWith("/$simple") || it.endsWith("$$simple") }
                .filter { name -> find(name)?.methods.orEmpty().none { it.name == field } }
            // More than one class can have the name
            found += named.mapNotNull { declared(it, field) }.ifEmpty { named.map { it.replace('/', '.') + "." + field } }
        }
        // Many fixes also set something of Minecraft that does not leak, that has to be in the description
        val vanilla = issue.value("modId") == "minecraft"
        found += handles(node).values.filter { it.isStatic }.mapNotNull { declared(it.owner, it.field) }
        for (each in all) written(each, node, ours).filter { (owner, _) -> vanilla || VANILLA.none { owner.startsWith(it) } }
            .mapNotNullTo(found) { (owner, field) -> declared(owner, field) }
        return found.sorted()
    }

    /** The fields of others that our code sets or empties: directly, with @Shadow or an @Accessor, and with a VarHandle */
    private fun written(node: ClassNode, issue: ClassNode, ours: Map<String, ClassNode>): List<Pair<String, String>> {
        val targets = targets(node)
        val shadows = node.fields.filter { field -> field.visibleAnnotations.orEmpty().any { it.desc == SHADOW } }.map { it.name }.toSet()
        val handles = handles(issue)
        val result = ArrayList<Pair<String, String>>()
        for (method in node.methods) for (insn in method.instructions) {
            val field = when {
                insn is FieldInsnNode && (insn.opcode == Opcodes.PUTFIELD || insn.opcode == Opcodes.PUTSTATIC) -> insn
                insn is MethodInsnNode && insn.name in EMPTIES -> emptied(insn)
                else -> null
            }
            // A number or a boolean holds nothing
            if (field != null && Type.getType(field.desc).sort >= Type.ARRAY) {
                if (field.owner == node.name) {
                    if (field.name in shadows) targets.forEach { result += it to field.name }
                } else if (!field.owner.startsWith(OURS)) result += field.owner to field.name
            }
            when {
                insn is MethodInsnNode && insn.owner == "java/lang/invoke/VarHandle" && insn.name.startsWith("set") ->
                    handles[handleOf(insn)]?.let { result += it.owner to it.field }
                insn is MethodInsnNode && insn.owner.startsWith("${OURS}mixin/") -> {
                    val accessor = ours[insn.owner] ?: continue
                    val called = accessor.methods.find { it.name == insn.name && it.desc == insn.desc && it.desc.endsWith(")V") } ?: continue
                    val target = called.visibleAnnotations.orEmpty().find { it.desc == ACCESSOR }?.value("value") as String? ?: continue
                    targets(accessor).forEach { result += it to target }
                }
            }
        }
        return result
    }

    /** The field with the collection that a call empties, when it comes from a field right before the arguments */
    private fun emptied(call: MethodInsnNode): FieldInsnNode? {
        var insn = call.previous
        // The arguments are at most a lambda or a method call with what they need
        repeat(if (call.desc.startsWith("()")) 2 else 8) {
            val field = insn as? FieldInsnNode
            if (field != null && (field.opcode == Opcodes.GETFIELD || field.opcode == Opcodes.GETSTATIC)
                && COLLECTIONS.any { field.desc.startsWith(it) }) return field
            insn = insn?.previous
        }
        return null
    }

    private data class Handle(val owner: String, val field: String, val isStatic: Boolean)

    /** The VarHandles that an issue keeps, because it uses them, and the field that each one is for */
    private fun handles(issue: ClassNode): Map<String, Handle> {
        val result = HashMap<String, Handle>()
        val loading = issue.methods.find { it.name == "<clinit>" } ?: return result
        for (insn in loading.instructions) {
            if (insn !is FieldInsnNode || insn.opcode != Opcodes.PUTSTATIC || insn.owner != issue.name) continue
            val call = insn.previous as? MethodInsnNode ?: continue
            if (call.owner != HELPER || call.name != "getFieldFromClass") continue
            var name = call.previous
            while (name != null && (name as? LdcInsnNode)?.cst !is String) name = name.previous
            val owner = classOf(name?.previous) ?: continue
            result[insn.name] = Handle(owner, (name as LdcInsnNode).cst as String, call.previous.opcode == Opcodes.ICONST_1)
        }
        return result
    }

    /** The class that an instruction puts on the stack, also when it is in a variable */
    private fun classOf(insn: AbstractInsnNode?): String? = when {
        insn is LdcInsnNode && insn.cst is Type -> (insn.cst as Type).internalName
        insn is VarInsnNode && insn.opcode == Opcodes.ALOAD -> {
            var store = insn.previous
            while (store != null && !(store is VarInsnNode && store.opcode == Opcodes.ASTORE && store.`var` == insn.`var`)) store = store.previous
            classOf(store?.previous)
        }
        insn is MethodInsnNode && insn.owner == HELPER && insn.name == "getClass" ->
            ((insn.previous as? LdcInsnNode)?.cst as? String)?.replace('.', '/')
        else -> null
    }

    /** The VarHandle of a call, which was put on the stack before its arguments. They can come from other VarHandles */
    private fun handleOf(call: MethodInsnNode): String? {
        var open = 1
        var insn = call.previous
        while (insn != null) {
            if (insn is MethodInsnNode && insn.owner == "java/lang/invoke/VarHandle") open++
            if (insn is FieldInsnNode && insn.opcode == Opcodes.GETSTATIC && insn.desc == "Ljava/lang/invoke/VarHandle;" && --open == 0) return insn.name
            insn = insn.previous
        }
        return null
    }

    private fun targets(node: ClassNode): List<String> {
        val mixin = (node.invisibleAnnotations.orEmpty() + node.visibleAnnotations.orEmpty()).find { it.desc == MIXIN } ?: return emptyList()
        return (mixin.value("value") as List<*>?).orEmpty().map { (it as Type).internalName } +
                (mixin.value("targets") as List<*>?).orEmpty().map { "$it".replace('.', '/') }
    }

    /** The classes that a class uses, to find the full name of those in the description */
    private fun mentioned(node: ClassNode): Set<String> {
        val result = HashSet(targets(node))
        val add = { type: Type -> if (type.sort == Type.OBJECT) result += type.internalName }
        node.fields.forEach { add(Type.getType(it.desc)) }
        for (method in node.methods) {
            Type.getArgumentTypes(method.desc).forEach(add)
            for (insn in method.instructions) when (insn) {
                is FieldInsnNode -> { result += insn.owner; add(Type.getType(insn.desc)) }
                is MethodInsnNode -> { result += insn.owner; add(Type.getReturnType(insn.desc)); Type.getArgumentTypes(insn.desc).forEach(add) }
                is TypeInsnNode -> result += insn.desc
                is LdcInsnNode -> when (val constant = insn.cst) {
                    is Type -> add(constant)
                    is String -> if (CLASS_NAME.matches(constant)) result += constant.replace('.', '/')
                }
            }
        }
        return result
    }

    /** The field with the class that declares it, like in the reports. Null when it does not exist */
    private fun declared(owner: String, field: String): String? {
        var name: String? = owner
        while (name != null) {
            val node = find(name) ?: return null
            if (node.fields.any { it.name == field }) return name.replace('/', '.') + "." + field
            name = node.superName
        }
        return null
    }

    private fun find(name: String) = parsed.getOrPut(name) {
        entries["$name.class"]?.let { zip -> read(zip.getInputStream(zip.getEntry("$name.class")).readBytes()) }
    }

    private fun read(bytes: ByteArray) = ClassNode().also { ClassReader(bytes).accept(it, ClassReader.SKIP_DEBUG) }

    private fun AnnotationNode.value(name: String): Any? = values.orEmpty().chunked(2).find { it[0] == name }?.get(1)

    private companion object {
        const val OURS = "dev/uncandango/alltheleaks/"
        const val HELPER = OURS + "utils/ReflectionHelper"
        const val MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;"
        const val SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;"
        const val ACCESSOR = "Lorg/spongepowered/asm/mixin/gen/Accessor;"
        const val LAMBDA = "\$\$Lambda"
        val EMPTIES = setOf("clear", "remove", "removeIf", "removeAll", "retainAll", "invalidateAll", "invalidate")
        val COLLECTIONS = listOf("Ljava/util/", "Lit/unimi/dsi/fastutil/", "Lcom/google/common/c")
        val VANILLA = listOf("java/", "net/minecraft/", "net/neoforged/", "net/minecraftforge/", "com/mojang/")
        // `Class#field`, a method has parentheses
        val DESCRIBED = Regex("""`([\w$]+)#([\w$]+)`""")
        val CLASS_NAME = Regex("""[a-z]\w*(\.\w+)*\.[A-Z][\w$]*""")
    }
}

val main = project.extensions.getByType<SourceSetContainer>().named("main")
val generateFixes = tasks.register<GenerateFixes>("generateFixes") {
    group = "documentation"
    description = "Writes the fields that the fixes clear to fixes.json, for the viewer of the reports"
    classes.from(main.map { it.output.classesDirs })
    libraries.from(main.map { it.compileClasspath })
    minecraft = project.name
    released = providers.gradleProperty("releasedVersion")
    output = layout.projectDirectory.file("fixes.json")
    unmatched = layout.buildDirectory.file("fixes-unmatched.txt")
    // The file is also edited by hand or by a merge
    outputs.upToDateWhen { false }
}
tasks.named("jar") { dependsOn(generateFixes) }

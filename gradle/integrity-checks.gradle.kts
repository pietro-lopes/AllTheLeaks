import org.objectweb.asm.ClassReader
import org.objectweb.asm.Handle
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AbstractInsnNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.TypeInsnNode
import java.util.zip.ZipFile

// Every class, method and field of another mod that the leaks package uses must be proven to exist when the issue is
// loaded, in its static block or constructor. A mod that renames one of them then only disables that issue, instead of
// crashing the game later. The jar is not built without it. What Minecraft and the loader declare is left out.
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.ow2.asm:asm-tree:9.9")
    }
}

abstract class CheckLeakIntegrity : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val classes: ConfigurableFileCollection

    @get:Classpath
    abstract val libraries: ConfigurableFileCollection

    @get:OutputFile
    abstract val output: RegularFileProperty

    /** What an instruction uses. Without a name it is only the class, a field has a descriptor without parentheses */
    private data class Use(val owner: String, val name: String = "", val desc: String = "") {
        override fun toString() = Type.getObjectType(owner).className + if (name.isEmpty()) "" else "#$name $desc"
    }

    @TaskAction
    fun check() {
        val zips = libraries.files.filter { it.name.endsWith(".jar") && it.exists() }.map { ZipFile(it) }
        try {
            val entries = HashMap<String, ZipFile>()
            zips.forEach { zip -> zip.stream().forEach { entries.putIfAbsent(it.name, zip) } }
            val parsed = HashMap<String, ClassNode?>()
            val find = { name: String ->
                parsed.getOrPut(name) {
                    entries["$name.class"]?.let { zip -> read(zip.getInputStream(zip.getEntry("$name.class")).readBytes()) }
                }
            }
            val issues = classes.asFileTree.matching { include("${OURS}leaks/**/*.class") }
                .map { read(it.readBytes()) }.groupBy { it.name.substringBefore('$') }
            if (issues.isEmpty()) throw GradleException("No class was found in ${classes.files}")

            val problems = issues.toSortedMap().mapNotNull { (name, nodes) ->
                val unproven = unproven(name, nodes, find)
                if (unproven.isEmpty()) null else "$name\n" + unproven.joinToString("\n") { "    $it" }
            }
            if (problems.isNotEmpty()) {
                throw GradleException("These are used without a proof that they exist. Look them up with " +
                        "ReflectionHelper in the static block of the class:\n" + problems.joinToString("\n"))
            }
            output.get().asFile.writeText("${issues.size} classes\n")
        } finally {
            zips.forEach { it.close() }
        }
    }

    private fun read(bytes: ByteArray) = ClassNode().also { ClassReader(bytes).accept(it, ClassReader.SKIP_DEBUG) }

    private fun unproven(name: String, nodes: List<ClassNode>, find: (String) -> ClassNode?): List<Use> {
        val proven = HashSet<Use>()
        val used = LinkedHashSet<Use>()
        for (node in nodes) for (method in node.methods) {
            // These run when the issue is loaded, a problem in there only disables it
            val loading = node.name == name && method.name in setOf("<clinit>", "<init>")
            for (insn in method.instructions) {
                if ((loading || method.name == "<clinit>") && insn is MethodInsnNode && insn.owner == HELPER)
                    proven += lookedUp(insn)
                for (use in uses(insn)) {
                    if (isLibrary(use.owner)) continue
                    // A lambda or method reference runs later
                    val target = if (loading && insn !is InvokeDynamicInsnNode) proven else used
                    target += Use(use.owner)
                    if (use.name.isNotEmpty() && !isInherited(use, find)) target += use
                }
            }
        }
        proven += proven.map { Use(it.owner) }
        val missing = used - proven
        // A missing member already names its class
        return missing.filter { it.name.isNotEmpty() || missing.none { other -> other.name.isNotEmpty() && other.owner == it.owner } }
    }

    private fun uses(insn: AbstractInsnNode): List<Use> = when (insn) {
        is MethodInsnNode -> if (insn.owner.startsWith("[")) listOf(Use(element(insn.owner))) else listOf(Use(insn.owner, insn.name, insn.desc))
        is FieldInsnNode -> listOf(Use(insn.owner, insn.name, insn.desc))
        is TypeInsnNode -> listOf(Use(element(insn.desc)))
        is LdcInsnNode -> (insn.cst as? Type)?.takeIf { it.sort == Type.OBJECT || it.sort == Type.ARRAY }
            ?.let { listOf(Use(element(it.internalName))) }.orEmpty()
        is InvokeDynamicInsnNode -> insn.bsmArgs.filterIsInstance<Handle>().map { Use(it.owner, it.name, it.desc) }
        else -> emptyList()
    }

    /** What a call of ReflectionHelper looks up, from the constants before it */
    private fun lookedUp(call: MethodInsnNode): List<Use> {
        val types = ArrayDeque<Type>()
        var member: String? = null
        var insn = call.previous
        while (insn != null && !(insn is MethodInsnNode && insn.owner == HELPER && insn.name != "getClass")) {
            val constant = (insn as? LdcInsnNode)?.cst
            when {
                insn is FieldInsnNode && insn.name == "TYPE" -> types.addFirst(PRIMITIVES.getValue(insn.owner))
                constant is Type -> types.addFirst(constant)
                constant is String && call.name == "getClass" -> return listOf(Use(constant.replace('.', '/')))
                constant is String && member == null -> member = constant
            }
            // The class is right before the name of the member
            if (member != null && constant is Type) break
            if (insn is MethodInsnNode && insn.owner == HELPER && insn.name == "getClass") {
                val hidden = (insn.previous as? LdcInsnNode)?.cst as? String ?: break
                types.addFirst(Type.getObjectType(hidden.replace('.', '/')))
                break
            }
            insn = insn.previous
        }
        val owner = types.firstOrNull()?.takeIf { it.sort == Type.OBJECT }?.internalName ?: return emptyList()
        val rest = types.drop(1)
        val classes = types.filter { it.sort >= Type.ARRAY }.map { Use(element(it.internalName)) }
        return classes + when (call.name) {
            "getFieldFromClass" -> listOfNotNull(rest.singleOrNull()?.let { Use(owner, member!!, it.descriptor) })
            "getMethodFromClass" -> if (rest.isEmpty()) emptyList()
            else listOf(Use(owner, member!!, Type.getMethodDescriptor(rest.first(), *rest.drop(1).toTypedArray())))
            "getConstructorFromClass" -> listOf(Use(owner, "<init>", Type.getMethodDescriptor(Type.VOID_TYPE, *rest.toTypedArray())))
            else -> emptyList()
        }
    }

    /** Whether Minecraft, the loader or Java declares it, also when a class of the mod overrides it */
    private fun isInherited(use: Use, find: (String) -> ClassNode?): Boolean {
        val open = ArrayDeque(listOf(use.owner))
        val seen = HashSet<String>()
        while (open.isNotEmpty()) {
            val name = open.removeFirst()
            if (!seen.add(name)) continue
            if (name.startsWith("java/")) {
                val methods = runCatching { Class.forName(name.replace('/', '.')).methods }.getOrNull() ?: continue
                if (methods.any { it.name == use.name && Type.getMethodDescriptor(it) == use.desc }) return true
                continue
            }
            val node = find(name) ?: continue
            if (isLibrary(name) && (node.methods.any { it.name == use.name && it.desc == use.desc }
                        || node.fields.any { it.name == use.name && it.desc == use.desc })) return true
            node.superName?.let { open += it }
            open += node.interfaces
        }
        return false
    }

    private fun element(name: String): String {
        if (!name.startsWith("[")) return name
        val type = Type.getObjectType(name).elementType
        return if (type.sort == Type.OBJECT) type.internalName else "java/lang/Object"
    }

    private fun isLibrary(name: String) = LIBRARIES.any { name.startsWith(it) }

    private companion object {
        const val OURS = "dev/uncandango/alltheleaks/"
        const val HELPER = OURS + "utils/ReflectionHelper"
        val PRIMITIVES = mapOf("Void" to Type.VOID_TYPE, "Boolean" to Type.BOOLEAN_TYPE, "Character" to Type.CHAR_TYPE,
            "Byte" to Type.BYTE_TYPE, "Short" to Type.SHORT_TYPE, "Integer" to Type.INT_TYPE, "Long" to Type.LONG_TYPE,
            "Float" to Type.FLOAT_TYPE, "Double" to Type.DOUBLE_TYPE).mapKeys { "java/lang/${it.key}" }
        // Java, Minecraft, the loader and the libraries that come with them
        val LIBRARIES = listOf(OURS, "java/", "javax/", "jdk/", "sun/", "net/minecraft/", "net/minecraftforge/",
            "net/neoforged/", "cpw/mods/", "com/mojang/", "com/google/common/", "com/google/gson/", "it/unimi/dsi/",
            "org/joml/", "org/lwjgl/", "org/slf4j/", "org/apache/", "org/jetbrains/", "org/objectweb/",
            "org/spongepowered/", "com/llamalad7/", "io/netty/")
    }
}

val main = project.extensions.getByType<SourceSetContainer>().named("main")
val checkLeakIntegrity = tasks.register<CheckLeakIntegrity>("checkLeakIntegrity") {
    group = "verification"
    description = "Checks that the leaks package proves that what it uses of other mods exists"
    classes.from(main.map { it.output.classesDirs })
    libraries.from(main.map { it.compileClasspath })
    output = layout.buildDirectory.file("checkLeakIntegrity.txt")
}
tasks.named("jar") { dependsOn(checkLeakIntegrity) }
tasks.named("check") { dependsOn(checkLeakIntegrity) }

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

val Project.mod: ModData get() = ModData(this)
fun Project.prop(key: String): String? = findProperty(key)?.toString()

val Project.stonecutterBuild get() = extensions.getByType<StonecutterBuildExtension>()
val Project.stonecutterController get() = extensions.getByType<StonecutterControllerExtension>()

val Project.common get() = requireNotNull(stonecutterBuild.node.sibling("common")) {
    "No common project for $project"
}
val Project.commonProject get() = rootProject.project(stonecutterBuild.current.project)
val Project.commonMod get() = commonProject.mod

val Project.loader: String? get() = prop("loader")

/**
 * Name of the task producing `loader`'s mod jar.
 *
 * Loom only registers `remapJar` while Minecraft is obfuscated; 26.1+ ships unobfuscated and
 * exposes a bare `jar` instead. Ask Loom which one exists rather than re-deriving the version
 * predicate in every build script, in the controller and in CI.
 */
fun Project.modJarTaskName(loader: String): String =
    if (loader == "fabric" && tasks.findByName("remapJar") != null) "remapJar" else "jar"

/**
 * Whether a public target identifies a Minecraft compatibility line such as `26.1` rather than an
 * exact legacy version such as `1.21.8`. Patch releases on a line are binary-compatible enough to
 * share one build and one documentation snapshot.
 */
fun isMinecraftVersionLine(version: String): Boolean = version.count { it == '.' } == 1

/**
 * Human-facing label for a compatibility line. Old exact targets stay as they are; patch lines
 * read `26.1.x` in prose so they are not mistaken for only the initial `.0` release.
 */
fun minecraftVersionLabel(version: String): String =
    if (isMinecraftVersionLine(version)) "$version.x" else version

/** Whether an exact Minecraft artifact belongs to the public target or compatibility line. */
fun minecraftVersionBelongsToLine(version: String, line: String): Boolean =
    version == line || (isMinecraftVersionLine(line) && version.startsWith("$line."))

@JvmInline
value class ModData(private val project: Project) {
    /**
     * The exact Minecraft version this node compiles against.
     *
     * For a compatibility line (`26.1`), `minecraft_version` may be a patch on that line
     * (`26.1.2`) while the public target remains the line. Validation still prevents an unrelated
     * Minecraft artifact from silently changing what version-dependent build logic describes.
     */
    val mc: String
        get() {
            val declared = prop("minecraft_version")
            val line = target
            check(minecraftVersionBelongsToLine(declared, line)) {
                "minecraft_version ($declared) does not belong to the Stonecutter version line ($line)"
            }
            return declared
        }

    /** Public target identity: a compatibility line (`26.1`) or an exact legacy version (`1.21.8`). */
    val target: String
        get() = project.stonecutterBuild.current.version

    val modId: String get() = prop("mod_id")

    /**
     * Java language version required by the Minecraft target.
     *
     * Mojang's version metadata requires Java 21 for 1.21.x and Java 25 from 26.1. Shared
     * extension artifacts intentionally stay on Java 21 instead of using this property.
     */
    val javaVersion: Int
        get() = if (project.stonecutterBuild.eval(target, ">=26.1")) 25 else 21

    /**
     * File name of the access widener the Fabric loader consumes, relative to
     * `common/src/main/resources/accesswideners/`.
     *
     * Minecraft ships unobfuscated from 26.1, where Loom applies the widener with
     * `readOfficial` and rejects any namespace other than `official`. Older versions are remapped
     * and need `named`. The AW->AT conversion feeding NeoForge still uses the non-suffixed
     * `named` copy because Fletching-Table's AW lexer cannot parse `official`, so 26.1+ keeps both
     * files.
     */
    val fabricAccessWidener: String
        get() {
            val namespace = if (project.stonecutterBuild.eval(target, ">=26.1")) "official" else "named"
            val suffix = if (namespace == "named") "" else "-$namespace"
            return "$target-${prop("mod_id")}$suffix.accesswidener"
        }

    fun propOrNull(key: String): String? = project.findProperty(key)?.toString()
    fun prop(key: String): String = requireNotNull(propOrNull(key)) { "Missing property '$key'" }
}

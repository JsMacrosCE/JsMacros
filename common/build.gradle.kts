import java.io.FilterReader
import java.nio.file.Path
import net.neoforged.nfrtgradle.CreateMinecraftArtifacts
import org.gradle.api.tasks.testing.Test

plugins {
    id("multiloader-common")
    id("net.neoforged.moddev")
    alias(libs.plugins.fletching.common)
}

val mod_id = commonMod.modId
val minecraft_version = commonMod.mc
val minecraft_target = commonMod.target

// NeoForge ModDev skips recompilation on CI by default. That is fine for a
// compile-only build, but the documentation tasks read the decompiled sources
// and client resources that only the recompiled artifacts contain. Keep the
// faster path for ordinary CI builds and request the full artifacts whenever
// this invocation also produces docs or a distributable.
val buildsDocumentation = gradle.startParameter.taskNames.any { request ->
    val taskName = request.substringAfterLast(':')
    taskName.contains("Doc", ignoreCase = true) ||
        taskName.startsWith("generateMinecraft") ||
        taskName in setOf("packageDevkit", "createDist", "publishMods", "verifyDistribution")
}

neoForge {
    commonMod.propOrNull("neo_form_version")?.let { version ->
        enable {
            neoFormVersion = version
            isDisableRecompilation = System.getenv("CI") == "true" && !buildsDocumentation
        }
    }

    accessTransformers.from(
        layout.buildDirectory.file("generated/access-transformer/accesstransformer.cfg")
    )

    // Only declared for obfuscated versions; 26.1+ is unobfuscated and has no Parchment release.
    val parchmentMinecraft = commonMod.propOrNull("parchment_minecraft")
    val parchmentVersion = commonMod.propOrNull("parchment_version")

    if (parchmentMinecraft != null && parchmentVersion != null) {
        parchment {
            minecraftVersion = parchmentMinecraft
            mappingsVersion = parchmentVersion
        }
    }
}

dependencies {
    compileOnly(libs.mixin)

    // fabric and neoforge both bundle mixinextras, so it is safe to use it in common
    compileOnly(libs.mixinextras)
    annotationProcessor(libs.mixinextras)

    // ASM for bytecode manipulation and bytecode-inspecting tests
    compileOnly(libs.asm.tree)
    testImplementation(libs.asm.tree)

    // Common library dependencies
    compileOnly(libs.prism4j)
    compileOnly(libs.joor)
    compileOnly(libs.nv.websocket)
    compileOnly(libs.javassist)
}

val commonJava by configurations.creating {
    isCanBeResolved = false
    isCanBeConsumed = true
}

val commonResources by configurations.creating {
    isCanBeResolved = false
    isCanBeConsumed = true
}

// Older NeoForm targets pin ASM strictly (1.21.5 pins 9.6) on the Minecraft
// compile classpath, which conflicts with the shared catalog version. ASM is
// compile-only here; the loader provides it at runtime.
configurations.named("compileClasspath") {
    resolutionStrategy.force(
        libs.asm.core.get().toString(),
        libs.asm.tree.get().toString()
    )
}

// Get the Stonecutter-generated sources directory
val stonecutterGeneratedJava = layout.buildDirectory.dir("generated/stonecutter/main/java")
val stonecutterGeneratedResources = layout.buildDirectory.dir("generated/stonecutter/main/resources")

artifacts {
    // Use the Stonecutter-generated sources after processing
    add(commonJava.name, stonecutterGeneratedJava) {
        builtBy("stonecutterGenerate")
    }
    add(commonResources.name, stonecutterGeneratedResources) {
        builtBy("stonecutterGenerate")
    }
}

tasks.named("createMinecraftArtifacts") {
    val mcVersion = project.name  // The project name is the minecraft version (e.g., "1.21.8")
    dependsOn(":common:${mcVersion}:stonecutterGenerate")
}

val accessTransformerFile = layout.buildDirectory.file("generated/access-transformer/accesstransformer.cfg")
val accessWidenerFile = rootProject.file(
    "common/src/main/resources/accesswideners/$minecraft_target-$mod_id.accesswidener"
)
val generateAccessTransformer by tasks.registering(Copy::class) {
    from(accessWidenerFile)
    into(accessTransformerFile.map { it.asFile.parentFile })
    rename { "accesstransformer.cfg" }
    val transformerClass = Class.forName(
        "dev.kikugie.fletching_table.transformer.Aw2AtFileTransformer"
    ) as Class<out FilterReader>
    val argsClass = Class.forName(
        "dev.kikugie.fletching_table.transformer.Aw2AtFileTransformer\$TransformArgs"
    )
    val args = argsClass.getDeclaredConstructor(Path::class.java)
        .newInstance(accessWidenerFile.toPath())
    filter(mapOf("args" to args), transformerClass)
}

tasks.named("createMinecraftArtifacts") {
    dependsOn(generateAccessTransformer)
}

val minecraftArtifacts = tasks.named<CreateMinecraftArtifacts>("createMinecraftArtifacts")
val minecraftResourcesJar = minecraftArtifacts.flatMap {
    it.resourcesArtifact
        .orElse(it.gameJarWithSourcesArtifact)
        .orElse(it.gameJarArtifact)
}
val minecraftSourcesJar = minecraftArtifacts.flatMap { it.gameSourcesArtifact.orElse(it.gameJarWithSourcesArtifact) }
val fetchMinecraftLanguageMetadata by tasks.registering(MinecraftLanguageMetadata::class) {
    group = "documentation"
    description = "Fetches vanilla Minecraft $minecraft_version language metadata"
    minecraftVersion.set(minecraft_version)
    offline.set(gradle.startParameter.isOffline)
    packMetadata.set(layout.buildDirectory.file("generated/minecraft-type-hints/pack.mcmeta"))
}
val minecraftReportsDirectory = layout.buildDirectory.dir("generated/minecraft-reports")
val generateMinecraftReports by tasks.registering(JavaExec::class) {
    group = "documentation"
    description = "Exports vanilla Minecraft $minecraft_version data reports without starting the game"
    javaLauncher.set(javaToolchains.launcherFor(java.toolchain))
    // Older NeoForm versions split the resources required by vanilla bootstrap into a separate JAR.
    classpath = sourceSets.main.get().compileClasspath + files(minecraftResourcesJar)
    mainClass.set("net.minecraft.data.Main")
    jvmArgs("-Djava.awt.headless=true", "-XX:ActiveProcessorCount=2")
    maxHeapSize = "512m"
    val reportDirectory = minecraftReportsDirectory.get().asFile
    args("--reports", "--output", reportDirectory.absolutePath)
    workingDir = temporaryDir
    outputs.dir(minecraftReportsDirectory)
}
tasks.register<MinecraftTypeHints>("generateMinecraftTypeHints") {
    group = "documentation"
    description = "Generates TypeScript ID and tag completions for Minecraft $minecraft_target"
    minecraftVersion.set(minecraft_version)
    displayVersion.set(minecraft_target)
    minecraftResources.set(minecraftResourcesJar)
    minecraftSources.set(minecraftSourcesJar)
    languageMetadata.set(fetchMinecraftLanguageMetadata.flatMap { it.packMetadata })
    registryReport.set(generateMinecraftReports.map { minecraftReportsDirectory.get().file("reports/registries.json") })
    fallbackHeader.set(rootProject.layout.projectDirectory.file("docs/typescript/headers/McIdsAndEnums.d.ts"))
    output.set(layout.buildDirectory.file("generated/typescript/McIdsAndEnums.d.ts"))
}

fletchingTable {
    accessConverter.register(sourceSets.main) {
        add("accesswideners/$minecraft_target-$mod_id.accesswidener")
    }
}

val testStringHashTrie by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Checks StringHashTrie contents, lookups and internal shape against a reference set"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.StringHashTrieTest")
}

tasks.named<Test>("test") {
    // the JUnit platform is not on this module's classpath; the check above is the test task here,
    // which is why this one would otherwise fail with "no tests to execute"
    enabled = false
}

tasks.named("check") {
    dependsOn(testStringHashTrie)
}

val testEventDelivery = tasks.register<JavaExec>("testEventDelivery") {
    group = "verification"
    description = "Checks that only joined, still-locked deliveries may cancel or change an event"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.EventDeliveryTest")
}
tasks.named("check") {
    dependsOn(testEventDelivery)
}

val testContextClose = tasks.register<JavaExec>("testContextClose") {
    group = "verification"
    description = "Checks context close interrupts owned threads only and runs language teardown once"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.jsmacros.core.language.ContextCloseTest")
}
tasks.named("check") {
    dependsOn(testContextClose)
}

val testBuiltinEventJoinability = tasks.register<JavaExec>("testBuiltinEventJoinability") {
    group = "verification"
    description = "Checks built-in event joinability still matches the Events guide"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.BuiltinEventJoinabilityTest")
    args(sourceSets.main.get().output.classesDirs.files.map { it.absolutePath })
}
tasks.named("check") {
    dependsOn(testBuiltinEventJoinability)
}

// These checks inspect compiled adapters and native render state without starting a client.
sourceSets.named("test") {
    compileClasspath += sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().compileClasspath
}
val testSurfaceRenderTypes = tasks.register<JavaExec>("testSurfaceRenderTypes") {
    group = "verification"
    description = "Checks overlay shader inputs, vertex layouts and render state"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.SurfaceRenderTypesTest")
}
tasks.named("check") {
    dependsOn(testSurfaceRenderTypes)
}

val testClientCompat = tasks.register<JavaExec>("testClientCompat") {
    group = "verification"
    description = "Checks version-specific GUI/render adapter dispatch and scoped replacements"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.ClientCompatTest")
}
tasks.named("check") {
    dependsOn(testClientCompat)
}

val testClientCommands = tasks.register<JavaExec>("testClientCommands") {
    group = "verification"
    description = "Checks typed command trees, registration, replacement, and removal"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandsTest")
}
tasks.named("check") {
    dependsOn(testClientCommands)
}

val testScreenDimensions = tasks.register<JavaExec>("testScreenDimensions") {
    group = "verification"
    description = "Checks screens that publish their own content rectangle are measured correctly"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.ScreenDimensionsTest")
}
tasks.named("check") {
    dependsOn(testScreenDimensions)
}

val testFormattingCompat = tasks.register<JavaExec>("testFormattingCompat") {
    group = "verification"
    description = "Checks legacy formatting IDs and color lookup boundaries"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.FormattingCompatTest")
}
tasks.named("check") {
    dependsOn(testFormattingCompat)
}

val testColorMath = tasks.register<JavaExec>("testColorMath") {
    group = "verification"
    description = "Checks packed-ARGB packing, validation and the render alpha policy"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.ColorMathTest")
}
tasks.named("check") {
    dependsOn(testColorMath)
}

val testFWorld = tasks.register<JavaExec>("testFWorld") {
    group = "verification"
    description = "Checks World helper behavior that does not need a client level"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.jsmacros.client.api.library.impl.FWorldTest")
}
tasks.named("check") {
    dependsOn(testFWorld)
}

val testDraw3DCollection = tasks.register<JavaExec>("testDraw3DCollection") {
    group = "verification"
    description = "Checks Draw3D element snapshots, removal, clearing and visibility state"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.jsmacrosce.Draw3DCollectionTest")
}
tasks.named("check") {
    dependsOn(testDraw3DCollection)
}

if (stonecutter.current.parsed >= "26.1") {
    val testStatsHelper = tasks.register<JavaExec>("testStatsHelper") {
        group = "verification"
        description = "Checks custom-stat lookup resolves registry instances and rejects unknown ids"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.StatsHelperTest")
    }
    tasks.named("check") {
        dependsOn(testStatsHelper)
    }
}

// Bootstrap on 1.21.x expects the client language assets, which this test classpath does not
// carry. The 1.21.x targets are covered by compilation; runtime checks run on 26.1+.
if (stonecutter.current.parsed >= "26.1") {
    val testBlockStateHelper = tasks.register<JavaExec>("testBlockStateHelper") {
        group = "verification"
        description = "Checks the legacy movement-blocking predicate without starting a client"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.BlockStateHelperTest")
    }
    val testBlockAim = tasks.register<JavaExec>("testBlockAim") {
        group = "verification"
        description = "Checks which block and face the computed aim angles hit without starting a client"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.jsmacros.client.api.helper.world.entity.BlockAimTest")
    }
    val testItemStackComponents = tasks.register<JavaExec>("testItemStackComponents") {
        group = "verification"
        description = "Checks typed item component reads without starting a client"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.ItemStackComponentsTest")
    }
    tasks.named("check") {
        dependsOn(testBlockStateHelper, testBlockAim, testItemStackComponents)
    }
}

listOf("InputCompat", "PacketBufferCompat", "ScriptTypeRegistry").forEach { checkName ->
    val adapterCheck = tasks.register<JavaExec>("test$checkName") {
        group = "verification"
        description = "Checks $checkName compatibility contracts without starting a client"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.${checkName}Test")
    }
    tasks.named("check") { dependsOn(adapterCheck) }
}

if (stonecutter.current.parsed >= "26.2") {
    val testRenderSink = tasks.register<JavaExec>("testRenderSink") {
        group = "verification"
        description = "Checks native overlay submission order, depth phases and pose snapshots"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.RenderSinkTest")
    }
    tasks.named("check") {
        dependsOn(testRenderSink)
    }
}

if (stonecutter.current.parsed >= "26.3") {
    val mixinCheck = tasks.register<JavaExec>("testMixinBindings") {
        group = "verification"
        description = "Checks common Mixin member descriptors and injection selectors against the exact target"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.MixinBindingsTest")
        args(sourceSets.main.get().output.classesDirs.files.map { it.absolutePath })
    }
    val defaultsCheck = tasks.register<JavaExec>("testVanillaDataDefaults") {
        group = "verification"
        description = "Checks vanilla brewing and fuel fallback data without starting a client or server"
        dependsOn(tasks.named("testClasses"))
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("com.jsmacrosce.VanillaDataDefaultsTest")
    }
    tasks.named("check") { dependsOn(defaultsCheck, mixinCheck) }
}

stonecutter {
    minecraftReplacements()
}

import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.api.tasks.bundling.Jar
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("multiloader-common")
}

// Use Stonecutter-aware property access
val mod_id = commonMod.modId
val minecraft_target = commonMod.target

// Get the common project reference
val commonProject = project(":common:${minecraft_target}")

// Get the Stonecutter-generated sources directory from common
val commonStonecutterJava = commonProject.layout.buildDirectory.dir("generated/stonecutter/main/java")
val commonStonecutterResources = commonProject.layout.buildDirectory.dir("generated/stonecutter/main/resources")

// Common main sources/resources (non-generated)
val commonMainJava = commonProject.layout.projectDirectory.dir("src/main/java")
val commonMainResources = commonProject.layout.projectDirectory.dir("src/main/resources")

// Get this project's Stonecutter-generated sources directory
val selfStonecutterJava = layout.buildDirectory.dir("generated/stonecutter/main/java")
val selfStonecutterResources = layout.buildDirectory.dir("generated/stonecutter/main/resources")

sourceSets.named("main") {
    java.srcDir(commonStonecutterJava)
    java.srcDir(commonMainJava)
    resources.srcDir(commonStonecutterResources)
    resources.srcDir(commonMainResources)
}

// Ensure stonecutterGenerate runs before compiling for both common and this project
val ensureStonecutterGenerate = tasks.register("ensureStonecutterGenerate") {
    dependsOn(":common:${minecraft_target}:stonecutterGenerate")
    dependsOn("stonecutterGenerate")
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(ensureStonecutterGenerate)
    // Add common's Stonecutter-generated sources
    source(commonStonecutterJava)
    // Add common's main sources
    source(commonMainJava)
}

tasks.matching { it.name == "kspKotlin" }.configureEach {
    dependsOn(ensureStonecutterGenerate)
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(ensureStonecutterGenerate)
    // Include common's Stonecutter-generated resources
    from(commonStonecutterResources)
    // Include common's main resources
    from(commonMainResources)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.named<Javadoc>("javadoc") {
    dependsOn(ensureStonecutterGenerate)
    source(commonStonecutterJava)
    source(commonMainJava)
}

tasks.named<Jar>("sourcesJar") {
    dependsOn(ensureStonecutterGenerate)
    from(commonStonecutterJava)
    from(commonStonecutterResources)
    from(commonMainJava)
    from(commonMainResources)
}

pluginManager.withPlugin("net.neoforged.moddev") {
    tasks.named<Jar>("jar") {
        exclude("accesswideners/**")
    }
}

if (stonecutterBuild.eval(minecraft_target, ">=26.3")) {
    val bindingLibraries = configurations.create("mixinBindingCheckLibraries")
    val asmTree = extensions.getByType<VersionCatalogsExtension>()
        .named("libs")
        .findLibrary("asm-tooling-tree")
        .orElseThrow { GradleException("Missing libs catalog entry asm-tooling-tree") }
        .get()
        .toString()
    dependencies.add(bindingLibraries.name, asmTree)
    val bindingCheck = tasks.register<JavaExec>("testMixinBindings") {
        group = "verification"
        description = "Checks common and loader Mixin bindings on this loader's exact Minecraft classpath"
        dependsOn(tasks.named("classes"), "${commonProject.path}:compileTestJava")
        classpath = bindingLibraries + sourceSets.main.get().runtimeClasspath +
                files(commonProject.layout.buildDirectory.dir("classes/java/test"))
        mainClass.set("com.jsmacrosce.MixinBindingsTest")
        args(sourceSets.main.get().output.classesDirs.files.map { it.absolutePath })
    }
    tasks.named("check") { dependsOn(bindingCheck) }
}

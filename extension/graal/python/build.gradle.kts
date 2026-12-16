import org.gradle.api.artifacts.ResolvedArtifact

plugins {
    id("jsmacros-extension")
}

val minecraftVersion = EXTENSION_CORE_TARGET

base {
    archivesName.set("${property("mod_id")}-graal-python")
}

val extensionTestOutput = project(":extension")
    .extensions
    .getByType(SourceSetContainer::class.java)
    .named("test")
    .get()
    .output

// Configuration for runtime dependencies to embed in the extension jar
val embedDeps by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}

// Dynamically exclude anything already embedded by :extension:graal to avoid duplicates
val parentEmbedDeps = project(":extension:graal").configurations.getByName("embedDeps")

val filteredEmbedFiles = providers.provider {
    val parentNames: Set<String> =
        parentEmbedDeps.resolvedConfiguration.resolvedArtifacts
            .map(ResolvedArtifact::getFile)
            .map { it.name }
            .toSet()

    embedDeps.resolvedConfiguration.resolvedArtifacts
        .map(ResolvedArtifact::getFile)
        // The loader opens every declared dependency as a JAR. Modules such as llvm-native
        // resolve to a POM here, so include only the JARs they pull in.
        .filter { it.name.endsWith(".jar") }
        .filter { it.name !in parentNames }
}

dependencies {
    // Depends on graal module
    implementation(project(":extension:graal"))
    implementation(project(":extension"))

    // Compile against shared common code
    compileOnly(project(":common:${minecraftVersion}"))

    // Graal Python specific dependencies
    implementation(libs.graal.python.runtime)
    implementation(libs.graal.llvm.runtime)

    // Embed GraalPython dependencies
    add(embedDeps.name, libs.graal.python.runtime)
    add(embedDeps.name, libs.graal.python.language)
    add(embedDeps.name, libs.graal.python.resources)
    add(embedDeps.name, libs.graal.llvm.runtime)
    add(embedDeps.name, libs.graal.llvm.api)

    // Test dependencies
    testImplementation(project(":extension"))
    testImplementation(project(":common:${minecraftVersion}"))
    testImplementation(extensionTestOutput)
    testImplementation(libs.junit.api)
    testImplementation(libs.jetbrains.annotations)
    testRuntimeOnly(libs.junit.engine)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

registerEmbeddedDependencies("jsmacrosce.ext.graalpy.json", filteredEmbedFiles)

tasks.named<Jar>("jar") {
    dependsOn(embedDeps)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.test {
    useJUnitPlatform()
}

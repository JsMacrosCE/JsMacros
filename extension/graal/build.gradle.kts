plugins {
    id("jsmacros-extension")
}

val minecraftVersion = EXTENSION_CORE_TARGET

base {
    archivesName.set("${property("mod_id")}-graal")
}

// Configuration for runtime dependencies to embed in the extension jar
val embedDeps by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}

// The stock inspector accepts CDP's `throwOnSideEffect` flag but never checks it, so
// DevTools' inline previews can run script code. Resolve the original jar separately and
// rewrite the dispatch method before embedding it; see PatchChromeInspectorTask.
val chromeInspectorOriginal by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
    isTransitive = false
}

val patchChromeInspector by tasks.registering(PatchChromeInspectorTask::class) {
    group = "build"
    description = "Rejects CDP throwOnSideEffect requests in the embedded Chrome Inspector"
    originalJar.set(layout.file(provider { chromeInspectorOriginal.singleFile }))
    patchedJar.set(layout.buildDirectory.file(provider {
        "patched-deps/${chromeInspectorOriginal.singleFile.name}"
    }))
}

dependencies {
    // Depends on extension module
    implementation(project(":extension"))

    // Compile against shared common code
    compileOnly(project(":common:${minecraftVersion}"))

    // Graal core dependencies - these get embedded
    api(libs.graal.sdk)
    implementation(libs.graal.truffle.api)
    annotationProcessor(libs.graal.truffle.processor)
    implementation(libs.graal.regex)
    implementation(libs.graal.polyglot)

    // Common library dependencies, google deps must align with neoforged
    implementation(libs.guava.extension)
    implementation(libs.gson)
    implementation(libs.slf4j)

    // Embed GraalVM dependencies
    add(embedDeps.name, libs.graal.sdk)
    add(embedDeps.name, libs.graal.regex)
    add(embedDeps.name, libs.graal.truffle.api)
    add(embedDeps.name, libs.graal.polyglot)
    add(embedDeps.name, libs.graal.collections)
    add(embedDeps.name, libs.graal.nativeimage)
    add(embedDeps.name, libs.graal.word)

    // Chrome Inspector and Profiler tools
    implementation(libs.graal.chromeinspector)
    implementation(libs.graal.profiler)
    chromeInspectorOriginal(libs.graal.chromeinspector)

    // Embed the patched inspector; the profiler is used unmodified.
    add(embedDeps.name, files(patchChromeInspector))
    add(embedDeps.name, libs.graal.profiler)

    // Test dependencies
    testImplementation(project(":extension"))
    testImplementation(project(":common:${minecraftVersion}"))
    testImplementation(libs.junit.api)
    testImplementation(libs.jetbrains.annotations)
    testImplementation("org.ow2.asm:asm-tree:9.10.1")
    testRuntimeOnly(files(patchChromeInspector))
    testRuntimeOnly(libs.junit.engine)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// The behaviour test loads InspectServerSession from the patched jar. Keep the stock copy
// off the test runtime so the test exercises the bytes that are actually embedded.
configurations.named("testRuntimeClasspath") {
    exclude(group = "org.graalvm.tools", module = "chromeinspector-tool")
}

registerEmbeddedDependencies("jsmacrosce.ext.graal.json", embedDeps)

tasks.test {
    useJUnitPlatform()
    dependsOn(patchChromeInspector)
}

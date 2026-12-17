plugins {
    id("jsmacros-extension")
}

val minecraftVersion = EXTENSION_CORE_TARGET

base {
    archivesName.set("${property("mod_id")}-extension")
}

dependencies {
    // Extension system dependencies
    implementation(libs.slf4j)
    implementation(libs.guava.extension)

    // Test dependencies
    testImplementation(project(":common:${minecraftVersion}"))
    testImplementation(libs.junit.api)
    testImplementation(libs.jetbrains.annotations)
    testImplementation(libs.javassist)
    // The core reads its dependency and translation descriptors with gson, which a java-library
    // module does not pass on to its consumers.
    testImplementation(libs.gson)
    testRuntimeOnly(libs.junit.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Run the loader test without any Graal classes on its parent class path.
val packagedLanguages by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}
dependencies {
    for (path in listOf(":extension:graal", ":extension:graal:js", ":extension:graal:python")) {
        add(packagedLanguages.name, project(mapOf("path" to path, "configuration" to "archives")))
    }
}

// Stage one profile between test runs. The loader may hold the JARs open on
// Windows until the test JVM exits, and each copy includes both language runtimes.
val graalTestProfile = layout.buildDirectory.dir("test-packaged-graal")
val stageGraalTestProfile by tasks.registering(Sync::class) {
    from(packagedLanguages)
    into(graalTestProfile.map { it.dir("Extensions") })
    preserve { include(".cache/**") }
}

tasks.test {
    useJUnitPlatform()
    dependsOn(stageGraalTestProfile)
    inputs.files(packagedLanguages).withPathSensitivity(PathSensitivity.NAME_ONLY)
    systemProperty("jsmacros.test.profile", graalTestProfile.get().asFile)
}

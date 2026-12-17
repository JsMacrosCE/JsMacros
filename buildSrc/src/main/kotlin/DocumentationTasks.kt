import com.jsmacrosce.doclet.options.Links
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.attributes.Usage
import org.gradle.api.attributes.java.TargetJvmVersion
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.external.javadoc.CoreJavadocOptions
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.*
import java.io.File
import java.net.URI

/** Called after evaluation: one source/classpath/toolchain tuple per Minecraft snapshot. */
fun Project.registerDocumentationTasks(supportedVersions: List<String>, defaultTargets: List<String>): List<String> {
    val singular = providers.gradleProperty("docsMinecraftVersion").orNull
    val plural = providers.gradleProperty("docsMinecraftVersions").orNull
    if (singular != null && plural != null) {
        throw GradleException("Use either docsMinecraftVersion or docsMinecraftVersions, not both")
    }
    val requested = singular ?: plural
    val targets = when (requested) {
        null -> defaultTargets
        "all" -> supportedVersions
        else -> requested.split(',').map(String::trim).distinct()
    }
    if (targets.isEmpty() || targets.any { it !in supportedVersions }) {
        throw GradleException("Unsupported documentation targets $targets; choose from $supportedVersions")
    }
    val indexes = file("docs/external-javadoc")
    val indexUrls = mapOf(
        "java-21" to "https://docs.oracle.com/en/java/javase/21/docs/api/",
        "java-25" to "https://docs.oracle.com/en/java/javase/25/docs/api/",
        "slf4j-2.0.20" to "https://www.slf4j.org/apidocs-2.0.20/",
        "nv-websocket-client" to "https://takahikokawasaki.github.io/nv-websocket-client/"
    )
    tasks.register("refreshExternalJavadoc") {
        group = "documentation"
        description = "Refreshes the package indexes used to link to external Javadoc"
        doLast {
            check(!gradle.startParameter.isOffline) { "Refreshing Javadoc indexes requires network access" }
            // Validate all downloads before replacing any checked-in snapshot.
            val downloads = indexUrls.map { (name, url) ->
                val list = if (name == "nv-websocket-client") "package-list" else "element-list"
                val target = temporaryDir.resolve(name).apply { mkdirs() }.resolve(list)
                val connection = URI.create(url + list).toURL().openConnection()
                connection.connectTimeout = 10_000
                connection.readTimeout = 30_000
                target.writeText(connection.getInputStream().bufferedReader().use { it.readText() }
                    .replace("\r\n", "\n").trimEnd() + "\n")
                check(Links(true).process("-linkoffline", listOf(url, target.parent))) { "Invalid index from $url" }
                target to indexes.resolve(name).resolve(list)
            }
            downloads.forEach { (source, destination) -> source.copyTo(destination, overwrite = true) }
        }
    }
    val docsRoot = layout.buildDirectory.dir("docs").get().asFile
    val modVersion = version.toString()
    val docletJar = rootProject.file("buildSrc/build/libs/buildSrc.jar")
    // The Maven API project reuses common sources, which are already supplied per target below.
    val extensionProjects = rootProject.project(":extension").allprojects.filter {
        it.extensions.findByType<SourceSetContainer>() != null
    }
    val extensionSources = files(extensionProjects.map { it.extensions.getByType<SourceSetContainer>()["main"].allJava })
    val kinds = linkedMapOf("Py" to "pydoclet", "TS" to "tsdoclet", "Web" to "webdoclet", "Vitepress" to "mddoclet")

    supportedVersions.forEach { minecraft ->
        val suffix = minecraft.replace(".", "")
        val common = rootProject.project(":common:$minecraft")
        val minecraftSourceVersion = rootProject.project(minecraft).mod.mc
        val commonMain = common.extensions.getByType<SourceSetContainer>()["main"]
        val stonecutter = common.extensions.getByType<StonecutterBuildExtension>()
        val java = common.extensions.getByType<JavaPluginExtension>()
        val tools = common.extensions.getByType<JavaToolchainService>()
        val gson = rootProject.extensions.getByType<VersionCatalogsExtension>()
            .named("libs")
            .findLibrary("gson")
            .orElseThrow { GradleException("Missing libs catalog entry gson") }
            .get()
            .toString()
        val docletLibraries = common.configurations.detachedConfiguration(
            common.dependencies.create(gson))
        // Extensions compile against a fixed core baseline. Only their external
        // libraries belong here: all extension/common project types are supplied as sources.
        val extensionLibraries = common.configurations.create("documentationLibraries") {
            isCanBeResolved = true
            isCanBeConsumed = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_API))
            attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, java.toolchain.languageVersion.get().asInt())
        }
        extensionProjects.forEach { extension ->
            extension.configurations.getByName("compileClasspath").allDependencies
                .filterNot { it is ProjectDependency }
                .forEach { common.dependencies.add(extensionLibraries.name, it) }
        }
        val targetRoot = File(docsRoot, "targets/$minecraft")
        kinds.forEach { (kind, doclet) ->
            val generateName = "generate${kind}Doc$suffix"
            val output = when (kind) {
                "Py" -> "python/JsMacrosAC"
                "TS" -> "typescript/headers"
                "Web" -> "web"
                else -> "vitepress"
            }
            // Every format receives the real mod version. VitePress shows it as
            // metadata; its routes are keyed only by Minecraft target.
            // Resolve compile configurations from their owning project. Gradle 9 rejects
            // a root task resolving a sibling's configuration without its project lock.
            val generate = common.tasks.register<Javadoc>("generate${kind}Doc") {
                group = "documentation"
                description = "Generates $kind documentation for Minecraft $minecraft"
                // Always use the generated view, including when this target is active.
                source(fileTree(stonecutter.tasks.generatedSourcesDir.dir("main/java")))
                source(extensionSources)
                classpath = commonMain.compileClasspath + extensionLibraries
                dependsOn(stonecutter.tasks.generate.getOrThrow("main"), common.tasks.named("createMinecraftArtifacts"))
                javadocTool.set(tools.javadocToolFor(java.toolchain))
                destinationDir = File(targetRoot, output)
                inputs.property("minecraftVersion", minecraft)
                inputs.property("minecraftSourceVersion", minecraftSourceVersion)
                inputs.property("modVersion", modVersion)
                options.doclet = "com.jsmacrosce.doclet.core.$doclet.Main"
                options.docletpath = (listOf(docletJar) + docletLibraries.files).toMutableList()
                (options as CoreJavadocOptions).addStringOption("v", modVersion)
                if (kind == "Web" || kind == "Vitepress") {
                    (options as CoreJavadocOptions).addStringOption("mcv", minecraft)
                    (options as CoreJavadocOptions).addStringOption("mcsrcv", minecraftSourceVersion)
                    val jdk = "java-${java.toolchain.languageVersion.get().asInt()}"
                    for (name in listOf(jdk, "slf4j-2.0.20", "nv-websocket-client")) {
                        val directory = indexes.resolve(name)
                        inputs.dir(directory)
                        (options as StandardJavadocDocletOptions).linksOffline(indexUrls.getValue(name), directory.path)
                    }
                }
                // This destination contains only this task's generated artifacts. Removed
                // classes must not survive a successful regeneration as stale API pages.
                doFirst { project.delete(destinationDir) }
            }
            tasks.register(generateName) {
                group = "documentation"
                description = "Generates $kind documentation for Minecraft $minecraft"
                dependsOn(generate)
            }
            if (kind == "TS") {
                tasks.register<Sync>("copyTSDoc$suffix") {
                    group = "documentation"
                    description = "Assembles TypeScript headers and support files for Minecraft $minecraft"
                    dependsOn(generateName)
                    val hints = common.tasks.named<MinecraftTypeHints>("generateMinecraftTypeHints")
                    from(rootProject.file("docs/typescript")) {
                        exclude("headers/McIdsAndEnums.d.ts", "**/McIdsAndEnums.local.d.ts")
                    }
                    from(hints.flatMap { it.output }) { into("headers") }
                    into(File(targetRoot, "typescript"))
                    preserve { include("headers/JsMacros-$modVersion.d.ts") }
                }
            } else if (kind != "Vitepress") {
                val directory = if (kind == "Py") "python" else "web"
                tasks.register<Copy>("copy${kind}Doc$suffix") {
                    group = "documentation"
                    description = "Copies $kind support files for Minecraft $minecraft"
                    dependsOn(generateName)
                    from(rootProject.file("docs/$directory"))
                    into(File(targetRoot, directory))
                    if (kind == "Web") {
                        inputs.property("modVersion", modVersion)
                        inputs.property("minecraftVersion", minecraft)
                        filesMatching("index.html") { expand(mapOf("version" to modVersion)) }
                    }
                }
            }
        }
        tasks.register("generateDocs$suffix") {
            group = "documentation"
            description = "Generates all four documentation formats for Minecraft $minecraft"
            dependsOn(kinds.keys.map { "generate${it}Doc$suffix" })
        }
        tasks.register("copyDocs$suffix") {
            group = "documentation"
            dependsOn("generateVitepressDoc$suffix", "copyPyDoc$suffix", "copyTSDoc$suffix", "copyWebDoc$suffix")
        }
    }
    kinds.keys.forEach { kind ->
        tasks.register("generate${kind}Doc") {
            group = "documentation"
            description = "Generates $kind documentation for the selected Minecraft targets"
            dependsOn(targets.map { "generate${kind}Doc${it.replace(".", "")}" })
        }
        if (kind != "Vitepress") {
            tasks.register("copy${kind}Doc") {
                group = "documentation"
                dependsOn(targets.map { "copy${kind}Doc${it.replace(".", "")}" })
            }
        }
    }
    // Release notes already drive the GitHub and Modrinth release bodies. They are
    // Markdown fragments: no frontmatter, no H1. Turn each stable note into a routed
    // guide page here instead of keeping a second changelog that would drift. The
    // site Sync consumes the result as an ordinary source directory, so a removed
    // release cannot stay behind as a stale page.
    val changelogSource = File(docsRoot, "changelog-content")
    tasks.register("stageGuideChangelog") {
        group = "documentation"
        description = "Wraps docs/releases notes as guide changelog pages"
        val releases = rootProject.file("docs/releases")
        inputs.dir(releases)
        outputs.dir(changelogSource)
        doLast {
            project.delete(changelogSource)
            val notes = releases.listFiles { file ->
                file.isFile && file.name.matches(Regex("""\d+\.\d+\.\d+\.md"""))
            }.orEmpty().sortedByDescending { note ->
                // Numeric ordering, so 2.10.0 follows 2.9.0 rather than preceding it.
                note.nameWithoutExtension.split('.').fold(0) { value, part -> value * 1000 + part.toInt() }
            }
            val destination = File(changelogSource, "guide/changelog")
            destination.mkdirs()
            notes.forEach { note ->
                val version = note.nameWithoutExtension
                val body = note.readText().trim()
                File(destination, "$version.md").writeText(
                    buildString {
                        appendLine("---")
                        appendLine("description: \"Changes in JsMacrosCE $version.\"")
                        appendLine("outline: deep")
                        appendLine("---")
                        appendLine("# JsMacrosCE $version")
                        appendLine()
                        appendLine(body)
                    }
                )
            }
            // Prefer the first Highlight as the index summary. It is the sentence
            // the release author already chose for readers scanning the changes.
            fun firstHighlight(body: String): String? {
                var inHighlights = false
                for (line in body.lineSequence()) {
                    if (line.startsWith("## ")) {
                        inHighlights = line.trim() == "## Highlights"
                    } else if (inHighlights && line.startsWith("- ")) {
                        return line.removePrefix("- ").trim()
                    }
                }
                return null
            }
            val index = buildString {
                appendLine("---")
                appendLine("description: \"Release notes for every stable JsMacrosCE release, newest first.\"")
                appendLine("outline: false")
                appendLine("---")
                appendLine("# What's new")
                appendLine()
                appendLine("Release notes for each stable JsMacrosCE release, newest first.")
                appendLine("For downloads and pre-release builds, see")
                appendLine("[Modrinth](https://modrinth.com/mod/jsmacrosce/versions) or")
                appendLine("[GitHub releases](https://github.com/JsMacrosCE/JsMacros/releases).")
                notes.forEach { note ->
                    val version = note.nameWithoutExtension
                    appendLine()
                    appendLine("## [JsMacrosCE $version](/guide/changelog/$version)")
                    firstHighlight(note.readText())?.let { appendLine(); appendLine(it) }
                }
            }
            File(destination, "index.md").writeText(index)
        }
    }
    // An agent that fetches the site root needs orientation, not the marketing
    // home page. One template supplies both the Markdown landing page and the
    // llms.txt manifest, so the two copies cannot drift apart.
    val agentSource = File(docsRoot, "agent-content")
    val agentTemplate = rootProject.file("docs/vitepress/agent-entry.md")
    tasks.register("stageAgentEntry") {
        group = "documentation"
        description = "Writes the agent-facing site entry point and llms.txt"
        inputs.file(agentTemplate)
        inputs.property("modVersion", modVersion)
        inputs.property("documentationTargets", targets.joinToString(","))
        outputs.dir(agentSource)
        doLast {
            project.delete(agentSource)
            val selectedTargets = supportedVersions.filter(targets::contains).asReversed()
            val targetList = selectedTargets.joinToString("\n") { minecraft ->
                "- [Minecraft $minecraft](/$minecraft/index.md)"
            }
            val content = agentTemplate.readText()
                .replace("{{version}}", modVersion)
                .replace("{{targets}}", targetList)
            val destination = File(agentSource, "public")
            destination.mkdirs()
            File(destination, "index.md").writeText(content)
            File(destination, "llms.txt").writeText(content)
        }
    }
    tasks.register<Sync>("copyVitepressDoc") {
        group = "documentation"
        description = "Assembles a VitePress site with a selector for the selected Minecraft targets"
        dependsOn("generateVitepressDoc", "stageGuideChangelog", "stageAgentEntry")
        from(rootProject.file("docs/vitepress")) {
            exclude("agent-entry.md", "node_modules/**", ".vitepress/cache/**", ".vitepress/dist/**", "content/*/sidebar-data.json")
        }
        // Generated changelog pages are part of this Sync's sources, not extra files
        // written afterwards, so they survive the next assembly.
        from(changelogSource) { into("content") }
        from(agentSource) { into("content") }
        targets.forEach { minecraft ->
            from(File(docsRoot, "targets/$minecraft/vitepress/content")) { into("content") }
            // The same pages as plain markdown, published at the page route plus `.md`.
            // VitePress copies `content/public` verbatim, so the twin of
            // `/26.3/classes/Foo` is served at `/26.3/classes/Foo.md`.
            from(File(docsRoot, "targets/$minecraft/vitepress/markdown")) { into("content/public") }
        }
        into(File(docsRoot, "vitepress"))
        // Keep installed dependencies/build caches between site assemblies.
        preserve { include("node_modules/**", ".vitepress/cache/**", ".vitepress/dist/**") }
    }

    // The site is a Node project, so distribution packaging shells out to npm.
    val siteDir = File(docsRoot, "vitepress")
    val npmCommand = if (System.getProperty("os.name").lowercase().contains("windows")) "npm.cmd" else "npm"
    tasks.register<Exec>("installVitepressSite") {
        group = "documentation"
        description = "Installs the assembled VitePress site dependencies"
        dependsOn("copyVitepressDoc")
        workingDir = siteDir
        commandLine(npmCommand, "ci", "--prefer-offline", "--no-audit", "--no-fund")
        inputs.files(File(siteDir, "package.json"), File(siteDir, "package-lock.json"))
        outputs.dir(File(siteDir, "node_modules"))
    }
    tasks.register<Exec>("buildVitepressSite") {
        group = "documentation"
        description = "Builds the static VitePress site for the selected Minecraft targets"
        dependsOn("installVitepressSite")
        workingDir = siteDir
        commandLine(npmCommand, "run", "build")
        inputs.dir(File(siteDir, "content"))
        inputs.files(
            File(siteDir, ".vitepress/config.mts"),
            File(siteDir, ".vitepress/theme"),
            File(siteDir, "package.json"),
            File(siteDir, "package-lock.json")
        )
        outputs.dir(File(siteDir, ".vitepress/dist"))
    }
    tasks.register("generateDocsAll") {
        group = "documentation"
        description = "Generates isolated documentation snapshots for all supported Minecraft versions"
        dependsOn(supportedVersions.map { "generateDocs${it.replace(".", "")}" })
    }
    return targets
}

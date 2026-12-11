pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }

        exclusiveContent {
            forRepository {
                maven {
                    name = "Fabric"
                    url = uri("https://maven.fabricmc.net")
                }
            }
            filter {
                includeGroupAndSubgroups("net.fabricmc")
                includeGroupAndSubgroups("fabric-loom")
            }
        }

        exclusiveContent {
            forRepository {
                maven {
                    name = "Sponge"
                    url = uri("https://repo.spongepowered.org/repository/maven-public")
                }
            }
            filter {
                includeGroupAndSubgroups("org.spongepowered")
            }
        }

        exclusiveContent {
            forRepository {
                maven {
                    name = "NeoForge"
                    url = uri("https://maven.neoforged.net/releases")
                }
            }
            filter {
                includeGroupAndSubgroups("net.neoforged")
            }
        }
    }

    plugins {
        // see https://fabricmc.net/develop/ for new versions
        id("fabric-loom") version "1.20.0-alpha.37" apply false
        // see https://projects.neoforged.net/neoforged/moddevgradle for new versions
        id("net.neoforged.moddev") version "2.0.147" apply false
    }
}

plugins {
	id("dev.kikugie.stonecutter") version "0.8.4"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// This should match the folder name of the project, or else IDEA may complain (see https://youtrack.jetbrains.com/issue/IDEA-317606)
rootProject.name = "JsMacrosCE"

include("common")
include("fabric")
include("neoforge")
include("extension-api")
include("extension")
include("extension:graal")
include("extension:graal:js")
include("extension:graal:python")

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"

    create(rootProject) {
        versions("1.21.5", "1.21.8", "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4")

        branch("common") {
            versions("1.21.5", "1.21.8", "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4")
        }
        branch("fabric") {
            versions("1.21.5", "1.21.8", "1.21.10", "1.21.11")
            versions("26.1.2", "26.2", "26.3", "26.4").buildscript("unobf.gradle.kts")
        }
        branch("neoforge") {
            versions("1.21.5", "1.21.8", "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4")
        }
    }
}

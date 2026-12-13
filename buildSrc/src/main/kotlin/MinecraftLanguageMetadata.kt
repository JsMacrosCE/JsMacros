import com.google.gson.JsonParser
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.net.URI
import java.security.MessageDigest
import java.util.HexFormat
import java.util.concurrent.TimeUnit

/** Fetches the vanilla pack metadata that Minecraft uses to list languages. */
abstract class MinecraftLanguageMetadata : DefaultTask() {
    @get:Input
    abstract val minecraftVersion: Property<String>

    @get:Internal
    abstract val offline: Property<Boolean>

    @get:OutputFile
    abstract val packMetadata: RegularFileProperty

    init {
        // Mojang can update an asset index without releasing a new game version.
        outputs.upToDateWhen {
            val age = System.currentTimeMillis() - packMetadata.get().asFile.lastModified()
            offline.get() || age < TimeUnit.DAYS.toMillis(1)
        }
    }

    @TaskAction
    fun fetch() {
        check(!offline.get()) { "Vanilla language metadata is missing or out of date; run without --offline." }
        val version = minecraftVersion.get()
        val manifest = download("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
        val release = JsonParser.parseString(manifest.decodeToString()).asJsonObject.getAsJsonArray("versions")
            .map { it.asJsonObject }.firstOrNull { it["id"].asString == version }
            ?: error("Minecraft $version was not found in Mojang's version manifest")
        val versionMetadata = download(release["url"].asString, release["sha1"].asString)
        val assetIndex = JsonParser.parseString(versionMetadata.decodeToString()).asJsonObject
            .getAsJsonObject("assetIndex")
        val index = download(assetIndex["url"].asString, assetIndex["sha1"].asString, assetIndex["size"].asInt)
        val pack = JsonParser.parseString(index.decodeToString()).asJsonObject
            .getAsJsonObject("objects").getAsJsonObject("pack.mcmeta")
        val hash = pack["hash"].asString
        val metadata = download("https://resources.download.minecraft.net/${hash.take(2)}/$hash", hash, pack["size"].asInt)
        packMetadata.get().asFile.writeBytes(metadata)
    }

    private fun download(url: String, sha1: String? = null, size: Int? = null): ByteArray {
        val uri = URI.create(url)
        check(uri.scheme == "https") { "Expected a secure Minecraft asset URL: $uri" }
        val connection = uri.toURL().openConnection().apply {
            connectTimeout = 15_000
            readTimeout = 15_000
        }
        val limit = size ?: 2 * 1024 * 1024
        val bytes = connection.getInputStream().use { it.readNBytes(limit + 1) }
        check(bytes.size <= limit && (size == null || bytes.size == size)) { "Unexpected Minecraft metadata size: $uri" }
        if (sha1 != null) {
            val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes))
            check(digest == sha1) { "Minecraft metadata does not match its manifest: $uri" }
        }
        return bytes
    }
}

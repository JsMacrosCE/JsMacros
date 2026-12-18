import com.google.gson.JsonParser
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.util.zip.ZipFile

/** Offers version-matched completions without needing to launch a client or load a world. */
abstract class MinecraftTypeHints : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val minecraftResources: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val minecraftSources: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val languageMetadata: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val registryReport: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val fallbackHeader: RegularFileProperty

    @get:Input
    abstract val minecraftVersion: Property<String>

    /** Public target label used in generated comments, e.g. `26.1` instead of its compile patch. */
    @get:Input
    abstract val displayVersion: Property<String>

    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun generate() {
        val aliasesByPath = mapOf(
            "worldgen/biome" to "Biome",
            "recipe" to "RecipeId",
            "advancement" to "AdvancementId",
            "frog_variant" to "FrogVariant",
            "enchantment" to "EnchantmentId",
            "painting_variant" to "PaintingId",
            "damage_type" to "DamageTypeId",
            "jukebox_song" to "JukeboxSongId",
            "sulfur_cube_archetype" to "SulfurCubeArchetypeId",
            "dispense_behavior" to "DispenseBehaviorId",
            "block_sound_set" to "BlockSoundSetId",
            "block_transformer" to "BlockTransformerId",
            "tags/item" to "ItemTag",
            "tags/block" to "BlockTag",
            "tags/entity_type" to "MobTag",
            "tags/worldgen/biome" to "BiomeTag",
            "tags/fluid" to "FluidTag",
            "tags/damage_type" to "DamageTypeTag",
            "tags/block_sound_set" to "BlockSoundSetTag"
        ).mapKeys { (path, _) -> "data/minecraft/$path/" }
        val registriesByAlias = mapOf(
            "ItemId" to listOf("item"),
            "SoundId" to listOf("sound_event"),
            "FluidId" to listOf("fluid"),
            "BlockId" to listOf("block"),
            "EntityId" to listOf("entity_type"),
            "StatusEffectId" to listOf("mob_effect"),
            "VillagerProfession" to listOf("villager_profession"),
            "FeatureId" to listOf("worldgen/feature_type", "worldgen/feature"),
            "ParticleId" to listOf("particle_type"),
            "ParticleTypeId" to listOf("particle_type"),
            "StatTypeId" to listOf("stat_type"),
            "CustomStatId" to listOf("custom_stat"),
            "RecipeTypeId" to listOf("recipe_type"),
            "SensorTypeId" to listOf("sensor_type"),
            "PotionTypeId" to listOf("potion"),
            "VillagerTypeId" to listOf("villager_type"),
            "ActivityTypeId" to listOf("activity"),
            "ScreenHandlerId" to listOf("menu"),
            "BlockEntityTypeId" to listOf("block_entity_type"),
            "EntityAttributeId" to listOf("attribute"),
            "MemoryModuleTypeId" to listOf("memory_module_type"),
            "StructureFeatureId" to listOf("worldgen/structure_piece"),
            "PointOfInterestTypeId" to listOf("point_of_interest_type"),
            "GameEventName" to listOf("game_event")
        )
        val idsByAlias = mutableMapOf<String, MutableSet<String>>()
        val registries = registryReport.get().asFile.bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        for ((alias, keys) in registriesByAlias) {
            val registry = keys.firstNotNullOfOrNull { registries.getAsJsonObject("minecraft:$it") }
                ?: error("No registry for $alias in the Minecraft ${minecraftVersion.get()} report: $keys")
            idsByAlias[alias] = registry.getAsJsonObject("entries").keySet().toSortedSet()
        }
        ZipFile(minecraftResources.get().asFile).use { jar ->
            val preset = checkNotNull(jar.getEntry("data/minecraft/worldgen/world_preset/normal.json")) {
                "No normal world preset found in ${jar.name}"
            }
            jar.getInputStream(preset).bufferedReader().use { reader ->
                val dimensions = JsonParser.parseReader(reader).asJsonObject.getAsJsonObject("dimensions")
                idsByAlias["Dimension"] = dimensions.keySet().toSortedSet()
            }
            for (entry in jar.entries()) {
                val file = entry.name
                if (!file.startsWith("data/minecraft/") || !file.endsWith(".json")) continue
                val prefix = aliasesByPath.keys.firstOrNull { file.startsWith(it) } ?: continue
                val alias = aliasesByPath.getValue(prefix)
                val id = file.removePrefix(prefix).removeSuffix(".json")
                idsByAlias.getOrPut(alias) { sortedSetOf() }.add("minecraft:$id")
            }
        }
        check(idsByAlias["BiomeTag"]?.isNotEmpty() == true) {
            "No vanilla biome tags found in ${minecraftResources.get().asFile}"
        }
        val inputAliases = readVanillaInputAliases()
        idsByAlias.putAll(inputAliases)
        val fallbackLines = fallbackHeader.get().asFile.readLines()
        val aliases = aliasesByPath.values.toSet() + registriesByAlias.keys + inputAliases.keys + "Dimension"
        val aliasByDeclaration = aliases.associateBy { "type $it = string" }
        val missing = aliasByDeclaration.keys - fallbackLines.map { it.removeSuffix(";") }.toSet()
        check(missing.isEmpty()) {
            "Missing fallback types: $missing"
        }
        val display = displayVersion.orNull ?: minecraftVersion.get()
        val header = buildString {
            appendLine("// Vanilla TypeScript suggestions for Minecraft $display.")
            appendLine("// Custom IDs from mods and data packs are also accepted.")
            appendLine()
            for (line in fallbackLines) {
                val alias = aliasByDeclaration[line.removeSuffix(";")]
                if (alias == null) {
                    appendLine(line)
                } else {
                    appendLine("type $alias =")
                    idsByAlias[alias].orEmpty().forEach { appendLine("  | '$it'") }
                    appendLine("  | MinecraftRuntimeId<\"$alias\">")
                    appendLine("  | (string & {})")
                }
            }
        }
        output.get().asFile.writeText(header)
    }

    private fun readVanillaInputAliases(): Map<String, MutableSet<String>> {
        val (keyNames, bindNames) = ZipFile(minecraftSources.get().asFile).use { jar ->
            val input = jar.getInputStream(jar.getEntry("com/mojang/blaze3d/platform/InputConstants.java"))
                .bufferedReader().use { it.readText() }
            val options = jar.getInputStream(jar.getEntry("net/minecraft/client/Options.java"))
                .bufferedReader().use { it.readText() }
            // Read the declarations so generating headers does not load GLFW or SDL.
            val keys = Regex("""\baddKey\(\s*\w+,\s*"(key\.(?:keyboard|mouse)\.[\w.]+)"\s*,""")
                .findAll(input).map { it.groupValues[1] }.toSortedSet()
            // Exclude bindings that Options only includes in development runs.
            val devOnlyFields = Regex("""key\s*!=\s*this\.(\w+)\s*\|\|\s*SharedConstants\.DEBUG_ENABLED""")
                .findAll(options).map { it.groupValues[1] }.toSet()
            val binds = Regex("""(?:\b(\w+)\s*=\s*)?\bnew\s+(?:Toggle)?KeyMapping\(\s*"(key\.[\w.]+)"\s*,""")
                .findAll(options).filterNot { it.groupValues[1] in devOnlyFields }
                .map { it.groupValues[2] }.toSortedSet()
            keys to binds
        }
        val locales = languageMetadata.get().asFile.reader().use {
            JsonParser.parseReader(it).asJsonObject.getAsJsonObject("language").keySet().toSortedSet()
        }
        return mapOf("Key" to keyNames, "Bind" to bindNames, "Locale" to locales).also { aliases ->
            aliases.forEach { (alias, values) ->
                check(values.isNotEmpty()) {
                    "No vanilla suggestions for $alias on Minecraft ${displayVersion.orNull ?: minecraftVersion.get()}"
                }
            }
        }
    }
}

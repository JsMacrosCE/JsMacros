/** Additional suggestions exported by GenerateTypeHints.js */
interface MinecraftRuntimeIds {}
type MinecraftRuntimeId<K extends string> = K extends keyof MinecraftRuntimeIds
  ? Extract<MinecraftRuntimeIds[K], string>
  : never

type Key = string
type Bind = string
type Biome = string
type BiomeTag = string
type ItemId = string
type ItemTag = string
type SoundId = string
type FluidId = string
type FluidTag = string
type BlockId = string
type BlockTag = string
type MobTag = string
type EntityId = string;
type EntityTypeFromId<E> = EntityHelper;
type EntityIdToTypeMap = { [id: string]: EntityHelper }
type RecipeId = string
type Gamemode = 'survival' | 'creative' | 'adventure' | 'spectator' | (string & {})
type Dimension = string
type ScreenName = string & {} | HandledScreenName
type ScreenClass = string
type ActionResult = string
type DamageSource = string
type DamageTypeId = string
type DamageTypeTag = string
type JukeboxSongId = string
type SulfurCubeArchetypeId = string
type DispenseBehaviorId = string
type BlockSoundSetId = string
type BlockSoundSetTag = string
type BlockTransformerId = string
type StatusEffectId = string
type PistonBehaviour = 'NORMAL' | 'BLOCK' | 'PUSH_ONLY' | 'DESTROY' | 'IGNORE'
type EntityUnloadReason = 'KILLED' | 'DISCARDED' | 'UNLOADED_TO_CHUNK' | 'UNLOADED_WITH_PLAYER' | 'CHANGED_DIMENSION'
type BossBarColor = 'PINK' | 'BLUE' | 'RED' | 'GREEN' | 'YELLOW' | 'PURPLE' | 'WHITE'
type BossBarStyle = 'PROGRESS' | 'NOTCHED_6' | 'NOTCHED_10' | 'NOTCHED_12' | 'NOTCHED_20'
type TextClickAction = string
type TextHoverAction = string
type VillagerStyle = string
type VillagerProfession = string
type FeatureId = string
type PaintingId = string
type ParticleId = string
type StatTypeId = string
type CustomStatId = string
type RecipeTypeId = string
type SensorTypeId = string
type PotionTypeId = string
type AdvancementId = string
type ParticleTypeId = string
type VillagerTypeId = string
type ActivityTypeId = string
type ScreenHandlerId = string
type BlockEntityTypeId = string
type EntityAttributeId = string
type MemoryModuleTypeId = string
type StructureFeatureId = string
type PointOfInterestTypeId = string
type Locale = string
type KeyCategory = string
type SoundCategory = string
type GameEventName = string
type EnchantmentId = string
type EnchantmentRarity = string
type EnchantmentTargetType = string
type PacketName = string
type ParticleName = string
type DyeColorName =
  | 'white' | 'orange' | 'magenta' | 'light_blue' | 'yellow' | 'lime' | 'pink' | 'gray'
  | 'light_gray' | 'cyan' | 'purple' | 'blue' | 'brown' | 'green' | 'red' | 'black'
type DragonPhase = string
type DragonBodyPart = 'head' | 'neck' | 'body' | 'tail' | 'wing' | (string & {})
type AxolotlVariant = 'lucy' | 'wild' | 'gold' | 'cyan' | 'blue'
type FrogVariant = string
type LlamaVariant = 'creamy' | 'white' | 'brown' | 'gray'
type PandaGene = 'normal' | 'lazy' | 'worried' | 'playful' | 'brown' | 'weak' | 'aggressive'
type ParrotVariant = 'red_blue' | 'blue' | 'green' | 'yellow_blue' | 'gray'
type RabbitVariant = 'brown' | 'white' | 'black' | 'white_splotched' | 'gold' | 'salt' | 'evil'
type TropicalVariant =
  | 'kob' | 'sunstreak' | 'snooper' | 'dasher' | 'brinely' | 'spotty'
  | 'flopper' | 'stripey' | 'glitter' | 'blockfish' | 'betty' | 'clayfish'
type TropicalSize = 'SMALL' | 'LARGE'
type BoatType = string
type StatusEffectCategory = 'BENEFICIAL' | 'HARMFUL' | 'NEUTRAL'
type RecipeBookCategory = 'CRAFTING' | 'FURNACE' | 'BLAST_FURNACE' | 'SMOKER'
type BeaconStatusEffect = string
type FormattingColorName = string
type TeamCollisionRule = 'always' | 'never' | 'pushOtherTeams' | 'pushOwnTeam'
type TeamVisibilityRule = 'always' | 'never' | 'hideForOtherTeams' | 'hideForOwnTeam'

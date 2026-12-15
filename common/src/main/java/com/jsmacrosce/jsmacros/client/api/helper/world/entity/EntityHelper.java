package com.jsmacrosce.jsmacros.client.api.helper.world.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceParams;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.doclet.DocletReplaceTypeParams;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.api.math.Pos2D;
import com.jsmacrosce.jsmacros.api.math.Pos3D;
import com.jsmacrosce.jsmacros.client.access.IMixinEntity;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockDataHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.ChunkHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.DirectionHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.boss.EnderDragonEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.boss.WitherEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.ArmorStandEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.CushionEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.EndCrystalEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.ItemFrameEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.MannequinEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration.PaintingEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.display.BlockDisplayEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.display.DisplayEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.display.ItemDisplayEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.display.TextDisplayEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob.*;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other.AreaEffectCloudEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other.FallingBlockEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other.InteractionEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other.TntEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive.*;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other.ExperienceOrbEntityHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile.*;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle.*;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import com.jsmacrosce.jsmacros.util.ChunkPosCompat;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

//? if >=26.2 {
/*import net.minecraft.world.entity.monster.cubemob.MagmaCube;
*///? }

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
*///? } else {
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.Drowned;
//? }

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Bogged;
*///?} else {
import net.minecraft.world.entity.monster.AbstractSkeleton;
//?}

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.CopperGolem;
*///?}

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
*///?} else {
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
//? }

//? if 1.21.10 {
/*import net.minecraft.world.entity.animal.coppergolem.CopperGolem;
*///?}

//? if >=1.21.10 {
/*import net.minecraft.world.entity.decoration.Mannequin;
*///?}

//? if >=26.2 {
/*import net.minecraft.world.entity.monster.cubemob.SulfurCube;
*///?}

//? if >=26.3 {
/*import net.minecraft.world.entity.decoration.Cushion;
*///?}

//? if >=26.4 {
/*import net.minecraft.world.entity.monster.zombie.Frostbite;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
*///?}

//? if >1.21.5 {
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * Wraps a Minecraft entity for script access. Factories such as
 * {@code World.getEntities()} return the most specific supported helper subtype;
 * helpers wrap the live entity.
 * Use the global {@code EntityHelpers} types for inheritance-aware checks such as
 * {@code entity instanceof EntityHelpers.Horse}; {@link #is(String...)} instead
 * checks entity registry IDs.
 * <pre>
 * const nearby = World.getEntities(10);
 * if (nearby !== null) {
 *   for (const entity of nearby) {
 *     Chat.log(`${entity.getType()} at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the Minecraft entity wrapped by this helper
 * @author Wagyourtail
 */
@DocletCategory("Entities/Base Types")
@SuppressWarnings("unused")
public class EntityHelper<T extends Entity> extends BaseHelper<T> {

    protected EntityHelper(T e) {
        super(e);
    }

    /**
     * Gets the current position in world coordinates.
     * @return a copy of the position
     */
    public Pos3D getPos() {
        return new Pos3D(base.getX(), base.getY(), base.getZ());
    }

    /**
     * Gets the position interpolated between the previous and current ticks.
     * @param partialTicks the partial-tick interpolation fraction.
     * @return the interpolated position.
     */
    public Pos3D getPos(float partialTicks) {
        return new Pos3D(base.getPosition(partialTicks));
    }

    /**
     * Interpolated position, used for render-time placement.
     *
     * @since 2.1.0
     */
    @DocletIgnore
    public Pos3D getInterpolatedPos(float partialTicks) {
        return getPos(partialTicks);
    }

    /**
     * Gets the block position containing the current position. Coordinates are rounded down.
     * @return the block position.
     * @since 1.6.5
     */
    public BlockPosHelper getBlockPos() {
        return new BlockPosHelper(base.blockPosition());
    }

    /**
     * Gets the position of the eyes, which depends on the current pose.
     * @return the eye position.
     * @since 1.8.4
     */
    public Pos3D getEyePos() {
        return new Pos3D(base.getEyePosition().x, base.getEyePosition().y, base.getEyePosition().z);
    }

    /**
     * Gets the chunk coordinates as a {@link Pos2D}: x is chunk x and y is world chunk z.
     * @return the chunk coordinates.
     * @since 1.6.5
     */
    public Pos2D getChunkPos() {
        ChunkPos pos = base.chunkPosition();
        return new Pos2D(ChunkPosCompat.x(pos), ChunkPosCompat.z(pos));
    }

    /**
     * Gets the current x coordinate in world coordinates.
     * @return the x coordinate.
     * @since 1.0.8
     */
    public double getX() {
        return base.getX();
    }

    /**
     * Gets the current y coordinate in world coordinates.
     * @return the y coordinate.
     * @since 1.0.8
     */
    public double getY() {
        return base.getY();
    }

    /**
     * Gets the current z coordinate in world coordinates.
     * @return the z coordinate.
     * @since 1.0.8
     */
    public double getZ() {
        return base.getZ();
    }

    /**
     * Gets the eye-height offset for the current pose. Adding it to {@link #getY()} gives the eye
     * position's y coordinate.
     *
     * @return the current eye-height offset.
     * @since 1.2.8
     */
    public double getEyeHeight() {
        return base.getEyeHeight(base.getPose());
    }

    /**
     * Gets the pitch in degrees.
     *
     * @return the pitch in degrees.
     * @since 1.0.8
     */
    public float getPitch() {
        return base.getXRot();
    }

    /**
     * Gets the yaw in degrees, wrapped to the range {@code [-180, 180)}.
     *
     * @return the yaw in degrees.
     * @since 1.0.8
     */
    public float getYaw() {
        return Mth.wrapDegrees(base.getYRot());
    }

    /**
     * Gets the head yaw in degrees, wrapped to the range {@code [-180, 180)}. For a living entity
     * this is the direction its head faces, which can differ from {@link #getYaw()} while it looks
     * around.
     *
     * @return the head yaw in degrees
     * @since 2.4.0
     */
    public float getHeadYaw() {
        return Mth.wrapDegrees(base.getYHeadRot());
    }

    /**
     * Gets the current freezing buildup in ticks, such as from standing in powder snow.
     *
     * @return the current frozen ticks
     * @since 2.4.0
     */
    public int getTicksFrozen() {
        return base.getTicksFrozen();
    }

    /**
     * Gets how close the entity is to being fully frozen.
     *
     * @return a fraction from {@code 0} (unfrozen) to {@code 1} (fully frozen)
     * @since 2.4.0
     */
    public float getFreezeProgress() {
        return base.getPercentFrozen();
    }

    /**
     * Gets the number of frozen ticks needed before it is fully frozen.
     *
     * @return the ticks required to fully freeze
     * @since 2.4.0
     */
    public int getTicksRequiredToFreeze() {
        return base.getTicksRequiredToFreeze();
    }

    /**
     * Checks whether the freezing counter has reached the fully frozen threshold.
     *
     * @return whether fully frozen
     * @since 2.4.0
     */
    public boolean isFullyFrozen() {
        return base.isFullyFrozen();
    }

    /**
     * Checks whether it can be frozen.
     *
     * @return whether freezing can affect it
     * @since 2.4.0
     */
    public boolean canFreeze() {
        return base.canFreeze();
    }

    /**
     * Gets the displayed name as text, including its styling or custom name. Before 1.6.4, this
     * returned a {@code String}.
     *
     * @return the displayed name.
     * @since 1.0.2
     */
    public TextHelper getName() {
        return TextHelper.wrap(base.getName());
    }

    /**
     * Gets the entity type's registry id, including its namespace.
     *
     * @return the type's registry id
     */
    @DocletReplaceReturn("EntityId")
    public String getType() {
        return EntityType.getKey(base.getType()).toString();
    }

    /**
     * Gets the full ids of the entity type's tags, sorted. Tags can differ between data packs.
     *
     * @return the entity type tag ids
     * @since 2.4.0
     */
    @DocletReplaceReturn("JavaList<MobTag>")
    public List<String> getTypeTags() {
        return base.getType().builtInRegistryHolder().tags()
                .map(tag -> tag.location().toString())
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Checks whether the type is in the supplied entity type tag. Unknown tags and tags from
     * other registries return {@code false}.
     *
     * @param tag the entity type tag id, optionally prefixed with {@code #} or missing its namespace
     * @return whether the type is in the tag
     * @since 2.4.0
     */
    @DocletReplaceParams("tag: TagArgument<MobTag>")
    public boolean hasTypeTag(String tag) {
        String id = tag.startsWith("#") ? tag.substring(1) : tag;
        return base.getType().builtInRegistryHolder().is(
                TagKey.create(Registries.ENTITY_TYPE, RegistryHelper.parseIdentifier(id)));
    }

    /**
     * Checks whether the entity type matches any of the given IDs.
     *
     * @param types entity type IDs; the namespace defaults to {@code minecraft}
     * @return whether any ID matches, or {@code false} if no IDs are given
     * @since 1.9.0
     */
    @DocletReplaceTypeParams("E extends CanOmitNamespace<EntityId>")
    @DocletReplaceParams("...anyOf: JavaVarArgs<E>")
    @DocletReplaceReturn("this is EntityTypeFromId<E>")
    public boolean is(String ...types) {
        return Arrays.stream(types).map(RegistryHelper::parseNameSpace).anyMatch(getType()::equals);
    }

    /**
     * Checks whether it is currently glowing. The outline color is read separately with
     * {@link #getGlowingColor()}.
     *
     * @return whether glowing
     * @since 1.1.9
     */
    public boolean isGlowing() {
        return base.isCurrentlyGlowing();
    }

    /**
     * Checks whether it is in lava.
     *
     * @return whether in lava
     * @since 1.1.9
     */
    public boolean isInLava() {
        return base.isInLava();
    }

    /**
     * Checks whether the entity is on fire.
     *
     * @return whether on fire
     * @since 1.1.9
     */
    public boolean isOnFire() {
        return base.isOnFire();
    }

    /**
     * Checks whether the shift-key-down state is set.
     *
     * @return whether sneaking
     * @since 1.8.4
     */
    public boolean isSneaking() {
        return base.isShiftKeyDown();
    }

    /**
     * Checks whether the sprinting state is set.
     *
     * @return whether sprinting
     * @since 1.8.4
     */
    public boolean isSprinting() {
        return base.isSprinting();
    }

    /**
     * Gets the vehicle being ridden.
     *
     * @return the vehicle, or {@code null} if there is none
     * @since 1.2.5
     */
    @Nullable
    public EntityHelper<?> getVehicle() {
        Entity parent = base.getVehicle();
        if (parent != null) {
            return EntityHelper.create(parent);
        }
        return null;
    }

    /**
     * Traces forward from the entity to find a block.
     *
     * @param distance how far to reach, in blocks
     * @param fluid    whether fluids should be traced through and against
     * @return the block being looked at, or {@code null} if the trace misses or hits void air
     * @since 1.9.0
     */
    @Nullable
    public BlockDataHelper rayTraceBlock(double distance, boolean fluid) {
        BlockHitResult h = (BlockHitResult) base.pick(distance, 0, fluid);
        if (h.getType() == HitResult.Type.MISS) {
            return null;
        }
        BlockState b = base.level().getBlockState(h.getBlockPos());
        BlockEntity t = base.level().getBlockEntity(h.getBlockPos());
        if (b.getBlock().equals(Blocks.VOID_AIR)) {
            return null;
        }
        return new BlockDataHelper(b, t, h.getBlockPos());
    }


    /**
     * Gets the pickable entity hit by the targeting trace.
     *
     * @param distance how far to reach, in blocks
     * @return the hit entity, or {@code null} if no entity is hit within the distance
     * @since 1.9.0
     */
    @Nullable
    public EntityHelper<?> rayTraceEntity(int distance) {
        return DebugRenderer.getTargetedEntity(base, distance).map(EntityHelper::create).orElse(null);
    }

    /**
     * Gets the passengers.
     *
     * @return the passengers, or {@code null} if there are none
     * @since 1.2.5
     */
    @Nullable
    public List<EntityHelper<?>> getPassengers() {
        List<EntityHelper<?>> entities = base.getPassengers().stream().map(EntityHelper::create).collect(Collectors.toList());
        return entities.size() == 0 ? null : entities;

    }

    /**
     * Gets a newly serialized NBT compound excluding the entity ID.
     *
     * @return the serialized NBT
     * @since 1.2.8, was a {@link String} until 1.5.0
     */
    public NBTElementHelper.NBTCompoundHelper getNBT() {
        //? if >1.21.5 {
        ValueOutput view = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING,
                Objects.requireNonNull(Minecraft.getInstance().getConnection()).registryAccess()
        );
        base.saveWithoutId(view);
        CompoundTag nbt = ((TagValueOutput) view).buildResult();
        //?} else {
        /*CompoundTag nbt = new CompoundTag();
        base.saveWithoutId(nbt);
        *///?}

        return NBTElementHelper.wrapCompound(nbt);
    }

    /**
     * Sets the custom name.
     *
     * @param name the name to set, or {@code null} to clear it
     * @return self for chaining
     * @since 1.6.4
     */
    public EntityHelper<T> setCustomName(@Nullable TextHelper name) {
        if (name == null) {
            base.setCustomName(null);
        } else {
            base.setCustomName(name.getRaw());
        }
        return this;
    }

    /**
     * Sets whether the custom name is always visible.
     *
     * @param b whether the name should always be shown
     * @return self for chaining
     * @since 1.8.0
     */
    public EntityHelper<T> setCustomNameVisible(boolean b) {
        base.setCustomNameVisible(b);
        return this;
    }

    /**
     * Sets the client-side glow color. This overrides the drawing color; the team color stays
     * the same.
     *
     * @param color the packed rgb color to glow in
     * @return self for chaining
     */
    public EntityHelper<T> setGlowingColor(int color) {
        ((IMixinEntity) base).jsmacros_setGlowingColor(color);
        return this;
    }

    /**
     * Restores the team-derived glow color after {@link #setGlowingColor(int)}. Use
     * {@link #resetGlowing()} to restore the game's glow decision.
     *
     * @return self for chaining
     */
    public EntityHelper<T> resetGlowingColor() {
        ((IMixinEntity) base).jsmacros_resetColor();
        return this;
    }

    /**
     * Gets the team color. A color set by {@link #setGlowingColor(int)} overrides the drawing
     * color; this value stays the team color.
     *
     * @return the team color as a packed rgb value, or {@code 0} if there is no team color
     * @since 1.8.2
     */
    public int getGlowingColor() {
        return base.getTeamColor();
    }

    /**
     * Forces the client-side glow outline on or off, overriding the game's normal decision.
     * {@link #resetGlowing()} restores the game's decision.
     *
     * @param val whether it should glow
     * @return self for chaining
     * @since 1.1.9
     */
    public EntityHelper<T> setGlowing(boolean val) {
        ((IMixinEntity) base).jsmacros_setForceGlowing(val ? 2 : 0);
        return this;
    }

    /**
     * Restores the game's glow decision. Use {@link #resetGlowingColor()} to restore the
     * team-derived color.
     *
     * @return self for chaining
     * @since 1.6.3
     */
    public EntityHelper<T> resetGlowing() {
        ((IMixinEntity) base).jsmacros_setForceGlowing(1);
        return this;
    }

    /**
     * Checks whether it is alive.
     *
     * @return whether alive
     * @since 1.2.8
     */
    public boolean isAlive() {
        return base.isAlive();
    }

    /**
     * Gets the UUID as a string.
     *
     * @return the UUID
     * @since 1.6.5
     */
    public String getUUID() {
        return base.getUUID().toString();
    }

    /**
     * Gets the maximum air supply.
     *
     * @return the maximum air supply in ticks
     * @since 1.8.4
     */
    public int getMaxAir() {
        return base.getMaxAirSupply();
    }

    /**
     * Gets the current air supply.
     *
     * @return the current air supply in ticks
     * @since 1.8.4
     */
    public int getAir() {
        return base.getAirSupply();
    }

    /**
     * Gets horizontal movement since the previous tick.
     *
     * @return the current speed in blocks per second
     * @since 1.8.4
     */
    public double getSpeed() {
        double dx = Math.abs(base.getX() - base.xo);
        double dz = Math.abs(base.getZ() - base.zo);
        return Math.sqrt(dx * dx + dz * dz) * 20;
    }

    /**
     * Gets the horizontal cardinal direction corresponding to the yaw.
     *
     * @return the direction being faced, rounded to the nearest 90 degrees
     * @since 1.8.4
     */
    public DirectionHelper getFacingDirection() {
        return new DirectionHelper(base.getDirection());
    }

    /**
     * Gets the three-dimensional distance to another entity, measured between positions.
     *
     * @param entity the entity to measure to
     * @return the distance in blocks
     * @since 1.8.4
     */
    public float distanceTo(EntityHelper<?> entity) {
        return base.distanceTo(entity.getRaw());
    }

    /**
     * Gets the distance from the current position to the center of the block.
     *
     * @param pos the position to measure to
     * @return the distance in blocks
     * @since 1.8.4
     */
    public double distanceTo(BlockPosHelper pos) {
        return Math.sqrt(pos.getRaw().distToCenterSqr(base.position()));
    }

    /**
     * Gets the three-dimensional distance from the current position to the given position.
     *
     * @param pos the position to measure to
     * @return the distance in blocks
     * @since 1.8.4
     */
    public double distanceTo(Pos3D pos) {
        return Math.sqrt(base.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()));
    }

    /**
     * Gets the three-dimensional distance from the current position to the given coordinates.
     *
     * @param x the x coordinate to measure to
     * @param y the y coordinate to measure to
     * @param z the z coordinate to measure to
     * @return the distance in blocks
     * @since 1.8.4
     */
    public double distanceTo(double x, double y, double z) {
        return Math.sqrt(base.distanceToSqr(x, y, z));
    }

    /**
     * Gets a copy of the current movement vector, in blocks per tick.
     *
     * @return the velocity vector
     * @since 1.8.4
     */
    public Pos3D getVelocity() {
        return new Pos3D(base.getDeltaMovement().x, base.getDeltaMovement().y, base.getDeltaMovement().z);
    }

    /**
     * Gets the chunk containing the block position.
     *
     * @return the chunk helper for the current chunk
     * @since 1.8.4
     */
    public ChunkHelper getChunk() {
        return new ChunkHelper(base.level().getChunk(base.blockPosition()));
    }

    /**
     * Gets the biome at the block position in the client's current world.
     *
     * @return the biome registry ID, including its namespace
     * @since 1.8.4
     */
    @DocletReplaceReturn("Biome")
    public String getBiome() {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BIOME).getKey(Minecraft.getInstance().level.getBiome(base.blockPosition()).value()).toString();
    }

    /**
     * Gets a diagnostic string containing the helper's runtime class name, the representation of
     * its {@link #getName()} text helper, and its entity type ID.
     * @return a diagnostic representation
     */
    @Override
    public String toString() {
        return String.format("%s:{\"name\": \"%s\", \"type\": \"%s\"}", getClass().getSimpleName(), this.getName(), this.getType());
    }

    /**
     * Wraps a Minecraft entity in the most specific supported helper subtype. Throws
     * {@link NullPointerException} if {@code e} is {@code null}.
     *
     * @param e the Minecraft entity to wrap
     * @return the helper subtype matching the entity, or a plain {@code EntityHelper} if no more
     *         specific helper applies
     */
    public static EntityHelper<?> create(@NotNull Entity e) {
        Objects.requireNonNull(e, "Entity cannot be null.");

        // Players
        if (e instanceof LocalPlayer) {
            return new ClientPlayerEntityHelper<>((LocalPlayer) e);
        }
        if (e instanceof Player) {
            return new PlayerEntityHelper<>((Player) e);
        }

        if (e instanceof Mob mob) {
            // Merchants
            if (e instanceof Villager) {
                return new VillagerEntityHelper((Villager) e);
            }
            if (e instanceof AbstractVillager) {
                return new MerchantEntityHelper<>((AbstractVillager) e);
            }

            // Bosses
            if (e instanceof EnderDragon) {
                return new EnderDragonEntityHelper(((EnderDragon) e));
            } else if (e instanceof WitherBoss) {
                return new WitherEntityHelper(((WitherBoss) e));
            }

            // Hostile mobs
            if (e instanceof AbstractPiglin) {
                if (e instanceof Piglin) {
                    return new PiglinEntityHelper(((Piglin) e));
                } else {
                    return new AbstractPiglinEntityHelper<>(((AbstractPiglin) e));
                }
            } else if (e instanceof Creeper) {
                return new CreeperEntityHelper(((Creeper) e));
            } else if (e instanceof Zombie) {
                //? if >=26.4 {
                /*if (e instanceof Frostbite) {
                    return new FrostbiteEntityHelper(((Frostbite) e));
                }
                *///?}
                if (e instanceof Drowned) {
                    return new DrownedEntityHelper(((Drowned) e));
                } else if (e instanceof ZombieVillager) {
                    return new ZombieVillagerEntityHelper(((ZombieVillager) e));
                } else {
                    return new ZombieEntityHelper<>(((Zombie) e));
                }
            } else if (e instanceof EnderMan) {
                return new EndermanEntityHelper(((EnderMan) e));
            } else if (e instanceof Ghast) {
                return new GhastEntityHelper(((Ghast) e));
            } else if (e instanceof Blaze) {
                return new BlazeEntityHelper(((Blaze) e));
            } else if (e instanceof Guardian) {
                return new GuardianEntityHelper(((Guardian) e));
            } else if (e instanceof Phantom) {
                return new PhantomEntityHelper(((Phantom) e));
            } else if (e instanceof AbstractIllager) {
                if (e instanceof Vindicator) {
                    return new VindicatorEntityHelper(((Vindicator) e));
                } else if (e instanceof Pillager) {
                    return new PillagerEntityHelper(((Pillager) e));
                } else if (e instanceof SpellcasterIllager) {
                    return new SpellcastingIllagerEntityHelper<>(((SpellcasterIllager) e));
                } else {
                    return new IllagerEntityHelper<>(((AbstractIllager) e));
                }
            } else if (e instanceof Shulker) {
                return new ShulkerEntityHelper(((Shulker) e));
            } else if (e instanceof Slime) {
                return new SlimeEntityHelper(((Slime) e));
            } else if (e instanceof Spider) {
                return new SpiderEntityHelper(((Spider) e));
            } else if (e instanceof Vex) {
                return new VexEntityHelper(((Vex) e));
            } else if (e instanceof Warden) {
                return new WardenEntityHelper(((Warden) e));
            } else if (e instanceof Witch) {
                return new WitchEntityHelper(((Witch) e));
            } else if (e instanceof Creaking) {
                return new CreakingEntityHelper(((Creaking) e));
            } else if (e instanceof Breeze) {
                return new BreezeEntityHelper(((Breeze) e));
            } else if (e instanceof Bogged) {
                return new BoggedEntityHelper(((Bogged) e));
            } else if (e instanceof AbstractSkeleton) {
                return new SkeletonEntityHelper(((AbstractSkeleton) e));
            }
            //? if >=1.21.10 {
            /*if (e instanceof CopperGolem) {
                return new CopperGolemEntityHelper(((CopperGolem) e));
            }
            *///? }
            //? if >=26.2 {
            /*if (e instanceof SulfurCube) {
                return new SulfurCubeEntityHelper(((SulfurCube) e));
            }
            *///? }
            //? if >=26.2 {
            /*if (mob instanceof MagmaCube magmaCube) {
                return new SlimeEntityHelper(magmaCube);
            }
            *///? }

            // Animals
            if (e instanceof Animal) {
                //? if >=1.21.11 {
                /*if (e instanceof AbstractNautilus nautilus) {
                    return new NautilusEntityHelper(nautilus);
                }
                *///? }
                if (e instanceof Camel) {
                    return new CamelEntityHelper(((Camel) e));
                } else if (e instanceof Sniffer) {
                    return new SnifferEntityHelper(((Sniffer) e));
                } else if (e instanceof Armadillo) {
                    return new ArmadilloEntityHelper(((Armadillo) e));
                }
                //? if >=1.21.6 {
                if (e instanceof HappyGhast) {
                    return new HappyGhastEntityHelper(((HappyGhast) e));
                }
                //? }
                if (e instanceof AbstractHorse) {
                    if (e instanceof Horse) {
                        return new HorseEntityHelper(((Horse) e));
                    } else if (e instanceof AbstractChestedHorse) {
                        if (e instanceof Llama) {
                            return new LlamaEntityHelper<>(((Llama) e));
                        } else {
                            return new DonkeyEntityHelper<>(((AbstractChestedHorse) e));
                        }
                    } else {
                        return new AbstractHorseEntityHelper<>(((AbstractHorse) e));
                    }
                } else if (e instanceof Axolotl) {
                    return new AxolotlEntityHelper(((Axolotl) e));
                } else if (e instanceof Bee) {
                    return new BeeEntityHelper(((Bee) e));
                } else if (e instanceof Fox) {
                    return new FoxEntityHelper(((Fox) e));
                } else if (e instanceof Frog) {
                    return new FrogEntityHelper(((Frog) e));
                } else if (e instanceof Goat) {
                    return new GoatEntityHelper(((Goat) e));
                } else if (e instanceof MushroomCow) {
                    return new MooshroomEntityHelper(((MushroomCow) e));
                } else if (e instanceof Ocelot) {
                    return new OcelotEntityHelper(((Ocelot) e));
                } else if (e instanceof Panda) {
                    return new PandaEntityHelper(((Panda) e));
                } else if (e instanceof Pig) {
                    return new PigEntityHelper(((Pig) e));
                } else if (e instanceof Cow) {
                    return new CowEntityHelper(((Cow) e));
                } else if (e instanceof Chicken) {
                    return new ChickenEntityHelper(((Chicken) e));
                } else if (e instanceof PolarBear) {
                    return new PolarBearEntityHelper(((PolarBear) e));
                } else if (e instanceof Rabbit) {
                    return new RabbitEntityHelper(((Rabbit) e));
                } else if (e instanceof Sheep) {
                    return new SheepEntityHelper(((Sheep) e));
                } else if (e instanceof Strider) {
                    return new StriderEntityHelper(((Strider) e));
                } else if (e instanceof TamableAnimal) {
                    if (e instanceof Cat) {
                        return new CatEntityHelper(((Cat) e));
                    } else if (e instanceof Wolf) {
                        return new WolfEntityHelper(((Wolf) e));
                    } else if (e instanceof Parrot) {
                        return new ParrotEntityHelper(((Parrot) e));
                    } else {
                        return new TameableEntityHelper<>(((TamableAnimal) e));
                    }
                } else {
                    return new AnimalEntityHelper<>(((Animal) e));
                }
            }

            // Neutral mobs
            if (e instanceof Allay) {
                return new AllayEntityHelper(((Allay) e));
            } else if (e instanceof Bat) {
                return new BatEntityHelper(((Bat) e));
            } else if (e instanceof Dolphin) {
                return new DolphinEntityHelper(((Dolphin) e));
            } else if (e instanceof IronGolem) {
                return new IronGolemEntityHelper(((IronGolem) e));
            } else if (e instanceof SnowGolem) {
                return new SnowGolemEntityHelper(((SnowGolem) e));
            } else if (e instanceof Tadpole) {
                return new TadpoleEntityHelper(((Tadpole) e));
            } else if (e instanceof AbstractFish) {
                if (e instanceof Pufferfish) {
                    return new PufferfishEntityHelper(((Pufferfish) e));
                } else if (e instanceof TropicalFish) {
                    return new TropicalFishEntityHelper(((TropicalFish) e));
                } else if (e instanceof Salmon) {
                    return new SalmonEntityHelper(((Salmon) e));
                } else {
                    return new FishEntityHelper<>(((AbstractFish) e));
                }
            }
            return new MobEntityHelper<>(mob);
        }

        // Projectiles
        if (e instanceof Projectile) {
            if (e instanceof Arrow) {
                return new ArrowEntityHelper(((Arrow) e));
            } else if (e instanceof SpectralArrow) {
                // Spectral arrows use the same helper; getColor() returns -1 for them.
                return new ArrowEntityHelper(((SpectralArrow) e));
            } else if (e instanceof ThrownTrident) {
                return new TridentEntityHelper(((ThrownTrident) e));
            } else if (e instanceof FireworkRocketEntity) {
                return new FireworkRocketEntityHelper(((FireworkRocketEntity) e));
            } else if (e instanceof AbstractThrownPotion) {
                return new ThrownPotionEntityHelper<>(((AbstractThrownPotion) e));
            //? if >=26.4 {
            /*} else if (e instanceof IceBall) {
                return new IceBallEntityHelper(((IceBall) e));
            *///?}
            } else if (e instanceof ThrowableItemProjectile) {
                return new ThrowableItemProjectileEntityHelper<>(((ThrowableItemProjectile) e));
            } else if (e instanceof LargeFireball || e instanceof SmallFireball) {
                return new FireballEntityHelper<>(((Fireball) e));
            } else if (e instanceof AbstractWindCharge) {
                return new WindChargeEntityHelper<>(((AbstractWindCharge) e));
            } else if (e instanceof WitherSkull) {
                return new WitherSkullEntityHelper(((WitherSkull) e));
            } else if (e instanceof DragonFireball) {
                return new HurtingProjectileEntityHelper<>(((DragonFireball) e));
            } else if (e instanceof FishingHook) {
                return new FishingBobberEntityHelper(((FishingHook) e));
            }
            return new ProjectileEntityHelper<>(((Projectile) e));
        }

        // Decorations
        if (e instanceof ArmorStand) {
            return new ArmorStandEntityHelper(((ArmorStand) e));
        } else if (e instanceof EndCrystal) {
            return new EndCrystalEntityHelper(((EndCrystal) e));
        } else if (e instanceof ItemFrame) {
            return new ItemFrameEntityHelper(((ItemFrame) e));
        } else if (e instanceof Painting) {
            return new PaintingEntityHelper(((Painting) e));
        }
        //? if >=1.21.10 {
        /*if (e instanceof Mannequin) {
            return new MannequinEntityHelper(((Mannequin) e));
        }
        *///? }
        //? if >=26.3 {
        /*if (e instanceof Cushion) {
            return new CushionEntityHelper(((Cushion) e));
        }
        *///? }

        // Vehicles
        if (e instanceof AbstractBoat) {
            return new BoatEntityHelper(((AbstractBoat) e));
        } else if (e instanceof AbstractMinecart) {
            if (e instanceof MinecartChest) {
                return new ChestMinecartEntityHelper(((MinecartChest) e));
            } else if (e instanceof MinecartHopper) {
                return new HopperMinecartEntityHelper(((MinecartHopper) e));
            } else if (e instanceof MinecartSpawner) {
                return new SpawnerMinecartEntityHelper(((MinecartSpawner) e));
            } else if (e instanceof MinecartCommandBlock) {
                return new CommandBlockMinecartEntityHelper(((MinecartCommandBlock) e));
            } else if (e instanceof MinecartFurnace) {
                return new FurnaceMinecartEntityHelper(((MinecartFurnace) e));
            } else if (e instanceof MinecartTNT) {
                return new TntMinecartEntityHelper(((MinecartTNT) e));
            } else if (e instanceof Minecart) {
                return new MinecartEntityHelper(((Minecart) e));
            }
            return new AbstractMinecartEntityHelper<>(((AbstractMinecart) e));
        }

        // Other entities
        if (e instanceof AreaEffectCloud) {
            return new AreaEffectCloudEntityHelper(((AreaEffectCloud) e));
        } else if (e instanceof FallingBlockEntity) {
            return new FallingBlockEntityHelper(((FallingBlockEntity) e));
        } else if (e instanceof PrimedTnt) {
            return new TntEntityHelper(((PrimedTnt) e));
        } else if (e instanceof EyeOfEnder) {
            return new EyeOfEnderEntityHelper(((EyeOfEnder) e));
        } else if (e instanceof ExperienceOrb) {
            return new ExperienceOrbEntityHelper(((ExperienceOrb) e));
        }

        if (e instanceof LivingEntity) {
            return new LivingEntityHelper<>((LivingEntity) e);
        }
        if (e instanceof ItemEntity) {
            return new ItemEntityHelper((ItemEntity) e);
        }
        if (e instanceof Display) {
            if (e instanceof Display.ItemDisplay) {
                return new ItemDisplayEntityHelper((Display.ItemDisplay) e);
            } else if (e instanceof Display.TextDisplay) {
                return new TextDisplayEntityHelper((Display.TextDisplay) e);
            } else if (e instanceof Display.BlockDisplay) {
                return new BlockDisplayEntityHelper((Display.BlockDisplay) e);
            }
            return new DisplayEntityHelper<>((Display) e);
        }
        if (e instanceof Interaction) {
            return new InteractionEntityHelper((Interaction) e);
        }
        return new EntityHelper<>(e);
    }

    /**
     * Casts this helper to a local-player helper. Use
     * {@code instanceof EntityHelpers.ClientPlayer} to test first; casting another entity throws
     * {@code ClassCastException}.
     *
     * @return this helper as a local-player helper
     * @since 1.6.3
     */
    public ClientPlayerEntityHelper<?> asClientPlayer() {
        return (ClientPlayerEntityHelper<?>) this;
    }

    /**
     * Casts this helper to a player helper. Use {@code instanceof EntityHelpers.Player} to test
     * first; casting another entity throws {@code ClassCastException}.
     *
     * @return this helper as a player helper
     * @since 1.6.3
     */
    public PlayerEntityHelper<?> asPlayer() {
        return (PlayerEntityHelper<?>) this;
    }

    /**
     * Casts this helper to a villager helper. Use {@code instanceof EntityHelpers.Villager} to
     * test first; wandering traders use {@link #asMerchant()}. Casting another entity throws
     * {@code ClassCastException}.
     *
     * @return this helper as a villager helper
     * @since 1.6.3
     */
    public VillagerEntityHelper asVillager() {
        return (VillagerEntityHelper) this;
    }

    /**
     * Casts this helper to a merchant helper. Villagers and other merchant entities,
     * including wandering traders, can be cast; the helper exposes merchant state. Use
     * {@code instanceof EntityHelpers.Merchant} to test for one.
     *
     * @return this helper as a merchant helper
     * @since 1.6.3
     */
    public MerchantEntityHelper<?> asMerchant() {
        return (MerchantEntityHelper<?>) this;
    }

    /**
     * Casts this helper to a living-entity helper, exposing living-entity state. Use
     * {@code instanceof EntityHelpers.Living} to test for one.
     *
     * @return this helper as a living-entity helper
     * @since 1.6.3
     */
    public LivingEntityHelper<?> asLiving() {
        return (LivingEntityHelper<?>) this;
    }

    /**
     * Casts this helper to an animal-entity helper. Use {@code instanceof EntityHelpers.Animal}
     * to test first; casting another entity throws {@code ClassCastException}.
     *
     * @return this helper as an animal-entity helper
     * @since 1.8.4
     */
    public LivingEntityHelper<?> asAnimal() {
        return (AnimalEntityHelper<?>) this;
    }

    /**
     * Casts this helper to an item-entity helper for a dropped item entity. Use
     * {@code instanceof EntityHelpers.Item} to test for one.
     *
     * @return this helper as an item-entity helper
     * @since 1.6.3
     */
    public ItemEntityHelper asItem() {
        return (ItemEntityHelper) this;
    }

    /**
     * Looks up the same UUID in the integrated server's level corresponding to this
     * entity's dimension. The lookup runs on the server thread; the returned helper
     * wraps a server-side entity and must only be accessed there. Returns {@code null}
     * if there is no integrated server, level, or matching loaded entity.
     *
     * @return the server-side helper, or {@code null} if the lookup finds no entity
     * @since 1.8.4
     */
    @Nullable
    public EntityHelper<?> asServerEntity() {
        Minecraft client = Minecraft.getInstance();
        if (!client.hasSingleplayerServer()) {
            return null;
        }
        var server = client.getSingleplayerServer();
        var dimension = base.level().dimension();
        var uuid = base.getUUID();
        Supplier<EntityHelper<?>> lookup = () -> {
            var level = server.getLevel(dimension);
            if (level == null) return null;
            Entity entity = level.getEntity(uuid);
            return entity == null ? null : create(entity);
        };
        try {
            return server.isSameThread() ? lookup.get() : server.submit(lookup).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted waiting for integrated server", e);
        } catch (Exception e) {
            throw new IllegalStateException("Could not look up entity on integrated server", e);
        }
    }

}

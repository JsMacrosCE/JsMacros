package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//? if >=26.2 {
/*import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SulfurCubeArchetype;

/^*
 * Describes one data-driven sulfur cube archetype, which changes how a cube moves, attacks and
 * sounds after it absorbs a matching item. More than one archetype can match, so use
 * {@link #getId()} to tell them apart.
 * <pre>
 * const cubes = World.getEntities(32, "sulfur_cube");
 * if (cubes !== null) {
 *   for (const cube of cubes) {
 *     if (!(cube instanceof EntityHelpers.SulfurCube)) continue;
 *     for (const archetype of cube.getMatchingArchetypes(cube.getAbsorbedItem())) {
 *       Chat.log(`${archetype.getId()} changes ${archetype.getAttributeModifiers().size()} attributes`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entities/Other Mobs")
public final class SulfurCubeArchetypeHelper extends BaseHelper<SulfurCubeArchetype> {
    @Nullable
    private final String id;

    @DocletIgnore
    public SulfurCubeArchetypeHelper(Holder<SulfurCubeArchetype> holder) {
        this(holder.value(), holder.unwrapKey().orElse(null));
    }

    @DocletIgnore
    public SulfurCubeArchetypeHelper(SulfurCubeArchetype base, @Nullable ResourceKey<SulfurCubeArchetype> key) {
        super(base);
        this.id = key == null ? null : key.identifier().toString();
    }

    /^*
     * Gets the registry id, captured when the helper is created.
     *
     * @return the archetype id, or {@code null} when not registry-backed
     ^/
    @Nullable
    @DocletReplaceReturn("SulfurCubeArchetypeId | null")
    public String getId() {
        return id;
    }

    /^*
     * Gets the attribute modifiers in declaration order.
     *
     * @return the configured attribute modifiers
     ^/
    public List<SulfurCubeArchetypeAttributeHelper> getAttributeModifiers() {
        return base.attributeModifiers().stream().map(SulfurCubeArchetypeAttributeHelper::new).toList();
    }

    /^*
     * Gets the location-based effects in declaration order. Each entry reports its optional
     * activation condition. These effects exist from 26.4; earlier targets return an empty list.
     *
     * @return the configured location-based effects
     ^/
    public List<SulfurCubeArchetypeEffectHelper> getLocationEffects() {
        //? if >=26.4 {
        /^return base.locationBasedEffects().stream().map(SulfurCubeArchetypeEffectHelper::new).toList();
        ^///?} else {
        return List.of();
        //?}
    }

    /^*
     * Gets the item IDs that select the archetype. A data pack can use a tag instead of
     * individual items; {@link #getItemTagId()} reports that tag.
     *
     * @return the item IDs, in registry order
     ^/
    @DocletReplaceReturn("JavaList<ItemId>")
    public List<String> getItemIds() {
        return base.items().stream()
                .map(item -> item.unwrapKey()
                        .map(key -> key.identifier().toString())
                        .orElseGet(item::getRegisteredName))
                .toList();
    }

    /^*
     * Gets the item tag that selects the archetype.
     *
     * @return the tag ID, or {@code null} when the archetype lists individual items
     ^/
    @Nullable
    @DocletReplaceReturn("ItemTag | null")
    public String getItemTagId() {
        return base.items().unwrapKey().map(key -> key.location().toString()).orElse(null);
    }

    /^*
     * Checks whether the cube floats.
     *
     * @return whether the cube is buoyant
     ^/
    public boolean isBuoyant() {
        return base.buoyant();
    }

    /^*
     * Checks whether absorbing the archetype lets the cube explode.
     *
     * @return whether an explosion is configured
     ^/
    public boolean hasExplosion() {
        return base.explosion().isPresent();
    }

    /^*
     * Gets the configured explosion power.
     *
     * @return the explosion power, or {@code null} when no explosion is configured
     ^/
    @Nullable
    public Integer getExplosionPower() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::power).orElse(null);
    }

    /^*
     * Checks whether the configured explosion causes fire.
     *
     * @return whether the explosion causes fire
     ^/
    public boolean doesExplosionCauseFire() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::causesFire).orElse(false);
    }

    /^*
     * Gets the configured explosion fuse length.
     *
     * @return the fuse in ticks, or {@code null} when no explosion is configured
     ^/
    @Nullable
    public Integer getExplosionFuse() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::fuse).orElse(null);
    }

    /^*
     * Checks whether touching the cube deals contact damage.
     *
     * @return whether contact damage is configured
     ^/
    public boolean hasContactDamage() {
        return base.contactDamage().isPresent();
    }

    /^*
     * Gets the configured contact damage type.
     *
     * @return the damage type ID, or {@code null} when no contact damage is configured
     ^/
    @Nullable
    @DocletReplaceReturn("DamageTypeId | null")
    public String getContactDamageTypeId() {
        return base.contactDamage()
                .flatMap(damage -> damage.damageType().unwrapKey()
                        .map(key -> key.identifier().toString()))
                .orElse(null);
    }

    /^*
     * Gets the minimum contact damage before the provider is sampled.
     *
     * @return the minimum damage, or zero when no contact damage is configured
     ^/
    public float getMinContactDamage() {
        return base.contactDamage().map(damage -> damage.amount().min()).orElse(0.0F);
    }

    /^*
     * Gets the maximum contact damage before the provider is sampled.
     *
     * @return the maximum damage, or zero when no contact damage is configured
     ^/
    public float getMaxContactDamage() {
        return base.contactDamage().map(damage -> damage.amount().max()).orElse(0.0F);
    }

    /^*
     * Gets the horizontal knockback power.
     *
     * @return the horizontal power
     ^/
    public float getKnockbackHorizontalPower() {
        return base.knockbackModifiers().horizontalPower();
    }

    /^*
     * Gets the vertical knockback power.
     *
     * @return the vertical power
     ^/
    public float getKnockbackVerticalPower() {
        return base.knockbackModifiers().verticalPower();
    }

    /^*
     * Gets the sound played when the cube is hit.
     *
     * @return the hit sound ID, or {@code null} on Minecraft 26.4 and later when no sound is
     *         configured
     ^/
    //? if >=26.4 {
    /^@Nullable
    ^///?}
    public String getHitSoundId() {
        //? if >=26.4 {
        /^return base.soundSettings().hitSound()
                .map(sound -> sound.unwrapKey()
                        .map(key -> key.identifier().toString())
                        .orElseGet(() -> sound.value().location().toString()))
                .orElse(null);
        ^///?} else {
        return base.soundSettings().hitSound().getRegisteredName();
        //?}
    }

    /^*
     * Gets the sound played when the cube is pushed.
     *
     * @return the push sound ID, or {@code null} on Minecraft 26.4 and later when no sound is
     *         configured
     ^/
    //? if >=26.4 {
    /^@Nullable
    ^///?}
    public String getPushSoundId() {
        //? if >=26.4 {
        /^return base.soundSettings().pushSound()
                .map(sound -> sound.unwrapKey()
                        .map(key -> key.identifier().toString())
                        .orElseGet(() -> sound.value().location().toString()))
                .orElse(null);
        ^///?} else {
        return base.soundSettings().pushSound().getRegisteredName();
        //?}
    }

    /^*
     * Gets the impulse threshold for the push sound.
     *
     * @return the threshold
     ^/
    public float getPushSoundImpulseThreshold() {
        return base.soundSettings().pushSoundImpulseThreshold();
    }

    /^*
     * Gets the cooldown between push sounds.
     *
     * @return the cooldown in seconds
     ^/
    public float getPushSoundCooldown() {
        return base.soundSettings().pushSoundCooldown();
    }

}
*///?} else {
@DocletIgnore
public final class SulfurCubeArchetypeHelper {
}
//?}

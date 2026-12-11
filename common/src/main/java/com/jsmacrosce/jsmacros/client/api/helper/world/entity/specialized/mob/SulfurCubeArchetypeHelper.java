package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//? if >=26.2 {
/*import net.minecraft.core.Holder;
import net.minecraft.world.entity.SulfurCubeArchetype;

/^*
 * Describes one data-driven sulfur cube archetype: the items that select it, its movement and
 * explosion behavior, contact damage, knockback and sounds.
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entity Helpers")
public final class SulfurCubeArchetypeHelper extends BaseHelper<SulfurCubeArchetype> {
    SulfurCubeArchetypeHelper(SulfurCubeArchetype base) {
        super(base);
    }

    /^*
     * Returns the item IDs that select this archetype. A data pack can use a tag instead of
     * individual items; {@link #getItemTagId()} reports that tag.
     *
     * @return the item IDs, in registry order
     ^/
    public List<String> getItemIds() {
        return base.items().stream().map(Holder::getRegisteredName).toList();
    }

    /^*
     * Returns the item tag that selects this archetype.
     *
     * @return the tag ID, or {@code null} when the archetype lists individual items
     ^/
    @Nullable
    public String getItemTagId() {
        return base.items().unwrapKey().map(key -> key.location().toString()).orElse(null);
    }

    /^*
     * Reports whether the sulfur cube floats in this archetype.
     *
     * @return {@code true} if the cube is buoyant
     ^/
    public boolean isBuoyant() {
        return base.buoyant();
    }

    /^*
     * Reports whether absorbing this archetype lets the cube explode.
     *
     * @return {@code true} if an explosion is configured
     ^/
    public boolean hasExplosion() {
        return base.explosion().isPresent();
    }

    /^*
     * Returns the configured explosion power.
     *
     * @return the explosion power, or {@code null} when no explosion is configured
     ^/
    @Nullable
    public Integer getExplosionPower() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::power).orElse(null);
    }

    /^*
     * Reports whether the configured explosion causes fire.
     *
     * @return {@code true} if the explosion causes fire; {@code false} when it does not or no
     *         explosion is configured
     ^/
    public boolean doesExplosionCauseFire() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::causesFire).orElse(false);
    }

    /^*
     * Returns the configured explosion fuse length.
     *
     * @return the fuse in ticks, or {@code null} when no explosion is configured
     ^/
    @Nullable
    public Integer getExplosionFuse() {
        return base.explosion().map(SulfurCubeArchetype.ExplosionData::fuse).orElse(null);
    }

    /^*
     * Reports whether touching this cube deals contact damage.
     *
     * @return {@code true} if contact damage is configured
     ^/
    public boolean hasContactDamage() {
        return base.contactDamage().isPresent();
    }

    /^*
     * Returns the configured contact damage type.
     *
     * @return the damage type ID, or {@code null} when no contact damage is configured
     ^/
    @Nullable
    public String getContactDamageTypeId() {
        return base.contactDamage().map(damage -> damage.damageType().getRegisteredName()).orElse(null);
    }

    /^*
     * Returns the minimum contact damage before the provider is sampled.
     *
     * @return the minimum damage, or zero when no contact damage is configured
     ^/
    public float getMinContactDamage() {
        return base.contactDamage().map(damage -> damage.amount().min()).orElse(0.0F);
    }

    /^*
     * Returns the maximum contact damage before the provider is sampled.
     *
     * @return the maximum damage, or zero when no contact damage is configured
     ^/
    public float getMaxContactDamage() {
        return base.contactDamage().map(damage -> damage.amount().max()).orElse(0.0F);
    }

    /^*
     * Returns the horizontal knockback power applied by this archetype.
     *
     * @return the horizontal power
     ^/
    public float getKnockbackHorizontalPower() {
        return base.knockbackModifiers().horizontalPower();
    }

    /^*
     * Returns the vertical knockback power applied by this archetype.
     *
     * @return the vertical power
     ^/
    public float getKnockbackVerticalPower() {
        return base.knockbackModifiers().verticalPower();
    }

    /^*
     * Returns the sound played when this cube is hit.
     *
     * @return the hit sound ID, or {@code null} on Minecraft 26.4 and later if there is no sound
     ^/
    //? if >=26.4 {
    /^@Nullable
    ^///?}
    public String getHitSoundId() {
        //? if >=26.4 {
        /^return base.soundSettings().hitSound().map(sound -> sound.value().location().toString()).orElse(null);
        ^///?} else {
        return base.soundSettings().hitSound().getRegisteredName();
        //?}
    }

    /^*
     * Returns the sound played when this cube is pushed.
     *
     * @return the push sound ID, or {@code null} on Minecraft 26.4 and later if there is no sound
     ^/
    //? if >=26.4 {
    /^@Nullable
    ^///?}
    public String getPushSoundId() {
        //? if >=26.4 {
        /^return base.soundSettings().pushSound().map(sound -> sound.value().location().toString()).orElse(null);
        ^///?} else {
        return base.soundSettings().pushSound().getRegisteredName();
        //?}
    }

    /^*
     * Returns the impulse threshold for the push sound.
     *
     * @return the threshold
     ^/
    public float getPushSoundImpulseThreshold() {
        return base.soundSettings().pushSoundImpulseThreshold();
    }

    /^*
     * Returns the cooldown between push sounds.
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

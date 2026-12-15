package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import org.jetbrains.annotations.Nullable;

//? if >=26.2 {
/*import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;

/^*
 * Describes one location-based effect configured by a sulfur cube archetype, together with the
 * optional loot condition that must pass before it applies. Archetypes list these effects in a
 * fixed order, which the enclosing list preserves.
 * <pre>
 * const cold = Client.getRegistryManager().getSulfurCubeArchetype("cold");
 * if (cold !== null) {
 *   for (const effect of cold.getLocationEffects()) {
 *     Chat.log(`${effect.getEffectTypeId()} ${effect.getConfig()?.asString()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entities/Other Mobs")
public final class SulfurCubeArchetypeEffectHelper extends BaseHelper<ConditionalEffect<EnchantmentLocationBasedEffect>> {
    SulfurCubeArchetypeEffectHelper(ConditionalEffect<EnchantmentLocationBasedEffect> base) {
        super(base);
    }

    /^*
     * Gets the registered effect type, such as {@code "minecraft:ignite"}.
     *
     * @return the effect type id, or {@code null} for an unregistered type
     ^/
    @Nullable
    public String getEffectTypeId() {
        var id = BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE.getKey(base.effect().codec());
        return id == null ? null : id.toString();
    }

    /^*
     * Gets the loot condition's registry id.
     *
     * @return the condition id, or {@code null} when there is no condition or it is inline
     * @since 2.4.0
     ^/
    @Nullable
    public String getConditionId() {
        //? if >=26.4 {
        /^return base.requirements()
                .flatMap(condition -> condition.getRegisteredNameIfPresent())
                .orElse(null);
        ^///?} else {
        return null;
        //?}
    }

    /^*
     * Checks whether a gating loot condition is present.
     *
     * @return whether a condition is present
     * @since 2.4.0
     ^/
    public boolean hasCondition() {
        return base.requirements().isPresent();
    }

    /^*
     * Gets the full encoded configuration as a detached NBT compound, including the effect body
     * and optional condition.
     *
     * @return the encoded configuration, or {@code null} when there is no connection or the
     *         effect cannot be encoded
     * @since 2.4.0
     ^/
    @Nullable
    public NBTElementHelper.NBTCompoundHelper getConfig() {
        try {
            Tag encoded = ConditionalEffect.codec(EnchantmentLocationBasedEffect.CODEC)
                    .encodeStart(RegistryHelper.getNbtOps(), base)
                    .result()
                    .orElse(null);
            return encoded instanceof CompoundTag compound
                    ? NBTElementHelper.wrapCompound(compound.copy())
                    : null;
        } catch (IllegalStateException noConnection) {
            return null;
        }
    }

}
*///?}

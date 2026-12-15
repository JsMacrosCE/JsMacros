package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.StatusEffectHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Describes an action configured to run when an item is consumed, such as applying status effects.
 * <pre>
 * const use = Player.getPlayer()?.getMainHand().getComponents().getConsumable();
 * if (use != null) {
 *   for (const effect of use.getEffects()) {
 *     const chance = effect.getApplyProbability();
 *     if (chance !== null) Chat.log(`${effect.getTypeId()}: ${Math.round(chance * 100)}% chance`);
 *   }
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Food and Potions")
public final class ConsumeEffectHelper extends BaseHelper<ConsumeEffect> {
    ConsumeEffectHelper(ConsumeEffect effect) {
        super(effect);
    }

    /** @return the registered effect type ID, such as {@code "minecraft:apply_effects"}, or {@code null} if unregistered */
    @Nullable
    public String getTypeId() {
        var id = BuiltInRegistries.CONSUME_EFFECT_TYPE.getKey(base.getType());
        return id == null ? null : id.toString();
    }

    /** @return copies of the status effects to apply, or {@code null} for other action types */
    @Nullable
    public List<StatusEffectHelper> getAppliedEffects() {
        if (base instanceof ApplyStatusEffectsConsumeEffect apply) {
            return apply.effects().stream().map(effect -> new StatusEffectHelper(new MobEffectInstance(effect))).toList();
        }
        return null;
    }

    /** @return the chance of applying the group of effects, from 0 to 1, or {@code null} for other action types */
    @Nullable
    public Float getApplyProbability() {
        return base instanceof ApplyStatusEffectsConsumeEffect apply ? apply.probability() : null;
    }

    /**
     * Lists the status effects selected by a removal action. Tags whose members are not loaded
     * have an empty list. An action that clears all effects is identified by its type ID instead.
     *
     * @return the selected status effect IDs, or {@code null} for other action types
     */
    @Nullable
    public List<String> getRemovedEffectIds() {
        if (base instanceof RemoveStatusEffectsConsumeEffect remove) {
            var effects = remove.effects();
            return effects.isBound() ? effects.stream().map(Holder::getRegisteredName).toList() : List.of();
        }
        return null;
    }

    /** @return the removal action's status effect tag ID without {@code "#"}, or {@code null} if no tag is used */
    @Nullable
    public String getRemovedEffectTagId() {
        if (base instanceof RemoveStatusEffectsConsumeEffect remove) {
            return remove.effects().unwrapKey().map(TagKey::location).map(Object::toString).orElse(null);
        }
        return null;
    }

    /** @return the teleport area's configured diameter in blocks, or {@code null} for other action types */
    @Nullable
    public Float getTeleportDiameter() {
        return base instanceof TeleportRandomlyConsumeEffect teleport ? teleport.diameter() : null;
    }

    /** @return the sound played by this action, or {@code null} for other action types */
    @Nullable
    public String getSoundId() {
        return base instanceof PlaySoundConsumeEffect play ? play.sound().value().location().toString() : null;
    }
}

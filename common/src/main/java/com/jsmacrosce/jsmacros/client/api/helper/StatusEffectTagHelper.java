package com.jsmacrosce.jsmacros.client.api.helper;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A status-effect tag selected by a command argument. A status-effect argument returns this
 * helper for tag input such as {@code #minecraft:...}; a single effect is returned as its id
 * string instead.
 * <pre>
 * const effect = ctx.getArg("effect");
 * if (typeof effect !== "string") {
 *   Chat.log(`${effect.getId()} has ${effect.getEffectIds().size()} effects`);
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Player/Status Effects and Damage")
@SuppressWarnings("unused")
public class StatusEffectTagHelper extends BaseHelper<HolderSet.Named<MobEffect>> {

    /**
     * Wraps a status-effect tag.
     *
     * @param base the tag to wrap
     */
    public StatusEffectTagHelper(HolderSet.Named<MobEffect> base) {
        super(base);
    }

    /**
     * Gets the tag id, including its namespace but without the leading {@code #}.
     *
     * @return the tag identifier
     */
    public String getId() {
        return base.key().location().toString();
    }

    /**
     * Gets the ids of the effects in this tag.
     *
     * @return the member effect identifiers
     */
    @DocletReplaceReturn("JavaList<StatusEffectId>")
    public List<String> getEffectIds() {
        return base.stream()
                .map(holder -> BuiltInRegistries.MOB_EFFECT.getKey(holder.value()).toString())
                .collect(Collectors.toList());
    }

    /**
     * Gets the effects in this tag as helpers with zero duration.
     *
     * @return the member effects
     */
    public List<StatusEffectHelper> getEffects() {
        return base.stream().map(holder -> new StatusEffectHelper(holder.value())).collect(Collectors.toList());
    }

    /**
     * Gets a diagnostic label containing the tag id.
     *
     * @return the diagnostic label
     */
    @Override
    public String toString() {
        return "StatusEffectTagHelper:{\"id\": \"" + getId() + "\"}";
    }

}

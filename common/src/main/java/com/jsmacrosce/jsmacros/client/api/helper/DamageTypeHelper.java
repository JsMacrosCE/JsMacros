package com.jsmacrosce.jsmacros.client.api.helper;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceParams;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Wraps a damage type from the connected server's registry so scripts can inspect its tags, such
 * as {@code minecraft:is_fire}. Tags describe the type itself, not the hit that caused a particular
 * damage.
 * <p>
 * Health-change events do not carry the damage source. Use an event that includes one, or look up
 * a type by id with {@link RegistryHelper#getDamageType(String)}, when the source matters.
 * <pre>
 * const fire = Client.getRegistryManager().getDamageType("minecraft:on_fire");
 * if (fire !== null) {
 *   Chat.log(`fire tags: ${fire.getTags().join(", ")}`);
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@SuppressWarnings("unused")
@DocletCategory("Player/Status Effects and Damage")
public class DamageTypeHelper extends BaseHelper<Holder<DamageType>> {

    /**
     * Wraps a damage type holder.
     *
     * @param base damage type holder to wrap
     */
    public DamageTypeHelper(Holder<DamageType> base) {
        super(base);
    }

    /**
     * Gets the damage type's registry id, including its namespace.
     *
     * @return the damage type id, or {@code "[unregistered]"} for a direct holder
     * @since 2.4.0
     */
    @DocletReplaceReturn("DamageTypeId | '[unregistered]'")
    public String getId() {
        return base.getRegisteredName();
    }

    /**
     * Gets the ids of the tags on this damage type, sorted. Tag membership is data-driven and can
     * differ between data packs.
     *
     * @return the damage type tag ids, or an empty list when the type has no tags
     * @since 2.4.0
     */
    @DocletReplaceReturn("JavaList<DamageTypeTag>")
    public List<String> getTags() {
        return base.tags()
                .map(tag -> tag.location().toString())
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Checks whether this damage type belongs to the tag. Unknown tags and tags from other
     * registries return {@code false}.
     *
     * @param tag the damage type tag id, optionally prefixed with {@code #} or missing its namespace
     * @return {@code true} if the damage type is in the tag
     * @since 2.4.0
     */
    @DocletReplaceParams("tag: TagArgument<DamageTypeTag>")
    public boolean hasTag(String tag) {
        String id = tag.startsWith("#") ? tag.substring(1) : tag;
        return base.is(TagKey.create(Registries.DAMAGE_TYPE, RegistryHelper.parseIdentifier(id)));
    }
}

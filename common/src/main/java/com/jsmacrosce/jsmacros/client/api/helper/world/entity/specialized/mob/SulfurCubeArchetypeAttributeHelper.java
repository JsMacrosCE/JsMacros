package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

//? if >=26.2 {
/*import net.minecraft.world.entity.SulfurCubeArchetype;

/^*
 * Describes one attribute modifier configured by a sulfur cube archetype. Archetypes can change
 * attributes such as movement speed while a cube has absorbed a matching item.
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entities/Other Mobs")
public final class SulfurCubeArchetypeAttributeHelper extends BaseHelper<SulfurCubeArchetype.AttributeEntry> {
    SulfurCubeArchetypeAttributeHelper(SulfurCubeArchetype.AttributeEntry base) {
        super(base);
    }

    /^*
     * Gets the attribute this modifier changes.
     *
     * @return the attribute's registry id
     ^/
    public String getAttributeId() {
        return base.attribute().getRegisteredName();
    }

    /^*
     * Gets the modifier's own id.
     *
     * @return the modifier id
     ^/
    public String getModifierId() {
        return base.modifier().id().toString();
    }

    /^*
     * Gets the modifier amount. Interpret it with {@link #getOperation()}.
     *
     * @return the modifier amount
     ^/
    public double getAmount() {
        return base.modifier().amount();
    }

    /^*
     * Gets the operation name, such as {@code "add_value"} or
     * {@code "add_multiplied_base"}.
     *
     * @return the operation name
     ^/
    public String getOperation() {
        return base.modifier().operation().getSerializedName();
    }

}
*///?}

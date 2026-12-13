package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DispenseBehavior;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/^*
 * Reads a dispenser behavior list from an item component or a registry entry. The steps keep the
 * order Minecraft tries them. Use {@link #getId()} to tell a named registry list from an inline
 * one; neither form is executed by this helper.
 * <pre>
 * const behaviors = Player.getPlayer()?.getMainHand().getComponents().getDispenseBehavior();
 * if (behaviors != null) Chat.log(`${behaviors.getSteps().size()} steps, inline: ${behaviors.isInline()}`);
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Enchantments")
public final class DispenseBehaviorListHelper extends BaseHelper<Holder<List<DispenseBehavior>>> {
    /^* Wraps a holder.
     * @param base the holder to wrap
     ^/
    @DocletIgnore
    public DispenseBehaviorListHelper(Holder<List<DispenseBehavior>> base) {
        super(base);
    }

    /^*
     * Reports whether this list is stored inline rather than named in the registry.
     *
     * @return {@code true} when the list has no registry ID
     ^/
    public boolean isInline() {
        return base.unwrapKey().isEmpty();
    }

    /^*
     * Gets the registry id of a named list.
     *
     * @return the registry id, or {@code null} when the list is inline
     ^/
    @Nullable
    @DocletReplaceReturn("DispenseBehaviorId | null")
    public String getId() {
        return base.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
    }

    /^*
     * Gets the steps in the order Minecraft tries them.
     *
     * @return the ordered behavior steps
     ^/
    public List<DispenseBehaviorHelper> getSteps() {
        return base.value().stream().map(DispenseBehaviorHelper::new).toList();
    }
}
*///?}

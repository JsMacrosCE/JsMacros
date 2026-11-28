package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.UseCooldown;
import org.jetbrains.annotations.Nullable;

/**
 * Reads the cooldown configured on a stack and the custom group of items that share it.
 * <pre>
 * const stack = Player.getPlayer()?.getMainHand();
 * if (stack != null) {
 *   const cooldown = stack.getComponents().getUseCooldown();
 *   if (cooldown !== null) Chat.log(`${cooldown.getGroupId() ?? stack.getItemId()}: ${cooldown.getDurationTicks()} ticks`);
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Enchantments")
public final class UseCooldownHelper extends BaseHelper<UseCooldown> {
    UseCooldownHelper(UseCooldown cooldown) {
        super(cooldown);
    }

    /** @return the configured cooldown duration in seconds */
    public float getDurationSeconds() {
        return base.seconds();
    }

    /** @return the configured duration after Minecraft converts it to ticks */
    public int getDurationTicks() {
        return base.ticks();
    }

    /** @return the configured group ID, or {@code null} if Minecraft uses the item's ID */
    @Nullable
    public String getGroupId() {
        return base.cooldownGroup().map(Object::toString).orElse(null);
    }
}

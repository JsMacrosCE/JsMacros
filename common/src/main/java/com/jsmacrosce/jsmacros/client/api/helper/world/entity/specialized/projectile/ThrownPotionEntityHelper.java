package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.PotionContentsHelper;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
*///? } else {
import net.minecraft.world.entity.projectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.ThrownSplashPotion;
//? }

/**
 * A splash or lingering potion projectile. The carried stack holds the potion contents that the
 * projectile will apply on impact.
 * <pre>
 * const potions = World.getEntities(32, "splash_potion", "lingering_potion");
 * if (potions !== null) {
 *   for (const entity of potions) {
 *     if (!(entity instanceof EntityHelpers.ThrownPotion)) continue;
 *     const contents = entity.getPotionContents();
 *     if (contents !== null && entity.isLingering()) {
 *       Chat.log(`lingering ${contents.getPotionId()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @param <T> the thrown potion type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class ThrownPotionEntityHelper<T extends AbstractThrownPotion> extends ThrowableItemProjectileEntityHelper<T> {

    /**
     * Wraps the supplied thrown potion and retains its reference for this helper.
     *
     * @param base the thrown potion to wrap
     */
    public ThrownPotionEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the potion contents stored on the projectile's item stack.
     *
     * @return the potion contents, or {@code null} when the stack has no potion component
     */
    @Nullable
    public PotionContentsHelper getPotionContents() {
        return new ItemStackHelper(base.getItem()).getComponents().getPotionContents();
    }

    /**
     * Returns whether this is a lingering potion, which leaves a cloud after impact.
     *
     * @return {@code true} for a lingering potion
     */
    public boolean isLingering() {
        return base instanceof ThrownLingeringPotion;
    }

    /**
     * Returns whether this is a splash potion, which applies its effects immediately on impact.
     *
     * @return {@code true} for a splash potion
     */
    public boolean isSplash() {
        return base instanceof ThrownSplashPotion;
    }

}

package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
*///? }

/**
 * Reads a Nautilus or Zombie Nautilus mount, including its tame state, saddle, body armor,
 * dash cooldown and zombie variant. Both entities use this helper, so use {@code getType()} or
 * {@code isZombie()} when the difference matters.
 * <pre>
 * const nautiluses = World.getEntities(32, "nautilus", "zombie_nautilus");
 * if (nautiluses !== null) {
 *   for (const entity of nautiluses) {
 *     if (!(entity instanceof EntityHelpers.Nautilus)) continue;
 *     if (entity.isSaddled()) {
 *       Chat.log(`${entity.getType()} dash ready in ${entity.getJumpCooldown()} ticks`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=1.21.11 {
/*@DocletCategory("Entities/Animals")
*///? } else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class NautilusEntityHelper extends TameableEntityHelper<TamableAnimal> {

    /**
     * Wraps the supplied Nautilus or Zombie Nautilus and retains its reference for this helper.
     *
     * @param base mount entity to wrap
     */
    public NautilusEntityHelper(TamableAnimal base) {
        super(base);
    }

    /**
     * Reports whether the saddle slot is enabled for this mount. The slot is enabled only for a
     * tamed adult Nautilus or Zombie Nautilus.
     *
     * @return {@code true} if the mount accepts a saddle
     */
    public boolean canBeSaddled() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).canUseSlot(EquipmentSlot.SADDLE);
        *///? } else {
        return false;
        //?}
    }

    /**
     * Reports whether a saddle is equipped.
     *
     * @return {@code true} if the mount is saddled
     */
    public boolean isSaddled() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).isSaddled();
        *///? } else {
        return false;
        //?}
    }

    /**
     * Returns the equipped saddle.
     *
     * @return the saddle stack, or an empty stack when no saddle is equipped
     */
    public ItemStackHelper getSaddle() {
        //? if >=1.21.11 {
        /*return new ItemStackHelper(((AbstractNautilus) base).getItemBySlot(EquipmentSlot.SADDLE));
        *///? } else {
        return new ItemStackHelper(ItemStack.EMPTY);
        //?}
    }

    /**
     * Reports whether the body-armor slot is enabled for this mount. The slot is enabled only for
     * a tamed adult Nautilus or Zombie Nautilus.
     *
     * @return {@code true} if the mount accepts body armor
     */
    public boolean canWearBodyArmor() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).canUseSlot(EquipmentSlot.BODY);
        *///? } else {
        return false;
        //?}
    }

    /**
     * Returns the equipped body armor.
     *
     * @return the body-armor stack, or an empty stack when none is equipped
     */
    public ItemStackHelper getBodyArmor() {
        //? if >=1.21.11 {
        /*return new ItemStackHelper(((AbstractNautilus) base).getBodyArmorItem());
        *///? } else {
        return new ItemStackHelper(ItemStack.EMPTY);
        //?}
    }

    /**
     * Reports whether valid body armor is equipped.
     *
     * @return {@code true} if body armor is equipped and usable by this mount
     */
    public boolean isWearingBodyArmor() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).isWearingBodyArmor();
        *///? } else {
        return false;
        //?}
    }

    /**
     * Reports whether the mount is currently dashing.
     *
     * @return {@code true} while a dash is in progress
     */
    public boolean isDashing() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).isDashing();
        *///? } else {
        return false;
        //?}
    }

    /**
     * Returns the remaining dash cooldown reported by the entity. The client receives this value
     * through the entity's synchronized data.
     *
     * @return the cooldown in ticks; zero means a dash can be started
     */
    public int getJumpCooldown() {
        //? if >=1.21.11 {
        /*return ((AbstractNautilus) base).getJumpCooldown();
        *///? } else {
        return 0;
        //?}
    }

    /**
     * Reports whether this mount is a Zombie Nautilus rather than a regular Nautilus.
     *
     * @return {@code true} for a Zombie Nautilus
     */
    public boolean isZombie() {
        //? if >=1.21.11 {
        /*return base instanceof ZombieNautilus;
        *///? } else {
        return false;
        //?}
    }

    /**
     * Returns the Zombie Nautilus variant ID, such as {@code minecraft:temperate}. Regular
     * Nautiluses have no variant.
     *
     * @return the variant ID, or {@code null} for a regular Nautilus
     */
    @Nullable
    public String getVariant() {
        //? if >=1.21.11 {
        /*return base instanceof ZombieNautilus zombie ? zombie.getVariant().getRegisteredName() : null;
        *///? } else {
        return null;
        //?}
    }

}

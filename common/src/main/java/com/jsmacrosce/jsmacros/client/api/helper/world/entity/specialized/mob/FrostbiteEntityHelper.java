package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletCategory;
import net.minecraft.world.entity.monster.zombie.Frostbite;

/^*
 * Identifies a frostbite, the zombie that a regular zombie becomes after freezing. It inherits
 * the zombie helper's conversion and freezing state, and it can itself drown back into a regular
 * zombie.
 * <pre>
 * const zombies = World.getEntities(32, "frostbite");
 * if (zombies !== null) {
 *   for (const entity of zombies) {
 *     if (!(entity instanceof EntityHelpers.Frostbite) || !entity.isUnderwaterConverting()) continue;
 *     Chat.log(`drowning into ${entity.getDrowningConversionTargetId()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class FrostbiteEntityHelper extends ZombieEntityHelper<Frostbite> {

    /^*
     * Wraps the supplied frostbite.
     *
     * @param base frostbite to wrap
     ^/
    public FrostbiteEntityHelper(Frostbite base) {
        super(base);
    }

}
*///?}

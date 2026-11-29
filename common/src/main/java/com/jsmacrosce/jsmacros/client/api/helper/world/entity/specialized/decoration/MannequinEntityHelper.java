package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration;

import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.LivingEntityHelper;
import com.jsmacrosce.jsmacros.client.mixin.access.MixinMannequin;

import java.util.Locale;
import java.util.UUID;

//? if >=1.21.10 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.decoration.Mannequin;
*///?}

/**
 * Reads a mannequin's player profile, description, pose and immovable flag. Mannequins are
 * decorative player-shaped entities that servers and creative players can place. They are not
 * players, so player-only helpers do not apply.
 * <pre>
 * const mannequins = World.getEntities(32, "mannequin");
 * if (mannequins !== null) {
 *   for (const entity of mannequins) {
 *     if (!(entity instanceof EntityHelpers.Mannequin)) continue;
 *     Chat.log(`mannequin: ${entity.getProfileName() ?? "no profile"}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=1.21.10 {
/*@DocletCategory("Entity Helpers")
*///? } else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class MannequinEntityHelper extends LivingEntityHelper<LivingEntity> {

    private static final UUID NIL_UUID = new UUID(0L, 0L);

    /**
     * Wraps the supplied mannequin and retains its reference for this helper.
     *
     * @param base mannequin entity to wrap
     */
    public MannequinEntityHelper(LivingEntity base) {
        super(base);
    }

    /**
     * Returns the profile name shown on the mannequin, if the profile includes one.
     *
     * @return the profile name, or {@code null} when the profile has no name or the version
     *         has no mannequins
     */
    @Nullable
    public String getProfileName() {
        //? if >=1.21.10 {
        /*var profile = ((Mannequin) base).get(DataComponents.PROFILE);
        return profile == null ? null : profile.name().orElse(null);
        *///?} else {
        return null;
        //?}
    }

    /**
     * Returns the profile UUID shown on the mannequin as a string, if the profile includes one.
     *
     * @return the profile UUID string, or {@code null} when the profile has no UUID or the
     *         version has no mannequins
     */
    @Nullable
    public String getProfileId() {
        //? if >=1.21.10 {
        /*var profile = ((Mannequin) base).get(DataComponents.PROFILE);
        if (profile == null) return null;
        var id = profile.partialProfile().id();
        return id == null || NIL_UUID.equals(id) ? null : id.toString();
        *///?} else {
        return null;
        //?}
    }

    /**
     * Reports whether the mannequin has a profile with a name or UUID.
     *
     * @return {@code true} if a profile is present
     */
    public boolean hasProfile() {
        return getProfileName() != null || getProfileId() != null;
    }

    /**
     * Returns the description shown when a player looks at the mannequin.
     *
     * @return the description, or {@code null} when the description is hidden or the version
     *         has no mannequins
     */
    @Nullable
    public TextHelper getDescription() {
        //? if >=1.21.10 {
        /*return TextHelper.wrap(((MixinMannequin) base).jsmacros$getDescription());
        *///?} else {
        return null;
        //?}
    }

    /**
     * Reports whether the mannequin is immovable in addition to its normal AI state.
     *
     * @return {@code true} if the mannequin cannot move
     */
    public boolean isImmovable() {
        //? if >=1.21.10 {
        /*return ((MixinMannequin) base).jsmacros$getImmovable();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Returns the mannequin's current pose name, such as {@code standing}, {@code crouching}
     * or {@code sleeping}.
     *
     * @return the pose name
     */
    public String getPose() {
        return base.getPose().name().toLowerCase(Locale.ROOT);
    }

}

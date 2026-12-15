package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration;

import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.LivingEntityHelper;

import java.util.Locale;
import java.util.UUID;

//? if >=1.21.10 {
/*import com.jsmacrosce.jsmacros.client.mixin.access.MixinMannequin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.decoration.Mannequin;
*///?}

/**
 * Reads the player profile, description, pose and immovable flag. Mannequins are decorative
 * player-shaped entities that servers and creative players can place. They are not players, so
 * player-only helpers do not apply.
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
/*@DocletCategory("Entities/Displays and Decorations")
*///? } else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class MannequinEntityHelper extends LivingEntityHelper<LivingEntity> {

    private static final UUID NIL_UUID = new UUID(0L, 0L);

    /**
     * Wraps the supplied mannequin.
     *
     * @param base mannequin to wrap
     */
    public MannequinEntityHelper(LivingEntity base) {
        super(base);
    }

    /**
     * Gets the profile name.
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
     * Gets the profile UUID as a string.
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
     * Checks whether a profile with a name or UUID is present.
     *
     * @return whether a profile is present
     */
    public boolean hasProfile() {
        return getProfileName() != null || getProfileId() != null;
    }

    /**
     * Gets the description shown when a player looks at the mannequin.
     *
     * @return the description, or {@code null} when it is hidden or the version has no mannequins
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
     * Checks whether it is immovable in addition to its normal AI state.
     *
     * @return whether immovable
     */
    public boolean isImmovable() {
        //? if >=1.21.10 {
        /*return ((MixinMannequin) base).jsmacros$getImmovable();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Gets the current pose name, such as {@code standing}, {@code crouching} or
     * {@code sleeping}.
     *
     * @return the pose name
     */
    public String getPose() {
        return base.getPose().name().toLowerCase(Locale.ROOT);
    }

}

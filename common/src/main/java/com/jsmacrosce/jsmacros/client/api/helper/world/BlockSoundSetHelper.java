package com.jsmacrosce.jsmacros.client.api.helper.world;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.doclet.DocletReplaceParams;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/^*
 * Reads a block sound set: its volume and pitch plus optional break, step, place, hit, and fall
 * sounds. Obtain one by id or from a block state. An absent sound entry is reported as
 * {@code null}; it does not necessarily mean the game plays no sound for that action.
 * <pre>
 * const reg = Client.getRegistryManager();
 * const sounds = reg.getBlockSoundSet(reg.getBlockState("oak_planks"));
 * if (sounds != null) Chat.log(`${sounds.getId()}: ${sounds.getVolume()} x ${sounds.getPitch()}`);
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("World/Blocks and Block States")
public final class BlockSoundSetHelper extends BaseHelper<Holder<BlockSoundSet>> {
    /^* Wraps a holder.
     * @param base the holder to wrap
     ^/
    @DocletIgnore
    public BlockSoundSetHelper(Holder<BlockSoundSet> base) {
        super(base);
    }

    /^*
     * Gets the registry id of a named sound set.
     *
     * @return the registry id, or {@code null} when the set is inline
     ^/
    @Nullable
    @DocletReplaceReturn("BlockSoundSetId | null")
    public String getId() {
        return base.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
    }

    /^*
     * Checks whether the set is stored inline rather than named in the registry.
     *
     * @return {@code true} when the set has no registry id
     ^/
    public boolean isInline() {
        return base.unwrapKey().isEmpty();
    }

    /^*
     * Gets the volume multiplier for this set.
     *
     * @return the configured volume
     ^/
    public float getVolume() {
        return base.value().volume();
    }

    /^*
     * Gets the pitch multiplier for this set.
     *
     * @return the configured pitch
     ^/
    public float getPitch() {
        return base.value().pitch();
    }

    /^*
     * Gets the configured break sound.
     *
     * @return the sound id, or {@code null} when this set has no break entry
     ^/
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getBreakSound() {
        return soundId(base.value().breakSound());
    }

    /^*
     * Gets the configured step sound.
     *
     * @return the sound id, or {@code null} when this set has no step entry
     ^/
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getStepSound() {
        return soundId(base.value().stepSound());
    }

    /^*
     * Gets the configured place sound.
     *
     * @return the sound id, or {@code null} when this set has no place entry
     ^/
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getPlaceSound() {
        return soundId(base.value().placeSound());
    }

    /^*
     * Gets the configured hit sound.
     *
     * @return the sound id, or {@code null} when this set has no hit entry
     ^/
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getHitSound() {
        return soundId(base.value().hitSound());
    }

    /^*
     * Gets the configured fall sound.
     *
     * @return the sound id, or {@code null} when this set has no fall entry
     ^/
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getFallSound() {
        return soundId(base.value().fallSound());
    }

    /^*
     * Gets the block-sound-set tag ids that contain this set.
     *
     * @return the tag ids
     ^/
    @DocletReplaceReturn("JavaList<BlockSoundSetTag>")
    public List<String> getTags() {
        return base.tags().map(tag -> tag.location().toString()).toList();
    }

    /^*
     * Gets the sound event ids present in this set, in break, step, place, hit, and fall order.
     * Absent entries are skipped, and duplicate ids are kept.
     *
     * @return the present sound event ids
     ^/
    @DocletReplaceReturn("JavaList<SoundId>")
    public List<String> getSoundEventIds() {
        List<String> ids = new ArrayList<>(5);
        for (Optional<Holder<SoundEvent>> sound : List.of(
                base.value().breakSound(),
                base.value().stepSound(),
                base.value().placeSound(),
                base.value().hitSound(),
                base.value().fallSound()
        )) {
            String id = soundId(sound);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    /^*
     * Checks whether this set belongs to a block-sound-set tag. Unknown tags return {@code false}.
     *
     * @param tag the tag id, optionally prefixed with {@code #} or missing its namespace
     * @return whether the set is in the tag
     ^/
    @DocletReplaceParams("tag: TagArgument<BlockSoundSetTag>")
    public boolean hasTag(String tag) {
        String id = tag.startsWith("#") ? tag.substring(1) : tag;
        return base.is(TagKey.create(Registries.BLOCK_SOUND_SET, RegistryHelper.parseIdentifier(id)));
    }

    @Nullable
    private static String soundId(Optional<Holder<SoundEvent>> sound) {
        return sound.map(holder -> holder.unwrapKey()
                        .map(key -> key.identifier().toString())
                        .orElseGet(() -> holder.value().location().toString()))
                .orElse(null);
    }
}
*///?}

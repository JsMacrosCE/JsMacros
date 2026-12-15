package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.LodestoneTracker;
import org.jetbrains.annotations.Nullable;

/**
 * Reads the stored lodestone target and whether Minecraft checks that it is still valid.
 * <pre>
 * const tracker = Player.getPlayer()?.getMainHand().getComponents().getLodestoneTracker();
 * if (tracker != null) {
 *   const pos = tracker.getTargetPos();
 *   if (pos !== null) Chat.log(`${tracker.getTargetDimension()}: ${pos.getX()}, ${pos.getY()}, ${pos.getZ()}`);
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Contents and Data")
public final class LodestoneTrackerHelper extends BaseHelper<LodestoneTracker> {
    LodestoneTrackerHelper(LodestoneTracker tracker) {
        super(tracker);
    }

    /** @return the target's block position, or {@code null} if it has no target */
    @Nullable
    public BlockPosHelper getTargetPos() {
        return base.target().map(target -> new BlockPosHelper(target.pos().immutable())).orElse(null);
    }

    /** @return the target's dimension ID, such as {@code "minecraft:the_nether"}, or {@code null} if it has no target */
    @Nullable
    public String getTargetDimension() {
        return base.target().map(GlobalPos::dimension)
                //? if >=1.21.11 {
                /*.map(ResourceKey::identifier)
                *///? } else {
                .map(ResourceKey::location)
                //? }
                .map(Object::toString).orElse(null);
    }

    /**
     * Reports whether Minecraft is configured to check the target in its dimension and clear
     * it if it is no longer a valid lodestone. The flag can remain set after the target is cleared.
     *
     * @return whether target validation is enabled
     */
    public boolean isTracked() {
        return base.tracked();
    }
}

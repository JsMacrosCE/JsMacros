package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockStateHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.component.Tool;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reads the mining behavior configured on a stack, without considering player attributes or effects.
 * <pre>
 * const tool = Player.getPlayer()?.getMainHand().getComponents().getTool();
 * if (tool != null) Chat.log(`${tool.getDamagePerBlock()} durability per block`);
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Equipment and Enchantments")
public final class ToolComponentHelper extends BaseHelper<Tool> {
    ToolComponentHelper(Tool tool) {
        super(tool);
    }

    /** @return the fallback mining speed when no matching rule sets one */
    public float getDefaultMiningSpeed() {
        return base.defaultMiningSpeed();
    }

    /** @return the configured durability cost per block broken */
    public int getDamagePerBlock() {
        return base.damagePerBlock();
    }

    /** @return whether the tool allows breaking blocks in Creative mode */
    public boolean canDestroyBlocksInCreative() {
        return base.canDestroyBlocksInCreative();
    }

    /** @return the mining rules in the order Minecraft checks them */
    public List<Rule> getRules() {
        return base.rules().stream().map(Rule::new).toList();
    }

    /**
     * Finds the first matching rule that sets a mining speed and falls back to the default speed.
     *
     * @param state the block state to test
     * @return the mining speed from this component
     */
    public float getMiningSpeed(BlockStateHelper state) {
        return base.getMiningSpeed(state.getRaw());
    }

    /**
     * Finds the first matching rule that specifies whether this tool is suitable for drops.
     * This reports the tool rule; actual drops also depend on how the block is broken.
     *
     * @param state the block state to test
     * @return whether the rule allows drops; false if no matching rule sets the value
     */
    public boolean isCorrectForDrops(BlockStateHelper state) {
        return base.isCorrectForDrops(state.getRaw());
    }

    /**
     * Describes one mining rule: the blocks it applies to and the settings it overrides.
     * <pre>
     * const tool = Player.getPlayer()?.getMainHand().getComponents().getTool();
     * if (tool != null) {
     *   for (const rule of tool.getRules()) {
     *     const tag = rule.getBlockTagId();
     *     if (tag !== null) Chat.log(`#${tag}: ${rule.getMiningSpeed()}`);
     *   }
     * }
     * </pre>
     *
     * @since 2.3.0
     */
    public static final class Rule extends BaseHelper<Tool.Rule> {
        private Rule(Tool.Rule rule) {
            super(rule);
        }

        /**
         * Lists the blocks in this rule. Tags whose members are not loaded have an empty list.
         *
         * @return the block IDs
         */
        @DocletReplaceReturn("JavaList<BlockId>")
        public List<String> getBlockIds() {
            var blocks = base.blocks();
            return blocks.isBound() ? blocks.stream().map(Holder::getRegisteredName).toList() : List.of();
        }

        /** @return the block tag's ID without the leading {@code "#"}, or {@code null} for a list of blocks */
        @Nullable
        @DocletReplaceReturn("BlockTag | null")
        public String getBlockTagId() {
            return base.blocks().unwrapKey().map(tag -> tag.location().toString()).orElse(null);
        }

        /** @return the speed set by this rule, or {@code null} if it leaves the speed unspecified */
        @Nullable
        public Float getMiningSpeed() {
            return base.speed().orElse(null);
        }

        /** @return whether the rule allows drops, or {@code null} if it leaves this unspecified */
        @Nullable
        public Boolean getCorrectForDrops() {
            return base.correctForDrops().orElse(null);
        }
    }
}

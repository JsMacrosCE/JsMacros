package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
*///?} else {
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
//?}

/**
 * A command-block minecart. The command and last output are synchronized to the client, so
 * scripts can inspect a command cart without opening it. The success count and output-tracking
 * flag are server-side state and are not exposed here.
 * <pre>
 * const carts = World.getEntities(32, "command_block_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.CommandBlockMinecart)) continue;
 *     Chat.log(`${entity.getCommand()} -> ${entity.getLastOutput()?.getString() ?? "no output"}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class CommandBlockMinecartEntityHelper extends AbstractMinecartEntityHelper<MinecartCommandBlock> {

    /**
     * Wraps the supplied command-block minecart and retains its reference for this helper.
     *
     * @param base the command-block minecart to wrap
     */
    public CommandBlockMinecartEntityHelper(MinecartCommandBlock base) {
        super(base);
    }

    /**
     * Returns the command stored in this minecart.
     *
     * @return the command text
     */
    public String getCommand() {
        return base.getCommandBlock().getCommand();
    }

    /**
     * Returns the last output produced by the command, when output tracking is enabled.
     *
     * @return the last output, or {@code null} when the command has no output
     */
    @Nullable
    public TextHelper getLastOutput() {
        return TextHelper.wrap(base.getCommandBlock().getLastOutput());
    }

}

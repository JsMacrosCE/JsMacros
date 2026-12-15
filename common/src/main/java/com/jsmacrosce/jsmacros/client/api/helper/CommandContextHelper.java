package com.jsmacrosce.jsmacros.client.api.helper;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.api.math.Pos2D;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.api.classes.FakeServerCommandSource;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.EnchantmentHelper;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockStateHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;
import com.jsmacrosce.jsmacros.client.util.FormattingCompat;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;

import java.util.function.Predicate;
import java.util.stream.Collectors;

//? if >=26.4 {
/*import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.world.scores.TeamColor;
*///?}

/**
 * The parsed context for a client command, containing its arguments and command source. A script
 * receives one in a
 * {@link com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder#executes(com.jsmacrosce.jsmacros.core.MethodWrapper) command callback}
 * or a
 * {@link com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder#suggest(com.jsmacrosce.jsmacros.core.MethodWrapper) suggestion callback}.
 * {@link #getArg(String)} reads a named argument. Command execution dispatches this {@link BaseEvent}
 * before invoking the command callback, so
 * {@link com.jsmacrosce.jsmacros.core.library.impl.FJsMacros#on(String, com.jsmacrosce.jsmacros.core.MethodWrapper) JsMacros.on("CommandContext", ...)}
 * can observe it. Suggestion callbacks receive a context helper without dispatching this event.
 * <pre>
 * const builder = Chat.getCommandManager().createCommandBuilder("hello");
 * builder.greedyStringArg("name");
 * builder.executes(JavaWrapper.methodToJava(function (ctx) {
 *   // getArg hands the argument back already wrapped for its type,
 *   // a greedy string comes back as a plain string
 *   Chat.log(`hello ${ctx.getArg("name")}`);
 *   return true;
 * }));
 * builder.register();
 * </pre>
 * @since 1.4.2
 */
@DocletCategory("System and Lifecycle")
@Event("CommandContext")
@SuppressWarnings("unused")
public class CommandContextHelper extends BaseEvent {
    protected CommandContext<?> base;

    /**
     * Stores the Brigadier context and initializes the event base with the client core; this does
     * not dispatch the event or execute the command. The reference is retained without copying or
     * validation. A {@code null} context is accepted, but methods that dereference it will fail.
     *
     * @param base the raw Brigadier context to retain; may be {@code null}
     */
    public CommandContextHelper(CommandContext<?> base) {
        super(JsMacrosClient.clientCore);
        this.base = base;
    }

    /**
     * Returns the underlying Brigadier context, exposing its raw values rather than JsMacros
     * wrappers.
     *
     * @return the brigadier context this wraps.
     */
    public CommandContext<?> getRaw() {
        return base;
    }

    /**
     * Returns the hash code delegated to the underlying Brigadier context.
     * A {@code null} underlying context causes {@code NullPointerException}.
     *
     * @return the underlying context's hash code
     */
    @Override
    public int hashCode() {
        return base.hashCode();
    }

    /**
     * Delegates equality to the underlying context, unwrapping another {@code CommandContextHelper}
     * to its context first; any other object is passed directly to the underlying context's
     * {@code equals}. A {@code null} underlying context causes {@code NullPointerException}.
     *
     * @param obj another helper or an object to compare through the underlying context
     * @return the result of the underlying context's equality comparison
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof CommandContextHelper) {
            return base.equals(((CommandContextHelper) obj).base);
        }
        return base.equals(obj);
    }

    /**
     * Gets a named argument, converted to a script-friendly value: blocks become
     * {@link com.jsmacrosce.jsmacros.client.api.helper.world.BlockStateHelper}, identifiers their
     * {@code namespace:path} string, items a one-item
     * {@link com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper}, NBT the
     * matching {@link com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper}, text a
     * {@link com.jsmacrosce.jsmacros.client.api.helper.TextHelper}, colors and team colors a
     * {@link com.jsmacrosce.jsmacros.client.api.helper.FormattingHelper}, angles a number,
     * enchantments an
     * {@link com.jsmacrosce.jsmacros.client.api.helper.inventory.EnchantmentHelper}, particles and
     * single status effects their identifier, status-effect tags a
     * {@link StatusEffectTagHelper}, block and column positions a
     * {@link com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper}, two-dimensional
     * decimal positions a {@link Pos2D}, entity selectors a list of
     * {@link com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper}, and item and
     * block predicates a Java predicate over an item stack or block position. Other arguments
     * keep their raw Brigadier value.
     * <p>
     * Selectors use {@code findEntities}, so zero or multiple matches are allowed. Angles,
     * coordinates, and selectors need a client player when the context comes from a client
     * suggestion provider. A client source has no server, so selectors that need one fail.
     *
     * @param name the argument's declared name
     * @return the converted value
     * @throws IllegalArgumentException if no argument has that name
     * @throws IllegalStateException if an argument needs a command source and none is available
     * @throws CommandSyntaxException if a selector permission check fails or, on Minecraft 26.1.2,
     *         an item stack is too large or malformed
     * @since 1.4.2
     */
    public Object getArg(String name) throws CommandSyntaxException {
        Object arg = base.getArgument(name, Object.class);
        if (arg instanceof BlockInput) {
            arg = new BlockStateHelper(((BlockInput) arg).getState());
        } else if (arg instanceof ResourceLocation) {
            arg = ((ResourceLocation) arg).toString();
        } else if (arg instanceof ItemInput) {
            //? if >=26.1 {
            /*arg = new ItemStackHelper(((ItemInput) arg).createItemStack(1));
            *///?} else {
            arg = new ItemStackHelper(((ItemInput) arg).createItemStack(1, false));
            //?}
        } else if (arg instanceof Tag) {
            arg = NBTElementHelper.resolve((Tag) arg);
        } else if (arg instanceof Component) {
            arg = TextHelper.wrap((Component) arg);
        } else if (arg instanceof ChatFormatting) {
            arg = new FormattingHelper((ChatFormatting) arg);
        //? if >=26.4 {
        /*} else if (arg instanceof TeamColor color) {
            arg = new FormattingHelper(FormattingCompat.fromTeamColor(color));
        *///?}
        } else if (arg instanceof AngleArgument.SingleAngle) {
            arg = ((AngleArgument.SingleAngle) arg).getAngle(argumentSource());
        } else if (arg instanceof ItemPredicateArgument.Result) {
            ItemPredicateArgument.Result itemPredicate = (ItemPredicateArgument.Result) arg;
            arg = (Predicate<ItemStackHelper>) item -> itemPredicate.test(item.getRaw());
        } else if (arg instanceof BlockPredicateArgument.Result) {
            BlockPredicateArgument.Result blockPredicate = (BlockPredicateArgument.Result) arg;
            arg = (Predicate<BlockPosHelper>) block -> blockPredicate.test(new BlockInWorld(Minecraft.getInstance().level, block.getRaw(), false));
        } else if (arg instanceof Coordinates coordinates) {
            arg = convertCoordinates(base, name, coordinates, argumentSource());
        } else if (arg instanceof ResourceOrTagArgument.Result<?> result) {
            var effectResult = result.<MobEffect>cast(Registries.MOB_EFFECT).orElse(null);
            if (effectResult != null) {
                var unwrapped = effectResult.unwrap();
                if (unwrapped.left().isPresent()) {
                    arg = BuiltInRegistries.MOB_EFFECT.getKey(unwrapped.left().get().value()).toString();
                } else if (unwrapped.right().isPresent()) {
                    arg = new StatusEffectTagHelper(unwrapped.right().get());
                }
            }
        } else if (arg instanceof Holder<?>) {
            if (((Holder<?>) arg).value() instanceof Enchantment) {
                arg = new EnchantmentHelper((Holder<Enchantment>) arg);
            }
        } else if (arg instanceof EntitySelector) {
            arg = ((EntitySelector) arg).findEntities(argumentSource()).stream().map(EntityHelper::create).collect(Collectors.toList());
        } else if (arg instanceof ParticleOptions) {
            arg = BuiltInRegistries.PARTICLE_TYPE.getKey(((ParticleOptions) arg).getType()).toString();
        } else if (arg instanceof MobEffect) {
            arg = BuiltInRegistries.MOB_EFFECT.getKey(((MobEffect) arg)).toString();
        }
        return arg;
    }

    /**
     * Converts parsed command coordinates for {@link #getArg(String)}, returning a
     * {@link Pos2D} for a two-coordinate argument and a {@link BlockPosHelper} otherwise.
     */
    @DocletIgnore
    public static Object convertCoordinates(CommandContext<?> context, String name, Coordinates coordinates, CommandSourceStack source) {
        if (isVec2Argument(context, name)) {
            var position = coordinates.getPosition(source);
            return new Pos2D(position.x, position.z);
        }
        return new BlockPosHelper(coordinates.getBlockPos(source));
    }

    private static boolean isVec2Argument(CommandContext<?> context, String name) {
        var nodes = context.getNodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            var node = nodes.get(i).getNode();
            if (!(node instanceof ArgumentCommandNode<?, ?> argumentNode) || !argumentNode.getName().equals(name)) {
                continue;
            }
            var type = argumentNode.getType();
            //? if >=26.4 {
            /*if (type instanceof SerializableArgument.BrigadierWrapper<?> wrapper) {
                return wrapper.argument() instanceof Vec2Argument;
            }
            *///?}
            return type instanceof Vec2Argument;
        }
        return false;
    }

    private CommandSourceStack argumentSource() {
        Object source = base.getSource();
        if (source instanceof CommandSourceStack execution) return execution;
        if (source instanceof ClientSuggestionProvider suggestions && Minecraft.getInstance().player != null) {
            return new FakeServerCommandSource(suggestions, Minecraft.getInstance().player);
        }
        throw new IllegalStateException("This argument requires a client player or a command execution source");
    }

    /**
     * Returns a wrapper for the child context. If none exists, the wrapper is still non-null but
     * {@link #getRaw()} returns {@code null}; other methods on that wrapper will fail.
     *
     * @return a wrapper around the context one level down, whose own {@link #getRaw()} is
     *         {@code null} when there is no child context.
     */
    public CommandContextHelper getChild() {
        return new CommandContextHelper(base.getChild());
    }

    /**
     * Returns the Brigadier range covered by this context. Its start and end offsets are relative
     * to the input returned by {@link #getInput()}.
     *
     * @return the range of this context within the command line.
     */
    public StringRange getRange() {
        return base.getRange();
    }

    /**
     * Returns the full input string stored in the underlying Brigadier context, including the
     * command and arguments rather than only the portion covered by this context's range.
     *
     * @return the full input string stored in this context.
     */
    public String getInput() {
        return base.getInput();
    }

}

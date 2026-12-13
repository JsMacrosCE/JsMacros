package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.TransformBlockDispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/^*
 * Reads one step in a dispenser's ordered behavior list. The type id names the implementation;
 * the parameters are that type's codec-encoded fields, so a step still exposes its configuration
 * when there is no typed getter.
 * <pre>
 * const steps = Player.getPlayer()?.getMainHand().getComponents().getDispenseBehavior()?.getSteps();
 * if (steps != null) {
 *   for (const step of steps) Chat.log(`${step.getTypeId()}: ${step.getParameters()}`);
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Enchantments")
public final class DispenseBehaviorHelper extends BaseHelper<DispenseBehavior> {
    DispenseBehaviorHelper(DispenseBehavior behavior) {
        super(behavior);
    }

    /^*
     * Gets the registered behavior-type id, such as {@code minecraft:shoot_projectile}.
     *
     * @return the type id, or {@code null} for an inline type that is not registered
     ^/
    @Nullable
    public String getTypeId() {
        Identifier id = BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE.getKey(base.codec());
        return id == null ? null : id.toString();
    }

    /^*
     * Encodes the step's configured fields with its behavior codec; the type id is separate.
     * Encoding needs the current connection and holders from another connection may not encode.
     * The returned compound is a detached copy.
     *
     * @return the encoded parameters, or {@code null} if they cannot be encoded
     * @throws IllegalStateException if there is no connection to supply registry operations
     ^/
    @Nullable
    @SuppressWarnings("unchecked")
    public NBTElementHelper<?> getParameters() {
        MapCodec<DispenseBehavior> codec = (MapCodec<DispenseBehavior>) base.codec();
        return codec.codec().encodeStart(RegistryHelper.getNbtOps(), base)
                .result().map(Tag::copy).map(NBTElementHelper::wrap).orElse(null);
    }

    /^*
     * Gets the transformer referenced by a block-transform step. Other step types return
     * {@code null}; this describes the configuration without executing the step.
     *
     * @return the referenced transformer, or {@code null} for another step type
     ^/
    @Nullable
    public BlockTransformerHelper getBlockTransformer() {
        return base instanceof TransformBlockDispenseBehavior behavior
                ? new BlockTransformerHelper(behavior.transformer())
                : null;
    }
}
*///?}

package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.3 {
// import com.jsmacrosce.doclet.DocletCategory;
// import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
// import net.minecraft.world.item.component.BrewingFuel;
// import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
// import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
// import org.jetbrains.annotations.Nullable;

// /**
//  * Reads how an item fuels a brewing stand. Uses and speed can be constants or references to
//  * data-pack number providers, so each value has a constant getter and a provider-ID getter.
//  * <pre>
//  * const fuel = Player.getPlayer()?.getMainHand().getComponents().getBrewingFuel();
//  * if (fuel != null) Chat.log(`${fuel.getUses() ?? fuel.getUsesProviderId()} brews`);
//  * </pre>
//  *
//  * @since 2.3.0
//  */
// @DocletCategory("Items/Recipes and Fuels")
// public final class BrewingFuelHelper extends BaseHelper<BrewingFuel> {
//     BrewingFuelHelper(BrewingFuel fuel) {
//         super(fuel);
//     }

//     /** @return the constant number of brews, or {@code null} when a provider supplies it */
//     @Nullable
//     public Integer getUses() {
//         return base.uses() instanceof ResolvableInt.Constant constant ? constant.value() : null;
//     }

//     /** @return the number provider ID for the number of brews, or {@code null} when it is a constant */
//     @Nullable
//     public String getUsesProviderId() {
//         return base.uses() instanceof ResolvableInt.Reference reference
//                 ? reference.key().identifier().toString()
//                 : null;
//     }

//     /** @return the constant speed multiplier, or {@code null} when a provider supplies it */
//     @Nullable
//     public Float getSpeedMultiplier() {
//         return base.speedMultiplier() instanceof ResolvableFloat.Constant constant ? constant.value() : null;
//     }

//     /** @return the number provider ID for the speed multiplier, or {@code null} when it is a constant */
//     @Nullable
//     public String getSpeedMultiplierProviderId() {
//         return base.speedMultiplier() instanceof ResolvableFloat.Reference reference
//                 ? reference.key().identifier().toString()
//                 : null;
//     }
// }
//?}

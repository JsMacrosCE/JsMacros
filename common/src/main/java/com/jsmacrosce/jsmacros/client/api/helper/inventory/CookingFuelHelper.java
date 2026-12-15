package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.3 {
// import com.jsmacrosce.doclet.DocletCategory;
// import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
// import net.minecraft.world.item.component.CookingFuel;
// import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
// import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
// import org.jetbrains.annotations.Nullable;

// /**
//  * Reads how an item burns in a furnace. Burn time and speed can be constants or references to
//  * data-pack number providers, so each value has a constant getter and a provider-ID getter.
//  * <pre>
//  * const fuel = Player.getPlayer()?.getMainHand().getComponents().getCookingFuel();
//  * if (fuel != null) {
//  *   const provider = fuel.getBurnTimeProviderId();
//  *   Chat.log(provider !== null ? `Burn time from ${provider}` : `${fuel.getBurnTimeTicks()} ticks`);
//  * }
//  * </pre>
//  *
//  * @since 2.3.0
//  */
// @DocletCategory("Items/Recipes and Fuels")
// public final class CookingFuelHelper extends BaseHelper<CookingFuel> {
//     CookingFuelHelper(CookingFuel fuel) {
//         super(fuel);
//     }

//     /** @return the constant burn time in ticks, or {@code null} when a provider supplies it */
//     @Nullable
//     public Integer getBurnTimeTicks() {
//         return base.burnTime() instanceof ResolvableInt.Constant constant ? constant.value() : null;
//     }

//     /** @return the number provider ID for the burn time, or {@code null} when it is a constant */
//     @Nullable
//     public String getBurnTimeProviderId() {
//         return base.burnTime() instanceof ResolvableInt.Reference reference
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

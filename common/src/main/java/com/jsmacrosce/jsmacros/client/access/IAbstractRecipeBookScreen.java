package com.jsmacrosce.jsmacros.client.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

/^*
 * Native access to the recipe-book screen's repeat action. Scripts normally call
 * {@code RecipeInventory.repeatLastRecipe(boolean)} instead of using this interface.
 ^/
@ApiStatus.Internal
@DocletIgnore
public interface IAbstractRecipeBookScreen {

    /^*
     * Repeats the last recipe placed through the recipe book, using the screen's own visibility,
     * spectator and input-state checks.
     *
     * @param craftAll whether to place as many crafts as the available ingredients allow
     * @return {@code true} when a last recipe existed and a placement request was sent
     ^/
    boolean jsmacros_tryRepeatLastRecipe(boolean craftAll);

}
*///?}

---
description: "Read an item stack's durability, stored items, effects, and other components with JsMacrosCE, and migrate scripts from getNBT()."
outline: deep
---
# Item components

Use `stack.getComponents()` to inspect what a particular stack can do or what it
stores. A pickaxe can inherit its mining rules from the item type, while a potion
can carry different effects from another stack of the same item. The component
view reads the item's defaults after applying that stack's additions, overrides,
and removals.

## Read the held stack

Hold a damageable item and run this script to see its remaining durability and
the maximum damage it can take:

```js
const stack = Player.getPlayer()?.getMainHand();
if (stack != null && !stack.isEmpty()) {
  const maxDamage = stack.getComponents().getMaxDamage();
  if (maxDamage !== null) {
    Chat.log(`${stack.getName().getString()}: ${stack.getDurability()} / ${maxDamage} durability`);
  }
}
```

Typed getters return `null` when the component is absent. A present component
can still contain `0` or an empty list, so check for `null` explicitly.
`getComponents().getDamage()` reads the stored damage value;
`stack.getDurability()` gives Minecraft's calculation of how much is left.

The component view is read-only and follows the stack object you passed to it.
If that stack changes in place, reading through the view again sees the change.
If the player switches items or the slot gets a replacement stack, get the stack
and its component view again.

## Choose a typed getter

| To read | Start with |
| --- | --- |
| Nutrition, use animation and effects, or the leftover item | `getFood()`, `getConsumable()`, `getUseRemainder()` |
| Bundle contents and fullness, or items in a shulker box | `getBundleContents()`, `getContainerContents()` |
| Potion effects and color | `getPotionContents()` |
| Book pages, author and title, or enchantments in an enchanted book | `getWrittenBookContents()`, `getWritableBookContents()`, `getStoredEnchantments()` |
| Rocket flight duration and explosions, or a firework star's appearance | `getFireworks()`, `getFireworkExplosion()` |
| Mining rules, attribute modifiers, or configured cooldown | `getTool()`, `getAttributeModifiers()`, `getUseCooldown()` |
| Equipment rules, trim, dye color, or resource-pack model data | `getEquippable()`, `getArmorTrim()`, `getDyedColor()`, `getCustomModelData()` |
| A compass's lodestone target or a filled map's ID | `getLodestoneTracker()`, `getMapId()` |
| Furnace or brewing fuel settings (26.3 and later) | `getCookingFuel()`, `getBrewingFuel()` |

A few readings answer different questions even on the same stack:

- `getFood()` describes nutrition. `getConsumable()` describes how the item is
  used and which effects are configured by that component. A drink can have a
  consumable component without providing nutrition, and a potion can carry
  additional effects in `getPotionContents()`.
- `getStoredEnchantments()` reads what the stack stores for transfer.
  `stack.getEnchantments()` reads enchantments already applied to the stack.
- `getUseCooldown()` gives the configured duration and optional shared group.
  `stack.getCooldownProgress()` gives the fraction of the local player's current
  cooldown remaining, from `1` to `0`.

For example, hold a signed book to read it without opening the book screen:

```js
const book = Player.getPlayer()?.getMainHand().getComponents().getWrittenBookContents();
if (book != null) {
  Chat.log(`${book.getTitle()} by ${book.getAuthor()}`);
  for (const page of book.getPages()) {
    Chat.log(page);
  }
}
```

Written pages are `TextHelper` values, so they retain formatting.
`page.getString()` gives plain text if you need to search it. Writable pages are
plain strings. Pass `true` to `getPages(true)` or `getTitle(true)` to prefer the
stored filtered version when available.

## Look up a component by ID

Use `getIds()` to discover which components are present, then `get(id)` to read one
that has no typed getter. For example, hold an enchanted golden apple to inspect
its rarity:

```js
const components = Player.getPlayer()?.getMainHand().getComponents();
if (components != null) {
  const rarity = components.get("minecraft:rarity");
  if (rarity !== null) {
    Chat.log(rarity.asString());
  }
}
```

`get(id)` returns a detached NBT helper. It returns `null` if the ID is unknown
or invalid, if the component is absent, or if Minecraft cannot encode its value.
Use `has(id)` to check presence separately. For vanilla components, you can omit
the `minecraft:` prefix. Available IDs and encoded values can vary with Minecraft
version and installed mods.

## Migrate from `getNBT()`

The deprecated `stack.getNBT()` serialized only the stack's changes from the
item's defaults. For example, a stack could have a maximum damage value even
though the old call showed no changes.

| If your script wants | Use |
| --- | --- |
| The effective value, including the item's default | A typed getter or `stack.getComponents().get(id)` |
| The saved changes from the item's defaults | `stack.getComponents().getChanges()` |
| The arbitrary NBT stored in `minecraft:custom_data` | `stack.getComponents().getCustomData()` |

`getChanges()` returns a detached compound keyed by component ID. A removal
uses a key such as `!minecraft:damage`. An empty patch now returns an empty
compound; use `changes.getKeys().isEmpty()` after checking that `changes` is
non-null. The new call can still return `null` if a saved change cannot be encoded.

## Related pages

- [Player and world](/guide/game/player-and-world)
- API reference: [`ItemStackComponentsHelper`](/api/classes/com/jsmacrosce/jsmacros/client/api/helper/inventory/ItemStackComponentsHelper),
  [`ItemStackHelper`](/api/classes/com/jsmacrosce/jsmacros/client/api/helper/inventory/ItemStackHelper),
  [`NBTElementHelper`](/api/classes/com/jsmacrosce/jsmacros/client/api/helper/NBTElementHelper)

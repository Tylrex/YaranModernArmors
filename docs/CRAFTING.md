# Equipment Bench

Use a regular crafting table. Fill two adjacent rows as shown and leave the
third row empty. You can mix wood types. The recipe makes one bench.

| Left | Middle | Right |
|---|---|---|
| Wooden slab | Wooden slab | Wooden slab |
| Iron block | Iron block | Iron block |

Place the bench and right-click it to unlock **Armor of Yara**. For a first
piece, bring two white wool and one leather to make the Field I beret.

1. Select a piece from the list on the left. The 3×3 grid previews the recipe.
   Leave the materials in your inventory or hotbar.
2. Hover over a red cell to see how many more items you need.
3. Put down anything held on your cursor, make room for the result and click
   **Craft**. Each click makes one piece.

The bench stores nothing. Two players can use it at once, each with their own
materials. If a server reloads its recipes, reopen the bench to see the changes.

[All 38 recipes](RECIPES.md) · [Set bonuses and repairs](ARMOR.md) ·
[Look up recipes in JEI](COMPATIBILITY.md#just-enough-items)

## Custom recipes

Data packs can replace a recipe at
`data/yaranmodernarmors/recipe/bench/<item>.json`. Start with the
[Field I beret](../src/main/resources/data/yaranmodernarmors/recipe/bench/field_1_helmet.json).
Use type `yaranmodernarmors:equipment`, one catalog output and one to nine
ingredients, each with a count of 1–64. Avoid ingredients that leave containers
behind, such as milk buckets. The [server](ARCHITECTURE.md#bench-actions)
checks the current recipe and available space before taking materials.

## Workbench asset contract

The block and item share the ID `yaranmodernarmors:yara_workbench`. All four
blockstate variants and the item model reference the same block model,
`yaranmodernarmors:block/yara_workbench`. The particle and block textures use
the same path under `textures/block/`.

The static Java model has 39 elements within 0–16 on each axis, base center
(8, 0, 8), a 128 × 128 atlas and no rig. The drawers and red plate face north
in the model. The block rotates in 90° increments to face the player.

# Equipment bench

Craft the bench at a vanilla crafting table. The separate bench makes uniforms
and helmets. Put three `#minecraft:wooden_slabs` in a row above three iron
blocks. Mixed wood species are valid. The recipe yields one bench.
See [Equipment costs](RECIPES.md) for the 38 bench outputs.

## Workbench asset contract

The block and item share the ID `yaranmodernarmors:yara_workbench`. All four
blockstate variants and the item model reference the same block model,
`yaranmodernarmors:block/yara_workbench`. The particle and block textures use
the same path under `textures/block/`.

The static Java model has 39 elements within 0–16 on each axis, base center
(8, 0, 8), a 128 × 128 atlas and no rig. The drawers and red plate face north
(−Z). Place that side toward the player. North/east/south/west use 0/90/180/270°.
Use `noOcclusion` for the open frame. Rotate the tabletop and support shapes
with facing. The screen needs its own texture. Check particles and item display;
a valid tool drops one bench without any viewer's inventory.

## Menu contract

One transient BenchMenu per viewer. No block entity, shared input slots or
persistent storage. Right-click on the server opens the menu with its block
position. The client displays a scrollable recipe book beside a 3×3 ingredient
preview, output and Craft button. Red cells indicate missing materials. Hover for
owned/required counts. Only the inventory and hotbar below are interactive slots.
Shift-click moves items between those two sections. The ingredient layout is a
guide: crafting consumes the listed counts directly from the player's inventory.
The preview is not a removable stack. Disable the button when costs are unmet.

Recipe type and serializer: `yaranmodernarmors:equipment`. Each recipe has a
stable resource ID, a list of 1–9 ingredient predicates with counts 1–64, and
one catalog item as output. Use RecipeManager and matching JSON and stream codecs. Reject invalid counts,
unknown outputs and ingredients with crafting remainders until supported.

## One craft per accepted request

1. Validate menu, bench position, distance (at most eight blocks), dimension and
   current recipe. Use the [request rules](ARCHITECTURE.md#bench-actions).
2. Plan consumption on copies of the player's 36 main inventory slots. Reserve
   each unit once. Match constrained ingredients first and backtrack on overlap
   so a generic tag cannot consume the only exact match.
3. Simulate insertion after consumption. If no space remains, change nothing.
   Recheck live stacks before committing on the server thread, then apply the
   final slot changes once and broadcast the menu state.
4. Closing the menu, moving away or replacing the block invalidates the session.
   A data reload invalidates open menus. Two users never share a reservation.

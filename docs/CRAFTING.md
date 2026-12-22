# Equipment bench

Craft the bench at a vanilla crafting table. The separate bench makes uniforms
and helmets. The proposed recipe interprets wooden panels as slabs: three
`#minecraft:wooden_slabs` across the top, three iron blocks directly below.
Allow mixed wood species. Keep the recipe in data so the ingredient can change
without changing the block or its saved ID.

## Artist handoff

Use a static Blockbench Java Block/Item model. Name the editable file
`equipment_bench.bbmodel` and export `equipment_bench.json` plus
`equipment_bench.png`. Keep the source outside the JAR. Use a single 16 × 16 × 16
block, coordinates 0 through 16, front facing north (−Z), base center (8, 0, 8).
Use a square atlas (64 × 64 suggested), nearest-neighbor pixels and a particle
texture. Reference `yaranmodernarmors:block/equipment_bench` without an extension.
The GUI has a separate texture. No rig, animation or GeckoLib export is needed.

Place the front toward the player. Rotate north/east/south/west by 0/90/180/270°
in the blockstate. Match collision and outline boxes to the exported tabletop
and supports. Check both hands, item display, breaking particles and all four
rotations. A valid tool drops one bench, never the contents of an open menu.

## Menu contract

One transient BenchMenu per viewer. No block entity, shared input slots or
persistent storage. Right-click on the server opens the menu with its block
position. Register BenchScreen on the client. Use a scrollable list on the left,
output preview and owned/required counts on the right, and one Craft button.
The preview is not a removable stack. Disable the button when costs are unmet.

Recipe type and serializer: `yaranmodernarmors:equipment`. Each recipe has a
stable resource ID, a list of 1–9 ingredient predicates with counts 1–64, and
one catalog item as output. For example, a trial recipe for `field_1_helmet`
could use two white wool and one leather. This is a schema example, not a fixed
cost. Use RecipeManager and matching JSON and stream codecs. Reject invalid counts,
unknown outputs and ingredients with crafting remainders until supported.

## One craft per accepted request

1. Validate menu, bench position, distance (at most eight blocks), dimension and
   current recipe. Use the [request rules](NETWORKING.md).
2. Plan consumption on copies of the player's 36 main inventory slots. Reserve
   each unit once. Match constrained ingredients first and backtrack on overlap
   so a generic tag cannot consume the only exact match.
3. Simulate insertion after consumption. If no space remains, change nothing.
   Recheck live stacks before committing on the server thread, then apply the
   final slot changes once and broadcast the menu state.
4. Closing the menu, moving away or replacing the block invalidates the session.
   A data reload invalidates open menus. Two users never share a reservation.

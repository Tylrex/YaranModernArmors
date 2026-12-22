# Verification matrix

These are acceptance criteria, not completed test runs. Use the class locations in
[Project structure](PROJECT_STRUCTURE.md). The current `task check` validates
documentation, not runtime behavior.

## Test selection and isolation

Run graphical clients inside a VM or hidden from launch. Keep the host desktop,
focus, mouse and keyboard available to the user. If isolation is unavailable,
record the blocked scenario instead of launching a visible window.

Select tests by the behavior at risk. Use JUnit for pure rules, GameTest for
world interactions and a real Minecraft client for visuals and multiplayer.
Reserve the full version matrix for releases or compatibility changes. Repeat
a passing run only after a relevant change or a new failure.

## Runtime acceptance

Use the [installation profiles](COMPATIBILITY.md#installation-requirements)
with the same packaged JAR. Verify both before claiming support.

- **Singleplayer:** create a world, craft at the bench, equip the result, save
  and reopen. Check the item, model and attributes after loading.
- **Dedicated server:** start without client-only mods. Join from two clients,
  equip and remove armor, then reconnect. Check the observer's view against
  the wearer's equipment and the server's attributes.
- **Modpack:** run the affected scenario in an isolated copy of a real target
  modpack. Record its version and mod list. Keep original worlds untouched.

## Deterministic tests

| Test | Input | Expected result |
|---|---|---|
| LoadoutTest | Every set, empty slots, wrong slot, mixed Modern | Totals match [Armor](ARMOR.md); no mixed speed bonus |
| LoadoutTest | Two standard and two heavy Special Forces pieces | Recovery active, speed −7.5%; visor removes recovery |
| LoadoutTest | Officer pair, add boots, remove boots twice | 25/10, then 13/5 plus boots, then 25/10 once |
| RecoveryTest | Equip at tick 0, damage at 159 | No heal at 160; first heal at 319, next at 439; removal cancels |
| BenchRecipeTest | Generic and exact ingredients overlap, one unit missing | Find a valid assignment if one exists; never double-count |
| HolsterViewTest | Empty, valid, invalid anchor, oversized ID | Round-trip valid values; reject invalid data without changing state |

## Dedicated server and GameTests

- **EquipmentTests:** compare the same fire hit with and without a complete suit
  at equal armor. Verify quarter damage and continued burning. A ghillie wearer
  reduces eligible visibility, never clears an existing target. Check a boss and
  an observer without a target. Try table, book, repair and rename separately.
- **BenchTests:** place in four directions; test mixed slabs and each valid
  recipe. Try a full inventory, repeated requests, a stale menu, two viewers,
  removal and data reload. Count inputs and outputs before and after each attempt.
- **Server session:** boot without client mods, join, change dimension, die,
  reconnect and restart. Verify no leftover modifiers or lost equipment. Change
  a valid config value then supply an invalid one. Check both server behavior and
  client tooltips against the [config contract](CONFIGURATION.md).

## Visual and compatibility runs

Test one identical JAR on NeoForge 21.1.150, 21.1.233 and 21.1.268 as candidate
points, then repeat on the newest intended build. Use the [build pins](BUILD.md).
For each feasible version run base, TaCZ, Skin Layers and both together. Test
other animation or shader mods one at a time, naming the exact build.

1. Join with Classic and Slim players. Alternate which player wears the armor.
   Inspect each piece, a mixed set, armor stand and inventory preview. Reload
   resources and verify that the next entity does not inherit the previous pose.
2. Compare crouch, sprint, swim, aim and reload from both cameras. Inspect the
   shoulders, helmet, boots and holster. Record the skin layer settings.
3. Put two pistols and a rifle in different slots. Draw, switch hands, drop,
   disconnect, reconnect and remove the belt. Check actual gun identity, ammo
   and attachments. A late observer must see the current pistol or no pistol.
4. Open a copy of a prior save. Check stored stacks, damage, enchantments and
   placed benches before and after a second save. Preserve the original world.

Record commit, JAR hash, Java and loader builds, optional mods and packs, scenario,
expected and observed result, log or screenshot, and PASS, FAIL or SKIP with reason.
Do not claim the whole range from sampled runs.

# Build and verification

Use JDK 21. Run `./gradlew build` for the JAR and JUnit tests, then
`./gradlew runGameTestServer` for the in-world tests. On Windows use
`.\gradlew.bat`. Check the server's required-test summary before recording a pass.

## Task shortcuts

Run `task` in the repository root to list commands. [Task 3](https://taskfile.dev/)
selects the Gradle Wrapper for your OS. Set `JAVA_HOME` to your JDK 21 directory
if the default Java installation is older.

| Command | What it runs |
|---|---|
| `task check` | Documentation, armor totals, recipes and Git whitespace |
| `task test` | JUnit only |
| `task build` | Gradle build, including JUnit and the JAR in `build/libs/` |
| `task verify` | `check` followed by `build`, without starting Minecraft |
| `task gametest` / `task gametest:tacz` | GameTest server without or with TaCZ |
| `task client` / `task client:compat` | Development client without optional mods or with TaCZ and 3D Skin Layers |
| `task client:jei` | Development client with JEI for equipment recipe lookups |
| `task server` / `task server:tacz` | Dedicated server without or with TaCZ, both without a GUI |
| `task data` | NeoForge data generation |

The three TaCZ profiles default to NeoForge 21.1.233. To use another build,
run, for example, `task client:compat COMPAT_NEO=21.1.268`. Use the same
override for `server:tacz` when testing multiplayer. Pass Gradle options after
`--`, for example `task build -- --offline` with cached dependencies.

## Toolchain

Use JDK 21, Mojang mappings and the [NeoForge 1.21.1 ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle).
The project uses Gradle 9.2.1, ModDevGradle 2.0.148 and NeoForge
21.1.150. Pin the wrapper checksum. Centralize mod and dependency versions in
`gradle.properties`. Expand metadata from `src/main/templates`. One distributable
JAR contains both sides. Keep GeckoLib external and required. Compile against
TaCZ, 3D Skin Layers and JEI without bundling them. Only client profiles
load 3D Skin Layers or JEI at runtime.

## Version boundaries

| Component | Evidence | Consequence |
|---|---|---|
| Minecraft | 1.21.1 | Exact game version, not the entire 1.21 series |
| [GeckoLib 4.9.6](https://modrinth.com/mod/geckolib/version/k7D9pAsm) | Embedded NeoForge requirement `[21.1.150,)` | Candidate loader range `[21.1.150,21.2)`, subject to API tests |
| [GeckoLib 4.5.8](https://modrinth.com/mod/geckolib/version/UvKZBX05) | Older metadata lists `21.0.160` | Investigate for earlier loaders only; check renderer signatures before widening support |
| [TaCZ 1.2.0-hotfix2](https://modrinth.com/mod/timeless-and-classics-zero/version/ynVt8gti) | [Source version catalog](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/gradle/libs.versions.toml) targets 21.1.233 | Test separately from the base minimum |
| [3D Skin Layers 1.12.0](https://modrinth.com/mod/3dskinlayers/version/OoBtZ9io) | Metadata lists Minecraft `[1.21.1]` and NeoForge `[20.2,)` | Client test candidate, not proof of fit |
| [JEI 19.27.0.340](https://modrinth.com/mod/jei/version/YAcQ6elZ) | Optional client plugin | Compare the equipment category with the active bench catalog, including counts and ingredient alternatives. |

Compile against the lowest candidate API and run the same artifact on higher
builds. A missing method raises the minimum unless a stable common call exists.
Never bypass dependency checks. Pin one tested GeckoLib build until a wider range
passes. Distribution metadata must match the [tested combinations](BUILD.md#verification).

## Gradle and release checks

The wrapper must expose `clean build`, `runData`, `runClient`, `runServer` and
`runGameTestServer`. Use `gradlew.bat` on Windows and `./gradlew` on Unix.
The GameTest source set is loaded only by the GameTest server. CI checks the
documentation. Before release run the game tests and inspect the JAR
for the mod descriptor, English translations and assets. Reject test classes,
embedded dependencies, source artwork and local configs.

Name the output `build/libs/yaranmodernarmors-<version>+mc1.21.1.jar`. Bump patch
for fixes, minor for compatible additions and major for breaking changes. Attach
the exact tested artifact, its SHA-256, dependency versions, restart instructions,
known issues and migration notes to the release. Test upgrades on a copied world;
restore the previous mod set and backup together if saved data changed.

## Verification

### Results for 0.2.0-beta.13

Both JUnit tests passed on NeoForge 21.1.150. The packaged JAR passed all
nine GameTests on 21.1.268 with TaCZ 1.2.0-hotfix2 and no JEI.
SHA-256: `6b1179efef59b1d83d1fe903cd3d13f48da80778ca44a3af1ed1100fe03d889a`.

Singleplayer checks used NeoForge 21.1.250, GeckoLib 4.9.6, a Classic skin
and Not Enough Animations 1.12.8. Better Combat ran with Player Animator
2.0.4 and Cloth Config 15.0.166.

| Additional mods | In-game results |
|---|---|
| First-person Model 2.8.0, JEI 19.27.0.340 | Looking down showed the vest without a duplicate arm. JEI listed all 38 bench recipes. |
| Better Combat 2.4.0, no JEI | The Heavy glove followed the honey bottle animation. Modern II shoulder pads followed sword swings. |
| First-person Model 2.8.0, Better Combat 2.4.0, JEI 19.76.1.484, MezzConfig 0.7.6 | Heavy gloves followed slashes and a first-person thrust. JEI displayed the correct inputs, counts and outputs for all 38 recipes, listed the bench as the workstation and found four recipes using ghast tears. |

These checks used the default recipes. They did not cover multiplayer or
the animation mods combined with TaCZ or Fresh Animations.

### Results for 0.2.0-beta.12

Both JUnit tests passed on NeoForge 21.1.150. The packaged JAR passed five
project GameTests and four local checks on 21.1.268 with TaCZ 1.2.0-hotfix2.
SHA-256: `cd85f77f86ebffa7d6ac34eb5891335c10eae36d09c3a9bd35e6b33bbde10b5b`.

On 21.1.250 with GeckoLib 4.9.6, crouching in first person exposed the
Slim hand beside the Flamethrower glove in beta.11. With the same skin
and packs in beta.12 the glove followed the hand. Both profiles below
used [Player Extension 1.1.0](https://modrinth.com/resourcepack/fa-player-extension/version/Wj7NeGjP)
above Fresh Animations 1.10.4, Entity Model Features 3.3.11 and Entity
Texture Features 7.2.5.

| Skin and main hand | Additional mods | In-game checks |
|---|---|---|
| Slim, right | TaCZ 1.1.8-hotfix-r7, 3D Skin Layers 1.11.3, Sodium 0.8.13 | Flamethrower and Field I gloves, Glock 17, AK-47, belt and thigh holsters in motion |
| Classic, left | TaCZ 1.2.0-hotfix2, 3D Skin Layers 1.12.0 | Heavy Special Forces and Field I gloves, Glock 17, AK-47, full-body movement |

Gloves stayed aligned while looking up and down, jumping and crouching.
Classic also passed without the optional mods or animation packs. A raised
leg can expose skin above the Special Forces thigh pad in either profile.
These were singleplayer checks. We did not test a full modpack or a second
client for this build.

### Results for 0.2.0-beta.11

Both JUnit tests passed on NeoForge 21.1.150. The packaged JAR passed five
project GameTests and four local checks on 21.1.268 with TaCZ 1.2.0-hotfix2
and no client mods. SHA-256:
`a677b50849a511c775452c47818a129f49767eed56cca7b6dc9d489ff1fa2504`.

On NeoForge 21.1.250 and GeckoLib 4.9.6, we compared all nine uniforms
on Slim and Classic skins with the outer layer off, flat and in 3D. The
hat stayed under helmets and berets. Exposed hair and bare hands stayed
visible. The flat profiles used neither optional mod.

Switching to first person with an empty hand crashed beta.10 with the
TaCZ 1.1.8-hotfix-r7 port. In beta.11 both arm widths rendered an empty
hand, Glock 17 and AK-47 with that port, 3D Skin Layers 1.11.3 and Sodium
0.8.13. Slim also passed with TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0.
These were singleplayer checks with default skin layer settings, not a
full modpack or multiplayer test.

### Results for 0.2.0-beta.10

Both JUnit tests passed on NeoForge 21.1.150. The packaged JAR passed five
project GameTests and four local checks with TaCZ on 21.1.268. SHA-256:
`44af6452c8f6eb47381268a887f7efb0bd59f2153979fb812f11e6789c98438c`.

On a dedicated server, a second client saw the same Glock 17 move from the
Officer belt to the Modern II thigh holster. The Flamethrower pouch sat
behind the belt, clear of the grip. The Desert Eagle also cleared the pouch
with Field I, Field II, Modern I and Modern II leggings. The full
Flamethrower suit showed no thigh pistol.

The wearer used a Slim skin. Both clients ran NeoForge 21.1.268, GeckoLib
4.9.6, TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0. For Classic, we checked
the pouch and holster geometry in the JAR only.

### Results for 0.2.0-beta.9

The Gradle build on NeoForge 21.1.150 passed both JUnit tests. The packaged
JAR passed all five project GameTests and four local checks on 21.1.268
with TaCZ. SHA-256:
`01d2cdccbc2765dd705c4fe602b8b57f3da75fe7ac9dbe265303134c53802850`.

On NeoForge 21.1.268 with GeckoLib 4.9.6, TaCZ 1.2.0-hotfix2 and 3D Skin
Layers 1.12.0, the Classic client showed the Glock 17 and both Desert Eagle
variants in the Officer and Modern II holsters. The Desert Eagle also fit
Field I, Field II and Modern I. All three pistols reached full aim with
and without the Flamethrower chestplate. Without either optional mod, the
Classic client rendered both dominant hands and the Officer's bare hand.

On a dedicated server, the Slim client aimed a Glock 17. Both the server
and the second client recorded full aim. Drawing the pistol cleared the
holster. The observer saw the reload and the pistol return to the thigh.
The dropped stack matched the reloaded Glock with 16 rounds, and the
wearer retained no copy. These checks used the default gun pack.

### Results for 0.2.0-beta.8

The Gradle build on NeoForge 21.1.150 passed both JUnit tests. JAR SHA-256:
`d71dd202da17f74d6926793d106cf36fbcff259062d4ea29ee0a3390d383e64b`.

On 21.1.268 with GeckoLib 4.9.6, the client checks covered all nine
uniforms. The Classic profile ran with and without TaCZ 1.2.0-hotfix2 and
3D Skin Layers 1.12.0. The Slim profile ran with both mods, using a build
that differed from the final JAR only in 16 inventory icons.

The [glove and trouser checks](COMPATIBILITY.md#3d-skin-layers) used a
contrasting left cuff and right trouser leg. Sprint checks covered
Flamethrower boots with and without leggings and the full Field I uniform.
First-person views showed both dominant hands and a drawn Glock 17.
These views did not confirm aim down sights. Dedicated multiplayer and
GameTests were not repeated for this asset update.

### Results for 0.2.0-beta.7

The build on NeoForge 21.1.150 passed both JUnit tests. All five required
GameTests passed on 21.1.268 with TaCZ. The packaged JAR has SHA-256
`ed76ff5d68658d5a670b5289f8b6ad918f75eb377fd3e31cd62e6b5f7f22d6a6`.

With GeckoLib 4.9.6, TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0 on
21.1.268, Classic and Slim players displayed the Glock 17, Desert Eagle
and golden Desert Eagle muzzle down on Modern II leggings and the Officer
belt. A Classic player sprinted with belt and thigh equipment. Comparing
all nine uniforms and four helmets revealed [outer layer overlap](COMPATIBILITY.md#3d-skin-layers).
First-person checks covered both dominant hands, with a plain Classic
client as a control and a Slim client holding a Glock.

On a dedicated server, a second client tracked the belt, removal, crouch,
draw, aim, reload, return to the thigh and drop. The dropped Glock matched
the reloaded stack and no copy remained in the inventory. Aim and reload
were triggered by the server; this does not verify every local input
animation. The observer logged a connection reset when the test server
stopped after the drop. This run did not cover shaders or custom gun packs.

### Earlier 1.0.0 test build (withdrawn)

The Gradle build and all five required GameTests passed on NeoForge
21.1.150 without optional mods. The test JAR has SHA-256
`e0a363cb4805937be3e70b5b5916d91f95b36116a8568408a9aa9140cc34fb40`.
Comparing every uncompressed entry against beta.6 showed one difference:
the version in `META-INF/neoforge.mods.toml`. The dedicated multiplayer
and equipment results below were recorded on beta.6.

The 1.0.0 client ran on NeoForge 21.1.268 with Optimized FPS 3.1.24,
Sodium 0.8.13, GeckoLib 4.9.6, TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0.
It crafted one Field I Harness, showed a Glock 17 on the Modern I thigh
and moved it to the Officer belt. The Officer pair gave 25 armor.

Resource reload completed in the full pack. All four Modern II pieces
remained visible on the armor stand, followed by an Officer preview on
the Slim player. Two rear views each of sprinting and swimming showed
Modern II following the player, with all six skin meshes reporting visible.
The client saved the world and exited normally. Mesa llvmpipe still logged
`glBindTextureUnit` errors during startup. This run did not use shaders.

### Results for 0.2.0-beta.6

On NeoForge 21.1.150 without optional mods, both JUnit tests and all five
required GameTests passed. The enchanting table applied an offer to each
Officer piece, and the anvil accepted a Protection I book. The Modern II
helmet and white visor rejected both methods. All four pieces accepted iron
repairs and could be renamed without repairing them.

The JAR has SHA-256 `248a30d29402db45ce5169194acacf1feb5e175677a09805c8ad68049d134c77`.
Only the Officer enchantment tags and version metadata differ from beta.5.
The packaged JAR also passed all five GameTests on NeoForge 21.1.268 with
TaCZ 1.2.0-hotfix2, including hotbar pistol selection.

Additional local server checks on that profile used oak, birch and acacia
slabs over three iron blocks. The recipe made one bench. It faced the player
in all four directions and yielded one bench with an iron pickaxe. At equal
armor and toughness (20 and 8), a 10-point fire or lava hit took 3 health
points in diamond armor and 0.75 in the Flamethrower suit. Both retained
60 fire ticks. A Wither and a Warden each saw a Ghillie wearer at the
normal visibility multiplier of 1.0.

On NeoForge 21.1.233 with TaCZ 1.2.0-hotfix2 the packaged beta.6 JAR
passed the five repository GameTests and four local server checks.
All nine uniforms matched the [armor guide](ARMOR.md) for armor, toughness,
movement speed and per-piece durability. Equipping iron boots with the
Officer uniform changed armor/toughness from 25/10 to 15/5, including the
boots. Removing them restored 25/10.

On 21.1.268 with GeckoLib 4.9.6, Sodium 0.8.15, TaCZ 1.2.0-hotfix2 and
3D Skin Layers 1.12.0, a Slim player crafted one Field I Harness for four
iron ingots and four leather. Switching from Modern I to Officer moved the
Glock 17 from thigh to belt and gave 25 armor. A Modern II armor stand
showed all four pieces before and after a resource reload. The subsequent
Officer inventory preview showed the cap and belt, and all six skin meshes
reported visible. This singleplayer check used Mesa llvmpipe without shaders.

In [Optimized FPS 3.1.24](https://modrinth.com/modpack/optimized-fps/version/oujrOAVO)
with its bundled Sodium 0.8.13, the same beta.6 JAR rendered Modern I on
a Slim player and Modern II on an armor stand. Crafting one Field I Harness
left 28 iron ingots and 28 leather from 32 of each. Equipping both Officer
pieces awarded **The Honor Is Yours**, showed the Glock on the belt and
gave 25 armor. The full pack again logged `GL_INVALID_OPERATION` in
`glBindTextureUnit` during startup on llvmpipe. The cause is unresolved.
The test VM came under memory pressure during the full pack's resource
reload. Only pre-reload results are confirmed for this profile.

On a 21.1.150 dedicated server with GeckoLib 4.9.6 and neither optional mod,
a player crafted a Field I Harness and reconnected. Client and server agreed
on one harness, 28 of the original 32 iron ingots and 28 of 32 leather.
The Officer uniform still gave 25 armor after reconnecting. Removing the
belt left 3 armor from the cap on both sides. No holster appeared.

On a 21.1.268 dedicated server with TaCZ 1.2.0-hotfix2, two clients also
ran 3D Skin Layers 1.12.0. A late observer saw the Officer belt holster
clear on removal and the Glock move to the Modern II thigh holster.
All six meshes on the remote Slim player reported visible while crouching,
aiming and reloading. After the player holstered and dropped the Glock,
the observer saw an empty holster. The server found no remaining Glock
in the inventory and one matching dropped stack with all 16 rounds.

#### Dedicated server memory

Two runs per profile, in reverse order for the second pair, used copies of
one flat world on NeoForge 21.1.268 with GeckoLib 4.9.6, Java 21, Serial GC
and a 512 MiB heap limit. Both profiles used the same development launcher,
view and simulation distances of 3, no players and no TaCZ. Values are in
MiB after three `/reload` commands and a forced collection at each sample.

| Profile | Used Java heap | Windows working set |
|---|---|---|
| Without Yaran | 169.09, 169.08 | 560.87, 560.80 |
| With Yaran | 169.51, 169.48 | 561.39, 561.00 |

The mean differences were +0.41 MiB of heap and +0.36 MiB of working set.
These measurements overlap; do not add them. They describe idle overhead,
not peak use, per-player cost or a recommended server memory limit.

In a separate 21.1.268 GameTest with TaCZ, 32 NeoForge fake players wore
Special Forces gear. The recovery map and a test instance of the holster
tracker each held 32 entries. Calling both logout handlers brought both
counts to zero while the test still held all player references. This checks
cleanup, not throughput with 32 connected clients. The two-client session
above ran with a 384 MiB heap limit.

#### Client memory

One singleplayer run per profile compared iron armor without Yaran against
Modern II with Yaran in the Slim inventory preview. Both used the same flat
world seed, NeoForge 21.1.268, GeckoLib 4.9.6 and a 1,200 MiB G1 heap limit.
The live Java objects in the Yaran run occupied 2.10 MiB more initially,
2.48 MiB more after one resource reload and 3.67 MiB more after two.
These totals include the integrated server and exclude native memory.
The baked model count stayed at 21. The cube count went from 750 to 802
and remained at 802 on the second reload. Two reloads cannot establish
long-term memory stability.

### Results for 0.2.0-beta.5

Minecraft 1.21.1, Java 21, GeckoLib 4.9.6. The packaged JAR from `25fec68`
has SHA-256 `61634bf9da987dd7f67b914c5abba3bcadb88cf424817dc776c97e2eb7abb799`.
Optional versions: TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0.
The 21.1.268 clients used both. The dedicated server used TaCZ without Skin Layers.

| NeoForge | Scenario | Observed result |
|---|---|---|
| 21.1.150 | Gradle build and GameTest server at `ed9d3e5` | JUnit and all four required GameTests passed, including all 38 recipes in one bench session. |
| 21.1.150 | Singleplayer upgrade from beta.2, neither optional mod | The copied world retained its north-facing bench, Field I Harness and three equipped Special Forces pieces worth 20 armor. An Officer cap added in beta.5 kept 17 damage and Protection II across a full restart. |
| 21.1.150 | 3D Skin Layers only, Slim player | All six skin meshes reported visible in the Modern I and Officer inventory previews. The bench crafted one harness. No pistol appeared. |
| 21.1.233 | TaCZ only, integrated server | The bench crafted one harness. The Glock 17 moved from the right thigh to the belt with Officer gear. The uniform gave 25 armor. |
| 21.1.233 | Dedicated server, one client with both optional mods | Moving the Glock to the offhand cleared the holster. Moving it out of the hotbar showed the Desert Eagle. Removing the belt cleared the display without changing any of the three weapon stacks. |
| 21.1.268 | Two clients on a dedicated server | The observer saw the Glock 17 on the right thigh. The holster cleared on draw and showed the pistol again after tracking resumed. Officer gear moved it to the belt. A separate Slim run confirmed the helmet strap and thigh view from the side. |
| 21.1.268 | Late observer, Slim wearer | The observer received the belt state, then saw the holster clear when the wearer removed the belt. All three gun stacks stayed intact. With Modern II equipped, the observer saw the Glock on the thigh while crouching and no duplicate during aim or reload. The server reported 16 rounds after reloading. |
| 21.1.268 | [Optimized FPS 3.1.24](https://modrinth.com/modpack/optimized-fps/version/oujrOAVO), integrated server | The armor preview and bench rendered. One Field I Harness cost four leather and four iron ingots. Officer gear gave 25 armor. The software renderer logged OpenGL errors during startup. |
| 21.1.268 | [Sodium 0.8.13](https://modrinth.com/mod/sodium/version/uMOpc5uV) and [0.8.15](https://modrinth.com/mod/sodium/version/npJ9iftz), separate profiles without the rest of the pack | Both rendered the Modern I and Officer previews, crafted one harness and reported the Glock 17 on the thigh and then the belt. The main bench panel matched the modpack screenshot pixel for pixel. |

After the 21.1.233 server restarted, the player rejoined with all three guns.
The Glock still had 11 rounds and its light extended magazine. The Officer
uniform gave 25 armor in the Nether, back in the Overworld and after respawn
with `keepInventory` enabled. Removing the belt left 3 armor from the cap.

The client used Mesa llvmpipe without a shader pack. Only the full pack
logged `GL_INVALID_OPERATION` in `glBindTextureUnit` during startup.
The cause is unknown. These checks cover rendering and gameplay, not GPU performance.

These runs do not establish support for every intermediate loader build.
Shader packs, active outer skin layers in motion and upgrades from other
versions remain unverified.

### Running the checks

Run `./gradlew runGameTestServer -PwithTacz -Pneo_version=21.1.233` to exercise
Glock 17 selection with an AK-47 also on the hotbar. For the client use
`./gradlew runClient -PwithTacz -PwithLayers -Pneo_version=21.1.233`. Omit both
optional flags for the base profile. Do not install Skin Layers on a server.

For the first-person regression, use the packaged JAR in a separate NeoForge
21.1.250 profile with the [TaCZ 1.1.8-hotfix-r7 port](https://modrinth.com/mod/tacz-1.21.1/version/62q6mB5Q),
[3D Skin Layers 1.11.3](https://modrinth.com/mod/3dskinlayers/version/5s6lxsQW)
and Sodium 0.8.13. Equip Field I, switch from third person to first person
with an empty hand, then draw a Glock 17 and an AK-47. Compare the same skin
with a beret, the Flamethrower helmet and no headgear. Repeat the headgear
check without optional mods.

For the [Player Extension](COMPATIBILITY.md#fresh-animations-player-extension)
regression, compare the empty hand standing and crouching, then look up,
look down and jump. The glove must move with the hand throughout. Switch
the main hand in Skin Customization and repeat. In third person, check the
boots and thigh holster mid-stride and the Officer belt while crouching.

Select tests by the behavior at risk. Use JUnit for pure rules, GameTest for
world interactions and a real Minecraft client for visuals and multiplayer.
Check compatibility as part of each affected change. For armor rendering,
compare the base profile with Sodium and 3D Skin Layers. For holsters, use
TaCZ with a second player watching. For shared gameplay, include a dedicated
server and a client without optional mods. Run the full matrix for releases
or when a change crosses multiple integrations.

### Runtime acceptance

Use the [installation profiles](COMPATIBILITY.md#installation-requirements)
with the same packaged JAR. Verify both before claiming support.

- **Singleplayer:** create a world, craft at the bench, equip the result, save
  and reopen. Check the item, model and attributes after loading.
- **Dedicated server:** start without client-only mods. Join from two clients,
  equip and remove armor, then reconnect. Check the observer's view against
  the wearer's equipment and the server's attributes.
- **Modpack:** run the affected scenario in an isolated copy of a real target
  modpack. Record its version and mod list. Keep original worlds untouched.

### Deterministic tests

| Test | Input | Expected result |
|---|---|---|
| LoadoutTest | Every set, empty slots, wrong slot, mixed Modern | Totals match [Armor](ARMOR.md); no mixed speed bonus |
| LoadoutTest | Two standard and two heavy Special Forces pieces | Recovery active, speed −7.5%; visor removes recovery |
| LoadoutTest | Officer pair, add boots, remove boots twice | 25/10, then 13/5 plus boots, then 25/10 once |
| RecoveryTest | Equip at tick 0, damage at 159 | No heal at 160; first heal at 319, next at 439; removal cancels |
| BenchRecipeTest | Generic and exact ingredients overlap, one unit missing | Find a valid assignment if one exists; never double-count |
| HolsterViewTest | Empty, valid, invalid anchor, oversized ID | Round-trip valid values; reject invalid data without changing state |

### Dedicated server and GameTests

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
  client tooltips against the [config contract](ARMOR.md#server-configuration).

### Visual and compatibility runs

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

# Compatibility

Target platform: Minecraft Java 1.21.1, Java 21, NeoForge 21.1.x and GeckoLib 4.
The distribution target is one JAR across compatible NeoForge builds. The exact
range depends on the NeoForge APIs and GeckoLib version used by each release.

See [version evidence](BUILD.md#version-boundaries), [TaCZ](COMPATIBILITY.md#tacz-holsters),
[3D Skin Layers](COMPATIBILITY.md#3d-skin-layers) and the [test matrix](BUILD.md#verification).

## Installation requirements

Use one Yaran Modern Armors JAR for both sides. The mod registers items, a
block and a menu, so multiplayer requires a modded client and server.

| Mode | Required installation |
|---|---|
| Singleplayer | Install the mod and GeckoLib in the NeoForge client profile. Its integrated server uses the same installation. |
| Dedicated multiplayer | Install the same mod build and matching GeckoLib version in the server's mods folder and on every joining NeoForge client. |

The dedicated server handles recipes, inventory, attributes and effects without
loading screens or renderers. Clients handle models and the bench screen.
Keep 3D Skin Layers on clients only. For the optional TaCZ profile, install
compatible TaCZ builds on both sides.

## Integration requirements

| Profile | Expected behavior |
|---|---|
| Base game with NeoForge and GeckoLib | Armor works without either optional mod, including after reconnecting to a dedicated server. |
| 3D Skin Layers | Gloves cover the cuffs. Exposed skin stays visible between straps and on bare hands. |
| TaCZ | Pistols sit in the belt or thigh holster. Drawing, switching and removing gear must never duplicate or lose a pistol. |
| Both integrations | A second player sees the correct sleeves and holster while the wearer crouches, aims and reloads. |

## TaCZ holsters

The holster displays one hotbar pistol. It has no storage slot. The original
stack retains all ammunition and attachments. Drawing uses normal hotbar selection;
removing the armor only clears the visual.

### Selection

Load the adapter only when mod ID `tacz` is present. For an equipped piece with
an approved anchor, inspect the nine hotbar slots in index order. Exclude the
selected slot. If a pistol is drawn in either hand, clear the display. Otherwise
use the first eligible pistol. Prefer the thigh over the belt when both are
available. Never insert, consume, serialize or move the actual weapon.

Resolve the stack through `IGun.getIGunOrNull`, then `getGunId(stack)` and
`TimelessAPI.getCommonGunIndex(id)`. Require a present index whose `getType()`
is `pistol`. An unknown type, rifle or unloaded pack yields no candidate. The
standard Glock 17 definition provides a positive fixture. Do not infer type
from the translated item name or treat every gun stack as a pistol.

Recompute on equipment and held-item changes. For unselected hotbar changes,
use a bounded fallback check every five ticks only for eligible wearers. Compare
against the previous [display snapshot](ARCHITECTURE.md#holster-visuals) before broadcasting.

### Rendering boundary

The thigh holster follows the right leg and the Officer belt follows the torso.
The client draws the base gun in TaCZ's fixed item view, muzzle down. It does
not mirror custom attachments. The Glock 17 and both Desert Eagle variants
fit the Modern II and Officer holsters in the default TaCZ pack. Custom
packs can use different model sizes or pivots, so their fit may vary.

### Source references

- [IGun](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/api/item/IGun.java)
- [TimelessAPI](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/api/TimelessAPI.java)
- [CommonGunIndex](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/java/com/tacz/guns/resource/index/CommonGunIndex.java)
- [Glock 17 definition](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/guns/glock_17.json)

## 3D Skin Layers

In beta.8, all seven uniforms with gloves covered the test skin's outer cuff
on Classic and Slim with 3D Skin Layers 1.12.0. The Flamethrower trousers
also kept both reflective stripes visible. Modern II and Officer leave the
hands bare. Skin between thigh straps is visible by design.

If a cuff still shows through a glove, compare the same pose with that
sleeve turned off in **Options → Skin Customization**. Include both views,
the uniform and the arm width in a bug report. The mod leaves your skin
settings alone.

First-person armor follows the arm rendered by Minecraft. An item that
renders without a player arm will not show a floating glove.

Treat `skinlayers3d` as an optional client mod. The dedicated server must not
load its classes or require it on either player. Start with geometry clearance
and the shared [rendering rules](MODELS.md#armor-rendering).

A beret must leave exposed hair visible. A closed helmet must cover the outer
hat layer without clipping. A bare arm must keep its sleeve even when the other
arm has armor. Never toggle the user's global skin settings or hide the entire
player model to solve a single intersection.

The inspected [SkinLayersAPI](https://github.com/tr7zw/3d-Skin-Layers/blob/e5f37c82427156832369986dcd7c8ab7abd58485/src/main/java/dev/tr7zw/skinlayers/api/SkinLayersAPI.java)
exposes mesh and builder hooks. It does not establish that a per-piece visibility
switch exists in the 1.21.1 artifact. Do not replace a global transformer or add
a mixin without a reproduced issue and a version-specific review.

Use two viewers, one with the mod and one without. Compare both arm widths,
hat, jacket, sleeves and trousers at near and far distances. Swap helmets and
remove the chestplate while crouching. Check first person separately: a worn
armor renderer alone does not guarantee first-person sleeves.

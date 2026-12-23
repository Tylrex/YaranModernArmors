# Compatibility

Target platform: Minecraft Java 1.21.1, Java 21, NeoForge 21.1.x and GeckoLib 4.
The distribution target is one JAR across compatible NeoForge builds. The exact
range depends on the NeoForge APIs and GeckoLib version used by each release.

See [TaCZ](#tacz-holsters), [3D Skin Layers](#3d-skin-layers),
[Fresh Animations](#fresh-animations-player-extension), [JEI](#just-enough-items)
and the [tested versions](BUILD.md#verification).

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
| Base game with NeoForge and GeckoLib | Armor works without optional mods, including after reconnecting to a dedicated server. |
| 3D Skin Layers | Gloves cover the cuffs. Exposed skin stays visible between straps and on bare hands. |
| TaCZ | Pistols sit in the belt or thigh holster. Drawing, switching and removing gear must never duplicate or lose a pistol. |
| TaCZ and 3D Skin Layers | A second player sees the correct sleeves and holster while the wearer crouches, aims and reloads. |
| Fresh Animations: Player Extension | Gloves follow the animated hand in first person, including when crouching or looking up and down. |
| First-person Model and Not Enough Animations | Looking down shows the worn vest without an extra arm. Gloves follow the hand when drinking. |
| Better Combat | Shoulder pads follow sword swings and gloves follow the hand during a thrust. |
| JEI | The Equipment Bench category shows the active recipes and material counts. |

## Just Enough Items

Install [JEI](https://modrinth.com/mod/jei) on the client. Hover over a piece
of armor in JEI and press **R** to see its recipe. Press **U** on a material
or the equipment bench to see its uses. These are the default JEI controls.

The Equipment Bench category shows the recipes available in your world.
The numbers are material counts. There is no transfer button: select the
item at the bench and click **Craft** to use materials from your inventory.
JEI is optional and the server does not need it. For JEI 19.76.1.484,
use NeoForge 21.1.238 or newer in the 21.1 series and install
[MezzConfig](https://modrinth.com/mod/mezzconfig) on the client.

## Fresh Animations: Player Extension

To use [Player Extension](https://modrinth.com/resourcepack/fa-player-extension),
install [Entity Model Features](https://modrinth.com/mod/entity-model-features)
and [Entity Texture Features](https://modrinth.com/mod/entitytexturefeatures)
on the client. Enable Player Extension in **Options → Resource Packs**.
If you also use [Fresh Animations](https://modrinth.com/resourcepack/fresh-animations),
place Player Extension above it. The server needs neither the packs nor these two mods.

Gloves follow the arm Minecraft draws for each hand. A mod that replaces
Minecraft's arm renderer entirely can skip the [sleeve pass](MODELS.md#first-person).
If a glove disappears, compare an empty hand with the item equipped and
report the item, main hand and active packs.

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

Keep **Compatibility Mode** enabled in 3D Skin Layers (the default). In
third person the outer layer fits closer to the head under a helmet or
beret, to the torso and arms under a chestplate, and to the legs under
trousers or boots. Hair below berets and skin between straps stay visible.
The Officer belt leaves sleeves alone. Modern II and Officer leave hands bare.

If a cuff still shows through a glove, compare the same pose with that
sleeve turned off in **Options → Skin Customization**. Include both views,
the uniform and the arm width in a bug report. The mod leaves your skin
settings alone.

### How the fit works

On Minecraft 1.21.1, [3D Skin Layers](https://github.com/tr7zw/3d-skin-layers/blob/4a0cdb83850738aecd134d1b3cdd34e8a059ae13/src/main/java/dev/tr7zw/skinlayers/mixin/PlayerRendererMixin.java)
resets the meshes on the player model before each render. In
`RenderPlayerEvent.Pre`, `SkinLayerFit` keeps the visible meshes and changes
their [offsets](https://github.com/tr7zw/3d-skin-layers/blob/4a0cdb83850738aecd134d1b3cdd34e8a059ae13/src/main/java/dev/tr7zw/skinlayers/api/OffsetProvider.java)
for the equipped pieces. Armor geometry and holster positions stay the same.

The mesh adjustment requires 3D Skin Layers 1.7.1 or later in the 1.x series.
It does not cover the separate renderer used with Compatibility Mode off.
See [tested versions](BUILD.md#verification).

When Minecraft draws a flat hat, including without 3D Skin Layers,
`PlayerModelMixin` adjusts only the hat after Minecraft copies the head
pose in `setupAnim`. It skips hidden hats and active 3D meshes. The next
pose restores the original scale when the headgear comes off.

Use two viewers, one with the mod and one without. Compare both arm widths,
hat, jacket, sleeves and trousers at near and far distances. Swap helmets and
remove the chestplate while crouching. Check first person separately: a worn
armor renderer alone does not guarantee first-person sleeves.

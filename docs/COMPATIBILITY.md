# Compatibility

## Installation requirements

Use **Minecraft Java 1.21.1**, **Java 21**, **NeoForge 21.1.150 or newer in
the 21.1 series** and [GeckoLib 4.9.6](https://modrinth.com/mod/geckolib/version/k7D9pAsm).
Install Yaran Modern Armors and GeckoLib together in `mods`. For a dedicated
server, use the same versions on the server and every client. No separate
resource pack is required.

## Optional mods

| Feature | Install on | Versions checked |
|---|---|---|
| [Just Enough Items](#just-enough-items) | Client | 19.27.0.340, 19.76.1.484 |
| [TaCZ pistol holsters](#tacz-holsters) | Client and server | 1.2.0-hotfix2, 1.1.8-hotfix-r7 |
| [3D Skin Layers](#3d-skin-layers) | Client | 1.11.3, 1.12.0 |
| [Fresh Animations: Player Extension](#fresh-animations-player-extension) | Client | 1.1.0 |
| [First-person Model](https://modrinth.com/mod/first-person-model) and [Not Enough Animations](https://modrinth.com/mod/not-enough-animations) | Client | 2.8.0 and 1.12.8 |
| [Better Combat](https://modrinth.com/mod/better-combat) | Client and server | 2.4.0 with Player Animator 2.0.4 and Cloth Config 15.0.166 |
| [Sodium](https://modrinth.com/mod/sodium) | Client | 0.8.13 |

Some optional mods require a newer NeoForge build than the base mod.
See [which combinations were tested together](BUILD.md#client-and-multiplayer-checks).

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

With [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) installed,
wear Field I, Field II, Modern I or Modern II leggings for a thigh holster,
or the Officer Harness for a belt holster. Put a pistol in your hotbar
and select a different item. If both holsters are available, the thigh wins.

The first eligible pistol from the left appears in the holster. Drawing a
pistol in either hand hides it. The holster has no storage slot: ammo and
attachments stay with the gun, even though the display shows only the base
model. Custom gun packs may use different sizes and offsets.

## 3D Skin Layers

Keep **Compatibility Mode** enabled in [3D Skin Layers](https://modrinth.com/mod/3dskinlayers) (the default). In
third person the outer layer fits closer to the head under a helmet or
beret, to the torso and arms under a chestplate, and to the legs under
trousers or boots. Hair below berets and skin between straps stay visible.
The Officer belt leaves sleeves alone. Modern II and Officer leave hands bare.

If a cuff still shows through a glove, compare the same pose with that
sleeve turned off in **Options → Skin Customization**. Include both views,
the uniform and the arm width in a bug report. The mod leaves your skin
settings alone.

The mesh adjustment requires 3D Skin Layers 1.7.1 or later in the 1.x series.
It does not apply to the separate renderer used with Compatibility Mode off.
Without the mod, standard Minecraft hat layers still fit under the headgear.

## Reporting a rendering issue

A high step can expose a strip of skin above the Special Forces thigh pad.
For other gaps or clipping, [report the issue](https://github.com/Tylrex/YaranModernArmors/issues/new/choose)
with a screenshot, the armor piece, Classic or Slim skin, main hand, camera
view and active packs. If possible, include the same pose without the optional
mod and say whether another player sees the problem.

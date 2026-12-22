# Compatibility

Target platform: Minecraft Java 1.21.1, Java 21, NeoForge 21.1.x and GeckoLib 4.
The distribution target is one JAR across compatible NeoForge builds. The exact
range depends on the NeoForge APIs and GeckoLib version used by each release.

See [version evidence](BUILD.md), [TaCZ](integrations/TACZ.md),
[3D Skin Layers](integrations/SKIN_LAYERS.md) and the [test matrix](TESTING.md).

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
| 3D Skin Layers | Exposed layers keep their depth. Covered layers stay inside the sleeves on Classic and Slim skins. |
| TaCZ | Pistols sit in the belt or thigh holster. Drawing, switching and removing gear must never duplicate or lose a pistol. |
| Both integrations | A second player sees the correct sleeves and holster while the wearer crouches, aims and reloads. |

## Version checks

Use the same JAR at the lower bound, an intermediate build and the upper bound.
Record the JAR SHA-256, Java and mod versions, client and server results, and the
scenario tested. Report only tested combinations. If an optional mod has no matching
NeoForge build, mark that combination unavailable.

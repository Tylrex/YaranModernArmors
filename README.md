![Yaran Modern Armors for Minecraft 1.21.1 on NeoForge. Modern, Flamethrower and Ghillie uniforms.](docs/yaran.png)

<p align="center">
  <a href="https://github.com/Tylrex/YaranModernArmors/releases/latest/download/yaranmodernarmors-mc1.21.1.jar"><b>Download JAR</b></a> ·
  <a href="https://github.com/Tylrex/YaranModernArmors/releases/latest">Release notes</a> ·
  <a href="docs/ARMOR.md">Armor guide</a> ·
  <a href="docs/RECIPES.md">Recipes</a> ·
  <a href="docs/COMPATIBILITY.md">Compatibility</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

**Yaran Modern Armors** brings nine military uniforms and four standalone helmets
to Minecraft Java Edition, inspired by the armed forces of Yara in *Far Cry 6*.
Craft a white beret and field harness with supplies from the Overworld, then
venture into the Nether for the ghast tears you need for Special Forces armor.

## Choose your uniform

- **Ghillie** lets you get closer to hostile mobs before they notice you.
  A mob that normally spots you from 16 blocks away now needs to be within 10.4 blocks.
  Camouflage won't shake a mob that's already chasing you.
- **Modern I** gives you 5% extra speed with the red beret set.
  **Modern II** gives you more armor and 3% extra speed with the black helmet set.
- **Special Forces** restores half a heart after eight seconds without damage.
  Swap in Heavy Special Forces pieces for extra protection without losing recovery.
- **Flamethrower** cuts fire and lava damage by 75%. You still catch fire.
- **Officer** is the only uniform you can enchant. Wear just the cap and harness
  and leave your leggings and boots slots empty for the full bonus.

[Compare all nine uniforms and four helmets](docs/ARMOR.md)

## Installation

1. Set up **Minecraft Java 1.21.1** with **Java 21** and
   [NeoForge](https://neoforged.net/) **21.1.150 or newer in the 21.1 series**.
2. Download [Yaran Modern Armors for 1.21.1](https://github.com/Tylrex/YaranModernArmors/releases/latest/download/yaranmodernarmors-mc1.21.1.jar)
   and [GeckoLib 4.9.6 for NeoForge](https://modrinth.com/mod/geckolib/version/k7D9pAsm).
   Put both JARs in your profile's `mods` folder.
3. For multiplayer, install the same two JARs on the server and every client.
   When updating, stop the game and server, remove the previous Yaran JAR
   (even if its filename differs), install the new one and restart.

For older versions and SHA-256 checksums, see [all releases](https://github.com/Tylrex/YaranModernArmors/releases).

Models and textures are included. The mod supports English, Russian and Ukrainian.

In **Creative mode** (1.0.2 and later), look for the Flamethrower helmet on the
**Yaran Modern Armors** tab. The Equipment Bench comes first, followed by
uniforms from lightest to heaviest and the four standalone helmets.

## Craft your first uniform

At a crafting table, place **three wooden slabs** in a row directly above
**three iron blocks**. Open the [Equipment Bench](docs/CRAFTING.md) to unlock
the **Armor of Yara** tab with eight advancements. Choose a piece and click
**Craft**. The bench takes materials from your inventory.

With [JEI](docs/COMPATIBILITY.md#just-enough-items), press **R** on a piece
to see its recipe. With [TaCZ](docs/COMPATIBILITY.md#tacz-holsters), keep a
pistol on your hotbar to carry it on your thigh or Officer belt.

## Package structure

Under `src/main/java/io/github/tylrex/yaranmodernarmors/`:

```text
io.github.tylrex.yaranmodernarmors
├── YaranModernArmors.java      NeoForge entry point and event registration
├── BenchBlock.java             Workbench placement, collision and opening
├── EquipmentAdvancements.java  Server advancement awards
├── registry/                   Bench menu and recipe types
├── armor/                      Armor stats, equipment slots and set matching
├── effects/                    Recovery, camouflage and heat protection
├── bench/                      Menu and crafting rules
├── config/                     Server balance settings
├── compat/tacz/                Pistol selection and holster tracking
├── network/                    Balance settings and holster updates
└── client/                     Client setup and bench screen
    ├── render/                 GeckoLib models, poses and armor layers
    ├── mixin/                  First-person sleeves and flat hats under headgear
    └── compat/                 TaCZ holsters, 3D Skin Layers and JEI recipes
```

[Full source and resource tree](docs/PROJECT_STRUCTURE.md) · [Architecture](docs/ARCHITECTURE.md) ·
[Build and test](docs/BUILD.md) · [Contributing](CONTRIBUTING.md)

## Support and credits

[Report a bug](https://github.com/Tylrex/YaranModernArmors/issues/new/choose) with your mod versions and steps to reproduce it.

- Developer: **Tylrex** (Discord: `wufus42`)
- Original idea: **Y0m1**

---

Code and documentation: [MIT](LICENSE). [Artwork and third-party notices](THIRD_PARTY_NOTICES.md).
This is an unofficial fan project, unaffiliated with Mojang, Microsoft or Ubisoft.

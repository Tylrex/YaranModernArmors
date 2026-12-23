![Yaran Modern Armors for Minecraft 1.21.1 on NeoForge. Modern, Flamethrower and Ghillie uniforms.](docs/yaran.png)

<p align="center">
  <a href="docs/ARMOR.md">Armor guide</a> ·
  <a href="docs/COMPATIBILITY.md">Mod compatibility</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

**Yaran Modern Armors** is a collection of military uniforms for Minecraft Java
inspired by Yara's armed forces in *Far Cry 6*.
The collection spans nine sets, from a white beret and a simple field harness
to the sealed suit of a Yaran flamethrower trooper. Four extra helmets come
in black or white, with a narrow eye slit or a full visor.

## Installation

[Build the beta JAR](docs/BUILD.md) or use the copy provided by your server.
Install it alongside [GeckoLib 4.9.6](https://modrinth.com/mod/geckolib/version/k7D9pAsm)
on the client and dedicated server. Use Minecraft 1.21.1, Java 21 and NeoForge
21.1.150 or later in the 21.1 series. See [Build and verification](docs/BUILD.md)
for Gradle commands and tested combinations.

At a crafting table, place three wooden slabs above three iron blocks. Open the
equipment bench, choose a piece and select **Craft**. Materials come from your
inventory. Red cells mark missing ingredients. Hover over an ingredient to compare
your stock with the recipe. [View all 38 recipes](docs/RECIPES.md) or browse
them in [Just Enough Items](docs/COMPATIBILITY.md#just-enough-items).

Open a bench to unlock the **Armor of Yara** advancement tab. Earn eight
advancements by crafting gear, wearing uniforms, recovering health and surviving
a fire hit. With [TaCZ](docs/COMPATIBILITY.md#tacz-holsters), keep a pistol on
your hotbar to display it on Field or Modern leggings or on the Officer belt.

## Choosing your gear

For a quiet approach, the **Ghillie** suit will cut the distance at which
mobs spot you by 35%. Once they start chasing you, camouflage won't help.

In a fight, **Special Forces** armor will let you recover half a heart after
eight seconds without taking damage. Swap in heavier plates for extra protection
against hard hits. You can mix the two sets and keep the healing bonus.

Heading into the Nether? The **Flamethrower** suit will cut fire and lava damage
by 75%, but you'll still burn. Prefer to choose your own protection? The
**Officer** uniform will be the only set you can enchant.

[Compare all nine sets and helmets](docs/ARMOR.md)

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
[Equipment bench](docs/CRAFTING.md) · [Contributing](CONTRIBUTING.md)

## Credits and contact

- Developer: **Tylrex** (Discord: `wufus42`)
- Original idea: **Y0m1**

---

[MIT License](LICENSE) · [Artwork and third-party notices](THIRD_PARTY_NOTICES.md)

![Yaran Modern Armors for Minecraft 1.21.1 on NeoForge. Modern, Flamethrower and Ghillie uniforms.](docs/yaran.png)

<p align="center">
  <a href="docs/ARMOR.md">Armor guide</a> ·
  <a href="docs/COMPATIBILITY.md">Mod compatibility</a>
</p>

**Yaran Modern Armors** is a collection of military uniforms for Minecraft Java
inspired by Yara's armed forces in *Far Cry 6*.
The collection spans nine sets, from a white beret and a simple field harness
to the sealed suit of a Yaran flamethrower trooper. Four extra helmets come
in black or white, with a narrow eye slit or a full visor.

## Installation

Install **GeckoLib 4.9.6** and the same Yaran Modern Armors JAR on the client
and dedicated server. The alpha targets Minecraft 1.21.1 with NeoForge 21.1.150
and Java 21. See [Build and verification](docs/BUILD.md) for Gradle commands.

At a crafting table, place three wooden slabs above three iron blocks. Open the
equipment bench, choose a piece and select **Craft**. Materials come from your
inventory. [View all 38 recipes](docs/RECIPES.md).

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

Planned layout under `src/main/java/io/github/tylrex/yaranmodernarmors/`:

```text
io.github.tylrex.yaranmodernarmors
├── YaranModernArmors.java   NeoForge entry point and event registration
├── registry/                Armor items, equipment bench and recipe types
├── armor/                   Armor stats, equipment slots and set matching
├── effects/                 Recovery, camouflage and heat protection
├── bench/                   Bench block, menu and crafting rules
├── config/                  Server balance settings
├── compat/tacz/             Pistol selection and holster tracking
├── network/                 Holster updates for nearby players
├── client/                  Client setup and bench screen
│   ├── render/              GeckoLib models, poses and armor layers
│   └── compat/              Holstered weapon rendering
└── data/                    Recipe, loot, tag and item model generation
```

[Full source and resource tree](docs/PROJECT_STRUCTURE.md) · [Architecture](docs/ARCHITECTURE.md) ·
[Equipment bench](docs/CRAFTING.md) · [Contributing](CONTRIBUTING.md)

## Credits

Original idea by **Y0m1**.

---

[MIT License](LICENSE) · [Artwork and third-party notices](THIRD_PARTY_NOTICES.md)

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

## Repository structure

```text
YaranModernArmors/
├── docs/                 Armor, models, compatibility and architecture
├── scripts/              Link and armor stat checks
├── .github/workflows/    Automated checks for pushes and pull requests
├── Taskfile.yml          Local check commands
└── CONTRIBUTING.md       Setup and reporting guidelines
```

See the [package layout](docs/ARCHITECTURE.md) for the split between gameplay,
rendering and optional mods. Run `task check` from the repository root with
the [contributor tools](CONTRIBUTING.md) installed.

---

[MIT License](LICENSE) · [Artwork and third-party notices](THIRD_PARTY_NOTICES.md)

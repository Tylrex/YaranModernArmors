# Mod architecture

The server decides what the wearer has equipped and which effects apply.
Each client draws that equipment using the wearer's skin. Two players looking
at the same uniform should see the same sleeve width, even if their own skins differ.

## Package structure

This is the proposed Java layout for Minecraft 1.21.1 on NeoForge 21.1.x. The repository currently
contains the specifications and their checks. The Java sources and Gradle build
are not included yet.

```text
<base package>/
├── registry/           Stable item and equipment bench IDs
├── armor/              Slot values, durability and enchantment rules
├── effects/            Set bonuses, recovery timers and damage modifiers
├── bench/              Recipe matching and server-side crafting
├── compat/tacz/        Optional pistol identification and holster rules
└── client/
    ├── render/         GeckoLib geometry, textures and attachment points
    └── compat/         TaCZ poses and 3D Skin Layers visibility
```

Only client code may load rendering classes. Keep optional mod types out of
common method signatures so a dedicated server can load the base equipment
without TaCZ or 3D Skin Layers installed.

## Changing armor

Consider a player wearing standard Special Forces armor who equips a heavy
chestplate. Both pieces belong to the same set family. The swap adds two armor
points and keeps recovery active. Replacing the helmet with a standalone visor
breaks the set and resets recovery, even if total armor stays the same.

Recalculate bonuses from the four equipped slots. Replace the previous modifiers
instead of adding another copy on each equipment event. On reconnect, derive the
bonuses from the equipped items again. The [armor guide](ARMOR.md) defines the
numbers and the rules for mixed sets.

## Resources

Paths below are relative to the proposed `src/main/resources/` directory.

```text
META-INF/neoforge.mods.toml     Loader metadata and dependency ranges
assets/<modid>/
├── geo/armor/                 Classic and Slim geometry
├── textures/armor/            Shared armor textures
├── models/item/               Inventory models
└── lang/                      Display names and tooltips
data/<modid>/recipe/           Crafting recipes
```

Use the [model reference](MODELS.md) to pair geometry with its texture.
For example, Modern I has two geometry files but one texture. A skin change
only affects the client's choice of geometry. It must never replace the item
or reset its durability.

## Verification

Run [documentation checks](../CONTRIBUTING.md) for table and link changes.
For gameplay changes, test the chestplate and visor swaps above, then reconnect
and check for duplicate modifiers. For rendering changes, use a Classic wearer
and a Slim observer, swap roles and repeat the [integration checks](COMPATIBILITY.md).

# Project structure

The [README](../README.md#package-structure) summarizes the Java packages. This tree specifies
the target layout. The alpha keeps block registration in the entry point,
the block in BenchBlock, gameplay events in EquipmentEvents and model selection
in UniformRenderer. Config, data providers and optional holster packages are reserved.

One Gradle project, one mod ID `yaranmodernarmors`, one Java package
`io.github.tylrex.yaranmodernarmors` (abbreviated as `<pkg>` below).
Keep the client package in the same JAR behind a physical client entry point.

```text
YaranModernArmors/
├── settings.gradle                  Plugin resolution and project name
├── gradle.properties                Versions, group, mod ID and display name
├── build.gradle                     ModDevGradle, runs, tests and packaging
├── gradlew, gradlew.bat             Unix and Windows launchers
├── gradle/wrapper/                  gradle-wrapper.jar and gradle-wrapper.properties
├── .github/workflows/
│   ├── docs.yml                     Documentation checks (existing)
│   └── build.yml                    Java build, data consistency and GameTests
├── src/main/templates/META-INF/neoforge.mods.toml
├── src/main/java/<pkg>/
│   ├── YaranModernArmors.java       Mod entry point and bus wiring
│   ├── registry/
│   │   ├── ModItems.java            Armor entries, bench item and creative ordering
│   │   └── ModBench.java            Block, menu type, recipe type and serializer
│   ├── armor/
│   │   ├── ArmorCatalog.java        Set keys, pieces, families and default stats
│   │   ├── UniformItem.java         ArmorItem, GeoItem and enchantment policy
│   │   └── Loadout.java             Pure four-slot calculation, no world access
│   ├── effects/
│   │   ├── EquipmentEvents.java     Equipment changes and speed reconciliation
│   │   ├── ProtectionEvents.java    Heat reduction and hostile visibility
│   │   └── Recovery.java            Damage timestamps, healing and cleanup
│   ├── config/ServerConfig.java     Validated server tuning and defaults
│   ├── bench/
│   │   ├── EquipmentBenchBlock.java Placement, facing and opening
│   │   ├── BenchMenu.java           Menu lifetime, selection and craft transaction
│   │   └── BenchRecipe.java         Counted inputs, result, codecs and validation
│   ├── compat/tacz/
│   │   ├── TaczPistols.java         Optional gun index lookup
│   │   └── HolsterTracker.java      Eligibility, observers and visual changes
│   ├── network/HolsterView.java     Display-only payload, codec and registration
│   ├── client/
│   │   ├── ClientSetup.java         Client listeners and screen registration
│   │   ├── BenchScreen.java         Recipe list, costs and craft action
│   │   ├── render/
│   │   │   ├── UniformModel.java    Geometry and texture lookup
│   │   │   └── UniformRenderer.java Wearer pose, slot mask and render cleanup
│   │   └── compat/
│   │       ├── HolsterLayer.java    Client snapshots and attachment transforms
│   │       └── TaczVisuals.java     Optional gun model lookup and draw call
│   └── data/ModData.java            Recipe, loot, tag and item model providers
├── src/test/java/<pkg>/             JUnit tests, excluded from the mod JAR
│   ├── LoadoutTest.java
│   ├── RecoveryTest.java
│   ├── BenchRecipeTest.java
│   └── HolsterViewTest.java
└── src/gametest/java/<pkg>/         Development-only GameTest source set
    ├── EquipmentTests.java
    └── BenchTests.java
```

## Resources

`<id>` is the mod ID. `<item>` means a registry path, `<base>` a filename stem
from [Models](MODELS.md). Resource lookup must not depend on translated names.

```text
src/main/resources/assets/<id>/
├── blockstates/yara_workbench.json        Four horizontal rotations
├── models/block/yara_workbench.json       Static Java block model
├── models/item/yara_workbench.json        Supplied block model parent
├── textures/block/yara_workbench.png      Bench atlas
├── textures/gui/yara_workbench.png        Screen background
├── textures/item/<item>.png                Flat inventory icons for wearables
├── geo/armor/<base>[_slim].geo.json        Wearable geometry
├── textures/armor/<base>.png               Shared between arm widths
└── lang/{en_us,ru_ru,uk_ua}.json           Items, menu, tooltips and errors
src/generated/resources/
├── assets/<id>/models/item/<item>.json     Wearable icons only
├── data/<id>/recipe/yara_workbench.json   Vanilla crafting table recipe
├── data/<id>/recipe/bench/<item>.json      One equipment recipe per item
├── data/<id>/loot_table/blocks/yara_workbench.json
├── data/<id>/tags/entity_type/ghillie_exempt.json
└── data/minecraft/tags/block/mineable/pickaxe.json
```

Keep source artwork outside the runtime resources. Review generated JSON in Git;
exclude the generator cache. Never supply the same path from two resource roots.

## Localization

Ship `en_us` (fallback), `ru_ru` and `uk_ua` with identical keys and placeholder
positions. Use `block.yaranmodernarmors.yara_workbench` for the block and item:
Yaran Armor Bench / Бронный верстак Яры / Бронярський верстак Яри.
Use `item.yaranmodernarmors.<item>` for wearables and `gui.yaranmodernarmors.*`
for actions, missing ingredients and errors. Send translation keys and arguments,
never server-localized text. Check all three languages at the smallest GUI width.

## Adding a uniform

Add a catalog row with a permanent key, slots, model stem and effect family.
Supply geometry, icons, texture, translations and recipe costs. Generate item models
and recipes. Check all slots in isolation and on both skin types. A new color or
stat line should require no new renderer, packet or Java subclass. A genuinely
new effect needs its own rule and a test in [Testing](BUILD.md#verification).

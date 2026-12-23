# Project structure

The [README](../README.md#package-structure) summarizes the Java packages. The mod
uses one Gradle project and one ID, `yaranmodernarmors`. Below, `<pkg>` is
`io/github/tylrex/yaranmodernarmors` and `<id>` is the mod ID.

```text
YaranModernArmors/
├── build.gradle, settings.gradle, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/
├── Taskfile.yml                       Local checks, builds and development runs
├── scripts/check_docs.py              Documentation and equipment checks
├── .github/
│   ├── ISSUE_TEMPLATE/bug.yml          Bug report form
│   └── workflows/
│       ├── docs.yml                   Documentation checks
│       └── release.yml                Gradle build and optional draft release
├── src/main/templates/META-INF/neoforge.mods.toml
├── src/main/java/<pkg>/
│   ├── YaranModernArmors.java         Entry point, registration and creative tabs
│   ├── BenchBlock.java                Shapes, placement and viewer lifetime
│   ├── EquipmentAdvancements.java     Server awards
│   ├── registry/ModBench.java         Menu, recipe type and serializer
│   ├── armor/                         ArmorCatalog, UniformItem and Loadout
│   ├── bench/                         BenchMenu and BenchRecipe
│   ├── effects/EquipmentEvents.java   Attributes, recovery, heat and detection
│   ├── config/ServerConfig.java       Synced balance rules
│   ├── compat/tacz/                   TaczPistols and HolsterTracker
│   ├── network/BalanceView.java       Effective settings for tooltips
│   ├── network/HolsterView.java       Clientbound visual snapshot
│   └── client/
│       ├── BenchScreen.java           Menu controls and client registration
│       ├── render/UniformRenderer.java
│       ├── mixin/
│       │   ├── PlayerModelMixin.java  Flat hat fit after player animation
│       │   └── PlayerRendererMixin.java First-person sleeves after arm animation
│       └── compat/                    HolsterLayer, SkinLayerFit and BenchJeiPlugin
├── src/test/java/<pkg>/armor/LoadoutTest.java
└── src/gametest/
    ├── java/<pkg>/BenchTests.java
    ├── java/<pkg>/EnchantingTests.java
    └── resources/data/<id>/structure/empty.nbt
```

## Resources

```text
src/main/resources/
├── yaranmodernarmors.mixins.json
├── assets/<id>/
│   ├── animations/static.animation.json
│   ├── blockstates/yara_workbench.json
│   ├── geo/armor/<base>[_slim].geo.json
│   ├── lang/{en_us,ru_ru,uk_ua}.json
│   ├── models/{block,item}/
│   └── textures/{armor,block,gui,item}/
└── data/
    ├── <id>/advancement/equipment/
    ├── <id>/recipe/bench/<item>.json
    ├── <id>/recipe/yara_workbench.json
    ├── <id>/loot_table/blocks/yara_workbench.json
    ├── minecraft/tags/block/mineable/pickaxe.json
    └── minecraft/tags/item/enchantable/    Officer enchantment categories
```

## Localization

Keep keys and placeholders aligned across all three languages. Use the block key
for the bench item and the menu title. Use `advancements.yaranmodernarmors.*`
for titles and descriptions, and `tooltip.yaranmodernarmors.*` for bonuses.

## Adding a uniform

Add a catalog row with a permanent key, slots, model stem and effect family.
Supply geometry, icons, texture, translations and recipe costs. Include item models
and recipes. Check all slots in isolation and on both skin types. A new color or
stat line should require no new renderer, packet or Java subclass. A genuinely
new effect needs its own rule and a test in [Testing](BUILD.md#verification).

# Build and distribution

This is the Gradle build contract. Only `task check` is runnable in the current
checkout. Do not publish a documentation checkout as a playable mod.

## Toolchain

Use JDK 21, Mojang mappings and the [NeoForge 1.21.1 ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle).
The inspected template uses Gradle 9.2.1, ModDevGradle 2.0.151 and NeoForge
21.1.268. Pin the wrapper checksum. Centralize mod and dependency versions in
`gradle.properties`. Expand metadata from `src/main/templates`. One distributable
JAR contains both sides. Keep GeckoLib external and required, TaCZ optional and
compile-only where imported, and Skin Layers in the client test profile only.

## Version boundaries

| Component | Evidence | Consequence |
|---|---|---|
| Minecraft | 1.21.1 | Exact game version, not the entire 1.21 series |
| [GeckoLib 4.9.6](https://modrinth.com/mod/geckolib/version/k7D9pAsm) | Embedded NeoForge requirement `[21.1.150,)` | Candidate loader range `[21.1.150,21.2)`, subject to API tests |
| [GeckoLib 4.5.8](https://modrinth.com/mod/geckolib/version/UvKZBX05) | Older metadata lists `21.0.160` | Investigate for earlier loaders only; check renderer signatures before widening support |
| [TaCZ 1.2.0-hotfix2](https://modrinth.com/mod/timeless-and-classics-zero/version/ynVt8gti) | [Source version catalog](https://github.com/MCModderAnchor/TACZ/blob/3d994ee93683a0e6f6234bb07b49bd1fb26e26a2/gradle/libs.versions.toml) targets 21.1.233 | Test separately from the base minimum |
| [3D Skin Layers 1.12.0](https://modrinth.com/mod/3dskinlayers/version/OoBtZ9io) | Metadata lists Minecraft `[1.21.1]` and NeoForge `[20.2,)` | Client test candidate, not proof of fit |

Compile against the lowest candidate API and run the same artifact on higher
builds. A missing method raises the minimum unless a stable common call exists.
Never bypass dependency checks. Pin one tested GeckoLib build until a wider range
passes. Distribution metadata must match the [tested combinations](TESTING.md).

## Gradle and release checks

The wrapper must expose `clean build`, `runData`, `runClient`, `runServer` and
`runGameTestServer`. Use `gradlew.bat` on Windows and `./gradlew` on Unix.
Wire the development GameTest source set only into test runs. CI regenerates
resources, checks for tracked and untracked drift, runs tests and inspects the JAR
for the mod descriptor, English translations and assets. Reject test classes,
embedded dependencies, source artwork and local configs.

Name the output `build/libs/yaranmodernarmors-<version>+mc1.21.1.jar`. Bump patch
for fixes, minor for compatible additions and major for breaking changes. Attach
the exact tested artifact, its SHA-256, dependency versions, restart instructions,
known issues and migration notes to the release. Test upgrades on a copied world;
restore the previous mod set and backup together if saved data changed.

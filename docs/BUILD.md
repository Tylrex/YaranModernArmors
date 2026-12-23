# Build and verification

Use **JDK 21** and the Gradle Wrapper from the repository root. The first
build downloads dependencies. No Minecraft installation is needed to compile.

| Platform | Build and run JUnit | Run the five server GameTests |
|---|---|---|
| Windows (PowerShell) | `.\gradlew.bat build` | `.\gradlew.bat runGameTestServer` |
| Linux or macOS | `./gradlew build` | `./gradlew runGameTestServer` |

The distributable is `build/libs/yaranmodernarmors-<version>+mc1.21.1.jar`.
Use the same file on both sides with [GeckoLib 4.9.6](COMPATIBILITY.md#installation-requirements).
The build targets NeoForge 21.1.150 by default. TaCZ, 3D Skin Layers and JEI
are compile-time dependencies and only load in the profiles that request them.
Test classes and external mods are not bundled.

## Task shortcuts

For documentation checks, install Python 3.12 and Git. [Task 3](https://taskfile.dev/)
selects the Gradle Wrapper for your OS. Run `task` in the repository root to list
commands. Set `JAVA_HOME` to your JDK 21 directory if the default Java is older.

| Command | What it runs |
|---|---|
| `task check` | Documentation links, armor totals, recipe costs against game data and Git whitespace |
| `task test` | JUnit only |
| `task build` | Gradle build, including JUnit and the JAR in `build/libs/` |
| `task release` | Documentation checks, Gradle build and release files in `build/release/`. Nothing is published. |
| `task verify` | `check` followed by `build`, without starting Minecraft |
| `task gametest` / `task gametest:tacz` | GameTest server without or with TaCZ |
| `task client` / `task client:compat` | Development client without optional mods or with TaCZ and 3D Skin Layers |
| `task client:jei` | Development client with JEI for equipment recipe lookups |
| `task server` / `task server:tacz` | Dedicated server without or with TaCZ, both without a GUI |
| `task data` | NeoForge data generation |

The three TaCZ profiles default to NeoForge 21.1.233. To use another build,
run, for example, `task client:compat COMPAT_NEO=21.1.268`. Use the same
override for `server:tacz` when testing multiplayer. Pass Gradle options after
`--`, for example `task build -- --offline` with cached dependencies.

## Verification

Run `task verify` before submitting code. For gameplay changes, also run
`task gametest` and check the required-test summary. The tests cover crafting
all 38 pieces, equipment bonuses, balance settings, holsters and enchanting.
Run `task gametest:tacz` for the gun integration.

For rendering changes, check Classic and Slim skins in first and third person.
Compare a clean client with the affected [optional mods](COMPATIBILITY.md).
Use a second client on a dedicated server for changes to equipment tracking.
Record the versions, camera angle, pose and item in hand.

### 1.0.1 results

Both JUnit tests passed on NeoForge 21.1.150. The packaged JAR passed five
project GameTests and four additional integration checks on NeoForge 21.1.268
with TaCZ 1.2.0-hotfix2. All compiled classes, assets and data match beta.13.

### Client and multiplayer checks

These are individual test runs during development of 1.0.1. Each used Minecraft
1.21.1 and GeckoLib 4.9.6. They do not cover every combination or shader pack.

| Build and NeoForge | Profile | Observed result |
|---|---|---|
| beta.13 · 21.1.250 | Classic, Not Enough Animations 1.12.8, First-person Model 2.8.0, JEI 19.27.0.340 | Looking down showed the vest without an extra arm. JEI listed 38 recipes. |
| beta.13 · 21.1.250 | Same skin and animation mods, Better Combat 2.4.0, JEI 19.76.1.484, MezzConfig 0.7.6 | Gloves followed sword attacks. All 38 JEI recipes matched the bench, including counts. |
| beta.12 · 21.1.250 | Player Extension 1.1.0, Fresh Animations 1.10.4, EMF 3.3.11, ETF 7.2.5 | Gloves followed crouching, jumping and changes in pitch on Slim (right hand) and Classic (left hand). |
| beta.12 · 21.1.250 | Same packs with TaCZ 1.1.8-hotfix-r7, 3D Skin Layers 1.11.3 and Sodium 0.8.13 on Slim, or TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0 on Classic | Checked the Glock 17 and AK-47 in motion with both arm widths. |
| beta.10 · 21.1.268 | Dedicated server, two clients, Slim wearer, TaCZ 1.2.0-hotfix2 and 3D Skin Layers 1.12.0 | The observer saw the Glock move from the Officer belt to the Modern II thigh. The Flamethrower pouch cleared the pistol grip. |

### Release packaging

The [Build mod workflow](https://github.com/Tylrex/YaranModernArmors/actions/workflows/release.yml)
builds changes to the mod on `main` and keeps the JAR and checksum as a test
artifact for seven days. Players download the latest stable release from the
[README](../README.md), not a development build.

1. Set a new `mod_version` in `gradle.properties`, update the [changelog](../CHANGELOG.md)
   and merge the changes into `main`.
2. In **Actions → Build mod → Run workflow**, select `main` and enable
   **Create a draft release**. The workflow runs the documentation checks and
   `./gradlew releaseFiles`, verifies the checksum and attaches both files to a draft.
3. Test the attached JAR, check the release notes and publish from **Releases**.
   Mark test versions as pre-releases. Only stable versions should become **Latest**.

For a local build, use `task release` or the wrapper's `releaseFiles` task.
Upload both files from `build/release/` to a draft targeting the tested commit.
Keep the asset name `yaranmodernarmors-mc1.21.1.jar` unchanged so the direct
download link continues to work. Its contents match the versioned JAR in `build/libs/`.

# Yaran Modern Armors

Read [README](README.md) and the relevant reference before editing. Keep repository
text in English. Use the repo-documentation skill when available. Keep the landing
page focused on the mod, with technical details in docs/.

## Scope and version control

- Check `git status -sb`, fetch origin and compare with the upstream before editing.
  Preserve local work. Fetch again before publishing and push only when requested.
- Keep [armor values](docs/ARMOR.md) and [model names](docs/MODELS.md) in sync
  with changes. Preserve registry IDs and save data.
- Exclude local worlds, logs, credentials, archives and release binaries.
  Check [asset rights](THIRD_PARTY_NOTICES.md) before adding artwork.

## Mod boundaries

Consult the [source tree](docs/PROJECT_STRUCTURE.md) and [ownership rules](docs/ARCHITECTURE.md)
before choosing a package. Add files with working behavior only. Update the tree
when ownership changes. Use the [test matrix](docs/TESTING.md) to select relevant checks.

- Target Minecraft Java 1.21.1, NeoForge 21.1.x and Java 21. Use the Gradle Wrapper
  for Java builds. Keep dependency versions in one place.
- Keep rendering and skin lookups on the client. The server owns inventory,
  armor attributes and effects. Never register separate Slim items.
- Isolate optional mod classes. Check dedicated server startup without optional
  mods and verify equipment on two players with different skin types.

## Verification

Use one JAR for singleplayer and dedicated multiplayer. Follow the
[isolation and test selection rules](docs/TESTING.md#test-selection-and-isolation):
run graphical clients only inside a VM or hidden from launch, without taking focus.

Run `task check` and review the diff. For mod changes, also run the Gradle build
and relevant [compatibility checks](docs/COMPATIBILITY.md). Distinguish build
results from gameplay tests and report skipped checks.

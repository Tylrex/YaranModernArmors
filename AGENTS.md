# Yaran Modern Armors

- Keep documentation in English. Follow the [package layout](docs/PROJECT_STRUCTURE.md)
  and update it when responsibilities change.
- Target Minecraft Java 1.21.1, NeoForge 21.1.x and Java 21. Use the Gradle Wrapper.
- Ship one JAR. Keep rendering on the client and gameplay on the server.
  Isolate optional dependencies and preserve registry IDs and saved data.
- Keep [armor stats](docs/ARMOR.md), [recipes](docs/RECIPES.md) and
  [models](docs/MODELS.md) in sync. Check [asset rights](THIRD_PARTY_NOTICES.md).
- Run `task check`. For mod changes, build and run the relevant
  [tests](docs/BUILD.md#verification). Report skipped checks.

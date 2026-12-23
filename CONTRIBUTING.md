# Contributing

To report a problem, [open a bug report](https://github.com/Tylrex/YaranModernArmors/issues/new/choose).
Include the steps to reproduce it and your mod versions. For visual issues,
add a screenshot, skin type, camera view and whether another player sees it.
Remove private information from screenshots and logs before posting.

To contribute code, start with the [source tree](docs/PROJECT_STRUCTURE.md)
and [build instructions](docs/BUILD.md).

## Where to make changes

| Change | Reference | What to verify |
|---|---|---|
| Armor balance | [Equipment](docs/ARMOR.md) | Slot totals and mixed sets |
| Geometry or textures | [Models](docs/MODELS.md) | Classic and Slim on a second player |
| Optional mods | [Compatibility](docs/COMPATIBILITY.md) | With and without each integration |
| Package responsibilities | [Architecture](docs/ARCHITECTURE.md) | Client and server ownership |

## Local checks

Run the following from the repository root with Git, [Task 3](https://taskfile.dev/)
and Python 3.12 on your path:

```sh
task check
```

This checks local Markdown links, armor totals and Git whitespace. It also compares
[recipe costs](docs/RECIPES.md) with the 38 default recipe files.
CI runs the documentation checks on pushes and pull requests.

For mod changes, use JDK 21 and run `task verify` to include JUnit and the JAR
build. See [Task shortcuts](docs/BUILD.md#task-shortcuts) for GameTests and
client and server profiles.

## Pull requests

Explain the player-visible change and list the checks you ran. Include a
before-and-after example for balance changes or matching screenshots for
rendering changes. Keep built JARs, local worlds and logs out of the patch.
Only submit artwork you have permission to distribute.

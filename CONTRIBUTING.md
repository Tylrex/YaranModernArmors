# Contributing

Start with the [source tree](docs/PROJECT_STRUCTURE.md). The [build contract](docs/BUILD.md)
lists dependency constraints and the [test matrix](docs/BUILD.md#verification) defines what to verify.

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

This checks local Markdown links, armor totals, [recipe coverage](docs/RECIPES.md)
and Git whitespace. CI runs the documentation checks on pushes and pull requests.

For mod changes, use JDK 21 and run `task verify` to include JUnit and the JAR
build. See [Task shortcuts](docs/BUILD.md#task-shortcuts) for GameTests and
client and server profiles.

## Pull requests and bug reports

For balance changes, update the [equipment table](docs/ARMOR.md) and give one
before-and-after example. For rendering issues, include mod versions, skin type,
camera perspective and a screenshot. State whether another player sees the same issue.

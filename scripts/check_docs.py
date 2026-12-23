"""Check documentation links, armor totals and the default bench recipes."""

import json
import re
from pathlib import Path
from urllib.parse import urlsplit

pages = [p for p in Path(".").glob("*.md") if p.name != "AGENTS.override.md"]
pages.extend(Path("docs").rglob("*.md"))
for page in pages:
    for link in re.findall(r"\]\(([^)]+)\)", page.read_text(encoding="utf-8")):
        target = urlsplit(link)
        if not target.scheme and target.path and not (page.parent / target.path).is_file():
            raise SystemExit(f"{page}: broken link: {link}")

armor = Path("docs/ARMOR.md").read_text(encoding="utf-8")
table = armor.partition("| Uniform |")[2].split("\n\n", 1)[0]
rows = [line for line in table.splitlines() if line.startswith("| ")]
if len(rows) != 9:
    raise SystemExit(f"Expected 9 armor sets, found {len(rows)}")
for row in rows:
    name, total, slots = (cell.strip() for cell in row.split("|")[1:4])
    pieces, _, bonus = slots.partition(" + ")
    parts = [int(value) for value in pieces.split("/")]
    if name == "Officer":
        if len(parts) != 2 or not bonus:
            raise SystemExit("Officer requires two items and a set bonus")
        parts.append(int(bonus))
    elif len(parts) != 4 or bonus:
        raise SystemExit(f"{name}: expected four pieces")
    if min(parts) < 0 or sum(parts) != int(total):
        raise SystemExit(f"{name}: {slots} does not match {total}")

# Check membership as well as the count: a duplicate can mask a missing recipe.
sets = ("field_1", "field_2", "modern_1", "modern_2", "ghillie", "special", "heavy", "flame")
expected = {f"{key}_{part}" for key in sets for part in ("helmet", "chestplate", "leggings", "boots")}
expected.update({"officer_helmet", "officer_chestplate", "slit_white", "slit_black", "visor_white", "visor_black"})
recipes = Path("docs/RECIPES.md").read_text(encoding="utf-8")
bench = Path("src/main/resources/data/yaranmodernarmors/recipe/bench")
if {p.stem for p in bench.glob("*.json")} != expected:
    raise SystemExit("Bench recipe files do not match the equipment catalog")
outputs = []
for line in recipes.splitlines():
    if not line.startswith("| `"):
        continue
    _, output, ingredients, _ = line.split("|")
    item = output.strip(" `")
    outputs.append(item)
    costs = ingredients.strip().split(", ")
    if not 1 <= len(costs) <= 9 or not all(
        re.fullmatch(r"([1-9]|[1-5][0-9]|6[0-4]) [a-z0-9_]+", cost) for cost in costs
    ):
        raise SystemExit(f"Invalid ingredient counts or format: {line}")
    if item not in expected:
        raise SystemExit(f"Unknown recipe: {item}")
    recipe = json.loads((bench / f"{item}.json").read_text(encoding="utf-8"))
    if recipe["output"] != f"yaranmodernarmors:{item}":
        raise SystemExit(f"Wrong recipe output for {item}")
    actual = sorted((cost["count"], cost["ingredient"]["item"]) for cost in recipe["costs"])
    listed = sorted((int(n), f"minecraft:{name}") for n, name in (cost.split() for cost in costs))
    if actual != listed:
        raise SystemExit(f"{item}: listed costs {listed} differ from recipe {actual}")
if sorted(outputs) != sorted(expected):
    raise SystemExit(f"Check duplicate or mismatched recipes: {expected.symmetric_difference(outputs)}")

print(f"OK: {len(pages)} documents, {len(rows)} armor sets, {len(outputs)} recipes")

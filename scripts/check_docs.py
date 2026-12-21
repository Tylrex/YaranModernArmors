"""Check relative documentation links and armor totals from the repository root."""

import re
from pathlib import Path
from urllib.parse import urlsplit

pages = [*Path(".").glob("*.md"), *Path("docs").rglob("*.md")]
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
    parts = [int(value) for value in slots.split("/")]
    if len(parts) != 4 or min(parts) < 0 or sum(parts) != int(total):
        raise SystemExit(f"{name}: {slots} does not match {total}")

print(f"OK: {len(pages)} documents, {len(rows)} armor sets")

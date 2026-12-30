"""Validate the optional Booklet recipe rotation and guide pages."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/polycraftingtable"
LOADED = {"condition": "fabric:all_mods_loaded", "values": ["booklet"]}
ABSENT = {"condition": "fabric:not", "value": LOADED}


def check(condition, message):
    if not condition:
        raise SystemExit(f"FAIL {message}")
    print(f"PASS {message}")


for name, condition in (
    ("polydex_from_polymer_table", ABSENT),
    ("encyclopedia_from_polymer_table", LOADED),
    ("polydex_from_encyclopedia", LOADED),
):
    for path in (DATA / "recipe" / f"{name}.json", DATA / "advancement/recipes/misc" / f"{name}.json"):
        check(json.loads(path.read_text()).get("fabric:load_conditions") == [condition],
              f"{path.parent.name}/{path.name} loads under the right Booklet condition")

for name in ("polymer_crafting_table", "polydex_from_vanilla_table"):
    value = json.loads((DATA / "recipe" / f"{name}.json").read_text())
    check("fabric:load_conditions" not in value, f"{name} is available with or without Booklet")

encyclopedia = json.loads((DATA / "recipe/polydex_from_encyclopedia.json").read_text())
check(encyclopedia["ingredients"] == [{
    "fabric:type": "fabric:components",
    "base": "booklet:guidebook",
    "components": {"booklet:page": "booklet:index"},
}], "only the main Encyclopedia converts into a Polydex")

pages = DATA / "booklet/pages/en_us"
names = {path.stem for path in pages.glob("*.txt")}
check(names == {"guide", "polydex", "polymer_crafting_table", "encyclopedia"}, "all guide pages exist")
check("category=booklet:main_page" in (pages / "guide.txt").read_text(),
      "the guide is listed in the Encyclopedia")
for path in pages.glob("*.txt"):
    links = re.findall(r"<pagelink 'polycraftingtable:([a-z_]+)'>", path.read_text())
    check(links and set(links) <= names, f"{path.name} links only to existing pages")

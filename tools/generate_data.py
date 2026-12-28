"""Generate the Nightmare Altar recipes, tool recipes, and workstation recipe."""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src" / "main" / "resources" / "data" / "nightmare_core"
RECIPES = DATA / "recipes"
FORGING = RECIPES / "forging"
ADVANCEMENTS = DATA / "advancements" / "recipes"
RECIPES.mkdir(parents=True, exist_ok=True)
FORGING.mkdir(parents=True, exist_ok=True)
ADVANCEMENTS.mkdir(parents=True, exist_ok=True)

RECIPE_UNLOCK = "minecraft:recipe_unlocked"
INVENTORY_CHANGED = "minecraft:inventory_changed"
FRAGMENT = "nightmare_core:nightmare_fragment"
DEFAULT_FORGE_TIME = 100

# Old vanilla trinket recipes are intentionally removed. The Forge replaces them.
LEGACY_TRINKETS = [
    "ember_heart", "dreamrend_fang", "fleet_feather", "stonebound_pendant",
    "vigil_carapace", "echo_bell", "dreamhunter_eye", "ember_crown",
    "tidal_pendant", "rift_eye", "vigil_lantern", "hollow_charm",
    "abyssal_crown", "void_gauntlet", "fate_dice",
]

# name: (ingredients, fragment cost)
# Each ingredient is either "namespace:item_id" (count 1) or ("namespace:item_id", count).
FORGING_RECIPES = {
    # Tier 1: five basic attribute trinkets. Fuel 16.
    "moonlit_charm": (["nightmare_core:ashen_cinder", "minecraft:glowstone_dust", "minecraft:gold_ingot", "minecraft:white_wool"], 16),
    "bloodmoon_bracer": (["nightmare_core:tidal_tear", "minecraft:redstone_block", "minecraft:iron_ingot", "minecraft:leather"], 16),
    "dusk_charm": (["nightmare_core:ashen_cinder", "minecraft:coal", "minecraft:feather", "minecraft:leather"], 16),
    "dream_sand_pouch": (["nightmare_core:hollow_shell", "minecraft:sand", "minecraft:glowstone_dust", "minecraft:sugar"], 16),
    "thorn_bracer": (["nightmare_core:vigil_eye", "minecraft:cactus", "minecraft:iron_ingot", "minecraft:leather"], 16),

    # Tier 2: requires a Tier 1 trinket. Fuel 32.
    "ember_crown": (["nightmare_core:bloodmoon_bracer", "nightmare_core:ashen_cinder", "minecraft:gold_ingot", "minecraft:blaze_powder", "minecraft:nether_brick"], 32),
    "tidal_pendant": (["nightmare_core:moonlit_charm", "nightmare_core:tidal_tear", "minecraft:prismarine_shard", "minecraft:heart_of_the_sea", "minecraft:lapis_lazuli"], 32),
    "rift_eye": (["nightmare_core:dusk_charm", "nightmare_core:rift_shard", "minecraft:ender_pearl", "minecraft:amethyst_shard", "minecraft:glowstone_dust"], 32),
    "vigil_lantern": (["nightmare_core:dream_sand_pouch", "nightmare_core:vigil_eye", "minecraft:glowstone", "minecraft:gold_ingot", "minecraft:soul_lantern"], 32),
    "hollow_charm": (["nightmare_core:thorn_bracer", "nightmare_core:hollow_shell", "minecraft:bone", "minecraft:leather", "minecraft:iron_ingot"], 32),
    "moonshadow_cloak": (["nightmare_core:moonlit_charm", "minecraft:phantom_membrane", "minecraft:blue_ice", "minecraft:feather", "minecraft:leather"], 32),
    "bloodpact_ring": (["nightmare_core:bloodmoon_bracer", "minecraft:gold_ingot", "minecraft:redstone_block", "minecraft:ghast_tear", "minecraft:lapis_lazuli"], 32),

    # Tier 3: seven curse-suppression trinkets plus three advanced trinkets.
    # Every Tier 3 recipe requires a Tier 2 trinket. Fuel 64.
    "ember_heart": (["nightmare_core:ember_crown", "minecraft:nether_star", "nightmare_core:ashen_cinder", "minecraft:blaze_powder", "minecraft:glistering_melon_slice", "minecraft:ghast_tear"], 64),
    "dreamrend_fang": (["nightmare_core:bloodpact_ring", "minecraft:nether_star", "nightmare_core:rift_shard", "minecraft:iron_sword", "minecraft:flint", "minecraft:phantom_membrane"], 64),
    "fleet_feather": (["nightmare_core:moonshadow_cloak", "minecraft:nether_star", "nightmare_core:hollow_shell", "minecraft:feather", "minecraft:sugar", "minecraft:rabbit_foot"], 64),
    "stonebound_pendant": (["nightmare_core:tidal_pendant", "minecraft:nether_star", "nightmare_core:ashen_cinder", "minecraft:stone", "minecraft:obsidian", "minecraft:iron_ingot"], 64),
    "vigil_carapace": (["nightmare_core:vigil_lantern", "minecraft:nether_star", "nightmare_core:vigil_eye", "minecraft:shield", "minecraft:scute", "minecraft:iron_ingot"], 64),
    "echo_bell": (["nightmare_core:hollow_charm", "minecraft:nether_star", "nightmare_core:hollow_shell", "minecraft:amethyst_shard", "minecraft:gold_ingot", "minecraft:echo_shard"], 64),
    "dreamhunter_eye": (["nightmare_core:rift_eye", "minecraft:nether_star", "nightmare_core:vigil_eye", "minecraft:spyglass", "minecraft:glowstone_dust", "minecraft:amethyst_shard"], 64),
    "abyssal_crown": (["nightmare_core:ember_crown", "minecraft:nether_star", "nightmare_core:ashen_cinder", "nightmare_core:tidal_tear", "minecraft:obsidian", "minecraft:wither_skeleton_skull"], 64),
    "void_gauntlet": (["nightmare_core:hollow_charm", "minecraft:nether_star", "nightmare_core:rift_shard", "nightmare_core:hollow_shell", "minecraft:echo_shard", "minecraft:obsidian"], 64),
    "fate_dice": (["nightmare_core:rift_eye", "minecraft:nether_star", "nightmare_core:vigil_eye", "nightmare_core:hollow_shell", "minecraft:amethyst_shard", "minecraft:gold_block"], 64),
}


def item(value):
    return {"item": value}


def forge_ingredient(value):
    if isinstance(value, tuple):
        item_id, count = value
        if count <= 1:
            return item(item_id)
        return {"count": count, "ingredient": item(item_id)}
    return item(value)


def shaped(recipe_id, pattern, key, unlock_item):
    recipe = {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"item": f"nightmare_core:{recipe_id}"},
    }
    write_recipe(recipe_id, recipe, unlock_item)


def write_recipe(recipe_id, recipe, unlock_item):
    (RECIPES / f"{recipe_id}.json").write_text(
        json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    advancement = {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_item": {
                "trigger": INVENTORY_CHANGED,
                "conditions": {"items": [{"items": [unlock_item]}]},
            },
            "has_the_recipe": {
                "trigger": RECIPE_UNLOCK,
                "conditions": {"recipe": f"nightmare_core:{recipe_id}"},
            },
        },
        "requirements": [["has_item", "has_the_recipe"]],
        "rewards": {"recipes": [f"nightmare_core:{recipe_id}"]},
    }
    (ADVANCEMENTS / f"{recipe_id}.json").write_text(
        json.dumps(advancement, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def shapeless(recipe_id, ingredients, result_item, count, unlock_item):
    recipe = {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [item(value) for value in ingredients],
        "result": {"item": result_item, "count": count},
    }
    write_recipe(recipe_id, recipe, unlock_item)


def write_forging(recipe_id, ingredients, fragment_cost, forge_time=DEFAULT_FORGE_TIME):
    recipe = {
        "type": "nightmare_core:forging",
        "ingredients": [forge_ingredient(value) for value in ingredients],
        "fragment_cost": fragment_cost,
        "forge_time": forge_time,
        "result": {"item": f"nightmare_core:{recipe_id}"},
    }
    (FORGING / f"{recipe_id}.json").write_text(
        json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for name in LEGACY_TRINKETS:
        for path in (RECIPES / f"{name}.json", ADVANCEMENTS / f"{name}.json"):
            if path.exists():
                path.unlink()

    shaped(
        "nightmare_prism",
        [" A ", "FGF", " A "],
        {"A": item("minecraft:amethyst_shard"), "F": item(FRAGMENT), "G": item("minecraft:glass")},
        FRAGMENT,
    )
    shaped(
        "dream_anchor",
        [" F ", "FCF", " O "],
        {"F": item(FRAGMENT), "C": item("minecraft:compass"), "O": item("minecraft:obsidian")},
        FRAGMENT,
    )
    shaped(
        "ember_blade",
        [" F ", "FSF", " B "],
        {"F": item(FRAGMENT), "S": item("minecraft:iron_sword"), "B": item("minecraft:blaze_powder")},
        FRAGMENT,
    )
    shaped(
        "nightmare_forge",
        ["FRF", "SBS", "FRF"],
        {"F": item(FRAGMENT), "R": item("nightmare_core:rift_shard"),
         "S": item("minecraft:stone"), "B": item("minecraft:crafting_table")},
        FRAGMENT,
    )
    shaped(
        "nightmare_matter",
        ["FFF", "FFF", "FFF"],
        {"F": item(FRAGMENT)},
        FRAGMENT,
    )

    for trinket in [
        "moonlit_charm",
        "bloodmoon_bracer",
        "dusk_charm",
        "dream_sand_pouch",
        "thorn_bracer",
    ]:
        shapeless(
            f"recycle_{trinket}",
            [f"nightmare_core:{trinket}"],
            FRAGMENT,
            4,
            f"nightmare_core:{trinket}",
        )

    for name, (ingredients, cost) in FORGING_RECIPES.items():
        write_forging(name, ingredients, cost)

    print(f"Generated {len(list(RECIPES.rglob('*.json')))} recipes, "
          f"{len(list(FORGING.glob('*.json')))} forging recipes, and "
          f"{len(list(ADVANCEMENTS.glob('*.json')))} recipe advancements.")


if __name__ == "__main__":
    main()

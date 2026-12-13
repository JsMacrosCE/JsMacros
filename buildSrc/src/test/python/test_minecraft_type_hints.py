"""Check packaged completions after copyTSDoc for the selected Minecraft targets."""

import json
from pathlib import Path
import re
import sys


ROOT = Path(__file__).resolve().parents[4]


def completions(header, alias):
    declaration = re.search(rf"^type {alias} =(.*?)(?=^type |\Z)", header, re.M | re.S)
    assert declaration, f"missing type {alias}"
    return re.findall(r"'([^']+)'", declaration[1])


def check(version):
    classes = ROOT / "common/versions" / version / "build/generated"
    report = json.loads((classes / "minecraft-reports/reports/registries.json").read_text())
    headers = ROOT / "build/docs/targets" / version / "typescript/headers"
    header = (headers / "McIdsAndEnums.d.ts").read_text()
    assert f"Minecraft {version}." in header
    assert (headers.parent / "GenerateTypeHints.js").is_file()
    assert not (headers / "McIdsAndEnums.local.d.ts").exists()
    assert not (headers / "EnumGen").exists()
    assert list(headers.glob("JsMacros-*.d.ts")), "assembly dropped the API declarations"
    assert "interface MinecraftRuntimeIds {}" in header
    for alias in ("ItemId", "BlockId", "EntityId", "SoundId", "Bind", "ItemTag", "BlockTag",
                  "StatusEffectId", "ParticleId", "GameEventName", "CustomStatId",
                  "EnchantmentId", "DamageTypeTag", "AdvancementId", "RecipeId"):
        assert f'MinecraftRuntimeId<"{alias}">' in header, (version, alias)

    for alias, registry in {
        "ItemId": "item",
        "BlockId": "block",
        "SoundId": "sound_event",
        "EntityId": "entity_type",
        "FluidId": "fluid",
        "StatusEffectId": "mob_effect",
    }.items():
        expected = sorted(report[f"minecraft:{registry}"]["entries"])
        assert expected and completions(header, alias) == expected, (version, alias)
    assert "minecraft:is_forest" in completions(header, "BiomeTag")
    assert "minecraft:story/root" in completions(header, "AdvancementId")
    assert "minecraft:crafting_table" in completions(header, "RecipeId")
    keys = completions(header, "Key")
    binds = completions(header, "Bind")
    assert {"key.keyboard.w", "key.mouse.left"} <= set(keys)
    assert {"key.forward", "key.hotbar.1"} <= set(binds)
    assert "key.forward" not in keys and "key.keyboard.w" not in binds
    assert "jsmacrosce.menu" not in binds and "key.debug.environmentAttributeOptions" not in binds
    metadata = json.loads((classes / "minecraft-type-hints/pack.mcmeta").read_text())
    assert {"en_us", "fr_fr"} <= metadata["language"].keys()
    assert completions(header, "Locale") == sorted(metadata["language"])
    assert set(completions(header, "Dimension")) == {
        "minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"
    }
    assert set(completions(header, "PistonBehaviour")) == {
        "NORMAL", "DESTROY", "BLOCK", "IGNORE", "PUSH_ONLY"
    }
    print(f"{version}: registry, tag, key, binding, and language completions verified")


if __name__ == "__main__":
    for minecraft in sys.argv[1:] or ["1.21.5", "26.4"]:
        check(minecraft)

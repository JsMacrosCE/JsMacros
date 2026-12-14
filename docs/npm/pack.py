"""Build a declaration-only npm tarball from an existing JsMacrosCE devkit."""

import argparse
import json
from pathlib import Path
import re
import shutil
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
VERSION = r"\d+\.\d+\.\d+(?:-beta\.\d+|-dev-[0-9a-f]+)?"


def assemble(archive, root):
    match = re.fullmatch(rf"jsmacrosce-devkit-({VERSION})\.zip", archive.name)
    if not match:
        raise ValueError(f"Unexpected devkit filename: {archive.name}")
    version = match[1]
    required = {"Graal.d.ts", "McIdsAndEnums.d.ts", "Minecraft.d.ts", "Structure.d.ts",
                "WorldScannerBuilder.d.ts", f"JsMacros-{version}.d.ts"}
    with ZipFile(archive) as devkit:
        targets = {name.split("/")[0] for name in devkit.namelist()
                   if re.match(r"^\d+(?:\.\d+)+/", name)}
        if not targets:
            raise ValueError("No Minecraft targets in devkit")
        targets = sorted(targets, key=lambda v: tuple(map(int, v.split("."))))
        for target in targets:
            folder = root / target
            folder.mkdir()
            prefix = f"{target}/typescript/headers/"
            # Only ship global declarations. Older devkits also contain nested generator files.
            headers = {name[len(prefix):] for name in devkit.namelist()
                       if name.startswith(prefix) and re.fullmatch(r"[\w.-]+\.d\.ts", name[len(prefix):])
                       and not name.endswith(".local.d.ts")}
            if not required <= headers:
                raise ValueError(f"{target} missing {sorted(required - headers)}")
            references = []
            for name in sorted(headers):
                data = devkit.read(prefix + name)
                if not data or name == "index.d.ts" or (name.startswith("JsMacros-") and name not in required):
                    raise ValueError(f"Unexpected declaration: {prefix}{name}")
                (folder / name).write_bytes(data)
                references.append(f'/// <reference path="./{name}" />\n')
            (folder / "index.d.ts").write_text("".join(references), encoding="utf-8")

    manifest = {
        "name": "@jsmacrosce/types",
        "version": version,
        "description": "JsMacrosCE globals and Minecraft ID completions for JavaScript and TypeScript",
        "license": "MPL-2.0",
        "repository": {"type": "git", "url": "git+https://github.com/JsMacrosCE/JsMacros.git"},
        "homepage": "https://jsmacrosce.com/guide/editor-setup",
        "publishConfig": {"access": "public"},
    }
    (root / "package.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    readme = (HERE / "README.md").read_text(encoding="utf-8")
    readme = readme.replace("VERSION", version).replace("MINECRAFT", targets[-1])
    (root / "README.md").write_text(readme.replace("TARGETS", ", ".join(targets)), encoding="utf-8")
    shutil.copyfile(HERE.parents[1] / "LICENSE", root / "LICENSE")
    print(f"@jsmacrosce/types@{version} for {', '.join(targets)}", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("devkit", type=Path)
    parser.add_argument("--out", type=Path, default=Path("build/npm"))
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory() as work:
        assemble(args.devkit, Path(work))
        subprocess.run(["npm", "pack", "--ignore-scripts", "--silent", "--pack-destination",
                        str(args.out.resolve())], cwd=work, check=True)

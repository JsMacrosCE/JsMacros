# JsMacrosCE devkit

Each Minecraft-numbered folder contains that target's TypeScript headers, Python
stubs and legacy HTML reference. Use only the folder matching your Minecraft
version when configuring an editor; do not load every version's typings together.
The TypeScript example project is in `<Minecraft>/typescript/`.

## Modpack completions

1. Copy `<Minecraft>/typescript/GenerateTypeHints.js` to your instance's
   `config/jsMacros/Macros/` folder.
2. Set `headersDirectory` at the top of the script to the full path of the
   extracted `<Minecraft>/typescript/headers/` folder. Use forward slashes on
   Windows, for example `C:/devkit/26.4/typescript/headers`.
3. Start the matching Minecraft version with your mods loaded and use **Run**
   in JsMacros to run the script once.

The script exports item, block, entity, sound event, key binding, and item and
block tag names, plus the other registry IDs that do not need a connection, such
as status effects, particles, and game events. While you are in a world, it also
exports data-pack and server registries such as enchantments, damage types,
jukebox songs, advancements, and recipes. Its header records which categories it
collected and which it skipped. The editor automatically picks up
`McIdsAndEnums.local.d.ts` alongside the vanilla header. Run the script again
after updating your pack, or remove the local header to restore vanilla-only
suggestions. Keep one local header per TypeScript project to use different
snapshots for different packs.

## Offline reference

`vitepress/` contains the **built** documentation website, with a Minecraft version
selector and local search. No Node installation or site build is needed. To view
it locally with Python 3, run this from the extracted devkit:

```sh
python3 serve-docs.py
```

Open <http://127.0.0.1:8000/>. On Windows, `py -3 serve-docs.py` also works.
Use `--port 8001` to select another port. The server listens only on your machine
and supports the site's extensionless URLs; opening its HTML with `file://` or
using a server without clean-URL support does not provide a working VitePress site.

Alternatively, serve `vitepress/` at the root of an HTTP static server configured
to resolve extensionless paths to their `.html` files. Legacy HTML remains in
`<Minecraft>/web/` for each target.

This devkit contains no language runtimes. JavaScript is included in the mod;
optional GraalPython is a separate `jsmacrosce-ext-graalpy-<release>.jar` download.
Install that JAR in your Minecraft instance's `config/jsMacros/Extensions/`
directory (capital `E`), not in `mods/`.

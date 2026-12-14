# JsMacrosCE devkit

Each Minecraft-numbered folder contains that target's TypeScript headers, Python
stubs and legacy HTML reference. Use only the folder matching your Minecraft
version when configuring an editor; do not load every version's typings together.
The TypeScript example project is in `<Minecraft>/typescript/`.

## Editor setup

For a JavaScript or TypeScript project with a package manager, install
[`@jsmacrosce/types`](https://www.npmjs.com/package/@jsmacrosce/types)
at the matching mod version and [select the Minecraft version](https://jsmacrosce.com/guide/editor-setup#npm)
in your project config. Skip the copied headers when using the package.

### Offline setup

Open your instance's `config/jsMacros/Macros/` folder in your editor. From the
folder for your Minecraft version, copy only what you need.

- **JavaScript** — Copy `typescript/headers/` and `typescript/jsconfig.json`
  into `Macros/`. Open a `.js` file and type `Chat.` to see suggestions.
- **Python** — Copy `python/JsMacrosAC/` into `Macros/` and follow
  `python/README.md` for the guarded import and runtime setup.
- **TypeScript** — Use `typescript/headers/` with your project's `tsconfig.json`.
  The included TypeScript example compiles files in `scripts/` into `build/`.

If you already have a project config, add the headers to its `include` list
instead of replacing it. See [Editor setup](https://jsmacrosce.com/guide/editor-setup)
for separate projects and bundling imports.

## Modpack completions

Copy `typescript/GenerateTypeHints.js` into `Macros/`. When run, it writes
`McIdsAndEnums.local.d.ts` beside the script by default. If it finds
`headers/McIdsAndEnums.d.ts`, it puts the local file alongside it.

If you'd prefer generation elsewhere, set `outputDirectory` to the folder containing
your project config. Make sure the project's `include` list covers the local file.

Join the world or server with your mods loaded and use **Run** in JsMacrosCE
to run the file.

The script exports item, block, entity, sound event, key binding, and item and
block tag names, plus the other registry IDs that do not need a connection, such
as status effects, particles, and game events. While you are in a world, it also
exports data-pack and server registries such as enchantments, damage types,
jukebox songs, advancements, and recipes. Its header records which categories it
collected and which it skipped. Run the script again
after any pack updates, or remove the local header to restore vanilla-only
suggestions.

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

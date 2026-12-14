---
description: "Get JavaScript and Python autocomplete, add IDs from your modpack or server, and share Minecraft types across projects."
outline: deep
---
# Editor setup

Type `Chat.` in a JavaScript macro and your editor can suggest methods such
as `log` and `say`. The TypeScript declarations work directly with `.js`
files. You can keep running them in Minecraft without a build step.

For a new TypeScript project, try the [script template](#typescript-projects).
If you don't use Node.js, follow the [offline setup](#javascript).

## npm

Install [@jsmacrosce/types](https://www.npmjs.com/package/@jsmacrosce/types)
as a development dependency. Match the package version to your **mod release**.
For JsMacrosCE 2.4.0, choose your package manager below.

```bash
npm install -D -E @jsmacrosce/types@2.4.0
# or
pnpm add -D -E @jsmacrosce/types@2.4.0
```

Select your **Minecraft version** in `jsconfig.json` or `tsconfig.json`.
For Minecraft 26.4, use these settings.

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "types": ["@jsmacrosce/types/26.4"],
    "lib": ["ES2022"],
    "noEmit": true,
    "skipLibCheck": true
  }
}
```

In an existing project, keep your build settings and add the package to
`compilerOptions.types` alongside any other globals. Remove `typeRoots: []` and
any copies of the devkit headers. Each project should load just one
Minecraft version from the list in the installed package's README.
Open a script and type `Chat.` to check autocomplete. No import is needed.

::: details Open VS Code from Minecraft
Enable **Use external editor** in JsMacrosCE settings. The default command
is `code %MacroFolder %File`. It opens the macro folder and the selected
file together so VS Code finds your project settings. If the built-in editor
opens instead, check that the `code` command is available to Minecraft.
:::

## JavaScript without Node.js {#javascript}

Download `jsmacrosce-devkit-<release>.zip` from the
[GitHub release](https://github.com/JsMacrosCE/JsMacros/releases) matching
your mod. Extract it outside your scripts folder and open the numbered folder
for your **Minecraft version**. Use just that version's files.

1. Open your instance's `config/jsMacros/Macros/` **folder** in VS Code.
2. From the devkit's `typescript/` folder, copy `jsconfig.json` and the
   entire `headers/` folder into `Macros/`.
3. Open [hello.js](/guide/getting-started#your-first-script) and hover over
   `Chat.log`. You should see its parameters. Type `Chat.` to try completion.

```text
Macros/
  hello.js
  jsconfig.json
  headers/
    McIdsAndEnums.d.ts
    …other declarations
```

The configuration enables suggestions. Add `// @ts-check` to the first line
of a script to flag mistakes such as `Chat.lgo("hello")` as you type.

If you already have a `jsconfig.json` or `tsconfig.json`, add
`"headers/*.d.ts"` to its `include` list alongside your scripts. When
upgrading, replace the old headers as a set and regenerate any local IDs.

## Modpack and server IDs

To get suggestions for IDs from your modpack or server, open
[`GenerateTypeHints.js` on GitHub](https://github.com/JsMacrosCE/JsMacros/blob/v2.4.0/docs/typescript/GenerateTypeHints.js)
and choose **Download raw file**. Save it in `config/jsMacros/Macros/`.
If you already have the devkit, copy `typescript/GenerateTypeHints.js` from
your Minecraft version's folder instead.

If your project config is in `Macros/`, leave `outputDirectory` blank.
The generator writes `McIdsAndEnums.local.d.ts` beside the script. If it
finds the offline devkit's `headers/McIdsAndEnums.d.ts`, it writes into
`headers/` instead.

For a project elsewhere, set `outputDirectory` to the folder containing
`jsconfig.json` or `tsconfig.json`. If your config has an explicit `include`
list, make sure it covers the generated file.

Join the world or server and use **Run** in JsMacrosCE to run the generator
once. Open the resulting `McIdsAndEnums.local.d.ts` and look at the first few lines
to see what it collected or skipped. Items and blocks are available from
the client. Suggestions for recipes, advancements and enchantments depend
on the loaded world and what the client can see.

To check the result, put the cursor between the quotes and request completion
with <kbd>Ctrl</kbd> + <kbd>Space</kbd>.

```js
/** @type {ItemId} */
const item = "";
```

Run the generator again when the pack changes. Delete the local file to
return to vanilla suggestions. Custom IDs still work without an export.

::: details Keep different servers in one workspace
Install the types package once in `Macros/`. Give each server its own
subfolder with a copy of the [npm configuration](#npm). Each can select
a different Minecraft version supported by the installed package.

```text
Macros/
  package.json
  node_modules/
  GenerateTypeHints.js
  sky/
    jsconfig.json
    McIdsAndEnums.local.d.ts
    hello.js
  survival/
    jsconfig.json
    McIdsAndEnums.local.d.ts
    hello.js
```

Set `outputDirectory` to `"sky"` and run the generator on that server.
Repeat with `"survival"` on the other. Paths are relative to the generator,
and both folders must already exist. If you use an explicit `include` list,
include `McIdsAndEnums.local.d.ts` in each project.

The local file extends a global interface for the whole project. Importing
it from one script can't limit the suggestions to that script. Use `tsconfig.json` for TypeScript projects.
:::

## Python

[Install GraalPy](/guide/languages#python) to run Python in Minecraft.
For autocomplete with Pyright or VS Code's Pylance, copy the devkit's
`python/JsMacrosAC/` folder into `Macros/`. Open `Macros/` in the editor
and add a guarded import to your script.

```python
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from JsMacrosAC import Chat, Player

Chat.log("Hello from Python")
```

Hover over `Chat.log` to see its overloads. The editor reads the import
while GraalPy skips it, leaving the game's globals in place. You can use
`from JsMacrosAC import *` inside the guard for all globals.

## TypeScript projects

The [TypeScript template](https://github.com/JsMacrosCE/TypeScript-Template)
bundles each script separately. You can start with one script and share
helpers across several later.

Run `npm install` or `pnpm install` in the template folder. The template
includes the types package. [Check the versions](#npm) in `package.json`
and `tsconfig.json` against your game.

Use the `dev` script to rebuild on save or `build` for a one-time build.
Run the resulting `.js` files from `dist/` in JsMacrosCE.

::: details Bundle one macro without the template
[Install the types package](#npm) in your project folder. Create
`src/main.ts` and import your helpers from other files under `src/`.
For Minecraft 26.4, use this `tsconfig.json`.

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "lib": ["ES2022"],
    "module": "ESNext",
    "moduleResolution": "Bundler",
    "types": ["@jsmacrosce/types/26.4"],
    "skipLibCheck": true,
    "noEmit": true
  },
  "include": ["src/**/*.ts", "McIdsAndEnums.local.d.ts"]
}
```

With Node.js and npm installed, run these commands from the project folder.

```sh
npm install --save-dev typescript esbuild
npx tsc
npx esbuild src/main.ts --bundle --platform=neutral --format=iife --target=es2022 --outfile=build/main.js
```

`tsc` checks the project. esbuild combines your imports into one file.
Copy `build/main.js` into `Macros/` and run it. Rebuild after editing.
:::

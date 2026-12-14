# @jsmacrosce/types

Get autocomplete for JsMacrosCE globals such as `Chat`, `Player` and `World`
in JavaScript or TypeScript. Minecraft supplies these objects at runtime.
There is no JavaScript to import.

Install the version matching your **JsMacrosCE release**.

```sh
npm install --save-dev --save-exact @jsmacrosce/types@VERSION
```

Choose **one Minecraft version** in `jsconfig.json` or `tsconfig.json`.
For this release the available versions are TARGETS.

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "lib": ["ES2022"],
    "types": ["@jsmacrosce/types/MINECRAFT"],
    "skipLibCheck": true,
    "noEmit": true
  }
}
```

Keep any other global packages you need in `types`. Remove `typeRoots: []`
and old copies of the devkit headers. Open a script and type `Chat.` to see
suggestions. Keep any local registry declarations in your project.

See the [editor guide](https://jsmacrosce.com/guide/editor-setup) for setup
and the [API reference](https://jsmacrosce.com/api/) for method details.

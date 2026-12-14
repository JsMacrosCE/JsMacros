---
description: "Run JavaScript and Python macros, install a language or library extension, and check that GraalPy works."
---
# Languages and extensions

JavaScript comes with JsMacrosCE. You can run a `.js` file as soon as the mod
is installed. Extensions can add another script language, such as Python, or
provide a library that scripts can call.

## Install an extension

1. Download the extension JAR for your installed JsMacrosCE release.
2. Put it in `config/jsMacros/Extensions/` in your Minecraft instance. Keep the
   capital **E**. Only the main mod goes in `mods/`.
3. Restart Minecraft. Keep your scripts in `config/jsMacros/Macros/`.

## Python

Install `jsmacrosce-ext-graalpy-<release>.jar` from the matching
[JsMacrosCE release](https://github.com/JsMacrosCE/JsMacros/releases)
using the steps above. GraalPy runs Python inside Minecraft.

Save this as `hello.py` in `Macros/`.

```python
Chat.log("Hello from Python")
```

Join a world, press <kbd>K</kbd> and use **Run** to select `hello.py`.
You should see the greeting in your chat HUD. JsMacrosCE supplies `Chat`
when it runs the file. Running it with your computer's Python interpreter
won't provide that global.

If the script works but your editor underlines `Chat`, set up
[Python autocomplete](/guide/editor-setup#python).

## Create an extension

To add your own language or library, see
[Building extensions](/guide/advanced/extensions).

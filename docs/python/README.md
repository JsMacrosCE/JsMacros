# Python autocomplete

Copy the entire `JsMacrosAC` folder beside your scripts and open the parent
folder in your editor. Use the copy for your Minecraft version. With Pyright
or Pylance, add this to each script that uses JsMacrosCE globals.

```python
from typing import TYPE_CHECKING

if TYPE_CHECKING:
    from JsMacrosAC import Chat, Player

Chat.log("Hello from Python")
```

Hover over `Chat.log` to check that the editor shows its signatures. You can
also use `from JsMacrosAC import *` inside the guard. Keep the import guarded
so the editor sees the declarations and GraalPy uses the live game objects.
For a specific trigger, you can annotate `event` inside the same guard with
the corresponding event class.

To run the script, install the matching
[GraalPy extension](https://jsmacrosce.com/guide/languages#python).
The autocomplete package supplies no runtime.

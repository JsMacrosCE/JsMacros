---
description: "Install JsMacrosCE on Fabric or NeoForge and write a first JavaScript macro that reacts to a key press."
outline: deep
---
# Install and first script

## What you need

You need a Minecraft Java Edition installation with a supported **Fabric** or
**NeoForge** loader, and the matching JsMacrosCE build from
[Modrinth](https://modrinth.com/mod/jsmacrosce) or the
[GitHub releases](https://github.com/JsMacrosCE/JsMacros/releases). JavaScript is
built into the mod. For Python and other languages, see
[Install an extension](/guide/languages).

## Your first script

Start Minecraft and join a world. Press <kbd>K</kbd> (the default JsMacrosCE
menu key) to open the menu. You can rebind it in Minecraft's controls.

Create a file in `config/jsMacros/Macros/`, for example `hello.js`:

```js
Chat.log("Hello from JsMacrosCE");
```

`Chat.log` writes a local message to your chat HUD. It does not send anything to
the server. To send a message, use `Chat.say("...")`; that does reach the server.

Use **Run** in the menu to select `hello.js`. You should see the greeting in chat.

To run it again with a key, open **Keys**, press `+`, choose a key and select
`hello.js`. Enable the trigger, close the menu and press your chosen key.
You can switch sets of triggers using [profiles](/guide/concepts/profiles).

Want suggestions as you type `Chat.`? Follow [Editor setup](/guide/editor-setup).

## React to chat

A key trigger starts a fresh run each time you press the key. A listener lets
one run respond to many events. Save this as `chat.js` and use **Run** once.

```js
JsMacros.on("RecvMessage", JavaWrapper.methodToJava((event) => {
  if (event.getText() === null || event.getText().getString().startsWith('chat: ')) return;
  Chat.log(`chat: ${event.getText().getString()}`);
}));
```

`JsMacros.on` registers the listener for the lifetime of the script context.
`JavaWrapper.methodToJava` wraps the JavaScript function so the Java event system
can call it. The listener keeps the context alive after the script body finishes,
so the callback can still run when a message arrives later.

Open **Running** to stop the script. Running it again while the first copy
is active registers another listener, so you'd see each message twice.

## Where to go next

- [How a script runs](/guide/concepts/how-scripts-run)
- [Callbacks](/guide/concepts/callbacks)
- [Events](/guide/concepts/events)
- [Player and world](/guide/game/player-and-world)
- API reference: [`Chat`](/api/libraries/com/jsmacrosce/jsmacros/client/api/library/impl/FChat),
  [`JsMacros`](/api/libraries/com/jsmacrosce/jsmacros/core/library/impl/FJsMacros),
  [`JavaWrapper`](/api/libraries/com/jsmacrosce/jsmacros/graal/library/impl/FWrapper)

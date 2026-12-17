# Documentation generation

For package-independent runtime type checks and static class access, see
[Script type namespaces](SCRIPT_TYPES.md).

JsMacrosCE uses the JDK doclet API to read Java declarations and Javadoc. Markdown,
TypeScript declarations and Python stubs share a model; the legacy HTML renderer
remains supported. VitePress is the primary website. The guide lives under
`docs/vitepress/content/guide/`; guide links written as `/api/...` are
rewritten to the latest generated snapshot at build time.

The guide's changelog is generated from the same `docs/releases/<x.y.z>.md`
files that are embedded in GitHub and Modrinth release bodies. Do not add a
second hand-written changelog. `stageGuideChangelog` wraps each stable note with
frontmatter and a title, builds `/guide/changelog/` from the first Highlight of
each release, and writes the result under `build/docs/changelog-content/`.
`copyVitepressDoc` consumes that directory as a source, so a removed release
cannot leave a stale page. Release notes are fragments, so the wrapper supplies
the H1 and page description; edit the source note, not the generated page.

## Minecraft targets are separate snapshots

A Mojang patch line is one target. Year-based targets are named after the
compatibility line (`26.1`) and cover its patch releases; the exact Minecraft
artifact used to compile a target stays internal as `minecraft_version` in its
version properties. Legacy targets keep their exact names (`1.21.8`).

Every invocation of a doclet receives exactly one common project's generated
Stonecutter source view and its compile classpath and Java toolchain. Extension
sources and their external libraries are included, but extension dependencies on
the active common project's binary JAR are not. Documentation generation does not
switch `stonecutter.active` or rewrite the shared source state.

The VitePress site is keyed by Minecraft version, not release version:

```text
build/docs/targets/1.21.8/
  python/JsMacrosAC/
  typescript/headers/
  web/2.4.0/                 # legacy HTML keeps its release path
  vitepress/content/1.21.8/
  vitepress/markdown/1.21.8/

build/docs/targets/26.1/
  ...

build/docs/vitepress/content/
  1.21.8/
  26.1/
```

Legacy HTML and the packaged TypeScript/Python trees keep the release version
where their format expects it. The rendered site publishes one snapshot per
Minecraft target, so `/26.3/classes/Foo` survives a mod release. The nav title
and the overview show the mod version the site was generated from.

The combined site has a Minecraft version selector. It discovers only generated
targets, not an assumed list of pages. Outside an API reference, the selector
shows the latest generated Minecraft version. A snapshot overview states its
Minecraft target and the mod version it was generated from; every page of a
reference states its target in the selector.

One doclet run writes two trees from the same model. `vitepress/content` is the
VitePress source: frontmatter, linked signature tokens and HTML overload panels.
`vitepress/markdown` is the plain twin for agents and other machine readers: the
same pages and prose, with fenced signatures, Markdown links ending in `.md`, and
no HTML, frontmatter, pills or VitePress containers. Member headings keep their
`{#qualified_name}` anchors so prose links to a specific overload stay precise.
`copyVitepressDoc` publishes the plain tree from `content/public`, so the twin of
`/26.3/classes/Foo` is served at `/26.3/classes/Foo.md`. Reference pages
advertise it with
`rel="alternate" type="text/markdown"`; the guide has no generated twin yet and
must not advertise one. `srcExclude` keeps `public/**` from also becoming routed
pages under `/public/`.

The site root gets a different kind of file. `stageAgentEntry` renders
`docs/vitepress/agent-entry.md` into both `content/public/index.md` and
`content/public/llms.txt`, listing the selected Minecraft targets. This is an
agent entry point, not a twin of the home page: it is intentionally different
content, so the home page does not advertise it as an alternate.

Indexes and sidebars use short names and nest supporting types under their owners;
fully qualified Java names remain on individual pages. A nested type in a library
is not itself a global library: only the enclosing named `@Library` object gets a
global-access notice. Supporting types retain their own pages and constructors,
and existing URLs are preserved. An otherwise unclassified index has no extra
"Uncategorized" heading; mixed indexes use an "Other classes/libraries/events"
section instead.

Use slashes in `@DocletCategory` to create subcategories. For example,
`@DocletCategory("Entities/Animals")` puts a class under **Entities** → **Animals**
in the sidebar and both reference indexes. Entries can also sit directly under
**Entities**. Category paths do not change page URLs. Nested types inherit their
owner's category unless they declare their own. VitePress renders sidebar
levels 0 through 5. Count the group (level 0), each category, and each type
in the owner chain when adding deeper paths.

The API sidebar keeps the full tree for the selected snapshot. Only the group,
category and owner chain containing the current page is expanded; other groups
stay collapsed, so the group headers do not move when the reader changes pages.
The generated tree also has a **Type namespaces** group for the stable script
names such as `EntityHelpers.Horse`. The guide is version-independent; it has
its own static sidebar and is not part of a snapshot.

A search answers for the page's scope. On a snapshot page it keeps only results
from that snapshot; on a guide page it keeps only guide results; the home page
searches the guide and the latest reference. The index still holds every
snapshot, so results from other Minecraft versions are dropped.

The API sidebar is browser-only; the guide sidebar is static and server-rendered
with the normal theme. API prose, signatures, examples and index-page links are
still server-rendered; visitors without JavaScript and HTTP-only agents do not see
API sidebar links. The browser fetches one hashed JSON navigation asset for the
selected snapshot, indexes its routes, and reuses successful loads across page
changes and version switches. Loading reserves the normal sidebar column; a failed
request offers Retry and a link to the server-rendered API index. The default theme
still supplies the sidebar appearance and mobile controls.

Stonecutter decides which declarations exist and which names/signatures apply.
The doclet does not interpret Stonecutter comments a second time. A method that
exists as a compatibility stub is still documented on that target: generation
cannot infer useful behavior from method presence. Its Javadoc must explain
version-dependent behavior. A member that only makes sense on some of the
targets can instead be guarded out in the shared source, and is then documented
only on the targets that have it, so its Javadoc does not have to describe the
others. `@since` continues to mean the JsMacros version, not the Minecraft
version.

## Commands

Run from the repository root. The familiar root tasks select the distribution's
default Minecraft targets (latest locally, all supported targets in CI).
An explicit property overrides documentation selection, without changing mod
build targets:

```sh
# A single target, regardless of the active IDE version.
./gradlew -PdocsMinecraftVersion=26.1 generateVitepressDoc

# Assemble one site containing multiple accurate API snapshots.
./gradlew -PdocsMinecraftVersions=1.21.8,26.1 copyVitepressDoc

# All supported targets, all documentation formats and their support files.
./gradlew -PdocsMinecraftVersions=all copyVitepressDoc copyWebDoc copyTSDoc copyPyDoc

# Direct target-qualified generation is also available.
./gradlew :common:26.1:generateVitepressDoc
# Or a root alias/all-formats convenience task:
./gradlew generateVitepressDoc261 generateDocs1218
```

`generateDocsAll` generates all four formats for all supported Minecraft targets;
it does not assemble the combined site. Use `copyVitepressDoc` with the desired
selection to do that. The singular and plural properties are mutually exclusive;
unknown or empty targets fail rather than falling back to another version.

`./gradlew buildVitepressSite` installs the site dependencies and builds the
static site. To run the steps directly:

```sh
cd build/docs/vitepress
npm ci
npm test
npm run build
```

For a live preview while editing the site, regenerate and copy the content, then
start the dev server in the generated directory. Select at least one target so the
guide's `/api/...` links resolve:

```sh
./gradlew -PdocsMinecraftVersions=1.21.8,26.1 copyVitepressDoc
cd build/docs/vitepress
npm ci   # first time only
npm run dev
```

Re-run `copyVitepressDoc` after editing files under `docs/vitepress` or
`docs/releases`; the task
preserves `node_modules` and the VitePress cache.

The website build allows Node a 12 GiB heap, bounds VitePress build concurrency
to four pages instead of its default 64, and disables the Markdown render cache.
This is a heap ceiling, not a reservation; use a suitably sized machine when
building every target together. Minification and local search remain enabled.
Before the browser-only sidebar, a measured five-target build used about 10.8 GiB
peak resident memory and took about seven minutes; that is not a current
performance estimate. On smaller machines, generate and build a selected subset
of targets instead.

`copyVitepressDoc` synchronizes only the generated site directory; source files in
`docs/vitepress` are inputs and are never rewritten. Installed site dependencies
and VitePress caches are preserved. A doclet regeneration clears only its own
isolated generated destination so removed classes cannot survive as stale pages.
Do not edit generated files as a way to fix documentation.

The combined devkit consumes the matching `build/docs/targets/<Minecraft>` trees,
not one shared typing/HTML tree for every version. Legacy HTML can be served
independently from each target's `web` directory, with its existing mod-version
paths and assets.

### TypeScript completions

`copyTSDoc` packages the declarations and support headers together. For each
target, it fills in `McIdsAndEnums.d.ts` from Minecraft's registry report and
bundled data. That covers code-registered IDs such as items, blocks, entities,
and sound events, plus data such as recipes, advancements, biomes, and tags. The
build runs Minecraft's data exporter with the target's Java toolchain; it does
not start a client or load a world. A server's data packs and mods can supply
other IDs, so the generated aliases leave room for custom strings.

Key names such as `key.keyboard.w` and binding names such as `key.forward`
come from separate vanilla declarations. Language codes come from the vanilla
pack metadata. The build fetches the target's asset index and metadata file
without downloading the full asset pack, and refreshes the metadata after a day
because Mojang can update assets for an existing release. Mod-added names
still type-check.

Tag results contain the namespaced ID without `#`; use
`TagArgument<T>` for a parameter that also accepts `#` and an omitted
`minecraft:` namespace.

Add script-facing aliases to the fallback `docs/typescript/headers/McIdsAndEnums.d.ts`
and use them in the Java source's doclet metadata. To generate suggestions per
target, map the alias to its registry report key or bundled JSON directory in
`MinecraftTypeHints`. For a fixed set of script values such as piston behavior
names, declare the literals in the header using the spelling returned by the
scripting API.

The devkit's `GenerateTypeHints.js` exports modpack completions to a local
header, using the same alias names as the vanilla generator. It covers the
client-side registries and item and block tags in the main menu, and adds
server and data-pack registries such as enchantments, advancements, and recipes
while a world is loaded. Its `MinecraftRuntimeIds` interface adds suggestions
without rewriting the vanilla header or rejecting IDs outside either snapshot.
See the [devkit instructions](devkit/README.md#modpack-completions) for setup.

After `copyTSDoc`, run `python3 buildSrc/src/test/python/test_minecraft_type_hints.py`
with the Minecraft versions you copied to check the packaged headers.

### Test the npm package

The [editor guide](vitepress/content/guide/editor-setup.md#npm) shows how
script authors use `@jsmacrosce/types`. Each package version corresponds to a
mod release. Each Minecraft subdirectory loads just that target's declarations.

To test a local devkit without publishing it, run the following from the
repository root. The editor test also checks offline headers, server-specific
completions in two projects sharing one npm installation, and the Python
README example. Use a target that supports local ID exports.

```sh
./gradlew -PdocsMinecraftVersion=26.4 -PdistDirectory=build/types-check packageDevkit
python3 docs/npm/pack.py build/types-check/jsmacrosce-devkit-*.zip --out build/types-check
npm install --prefix build/types-tools --ignore-scripts typescript@5.9.3 pyright@1.1.407
PATH="$PWD/build/types-tools/node_modules/.bin:$PATH" node docs/npm/test-package.mjs build/types-check/*.tgz
NODE_PATH="$PWD/build/types-tools/node_modules" node buildSrc/src/test/javascript/editor-setup.cjs 26.4 build/types-check/*.tgz
```

[The npm workflow](../.github/workflows/npm.yml) packages the complete GitHub
release devkit after a successful release, beta or dev build on `main`. It
publishes the tested tarball via npm trusted publishing under `latest`, `beta`
or `dev`, respectively. A local single-target test archive is incomplete for
publication.

## Distribution packaging

`createDist` produces one mod JAR per Minecraft/loader pair, one shared GraalPython
JAR, and one `jsmacrosce-devkit-<release>.zip`. A seven-target release therefore
publishes 16 assets. GitHub receives explicit task outputs, not a glob of old and
new files in `dist`. Per-version build nodes delegate shared packaging to the
controller; they do not register another publisher or extension/devkit copies.

The devkit ZIP contains:

```text
README.md
serve-docs.py
1.21.5/{typescript,python,web}/
1.21.8/{typescript,python,web}/
...
vitepress/{index.html,assets,...}
```

The Minecraft folders contain independent API snapshots. The `vitepress/`
directory contains one **rendered**, multi-target website, not a Node project or
one copy per Minecraft version. After extraction, `python3 serve-docs.py` serves
it on <http://127.0.0.1:8000/> with clean-URL support and local search. Users do
not need to install Node or rebuild the site.
Sidebar JSON assets are included in `vitepress/assets/`; they are fetched from
this local server, so browser navigation works offline too. Opening the HTML
directly with `file://` is not supported.

`packageDevkit` builds only the devkit and its documentation dependencies; it
does not compile mod JARs or package Python. It follows the documentation target
selection above (latest locally, all in CI, or an explicit override). A complete
distribution must include documentation for every packaged mod target.
`verifyDistribution` checks the release asset count, required devkit snapshots,
rendered site and shared extension bytecode; publishing depends on these checks.

`createDistSite` also copies the rendered site to `dist/vitepress/`, and
`createDistDocs` copies the per-target trees to `dist/docs/<Minecraft>/` for CI
consumers. `buildVitepressSite` runs `npm ci` and `npm run build` in
`build/docs/vitepress`. All release workflows install Node for this reason.
Skipping `createDistSite` alone no longer skips the site build, because the
devkit itself includes the site. For a documentation-only local check, select
one target and run `packageDevkit`; the complete site can be large (see below).

Distribution tasks recreate their output directory. Use
`-PdistDirectory=build/packaging-check` to validate without replacing `dist/`.
Only `dist/` or a subdirectory of `build/` is accepted, to protect source trees
from the distribution cleanup.

The shared language adapters target Java 21 and compile against the 1.21.5 core,
independently of `stonecutter.active`. Graal infrastructure and JavaScript remain
embedded in every mod JAR. Optional Python is published once as
`jsmacrosce-ext-graalpy-<release>.jar`, installed in `config/jsMacros/Extensions/`
(capital `E`). There are no duplicate extension ZIPs. Future extensions that use
version-specific Minecraft or loader APIs need their own target builds; they
must not be added to the shared artifact list merely by renaming a JAR.

## Site size

Navigation is shared rather than repeated on every generated page:

- `metaChunk` writes the site data and the page hash map into one shared chunk.
  Inlined, they were repeated on every page and grew with the page count, which
  made a five-target site larger than any static host accepts.
- Global site data contains only a small snapshot manifest, not the expanded
  per-page sidebar table. This also avoids the default theme traversing every
  snapshot's navigation during each page's server render.
- Snapshot trees are separate static JSON assets loaded on demand in the browser.
  A member page constructs only its owner branch; overview and group pages show
  the full relevant trees. No sidebar links are duplicated in server HTML.

## Minecraft class links

Both website renderers use `ExternalTypeLinks`:

- Pre-26.1: `https://mappings.dev/<Minecraft>/<binary-class-path>.html`
- 26.1+: `https://mcsrc.dev/2/<Minecraft>/<binary-class-path>`

These are class-level links. No guessed member anchors or decompiler line numbers
are emitted. Nested Minecraft classes use `$`; external Javadoc uses its dotted
nested-class filenames. Configured external Javadoc takes precedence. Only
Minecraft's own `net.minecraft`, Blaze3D, RenderPearl, math and Realms packages get the game
fallback; Authlib, Brigadier and DataFixerUpper are separate libraries.
JDK Javadoc is selected using the target's Java toolchain version, and external
`element-list` module prefixes are preserved rather than using legacy framed URLs.

Web and VitePress generation read package indexes from `docs/external-javadoc/`
with `-linkoffline`. Links still point to the upstream sites. A missing or invalid
index fails generation. When updating a library or JDK, check the URLs and
index filenames in `DocumentationTasks.kt`, run `./gradlew refreshExternalJavadoc`
with network access, and review the snapshot changes before committing them.
The task validates all downloads before replacing the snapshots.

The provider rule currently accepts release versions. An unknown/snapshot version
does not acquire a guessed Minecraft URL. New supported targets should verify
their provider and class URLs before publication.

## Search and link metadata

Two outputs are HTML and both are read by crawlers and link-preview clients:

- The VitePress site owns the public addresses. `.vitepress/seo.ts` builds the
  canonical URL from the same rule VitePress uses for routes, so a canonical never
  disagrees with the sitemap. `transformHead` adds `og:url`, `og:title`,
  `og:description`, and `twitter:*`, marks snapshot pages as `og:type=article`,
  and marks the 404 page `noindex` instead of giving it a canonical. Site-wide tags
  (`og:site_name`, `twitter:card`) come from the `head` array in `config.mts`.
  VitePress generates `sitemap.xml`; the favicon, social card, and `robots.txt`
  are static files in the public directory.

  The favicon is a dedicated mark, not the wordmark: at 16px the wordmark's three
  colors and five letters collapse into a smudge. It is the green `CE` from the
  wordmark on the same dark tile as the social card, and the same geometry is
  rasterised into `favicon.ico`, `apple-touch-icon.png`, and the legacy devkit's
  `android-chrome-*` icons and manifest. The wide wordmark stays on the card.

  A page can set `ogTitle` frontmatter to phrase its link title differently from its
  `<title>`; the home page uses it so the preview does not say "JsMacrosCE" twice,
  once as the site name and once as the title.

  The card is **square** (630×630, `summary`, not `summary_large_image`). Discord
  and Slack choose between a full-width image and a small thumbnail from the
  aspect ratio, not from a tag, so a square card keeps a pasted link to one short
  block. `seo.test.ts` reads the PNG header and fails if the declared
  `og:image:width`/`height` drift from the shipped file.
- Generated markdown takes its `description` from the Javadoc's first sentence, so
  `MarkdownWriter` writes one for every class, group index, type index, and
  namespace page, and the guide pages carry their own. A page with no description
  falls back to the site description, which reads the same on every page and makes
  a poor snippet.

Snapshot pages (`/<minecraft>/…`) carry no `og:image` at all. The same
logo on thousands of near-identical links only makes each embed taller, while the
title and description already say which type the link opens; home and guide pages
keep the card. `showsSocialCard` holds that rule.

The legacy HTML pages are generated per Minecraft target, so they are API pages by
the same rule: title, description, `og:title`, and `og:description`, but no
`og:image`, no `og:url`, and no `<link rel="canonical">`. Pointing a canonical at a
page that may not exist is worse than none.

Public files live in `docs/vitepress/content/public/` because VitePress resolves
its public directory relative to `srcDir`. `seo.test.ts` covers the route and
canonical rule; regenerate the site rather than assuming a tag is emitted.

## Regression checks

`./gradlew -p buildSrc testDistribution` packages offline seven-target fixtures
for release, beta and dev names, verifies the 16 explicit assets and rejects
incomplete devkits and Java-25-only shared extensions. Run
`python3 buildSrc/src/test/python/test_devkit_server.py` for the bundled preview
server's clean-URL and path-isolation checks. CI also builds a real two-target
devkit ZIP, including all four generated formats and the rendered site.

Reference prose and field contracts follow [the documentation style guide](STYLE.md).
Use `@DocletReadOnly` for fields maintained by Java that scripts should not assign;
Java `final` fields are recognized automatically. This generates TypeScript
`readonly` class/interface members, Python `Final[T]` hints, and read-only website
badges. These are static typing/documentation constraints, not runtime access
control or deep immutability. Values may still change when Java updates them.
Static library fields remain on the Java class declaration; the global library
namespace exposes instance methods, so use its getters (e.g. `World.getServer15MAverageTPS()`).

```sh
./gradlew :buildSrc:testExternalTypeLinks :buildSrc:testDocletLinks \
  :buildSrc:testDocBodyRenderer :buildSrc:testTsRenderer :buildSrc:testMarkdownWriter \
  :buildSrc:testExternalJavadocIndexes
npm --prefix docs/vitepress test
```

Browser regressions require a built site with at least two snapshots. Playwright
Core is a test-only dependency; install its browser explicitly:

```sh
./gradlew :buildVitepressSite -PdocsMinecraftVersions=1.21.5,26.3
cd build/docs/vitepress
npx playwright-core install chromium
npm run test:browser
```

The suite checks no-JS content, delayed loading/layout stability, direct and SPA
navigation, history, target switching, root agent entry files, caching, failed/malformed requests, retry,
stale responses and mobile controls, including hydration/console errors. Optional
environment variables: `PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH` selects an existing
Chromium executable; `DOCS_SCREENSHOT_DIR` saves desktop/mobile screenshots;
`DOCS_SITE_DIR` selects another rendered site; `DOCS_TEST_URL` tests an existing
server (for example the extracted devkit); `DOCS_BASE_PATH` matches a site built
for a subdirectory deployment (including leading/trailing slashes).

The offline doclet fixture compiles synthetic external types and actually runs
all four doclets for an older and an unobfuscated target. It verifies constructor
links, nested class names, external-library exclusions, and literal prose/example
preservation in the generated `.d.ts` and `.py`, not just whether those files parse.

For real-source validation, generate both sides of a relevant version boundary,
inspect the generated Javadoc options for source/classpath isolation, and compare
the actual output to the target's generated source. A green build alone does not
prove that examples, comments or Python docstrings survived correctly.

Future cross-target availability badges should be derived from these independent
snapshots. Do not union their Java sources/classpaths or assign Minecraft meaning
to JsMacros `@since` tags.

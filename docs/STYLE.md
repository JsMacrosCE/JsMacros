# API documentation style

This guide is for Javadocs that describe JsMacrosCE's script-facing API. Those
comments are source material for four generated references: TypeScript
declarations, Python stubs, legacy HTML, and the VitePress site. Write one
accurate contract that survives all four; do not write four renderer-specific
versions in the comment.

## 1. Write for the caller

API documentation should be easy to scan and understandable without reading
the implementation. Write for a script developer who knows programming and
Minecraft gameplay, but may not know Minecraft internals or this part of
JsMacrosCE.

Describe the action or value in plain language. Use familiar gameplay
terminology to establish context when the API's terminology alone is ambiguous.
Prefer a few contextual words within the description over a separate explanation.

For example:

- Too vague: "Gets the total boost duration in ticks."
- Preferred: "Gets the total duration of the pig's carrot-on-a-stick boost in ticks, not the remaining time."
- Too detailed: "Returns the synchronized boost-time total associated with the underlying pig entity's boost state."

Introduce concepts before describing their technical representation or
consequences. When a limitation or behavior follows from a Minecraft mechanic,
explain the mechanic briefly where it helps the reader understand the API.

Prefer familiar, concrete terminology over unnecessary abstractions.
Use technical terms where they convey precision, not where they merely
make a simple concept sound more technical.

For example, prefer:

> Since Minecraft 26.4, sound variants can leave individual sounds
> unspecified. Their keys are omitted from the returned map.

over:

> From 26.4, roles the variant leaves empty are omitted.

### Choose what to document

Document information that helps the caller understand or correctly use the API.
Relevant details may include:

- Units, coordinate systems, value meanings, and accepted inputs.
- Null, sentinel, empty-result, and failure behavior.
- Non-obvious side effects, restrictions, and lifecycle behavior.
- Meaningful differences between overloads or Minecraft versions.
- Relationships to other APIs or familiar Minecraft mechanics.

These are considerations, not a checklist of information every member must document.

Do not explain obvious behavior, enumerate absent side effects, anticipate every
hypothetical misunderstanding, or expose implementation details that do not
affect scripting. Ordinary getters do not need assurances that they leave state
unchanged.

### Use the surrounding context

Write descriptions in the context of their owning class, member name, signature,
and rendered documentation. Assume the reader knows which object they are
working with.

Do not routinely repeat the owning entity, object, or instance using phrases
such as "the wolf", "this wolf", "this entity", or "the underlying object".
Include the subject when necessary for natural wording, clarity, or
distinguishing between multiple objects.

Distinguish useful context from redundant context. Gameplay terminology that
explains what a value represents is useful; restating the type of object that
owns the value generally is not.

For example:

- In `WolfEntityHelper.getCollarColor()`, prefer "Gets the collar color." over "Returns the color of this wolf's collar."
- In `WolfEntityHelper.getVariant()`, prefer "Gets the coat variant ID." over "Gets the variant ID." The word "coat" identifies what varies.
- In `PigEntityHelper.getBoostDuration()`, retain "carrot-on-a-stick boost" because it identifies the gameplay mechanic, not because the owning entity needs to be restated.

Do not sacrifice natural language to eliminate every redundant word. The goal
is readable, information-dense documentation, not the fewest possible words.

Treat the description, signature, and Javadoc tags as one documentation unit.
Keep required tags concise rather than repeating the entire description or its
caveats.

### Keep descriptions proportionate

A straightforward member usually needs one sentence and its applicable Javadoc
tags. Add another sentence or paragraph only when it contributes information a
caller would reasonably need.

Prefer concise context over extended explanation. Remove redundant wording
before removing useful information. Do not omit gameplay context, meaningful
distinctions, or important caveats merely to shorten a comment.

Every additional detail must earn its place by improving the caller's
understanding, not merely by being technically correct.

Describe the underlying behavior, rule, or condition rather than enumerating
its consequences. Prefer a single precise statement that conveys the relevant
facts naturally. Trust the reader to draw straightforward conclusions, but
retain consequences that are important, easily missed, or not apparent from
the description.

State a shared encoding, coordinate space, or unit once in the class
documentation, then let member tags stay short.

Treat the description and block tags as a single documentation unit.
Place parameter-specific details in @param and return-specific details
in @return. Do not repeat caveats across the description and tags unless
they are important to understanding the method's purpose.

Use consistent terminology and sentence structure for closely related
members. Describe equivalent behavior equivalently, and make meaningful
differences apparent without inventing stylistic variation.

For example, the following pairs should naturally have similar documentation:
- isUnderwaterConverting() and isFreezingConverting()
- getDrowningConversionTargetId() and getFreezingConversionTargetId()

Verify behavioral claims against the implementation and, for Minecraft-facing
behavior, the matching target's source snapshot. Verification establishes
whether a claim is accurate, not whether it needs to be documented. If
behavior cannot be established, narrow the claim or flag it for investigation.

### Class documentation

Describe the class's role and, when relevant, how scripts obtain or use it.
`@Library("World")` and `@Event("Tick")` declare script-facing aliases; state
the global name when it helps orient the reader. Explain only class-wide facts
that members cannot explain clearly on their own. A nested/supporting type is
not automatically a separate global library.

Keep a compact class-level example for script-facing API classes. Show a common
task that demonstrates the API's shape, including necessary guards or callback
wrapping. Avoid turning the class overview into an index of every method or a
long catalogue of examples.

### Members and overloads

- Use a short operation description followed by structured parameter and return
  tags. A little repetition is acceptable for consistency; do not remove tags
  merely because the description mentions their meaning. An inherited contract
  may be left inherited rather than mechanically duplicated.
- Methods: describe the action or returned value, then state non-obvious
  conditions and effects. A method name and rendered signature already convey
  many basics; don't repeat them in a paragraph.
- Parameters: keep and fill `@param` tags for parameters of documented API
  methods. Describe meaning, accepted form, units, coordinate space, or special
  cases. Keep each description about that parameter.
- Returns: use `@return` for the result's meaning and important states; don't
  restate its Java type. State null/sentinel behavior explicitly when it is not
  obvious. Keep prose consistent with `@Nullable` and any doclet type override.
  Keep and fill the tag for a non-void result, rather than replacing a blank tag
  with description-only prose. For fluent methods returning the same instance,
  use the established wording `self for chaining`.
- Fields: describe what the value represents and units/state if relevant. Mark
  script read-only fields with `@DocletReadOnly`; Java `final` fields are
  recognized automatically. Do not mistake read-only for constant, frozen, or
  deeply immutable.
- Constructors: explain required setup or lifecycle effects, not that the
  constructor “creates an instance.” Document parameters as usual.
- Overloads: explain the meaningful difference once where possible, but make
  each overload's own contract understandable. Do not copy the same long
  caveat/example into every overload.
- Aliases: prefer `Alias for {@link #method()}.` for alternative names
  with equivalent behavior. Keep the applicable parameter and return
  tags without duplicating the linked member's description. Add
  clarification where the alias's name may be misleading or the
  relationship alone is insufficient. Do not treat delegation alone
  as evidence that a member is an alias.

Preserve useful lifecycle consequences, intended-use restrictions, extension
guidance, and API relationships. These supplement the factual description;
they are not filler simply because they describe how to use the API. Prefer
caller vocabulary over descriptions that merely restate an implementation flag,
but do not turn a flag into a guarantee about a future outcome. A small inline
value example such as `{@code "sodium"}` is useful when it explains a value's
shape; it does not need a separate executable example.

### Audience and exclusions

Source Javadoc may serve mod developers, but generated references and typings
serve script developers. Use `@DocletIgnore` for public implementation hooks that
are not intended as scripting APIs. Non-public members are already excluded by
the shared doclet model. Retain useful source documentation even when excluded.

Deprecated members are excluded from the current script reference and typings
under the agreed project policy; apply `@DocletIgnore` consistently when making
an approved exclusion change. Retain source deprecation explanations and provide
migration guidance where appropriate. Exclusion does not change runtime access,
but it does remove generated signatures and autocomplete support. Do not use
exclusion to conceal an uncertain contract or a renderer defect. Audience and
annotation changes are separate from comment-only editing assignments.

Event documentation should identify when the event fires, what its payload
means, and any important cancellation or thread behavior. Verify these against
the event dispatch/injection path. For cancellable events, distinguish
cancelling the event from changing an underlying action; do not claim
cancellability merely because the event name suggests it.

Whether an event can be cancelled is metadata from `@Event(cancellable = ...)`;
the website reference renders it as a pill next to the class name, so do not
restate “this event is (not) cancellable” in the prose. Explain what cancelling
prevents or changes only when that effect is not obvious. The website reference
also renders `@since` as a metadata pill; text after the version is shown as a
history note, so keep the release number first and put any migration detail
after it.

## 2. Javadoc structure and supported tags

Use a normal Javadoc body followed by block tags. Keep examples and all
description paragraphs **before the first block tag**: text after `@param`,
`@return`, or another block tag belongs to that tag, not to the main
description. This is especially important for examples; otherwise a renderer
may place them in a parameter/return description or omit them.

Put the Javadoc before the declaration's annotations and modifiers. A comment
inserted between an annotation and its declaration can be ignored by javac and
disappear from every generated format.

Supported/appropriate tags:

- `@param name ...`: one non-empty tag for each meaningful parameter. For a
  type parameter, use standard `@param <T> ...` syntax.
- `@return ...`: one tag for a meaningful non-void result. Explain semantics,
  not the return type repeated in words.
- `@since x.y.z`: the **JsMacrosCE release** that introduced this API, not the
  Minecraft version. Leave existing tags and values unchanged during prose
  repair. Preserve known historical values; do not guess or leave
  `[citation needed]` in polished user-facing docs. Investigate uncertain
  history separately.
- `@deprecated explanation`: say why it is deprecated and what to use instead
  when known. Keep this consistent with Java's `@Deprecated` annotation.

Leave existing `@author` tags unchanged during prose repair. Authorship cleanup
and uncertain release history are separate work, not incidental pruning.

`@see` is a standard, non-deprecated tag, but its output is inconsistent
(`webdoclet` ignores it and it can leak raw into TypeScript). Do not add it;
when converting an existing tag, preserve the useful relationship with an inline
`{@link ...}` in the relevant sentence. Do not simply delete the information.
Do not assume standard tags such as `@throws`, `@author`, or arbitrary
custom tags are faithfully represented in all outputs. Before introducing one,
prove its behavior across the actual generated artifacts; otherwise put a
verified exception/failure contract in the description or `@return`.

Avoid duplicate block tags. The Python renderer keeps the last duplicate
`@param` and the first `@return`; other formats can behave differently. Duplicate
tags can silently discard prose or an example. Check parameter names against the
Java declaration and ensure all tags precede no further body text.

## 3. Examples

Write examples as `<pre>` blocks in the main description, without an `example:`
label:

```java
/** Returns whether a world is loaded.
 * <pre>
 * if (World.isWorldLoaded()) {
 *   Chat.log(`in ${World.getDimension()}`);
 * }
 * </pre>
 * @return {@code true} when a world is loaded; {@code false} otherwise
 */
```

Place the example in the main description, before all block tags. Keep examples
short, executable in the documented script context, and useful enough to teach
something beyond the obvious call. Include required null/world checks,
`JavaWrapper.methodToJava` callback conversion, and event filterers when those
are part of the real usage contract. Do not invent helper names or signatures.
The class example is the default example users copy; member examples are
optional for trivial getters and setters.

`example:` is not a Javadoc tag or doclet marker; it is emitted as ordinary
prose (notably in Python docstrings). Omit it in new or revised comments. Remove
it when editing nearby examples, but do not make a broad comment-only migration
solely to delete the label without reviewing the example itself.

Examples are documentation too: verify every JsMacros symbol and overload
against source. Use the script's actual JavaScript syntax; do not put Java
declarations or TypeScript-only syntax in a JavaScript example. A
`<pre class="language-typescript">` block is available when the example truly
requires TypeScript. Check that the rendered example appears in all four
outputs, and type-check examples where the harness supports them.

## 4. Inline markup, code, and links

- Use `{@code ...}` for identifiers, signatures, literal values, syntax, and
  text that must remain literal—especially `<`, `>`, or `&`. It is the safest
  inline form across the doclets (Python renders it quoted). Avoid bare HTML
  entities or raw angle brackets for code.
- Use `{@link Type}` or `{@link #method(...)}` for a useful source link. Use
  `{@code memberName}` instead for primitive-typed fields; the legacy HTML
  renderer cannot resolve those links reliably.
- For overloaded methods, supply a resolvable parameter signature. Fully
  qualify or import parameter types where needed; a short unqualified type can
  resolve to the wrong overload. Verify the generated target/anchor.
- Link labels are not uniform across formats: the legacy web renderer drops
  labels. Do not depend on a label to preserve essential meaning.
- Use restrained standard markup for paragraphs and lists. Avoid raw HTML as a
  formatting workaround; renderers handle HTML differently. In particular,
  Python may drop entities and some HTML nodes. If exact output matters, inspect
  generated artifacts rather than reasoning from markup.

## 5. Script-facing typing and doclet annotations

Java declarations remain the baseline, but script APIs sometimes need explicit
presentation metadata. These annotations change documentation/types, not
runtime behavior; do not use them to conceal an implementation mismatch.

- `@DocletReplaceParams("...")`: replace the generated script parameter list
  when Java types do not express the supported script-facing signature. Keep
  names, optionality, nullability, overloads, and declarations accurate. Some
  overrides contain complete TypeScript overload declarations; review their
  output rather than assuming they are simple type names. Omit overrides that
  just repeat the generated signature, such as `tag: string` for a Java `String`.
  Use the corresponding ID or tag alias when one describes the argument.
- `@DocletReplaceReturn("...")`: replace the generated script return type.
  Preserve the actual value shape and nullable behavior.
- `@DocletReplaceTypeParams("...")`: override generated generic constraints
  when required by the scripting API.
- `@DocletReadOnly`: mark a field scripts may read but should not reassign.
  This yields TypeScript `readonly`, Python `Final[T]`, and website read-only
  indicators; it is not runtime enforcement or object immutability. Check
  whether scripts are intended to assign the field before annotating it.
- `@DocletDeclareType(name = ..., type = ...)`: declare a script typing alias
  where required. Confirm the generated declaration and its use sites.
- `@DocletCategory("...")`: organize reference indexes and sidebar dropdowns.
  Use a slash for each level, as in `@DocletCategory("Entities/Animals")`.
- `@Library` and `@Event`: define script API grouping/aliases. Do not change
  them as a prose edit.

Keep duplicate annotation declarations under `common` and `buildSrc` identical
where the project mirrors an annotation for source compilation/doclet use.
Static fields on a Java library class are not necessarily properties of the
global library namespace; check the generated declaration and direct users to
the script-facing getter when that is the exposed API.

## 6. Cross-format constraints

All formats consume the same Javadoc, but not all markup/tags render the same
way. Treat the current implementation and generated artifacts as the authority;
this summary is a set of authoring guardrails, not a promise that arbitrary
Javadoc syntax is portable.

| Source construct | Guidance |
| --- | --- |
| Plain prose | Keep it format-neutral and concise. |
| `{@code ...}` | Preferred literal/code form; inspect Python's quoted rendering when exact appearance matters. |
| `{@link ...}` | Resolve/label behavior differs. Verify links and overload anchors in generated HTML/Markdown and typings. |
| `<pre>` example | Keep before block tags; inspect the actual `.py` docstring and each output in which the example is intended to appear. |
| `@param`, `@return`, `@since`, `@deprecated` | Supported contract tags; use once and in the correct place. |
| `@see`, arbitrary HTML/entities/custom tags | Avoid unless a fixture proves correct behavior in all affected formats. |

The Python stub can lose content while still parsing: damaged text lives in
docstrings. A successful build, `ast.parse`, or TypeScript check does not prove
the rendered documentation is correct. For any Javadoc edit, compare the
generated Python docstring/output against the source. Check the other formats
where the changed content is expected to appear. Inspect all four when adding
markup/tags, changing doclet metadata, or claiming the construct works across
all formats; inspect fields as well as method docstrings.

## 7. Editing and review checklist

Before editing, read neighboring overloads and trace every behavior claim to the
implementation. For Minecraft behavior, inspect the exact target-matching
snapshot before using that API as evidence. Edit shared source, not generated
Stonecutter views or `build/docs` output. Preserve unrelated user edits and
public names/signatures/annotations.

For a campaign, use `/docs-prune` and the [persistent queue](PRUNING.md).
Workers assigned a bounded task must not invoke the command recursively. Keep
batches coherent and bounded by comment volume and complexity, not just file
count; assign parallel editors disjoint files. A separate reviewer should look
for both lost contracts and unsupported claims. Generate the affected documentation
target(s), compare Python output with the edited source, and inspect each
affected format. For new markup/tags, script typings, or custom doclet
annotations, inspect all four formats and run focused fixtures/checks for
positive and negative cases.

Record a completed concision pass, an independent changed-contract review,
unresolved behavior claims, and artifact coverage separately. An unresolved
claim does not erase completed work on other members, but it must not be
reported as verified. Preserve audited historical tags; prose pruning is not
a new `@since` audit.

Before accepting a change, ask:

1. Is each sentence useful, accurate, and supported by source?
2. Can a caller determine arguments, result/null behavior, side effects, and
   important restrictions without relying on an unsupported inference?
3. Are overloads distinct without repeating the same tutorial?
4. Are every link, example, tag, and annotation intentional and correctly placed?
5. Does generated Python preserve the prose, and does each affected format
   express the intended API contract? If the change is intended to work across
   the pipeline, have all four formats been checked?

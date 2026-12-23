# Anathema (Exalted 2.5 character generator) — Java 21 port of v5.1.3

Port of upstream tag `v5.1.3` (the last full release: all Exalt types + book add-ons) to modern Java.
Branch `java21-port-5.1.3` is the working branch. (`java21-port` is an older attempt on the unfinished 6.x `master`, which only has Mortal/Solar — do not use.)

## Build & run
- Needs JDK 17+ (tested on 21) and Gradle 8.x (the `gradlew` wrapper is still the old 2.2.1 — don't use it; use system Gradle or `gradle wrapper`).
- Compile: `gradle classes` — Jars: `gradle jar` — Runnable folder: `gradle :Anathema:dist` (output in `dist/lib`, run from `dist/`).
- Run: `cd dist && java -cp "lib/*" net.sf.anathema.AnathemaBootLoader`
- Data (`repository/`, `runtime.log`, preferences) is created in the current working directory.
- No test run has been verified; test dependencies are declared but tests are not part of CI.

## Layout
- 80 Gradle modules, one folder each, with `src/`, `test/`, `resources/` at module level (set in the root build). Data-only modules (`Book_*`, `Blog_*`, `Box_*`) have no build.gradle and are listed explicitly in `settings.gradle`.
- Entry point: `Anathema/` -> `net.sf.anathema.AnathemaBootLoader` -> `net.sf.anathema.Anathema` (Swing main frame with embedded JavaFX).
- PDF sheets use iText 5.3.2 (do not upgrade: later versions drop `MultiColumnText`).

## Port notes (what differs from upstream v5.1.3)
- Root `build.gradle` rewritten: `java-library`, Java 17 target, OpenJFX 17 (`org.openjfx:*:17.0.13:linux` — change the classifier for Windows/macOS), duplicate-resource handling, `-PdistDir` for the `Anathema:dist` task. Old release/packaging scripts are no longer used.
- `Anathema.startApplication` starts the JavaFX toolkit first (old JavaFX did it implicitly).
- jfxtras-labs 2.2 replaced by jfxtras-controls 17 (`jfxtras.scene.control.ListSpinner`); `DotSelectionSpinnerSkin` ported to the public `SkinBase` API; `MiniIconButton` re-implemented in `Platform_FX/src/jfxtras/labs/scene/control/`.
- `FxAcceleratorMap` uses `new KeyCodeCombination(...)`.
- Windows-only combo box UI (`ColoredWindowsComboBoxUI`, `sun.swing.DefaultLookup`) removed.

## Conventions
- Files use LF line endings (`core.autocrlf=input`); upstream history had CRLF in some working trees.
- Keep changes small and compile with `gradle classes` before committing; launch the app manually for UI changes (no automated UI tests).
- User data lives outside the repo (runnable folder `../anathema 5.2.0-java21/`).
- Do not commit books, PDFs or generated `repository/` data from personal Exalted folders.

## Essence pools on the sheet
- Simple sheet shows `current (E:x / O:y)` per pool line: `E` = extension pools (additional pools that don't modify the base) plus named "otherPool"s, `O` = overdrive.
- Named pools (`<otherPool id=... />` in `*AdditionalRules*.template`) count as peripheral by default; add `target="personal"` to route one to the personal line.
- Charm attributes `Overdrive` (peripheral) and `OverdrivePersonal` (personal) set overdrive motes (default 10, max 25).

## Workflow: one session, one feature
- The unit is the session, not the branch: one Claude session per feature or fix. The session's work goes on a `feature/<name>` branch from `java21-port-5.1.3`, committed locally (a session may use or continue an existing branch if that fits); push and merge only when the user asks.
- Start each session from this file; keep the brief to: goal, files/area, what "done" looks like. Don't carry earlier features' history.
- Build/test loop: `gradle :Anathema:dist -PdistDir="../anathema 5.2.0-java21"`, then launch `../anathema 5.2.0-java21/run.sh` (user data lives there, never in the repo).
- Pool/sheet code: see "Essence pools on the sheet". Per-character options (`Character_Options`): `ICharacterOptions`/`CharacterOptions` in `Character_Generic_Framework` give read access; add new options to `OptionsModel`, the persister and `OptionsViewFactory` (left column first, right column is free).

## Charm repurchases
- `<repurchases limitingTrait="X"/>` or `limit="n"` makes a charm multi-purchasable; add `extraXp="n"` for a flat experience cost per purchase after the first (default: full charm cost each time).

## Charm options that raise Attributes
- `<options limitingTrait="Sword"><option name="X"/>...</options>` is a multi-purchase charm: each option once, full cost each, at most as many as the trait's rating (names: `<charmId>.Subeffects.X`).
- With `<charmAttribute attribute="TraitBonus"/>`, an option named after an Attribute (or `AAndB`) gives a free dot that also raises its maximum (Glorious Hero Form).
- With `<charmAttribute attribute="SpecialtyBonus" value="n"/>`, an option named after an Ability (`AbilityType`) gives it `n` free specialty dots beyond the usual three (Surpassing Excellence). All Crafts share one bonus.

## Attribute specialties
- `<charmAttribute attribute="AttributeSpecialties"/>` on a charm opens the specialties of the Attribute it is based on (its first prerequisite), with one free dot that counts towards the usual three (Lunar Flawless (Attribute) Focus). Without such a charm Attributes have none.
- The free creation specialties only pay for Abilities; Attribute ones cost bonus points as Ability ones, rounded on their own.

## Cross-type charm access
- `<charmAttribute attribute="GrantsAccess" value="<CharacterTypeId>"/>` on a charm opens that type's charms to a character who knows it (like the Eclipse caste). If the charm is a `<subeffects>` charm, only charms whose prerequisites include a trait named like a learned sub-effect (e.g. a Yozi) open.
- Options for non-raksha, without effect while Graces are off: "Allowed to learn Fair Folk Charms" opens those charms whatever the caste (`CharacterOptions.fairFolkCharmsAllowed`; `Native` ones stay closed), "Use Fair Folk lower Charm costs" uses the raksha XP cost instead of the doubled one (`CharmExperienceModel`).
- Charms of another type cost double the type's *Favored* price, whatever their trait (core p. 100/273: Solar 16; Lunar and Dragon-Blooded 20, Sidereal 18): `IPointCostCalculator.getForeignCharmCosts`.
- Fair Folk Charms with the `Assumption` or `Unshaped-Only` keyword are for raksha only, Fae-Blooded excluded (GWM p. 92). The Assumptions tab and sheet page show only once such an Assumption Charm is known.

## Permanent Parry bonus
- `<charmAttribute attribute="ParryBonus" value="n"/>` adds `n` to the final Parry DV of Melee and Martial Arts weapons on the sheet (learned charms are summed).

## Game rules (source books)
- All Exalted rulebooks (PDFs) are in `/mnt/data1/JDR/Exalted` (e.g. `1 - Core/Scroll of Errata 2.5.pdf`, `3 - Manuals of Exalted Power/[ww80003] Graceful Wicked Masques - The Fair Folk.pdf`). Extract text with `pdftotext -layout`; check the book/errata before guessing a rule or prerequisite.
- Fair Folk charms are based on Graces (Heart, Cup, Ring, Staff, Sword), not Attributes/Abilities.

## Working with the user
- If in any doubt, ask before proceeding (rules, layout, scope).
- Show visual changes (PDF pages, UI) as pictures: render, then send the image to the user.

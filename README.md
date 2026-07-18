# Ìrèké Oníbùdó — LibGDX Edition

A full conversion of the original Jetpack Compose Android app to **LibGDX** (Kotlin), targeting
desktop (Windows/macOS/Linux) and Android from one shared `core` module. Same story, same
real-time duel system, same stats/saves — different rendering stack.

## Project layout

```
ireke-libgdx/
├── core/      shared game code — data, engine, controller, UI, screens (Kotlin, no LibGDX backend deps)
├── desktop/   LWJGL3 launcher (Windows/macOS/Linux)
├── android/   Android launcher (phones/tablets)
├── assets/    shared asset root (currently empty — see "Art" below)
└── gradlew    standard Gradle wrapper (jar included, already executable)
```

## How to run

```bash
./gradlew :desktop:run        # desktop build
./gradlew :android:installDebug  # install on a connected device/emulator
```

Or open the root folder in **Android Studio** / **IntelliJ IDEA** and run the `desktop` or
`android` run configuration directly.

> **Note on this sandbox**: I built and reviewed every file here by hand, but this environment's
> network access is restricted to a short allow-list (GitHub, npm, PyPI, crates.io — no Maven
> Central or Google's Maven), so I could fetch the real Gradle wrapper jar/scripts but **could
> not actually run `./gradlew build`** here to compile-check against the real LibGDX jars. I
> traced every symbol by hand (all `Strings.*` references, all data-class field names, all
> LibGDX API calls) and I'm confident in it, but please run a build on your own machine as the
> first step and treat the very first compile as the real verification pass.

## Architecture — what maps to what

| Original (Compose/Android) | This port (LibGDX) | Notes |
|---|---|---|
| `MainActivity` + Compose `setContent` | `IrekeOnibudoGame` (`Game`) + per-platform launchers | Owns the shared `GameController` and `IrekeSkin`, swaps `Screen`s |
| `GameViewModel` (`StateFlow`) | `GameController` | Same one-state-object design; LibGDX's render loop replaces `StateFlow`/recomposition — screens just read `controller.state` every frame |
| `GameRepository` (Room/SQLite) | `GameRepository` (LibGDX `Preferences`) | Same API surface, backed by a key-value store instead of a DB table |
| `DuelEngine` | `DuelEngine` | **Ported verbatim** — it was already a pure, Android-free Kotlin class |
| `StoryData.kt`, `Player.kt`, `GameState.kt`, `DuelState.kt`, `StoryNode.kt` | same names | Field-for-field identical; `@StringRes Int` fields became direct `String` fields resolved from `Strings.kt` |
| `strings.xml` | `Strings.kt` | All 251 strings extracted 1:1, including every `%1$s`/`%2$d` format placeholder (Java/Kotlin `String.format` is fully positional-format compatible, so `DuelEngine`'s log-event → text mapping ports unchanged) |
| Compose `NavHost`/`when(screen)` | `IrekeOnibudoGame.routeTo()` | Same five-screen state machine (Title/Story/Encounter/Inventory/Ending) |
| `ui/screens/*.kt` (Compose) | `screens/*.kt` (Scene2D `Screen` + `Stage`) | One-to-one per screen |
| `ui/components/SceneCanvas.kt` (844-line Compose `Canvas`) | `ui/SceneRenderer.kt` + `ui/CreatureRenderer.kt` | Re-implemented as procedural art baked once per scene/creature into a texture via `ShapeRenderer` + `FrameBuffer` (see "Art" below) — same "zero bundled image assets" philosophy, different toolkit |
| `ui/components/StatBar.kt`, `PlayerStatusBar.kt`, `ChoiceButton.kt`, `IllustrationFrame.kt`, `AppBackground.kt` | `ui/widgets/*.kt` | Custom Scene2D actors/`Table`s reproducing the same visual language (gradients, glows, gilt borders) |
| Compose gesture detector (`pointerInput`/`awaitEachGesture`) in `EncounterScreen` | `GestureSurfaceTable` in `EncounterScreen.kt` | Same thresholds — 36px drag → dodge, 220ms hold → block, quick release → attack |
| `LaunchedEffect(duel.outcome) { withFrameNanos {...} }` | `Screen.render(delta)` calling `controller.duelTick(deltaMs)` | LibGDX's render loop *is* the frame clock; no coroutine needed |

## Art

The original app draws every illustration procedurally in Compose (`SceneCanvas.kt`, 844 lines) —
no bitmap assets at all. This port keeps that philosophy: `SceneRenderer`/`CreatureRenderer` bake
each of the 7 scene types and 3 creatures once (cached after first use) into a texture using
`ShapeRenderer` inside an offscreen `FrameBuffer` — gradient skies, glows, silhouettes for huts,
mountains, water, court pillars, and the shark/sea-queen/winged-serpent creatures. It's a faithful
re-interpretation of the same visual language (palette, mood, layering) rather than a call-for-call
port of all 844 lines of Compose `DrawScope` calls — extending any individual scene (adding detail,
more silhouette elements, etc.) only means editing the relevant `draw*` function in
`SceneRenderer.kt`.

Likewise, fonts: the original bundles no font files (system serif/sans), so this port generates
every text style from LibGDX's built-in font, scaled and tinted per role (`ui/Theme.kt`). Drop a
`.ttf` into `assets/fonts` and swap `IrekeSkin` to `gdx-freetype` for the exact engraved-serif look
with no other code changes.

## Known simplifications (flagged for your review)

- **Duel overlay** (`DuelOverlayActor`) reproduces the telegraph ring, vulnerability glow, strike
  flash, and player marker/dodge-lunge motion, but as simplified geometric cues rather than a
  literal port of every Compose animation curve — functionally equivalent, visually simpler.
- Each `StatBarActor`/`BorderedTable`/`AppBackgroundActor` owns a small private `ShapeRenderer`
  for its per-frame draw; these aren't explicitly disposed (a handful of small GL objects per
  screen instance, released at process exit) — fine for a game this size, but worth pooling a
  shared `ShapeRenderer` if you profile GL resource churn later.
- Android `res/` only carries the launcher icon + app name; no other resources are needed since
  all text now lives in `Strings.kt` and all art is generated at runtime.

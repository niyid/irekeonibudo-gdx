All in-game art (illustrations, creature silhouettes, UI chrome) is generated at runtime by
core/.../ui/SceneRenderer.kt and CreatureRenderer.kt — there are no bundled image assets to
manage here, matching the original Compose app's "zero image asset" approach.

This folder exists as the shared LibGDX assets root (referenced by core/desktop/android's
sourceSets) for anything you add later — custom fonts, sound effects, music, etc.

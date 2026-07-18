package com.techducat.irekeonibudo

import com.badlogic.gdx.Game
import com.techducat.irekeonibudo.controller.GameController
import com.techducat.irekeonibudo.data.GameRepository
import com.techducat.irekeonibudo.data.Screen
import com.techducat.irekeonibudo.screens.EncounterScreen
import com.techducat.irekeonibudo.screens.EndingScreen
import com.techducat.irekeonibudo.screens.InventoryScreen
import com.techducat.irekeonibudo.screens.StoryScreen
import com.techducat.irekeonibudo.screens.TitleScreen
import com.techducat.irekeonibudo.ui.CreatureRenderer
import com.techducat.irekeonibudo.ui.IrekeSkin
import com.techducat.irekeonibudo.ui.SceneRenderer

/**
 * The LibGDX application entry point -- the counterpart to MainActivity + IrekeOnibudoApp's
 * AnimatedContent screen router on Android. Owns the long-lived [GameController] (replacing
 * GameViewModel) and the shared [IrekeSkin], and swaps the active LibGDX [com.badlogic.gdx.Screen]
 * whenever [GameController] reports a screen change, the same transition table the original
 * Compose `when (screen) { ... }` navigation used.
 */
class IrekeOnibudoGame : Game() {

    lateinit var skin: IrekeSkin
        private set
    lateinit var controller: GameController
        private set

    override fun create() {
        skin = IrekeSkin()
        controller = GameController(GameRepository())
        controller.onStateChanged = { state -> routeTo(state.screen) }
        setScreen(TitleScreen(this))
    }

    private fun routeTo(screen: Screen) {
        val current = getScreen()
        val matches = when (screen) {
            Screen.TITLE -> current is TitleScreen
            Screen.STORY -> current is StoryScreen
            Screen.ENCOUNTER -> current is EncounterScreen
            Screen.INVENTORY -> current is InventoryScreen
            Screen.ENDING -> current is EndingScreen
        }
        if (matches) return
        val next: com.badlogic.gdx.Screen = when (screen) {
            Screen.TITLE -> TitleScreen(this)
            Screen.STORY -> StoryScreen(this)
            Screen.ENCOUNTER -> EncounterScreen(this)
            Screen.INVENTORY -> InventoryScreen(this)
            Screen.ENDING -> EndingScreen(this)
        }
        setScreen(next)
        current?.dispose()
    }

    override fun dispose() {
        getScreen()?.dispose()
        skin.dispose()
        SceneRenderer.dispose()
        CreatureRenderer.dispose()
    }
}

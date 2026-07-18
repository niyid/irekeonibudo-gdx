package com.techducat.irekeonibudo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.techducat.irekeonibudo.IrekeOnibudoGame
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.SceneRenderer
import com.techducat.irekeonibudo.ui.withAlpha
import com.techducat.irekeonibudo.ui.widgets.AppBackgroundActor
import com.techducat.irekeonibudo.ui.widgets.IllustrationFrameWidget
import com.techducat.irekeonibudo.ui.widgets.PrimaryButtonWidget

/** LibGDX port of ui/screens/EndingScreen.kt: the closing illustration, title, epilogue text, and a restart action. */
class EndingScreen(private val game: IrekeOnibudoGame) : Screen {

    private val stage = Stage(ScreenViewport())

    init {
        val node = game.controller.state.currentNode

        stage.addActor(AppBackgroundActor().apply { setFillParent(true) })
        val root = Table().apply { pad(24f) }
        val scrollPane = ScrollPane(root).apply {
            setScrollingDisabled(true, false)
            setFadeScrollBars(false)
            setFillParent(true)
        }
        stage.addActor(scrollPane)

        val illustration = IllustrationFrameWidget(game.skin, aspectRatio = 16f / 9f)
        illustration.setTexture(SceneRenderer.textureFor(node.scene))
        root.add(illustration).growX().row()

        val title = Label(node.title, game.skin.skin, "headlineLarge").apply {
            setAlignment(Align.center); wrap = true
        }
        root.add(title).growX().padTop(22f).padBottom(4f).row()

        val divider = Image(game.skin.tint(Palette.EmberGold.withAlpha(0.7f)))
        root.add(divider).width(64f).height(2f).padTop(6f).padBottom(6f).row()

        val body = Label(node.text, game.skin.skin, "bodyLarge").apply {
            setAlignment(Align.center); wrap = true
        }
        root.add(body).growX().padBottom(32f).row()

        val playAgain = PrimaryButtonWidget(game.skin, Strings.ENDING_NEW_JOURNEY) {
            game.controller.startNewGame()
        }
        root.add(playAgain).width(320f).padBottom(24f).row()
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(Palette.DeepSeaBlue, true)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {
        stage.dispose()
    }
}

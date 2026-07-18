package com.techducat.irekeonibudo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.techducat.irekeonibudo.IrekeOnibudoGame
import com.techducat.irekeonibudo.data.StoryNode
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.SceneRenderer
import com.techducat.irekeonibudo.ui.widgets.AppBackgroundActor
import com.techducat.irekeonibudo.ui.widgets.ChoiceButtonWidget
import com.techducat.irekeonibudo.ui.widgets.IllustrationFrameWidget
import com.techducat.irekeonibudo.ui.widgets.PlayerStatusBarWidget

/**
 * LibGDX port of ui/screens/StoryScreen.kt: player status header, the current node's illustration,
 * title, body text, and its filtered list of choices (plus the ever-present Inventory choice).
 */
class StoryScreen(private val game: IrekeOnibudoGame) : Screen {

    private val stage = Stage(ScreenViewport())
    private val statusBar = PlayerStatusBarWidget(game.skin)
    private val contentTable = Table()
    private var renderedNode: StoryNode? = null

    init {
        stage.addActor(AppBackgroundActor().apply { setFillParent(true) })

        val root = Table().apply { setFillParent(true) }
        stage.addActor(root)

        root.add(statusBar).growX().row()

        val scrollContent = Table().apply { pad(0f, 20f, 0f, 20f) }
        contentTable.let { scrollContent.add(it).growX().padTop(12f) }
        val scrollPane = ScrollPane(scrollContent).apply {
            setScrollingDisabled(true, false)
            setFadeScrollBars(false)
        }
        root.add(scrollPane).grow()
    }

    private fun rebuildContent() {
        val state = game.controller.state
        val node = state.currentNode
        renderedNode = node

        contentTable.clearChildren()

        val illustration = IllustrationFrameWidget(game.skin, aspectRatio = 16f / 9f)
        illustration.setTexture(SceneRenderer.textureFor(node.scene))
        contentTable.add(illustration).growX().padTop(12f).row()

        val title = Label(node.title, game.skin.skin, "headlineMedium").apply { wrap = true }
        contentTable.add(title).growX().padTop(18f).padBottom(8f).left().row()

        val body = Label(node.text, game.skin.skin, "bodyLarge").apply { wrap = true }
        contentTable.add(body).growX().padBottom(24f).left().row()

        for (choice in state.availableChoices(node)) {
            val btn = ChoiceButtonWidget(game.skin, choice.text) { game.controller.choose(choice) }
            contentTable.add(btn).growX().padBottom(5f).row()
        }
        val inventoryBtn = ChoiceButtonWidget(game.skin, Strings.STORY_CHOICE_INVENTORY) {
            game.controller.toggleInventory(true)
        }
        contentTable.add(inventoryBtn).growX().padBottom(5f).row()
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        val state = game.controller.state
        if (state.currentNode !== renderedNode) rebuildContent()
        statusBar.update(state.player)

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

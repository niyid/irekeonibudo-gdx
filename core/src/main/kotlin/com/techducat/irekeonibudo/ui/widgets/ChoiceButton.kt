package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.techducat.irekeonibudo.ui.IrekeSkin
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha

/**
 * LibGDX port of ui/components/ChoiceButton.kt: a full-width story-choice row with a soft teal
 * fill, a gilt border that brightens on press, and a small diamond tick standing in for a stock
 * chevron icon -- a nod to the game's charm motif, same as the original.
 */
class ChoiceButtonWidget(skin: IrekeSkin, text: String, onClick: () -> Unit) : BorderedTable(
    fillColor = Palette.MidSeaTeal.withAlpha(0.08f),
    borderColor = Palette.EmberGold.withAlpha(0.55f),
    cornerRadius = 12f
) {
    init {
        pad(13f, 16f, 13f, 16f)
        val tick = Label("\u25C6", skin.skin, "bodyLarge").apply { color = Palette.EmberGold.withAlpha(0.75f) }
        val label = Label(text, skin.skin, "bodyLarge")
        label.wrap = true
        add(tick).padRight(10f).top()
        add(label).growX()

        touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
        addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onClick()
            }
            override fun touchDown(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                setColors(Palette.MidSeaTeal.withAlpha(0.22f), Palette.EmberGold.withAlpha(0.9f))
                return true
            }
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                setColors(Palette.MidSeaTeal.withAlpha(0.08f), Palette.EmberGold.withAlpha(0.55f))
            }
        })
    }
}

package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.techducat.irekeonibudo.ui.IrekeSkin
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha

/** Filled call-to-action button (Compose `Button`) -- gold fill, deep-sea text, used for primary actions. */
class PrimaryButtonWidget(skin: IrekeSkin, text: String, onClick: () -> Unit) : BorderedTable(
    fillColor = Palette.EmberGold,
    borderColor = null,
    cornerRadius = 12f
) {
    init {
        pad(13f, 20f, 13f, 20f)
        val label = Label(text, skin.skin, "bodyLarge").apply { color = Palette.DeepSeaBlue; setAlignment(com.badlogic.gdx.utils.Align.center) }
        add(label).growX()
        touchable = Touchable.enabled
        addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) = onClick()
            override fun touchDown(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                setColors(Palette.EmberGold.withAlpha(0.85f), null); return true
            }
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                setColors(Palette.EmberGold, null)
            }
        })
    }
}

/** Outlined button (Compose `OutlinedButton`) -- transparent fill, gold border and text, used for secondary actions. */
class OutlinedButtonWidget(
    skin: IrekeSkin,
    text: String,
    textColor: com.badlogic.gdx.graphics.Color = Palette.EmberGold,
    onClick: () -> Unit
) : BorderedTable(
    fillColor = null,
    borderColor = textColor.withAlpha(0.7f),
    cornerRadius = 12f
) {
    init {
        pad(11f, 18f, 11f, 18f)
        val label = Label(text, skin.skin, "labelSmall").apply { color = textColor; setAlignment(com.badlogic.gdx.utils.Align.center) }
        add(label).growX()
        touchable = Touchable.enabled
        addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) = onClick()
            override fun touchDown(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                setColors(textColor.withAlpha(0.15f), textColor); return true
            }
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                setColors(null, textColor.withAlpha(0.7f))
            }
        })
    }

    fun setEnabled(enabled: Boolean) {
        touchable = if (enabled) Touchable.enabled else Touchable.disabled
        color.a = if (enabled) 1f else 0.4f
    }
}

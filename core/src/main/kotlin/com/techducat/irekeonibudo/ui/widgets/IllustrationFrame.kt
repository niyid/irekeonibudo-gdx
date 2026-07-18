package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Stack
import com.techducat.irekeonibudo.ui.IrekeSkin
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha

/**
 * LibGDX port of ui/components/IllustrationFrame.kt: gives a baked [SceneRenderer]/[CreatureRenderer]
 * texture the look of a framed illustration -- rounded corners, a thin gilt border, dark matting --
 * instead of a bare rectangle bleeding into the background.
 */
class IllustrationFrameWidget(skin: IrekeSkin, aspectRatio: Float = 16f / 9f) : BorderedTable(
    fillColor = Palette.DeepShadow,
    borderColor = Palette.EmberGold.withAlpha(0.75f),
    cornerRadius = 16f,
    borderWidth = 1.5f
) {
    private val stack = Stack()
    private val image = Image()

    init {
        pad(3f)
        image.setScaling(com.badlogic.gdx.utils.Scaling.fill)
        stack.add(image)
        add(stack).grow()
    }

    var ratio = aspectRatio

    override fun layout() {
        super.layout()
    }

    fun setTexture(texture: Texture) {
        image.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(TextureRegion(texture))
    }

    fun addOverlay(actor: com.badlogic.gdx.scenes.scene2d.Actor) {
        stack.add(actor)
    }

    override fun getPrefHeight(): Float = width / ratio
}

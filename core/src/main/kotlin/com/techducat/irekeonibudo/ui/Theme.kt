package com.techducat.irekeonibudo.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Palette ported 1:1 from the original app's ui/theme/Color.kt. A deep-water blue chrome with
 * warm gold accents -- Ireke's story spends most of its time at sea, under it, or on the
 * mountain above it, and ends in a crown.
 */
object Palette {
    val DeepSeaBlue = Color.valueOf("0B2733FF")
    val MidSeaTeal = Color.valueOf("12475AFF")
    val SeaFoamTeal = Color.valueOf("2F7A82FF")
    val DeepCurrentBlue = Color.valueOf("35707DFF")

    val EmberOrange = Color.valueOf("E0863BFF")
    val EmberGold = Color.valueOf("D9A441FF")

    val BoneWhite = Color.valueOf("EDE6D6FF")
    val AshGrey = Color.valueOf("8C9A93FF")
    val BloodRed = Color.valueOf("B3402BFF")
    val SpiritViolet = Color.valueOf("5B4B8AFF")

    val CoralPink = Color.valueOf("E0836FFF")

    val StarWhite = Color.valueOf("FFFDF2FF")
    val MoonSilver = Color.valueOf("C9D6DEFF")
    val FoamWhite = Color.valueOf("EAF6F4FF")
    val DeepShadow = Color.valueOf("060B10FF")
    val KelpGreen = Color.valueOf("1F5B4CFF")
    val ScaleGreen = Color.valueOf("4C7A3FFF")
}

/** Returns a copy of [c] with a different alpha, mirroring Compose's Color.copy(alpha = ...). */
fun Color.withAlpha(a: Float): Color = Color(this.r, this.g, this.b, a)

/**
 * Fonts + a minimal Scene2D [Skin] for the whole app.
 *
 * The Compose original deliberately bundled no font files ("system serif/sans-serif families...
 * a zero-asset visual upgrade"); this port honors that same choice by generating every text style
 * from LibGDX's built-in font, scaled and tinted per role, rather than shipping .ttf assets.
 * Teams wanting the exact engraved-storybook serif from the original can drop a .ttf into
 * assets/fonts and switch this class to gdx-freetype with no other code changes required.
 */
class IrekeSkin : Disposable {

    val skin = Skin()

    private val whitePixmap = Pixmap(4, 4, Pixmap.Format.RGBA8888).apply {
        setColor(Color.WHITE)
        fill()
    }
    private val whiteTexture = Texture(whitePixmap)
    val whiteRegion = com.badlogic.gdx.graphics.g2d.TextureRegion(whiteTexture)

    val headlineLarge: BitmapFont
    val headlineMedium: BitmapFont
    val titleLarge: BitmapFont
    val bodyLarge: BitmapFont
    val bodyMedium: BitmapFont
    val bodySmall: BitmapFont
    val labelLarge: BitmapFont
    val labelMedium: BitmapFont
    val labelSmall: BitmapFont

    private val ownedFonts = mutableListOf<BitmapFont>()

    init {
        fun styled(scale: Float, color: Color): BitmapFont {
            val font = BitmapFont()
            font.data.setScale(scale)
            font.color = color
            font.setUseIntegerPositions(false)
            ownedFonts += font
            return font
        }

        headlineLarge = styled(2.2f, Palette.EmberGold)
        headlineMedium = styled(1.7f, Palette.BoneWhite)
        titleLarge = styled(1.35f, Palette.BoneWhite)
        bodyLarge = styled(1.05f, Palette.BoneWhite)
        bodyMedium = styled(0.95f, Palette.AshGrey)
        bodySmall = styled(0.85f, Palette.BoneWhite.withAlpha(0.9f))
        labelLarge = styled(0.95f, Palette.BoneWhite.withAlpha(0.85f))
        labelMedium = styled(0.9f, Palette.BoneWhite.withAlpha(0.55f))
        labelSmall = styled(0.8f, Palette.BoneWhite)

        skin.add("white", whiteTexture)

        skin.add("default", Label.LabelStyle(bodyLarge, Palette.BoneWhite))
        skin.add("headlineLarge", Label.LabelStyle(headlineLarge, Palette.EmberGold))
        skin.add("headlineMedium", Label.LabelStyle(headlineMedium, Palette.BoneWhite))
        skin.add("titleLarge", Label.LabelStyle(titleLarge, Palette.BoneWhite))
        skin.add("bodyLarge", Label.LabelStyle(bodyLarge, Palette.BoneWhite))
        skin.add("bodyMedium", Label.LabelStyle(bodyMedium, Palette.AshGrey))
        skin.add("bodySmall", Label.LabelStyle(bodySmall, Palette.BoneWhite.withAlpha(0.9f)))
        skin.add("labelLarge", Label.LabelStyle(labelLarge, Palette.BoneWhite.withAlpha(0.85f)))
        skin.add("labelMedium", Label.LabelStyle(labelMedium, Palette.BoneWhite.withAlpha(0.55f)))
        skin.add("labelSmall", Label.LabelStyle(labelSmall, Palette.BoneWhite))
        skin.add("tagline", Label.LabelStyle(bodyMedium, Palette.AshGrey))
    }

    /** A 1x1 white [NinePatch] drawable tinted to [color] -- used for flat-color backgrounds/borders. */
    fun tint(color: Color): NinePatchDrawable =
        NinePatchDrawable(NinePatch(whiteTexture, 1, 1, 1, 1).also { it.color = color })

    override fun dispose() {
        skin.dispose()
        whiteTexture.dispose()
        whitePixmap.dispose()
        ownedFonts.forEach { it.dispose() }
    }
}

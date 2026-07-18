package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Stack
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.techducat.irekeonibudo.data.Player
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.IrekeSkin
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha

/**
 * LibGDX port of ui/components/PlayerStatusBar.kt: the three-stat header shown at the top of
 * every in-game screen, backed by a soft vertical gradient chrome and a hairline gold seam along
 * the bottom edge separating it from the scene below.
 */
class PlayerStatusBarWidget(skin: IrekeSkin) : Table() {

    private val igboyaBar = StatBarActor(Palette.EmberGold)
    private val oogunBar = StatBarActor(Palette.SpiritViolet)
    private val ileraBar = StatBarActor(Palette.BloodRed)

    private val igboyaValue = Label("", skin.skin, "labelLarge").apply { color = Palette.EmberGold }
    private val oogunValue = Label("", skin.skin, "labelLarge").apply { color = Palette.SpiritViolet }
    private val ileraValue = Label("", skin.skin, "labelLarge").apply { color = Palette.BloodRed }

    init {
        background = GradientBackground(Palette.MidSeaTeal.withAlpha(0.55f), Palette.DeepSeaBlue.withAlpha(0.85f), skin.whiteRegion)
        pad(10f, 16f, 12f, 16f)

        add(statColumn(skin, Strings.STAT_LABEL_IGBOYA, igboyaBar, igboyaValue)).growX().padRight(14f)
        add(statColumn(skin, Strings.STAT_LABEL_OOGUN, oogunBar, oogunValue)).growX().padRight(14f)
        add(statColumn(skin, Strings.STAT_LABEL_ILERA, ileraBar, ileraValue)).growX()
    }

    private fun statColumn(skin: IrekeSkin, label: String, bar: StatBarActor, valueLabel: Label): Table {
        val t = Table()
        val row = Table()
        row.add(Label(label, skin.skin, "labelLarge")).left().expandX()
        row.add(valueLabel).right()
        t.add(row).growX().row()
        t.add(bar).growX().height(10f).padTop(3f)
        return t
    }

    fun update(player: Player) {
        igboyaBar.setValue(player.igboya)
        oogunBar.setValue(player.oogun)
        ileraBar.setValue(player.ilera)
        igboyaValue.setText("${player.igboya}/100")
        oogunValue.setText("${player.oogun}/100")
        ileraValue.setText("${player.ilera}/100")
    }
}

package com.techducat.irekeonibudo.desktop

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.techducat.irekeonibudo.IrekeOnibudoGame

/** Desktop (Windows/macOS/Linux) entry point via LWJGL3 -- the counterpart to MainActivity on Android. */
fun main() {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("Ìrèké Oníbùdó")
        setWindowedMode(900, 1600)
        setResizable(true)
        useVsync(true)
        setForegroundFPS(60)
    }
    Lwjgl3Application(IrekeOnibudoGame(), config)
}

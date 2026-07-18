package com.techducat.irekeonibudo.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.techducat.irekeonibudo.IrekeOnibudoGame

/** Android entry point -- the LibGDX counterpart to the original app's MainActivity (Compose setContent {}). */
class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AndroidApplicationConfiguration().apply {
            useAccelerometer = false
            useCompass = false
            useImmersiveMode = true
        }
        initialize(IrekeOnibudoGame(), config)
    }
}

package hu.beadando.bevasarlo.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Edge-to-edge megjelenítés: az app a status bar és a navigációs sáv alá is rajzol.
 * A felső sáv (AppBar) felső paddinget kap, a gyökér-nézet oldalsót és alsót,
 * hogy semmi ne csússzon a rendszersávok alá.
 */
fun rendszersavokKezelese(gyoker: View, appBar: View) {
    ViewCompat.setOnApplyWindowInsetsListener(gyoker) { nezet, insets ->
        val savok = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        appBar.updatePadding(top = savok.top)
        nezet.updatePadding(left = savok.left, right = savok.right, bottom = savok.bottom)
        insets
    }
}

package hu.assignment.shopping.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Edge-to-edge megjelenítés: az app a status bar és a navigációs sáv alá is rajzol.
 * A felső sáv (AppBar) felső paddinget kap, a gyökér-nézet oldalsót és alsót,
 * hogy semmi ne csússzon a rendszersávok alá.
 */
fun handleSystemBarInsets(root: View, appBar: View) {
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        appBar.updatePadding(top = bars.top)
        view.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
        insets
    }
}

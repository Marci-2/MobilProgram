package hu.beadando.bevasarlo.data

import androidx.annotation.StringRes
import hu.beadando.bevasarlo.R

/** A tételek kategóriái. A Room az enum nevét szövegként tárolja. */
enum class Kategoria(@StringRes val felirat: Int) {
    ELELMISZER(R.string.kat_elelmiszer),
    ITAL(R.string.kat_ital),
    HAZTARTAS(R.string.kat_haztartas),
    TISZTALKODAS(R.string.kat_tisztalkodas),
    EGYEB(R.string.kat_egyeb)
}

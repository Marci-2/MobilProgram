package hu.beadando.bevasarlo.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

/** Lekérdezés eredménye: a lista adatai és a tételeiből számolt összesítők. */
data class ListaOsszesites(
    @Embedded val lista: Lista,
    @ColumnInfo(name = "tetel_db") val tetelDb: Int,
    @ColumnInfo(name = "megvett_db") val megvettDb: Int,
    @ColumnInfo(name = "osszeg") val osszeg: Int,
    @ColumnInfo(name = "megvett_osszeg") val megvettOsszeg: Int
) {
    /** Igaz, ha van keret, és a tételek összege meghaladja. */
    val tullepve: Boolean get() = lista.keret > 0 && osszeg > lista.keret
}

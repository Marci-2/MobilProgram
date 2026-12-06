package hu.beadando.bevasarlo.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Egy tétel a bevásárlólistán (2. tábla).
 * Idegen kulccsal kapcsolódik a listához (1–N); a lista törlésekor a tételei is törlődnek (CASCADE).
 */
@Entity(
    tableName = "tetelek",
    foreignKeys = [ForeignKey(
        entity = Lista::class,
        parentColumns = ["id"],
        childColumns = ["lista_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("lista_id")]
)
data class Tetel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "lista_id") val listaId: Long,
    val nev: String,
    val mennyiseg: Int,
    val egysegar: Int,
    val kategoria: Kategoria,
    val megveve: Boolean
) : Serializable {
    /** Számított érték, nem kerül az adatbázisba. */
    val osszar: Int get() = mennyiseg * egysegar
}

package hu.beadando.bevasarlo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

/** Egy bevásárlólista (1. tábla). A keret 0, ha nincs megadva költségkeret. */
@Entity(tableName = "listak")
data class Lista(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nev: String,
    val bolt: String,
    val keret: Int,
    val letrehozva: Long = System.currentTimeMillis()
) : Serializable

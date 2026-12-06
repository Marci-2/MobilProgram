package hu.beadando.bevasarlo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Lista::class, Tetel::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun listaDao(): ListaDao
    abstract fun tetelDao(): TetelDao

    companion object {
        @Volatile
        private var peldany: AppDatabase? = null

        /** Az adatbázis egyetlen, az egész alkalmazásban közös példánya. */
        fun get(context: Context): AppDatabase =
            peldany ?: synchronized(this) {
                peldany ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bevasarlo.db"
                ).build().also { peldany = it }
            }
    }
}

package hu.beadando.bevasarlo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TetelDao {

    /** Egy lista tételei: előbb a még meg nem vettek, aztán a megvettek. */
    @Query("SELECT * FROM tetelek WHERE lista_id = :listaId ORDER BY megveve, id")
    suspend fun listaTetelei(listaId: Long): List<Tetel>

    @Insert
    suspend fun insert(tetel: Tetel): Long

    @Update
    suspend fun update(tetel: Tetel)

    @Delete
    suspend fun delete(tetel: Tetel)

    @Query("DELETE FROM tetelek WHERE lista_id = :listaId AND megveve = 1")
    suspend fun megvettekTorlese(listaId: Long)
}

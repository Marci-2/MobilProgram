package hu.beadando.bevasarlo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ListaDao {

    /** Az összes lista az összesítőkkel együtt, egyetlen LEFT JOIN + GROUP BY lekérdezéssel. */
    @Query(
        """
        SELECT l.*,
               COUNT(t.id) AS tetel_db,
               COALESCE(SUM(t.megveve), 0) AS megvett_db,
               COALESCE(SUM(t.mennyiseg * t.egysegar), 0) AS osszeg,
               COALESCE(SUM(CASE WHEN t.megveve = 1 THEN t.mennyiseg * t.egysegar ELSE 0 END), 0) AS megvett_osszeg
        FROM listak l
        LEFT JOIN tetelek t ON t.lista_id = l.id
        GROUP BY l.id
        ORDER BY l.letrehozva DESC
        """
    )
    suspend fun osszesitesek(): List<ListaOsszesites>

    /** Ugyanez egyetlen listára (a tételek képernyő összesítő kártyájához). */
    @Query(
        """
        SELECT l.*,
               COUNT(t.id) AS tetel_db,
               COALESCE(SUM(t.megveve), 0) AS megvett_db,
               COALESCE(SUM(t.mennyiseg * t.egysegar), 0) AS osszeg,
               COALESCE(SUM(CASE WHEN t.megveve = 1 THEN t.mennyiseg * t.egysegar ELSE 0 END), 0) AS megvett_osszeg
        FROM listak l
        LEFT JOIN tetelek t ON t.lista_id = l.id
        WHERE l.id = :listaId
        GROUP BY l.id
        """
    )
    suspend fun osszesites(listaId: Long): ListaOsszesites?

    @Insert
    suspend fun insert(lista: Lista): Long

    @Update
    suspend fun update(lista: Lista)

    @Delete
    suspend fun delete(lista: Lista)
}

package hu.assignment.shopping.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ShoppingListDao {

    @Query(
        """
        SELECT l.*,
               COUNT(t.id) AS item_count,
               COALESCE(SUM(t.purchased), 0) AS purchased_count,
               COALESCE(SUM(t.quantity * t.unitPrice), 0) AS total,
               COALESCE(SUM(CASE WHEN t.purchased = 1 THEN t.quantity * t.unitPrice ELSE 0 END), 0) AS purchased_total
        FROM shopping_lists l
        LEFT JOIN items t ON t.list_id = l.id
        GROUP BY l.id
        ORDER BY l.createdAt DESC
        """
    )
    suspend fun getSummaries(): List<ListSummary>

    @Query(
        """
        SELECT l.*,
               COUNT(t.id) AS item_count,
               COALESCE(SUM(t.purchased), 0) AS purchased_count,
               COALESCE(SUM(t.quantity * t.unitPrice), 0) AS total,
               COALESCE(SUM(CASE WHEN t.purchased = 1 THEN t.quantity * t.unitPrice ELSE 0 END), 0) AS purchased_total
        FROM shopping_lists l
        LEFT JOIN items t ON t.list_id = l.id
        WHERE l.id = :listId
        GROUP BY l.id
        """
    )
    suspend fun getSummary(listId: Long): ListSummary?

    @Insert
    suspend fun insert(list: ShoppingList): Long

    @Update
    suspend fun update(list: ShoppingList)

    @Delete
    suspend fun delete(list: ShoppingList)
}

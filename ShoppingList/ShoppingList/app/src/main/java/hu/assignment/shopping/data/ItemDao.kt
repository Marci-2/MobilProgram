package hu.assignment.shopping.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE list_id = :listId ORDER BY purchased, id")
    suspend fun getItemsForList(listId: Long): List<Item>

    @Insert
    suspend fun insert(item: Item): Long

    @Update
    suspend fun update(item: Item)

    @Delete
    suspend fun delete(item: Item)

    @Query("DELETE FROM items WHERE list_id = :listId AND purchased = 1")
    suspend fun deletePurchased(listId: Long)
}

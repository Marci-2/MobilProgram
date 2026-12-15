package hu.assignment.shopping.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val store: String,
    val budget: Int,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

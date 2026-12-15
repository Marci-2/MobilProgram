package hu.assignment.shopping.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(
    tableName = "items",
    foreignKeys = [ForeignKey(
        entity = ShoppingList::class,
        parentColumns = ["id"],
        childColumns = ["list_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("list_id")]
)
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "list_id") val listId: Long,
    val name: String,
    val quantity: Int,
    val unitPrice: Int,
    val category: Category,
    val purchased: Boolean
) : Serializable {
    /** Számított érték, nem kerül az adatbázisba. */
    val totalPrice: Int get() = quantity * unitPrice
}

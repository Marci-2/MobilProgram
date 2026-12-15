package hu.assignment.shopping.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class ListSummary(
    @Embedded val list: ShoppingList,
    @ColumnInfo(name = "item_count") val itemCount: Int,
    @ColumnInfo(name = "purchased_count") val purchasedCount: Int,
    @ColumnInfo(name = "total") val total: Int,
    @ColumnInfo(name = "purchased_total") val purchasedTotal: Int
) {
    val overBudget: Boolean get() = list.budget > 0 && total > list.budget
}

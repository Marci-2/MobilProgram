package hu.beadando.shoppinglist.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import hu.beadando.shoppinglist.R
import hu.beadando.shoppinglist.data.ShoppingItem
import hu.beadando.shoppinglist.databinding.ItemShoppingBinding

class ShoppingAdapter(
    private val onEdit: (ShoppingItem) -> Unit,
    private val onDelete: (ShoppingItem) -> Unit,
    private val onBoughtChanged: (ShoppingItem) -> Unit
) : RecyclerView.Adapter<ShoppingAdapter.ViewHolder>() {

    private val items = mutableListOf<ShoppingItem>()

    fun setItems(newItems: List<ShoppingItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemShoppingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding
        val categories = b.root.context.resources.getStringArray(R.array.categories)

        b.tvName.text = item.name
        b.tvDescription.text = item.description
        b.tvCategory.text = categories.getOrElse(item.category) { "" }
        b.tvPrice.text = b.root.context.getString(R.string.price_format, item.price)

        // A listener-t előbb levesszük, hogy a beállítás ne váltson ki frissítést
        b.cbBought.setOnCheckedChangeListener(null)
        b.cbBought.isChecked = item.bought
        b.cbBought.setOnCheckedChangeListener { _, isChecked ->
            item.bought = isChecked
            onBoughtChanged(item)
        }

        b.root.setOnClickListener { onEdit(item) }
        b.btnEdit.setOnClickListener { onEdit(item) }
        b.btnDelete.setOnClickListener { onDelete(item) }
    }

    class ViewHolder(val binding: ItemShoppingBinding) : RecyclerView.ViewHolder(binding.root)
}

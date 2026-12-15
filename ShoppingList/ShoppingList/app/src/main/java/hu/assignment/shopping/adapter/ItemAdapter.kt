package hu.assignment.shopping.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hu.assignment.shopping.R
import hu.assignment.shopping.data.Item
import hu.assignment.shopping.databinding.RowItemBinding
import hu.assignment.shopping.util.toForint

class ItemAdapter(
    private val onEdit: (Item) -> Unit,
    private val onPurchasedChanged: (Item, Boolean) -> Unit
) : ListAdapter<Item, ItemAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        RowItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val b = holder.binding
        val ctx = b.root.context

        b.tvName.text = item.name
        b.tvName.paintFlags = if (item.purchased) b.tvName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else b.tvName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        b.root.alpha = if (item.purchased) 0.6f else 1f

        b.tvDetails.text = ctx.getString(
            R.string.item_details, item.quantity, item.unitPrice.toForint(), ctx.getString(item.category.label)
        )
        b.tvTotalPrice.text = item.totalPrice.toForint()

        b.cbPurchased.setOnCheckedChangeListener(null)
        b.cbPurchased.isChecked = item.purchased
        b.cbPurchased.setOnCheckedChangeListener { _, checked -> onPurchasedChanged(item, checked) }

        b.root.setOnClickListener { onEdit(item) }
    }

    class ViewHolder(val binding: RowItemBinding) : RecyclerView.ViewHolder(binding.root)

    private object DiffCallback : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(a: Item, b: Item) = a.id == b.id
        override fun areContentsTheSame(a: Item, b: Item) = a == b
    }
}

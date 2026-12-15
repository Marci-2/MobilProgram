package hu.assignment.shopping.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hu.assignment.shopping.R
import hu.assignment.shopping.data.ListSummary
import hu.assignment.shopping.databinding.RowListBinding
import hu.assignment.shopping.util.toDateString
import hu.assignment.shopping.util.toForint

class ShoppingListAdapter(
    private val onOpen: (ListSummary) -> Unit,
    private val onEdit: (ListSummary) -> Unit
) : ListAdapter<ListSummary, ShoppingListAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        RowListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val summary = getItem(position)
        val b = holder.binding
        val ctx = b.root.context
        val list = summary.list

        b.tvName.text = list.name
        b.tvStoreDate.text = if (list.store.isBlank()) list.createdAt.toDateString()
        else ctx.getString(R.string.store_date, list.store, list.createdAt.toDateString())

        b.tvStatus.text = ctx.getString(R.string.purchased_status, summary.purchasedCount, summary.itemCount)
        b.progress.max = maxOf(summary.itemCount, 1)
        b.progress.progress = summary.purchasedCount

        b.tvTotal.text = if (list.budget > 0)
            ctx.getString(R.string.total_budget, summary.total.toForint(), list.budget.toForint())
        else summary.total.toForint()

        b.tvWarning.isVisible = summary.overBudget
        if (summary.overBudget) {
            b.tvWarning.text =
                ctx.getString(R.string.budget_exceeded, (summary.total - list.budget).toForint())
        }
        b.root.setCardBackgroundColor(
            ContextCompat.getColor(ctx, if (summary.overBudget) R.color.card_over_budget else R.color.card)
        )

        b.root.setOnClickListener { onOpen(summary) }
        b.btnEdit.setOnClickListener { onEdit(summary) }
    }

    class ViewHolder(val binding: RowListBinding) : RecyclerView.ViewHolder(binding.root)

    private object DiffCallback : DiffUtil.ItemCallback<ListSummary>() {
        override fun areItemsTheSame(a: ListSummary, b: ListSummary) = a.list.id == b.list.id
        override fun areContentsTheSame(a: ListSummary, b: ListSummary) = a == b
    }
}

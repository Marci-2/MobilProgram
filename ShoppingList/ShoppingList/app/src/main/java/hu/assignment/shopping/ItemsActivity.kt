package hu.assignment.shopping

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import hu.assignment.shopping.adapter.ItemAdapter
import hu.assignment.shopping.data.AppDatabase
import hu.assignment.shopping.data.ShoppingListDao
import hu.assignment.shopping.data.ListSummary
import hu.assignment.shopping.data.Item
import hu.assignment.shopping.data.ItemDao
import hu.assignment.shopping.databinding.ActivityItemsBinding
import hu.assignment.shopping.dialog.ItemDialog
import hu.assignment.shopping.util.toForint
import hu.assignment.shopping.util.handleSystemBarInsets
import kotlinx.coroutines.launch

class ItemsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemsBinding
    private lateinit var shoppingListDao: ShoppingListDao
    private lateinit var itemDao: ItemDao
    private lateinit var adapter: ItemAdapter
    private var listId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityItemsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        handleSystemBarInsets(binding.root, binding.appBar)

        listId = intent.getLongExtra(EXTRA_LIST_ID, 0)
        val db = AppDatabase.get(this)
        shoppingListDao = db.shoppingListDao()
        itemDao = db.itemDao()

        adapter = ItemAdapter(
            onEdit = { ItemDialog.newInstance(listId, it).show(supportFragmentManager, ItemDialog.TAG) },
            onPurchasedChanged = { item, purchased ->
                lifecycleScope.launch {
                    itemDao.update(item.copy(purchased = purchased))
                    loadData()
                }
            }
        )
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
        setupSwipeToDelete()

        binding.fabAddItem.setOnClickListener {
            ItemDialog.newInstance(listId, null).show(supportFragmentManager, ItemDialog.TAG)
        }

        supportFragmentManager.setFragmentResultListener(ItemDialog.RESULT_KEY, this) { _, result ->
            val item = BundleCompat.getSerializable(result, ItemDialog.KEY_ITEM, Item::class.java)
            if (item != null) {
                lifecycleScope.launch {
                    if (item.id == 0L) itemDao.insert(item) else itemDao.update(item)
                    loadData()
                }
            }
        }

        lifecycleScope.launch { loadData() }
    }

    private suspend fun loadData() {
        val summary = shoppingListDao.getSummary(listId)
        if (summary == null) { // a lista már nem létezik
            finish()
            return
        }
        showSummary(summary)

        val items = itemDao.getItemsForList(listId)
        adapter.submitList(items)
        binding.tvEmpty.isVisible = items.isEmpty()
    }

    private fun showSummary(o: ListSummary) {
        val list = o.list
        supportActionBar?.title = list.name
        binding.tvStore.isVisible = list.store.isNotBlank()
        binding.tvStore.text = list.store

        binding.tvTotal.text = getString(R.string.total_sum, o.total.toForint())
        binding.tvPurchased.text = getString(R.string.purchased_value, o.purchasedCount, o.itemCount, o.purchasedTotal.toForint())
        binding.progress.max = maxOf(o.itemCount, 1)
        binding.progress.progress = o.purchasedCount

        binding.tvBudget.text = when {
            list.budget == 0 -> getString(R.string.no_budget)
            o.overBudget -> getString(R.string.budget_exceeded, (o.total - list.budget).toForint())
            else -> getString(R.string.budget_remaining, (list.budget - o.total).toForint(), list.budget.toForint())
        }
        binding.tvBudget.setTextColor(
            ContextCompat.getColor(this, if (o.overBudget) R.color.warning else R.color.text_secondary)
        )
    }

    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList.getOrNull(vh.bindingAdapterPosition) ?: return
                deleteItem(item)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvItems)
    }

    private fun deleteItem(item: Item) {
        lifecycleScope.launch {
            itemDao.delete(item)
            loadData()
            Snackbar.make(binding.root, getString(R.string.item_deleted, item.name), Snackbar.LENGTH_LONG)
                .setAnchorView(binding.fabAddItem)
                .setAction(R.string.undo) {
                    lifecycleScope.launch {
                        itemDao.insert(item) // ugyanazzal az azonosítóval kerül vissza
                        loadData()
                    }
                }
                .show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_items, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_delete_purchased) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_purchased)
                .setMessage(R.string.delete_purchased_question)
                .setPositiveButton(R.string.delete) { _, _ ->
                    lifecycleScope.launch {
                        itemDao.deletePurchased(listId)
                        loadData()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_LIST_ID = "list_id"
    }
}

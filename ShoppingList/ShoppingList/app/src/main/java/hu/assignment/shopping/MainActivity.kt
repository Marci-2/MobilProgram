package hu.assignment.shopping

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.assignment.shopping.adapter.ShoppingListAdapter
import hu.assignment.shopping.data.AppDatabase
import hu.assignment.shopping.data.ShoppingList
import hu.assignment.shopping.data.ShoppingListDao
import hu.assignment.shopping.databinding.ActivityMainBinding
import hu.assignment.shopping.dialog.ShoppingListDialog
import hu.assignment.shopping.util.handleSystemBarInsets
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var shoppingListDao: ShoppingListDao
    private lateinit var adapter: ShoppingListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        handleSystemBarInsets(binding.root, binding.appBar)

        shoppingListDao = AppDatabase.get(this).shoppingListDao()

        adapter = ShoppingListAdapter(
            onOpen = { openList(it.list) },
            onEdit = { ShoppingListDialog.newInstance(it.list).show(supportFragmentManager, ShoppingListDialog.TAG) }
        )
        binding.rvLists.layoutManager = LinearLayoutManager(this)
        binding.rvLists.adapter = adapter
        setupSwipeToDelete()

        binding.fabAddList.setOnClickListener {
            ShoppingListDialog.newInstance(null).show(supportFragmentManager, ShoppingListDialog.TAG)
        }

        supportFragmentManager.setFragmentResultListener(ShoppingListDialog.RESULT_KEY, this) { _, result ->
            val list = BundleCompat.getSerializable(result, ShoppingListDialog.KEY_LIST, ShoppingList::class.java)
            if (list != null) {
                lifecycleScope.launch {
                    if (list.id == 0L) shoppingListDao.insert(list) else shoppingListDao.update(list)
                    loadData()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { loadData() }
    }

    private suspend fun loadData() {
        val lists = shoppingListDao.getSummaries()
        adapter.submitList(lists)
        binding.tvEmpty.isVisible = lists.isEmpty()
    }

    private fun openList(list: ShoppingList) {
        startActivity(
            Intent(this, ItemsActivity::class.java).putExtra(ItemsActivity.EXTRA_LIST_ID, list.id)
        )
    }

    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                confirmDelete(vh.bindingAdapterPosition)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvLists)
    }

    private fun confirmDelete(position: Int) {
        val summary = adapter.currentList.getOrNull(position) ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_list)
            .setMessage(getString(R.string.delete_list_question, summary.list.name, summary.itemCount))
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    shoppingListDao.delete(summary.list)
                    loadData()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            // Mégse esetén a kihúzott kártya visszaugrik a helyére
            .setOnDismissListener { adapter.notifyItemChanged(position) }
            .show()
    }
}

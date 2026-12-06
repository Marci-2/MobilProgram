package hu.beadando.shoppinglist

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import hu.beadando.shoppinglist.data.AppDatabase
import hu.beadando.shoppinglist.data.ShoppingItem
import hu.beadando.shoppinglist.data.ShoppingItemDao
import hu.beadando.shoppinglist.databinding.ActivityMainBinding
import hu.beadando.shoppinglist.ui.ItemDialogFragment
import hu.beadando.shoppinglist.ui.ShoppingAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), ItemDialogFragment.Listener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ShoppingAdapter
    private lateinit var dao: ShoppingItemDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dao = AppDatabase.getInstance(this).shoppingItemDao()

        adapter = ShoppingAdapter(
            onEdit = { item ->
                ItemDialogFragment.newInstance(item).show(supportFragmentManager, ItemDialogFragment.TAG)
            },
            onDelete = { item -> confirmDelete(item) },
            onBoughtChanged = { item -> lifecycleScope.launch { dao.update(item) } }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener {
            ItemDialogFragment.newInstance().show(supportFragmentManager, ItemDialogFragment.TAG)
        }

        loadItems()
    }

    /** Listázás: az összes elem beolvasása az adatbázisból. */
    private fun loadItems() {
        lifecycleScope.launch {
            val items = dao.getAll()
            adapter.setItems(items)
            binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    /** Felvitel */
    override fun onItemCreated(item: ShoppingItem) {
        lifecycleScope.launch {
            dao.insert(item)
            loadItems()
        }
    }

    /** Módosítás */
    override fun onItemUpdated(item: ShoppingItem) {
        lifecycleScope.launch {
            dao.update(item)
            loadItems()
        }
    }

    /** Törlés (megerősítés után) */
    private fun confirmDelete(item: ShoppingItem) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.confirm_delete, item.name))
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    dao.delete(item)
                    loadItems()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_delete_all) {
            AlertDialog.Builder(this)
                .setMessage(R.string.confirm_delete_all)
                .setPositiveButton(R.string.delete) { _, _ ->
                    lifecycleScope.launch {
                        dao.deleteAll()
                        loadItems()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}

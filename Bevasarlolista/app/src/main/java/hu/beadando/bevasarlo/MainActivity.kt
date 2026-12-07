package hu.beadando.bevasarlo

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
import hu.beadando.bevasarlo.adapter.ListaAdapter
import hu.beadando.bevasarlo.data.AppDatabase
import hu.beadando.bevasarlo.data.Lista
import hu.beadando.bevasarlo.data.ListaDao
import hu.beadando.bevasarlo.databinding.ActivityMainBinding
import hu.beadando.bevasarlo.dialog.ListaDialog
import hu.beadando.bevasarlo.util.rendszersavokKezelese
import kotlinx.coroutines.launch

/** Főképernyő: a bevásárlólisták listája. Felvitel, listázás, módosítás, törlés. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var listaDao: ListaDao
    private lateinit var adapter: ListaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        rendszersavokKezelese(binding.root, binding.appBar)

        listaDao = AppDatabase.get(this).listaDao()

        adapter = ListaAdapter(
            onMegnyitas = { megnyitas(it.lista) },
            onSzerkesztes = { ListaDialog.peldany(it.lista).show(supportFragmentManager, ListaDialog.TAG) }
        )
        binding.rvListak.layoutManager = LinearLayoutManager(this)
        binding.rvListak.adapter = adapter
        huzasosTorlesBeallitasa()

        binding.fabUjLista.setOnClickListener {
            ListaDialog.peldany(null).show(supportFragmentManager, ListaDialog.TAG)
        }

        // A dialógus eredménye: új lista (id == 0) vagy módosított lista
        supportFragmentManager.setFragmentResultListener(ListaDialog.EREDMENY, this) { _, eredmeny ->
            val lista = BundleCompat.getSerializable(eredmeny, ListaDialog.KULCS_LISTA, Lista::class.java)
            if (lista != null) {
                lifecycleScope.launch {
                    if (lista.id == 0L) listaDao.insert(lista) else listaDao.update(lista)
                    betoltes()
                }
            }
        }
    }

    // A tételek képernyőről visszatérve is frissüljenek az összesítők
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { betoltes() }
    }

    /** Listázás az adatbázisból. */
    private suspend fun betoltes() {
        val listak = listaDao.osszesitesek()
        adapter.submitList(listak)
        binding.tvUres.isVisible = listak.isEmpty()
    }

    private fun megnyitas(lista: Lista) {
        startActivity(
            Intent(this, TetelekActivity::class.java).putExtra(TetelekActivity.EXTRA_LISTA_ID, lista.id)
        )
    }

    /** Oldalra húzásra törlés, megerősítés után (a lista tételei is törlődnek). */
    private fun huzasosTorlesBeallitasa() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, cel: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, irany: Int) {
                torlesMegerositese(vh.bindingAdapterPosition)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvListak)
    }

    private fun torlesMegerositese(pozicio: Int) {
        val elem = adapter.currentList.getOrNull(pozicio) ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.lista_torlese)
            .setMessage(getString(R.string.lista_torles_kerdes, elem.lista.nev, elem.tetelDb))
            .setPositiveButton(R.string.torles) { _, _ ->
                lifecycleScope.launch {
                    listaDao.delete(elem.lista)
                    betoltes()
                }
            }
            .setNegativeButton(R.string.megse, null)
            // Mégse esetén a kihúzott kártya visszaugrik a helyére
            .setOnDismissListener { adapter.notifyItemChanged(pozicio) }
            .show()
    }
}

package hu.beadando.bevasarlo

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
import hu.beadando.bevasarlo.adapter.TetelAdapter
import hu.beadando.bevasarlo.data.AppDatabase
import hu.beadando.bevasarlo.data.ListaDao
import hu.beadando.bevasarlo.data.ListaOsszesites
import hu.beadando.bevasarlo.data.Tetel
import hu.beadando.bevasarlo.data.TetelDao
import hu.beadando.bevasarlo.databinding.ActivityTetelekBinding
import hu.beadando.bevasarlo.dialog.TetelDialog
import hu.beadando.bevasarlo.util.forint
import hu.beadando.bevasarlo.util.rendszersavokKezelese
import kotlinx.coroutines.launch

/** Egy bevásárlólista tételei: összesítő kártya és a tételek listája, teljes CRUD-dal. */
class TetelekActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTetelekBinding
    private lateinit var listaDao: ListaDao
    private lateinit var tetelDao: TetelDao
    private lateinit var adapter: TetelAdapter
    private var listaId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityTetelekBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        rendszersavokKezelese(binding.root, binding.appBar)

        listaId = intent.getLongExtra(EXTRA_LISTA_ID, 0)
        val db = AppDatabase.get(this)
        listaDao = db.listaDao()
        tetelDao = db.tetelDao()

        adapter = TetelAdapter(
            onSzerkesztes = { TetelDialog.peldany(listaId, it).show(supportFragmentManager, TetelDialog.TAG) },
            onMegveve = { tetel, megveve ->
                lifecycleScope.launch {
                    tetelDao.update(tetel.copy(megveve = megveve))
                    betoltes()
                }
            }
        )
        binding.rvTetelek.layoutManager = LinearLayoutManager(this)
        binding.rvTetelek.adapter = adapter
        huzasosTorlesBeallitasa()

        binding.fabUjTetel.setOnClickListener {
            TetelDialog.peldany(listaId, null).show(supportFragmentManager, TetelDialog.TAG)
        }

        supportFragmentManager.setFragmentResultListener(TetelDialog.EREDMENY, this) { _, eredmeny ->
            val tetel = BundleCompat.getSerializable(eredmeny, TetelDialog.KULCS_TETEL, Tetel::class.java)
            if (tetel != null) {
                lifecycleScope.launch {
                    if (tetel.id == 0L) tetelDao.insert(tetel) else tetelDao.update(tetel)
                    betoltes()
                }
            }
        }

        lifecycleScope.launch { betoltes() }
    }

    /** Az összesítő kártya és a tételek listájának frissítése az adatbázisból. */
    private suspend fun betoltes() {
        val osszesites = listaDao.osszesites(listaId)
        if (osszesites == null) { // a lista már nem létezik
            finish()
            return
        }
        osszesitoMegjelenitese(osszesites)

        val tetelek = tetelDao.listaTetelei(listaId)
        adapter.submitList(tetelek)
        binding.tvUres.isVisible = tetelek.isEmpty()
    }

    private fun osszesitoMegjelenitese(o: ListaOsszesites) {
        val lista = o.lista
        supportActionBar?.title = lista.nev
        binding.tvBolt.isVisible = lista.bolt.isNotBlank()
        binding.tvBolt.text = lista.bolt

        binding.tvOsszeg.text = getString(R.string.osszesen, o.osszeg.forint())
        binding.tvMegvett.text = getString(R.string.megvett_ertek, o.megvettDb, o.tetelDb, o.megvettOsszeg.forint())
        binding.progress.max = maxOf(o.tetelDb, 1)
        binding.progress.progress = o.megvettDb

        binding.tvKeret.text = when {
            lista.keret == 0 -> getString(R.string.nincs_keret)
            o.tullepve -> getString(R.string.keret_tullepve, (o.osszeg - lista.keret).forint())
            else -> getString(R.string.keretbol_marad, (lista.keret - o.osszeg).forint(), lista.keret.forint())
        }
        binding.tvKeret.setTextColor(
            ContextCompat.getColor(this, if (o.tullepve) R.color.figyelmeztetes else R.color.szoveg_masodlagos)
        )
    }

    /** Oldalra húzásra azonnali törlés, Snackbarról visszavonható. */
    private fun huzasosTorlesBeallitasa() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, cel: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, irany: Int) {
                val tetel = adapter.currentList.getOrNull(vh.bindingAdapterPosition) ?: return
                torles(tetel)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvTetelek)
    }

    private fun torles(tetel: Tetel) {
        lifecycleScope.launch {
            tetelDao.delete(tetel)
            betoltes()
            Snackbar.make(binding.root, getString(R.string.tetel_torolve, tetel.nev), Snackbar.LENGTH_LONG)
                .setAnchorView(binding.fabUjTetel)
                .setAction(R.string.visszavonas) {
                    lifecycleScope.launch {
                        tetelDao.insert(tetel) // ugyanazzal az azonosítóval kerül vissza
                        betoltes()
                    }
                }
                .show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_tetelek, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_megvettek_torlese) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.megvettek_torlese)
                .setMessage(R.string.megvettek_torlese_kerdes)
                .setPositiveButton(R.string.torles) { _, _ ->
                    lifecycleScope.launch {
                        tetelDao.megvettekTorlese(listaId)
                        betoltes()
                    }
                }
                .setNegativeButton(R.string.megse, null)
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
        const val EXTRA_LISTA_ID = "lista_id"
    }
}

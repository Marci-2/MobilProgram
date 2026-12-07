package hu.beadando.bevasarlo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hu.beadando.bevasarlo.R
import hu.beadando.bevasarlo.data.ListaOsszesites
import hu.beadando.bevasarlo.databinding.RowListaBinding
import hu.beadando.bevasarlo.util.datum
import hu.beadando.bevasarlo.util.forint

/** A főképernyő listája. Az adatbázist nem éri el, az eseményeket az Activity-nek jelzi. */
class ListaAdapter(
    private val onMegnyitas: (ListaOsszesites) -> Unit,
    private val onSzerkesztes: (ListaOsszesites) -> Unit
) : ListAdapter<ListaOsszesites, ListaAdapter.ViewHolder>(Osszehasonlito) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        RowListaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val elem = getItem(position)
        val b = holder.binding
        val ctx = b.root.context
        val lista = elem.lista

        b.tvNev.text = lista.nev
        b.tvBoltDatum.text = if (lista.bolt.isBlank()) lista.letrehozva.datum()
        else ctx.getString(R.string.bolt_datum, lista.bolt, lista.letrehozva.datum())

        b.tvAllapot.text = ctx.getString(R.string.megvett_allapot, elem.megvettDb, elem.tetelDb)
        b.progress.max = maxOf(elem.tetelDb, 1)
        b.progress.progress = elem.megvettDb

        b.tvOsszeg.text = if (lista.keret > 0)
            ctx.getString(R.string.osszeg_keret, elem.osszeg.forint(), lista.keret.forint())
        else elem.osszeg.forint()

        b.tvFigyelmeztetes.isVisible = elem.tullepve
        if (elem.tullepve) {
            b.tvFigyelmeztetes.text =
                ctx.getString(R.string.keret_tullepve, (elem.osszeg - lista.keret).forint())
        }
        b.root.setCardBackgroundColor(
            ContextCompat.getColor(ctx, if (elem.tullepve) R.color.kartya_tullepes else R.color.kartya)
        )

        b.root.setOnClickListener { onMegnyitas(elem) }
        b.btnSzerkesztes.setOnClickListener { onSzerkesztes(elem) }
    }

    class ViewHolder(val binding: RowListaBinding) : RecyclerView.ViewHolder(binding.root)

    private object Osszehasonlito : DiffUtil.ItemCallback<ListaOsszesites>() {
        override fun areItemsTheSame(a: ListaOsszesites, b: ListaOsszesites) = a.lista.id == b.lista.id
        override fun areContentsTheSame(a: ListaOsszesites, b: ListaOsszesites) = a == b
    }
}

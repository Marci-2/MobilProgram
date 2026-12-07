package hu.beadando.bevasarlo.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hu.beadando.bevasarlo.R
import hu.beadando.bevasarlo.data.Tetel
import hu.beadando.bevasarlo.databinding.RowTetelBinding
import hu.beadando.bevasarlo.util.forint

/** Egy lista tételei. A "megvéve" jelölő változását és a koppintást az Activity-nek jelzi. */
class TetelAdapter(
    private val onSzerkesztes: (Tetel) -> Unit,
    private val onMegveve: (Tetel, Boolean) -> Unit
) : ListAdapter<Tetel, TetelAdapter.ViewHolder>(Osszehasonlito) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        RowTetelBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tetel = getItem(position)
        val b = holder.binding
        val ctx = b.root.context

        b.tvNev.text = tetel.nev
        b.tvNev.paintFlags = if (tetel.megveve) b.tvNev.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else b.tvNev.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        b.root.alpha = if (tetel.megveve) 0.6f else 1f

        b.tvReszletek.text = ctx.getString(
            R.string.tetel_reszletek, tetel.mennyiseg, tetel.egysegar.forint(), ctx.getString(tetel.kategoria.felirat)
        )
        b.tvOsszar.text = tetel.osszar.forint()

        // Előbb leválasztjuk a figyelőt, hogy a beállítás ne indítson mentést
        b.cbMegveve.setOnCheckedChangeListener(null)
        b.cbMegveve.isChecked = tetel.megveve
        b.cbMegveve.setOnCheckedChangeListener { _, bejelolve -> onMegveve(tetel, bejelolve) }

        b.root.setOnClickListener { onSzerkesztes(tetel) }
    }

    class ViewHolder(val binding: RowTetelBinding) : RecyclerView.ViewHolder(binding.root)

    private object Osszehasonlito : DiffUtil.ItemCallback<Tetel>() {
        override fun areItemsTheSame(a: Tetel, b: Tetel) = a.id == b.id
        override fun areContentsTheSame(a: Tetel, b: Tetel) = a == b
    }
}

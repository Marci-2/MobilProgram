package hu.beadando.bevasarlo.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.beadando.bevasarlo.R
import hu.beadando.bevasarlo.data.Kategoria
import hu.beadando.bevasarlo.data.Tetel
import hu.beadando.bevasarlo.databinding.DialogTetelBinding

/** Új tétel felvétele vagy meglévő szerkesztése; az eredményt Fragment Result API-val adja vissza. */
class TetelDialog : DialogFragment() {

    private lateinit var binding: DialogTetelBinding
    private var szerkesztett: Tetel? = null
    private var listaId: Long = 0

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        listaId = args.getLong(ARG_LISTA_ID)
        szerkesztett = BundleCompat.getSerializable(args, ARG_TETEL, Tetel::class.java)
        binding = DialogTetelBinding.inflate(layoutInflater)

        binding.spKategoria.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            Kategoria.entries.map { getString(it.felirat) }
        )

        if (savedInstanceState == null) {
            val t = szerkesztett
            if (t != null) {
                binding.etNev.setText(t.nev)
                binding.etMennyiseg.setText(t.mennyiseg.toString())
                binding.etEgysegar.setText(t.egysegar.toString())
                binding.spKategoria.setSelection(t.kategoria.ordinal)
                binding.cbMegveve.isChecked = t.megveve
            } else {
                binding.etMennyiseg.setText("1")
            }
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (szerkesztett == null) R.string.uj_tetel else R.string.tetel_szerkesztese)
            .setView(binding.root)
            .setPositiveButton(R.string.mentes, null)
            .setNegativeButton(R.string.megse, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (ervenyes()) {
                parentFragmentManager.setFragmentResult(EREDMENY, bundleOf(KULCS_TETEL to osszeallit()))
                dismiss()
            }
        }
    }

    private fun ervenyes(): Boolean {
        val nevUres = binding.etNev.text.isNullOrBlank()
        binding.tilNev.error = if (nevUres) getString(R.string.hiba_kotelezo) else null

        val mennyiseg = binding.etMennyiseg.text.toString().toIntOrNull()
        val rosszMennyiseg = mennyiseg == null || mennyiseg < 1
        binding.tilMennyiseg.error = if (rosszMennyiseg) getString(R.string.hiba_mennyiseg) else null

        return !nevUres && !rosszMennyiseg
    }

    private fun osszeallit(): Tetel {
        val nev = binding.etNev.text.toString().trim()
        val mennyiseg = binding.etMennyiseg.text.toString().toInt()
        val egysegar = binding.etEgysegar.text.toString().toIntOrNull() ?: 0
        val kategoria = Kategoria.entries[binding.spKategoria.selectedItemPosition]
        val megveve = binding.cbMegveve.isChecked

        return szerkesztett?.copy(
            nev = nev, mennyiseg = mennyiseg, egysegar = egysegar, kategoria = kategoria, megveve = megveve
        ) ?: Tetel(
            listaId = listaId, nev = nev, mennyiseg = mennyiseg, egysegar = egysegar,
            kategoria = kategoria, megveve = megveve
        )
    }

    companion object {
        const val TAG = "TetelDialog"
        const val EREDMENY = "tetel_eredmeny"
        const val KULCS_TETEL = "tetel"
        private const val ARG_TETEL = "arg_tetel"
        private const val ARG_LISTA_ID = "arg_lista_id"

        /** tetel == null: új tétel a megadott listába, egyébként szerkesztés */
        fun peldany(listaId: Long, tetel: Tetel?) = TetelDialog().apply {
            arguments = bundleOf(ARG_LISTA_ID to listaId, ARG_TETEL to tetel)
        }
    }
}

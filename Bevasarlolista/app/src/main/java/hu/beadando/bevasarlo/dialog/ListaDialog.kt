package hu.beadando.bevasarlo.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.beadando.bevasarlo.R
import hu.beadando.bevasarlo.data.Lista
import hu.beadando.bevasarlo.databinding.DialogListaBinding

/**
 * Új lista felvétele vagy meglévő szerkesztése.
 * Az eredményt Fragment Result API-val adja vissza; a mentést az Activity végzi.
 */
class ListaDialog : DialogFragment() {

    private lateinit var binding: DialogListaBinding
    private var szerkesztett: Lista? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        szerkesztett = BundleCompat.getSerializable(requireArguments(), ARG_LISTA, Lista::class.java)
        binding = DialogListaBinding.inflate(layoutInflater)

        if (savedInstanceState == null) {
            szerkesztett?.let {
                binding.etNev.setText(it.nev)
                binding.etBolt.setText(it.bolt)
                if (it.keret > 0) binding.etKeret.setText(it.keret.toString())
            }
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (szerkesztett == null) R.string.uj_lista else R.string.lista_szerkesztese)
            .setView(binding.root)
            .setPositiveButton(R.string.mentes, null) // a kattintást onStart-ban kezeljük a validálás miatt
            .setNegativeButton(R.string.megse, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (ervenyes()) {
                parentFragmentManager.setFragmentResult(EREDMENY, bundleOf(KULCS_LISTA to osszeallit()))
                dismiss()
            }
        }
    }

    private fun ervenyes(): Boolean {
        val nevUres = binding.etNev.text.isNullOrBlank()
        binding.tilNev.error = if (nevUres) getString(R.string.hiba_kotelezo) else null
        return !nevUres
    }

    private fun osszeallit(): Lista {
        val nev = binding.etNev.text.toString().trim()
        val bolt = binding.etBolt.text.toString().trim()
        val keret = binding.etKeret.text.toString().toIntOrNull() ?: 0
        return szerkesztett?.copy(nev = nev, bolt = bolt, keret = keret)
            ?: Lista(nev = nev, bolt = bolt, keret = keret)
    }

    companion object {
        const val TAG = "ListaDialog"
        const val EREDMENY = "lista_eredmeny"
        const val KULCS_LISTA = "lista"
        private const val ARG_LISTA = "arg_lista"

        /** lista == null: új lista, egyébként szerkesztés */
        fun peldany(lista: Lista?) = ListaDialog().apply {
            arguments = bundleOf(ARG_LISTA to lista)
        }
    }
}

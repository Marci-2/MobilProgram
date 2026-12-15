package hu.assignment.shopping.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.assignment.shopping.R
import hu.assignment.shopping.data.ShoppingList
import hu.assignment.shopping.databinding.DialogListBinding


class ShoppingListDialog : DialogFragment() {

    private lateinit var binding: DialogListBinding
    private var edited: ShoppingList? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        edited = BundleCompat.getSerializable(requireArguments(), ARG_LIST, ShoppingList::class.java)
        binding = DialogListBinding.inflate(layoutInflater)

        if (savedInstanceState == null) {
            edited?.let {
                binding.etName.setText(it.name)
                binding.etStore.setText(it.store)
                if (it.budget > 0) binding.etBudget.setText(it.budget.toString())
            }
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (edited == null) R.string.new_list else R.string.edit_list)
            .setView(binding.root)
            .setPositiveButton(R.string.save, null) // a kattintást onStart-ban kezeljük a validálás miatt
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (isValid()) {
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf(KEY_LIST to buildResult()))
                dismiss()
            }
        }
    }

    private fun isValid(): Boolean {
        val nameEmpty = binding.etName.text.isNullOrBlank()
        binding.tilName.error = if (nameEmpty) getString(R.string.error_required) else null
        return !nameEmpty
    }

    private fun buildResult(): ShoppingList {
        val name = binding.etName.text.toString().trim()
        val store = binding.etStore.text.toString().trim()
        val budget = binding.etBudget.text.toString().toIntOrNull() ?: 0
        return edited?.copy(name = name, store = store, budget = budget)
            ?: ShoppingList(name = name, store = store, budget = budget)
    }

    companion object {
        const val TAG = "ShoppingListDialog"
        const val RESULT_KEY = "list_result"
        const val KEY_LIST = "list"
        private const val ARG_LIST = "arg_list"

        fun newInstance(list: ShoppingList?) = ShoppingListDialog().apply {
            arguments = bundleOf(ARG_LIST to list)
        }
    }
}

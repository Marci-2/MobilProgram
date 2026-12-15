package hu.assignment.shopping.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.assignment.shopping.R
import hu.assignment.shopping.data.Category
import hu.assignment.shopping.data.Item
import hu.assignment.shopping.databinding.DialogItemBinding

class ItemDialog : DialogFragment() {

    private lateinit var binding: DialogItemBinding
    private var edited: Item? = null
    private var listId: Long = 0

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        listId = args.getLong(ARG_LIST_ID)
        edited = BundleCompat.getSerializable(args, ARG_ITEM, Item::class.java)
        binding = DialogItemBinding.inflate(layoutInflater)

        binding.spCategory.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            Category.entries.map { getString(it.label) }
        )

        if (savedInstanceState == null) {
            val t = edited
            if (t != null) {
                binding.etName.setText(t.name)
                binding.etQuantity.setText(t.quantity.toString())
                binding.etUnitPrice.setText(t.unitPrice.toString())
                binding.spCategory.setSelection(t.category.ordinal)
                binding.cbPurchased.isChecked = t.purchased
            } else {
                binding.etQuantity.setText("1")
            }
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (edited == null) R.string.new_item else R.string.edit_item)
            .setView(binding.root)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (isValid()) {
                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf(KEY_ITEM to buildResult()))
                dismiss()
            }
        }
    }

    private fun isValid(): Boolean {
        val nameEmpty = binding.etName.text.isNullOrBlank()
        binding.tilName.error = if (nameEmpty) getString(R.string.error_required) else null

        val quantity = binding.etQuantity.text.toString().toIntOrNull()
        val invalidQuantity = quantity == null || quantity < 1
        binding.tilQuantity.error = if (invalidQuantity) getString(R.string.error_quantity) else null

        return !nameEmpty && !invalidQuantity
    }

    private fun buildResult(): Item {
        val name = binding.etName.text.toString().trim()
        val quantity = binding.etQuantity.text.toString().toInt()
        val unitPrice = binding.etUnitPrice.text.toString().toIntOrNull() ?: 0
        val category = Category.entries[binding.spCategory.selectedItemPosition]
        val purchased = binding.cbPurchased.isChecked

        return edited?.copy(
            name = name, quantity = quantity, unitPrice = unitPrice, category = category, purchased = purchased
        ) ?: Item(
            listId = listId, name = name, quantity = quantity, unitPrice = unitPrice,
            category = category, purchased = purchased
        )
    }

    companion object {
        const val TAG = "ItemDialog"
        const val RESULT_KEY = "item_result"
        const val KEY_ITEM = "item"
        private const val ARG_ITEM = "arg_item"
        private const val ARG_LIST_ID = "arg_list_id"
        fun newInstance(listId: Long, item: Item?) = ItemDialog().apply {
            arguments = bundleOf(ARG_LIST_ID to listId, ARG_ITEM to item)
        }
    }
}

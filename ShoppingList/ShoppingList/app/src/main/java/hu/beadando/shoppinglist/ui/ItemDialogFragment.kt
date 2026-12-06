package hu.beadando.shoppinglist.ui

import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import hu.beadando.shoppinglist.R
import hu.beadando.shoppinglist.data.ShoppingItem
import hu.beadando.shoppinglist.databinding.DialogItemBinding

/** Közös dialógus új elem felvitelére és meglévő elem módosítására. */
class ItemDialogFragment : DialogFragment() {

    interface Listener {
        fun onItemCreated(item: ShoppingItem)
        fun onItemUpdated(item: ShoppingItem)
    }

    private lateinit var binding: DialogItemBinding
    private var editedItem: ShoppingItem? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        @Suppress("DEPRECATION")
        editedItem = arguments?.getSerializable(ARG_ITEM) as? ShoppingItem

        binding = DialogItemBinding.inflate(layoutInflater)
        binding.spCategory.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.categories)
        )

        editedItem?.let {
            binding.etName.setText(it.name)
            binding.etDescription.setText(it.description)
            binding.etPrice.setText(it.price.toString())
            binding.spCategory.setSelection(it.category)
            binding.cbBought.isChecked = it.bought
        }

        val title = if (editedItem == null) R.string.new_item else R.string.edit_item
        return AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(binding.root)
            .setPositiveButton(R.string.save, null) // a kattintást onStart-ban kezeljük (validálás miatt)
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (binding.etName.text.isNullOrBlank()) {
                binding.etName.error = getString(R.string.error_empty_name)
                return@setOnClickListener
            }
            save()
            dismiss()
        }
    }

    private fun save() {
        val listener = activity as? Listener ?: return
        val name = binding.etName.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val price = binding.etPrice.text.toString().toIntOrNull() ?: 0
        val category = binding.spCategory.selectedItemPosition
        val bought = binding.cbBought.isChecked

        val old = editedItem
        if (old == null) {
            listener.onItemCreated(ShoppingItem(name = name, description = description,
                category = category, price = price, bought = bought))
        } else {
            listener.onItemUpdated(old.copy(name = name, description = description,
                category = category, price = price, bought = bought))
        }
    }

    companion object {
        const val TAG = "ItemDialogFragment"
        private const val ARG_ITEM = "item"

        fun newInstance(item: ShoppingItem? = null) = ItemDialogFragment().apply {
            arguments = Bundle().apply { item?.let { putSerializable(ARG_ITEM, it) } }
        }
    }
}

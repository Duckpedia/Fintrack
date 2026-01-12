package com.example.fintrack.ui.stats

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fintrack.R
import com.example.fintrack.data.Category
import com.example.fintrack.data.CategoryRepository
import com.example.fintrack.data.TransactionType
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText

class CategoryEditorFragment : Fragment(R.layout.fragment_category_editor) {

    private lateinit var rv: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rv = view.findViewById(R.id.rvCategories)
        
        view.findViewById<MaterialButton>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val btnAdd = view.findViewById<MaterialButton>(R.id.btnAddCategory)
        btnAdd.setOnClickListener {
            if (CategoryRepository.categories.size >= 10) {
                Toast.makeText(requireContext(), "Maximum 10 categories allowed", Toast.LENGTH_SHORT).show()
            } else {
                showAddDialog()
            }
        }

        setupList()
    }

    private fun setupList() {
        rv.layoutManager = LinearLayoutManager(context)
        rv.adapter = EditorAdapter(CategoryRepository.categories) { category ->
            showEditDialog(category)
        }
    }

    private fun showAddDialog() {
        val newCat = Category("", Color.parseColor("#8a50f2"), TransactionType.EXPENSE)
        val dialog = EditCategoryDialog(newCat, isNew = true) {
            setupList()
        }
        dialog.show(childFragmentManager, "addCat")
    }

    private fun showEditDialog(category: Category) {
        val dialog = EditCategoryDialog(category, isNew = false) {
            setupList()
        }
        dialog.show(childFragmentManager, "editCat")
    }

    class EditorAdapter(
        private val categories: List<Category>,
        private val onEdit: (Category) -> Unit
    ) : RecyclerView.Adapter<EditorAdapter.VH>() {
        
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val name = v.findViewById<TextView>(R.id.categoryName)
            val indicator = v.findViewById<View>(R.id.categoryColor)
            val root = v.findViewById<MaterialCardView>(R.id.rootCard)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_category_picker, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val cat = categories[position]
            holder.name.text = cat.name
            holder.indicator.backgroundTintList = ColorStateList.valueOf(cat.color)
            holder.root.layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
            holder.itemView.setOnClickListener { onEdit(cat) }
        }

        override fun getItemCount() = categories.size
    }
}

class EditCategoryDialog(
    private val category: Category,
    private val isNew: Boolean,
    private val onSaved: () -> Unit
) : DialogFragment() {

    private var selectedColor: Int = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val view = inflater.inflate(R.layout.dialog_edit_category, container, false)
        
        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etBudget = view.findViewById<TextInputEditText>(R.id.etBudget)
        val typeToggle = view.findViewById<MaterialButtonToggleGroup>(R.id.typeToggle)
        val colorPicker = view.findViewById<ColorPickerView>(R.id.colorPicker)
        val preview = view.findViewById<View>(R.id.selectedColorPreview)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSave)
        val title = view.findViewById<TextView>(R.id.dialogTitle)
        val deletePlaceholder = view.findViewById<View>(R.id.btnDeletePlaceholder)

        if (!isNew && category.name != "Income" && category.name != "Expenses" && category.name != "Subs") {
            val btnDelete = MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                id = View.generateViewId()
                text = "Delete"
                setTextColor(Color.parseColor("#FF1744"))
                strokeColor = ColorStateList.valueOf(Color.parseColor("#FF1744"))
                setOnClickListener {
                    showDeleteConfirmation()
                }
            }
            val layout = view as ViewGroup
            val params = ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.topToTop = deletePlaceholder.id
            params.endToEnd = deletePlaceholder.id
            params.bottomToBottom = deletePlaceholder.id
            layout.addView(btnDelete, params)
        }

        title.text = if (isNew) "Add Category" else "Category Settings"
        etName.setText(category.name)
        etBudget.setText(if (category.budget > 0) String.format("%.2f", category.budget) else "")
        selectedColor = category.color
        preview.backgroundTintList = ColorStateList.valueOf(selectedColor)
        
        typeToggle.check(if (category.defaultType == TransactionType.INCOME) R.id.btnIncome else R.id.btnExpense)

        colorPicker.setOnColorSelectedListener { color ->
            selectedColor = color
            preview.backgroundTintList = ColorStateList.valueOf(color)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val budgetValue = etBudget.text.toString().toDoubleOrNull() ?: 0.0
            
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val type = if (typeToggle.checkedButtonId == R.id.btnIncome) TransactionType.INCOME else TransactionType.EXPENSE

            if (isNew) {
                CategoryRepository.addCategory(Category(name, selectedColor, type, budgetValue))
            } else {
                val index = CategoryRepository.categories.indexOfFirst { it.name == category.name }
                if (index != -1) {
                    CategoryRepository.categories[index] = category.copy(
                        name = name,
                        color = selectedColor,
                        defaultType = type,
                        budget = budgetValue
                    )
                }
            }
            onSaved()
            dismiss()
        }

        return view
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Category?")
            .setMessage("All transactions in this category will be deleted. Please switch them to other categories first if you want to keep them.")
            .setPositiveButton("Delete") { _, _ ->
                CategoryRepository.deleteCategory(category.name)
                onSaved()
                dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

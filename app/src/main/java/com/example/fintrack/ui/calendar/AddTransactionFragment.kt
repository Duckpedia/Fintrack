package com.example.fintrack.ui.calendar

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fintrack.R
import com.example.fintrack.data.*
import com.example.fintrack.ui.stats.CategoryEditorFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import java.time.LocalDate

class AddTransactionFragment : Fragment(R.layout.fragment_add_transaction) {

    private lateinit var date: LocalDate
    private var editingId: Long? = null
    private var selectedCategory: Category? = null
    private lateinit var typeToggle: MaterialButtonToggleGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        date = LocalDate.ofEpochDay(requireArguments().getLong("date", LocalDate.now().toEpochDay()))
        if (requireArguments().containsKey("editingId")) {
            editingId = requireArguments().getLong("editingId")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etAmount = view.findViewById<TextInputEditText>(R.id.etAmount)
        val repeatToggle = view.findViewById<MaterialButtonToggleGroup>(R.id.repeatToggle)
        typeToggle = view.findViewById(R.id.typeToggle)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSave)
        val btnBack = view.findViewById<MaterialButton>(R.id.btnBack)
        val btnDelete = view.findViewById<MaterialButton>(R.id.btnDelete)
        val btnManage = view.findViewById<MaterialButton>(R.id.btnManageCategories)
        val rvCategories = view.findViewById<RecyclerView>(R.id.categoryList)

        btnBack.setOnClickListener { parentFragmentManager.popBackStack() }
        
        btnManage.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, CategoryEditorFragment())
                .addToBackStack(null)
                .commit()
        }

        btnDelete.setOnClickListener {
            editingId?.let { TransactionRepository.delete(it) }
            parentFragmentManager.popBackStack()
        }

        rvCategories.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val adapter = CategoryAdapter(CategoryRepository.categories) { category ->
            selectedCategory = category
            category.defaultType?.let { type ->
                typeToggle.check(if (type == TransactionType.INCOME) R.id.btnIncome else R.id.btnExpense)
            }
        }
        rvCategories.adapter = adapter

        // Fill data if editing
        editingId?.let { id ->
            TransactionRepository.getById(id)?.let { trans ->
                etTitle.setText(trans.title)
                etAmount.setText(trans.amount.toString().replace("-", ""))
                typeToggle.check(if (trans.type == TransactionType.INCOME) R.id.btnIncome else R.id.btnExpense)
                repeatToggle.check(when(trans.repeatType) {
                    RepeatType.DAILY -> R.id.btnDaily
                    RepeatType.WEEKLY -> R.id.btnWeekly
                    RepeatType.MONTHLY -> R.id.btnMonthly
                    else -> R.id.btnNone
                })
                selectedCategory = CategoryRepository.categories.find { it.name == trans.categoryName }
                adapter.setSelected(trans.categoryName)
                btnSave.text = "Update Transaction"
                btnDelete.visibility = View.VISIBLE
            }
        }

        btnSave.setOnClickListener {
            val category = selectedCategory
            if (category == null) {
                Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val title = etTitle.text?.toString() ?: "Untitled"
            val amountStr = etAmount.text?.toString() ?: "0"
            val amountDouble = amountStr.toDoubleOrNull() ?: 0.0

            if (amountDouble == 0.0) {
                Toast.makeText(requireContext(), "Amount cannot be zero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var amount = amountDouble

            val selectedType = if (typeToggle.checkedButtonId == R.id.btnIncome) TransactionType.INCOME else TransactionType.EXPENSE
            if (selectedType == TransactionType.EXPENSE && amount > 0) amount = -amount
            else if (selectedType == TransactionType.INCOME && amount < 0) amount = -amount

            val repeatType = when (repeatToggle.checkedButtonId) {
                R.id.btnDaily -> RepeatType.DAILY
                R.id.btnWeekly -> RepeatType.WEEKLY
                R.id.btnMonthly -> RepeatType.MONTHLY
                else -> RepeatType.NONE
            }

            val transaction = Transaction(
                id = editingId ?: System.currentTimeMillis(),
                title = title,
                amount = amount,
                date = date,
                categoryName = category.name,
                type = selectedType,
                repeatType = repeatType
            )

            if (editingId != null) TransactionRepository.update(transaction)
            else TransactionRepository.add(transaction)
            
            parentFragmentManager.popBackStack()
        }
    }

    class CategoryAdapter(
        private val categories: List<Category>,
        private val onSelected: (Category) -> Unit
    ) : RecyclerView.Adapter<CategoryAdapter.VH>() {
        
        private var selectedPos = -1

        fun setSelected(name: String) {
            selectedPos = categories.indexOfFirst { it.name == name }
            notifyDataSetChanged()
        }

        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val card = v.findViewById<MaterialCardView>(R.id.rootCard)
            val name = v.findViewById<TextView>(R.id.categoryName)
            val indicator = v.findViewById<View>(R.id.categoryColor)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_category_picker, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val cat = categories[position]
            holder.name.text = cat.name
            holder.indicator.backgroundTintList = ColorStateList.valueOf(cat.color)
            
            val isSelected = position == selectedPos
            holder.card.setCardBackgroundColor(if (isSelected) Color.parseColor("#448a50f2") else Color.parseColor("#2A2A2A"))
            holder.card.strokeWidth = if (isSelected) 4 else 0
            holder.card.strokeColor = Color.parseColor("#8a50f2")

            holder.itemView.setOnClickListener {
                val currentPos = holder.adapterPosition
                if (currentPos != RecyclerView.NO_POSITION) {
                    val prevPos = selectedPos
                    selectedPos = currentPos
                    onSelected(cat)
                    notifyItemChanged(prevPos)
                    notifyItemChanged(selectedPos)
                }
            }
        }

        override fun getItemCount() = categories.size
    }

    companion object {
        fun newInstance(date: LocalDate, editingId: Long? = null): AddTransactionFragment {
            return AddTransactionFragment().apply {
                arguments = Bundle().apply {
                    putLong("date", date.toEpochDay())
                    if (editingId != null) putLong("editingId", editingId)
                }
            }
        }
    }
}

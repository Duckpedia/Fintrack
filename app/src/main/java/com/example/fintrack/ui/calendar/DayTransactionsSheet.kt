package com.example.fintrack.ui.calendar

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.fintrack.R
import com.example.fintrack.data.TransactionRepository
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.prolificinteractive.materialcalendarview.CalendarDay
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

class DayTransactionsSheet : BottomSheetDialogFragment() {

    private lateinit var date: LocalDate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        date = LocalDate.ofEpochDay(requireArguments().getLong("date"))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.bottomsheet_day_transactions, container, false)

        val dateText = view.findViewById<TextView>(R.id.dateText)
        val list = view.findViewById<LinearLayout>(R.id.listContainer)
        val btnAdd = view.findViewById<FloatingActionButton>(R.id.btnAdd)
        val tvEstimate = view.findViewById<TextView>(R.id.tvEstimatedBalance)

        dateText.text = "${date.dayOfMonth} ${date.month.name.lowercase().replaceFirstChar { it.uppercase() }}"

        val estimate = TransactionRepository.estimateBalanceFor(date)
        tvEstimate.text = String.format("%.2f €", estimate)

        loadTransactions(list)

        btnAdd.setOnClickListener {
            val fragment = AddTransactionFragment.newInstance(date)
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit()
            dismiss()
        }

        return view
    }

    private fun loadTransactions(list: LinearLayout) {
        list.removeAllViews()
        val transactions = TransactionRepository.forDate(date)

        if (transactions.isEmpty()) {
            val empty = TextView(requireContext()).apply {
                text = "No one-time transactions for today"
                setTextColor(android.graphics.Color.GRAY)
                setPadding(0, 40, 0, 0)
                gravity = android.view.Gravity.CENTER
            }
            list.addView(empty)
        } else {
            val inflater = LayoutInflater.from(requireContext())
            transactions.forEach { trans ->
                val item = inflater.inflate(R.layout.item_transaction, list, false)
                item.findViewById<View>(R.id.typeColor).backgroundTintList = ColorStateList.valueOf(trans.category.color)
                item.findViewById<TextView>(R.id.titleText).text = trans.title
                item.findViewById<TextView>(R.id.amountText).text = String.format("%s%.2f €", if (trans.amount > 0) "+" else "", trans.amount)
                
                val dt = item.findViewById<TextView>(R.id.dateText)
                dt.text = String.format("%d %s", trans.date.dayOfMonth, trans.date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                
                if (trans.isRepeating) {
                    item.findViewById<TextView>(R.id.repeatText).visibility = View.VISIBLE
                }

                item.setOnClickListener {
                    val fragment = AddTransactionFragment.newInstance(trans.date, trans.id)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.container, fragment)
                        .addToBackStack(null)
                        .commit()
                    dismiss()
                }
                list.addView(item)
            }
        }
    }

    companion object {
        fun newInstance(day: CalendarDay): DayTransactionsSheet {
            return DayTransactionsSheet().apply {
                arguments = Bundle().apply {
                    putLong("date", day.date.toEpochDay())
                }
            }
        }
    }
}

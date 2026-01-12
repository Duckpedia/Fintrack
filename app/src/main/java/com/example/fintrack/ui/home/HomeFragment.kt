package com.example.fintrack.ui.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.fintrack.R
import com.example.fintrack.data.TransactionRepository
import com.example.fintrack.data.TransactionType
import com.example.fintrack.ui.calendar.AddTransactionFragment
import com.google.android.material.card.MaterialCardView
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var tvBalance: TextView
    private lateinit var recentList: LinearLayout
    private lateinit var tvNextBigPayment: TextView
    private lateinit var btnViewAll: ImageButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvBalance = view.findViewById(R.id.tvBalance)
        recentList = view.findViewById(R.id.recentList)
        tvNextBigPayment = view.findViewById(R.id.tvNextBigPayment)
        btnViewAll = view.findViewById(R.id.btnViewAll)
        
        btnViewAll.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, AllTransactionsFragment())
                .addToBackStack(null)
                .commit()
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val today = LocalDate.now()
        val allTransactions = TransactionRepository.all()

        val currentBalance = TransactionRepository.estimateBalanceFor(today)
        tvBalance.text = String.format("%.2f €", currentBalance)

        val nextMonth = today.plusDays(30)
        val upcomingExpenses = TransactionRepository.forRange(today.plusDays(1), nextMonth)
            .filter { it.type != TransactionType.INCOME }
            .sortedBy { it.date.toEpochDay() }
        
        val nextBig = upcomingExpenses.minByOrNull { it.amount }
        
        tvNextBigPayment.text = nextBig?.let { 
            val dateStr = String.format("%d %s", it.date.dayOfMonth, it.date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
            "${it.title} (${String.format("%.2f", it.amount)}€) : $dateStr"
        } ?: "None soon"

        recentList.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        
        val pastTransactions = TransactionRepository.forRange(today.minusMonths(3), today)
            .sortedByDescending { it.date.toEpochDay() }
            .take(4)
        
        var currentHeaderDate: LocalDate? = null

        pastTransactions.forEach { trans ->
            if (currentHeaderDate != trans.date) {
                val header = TextView(requireContext()).apply {
                    val dateStr = when (trans.date) {
                        today -> "Today"
                        today.minusDays(1) -> "Yesterday"
                        else -> String.format("%d %s", trans.date.dayOfMonth, trans.date.month.getDisplayName(TextStyle.FULL, Locale.getDefault()))
                    }
                    text = dateStr
                    setTextColor(Color.parseColor("#88FFFFFF"))
                    setPadding(0, 32, 0, 8)
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                }
                recentList.addView(header)
                currentHeaderDate = trans.date
            }

            val item = inflater.inflate(R.layout.item_transaction, recentList, false)
            setupTransactionItem(item, trans)
            recentList.addView(item)
        }
    }

    private fun setupTransactionItem(view: View, trans: com.example.fintrack.data.Transaction) {
        view.findViewById<View>(R.id.typeColor).backgroundTintList = ColorStateList.valueOf(trans.category.color)
        view.findViewById<TextView>(R.id.titleText).text = trans.title
        view.findViewById<TextView>(R.id.amountText).text = String.format("%s%.2f €", if (trans.amount > 0) "+" else "", trans.amount)
        
        val dateText = view.findViewById<TextView>(R.id.dateText)
        dateText.text = trans.categoryName
        
        if (trans.isRepeating) {
            view.findViewById<TextView>(R.id.repeatText).visibility = View.VISIBLE
        }

        view.setOnClickListener {
            val fragment = AddTransactionFragment.newInstance(trans.date, trans.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }
}

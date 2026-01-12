package com.example.fintrack.ui.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.fintrack.R
import com.example.fintrack.data.TransactionRepository
import com.example.fintrack.data.TransactionType
import com.example.fintrack.ui.calendar.AddTransactionFragment
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

class UpcomingFragment : Fragment(R.layout.fragment_upcoming) {

    private lateinit var container: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        container = view.findViewById(R.id.upcomingContainer)
        
        val tvHeader = view.findViewById<TextView>(R.id.insightHeader)
        val tvInsight = view.findViewById<TextView>(R.id.tvInsightText)
        val btnDetails = view.findViewById<MaterialButton>(R.id.btnViewComparison)
        
        // Finalized "Everything looks okay" status
        tvHeader.text = "Be careful"
        tvInsight.text = "Your subscriptions have gone up since the last month."

        btnDetails.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, SubscriptionComparisonFragment())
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
        container.removeAllViews()
        val today = LocalDate.now()
        val nextYear = today.plusYears(1)
        
        val upcoming = TransactionRepository.forRange(today.plusDays(1), nextYear)
            .filter { it.type != TransactionType.INCOME }
            .sortedBy { it.date.toEpochDay() }

        val groupedByMonth = upcoming.groupBy { it.date.month to it.date.year }
        val inflater = LayoutInflater.from(requireContext())

        groupedByMonth.forEach { (monthYear, transList) ->
            // Add Month Header
            val header = TextView(requireContext()).apply {
                val monthName = monthYear.first.getDisplayName(TextStyle.FULL, Locale.getDefault())
                text = "$monthName ${monthYear.second}"
                setTextColor(Color.parseColor("#88FFFFFF"))
                setPadding(0, 48, 0, 16)
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
            }
            container.addView(header)

            transList.forEach { trans ->
                val item = inflater.inflate(R.layout.item_transaction, container, false)
                
                item.findViewById<View>(R.id.typeColor).backgroundTintList = ColorStateList.valueOf(trans.category.color)
                item.findViewById<TextView>(R.id.titleText).text = trans.title
                item.findViewById<TextView>(R.id.amountText).text = String.format("%.2f €", Math.abs(trans.amount))
                
                val dateText = item.findViewById<TextView>(R.id.dateText)
                dateText.text = String.format("%d %s", trans.date.dayOfMonth, trans.date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                
                if (trans.isRepeating) {
                    item.findViewById<TextView>(R.id.repeatText).visibility = View.VISIBLE
                }

                item.setOnClickListener {
                    val fragment = AddTransactionFragment.newInstance(trans.date, trans.id)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.container, fragment)
                        .addToBackStack(null)
                        .commit()
                }
                container.addView(item)
            }
        }
    }
}

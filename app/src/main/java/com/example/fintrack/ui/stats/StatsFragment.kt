package com.example.fintrack.ui.stats

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.fintrack.R
import com.example.fintrack.data.CategoryRepository
import com.example.fintrack.data.TransactionRepository
import com.example.fintrack.data.TransactionType
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.*
import java.time.DayOfWeek

class StatsFragment : Fragment(R.layout.fragment_stats) {

    private lateinit var categoryContainer: LinearLayout
    private lateinit var pieChart: SimplePieChart
    private lateinit var tvTotal: TextView
    private lateinit var tvRange: TextView
    private lateinit var rangeToggle: MaterialButtonToggleGroup
    private lateinit var typeToggle: MaterialButtonToggleGroup
    
    private var displayedDate: LocalDate = LocalDate.now()
    private var currentMode: Mode = Mode.MONTH
    private var currentViewType: TransactionType = TransactionType.EXPENSE

    enum class Mode { DAY, WEEK, MONTH }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        categoryContainer = view.findViewById(R.id.categoryContainer)
        pieChart = view.findViewById(R.id.pieChart)
        tvTotal = view.findViewById(R.id.tvTotal)
        tvRange = view.findViewById(R.id.tvCurrentRange)
        rangeToggle = view.findViewById(R.id.rangeToggle)
        typeToggle = view.findViewById(R.id.typeToggle)
        
        typeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                currentViewType = if (checkedId == R.id.btnIncomeStats) TransactionType.INCOME else TransactionType.EXPENSE
                updateUI()
            }
        }

        rangeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                currentMode = when (checkedId) {
                    R.id.btnDay -> Mode.DAY
                    R.id.btnWeek -> Mode.WEEK
                    else -> Mode.MONTH
                }
                updateUI()
            }
        }

        view.findViewById<ImageButton>(R.id.btnPrev).setOnClickListener {
            displayedDate = when (currentMode) {
                Mode.DAY -> displayedDate.minusDays(1)
                Mode.WEEK -> displayedDate.minusWeeks(1)
                Mode.MONTH -> displayedDate.minusMonths(1)
            }
            updateUI()
        }
        
        view.findViewById<ImageButton>(R.id.btnNext).setOnClickListener {
            displayedDate = when (currentMode) {
                Mode.DAY -> displayedDate.plusDays(1)
                Mode.WEEK -> displayedDate.plusWeeks(1)
                Mode.MONTH -> displayedDate.plusMonths(1)
            }
            updateUI()
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val start: LocalDate
        val end: LocalDate

        when (currentMode) {
            Mode.DAY -> {
                start = displayedDate
                end = displayedDate
                tvRange.text = String.format("%d %s", displayedDate.dayOfMonth, displayedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
            }
            Mode.WEEK -> {
                start = displayedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                end = start.plusDays(6)
                tvRange.text = String.format("%d - %d %s", start.dayOfMonth, end.dayOfMonth, end.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
            }
            Mode.MONTH -> {
                start = displayedDate.with(TemporalAdjusters.firstDayOfMonth())
                end = displayedDate.with(TemporalAdjusters.lastDayOfMonth())
                tvRange.text = String.format("%s %d", displayedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault()), displayedDate.year)
            }
        }
        
        val transactions = TransactionRepository.forRange(start, end)
        val filtered = transactions.filter { 
            if (currentViewType == TransactionType.INCOME) it.type == TransactionType.INCOME
            else it.type == TransactionType.EXPENSE || it.type == TransactionType.SUBSCRIPTION
        }
        
        val total = Math.abs(filtered.sumOf { it.amount })
        tvTotal.text = String.format("%.2f €", total)

        if (total == 0.0) {
            pieChart.setData(emptyList())
        } else {
            val totals = filtered.groupBy { it.categoryName }
                .mapValues { Math.abs(it.value.sumOf { it.amount }) }
            
            val chartData = totals.map { (name, amount) ->
                val percentage = (amount / total).toFloat()
                val color = CategoryRepository.categories.find { it.name == name }?.color ?: Color.GRAY
                percentage to color
            }
            pieChart.setData(chartData)
        }

        categoryContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        val totalsByCategory = filtered.groupBy { it.categoryName }
            .mapValues { Math.abs(it.value.sumOf { it.amount }) }

        val relevantCategories = CategoryRepository.categories.filter { cat ->
            if (currentViewType == TransactionType.INCOME) cat.defaultType == TransactionType.INCOME
            else cat.defaultType != TransactionType.INCOME
        }

        relevantCategories.forEach { cat ->
            val spent = totalsByCategory[cat.name] ?: 0.0
            if (spent == 0.0 && currentMode != Mode.MONTH) return@forEach 

            val item = inflater.inflate(R.layout.item_category_stats, categoryContainer, false)
            item.findViewById<View>(R.id.categoryColor).backgroundTintList = ColorStateList.valueOf(cat.color)
            item.findViewById<TextView>(R.id.categoryName).text = cat.name
            item.findViewById<TextView>(R.id.categoryAmount).text = String.format("%.2f €", spent)
            
            // Budget Logic
            val progress = item.findViewById<LinearProgressIndicator>(R.id.budgetProgress)
            val budgetText = item.findViewById<TextView>(R.id.tvBudgetText)
            
            if (cat.budget > 0 && currentViewType == TransactionType.EXPENSE) {
                progress.visibility = View.VISIBLE
                budgetText.visibility = View.VISIBLE
                val percent = (spent / cat.budget * 100).toInt()
                progress.progress = percent.coerceAtMost(100)
                if (percent > 100) progress.setIndicatorColor(Color.parseColor("#FF1744"))
                budgetText.text = String.format("%.2f / %.2f € spent", spent, cat.budget)
            } else {
                progress.visibility = View.GONE
                budgetText.visibility = View.GONE
            }
            
            categoryContainer.addView(item)
        }
    }
}

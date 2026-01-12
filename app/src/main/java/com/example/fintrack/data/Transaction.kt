package com.example.fintrack.data

import android.graphics.Color
import java.time.LocalDate

enum class TransactionType {
    INCOME, EXPENSE, SUBSCRIPTION
}

enum class RepeatType {
    NONE, DAILY, WEEKLY, MONTHLY
}

data class Category(
    val name: String,
    var color: Int,
    var defaultType: TransactionType? = null,
    var budget: Double = 0.0
)

object CategoryRepository {
    val categories = mutableListOf(
        Category("Income", Color.parseColor("#B2DFDB"), TransactionType.INCOME),
        Category("Expenses", Color.parseColor("#FFCDD2"), TransactionType.EXPENSE),
        Category("Subs", Color.parseColor("#FFE0B2"), TransactionType.SUBSCRIPTION)
    )

    fun addCategory(category: Category): Boolean {
        if (categories.size < 10) {
            categories.add(category)
            return true
        }
        return false
    }

    fun deleteCategory(name: String) {
        if (name == "Income" || name == "Expenses" || name == "Subs") return
        categories.removeAll { it.name == name }
    }
}

data class Transaction(
    val id: Long,
    val title: String,
    val amount: Double,
    val date: LocalDate,
    val categoryName: String,
    val type: TransactionType,
    val repeatType: RepeatType = RepeatType.NONE
) {
    val isRepeating: Boolean get() = repeatType != RepeatType.NONE
    val category: Category get() = CategoryRepository.categories.find { it.name == categoryName } 
        ?: CategoryRepository.categories.first { it.name == "Expenses" }
}

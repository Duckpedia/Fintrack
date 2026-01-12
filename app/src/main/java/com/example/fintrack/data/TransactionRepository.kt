package com.example.fintrack.data

import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek

object TransactionRepository {

    private val transactions = mutableListOf(
        // Requested Mock Data for Comparison
        Transaction(101, "Spotify", -10.99, LocalDate.of(2024, 12, 10), "Subs", TransactionType.SUBSCRIPTION, RepeatType.MONTHLY),
        Transaction(102, "Netflix", -15.99, LocalDate.of(2025, 1, 15), "Subs", TransactionType.SUBSCRIPTION, RepeatType.MONTHLY),
        Transaction(103, "ChatGPT Pro", -20.00, LocalDate.of(2025, 1, 20), "Subs", TransactionType.SUBSCRIPTION, RepeatType.MONTHLY),
        Transaction(104, "iCloud", -2.99, LocalDate.of(2025, 1, 5), "Subs", TransactionType.SUBSCRIPTION, RepeatType.MONTHLY),
        
        Transaction(1, "Salary", 3000.0, LocalDate.now().withDayOfMonth(1), "Income", TransactionType.INCOME, RepeatType.MONTHLY),
        Transaction(3, "Rent", -1200.0, LocalDate.now().withDayOfMonth(5), "Expenses", TransactionType.EXPENSE, RepeatType.MONTHLY),
        Transaction(4, "Coffee", -5.5, LocalDate.now().minusDays(1), "Expenses", TransactionType.EXPENSE, RepeatType.NONE)
    )

    fun all(): List<Transaction> = transactions

    fun forDate(date: LocalDate): List<Transaction> {
        return transactions.filter { trans ->
            when (trans.repeatType) {
                RepeatType.NONE -> trans.date == date
                RepeatType.DAILY -> !trans.date.isAfter(date)
                RepeatType.WEEKLY -> !trans.date.isAfter(date) && trans.date.dayOfWeek == date.dayOfWeek
                RepeatType.MONTHLY -> !trans.date.isAfter(date) && trans.date.dayOfMonth == date.dayOfMonth
            }
        }
    }

    fun forRange(start: LocalDate, end: LocalDate): List<Transaction> {
        val occurrences = mutableListOf<Transaction>()
        transactions.forEach { trans ->
            if (trans.repeatType == RepeatType.NONE) {
                if (!trans.date.isBefore(start) && !trans.date.isAfter(end)) {
                    occurrences.add(trans)
                }
            } else {
                var current = trans.date
                while (!current.isAfter(end)) {
                    if (!current.isBefore(start)) {
                        occurrences.add(trans.copy(date = current))
                    }
                    current = when (trans.repeatType) {
                        RepeatType.DAILY -> current.plusDays(1)
                        RepeatType.WEEKLY -> current.plusWeeks(1)
                        RepeatType.MONTHLY -> current.plusMonths(1)
                        else -> break
                    }
                }
            }
        }
        return occurrences
    }

    fun forMonth(month: Month, year: Int): List<Transaction> {
        val start = LocalDate.of(year, month, 1)
        val end = start.with(TemporalAdjusters.lastDayOfMonth())
        return forRange(start, end)
    }

    fun add(transaction: Transaction) {
        transactions.add(transaction)
    }

    fun update(updated: Transaction) {
        val index = transactions.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            transactions[index] = updated
        }
    }

    fun delete(id: Long) {
        transactions.removeAll { it.id == id }
    }

    fun getById(id: Long): Transaction? = transactions.find { it.id == id }

    fun estimateBalanceFor(targetDate: LocalDate): Double {
        var estimatedBalance = 0.0
        transactions.forEach { trans ->
            if (trans.repeatType == RepeatType.NONE) {
                if (!trans.date.isAfter(targetDate)) {
                    estimatedBalance += trans.amount
                }
            } else {
                var current = trans.date
                while (!current.isAfter(targetDate)) {
                    estimatedBalance += trans.amount
                    current = when (trans.repeatType) {
                        RepeatType.DAILY -> current.plusDays(1)
                        RepeatType.WEEKLY -> current.plusWeeks(1)
                        RepeatType.MONTHLY -> current.plusMonths(1)
                        else -> current.plusYears(100)
                    }
                }
            }
        }
        return estimatedBalance
    }
}

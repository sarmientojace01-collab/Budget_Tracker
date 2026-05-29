package com.example.budgettracker.model

import java.io.Serializable

enum class Category(val label: String, val emoji: String) {
    FOOD("Food", "🍔"),
    TRANSPORT("Transport", "🚌"),
    SHOPPING("Shopping", "🛍️"),
    BILLS("Bills", "💡")
}

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val category: Category,
    val amount: Double,
    val date: String,         // "YYYY-MM-DD"
    val note: String = ""
) : Serializable

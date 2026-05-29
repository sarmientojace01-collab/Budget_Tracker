package com.example.budgettracker.data

import androidx.lifecycle.MutableLiveData
import com.example.budgettracker.model.Category
import com.example.budgettracker.model.Transaction

object BudgetRepository {

    var balance: Double = 5000.0
    val transactions: MutableLiveData<MutableList<Transaction>> = MutableLiveData(
        mutableListOf(
            Transaction(1L, Category.FOOD,      150.0, "2025-03-07", "Lunch"),
            Transaction(2L, Category.TRANSPORT,  50.0, "2025-03-07", "Jeepney"),
            Transaction(3L, Category.SHOPPING,  500.0, "2025-03-06", "Clothes"),
            Transaction(4L, Category.BILLS,     800.0, "2025-03-05", "Electricity"),
            Transaction(5L, Category.FOOD,      200.0, "2025-03-05", "Dinner"),
            Transaction(6L, Category.TRANSPORT,  80.0, "2025-03-04", "Grab"),
        )
    )

    fun addTransaction(tx: Transaction) {
        balance -= tx.amount
        val list = transactions.value ?: mutableListOf()
        list.add(0, tx)
        transactions.value = list
    }

    fun formatPeso(amount: Double): String =
        "₱%,.0f".format(amount)
}

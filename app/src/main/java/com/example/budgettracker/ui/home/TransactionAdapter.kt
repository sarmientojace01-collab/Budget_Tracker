package com.example.budgettracker.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettracker.R
import com.example.budgettracker.data.BudgetRepository
import com.example.budgettracker.databinding.ItemTransactionBinding
import com.example.budgettracker.model.Category
import com.example.budgettracker.model.Transaction

class TransactionAdapter(private val items: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.VH>() {

    inner class VH(val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tx = items[position]
        with(holder.binding) {
            tvEmoji.text = tx.category.emoji
            tvName.text  = if (tx.note.isNotBlank())
                "${tx.category.label} — ${tx.note}" else tx.category.label
            tvDate.text  = tx.date
            tvAmount.text = "-${BudgetRepository.formatPeso(tx.amount)}"

            // Tint the icon container background
            val bgRes = when (tx.category) {
                Category.FOOD      -> R.drawable.bg_cat_food
                Category.TRANSPORT -> R.drawable.bg_cat_transport
                Category.SHOPPING  -> R.drawable.bg_cat_shopping
                Category.BILLS     -> R.drawable.bg_cat_bills
            }
            iconContainer.setBackgroundResource(bgRes)
        }
    }
}

package com.example.budgettracker.ui.home

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.budgettracker.data.BudgetRepository
import com.example.budgettracker.databinding.FragmentHomeBinding
import java.time.LocalDate

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show the logged-in user's name
        val prefs = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)
        val email = prefs.getString("current_user", "") ?: ""
        val name  = prefs.getString("name_$email", email.substringBefore("@")
            .replaceFirstChar { it.uppercaseChar() })
            ?: "there"
        binding.tvUserName.text = "$name 👋"

        val repo = BudgetRepository
        val fmt = repo::formatPeso

        binding.rvRecentTransactions.layoutManager = LinearLayoutManager(requireContext())

        // Tap the balance card to edit the balance
        binding.balanceCard.setOnClickListener {
            val input = EditText(requireContext()).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                hint = "Enter new balance"
                setText(repo.balance.toLong().toString())
                selectAll()
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Edit Balance")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val value = input.text.toString().toDoubleOrNull()
                    if (value != null && value >= 0) {
                        repo.balance = value
                        // Trigger observers to refresh the UI
                        repo.transactions.value = repo.transactions.value
                        Toast.makeText(requireContext(), "Balance updated", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        repo.transactions.observe(viewLifecycleOwner) { list ->
            val today = LocalDate.now().toString()
            val todaySpend = list.filter { it.date == today }.sumOf { it.amount }
            val monthSpend = list.sumOf { it.amount }

            binding.tvBalance.text  = fmt(repo.balance)
            binding.tvToday.text    = fmt(todaySpend)
            binding.tvMonthly.text  = fmt(monthSpend)

            binding.rvRecentTransactions.adapter =
                TransactionAdapter(list.take(4))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

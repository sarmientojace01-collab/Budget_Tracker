package com.example.budgettracker.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.budgettracker.data.BudgetRepository
import com.example.budgettracker.databinding.FragmentAddExpenseBinding
import com.example.budgettracker.model.Category
import com.example.budgettracker.model.Transaction
import java.time.LocalDate

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    private var selectedCategory = Category.FOOD

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etDate.setText(LocalDate.now().toString())

        // Back button
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        // Category buttons
        val catButtons = listOf(
            binding.btnCatFood      to Category.FOOD,
            binding.btnCatTransport to Category.TRANSPORT,
            binding.btnCatShopping  to Category.SHOPPING,
            binding.btnCatBills     to Category.BILLS
        )
        fun updateCatSelection() {
            catButtons.forEach { (btn, cat) ->
                btn.isSelected = (cat == selectedCategory)
            }
        }
        updateCatSelection()
        catButtons.forEach { (btn, cat) ->
            btn.setOnClickListener {
                selectedCategory = cat
                updateCatSelection()
            }
        }

        // Submit
        binding.btnAddExpense.setOnClickListener {
            val amountStr = binding.etAmount.text.toString()
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Enter a valid amount"
                return@setOnClickListener
            }
            val date = binding.etDate.text.toString().ifBlank { LocalDate.now().toString() }
            val note = binding.etNotes.text.toString()

            BudgetRepository.addTransaction(
                Transaction(category = selectedCategory, amount = amount, date = date, note = note)
            )
            Toast.makeText(requireContext(), "✓ Expense added!", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

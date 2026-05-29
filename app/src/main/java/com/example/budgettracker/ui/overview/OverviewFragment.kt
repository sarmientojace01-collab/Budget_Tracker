package com.example.budgettracker.ui.overview

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.budgettracker.data.BudgetRepository
import com.example.budgettracker.databinding.FragmentOverviewBinding
import com.example.budgettracker.model.Category
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class OverviewFragment : Fragment() {

    private var _binding: FragmentOverviewBinding? = null
    private val binding get() = _binding!!

    private val catColors = mapOf(
        Category.FOOD      to Color.parseColor("#E65100"),
        Category.TRANSPORT to Color.parseColor("#1565C0"),
        Category.SHOPPING  to Color.parseColor("#C62828"),
        Category.BILLS     to Color.parseColor("#1B5E20")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        BudgetRepository.transactions.observe(viewLifecycleOwner) { list ->
            val totals = Category.values().associateWith { cat ->
                list.filter { it.category == cat }.sumOf { it.amount }
            }
            setupPieChart(totals)
            setupBarChart()
            setupSummary(totals)
        }
    }

    private fun setupPieChart(totals: Map<Category, Double>) {
        val entries = totals.filter { it.value > 0 }.map { (cat, amt) ->
            PieEntry(amt.toFloat(), cat.label)
        }
        val colors = totals.filter { it.value > 0 }.map { (cat, _) -> catColors[cat]!! }

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            sliceSpace = 2f
            valueTextColor = Color.WHITE
            valueTextSize = 11f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            isDrawHoleEnabled = true
            holeRadius = 45f
            transparentCircleRadius = 48f
            setHoleColor(Color.WHITE)
            description.isEnabled = false
            legend.isEnabled = true
            centerText = BudgetRepository.formatPeso(totals.values.sum())
            setCenterTextColor(Color.parseColor("#1B5E20"))
            setCenterTextSize(12f)
            animateY(800)
            invalidate()
        }
    }

    private fun setupBarChart() {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val sample = listOf(350f, 420f, 180f, 300f, 500f, 230f, 150f)

        val entries = sample.mapIndexed { i, v -> BarEntry(i.toFloat(), v) }
        val dataSet = BarDataSet(entries, "Weekly Spending").apply {
            color = Color.parseColor("#43A047")
            valueTextColor = Color.DKGRAY
            valueTextSize = 9f
        }

        binding.barChart.apply {
            data = BarData(dataSet)
            xAxis.valueFormatter = IndexAxisValueFormatter(days)
            xAxis.granularity = 1f
            axisRight.isEnabled = false
            description.isEnabled = false
            legend.isEnabled = false
            animateY(600)
            invalidate()
        }
    }

    private fun setupSummary(totals: Map<Category, Double>) {
        val sb = StringBuilder()
        totals.filter { it.value > 0 }.forEach { (cat, amt) ->
            sb.append("${cat.emoji} ${cat.label}:  ${BudgetRepository.formatPeso(amt)}\n")
        }
        binding.tvSummary.text = sb.toString().trimEnd()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

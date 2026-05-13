package com.shaalevikas.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.activities.AddNeedActivity
import com.shaalevikas.app.activities.NeedDetailActivity
import com.shaalevikas.app.adapters.NeedAdapter
import com.shaalevikas.app.databinding.FragmentDashboardBinding
import com.shaalevikas.app.models.Need
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val repo = FirebaseRepository()
    private var allNeeds = listOf<Need>()
    private lateinit var adapter: NeedAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = NeedAdapter { need ->
            startActivity(Intent(requireContext(), NeedDetailActivity::class.java).apply {
                putExtra("needId", need.id)
            })
        }
        binding.rvNeeds.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvNeeds.adapter = adapter

        // Hide FAB by default, only show for Headmaster
        binding.fabAddNeed.visibility = View.GONE
        checkUserRole()

        binding.swipeRefresh.setOnRefreshListener { loadNeeds() }

        binding.fabAddNeed.setOnClickListener {
            startActivity(Intent(requireContext(), AddNeedActivity::class.java))
        }

        setupChipFilters()
        loadNeeds()
    }

    private fun setupChipFilters() {
        binding.chipAll.setOnClickListener { filterNeeds("All") }
        binding.chipOpen.setOnClickListener { filterNeeds("Open") }
        binding.chipInProgress.setOnClickListener { filterNeeds("In Progress") }
        binding.chipCompleted.setOnClickListener { filterNeeds("Completed") }

        // Make stats clickable like filter buttons
        (binding.tvTotalNeeds.parent as View).setOnClickListener { 
            binding.chipAll.isChecked = true
            filterNeeds("All") 
        }
        (binding.tvOpenNeeds.parent as View).setOnClickListener { 
            binding.chipOpen.isChecked = true
            filterNeeds("Open") 
        }
        (binding.tvFundsPercent.parent as View).setOnClickListener { 
            // "Funded" isn't a direct status, but typically means "Completed" or "In Progress"
            // We'll map it to "Completed" for the filter
            binding.chipCompleted.isChecked = true
            filterNeeds("Completed") 
        }
    }

    private fun checkUserRole() {
        lifecycleScope.launch {
            repo.getCurrentUser().onSuccess { user ->
                if (user.role == "Headmaster") {
                    binding.fabAddNeed.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun filterNeeds(status: String) {
        val filtered = if (status == "All") allNeeds
        else allNeeds.filter { it.status == status }
        adapter.submitList(filtered)
        binding.tvEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    fun loadNeeds() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            val result = repo.getNeeds()
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { needs ->
                allNeeds = needs
                adapter.submitList(needs)
                updateStats(needs)
                binding.tvEmptyState.visibility = if (needs.isEmpty()) View.VISIBLE else View.GONE
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message ?: "Error loading needs", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStats(needs: List<Need>) {
        val total = needs.sumOf { it.costEstimate }
        val collected = needs.sumOf { it.fundsCollected }
        val percent = if (total > 0) ((collected / total) * 100).toInt() else 0

        binding.tvTotalNeeds.text = "${needs.size}"
        binding.tvOpenNeeds.text = "${needs.count { it.status == "Open" }}"
        binding.tvFundsPercent.text = "$percent%"
        binding.progressFunds.progress = percent
    }

    override fun onResume() {
        super.onResume()
        loadNeeds()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

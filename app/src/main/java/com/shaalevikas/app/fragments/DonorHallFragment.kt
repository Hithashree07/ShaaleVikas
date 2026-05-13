package com.shaalevikas.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.adapters.DonorAdapter
import com.shaalevikas.app.databinding.FragmentDonorHallBinding
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class DonorHallFragment : Fragment() {

    private var _binding: FragmentDonorHallBinding? = null
    private val binding get() = _binding!!
    private val repo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDonorHallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = DonorAdapter()
        binding.rvDonors.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            loadDonors(adapter)
        }
        loadDonors(adapter)
    }

    private fun loadDonors(adapter: DonorAdapter) {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            val result = repo.getAllDonors()
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { donors ->
                adapter.submitList(donors)
                binding.tvEmpty.visibility = if (donors.isEmpty()) View.VISIBLE else View.GONE
                binding.tvTotalDonors.text = "Total Supporters: ${donors.size}"
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message ?: "Error", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

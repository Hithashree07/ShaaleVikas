package com.shaalevikas.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.adapters.ImpactAdapter
import com.shaalevikas.app.databinding.FragmentImpactBinding
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class ImpactFragment : Fragment() {

    private var _binding: FragmentImpactBinding? = null
    private val binding get() = _binding!!
    private val repo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImpactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ImpactAdapter()
        binding.rvImpact.adapter = adapter

        lifecycleScope.launch {
            val result = repo.getNeeds()
            result.onSuccess { needs ->
                // Only show completed needs that have before/after images
                val completed = needs.filter {
                    it.status == "Completed" && it.imageUrl.isNotEmpty() && it.afterImageUrl.isNotEmpty()
                }
                adapter.submitList(completed)
                binding.tvEmpty.visibility = if (completed.isEmpty()) View.VISIBLE else View.GONE
                binding.tvCompletedCount.text = "Completed Projects: ${completed.size}"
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

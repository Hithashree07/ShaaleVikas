package com.shaalevikas.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.shaalevikas.app.databinding.FragmentProfileBinding
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val repo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            val result = repo.getCurrentUser()
            result.onSuccess { user ->
                binding.tvName.text = user.name
                binding.tvEmail.text = user.email
                binding.tvCity.text = "📍 ${user.city}"
                binding.tvRole.text = user.role
                binding.tvTotalDonated.text = "₹${String.format("%.0f", user.totalDonated)}"
                binding.tvDonationCount.text = "${user.donationCount}"

                val badge = when {
                    user.totalDonated >= 50000 -> "🏆 Gold Supporter"
                    user.totalDonated >= 10000 -> "🥈 Silver Supporter"
                    user.totalDonated >= 1000  -> "🥉 Bronze Supporter"
                    user.donationCount > 0       -> "⭐ Community Supporter"
                    else                       -> "👤 Member"
                }
                binding.tvBadge.text = badge
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

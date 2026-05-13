package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemDonorBinding
import com.shaalevikas.app.models.User

class DonorAdapter : ListAdapter<User, DonorAdapter.DonorViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val binding = ItemDonorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DonorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    inner class DonorViewHolder(private val binding: ItemDonorBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User, rank: Int) {
            binding.tvRank.text = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                3 -> "🥉"
                else -> "#$rank"
            }
            binding.tvName.text = user.name
            binding.tvCity.text = "📍 ${user.city}"
            binding.tvAmount.text = "₹${String.format("%.0f", user.totalDonated)}"
            binding.tvDonationCount.text = "${user.donationCount} donation${if (user.donationCount != 1) "s" else ""}"

            val badge = when {
                user.totalDonated >= 50000 -> "🏆 Gold"
                user.totalDonated >= 10000 -> "🥈 Silver"
                user.totalDonated >= 1000  -> "🥉 Bronze"
                else                       -> "⭐ Supporter"
            }
            binding.tvBadge.text = badge
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}

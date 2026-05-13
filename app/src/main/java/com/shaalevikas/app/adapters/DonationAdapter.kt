package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemDonationBinding
import com.shaalevikas.app.models.Donation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DonationAdapter : ListAdapter<Donation, DonationAdapter.DonationViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonationViewHolder {
        val binding = ItemDonationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DonationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DonationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DonationViewHolder(private val binding: ItemDonationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(donation: Donation) {
            binding.tvDonorName.text = donation.donorName
            binding.tvCity.text = "📍 ${donation.donorCity}"
            binding.tvAmount.text = if (donation.donationType == "Funds")
                "₹${String.format("%.0f", donation.amount)}"
            else donation.donationType
            binding.tvType.text = donation.donationType
            binding.tvMessage.text = donation.message.ifEmpty { "No message" }
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvDate.text = sdf.format(Date(donation.createdAt))
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Donation>() {
        override fun areItemsTheSame(oldItem: Donation, newItem: Donation) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Donation, newItem: Donation) = oldItem == newItem
    }
}

package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ItemNeedBinding
import com.shaalevikas.app.models.Need

class NeedAdapter(
    private val onClick: (Need) -> Unit
) : ListAdapter<Need, NeedAdapter.NeedViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val binding = ItemNeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NeedViewHolder(private val binding: ItemNeedBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(need: Need) {
            binding.tvTitle.text = need.title
            binding.tvCategory.text = need.category
            binding.tvCostEstimate.text = "₹${String.format("%.0f", need.costEstimate)}"
            binding.tvProgress.text = "${need.progressPercent}%"
            binding.progressBar.progress = need.progressPercent
            binding.tvPriority.text = need.priority

            // Status chip color
            val statusColor = when (need.status) {
                "Completed"   -> R.color.status_completed
                "In Progress" -> R.color.status_in_progress
                else          -> R.color.status_open
            }
            binding.tvStatus.text = need.status
            binding.tvStatus.setBackgroundResource(statusColor)

            // Priority color
            val priorityColor = when (need.priority) {
                "High"   -> R.color.priority_high
                "Medium" -> R.color.priority_medium
                else     -> R.color.priority_low
            }
            binding.tvPriority.setTextColor(ContextCompat.getColor(binding.root.context, priorityColor))

            // Load image
            val imageModel: Any = if (need.category == "Furniture" && (need.imageUrl.isEmpty() || need.imageUrl.contains("broken_school_benches"))) {
                R.drawable.broken_school_benches
            } else if (need.imageUrl.isNotEmpty()) {
                need.imageUrl
            } else {
                R.drawable.placeholder_image
            }

            Glide.with(binding.root.context)
                .load(imageModel)
                .placeholder(R.drawable.placeholder_image)
                .centerCrop()
                .into(binding.ivNeed)

            binding.root.setOnClickListener { onClick(need) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Need>() {
        override fun areItemsTheSame(oldItem: Need, newItem: Need) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Need, newItem: Need) = oldItem == newItem
    }
}

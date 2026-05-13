package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ItemImpactBinding
import com.shaalevikas.app.models.Need

class ImpactAdapter : ListAdapter<Need, ImpactAdapter.ImpactViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImpactViewHolder {
        val binding = ItemImpactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImpactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImpactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ImpactViewHolder(private val binding: ItemImpactBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(need: Need) {
            binding.tvTitle.text = need.title
            binding.tvCategory.text = need.category
            binding.tvFundsRaised.text = "₹${String.format("%.0f", need.fundsCollected)} raised"

            Glide.with(binding.root.context)
                .load(need.imageUrl)
                .placeholder(R.drawable.placeholder_image)
                .centerCrop()
                .into(binding.ivBefore)

            Glide.with(binding.root.context)
                .load(need.afterImageUrl)
                .placeholder(R.drawable.placeholder_image)
                .centerCrop()
                .into(binding.ivAfter)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Need>() {
        override fun areItemsTheSame(oldItem: Need, newItem: Need) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Need, newItem: Need) = oldItem == newItem
    }
}

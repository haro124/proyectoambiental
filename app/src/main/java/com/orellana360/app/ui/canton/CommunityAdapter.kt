package com.orellana360.app.ui.canton

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.orellana360.app.R
import com.orellana360.app.databinding.ItemCommunityBinding
import com.orellana360.app.model.Community

class CommunityAdapter : ListAdapter<Community, CommunityAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCommunityBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemCommunityBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(community: Community) {
            val context = binding.root.context
            binding.tvCommunityName.text = community.name
            binding.tvCommunityLocation.text = listOf(community.location, community.distance)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            binding.tvCommunityDescription.text = community.description
            binding.tvCommunityActivities.visibility =
                if (community.activities.isEmpty()) View.GONE else View.VISIBLE
            binding.tvCommunityActivities.text = context.getString(
                R.string.community_activities, community.activities.joinToString(" · ")
            )
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Community>() {
        override fun areItemsTheSame(oldItem: Community, newItem: Community): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Community, newItem: Community): Boolean =
            oldItem == newItem
    }
}

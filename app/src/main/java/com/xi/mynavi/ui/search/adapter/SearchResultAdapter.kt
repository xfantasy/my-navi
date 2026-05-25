package com.xi.mynavi.ui.search.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.xi.mynavi.data.remote.SearchResult
import com.xi.mynavi.databinding.ItemSearchResultBinding

class SearchResultAdapter(
    private val onClick: (SearchResult) -> Unit
) : ListAdapter<SearchResult, SearchResultAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchResultBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemSearchResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SearchResult) {
            binding.tvName.text = item.name
            binding.tvAddress.text = item.address
            binding.tvDistance.text = formatDistance(item.distance)
            binding.tvCategory.text = item.category
            binding.root.setOnClickListener { onClick(item) }
        }

        private fun formatDistance(meters: Int): String = when {
            meters < 0 -> ""
            meters < 1000 -> "${meters}m"
            else -> String.format("%.1fkm", meters / 1000.0)
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SearchResult>() {
            override fun areItemsTheSame(a: SearchResult, b: SearchResult) = a.poiId == b.poiId
            override fun areContentsTheSame(a: SearchResult, b: SearchResult) = a == b
        }
    }
}

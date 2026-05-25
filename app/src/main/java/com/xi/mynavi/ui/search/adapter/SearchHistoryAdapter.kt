package com.xi.mynavi.ui.search.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.xi.mynavi.data.local.db.entity.SearchHistoryEntity
import com.xi.mynavi.databinding.ItemSearchHistoryBinding

class SearchHistoryAdapter(
    private val onClick: (SearchHistoryEntity) -> Unit,
    private val onDelete: (SearchHistoryEntity) -> Unit
) : ListAdapter<SearchHistoryEntity, SearchHistoryAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemSearchHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SearchHistoryEntity) {
            binding.tvKeyword.text = item.poiName ?: item.keyword
            binding.root.setOnClickListener { onClick(item) }
            binding.btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SearchHistoryEntity>() {
            override fun areItemsTheSame(a: SearchHistoryEntity, b: SearchHistoryEntity) = a.id == b.id
            override fun areContentsTheSame(a: SearchHistoryEntity, b: SearchHistoryEntity) = a == b
        }
    }
}

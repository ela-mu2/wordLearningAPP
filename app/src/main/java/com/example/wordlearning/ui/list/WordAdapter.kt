// 负责人：PC
package com.example.wordlearning.ui.list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R

data class WordItem(
    val id: Long,
    val title: String,
    val definition: String,
    val isCompleted: Boolean = false
)
/**
 * 单词列表 RecyclerView 适配器（占位存根，由 PC 负责具体实现）
 */
class WordAdapter(
    private val onItemClick: (WordItem) -> Unit
) : ListAdapter<WordItem, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WordViewHolder(
        itemView: View,
        private val onItemClick: (WordItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvWordTitle)
        private val tvDefinition: TextView = itemView.findViewById(R.id.tvWordDefinition)

        fun bind(item: WordItem) {
            tvTitle.text = item.title
            tvDefinition.text = "Definition: ${item.definition}"
            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    private class WordDiffCallback : DiffUtil.ItemCallback<WordItem>() {
        override fun areItemsTheSame(oldItem: WordItem, newItem: WordItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WordItem, newItem: WordItem): Boolean {
            return oldItem == newItem
        }
    }
}
package com.example.wordlearning.ui.list
// PC
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.data.WordEntity

/**
 * 单词列表 RecyclerView 适配器
 */
class WordAdapter(
    private val onItemClick: (WordEntity) -> Unit,
    private val onDoneClick: (WordEntity) -> Unit
) : ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view, this.onItemClick, this.onDoneClick)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(this.getItem(position))
    }

    class WordViewHolder(
        itemView: View,
        private val onItemClick: (WordEntity) -> Unit,
        private val onDoneClick: (WordEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvWordTitle)
        private val tvDefinition: TextView = itemView.findViewById(R.id.tvWordDefinition)
        private val btnDone: ImageButton = itemView.findViewById(R.id.btnDone)

        fun bind(item: WordEntity) {
            this.tvTitle.text = item.title
            this.tvDefinition.text = "Meaning: ${item.meaning}"

            val context = this.itemView.context
            val tintColor = if (item.isCompleted) {
                ContextCompat.getColor(context, R.color.success_green)
            } else {
                ContextCompat.getColor(context, R.color.sky_blue_primary)
            }
            this.btnDone.setColorFilter(tintColor)

            this.itemView.setOnClickListener {
                this.onItemClick(item)
            }

            this.btnDone.setOnClickListener {
                this.onDoneClick(item)
            }
        }
    }

    private class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}

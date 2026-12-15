package com.example.wordlearning

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.databinding.ItemWordBinding

/**
 * 单词列表 RecyclerView 适配器
 */
class WordAdapter(
    private val onItemClick: (WordEntity) -> Unit
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    private val items = mutableListOf<WordEntity>()

    fun submitList(newList: List<WordEntity>) {
        this.items.clear()
        this.items.addAll(newList)
        this.notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemWordBinding.inflate(inflater, parent, false)
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val wordItem = this.items[position]
        holder.bind(wordItem)
    }

    override fun getItemCount(): Int = this.items.size

    inner class WordViewHolder(
        private val binding: ItemWordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WordEntity) {
            this.binding.tvTitle.text = item.title
            this.binding.tvMeaning.text = item.meaning

            if (item.synonyms.isNotBlank()) {
                this.binding.tvSynonyms.visibility = View.VISIBLE
                this.binding.tvSynonyms.text = "Synonyms: ${item.synonyms}"
            } else {
                this.binding.tvSynonyms.visibility = View.GONE
            }

            if (item.isCompleted) {
                this.binding.chipStatus.text = "Completed"
                this.binding.chipStatus.setChipBackgroundColorResource(R.color.sky_blue_light)
            } else {
                this.binding.chipStatus.text = "Learning"
                this.binding.chipStatus.setChipBackgroundColorResource(R.color.sky_blue_container)
            }

            this.itemView.setOnSingleClickListener {
                onItemClick(item)
            }
        }
    }
}
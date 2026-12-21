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
 * 单词列表适配器 [ListAdapter]
 * DiffUtil 局部刷新 + Lambda 点击回调解耦
 */
class WordAdapter(
    // 高阶函数回调解耦点击事件 [接口解耦]
    private val onItemClick: (WordEntity) -> Unit,
    private val onDoneClick: (WordEntity) -> Unit
) : ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    // 创建并加载 item 视图 [ViewHolder 实例化]
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view, this.onItemClick, this.onDoneClick)
    }

    // 绑定数据到指定位置视图 [数据绑定]
    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(this.getItem(position))
    }

    /**
     * 职责：列表项视图复用载体 [ViewHolder 视图复用]
     */
    class WordViewHolder(
        itemView: View,
        private val onItemClick: (WordEntity) -> Unit,
        private val onDoneClick: (WordEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        // 缓存 View 引用避免重复控件查找 [ViewHolder 复用]
        private val tvTitle: TextView = itemView.findViewById(R.id.tvWordTitle)
        private val tvDefinition: TextView = itemView.findViewById(R.id.tvWordDefinition)
        private val btnDone: ImageButton = itemView.findViewById(R.id.btnDone)

        // 绑定实体数据与图标颜色渲染 [视图渲染]
        fun bind(item: WordEntity) {
            this.tvTitle.text = item.title
            this.tvDefinition.text = "Meaning: ${item.meaning}"

            val context = this.itemView.context
            // 根据完成状态设置勾选按钮 Tint [状态渲染]
            val tintColor = if (item.isCompleted) {
                ContextCompat.getColor(context, R.color.success_green)
            } else {
                ContextCompat.getColor(context, R.color.sky_blue_primary)
            }
            this.btnDone.setColorFilter(tintColor)

            // 整个卡片点击触发详情跳转回调 [Lambda 回调]
            this.itemView.setOnClickListener {
                this.onItemClick(item)
            }

            // 完成按钮点击触发状态切换回调 [Lambda 回调]
            this.btnDone.setOnClickListener {
                this.onDoneClick(item)
            }
        }
    }

    /**
     * 职责：新旧列表增量差异计算 [DiffUtil 差分]
     */
    private class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        // ID 相同判定为同条记录 [Item 唯一性]
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.id == newItem.id
        }

        // data class 比较全量属性值 [内容一致性]
        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}

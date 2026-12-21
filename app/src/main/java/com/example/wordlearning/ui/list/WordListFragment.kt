package com.example.wordlearning.ui.list
// PC & Sky
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.data.WordRepository
import com.example.wordlearning.utils.setOnSingleClickListener
import com.example.wordlearning.utils.showCustomDialog

/**
 * 排序字段枚举：按标题 / 按日期 [枚举类型安全]
 */
enum class SortField {
    TITLE,
    DATE
}

/**
 * 职责：单词主列表 Fragment [UI 层]
 * 亮点：实时搜索 + 动态排序 + Tab 状态切换
 */
class WordListFragment : Fragment() {

    private lateinit var adapter: WordAdapter
    private lateinit var repository: WordRepository
    private lateinit var rvWords: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvEmptyMessage: TextView

    private var showCompleted: Boolean = false
    private var searchQuery: String = ""
    private var sortField: SortField = SortField.TITLE
    private var sortAscending: Boolean = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_word_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 初始化单例仓库 [Repository 单例]
        this.repository = WordRepository.getInstance(requireContext())

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSort = view.findViewById<ImageButton>(R.id.btnSort)
        this.rvWords = view.findViewById(R.id.rvWords)
        this.layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        this.tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)
        val btnAddNew = view.findViewById<Button>(R.id.btnAddNew)
        val tabNewWord = view.findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = view.findViewById<TextView>(R.id.tabCompletedWord)

        // 初始化 Adapter 闭包回调 [接口解耦]
        this.adapter = WordAdapter(
            onItemClick = { clickedWord ->
                // SafeArgs 导航传值到详情页 [Jetpack Navigation]
                findNavController().navigate(
                    WordListFragmentDirections.actionWordListFragmentToWordDetailsFragment(clickedWord.id)
                )
            },
            onDoneClick = { clickedWord ->
                // 翻转单词完成状态并重绘 [状态翻转]
                val newStatus = this.repository.toggleWordStatus(clickedWord.id)
                val msg = if (newStatus) "Marked as completed" else "Moved back to new words"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                this.refreshList()
            }
        )

        this.rvWords.layoutManager = LinearLayoutManager(requireContext())
        this.rvWords.adapter = this.adapter

        // 监听搜索框输入，实时筛选刷新 [实时搜索]
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                this@WordListFragment.searchQuery = s?.toString()?.trim().orEmpty()
                this@WordListFragment.refreshList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        // 弹出多维度排序对话框 [SortDialog]
        btnSort.setOnClickListener {
            this.showSortDialog()
        }

        // 切换为未完成单词 Tab [Tab 切换]
        tabNewWord.setOnClickListener {
            this.showCompleted = false
            this.updateTabStyles(tabNewWord, tabCompletedWord)
            this.refreshList()
        }

        // 切换为已完成单词 Tab [Tab 切换]
        tabCompletedWord.setOnClickListener {
            this.showCompleted = true
            this.updateTabStyles(tabNewWord, tabCompletedWord)
            this.refreshList()
        }

        // wordId=-1 代表新增模式导航 [表单复用]
        btnAddNew.setOnClickListener {
            findNavController().navigate(
                WordListFragmentDirections.actionWordListFragmentToAddEditWordFragment(-1)
            )
        }

        this.updateTabStyles(tabNewWord, tabCompletedWord)
        this.refreshList()
    }

    // 页面重获焦点时自动重绘列表 [自动刷新]
    override fun onResume() {
        super.onResume()
        if (::repository.isInitialized && ::rvWords.isInitialized) {
            this.refreshList()
        }
    }

    // 展现自定义圆角排序弹窗 [自定义 Dialog]
    private fun showSortDialog() {
        showCustomDialog(R.layout.dialog_sort) { dialogView, dialog ->
            val rgSortOrder = dialogView.findViewById<RadioGroup>(R.id.rgSortOrder)
            val rgSortBy = dialogView.findViewById<RadioGroup>(R.id.rgSortBy)
            val btnDone = dialogView.findViewById<Button>(R.id.btnDone)

            // 回显当前排序 Radio 选中状态 [状态回显]
            if (this.sortAscending) {
                rgSortOrder.check(R.id.rbAscending)
            } else {
                rgSortOrder.check(R.id.rbDescending)
            }

            if (this.sortField == SortField.TITLE) {
                rgSortBy.check(R.id.rbTitle)
            } else {
                rgSortBy.check(R.id.rbDate)
            }

            // 防连击确认新的排序规范 [防连击]
            btnDone.setOnSingleClickListener {
                this.sortAscending = (rgSortOrder.checkedRadioButtonId == R.id.rbAscending)
                this.sortField = if (rgSortBy.checkedRadioButtonId == R.id.rbTitle) {
                    SortField.TITLE
                } else {
                    SortField.DATE
                }
                this.refreshList()
                dialog.dismiss()
            }
        }
    }

    // 切换底部 Tab 文字高亮颜色 [UI 状态]
    private fun updateTabStyles(tabNewWord: TextView, tabCompletedWord: TextView) {
        val activeColor = ContextCompat.getColor(requireContext(), R.color.sky_blue_primary)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.tab_inactive)
        tabNewWord.setTextColor(if (!this.showCompleted) activeColor else inactiveColor)
        tabCompletedWord.setTextColor(if (this.showCompleted) activeColor else inactiveColor)
    }

    // 从 Repository 检索并做内存二次排序刷新列表 [数据流转]
    private fun refreshList() {
        val rawWords = this.repository.getWords(
            isCompleted = this.showCompleted,
            keyword = this.searchQuery,
            isAscending = this.sortAscending
        )

        // 内存中按标题/日期二次精细排序 [内存排序]
        val sortedWords = when (this.sortField) {
            SortField.TITLE -> if (this.sortAscending) {
                rawWords.sortedBy { it.title.lowercase() }
            } else {
                rawWords.sortedByDescending { it.title.lowercase() }
            }
            SortField.DATE -> if (this.sortAscending) {
                rawWords.sortedBy { it.createdAt }
            } else {
                rawWords.sortedByDescending { it.createdAt }
            }
        }

        // 提交数据触发 DiffUtil 异步对比增量刷新 [DiffUtil]
        this.adapter.submitList(sortedWords)

        // 控制 Empty State 显隐状态 [空数据联动]
        val isEmpty = sortedWords.isEmpty()
        if (isEmpty) {
            this.tvEmptyMessage.text = if (this.showCompleted) {
                "No completed words yet"
            } else {
                "No new words yet"
            }
            this.layoutEmptyState.visibility = View.VISIBLE
            this.rvWords.visibility = View.GONE
        } else {
            this.layoutEmptyState.visibility = View.GONE
            this.rvWords.visibility = View.VISIBLE
        }
    }
}

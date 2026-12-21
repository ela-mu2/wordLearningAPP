// 负责人：PC & Sky
package com.example.wordlearning.ui.list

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
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.data.WordRepository

/**
 * 排序字段枚举（按标题 / 按日期）
 */
enum class SortField {
    TITLE,
    DATE
}

/**
 * 单词主列表 Fragment（已同步 WordRepository / Room）
 */
class WordListFragment : Fragment() {

    private lateinit var adapter: WordAdapter
    private lateinit var repository: WordRepository
    private lateinit var rvWords: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout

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

        // 1. 初始化真实的 Room Repository
        repository = WordRepository.getInstance(requireContext())

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSort = view.findViewById<ImageButton>(R.id.btnSort)
        rvWords = view.findViewById(R.id.rvWords)
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        val btnAddNew = view.findViewById<Button>(R.id.btnAddNew)
        val tabNewWord = view.findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = view.findViewById<TextView>(R.id.tabCompletedWord)

        // 2. 点击词条 -> Navigation 跳转到 WordDetailsFragment 并传递 wordId (Int)
        adapter = WordAdapter { clickedWord ->
            findNavController().navigate(
                R.id.wordDetailsFragment,
                bundleOf("wordId" to clickedWord.id)
            )
        }

        rvWords.layoutManager = LinearLayoutManager(requireContext())
        rvWords.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        // 3. 点击排序按钮 -> 弹出 Dialog 选择（升/降序 + 标题/日期）
        btnSort.setOnClickListener {
            showSortDialog()
        }

        tabNewWord.setOnClickListener {
            showCompleted = false
            updateTabStyles(tabNewWord, tabCompletedWord)
            refreshList()
        }

        tabCompletedWord.setOnClickListener {
            showCompleted = true
            updateTabStyles(tabNewWord, tabCompletedWord)
            refreshList()
        }

        // 4. 点击 + Add New -> Navigation 跳转到 AddEditWordFragment（新增模式传 -1）

        btnAddNew.setOnClickListener {
            showCompleted = false

            findNavController().navigate(
                R.id.addEditWordFragment,
                bundleOf("wordId" to -1)
            )
        }


        updateTabStyles(tabNewWord, tabCompletedWord)
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        // 从新增/编辑/详情页返回时自动重新读取数据库刷新列表
        if (::repository.isInitialized && ::rvWords.isInitialized) {
            refreshList()
        }
    }

    private fun showSortDialog() {
        val options = arrayOf(
            "Title (A - Z Ascending)",
            "Title (Z - A Descending)",
            "Date (Oldest to Newest Ascending)",
            "Date (Newest to Oldest Descending)"
        )

        val currentSelection = when {
            sortField == SortField.TITLE && sortAscending -> 0
            sortField == SortField.TITLE && !sortAscending -> 1
            sortField == SortField.DATE && sortAscending -> 2
            else -> 3
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Sort By")
            .setSingleChoiceItems(options, currentSelection) { dialog, which ->
                when (which) {
                    0 -> {
                        sortField = SortField.TITLE
                        sortAscending = true
                    }
                    1 -> {
                        sortField = SortField.TITLE
                        sortAscending = false
                    }
                    2 -> {
                        sortField = SortField.DATE
                        sortAscending = true
                    }
                    3 -> {
                        sortField = SortField.DATE
                        sortAscending = false
                    }
                }
                dialog.dismiss()
                refreshList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateTabStyles(tabNewWord: TextView, tabCompletedWord: TextView) {
        val activeColor = 0xFF1E88E5.toInt()
        val inactiveColor = 0xFF8E96A4.toInt()
        tabNewWord.setTextColor(if (!showCompleted) activeColor else inactiveColor)
        tabCompletedWord.setTextColor(if (showCompleted) activeColor else inactiveColor)
    }


    private fun refreshList() {
        // 从 Room Database 读取单词
        val rawWords = repository.getWords(
            isCompleted = showCompleted,
            keyword = searchQuery,
            isAscending = sortAscending
        )

        // 根据用户选择排序
        val sortedWords = when {
            sortField == SortField.DATE && sortAscending ->
                rawWords.sortedBy { it.createdAt }

            sortField == SortField.DATE && !sortAscending ->
                rawWords.sortedByDescending { it.createdAt }

            else -> rawWords
        }

        // 直接把 WordEntity 交给 Adapter
        adapter.submitList(sortedWords)

        // 判断列表是否为空
        val isEmpty = sortedWords.isEmpty()

        layoutEmptyState.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        rvWords.visibility =
            if (isEmpty) View.GONE else View.VISIBLE
    }

}
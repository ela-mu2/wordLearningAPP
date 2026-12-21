// 负责人：PC & Sky
package com.example.wordlearning.ui.list

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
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
 * 单词主列表 Fragment（已同步 WordRepository / Room + 自定义圆角排序弹窗）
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

        // 3. 点击排序按钮 -> 弹出自定义圆角 Dialog（无需额外 XML）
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
        val context = requireContext()
        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val blueColor = Color.parseColor("#2196F3")
        val textColor = Color.parseColor("#333333")
        val radioTint = ColorStateList.valueOf(blueColor)

        // 白色圆角卡片根布局
        val rootLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(16).toFloat()
            }
        }

        // Sort order 标题 + 横向单选组
        val tvSortOrder = TextView(context).apply {
            text = "Sort order"
            textSize = 16f
            setTextColor(textColor)
            setTypeface(typeface, Typeface.BOLD)
        }

        val rbAscending = RadioButton(context).apply {
            id = View.generateViewId()
            text = "Ascending"
            textSize = 15f
            setTextColor(textColor)
            buttonTintList = radioTint
            layoutParams = RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val rbDescending = RadioButton(context).apply {
            id = View.generateViewId()
            text = "Descending"
            textSize = 15f
            setTextColor(textColor)
            buttonTintList = radioTint
            layoutParams = RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val rgSortOrder = RadioGroup(context).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            addView(rbAscending)
            addView(rbDescending)
        }

        // Sort by 标题 + 横向单选组
        val tvSortBy = TextView(context).apply {
            text = "Sort by"
            textSize = 16f
            setTextColor(textColor)
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(20) }
        }

        val rbTitle = RadioButton(context).apply {
            id = View.generateViewId()
            text = "Title"
            textSize = 15f
            setTextColor(textColor)
            buttonTintList = radioTint
            layoutParams = RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val rbDate = RadioButton(context).apply {
            id = View.generateViewId()
            text = "Date"
            textSize = 15f
            setTextColor(textColor)
            buttonTintList = radioTint
            layoutParams = RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val rgSortBy = RadioGroup(context).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            addView(rbTitle)
            addView(rbDate)
        }

        // 底部居中蓝色圆角 DONE 按钮
        val btnDone = Button(context).apply {
            text = "DONE"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            isAllCaps = true
            background = GradientDrawable().apply {
                setColor(blueColor)
                cornerRadius = dp(16).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(dp(160), dp(48)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(28)
            }
        }

        rootLayout.addView(tvSortOrder)
        rootLayout.addView(rgSortOrder)
        rootLayout.addView(tvSortBy)
        rootLayout.addView(rgSortBy)
        rootLayout.addView(btnDone)

        // 回显当前选中的状态
        if (sortAscending) rbAscending.isChecked = true else rbDescending.isChecked = true
        if (sortField == SortField.TITLE) rbTitle.isChecked = true else rbDate.isChecked = true

        val dialog = AlertDialog.Builder(context)
            .setView(rootLayout)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        btnDone.setOnClickListener {
            sortAscending = rgSortOrder.checkedRadioButtonId == rbAscending.id
            sortField = if (rgSortBy.checkedRadioButtonId == rbTitle.id) {
                SortField.TITLE
            } else {
                SortField.DATE
            }
            refreshList()
            dialog.dismiss()
        }

        dialog.show()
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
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
 * 排序字段枚举（按标题 / 按日期）
 */
enum class SortField {
    TITLE,
    DATE
}

/**
 * 单词主列表 Fragment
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

        this.repository = WordRepository.getInstance(requireContext())

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSort = view.findViewById<ImageButton>(R.id.btnSort)
        this.rvWords = view.findViewById(R.id.rvWords)
        this.layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        this.tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)
        val btnAddNew = view.findViewById<Button>(R.id.btnAddNew)
        val tabNewWord = view.findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = view.findViewById<TextView>(R.id.tabCompletedWord)

        this.adapter = WordAdapter(
            onItemClick = { clickedWord ->
                findNavController().navigate(
                    WordListFragmentDirections.actionWordListFragmentToWordDetailsFragment(clickedWord.id)
                )
            },
            onDoneClick = { clickedWord ->
                val newStatus = this.repository.toggleWordStatus(clickedWord.id)
                val msg = if (newStatus) "Marked as completed" else "Moved back to new words"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                this.refreshList()
            }
        )

        this.rvWords.layoutManager = LinearLayoutManager(requireContext())
        this.rvWords.adapter = this.adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                this@WordListFragment.searchQuery = s?.toString()?.trim().orEmpty()
                this@WordListFragment.refreshList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        btnSort.setOnClickListener {
            this.showSortDialog()
        }

        tabNewWord.setOnClickListener {
            this.showCompleted = false
            this.updateTabStyles(tabNewWord, tabCompletedWord)
            this.refreshList()
        }

        tabCompletedWord.setOnClickListener {
            this.showCompleted = true
            this.updateTabStyles(tabNewWord, tabCompletedWord)
            this.refreshList()
        }

        btnAddNew.setOnClickListener {
            findNavController().navigate(
                WordListFragmentDirections.actionWordListFragmentToAddEditWordFragment(-1)
            )
        }

        this.updateTabStyles(tabNewWord, tabCompletedWord)
        this.refreshList()
    }

    override fun onResume() {
        super.onResume()
        if (::repository.isInitialized && ::rvWords.isInitialized) {
            this.refreshList()
        }
    }

    private fun showSortDialog() {
        showCustomDialog(R.layout.dialog_sort) { dialogView, dialog ->
            val rgSortOrder = dialogView.findViewById<RadioGroup>(R.id.rgSortOrder)
            val rgSortBy = dialogView.findViewById<RadioGroup>(R.id.rgSortBy)
            val btnDone = dialogView.findViewById<Button>(R.id.btnDone)

            // 回显当前排序状态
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

    private fun updateTabStyles(tabNewWord: TextView, tabCompletedWord: TextView) {
        val activeColor = ContextCompat.getColor(requireContext(), R.color.sky_blue_primary)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.tab_inactive)
        tabNewWord.setTextColor(if (!this.showCompleted) activeColor else inactiveColor)
        tabCompletedWord.setTextColor(if (this.showCompleted) activeColor else inactiveColor)
    }

    private fun refreshList() {
        val rawWords = this.repository.getWords(
            isCompleted = this.showCompleted,
            keyword = this.searchQuery,
            isAscending = this.sortAscending
        )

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

        this.adapter.submitList(sortedWords)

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

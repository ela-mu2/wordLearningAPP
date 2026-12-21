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
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import androidx.navigation.fragment.findNavController

/**
 * 单词主列表 Fragment（占位存根，由 PC & Sky 负责具体实现）
 */
class WordListFragment : Fragment() {

    private lateinit var adapter: WordAdapter
    private var allWords: List<WordItem> = emptyList()
    private var showCompleted: Boolean = false
    private var searchQuery: String = ""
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

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSort = view.findViewById<ImageButton>(R.id.btnSort)
        val rvWords = view.findViewById<RecyclerView>(R.id.rvWords)
        val layoutEmptyState = view.findViewById<LinearLayout>(R.id.layoutEmptyState)
        val btnAddNew = view.findViewById<Button>(R.id.btnAddNew)
        val tabNewWord = view.findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = view.findViewById<TextView>(R.id.tabCompletedWord)

        adapter = WordAdapter { clickedWord ->
            // TODO: Navigate to WordDetailsFragment passing clickedWord.id
            Toast.makeText(requireContext(), "Selected: ${clickedWord.title}", Toast.LENGTH_SHORT).show()
        }

        rvWords.layoutManager = LinearLayoutManager(requireContext())
        rvWords.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                refreshList(rvWords, layoutEmptyState)
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        btnSort.setOnClickListener {
            // TODO: Show sort dialog (Ascending/Descending, Title/Date) from Figure 1
            sortAscending = !sortAscending
            refreshList(rvWords, layoutEmptyState)
        }

        tabNewWord.setOnClickListener {
            showCompleted = false
            updateTabStyles(tabNewWord, tabCompletedWord)
            refreshList(rvWords, layoutEmptyState)
        }

        tabCompletedWord.setOnClickListener {
            showCompleted = true
            updateTabStyles(tabNewWord, tabCompletedWord)
            refreshList(rvWords, layoutEmptyState)
        }

        btnAddNew.setOnClickListener {
            findNavController().navigate(
                R.id.action_wordListFragment_to_addEditWordFragment
            )
        }

        updateTabStyles(tabNewWord, tabCompletedWord)
        refreshList(rvWords, layoutEmptyState)
    }

    private fun updateTabStyles(tabNewWord: TextView, tabCompletedWord: TextView) {
        val activeColor = 0xFF1E88E5.toInt()
        val inactiveColor = 0xFF8E96A4.toInt()
        tabNewWord.setTextColor(if (!showCompleted) activeColor else inactiveColor)
        tabCompletedWord.setTextColor(if (showCompleted) activeColor else inactiveColor)
    }

    private fun refreshList(rvWords: RecyclerView, layoutEmptyState: LinearLayout) {
        val filtered = allWords
            .filter { it.isCompleted == showCompleted }
            .filter {
                searchQuery.isEmpty() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.definition.contains(searchQuery, ignoreCase = true)
            }
            .let { list ->
                if (sortAscending) list.sortedBy { it.title.lowercase() }
                else list.sortedByDescending { it.title.lowercase() }
            }

        adapter.submitList(filtered)

        val isEmpty = filtered.isEmpty()
        layoutEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        rvWords.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
}
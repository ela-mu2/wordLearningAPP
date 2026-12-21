// 负责人：PC & Sky
package com.example.wordlearning.ui.list

import android.app.AlertDialog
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
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 单词主列表 Fragment（占位存根，由 PC & Sky 负责具体实现）
 */
enum class SortField { TITLE, DATE }

class WordListFragment : Fragment() {

    private lateinit var adapter: WordAdapter

    // Swap PlaceholderWordRepository for your Room-backed WordRepository instance.
    private val repository: WordRepository = PlaceholderWordRepository()

    private var allWords: List<WordItem> = emptyList()
    private var showCompleted: Boolean = false
    private var searchQuery: String = ""
    private var sortAscending: Boolean = true
    private var sortField: SortField = SortField.TITLE

    private var rvWords: RecyclerView? = null
    private var layoutEmptyState: LinearLayout? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_word_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSort = view.findViewById<ImageButton>(R.id.btnSort)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvWords)
        val emptyState = view.findViewById<LinearLayout>(R.id.layoutEmptyState)
        val btnAddNew = view.findViewById<Button>(R.id.btnAddNew)
        val tabNewWord = view.findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = view.findViewById<TextView>(R.id.tabCompletedWord)

        rvWords = recyclerView
        layoutEmptyState = emptyState

        // 2. Card click -> WordDetailsFragment with wordId (Int)
        adapter = WordAdapter { clickedWord ->
            navigateSafely(
                actionId = R.id.action_wordListFragment_to_wordDetailsFragment,
                args = bundleOf("wordId" to clickedWord.id.toInt())
            )
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        // 3. Sort button -> Dialog (Ascending/Descending + Title/Date)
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

        // 4. + Add New -> AddEditWordFragment in Add mode (Int -1)
        btnAddNew.setOnClickListener {
            navigateSafely(
                actionId = R.id.action_wordListFragment_to_addEditWordFragment,
                args = bundleOf("wordId" to -1)
            )
        }

        updateTabStyles(tabNewWord, tabCompletedWord)

        // 1. Observe words from WordRepository (Room Flow)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getWords().collectLatest { words ->
                    allWords = words
                    refreshList()
                }
            }
        }
    }

    private fun showSortDialog() {
        val ctx = requireContext()
        val dialogView = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 40, 60, 16)
        }

        val orderLabel = TextView(ctx).apply {
            text = "Sort order"
            textSize = 16f
        }
        val rgOrder = RadioGroup(ctx).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        val rbAsc = RadioButton(ctx).apply { id = View.generateViewId(); text = "Ascending" }
        val rbDesc = RadioButton(ctx).apply { id = View.generateViewId(); text = "Descending" }
        rgOrder.addView(rbAsc)
        rgOrder.addView(rbDesc)
        rgOrder.check(if (sortAscending) rbAsc.id else rbDesc.id)

        val fieldLabel = TextView(ctx).apply {
            text = "Sort by"
            textSize = 16f
            setPadding(0, 24, 0, 0)
        }
        val rgField = RadioGroup(ctx).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        val rbTitle = RadioButton(ctx).apply { id = View.generateViewId(); text = "Title" }
        val rbDate = RadioButton(ctx).apply { id = View.generateViewId(); text = "Date" }
        rgField.addView(rbTitle)
        rgField.addView(rbDate)
        rgField.check(if (sortField == SortField.TITLE) rbTitle.id else rbDate.id)

        dialogView.addView(orderLabel)
        dialogView.addView(rgOrder)
        dialogView.addView(fieldLabel)
        dialogView.addView(rgField)

        AlertDialog.Builder(ctx)
            .setView(dialogView)
            .setPositiveButton("DONE") { dialog, _ ->
                sortAscending = rgOrder.checkedRadioButtonId == rbAsc.id
                sortField = if (rgField.checkedRadioButtonId == rbTitle.id) {
                    SortField.TITLE
                } else {
                    SortField.DATE
                }
                refreshList()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateSafely(actionId: Int, args: Bundle) {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.wordListFragment) {
            navController.navigate(actionId, args)
        }
    }

    private fun updateTabStyles(tabNewWord: TextView, tabCompletedWord: TextView) {
        val activeColor = 0xFF1E88E5.toInt()
        val inactiveColor = 0xFF8E96A4.toInt()
        tabNewWord.setTextColor(if (!showCompleted) activeColor else inactiveColor)
        tabCompletedWord.setTextColor(if (showCompleted) activeColor else inactiveColor)
    }

    private fun refreshList() {
        val sorted = allWords
            .filter { it.isCompleted == showCompleted }
            .filter {
                searchQuery.isEmpty() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.definition.contains(searchQuery, ignoreCase = true)
            }
            .let { list ->
                when (sortField) {
                    SortField.TITLE ->
                        if (sortAscending) list.sortedBy { it.title.lowercase() }
                        else list.sortedByDescending { it.title.lowercase() }
                    SortField.DATE ->
                        if (sortAscending) list.sortedBy { it.createdAt }
                        else list.sortedByDescending { it.createdAt }
                }
            }

        adapter.submitList(sorted)

        val isEmpty = sorted.isEmpty()
        layoutEmptyState?.visibility = if (isEmpty) View.VISIBLE else View.GONE
        rvWords?.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        rvWords = null
        layoutEmptyState = null
    }
}
package com.example.wordlearning

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.wordlearning.databinding.FragmentWordListBinding

/**
 * 单词主列表 Fragment，结合 Room Database 负责单词展示、关键字搜索与分类筛选
 */
class WordListFragment : Fragment() {

    private var _binding: FragmentWordListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: WordAdapter
    private lateinit var repository: WordRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        this._binding = FragmentWordListBinding.inflate(inflater, container, false)
        return this.binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        this.repository = WordRepository.getInstance(requireContext())
        this.setupRecyclerView()
        this.setupListeners()
        this.loadWordList()
    }

    override fun onResume() {
        super.onResume()
        this.loadWordList()
    }

    private fun setupRecyclerView() {
        this.adapter = WordAdapter { clickedWord ->
            val action = WordListFragmentDirections.actionWordListFragmentToWordDetailsFragment(
                wordId = clickedWord.id
            )
            findNavController().navigate(action)
        }
        this.binding.recyclerViewWords.adapter = this.adapter
    }

    private fun setupListeners() {
        // FAB 点击添加新单词
        this.binding.fabAddWord.setOnSingleClickListener {
            val action = WordListFragmentDirections.actionWordListFragmentToAddEditWordFragment(
                wordId = -1
            )
            findNavController().navigate(action)
        }

        // 搜索框输入监听
        this.binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadWordList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter Chip 状态切换监听
        this.binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            this.loadWordList()
        }
    }

    private fun loadWordList() {
        val keyword = this.binding.etSearch.text.toString()
        val isCompleted = this.binding.chipCompleted.isChecked

        val words = this.repository.getWords(
            isCompleted = isCompleted,
            keyword = keyword,
            isAscending = true
        )

        this.adapter.submitList(words)

        if (words.isEmpty()) {
            this.binding.tvEmptyState.visibility = View.VISIBLE
            this.binding.recyclerViewWords.visibility = View.GONE
        } else {
            this.binding.tvEmptyState.visibility = View.GONE
            this.binding.recyclerViewWords.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        this._binding = null
    }
}
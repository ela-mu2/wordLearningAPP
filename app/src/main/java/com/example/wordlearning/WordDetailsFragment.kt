package com.example.wordlearning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.databinding.FragmentWordDetailsBinding

/**
 * 单词详情 Fragment，显示单词详情并提供编辑、删除与切换完成状态功能
 */
class WordDetailsFragment : Fragment() {

    private var _binding: FragmentWordDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: WordDetailsFragmentArgs by navArgs()
    private lateinit var repository: WordRepository
    private var currentWord: WordEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        this._binding = FragmentWordDetailsBinding.inflate(inflater, container, false)
        return this.binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        this.repository = WordRepository.getInstance(requireContext())
        val wordId = this.args.wordId
        this.currentWord = this.repository.getWordById(wordId)

        if (this.currentWord == null) {
            showToast("Word not found")
            findNavController().popBackStack()
            return
        }

        this.setupToolbar()
        this.setupViews()
        this.setupListeners()
    }

    private fun setupToolbar() {
        this.binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupViews() {
        val word = this.currentWord ?: return

        this.binding.tvDetailTitle.text = word.title
        this.binding.tvDetailMeaning.text = word.meaning

        if (word.synonyms.isNotBlank()) {
            this.binding.tvDetailSynonyms.text = word.synonyms
        } else {
            this.binding.tvDetailSynonyms.text = "None"
        }

        if (word.details.isNotBlank()) {
            this.binding.tvDetailNotes.text = word.details
        } else {
            this.binding.tvDetailNotes.text = "None"
        }

        this.updateStatusUi(word.isCompleted)
    }

    private fun updateStatusUi(isCompleted: Boolean) {
        if (isCompleted) {
            this.binding.chipDetailStatus.text = "Completed"
            this.binding.chipDetailStatus.setChipBackgroundColorResource(R.color.sky_blue_light)
            this.binding.btnToggleStatus.text = "Mark as Learning"
        } else {
            this.binding.chipDetailStatus.text = "Learning"
            this.binding.chipDetailStatus.setChipBackgroundColorResource(R.color.sky_blue_container)
            this.binding.btnToggleStatus.text = "Mark as Completed"
        }
    }

    private fun setupListeners() {
        val word = this.currentWord ?: return

        // 切换学习状态
        this.binding.btnToggleStatus.setOnSingleClickListener {
            val updatedStatus = this.repository.toggleWordStatus(word.id)
            word.isCompleted = updatedStatus
            this.updateStatusUi(updatedStatus)
            val msg = if (updatedStatus) "Marked as Completed" else "Marked as Learning"
            showToast(msg)
        }

        // 编辑单词
        this.binding.btnEditWord.setOnSingleClickListener {
            val action = WordDetailsFragmentDirections.actionWordDetailsFragmentToAddEditWordFragment(
                wordId = word.id
            )
            findNavController().navigate(action)
        }

        // 删除单词
        this.binding.btnDeleteWord.setOnSingleClickListener {
            showConfirmDialog(
                title = "Delete Word",
                message = "Are you sure you want to delete '${word.title}'?",
                positiveText = "Delete",
                negativeText = "Cancel"
            ) {
                this.repository.deleteWord(word.id)
                showToast("Word deleted successfully")
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        this._binding = null
    }
}
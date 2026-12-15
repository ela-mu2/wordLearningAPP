package com.example.wordlearning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.databinding.FragmentAddEditWordBinding

/**
 * 新增与编辑单词 Fragment，借助 Room Repository 校验输入表单并保存单词数据
 */
class AddEditWordFragment : Fragment() {

    private var _binding: FragmentAddEditWordBinding? = null
    private val binding get() = _binding!!

    private val args: AddEditWordFragmentArgs by navArgs()
    private lateinit var repository: WordRepository
    private var editingWord: WordEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        this._binding = FragmentAddEditWordBinding.inflate(inflater, container, false)
        return this.binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        this.repository = WordRepository.getInstance(requireContext())
        val editWordId = this.args.wordId
        if (editWordId > 0) {
            this.editingWord = this.repository.getWordById(editWordId)
        }

        this.setupToolbar()
        this.setupForm()
        this.setupListeners()
    }

    private fun setupToolbar() {
        this.binding.toolbar.title = if (this.editingWord != null) "Edit Word" else "Add Word"
        this.binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupForm() {
        val word = this.editingWord
        if (word != null) {
            this.binding.etTitle.setText(word.title)
            this.binding.etMeaning.setText(word.meaning)
            this.binding.etSynonyms.setText(word.synonyms)
            this.binding.etDetails.setText(word.details)
            this.binding.btnSave.text = "Update Word"
        } else {
            this.binding.btnSave.text = "Save Word"
        }
    }

    private fun setupListeners() {
        this.binding.btnCancel.setOnSingleClickListener {
            findNavController().popBackStack()
        }

        this.binding.btnSave.setOnSingleClickListener {
            val title = this.binding.etTitle.text.toString().trim()
            val meaning = this.binding.etMeaning.text.toString().trim()
            val synonyms = this.binding.etSynonyms.text.toString().trim()
            val details = this.binding.etDetails.text.toString().trim()

            if (title.isEmpty() || meaning.isEmpty()) {
                showToast("Word title and meaning cannot be empty")
                return@setOnSingleClickListener
            }

            val currentEditingWord = this.editingWord
            if (currentEditingWord != null) {
                currentEditingWord.title = title
                currentEditingWord.meaning = meaning
                currentEditingWord.synonyms = synonyms
                currentEditingWord.details = details
                this.repository.updateWord(currentEditingWord)
                showToast("Word updated successfully")
            } else {
                this.repository.addWord(
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details
                )
                showToast("Word added successfully")
            }

            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        this._binding = null
    }
}
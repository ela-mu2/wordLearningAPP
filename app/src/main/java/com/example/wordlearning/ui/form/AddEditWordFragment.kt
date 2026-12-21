
package com.example.wordlearning.ui.form

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.R
import com.example.wordlearning.data.WordEntity
import com.example.wordlearning.data.WordRepository

class AddEditWordFragment : Fragment() {

    private val args: AddEditWordFragmentArgs by navArgs()

    private lateinit var repository: WordRepository

    private var existingWord: WordEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_edit_word,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = WordRepository.getInstance(requireContext())

        // Connect XML components
        val titleInput = view.findViewById<EditText>(R.id.etTitle)
        val meaningInput = view.findViewById<EditText>(R.id.etMeaning)
        val synonymsInput = view.findViewById<EditText>(R.id.etSynonyms)
        val detailsInput = view.findViewById<EditText>(R.id.etDetails)

        val formTitle = view.findViewById<TextView>(R.id.tvFormTitle)
        val saveButton = view.findViewById<Button>(R.id.btnSaveWord)

        val wordId = args.wordId

        // Check Add Mode or Edit Mode
        if (wordId == -1) {

            // Add Mode
            formTitle.text = "Add New Word"
            saveButton.text = "Add"

        } else {

            // Edit Mode
            formTitle.text = "Update Word"
            saveButton.text = "Update"
            //从 Room Database 读取原本的 Word，再填入 EditText
            existingWord = repository.getWordById(wordId)

            if (existingWord == null) {
                Toast.makeText(
                    requireContext(),
                    "Word not found",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().navigateUp()
                return
            }

            // Fill in existing word data
            titleInput.setText(existingWord?.title)
            meaningInput.setText(existingWord?.meaning)
            synonymsInput.setText(existingWord?.synonyms)
            detailsInput.setText(existingWord?.details)
        }

        // Save Button
        saveButton.setOnClickListener {

            val title = titleInput.text.toString().trim()
            val meaning = meaningInput.text.toString().trim()
            val synonyms = synonymsInput.text.toString().trim()
            val details = detailsInput.text.toString().trim()

            // Validate required fields
            if (title.isEmpty()) {
                titleInput.error = "Please enter a title"
                titleInput.requestFocus()
                return@setOnClickListener
            }

            if (meaning.isEmpty()) {
                meaningInput.error = "Please enter the meaning"
                meaningInput.requestFocus()
                return@setOnClickListener
            }
            //不读取旧资料
            // 输入框保持空白
            //使用 repository.addWord() 新增资料
            if (wordId == -1) {

                // Add New Word
                repository.addWord(
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details
                )

                Toast.makeText(
                    requireContext(),
                    "Word added successfully",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Update Existing Word
                val oldWord = existingWord ?: return@setOnClickListener

                val updatedWord = oldWord.copy(
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details
                )

                repository.updateWord(updatedWord)

                Toast.makeText(
                    requireContext(),
                    "Word updated successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Return to previous page
            findNavController().navigateUp()
        }
    }
}

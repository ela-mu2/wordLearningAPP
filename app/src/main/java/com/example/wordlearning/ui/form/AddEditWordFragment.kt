package com.example.wordlearning.ui.form
// SM
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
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

        this.repository = WordRepository.getInstance(requireContext())

        val titleInput = view.findViewById<EditText>(R.id.etTitle)
        val meaningInput = view.findViewById<EditText>(R.id.etMeaning)
        val synonymsInput = view.findViewById<EditText>(R.id.etSynonyms)
        val detailsInput = view.findViewById<EditText>(R.id.etDetails)

        val btnBack = view.findViewById<ImageButton>(R.id.btnBack)
        val formTitle = view.findViewById<TextView>(R.id.tvFormTitle)
        val saveButton = view.findViewById<Button>(R.id.btnSaveWord)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val wordId = this.args.wordId

        if (wordId == -1) {
            formTitle.text = "Add New Word"
            saveButton.text = "Add"
        } else {
            formTitle.text = "Update Word"
            saveButton.text = "Update"

            this.existingWord = this.repository.getWordById(wordId)

            if (this.existingWord == null) {
                Toast.makeText(
                    requireContext(),
                    "Word not found",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().navigateUp()
                return
            }

            titleInput.setText(this.existingWord?.title)
            meaningInput.setText(this.existingWord?.meaning)
            synonymsInput.setText(this.existingWord?.synonyms)
            detailsInput.setText(this.existingWord?.details)
        }

        saveButton.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val meaning = meaningInput.text.toString().trim()
            val synonyms = synonymsInput.text.toString().trim()
            val details = detailsInput.text.toString().trim()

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

            if (wordId == -1) {
                this.repository.addWord(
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
                val oldWord = this.existingWord ?: return@setOnClickListener

                val updatedWord = oldWord.copy(
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details
                )

                this.repository.updateWord(updatedWord)

                Toast.makeText(
                    requireContext(),
                    "Word updated successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }

            findNavController().navigateUp()
        }
    }
}

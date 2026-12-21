package com.example.wordlearning.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.R
import com.example.wordlearning.data.WordRepository

class WordDetailsFragment : Fragment() {

    private val args: WordDetailsFragmentArgs by navArgs()

    private lateinit var repository: WordRepository

    private var currentWordId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_word_details,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        this.currentWordId = this.args.wordId
        this.repository = WordRepository.getInstance(requireContext())

        view.findViewById<ImageButton>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        this.loadWordDetails(view)

        view.findViewById<View>(R.id.doneButton).setOnClickListener {
            this.showDoneConfirmation()
        }

        view.findViewById<View>(R.id.updateButton).setOnClickListener {
            findNavController().navigate(
                WordDetailsFragmentDirections.actionWordDetailsFragmentToAddEditWordFragment(this.currentWordId)
            )
        }

        view.findViewById<View>(R.id.deleteButton).setOnClickListener {
            this.showDeleteConfirmation()
        }
    }

    override fun onResume() {
        super.onResume()
        this.view?.let { currentView ->
            this.loadWordDetails(currentView)
        }
    }

    private fun loadWordDetails(view: View) {
        val word = this.repository.getWordById(this.currentWordId)
        if (word != null) {
            view.findViewById<TextView>(R.id.wordTitleText).text = word.title
            view.findViewById<TextView>(R.id.meaningText).text = word.meaning
            view.findViewById<TextView>(R.id.synonymsText).text = if (word.synonyms.isNotBlank()) word.synonyms else "None"
            view.findViewById<TextView>(R.id.detailsText).text = if (word.details.isNotBlank()) word.details else "None"
            view.findViewById<TextView>(R.id.doneButton).text = if (word.isCompleted) "Undone" else "Done"
        } else {
            Toast.makeText(
                requireContext(),
                "Word not found",
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }
    }

    private fun showDoneConfirmation() {
        val word = this.repository.getWordById(this.currentWordId) ?: return
        val isCompleted = word.isCompleted

        val title = if (isCompleted) "Mark as Undone" else "Mark as Completed"
        val message = if (isCompleted) {
            "Are you sure you want to mark this word as undone?"
        } else {
            "Are you sure you want to mark this word as completed?"
        }
        val toastMessage = if (isCompleted) {
            "Word moved to New Words"
        } else {
            "Word moved to Completed"
        }

        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
                this.repository.toggleWordStatus(this.currentWordId)
                Toast.makeText(
                    requireContext(),
                    toastMessage,
                    Toast.LENGTH_SHORT
                ).show()
                findNavController().navigateUp()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Delete")
            .setMessage("Are you sure you want to delete this word?")
            .setPositiveButton("Delete") { _, _ ->
                this.repository.deleteWord(this.currentWordId)
                Toast.makeText(
                    requireContext(),
                    "Word deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()
                findNavController().navigateUp()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

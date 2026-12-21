package com.example.wordlearning.ui.details

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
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

        currentWordId = args.wordId

        repository = WordRepository.getInstance(requireContext())

        // Load and display word data
        loadWordDetails(view)

        // Done button
        view.findViewById<View>(R.id.doneButton).setOnClickListener {
            showDoneConfirmation()
        }

        // Update button
        view.findViewById<View>(R.id.updateButton).setOnClickListener {
            val bundle = Bundle().apply {
                putInt("wordId", currentWordId)
            }

            findNavController().navigate(
                R.id.action_wordDetailsFragment_to_addEditWordFragment,
                bundle
            )
        }

        // Delete button
        view.findViewById<View>(R.id.deleteButton).setOnClickListener {
            showDeleteConfirmation()
        }
    }

    override fun onResume() {
        super.onResume()

        view?.let { currentView ->
            loadWordDetails(currentView)
        }
    }

    // Get word data from Repository and display it
    private fun loadWordDetails(view: View) {

        val word = repository.getWordById(currentWordId)

        if (word != null) {

            view.findViewById<TextView>(R.id.wordTitleText).text =
                word.title

            view.findViewById<TextView>(R.id.meaningText).text =
                word.meaning

            view.findViewById<TextView>(R.id.synonymsText).text =
                word.synonyms

            view.findViewById<TextView>(R.id.detailsText).text =
                word.details

        } else {
            Toast.makeText(
                requireContext(),
                "Word not found",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
        }
    }

    // Show confirmation before marking word as completed
    private fun showDoneConfirmation() {

        AlertDialog.Builder(requireContext())
            .setTitle("Mark as Completed")
            .setMessage("Are you sure you want to mark this word as completed?")
            .setPositiveButton("Yes") { _, _ ->

                repository.toggleWordStatus(currentWordId)

                Toast.makeText(
                    requireContext(),
                    "Word moved to Completed",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().navigateUp()
            }
            .setNegativeButton("No", null)
            .show()
    }

    // Show confirmation before deleting word
    private fun showDeleteConfirmation() {

        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Delete")
            .setMessage("Are you sure you want to delete this word?")
            .setPositiveButton("Delete") { _, _ ->

                repository.deleteWord(currentWordId)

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

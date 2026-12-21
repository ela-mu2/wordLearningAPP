package com.example.wordlearning.ui.details
// SM
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.R
import com.example.wordlearning.data.WordRepository
import com.example.wordlearning.utils.showConfirmDialog

/**
 * 单词详情展示 Fragment [UI 层]
 * SafeArgs 传值 + 操作二次确认弹窗
 */
class WordDetailsFragment : Fragment() {

    // 接收 SafeArgs 传参 wordId [SafeArgs]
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

        // 返回按钮回退上一页 [Navigation]
        view.findViewById<ImageButton>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        this.loadWordDetails(view)

        // 切换完成状态 [二次确认]
        view.findViewById<View>(R.id.doneButton).setOnClickListener {
            this.showDoneConfirmation()
        }

        // 跳转编辑表单 [页面导航]
        view.findViewById<View>(R.id.updateButton).setOnClickListener {
            findNavController().navigate(
                WordDetailsFragmentDirections.actionWordDetailsFragmentToAddEditWordFragment(this.currentWordId)
            )
        }

        // 删除当前单词 [二次确认]
        view.findViewById<View>(R.id.deleteButton).setOnClickListener {
            this.showDeleteConfirmation()
        }
    }

    // 重获焦点时刷新最新详情 [数据同步]
    override fun onResume() {
        super.onResume()
        this.view?.let { currentView ->
            this.loadWordDetails(currentView)
        }
    }

    // 根据 ID 从 Repository 加载并渲染单词 [数据加载]
    private fun loadWordDetails(view: View) {
        val word = this.repository.getWordById(this.currentWordId)
        if (word != null) {
            view.findViewById<TextView>(R.id.wordTitleText).text = word.title
            view.findViewById<TextView>(R.id.meaningText).text = word.meaning
            view.findViewById<TextView>(R.id.synonymsText).text = if (word.synonyms.isNotBlank()) word.synonyms else "None"
            view.findViewById<TextView>(R.id.detailsText).text = if (word.details.isNotBlank()) word.details else "None"
            view.findViewById<TextView>(R.id.doneButton).text = if (word.isCompleted) "Undone" else "Done"
        } else {
            // 防空判空兜底，找不到记录自动退出 [容错机制]
            Toast.makeText(
                requireContext(),
                "Word not found",
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }
    }

    // 弹出状态切换确认框 [ConfirmDialog 封装]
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

        showConfirmDialog(
            title = title,
            message = message,
            positiveText = "Yes",
            negativeText = "No"
        ) {
            // 回调中更新数据库并导航回退 [Lambda 回调]
            this.repository.toggleWordStatus(this.currentWordId)
            Toast.makeText(
                requireContext(),
                toastMessage,
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }
    }

    // 弹出删除确认框 [ConfirmDialog 封装]
    private fun showDeleteConfirmation() {
        showConfirmDialog(
            title = "Confirm Delete",
            message = "Are you sure you want to delete this word?",
            positiveText = "Delete"
        ) {
            // 异步从数据库删除记录并回退上一页 [删除操作]
            this.repository.deleteWord(this.currentWordId)
            Toast.makeText(requireContext(), "Word deleted successfully", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }
}

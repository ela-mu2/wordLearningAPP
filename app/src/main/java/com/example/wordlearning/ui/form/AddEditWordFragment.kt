// 负责人：成员 D
package com.example.wordlearning.ui.form

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.R

/**
 * 新增/编辑单词 Fragment（占位存根，由成员 D 负责具体实现）
 */
class AddEditWordFragment : Fragment() {

    private val args: AddEditWordFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val editWordId = this.args.wordId
        return inflater.inflate(R.layout.fragment_add_edit_word, container, false)
    }
}
// 负责人：成员 D
package com.example.wordlearning.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.wordlearning.R

/**
 * 单词详情 Fragment（占位存根，由成员 D 负责具体实现）
 */
class WordDetailsFragment : Fragment() {

    private val args: WordDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val currentWordId = this.args.wordId
        return inflater.inflate(R.layout.fragment_word_details, container, false)
    }
}
// 负责人：成员 B & C
package com.example.wordlearning.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wordlearning.R

/**
 * 单词主列表 Fragment（占位存根，由成员 B & C 负责具体实现）
 */
class WordListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_word_list, container, false)
    }
}
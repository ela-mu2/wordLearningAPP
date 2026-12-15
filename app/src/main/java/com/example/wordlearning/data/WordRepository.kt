package com.example.wordlearning.data

import android.content.Context

/**
 * 单词数据仓库类 (Room Repository) - 成员 A
 */
class WordRepository(context: Context) {

    private val wordDao: WordDao = WordDatabase.getDatabase(context).wordDao()

    companion object {
        @Volatile
        private var INSTANCE: WordRepository? = null

        fun getInstance(context: Context): WordRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = WordRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * 根据完成状态与关键字获取单词列表
     */
    fun getWords(isCompleted: Boolean, keyword: String = "", isAscending: Boolean = true): List<WordEntity> {
        val cleanKeyword = keyword.trim()
        return this.wordDao.getWords(
            isCompleted = isCompleted,
            keyword = cleanKeyword,
            isAscending = isAscending
        )
    }

    /**
     * 根据 ID 获取单词详情
     */
    fun getWordById(id: Int): WordEntity? {
        return this.wordDao.getWordById(id)
    }

    /**
     * 新增单词
     */
    fun addWord(title: String, meaning: String, synonyms: String, details: String) {
        val newWord = WordEntity(
            title = title,
            meaning = meaning,
            synonyms = synonyms,
            details = details,
            isCompleted = false
        )
        this.wordDao.insertWord(newWord)
    }

    /**
     * 更新已有单词
     */
    fun updateWord(updatedWord: WordEntity) {
        this.wordDao.updateWord(updatedWord)
    }

    /**
     * 删除指定 ID 的单词
     */
    fun deleteWord(id: Int) {
        this.wordDao.deleteWordById(id)
    }

    /**
     * 切换单词的完成状态
     */
    fun toggleWordStatus(id: Int): Boolean {
        val target = this.getWordById(id)
        if (target != null) {
            target.isCompleted = !target.isCompleted
            this.wordDao.updateWord(target)
            return target.isCompleted
        }
        return false
    }
}
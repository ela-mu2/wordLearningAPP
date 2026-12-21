package com.example.wordlearning.data
// PJ
import android.content.Context

/**
 * 统一数据仓库入口 [单一职责]
 * 双重检查锁单例 + 屏蔽 Room DAO 细节
 */
class WordRepository(context: Context) {

    private val wordDao: WordDao = WordDatabase.getDatabase(context).wordDao()

    companion object {
        @Volatile
        private var INSTANCE: WordRepository? = null

        // 单例模式获取 Repository [单例]
        fun getInstance(context: Context): WordRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = WordRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }

    // 清空前后空格并转发 DAO 查询 [封装]
    fun getWords(isCompleted: Boolean, keyword: String = "", isAscending: Boolean = true): List<WordEntity> {
        val cleanKeyword = keyword.trim()
        return this.wordDao.getWords(
            isCompleted = isCompleted,
            keyword = cleanKeyword,
            isAscending = isAscending
        )
    }

    // 根据 ID 查询单一记录
    fun getWordById(id: Int): WordEntity? {
        return this.wordDao.getWordById(id)
    }

    // 组装 Entity 并调用 DAO 插入 [新增]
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

    // 转发 DAO 更新已有实体 [更新]
    fun updateWord(updatedWord: WordEntity) {
        this.wordDao.updateWord(updatedWord)
    }

    // 按 ID 转发 DAO 删除 [删除]
    fun deleteWord(id: Int) {
        this.wordDao.deleteWordById(id)
    }

    // 状态翻转逻辑二次封装 [业务封装]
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

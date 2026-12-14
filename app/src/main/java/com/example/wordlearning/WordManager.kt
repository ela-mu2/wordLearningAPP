package com.example.wordlearning

/**
 * 单词数据模型（替代 Room Entity）
 */
data class WordItem(
    val id: Int,
    var title: String,
    var meaning: String,
    var synonyms: String,
    var details: String,
    var isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * 全局内存数据管理（替代 DAO + Database + Repository）
 * 全组同学直接通过 WordManager.xxx() 调用，无需任何数据库配置
 */
object WordManager {

    private var nextId = 4

    // 预置几条演示数据，方便一运行就能看到列表效果
    private val wordList = mutableListOf(
        WordItem(1, "Ephemeral", "短暂的，朝生暮死的", "transient, fleeting", "Lasting for a very short time.", false),
        WordItem(2, "Serendipity", "意外发现珍奇事物的运气", "chance, fortune", "The occurrence of events by chance in a happy way.", false),
        WordItem(3, "Resilient", "有弹性的，能迅速恢复的", "strong, flexible", "Able to withstand or recover quickly from difficult conditions.", true)
    )

    /**
     * 根据完成状态与关键字筛选单词列表
     */
    fun getWords(isCompleted: Boolean, keyword: String = "", isAscending: Boolean = true): List<WordItem> {
        val cleanKeyword = keyword.trim().lowercase()
        val filtered = this.wordList.filter { item ->
            val matchStatus = item.isCompleted == isCompleted
            val matchKeyword = if (cleanKeyword.isEmpty()) {
                true
            } else {
                item.title.lowercase().contains(cleanKeyword) || item.meaning.lowercase().contains(cleanKeyword)
            }
            matchStatus && matchKeyword
        }

        return if (isAscending) {
            filtered.sortedBy { it.title.lowercase() }
        } else {
            filtered.sortedByDescending { it.title.lowercase() }
        }
    }

    /**
     * 根据 ID 获取单词详情
     */
    fun getWordById(id: Int): WordItem? {
        return this.wordList.find { it.id == id }
    }

    /**
     * 新增单词
     */
    fun addWord(title: String, meaning: String, synonyms: String, details: String) {
        val newWord = WordItem(
            id = this.nextId,
            title = title,
            meaning = meaning,
            synonyms = synonyms,
            details = details
        )
        this.nextId += 1
        this.wordList.add(0, newWord)
    }

    /**
     * 更新已有单词
     */
    fun updateWord(updatedWord: WordItem) {
        val index = this.wordList.indexOfFirst { it.id == updatedWord.id }
        if (index != -1) {
            this.wordList[index] = updatedWord
        }
    }

    /**
     * 删除指定 ID 的单词
     */
    fun deleteWord(id: Int) {
        this.wordList.removeAll { it.id == id }
    }

    /**
     * 切换单词的完成状态
     */
    fun toggleWordStatus(id: Int): Boolean {
        val target = this.getWordById(id)
        if (target != null) {
            target.isCompleted = !target.isCompleted
            return target.isCompleted
        }
        return false
    }
}
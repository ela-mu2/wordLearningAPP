package com.example.wordlearning.data
// PJ
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

/**
 * 单词数据访问接口 (Room DAO)
 */
@Dao
interface WordDao {

    /**
     * 根据完成状态与关键字筛选单词列表
     */
    @Query("""
        SELECT * FROM words 
        WHERE isCompleted = :isCompleted 
        AND (LOWER(title) LIKE '%' || LOWER(:keyword) || '%' OR LOWER(meaning) LIKE '%' || LOWER(:keyword) || '%')
        ORDER BY 
            CASE WHEN :isAscending = 1 THEN LOWER(title) END ASC,
            CASE WHEN :isAscending = 0 THEN LOWER(title) END DESC
    """)
    fun getWords(isCompleted: Boolean, keyword: String, isAscending: Boolean = true): List<WordEntity>

    /**
     * 根据 ID 获取单词详情
     */
    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    fun getWordById(id: Int): WordEntity?

    /**
     * 插入新单词
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertWord(word: WordEntity): Long

    /**
     * 批量插入单词（用于预置数据，避免重复）
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertWords(words: List<WordEntity>): List<Long>

    /**
     * 更新已有单词
     */
    @Update
    fun updateWord(word: WordEntity): Int

    /**
     * 删除指定单词
     */
    @Delete
    fun deleteWord(word: WordEntity): Int

    /**
     * 根据 ID 删除单词
     */
    @Query("DELETE FROM words WHERE id = :id")
    fun deleteWordById(id: Int): Int
}

package com.example.wordlearning.data
// PJ
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

/**
 * 数据库 SQL 操作接口 [接口解耦]
 * 模糊搜索 + 动态升降序 SQL
 */
@Dao
interface WordDao {

    // 状态过滤 + 忽略大小写模糊搜索 + 动态排序
    @Query("""
        SELECT * FROM words 
        WHERE isCompleted = :isCompleted 
        AND (LOWER(title) LIKE '%' || LOWER(:keyword) || '%' OR LOWER(meaning) LIKE '%' || LOWER(:keyword) || '%')
        ORDER BY 
            CASE WHEN :isAscending = 1 THEN LOWER(title) END ASC,
            CASE WHEN :isAscending = 0 THEN LOWER(title) END DESC
    """)
    fun getWords(isCompleted: Boolean, keyword: String, isAscending: Boolean = true): List<WordEntity>

    // 主键查单条记录，用于详情或编辑
    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    fun getWordById(id: Int): WordEntity?

    // 插入新单词，冲突时替换 [新增]
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertWord(word: WordEntity): Long

    // 预置数据批量插入，忽略重复项 [初始化]
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertWords(words: List<WordEntity>): List<Long>

    // 更新单词，返回影响行数 [更新]
    @Update
    fun updateWord(word: WordEntity): Int

    // 实体删除 [删除]
    @Delete
    fun deleteWord(word: WordEntity): Int

    // ID 直接删除 [安全删除]
    @Query("DELETE FROM words WHERE id = :id")
    fun deleteWordById(id: Int): Int
}

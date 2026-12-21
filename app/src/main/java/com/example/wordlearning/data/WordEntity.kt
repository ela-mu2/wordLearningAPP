package com.example.wordlearning.data
// PJ
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * words 表数据结构 [封装]
 * data class 配合 DiffUtil 比较内容
 */
@Entity(tableName = "words")
data class WordEntity(
    // id=0 触发 SQLite 自动增长主键 [主键自增]
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var title: String,
    var meaning: String,
    var synonyms: String,
    var details: String,
    var isCompleted: Boolean = false,
    // 时间戳记录创建顺序，用于日期排序
    val createdAt: Long = System.currentTimeMillis()
)

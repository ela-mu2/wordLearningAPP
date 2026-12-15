package com.example.wordlearning.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单词数据表实体类 (Room Entity) - 成员 A
 */
@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var title: String,
    var meaning: String,
    var synonyms: String,
    var details: String,
    var isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
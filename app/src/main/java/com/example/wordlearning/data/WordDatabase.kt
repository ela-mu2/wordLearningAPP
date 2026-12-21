package com.example.wordlearning.data
// PJ

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.concurrent.Executors

/**
 * Room 数据库实例与建表 [单例]
 * 双重检查锁单例 + 建表异步预置数据
 */
@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class WordDatabase : RoomDatabase() {

    // 暴露 DAO 接口 [接口解耦]
    abstract fun wordDao(): WordDao

    companion object {
        // Volatile 保证多线程可见性 [单例]
        @Volatile
        private var INSTANCE: WordDatabase? = null

        // 双重检查锁获取单例 [线程安全]
        fun getDatabase(context: Context): WordDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordDatabase::class.java,
                    "word_database"
                )
                .allowMainThreadQueries()
                // 建表成功后回调，异步插入初始单词 [数据预置]
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Executors.newSingleThreadExecutor().execute {
                            val dao = getDatabase(context).wordDao()
                            val now = System.currentTimeMillis()
                            val day = 24 * 60 * 60 * 1000L
                            val presetWords = listOf(
                                WordEntity(id = 1, title = "Ephemeral", meaning = "短暂的，朝生暮死的", synonyms = "transient, fleeting", details = "Lasting for a very short time.", isCompleted = false, createdAt = now - 11 * day),
                                WordEntity(id = 2, title = "Serendipity", meaning = "意外发现珍奇事物的运气", synonyms = "chance, fortune", details = "The occurrence of events by chance in a happy way.", isCompleted = false, createdAt = now - 10 * day),
                                WordEntity(id = 3, title = "Resilient", meaning = "有弹性的，能迅速恢复的", synonyms = "strong, flexible", details = "Able to withstand or recover quickly from difficult conditions.", isCompleted = true, createdAt = now - 9 * day),
                                WordEntity(id = 4, title = "Ubiquitous", meaning = "无处不在的，普遍存在的", synonyms = "omnipresent, pervasive", details = "Present, appearing, or found everywhere.", isCompleted = false, createdAt = now - 8 * day),
                                WordEntity(id = 5, title = "Pragmatic", meaning = "务实的，实用主义的", synonyms = "practical, realistic", details = "Dealing with things sensibly and realistically.", isCompleted = false, createdAt = now - 7 * day),
                                WordEntity(id = 6, title = "Eloquent", meaning = "雄辩的，有口才的", synonyms = "articulate, expressive", details = "Fluent or persuasive in speaking or writing.", isCompleted = false, createdAt = now - 6 * day),
                                WordEntity(id = 7, title = "Ambiguous", meaning = "模棱两可的，含糊不清的", synonyms = "vague, unclear", details = "Open to more than one interpretation.", isCompleted = false, createdAt = now - 5 * day),
                                WordEntity(id = 8, title = "Meticulous", meaning = "一丝不苟的，极注意细节的", synonyms = "thorough, careful", details = "Showing great attention to detail; very careful and precise.", isCompleted = false, createdAt = now - 4 * day),
                                WordEntity(id = 9, title = "Altruistic", meaning = "利他的，无私的", synonyms = "selfless, charitable", details = "Showing a disinterested and selfless concern for the well-being of others.", isCompleted = false, createdAt = now - 3 * day),
                                WordEntity(id = 10, title = "Lucid", meaning = "清晰易懂的，神志清醒的", synonyms = "clear, coherent", details = "Expressed clearly; easy to understand.", isCompleted = false, createdAt = now - 2 * day),
                                WordEntity(id = 11, title = "Cacophony", meaning = "刺耳的声音，不和谐的音调", synonyms = "noise, discord", details = "A harsh, discordant mixture of sounds.", isCompleted = false, createdAt = now - 1 * day),
                                WordEntity(id = 12, title = "Quintessential", meaning = "典型的，精髓的", synonyms = "typical, classic", details = "Representing the most perfect or typical example of a quality or class.", isCompleted = false, createdAt = now)
                            )
                            dao.insertWords(presetWords)
                        }
                    }
                })
                .build()

                INSTANCE = instance
                instance
            }
        }
    }
}

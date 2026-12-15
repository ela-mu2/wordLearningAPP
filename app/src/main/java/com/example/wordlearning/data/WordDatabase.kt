package com.example.wordlearning.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.concurrent.Executors

/**
 * 单词 Room 数据库类 (Room Database) - 成员 A
 */
@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class WordDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: WordDatabase? = null

        fun getDatabase(context: Context): WordDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordDatabase::class.java,
                    "word_database"
                )
                .allowMainThreadQueries()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Executors.newSingleThreadExecutor().execute {
                            val dao = getDatabase(context).wordDao()
                            dao.insertWord(
                                WordEntity(
                                    id = 1,
                                    title = "Ephemeral",
                                    meaning = "短暂的，朝生暮死的",
                                    synonyms = "transient, fleeting",
                                    details = "Lasting for a very short time.",
                                    isCompleted = false
                                )
                            )
                            dao.insertWord(
                                WordEntity(
                                    id = 2,
                                    title = "Serendipity",
                                    meaning = "意外发现珍奇事物的运气",
                                    synonyms = "chance, fortune",
                                    details = "The occurrence of events by chance in a happy way.",
                                    isCompleted = false
                                )
                            )
                            dao.insertWord(
                                WordEntity(
                                    id = 3,
                                    title = "Resilient",
                                    meaning = "有弹性的，能迅速恢复的",
                                    synonyms = "strong, flexible",
                                    details = "Able to withstand or recover quickly from difficult conditions.",
                                    isCompleted = true
                                )
                            )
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
package com.example.myapplication1

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication1.dao.NoteDao
import com.example.myapplication1.dao.NoteTagDao
import com.example.myapplication1.dao.TagDao
import com.example.myapplication1.dao.UserDao
import com.example.myapplication1.model.Note
import com.example.myapplication1.model.NoteTag
import com.example.myapplication1.model.Tag
import com.example.myapplication1.model.User

@Database(entities = [User::class, Note::class, Tag::class, NoteTag::class], version = 1 , exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
    abstract fun noteTagDao(): NoteTagDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "note_app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
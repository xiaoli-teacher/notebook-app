package com.example.myapplication1.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication1.model.NoteTag
import com.example.myapplication1.model.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteTagDao {
    @Insert
    suspend fun insertNoteTag(noteTag: NoteTag)
    @Query("SELECT * FROM notetag WHERE note_id = :noteId")
    fun getTagsForNote(noteId: Int): Flow<List<NoteTag>>

    // 获取所有的 NoteTag 数据
    @Query("SELECT * FROM NoteTag")
    fun getAllNoteTags(): Flow<List<NoteTag>>
}
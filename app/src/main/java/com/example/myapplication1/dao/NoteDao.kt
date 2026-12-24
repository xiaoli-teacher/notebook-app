package com.example.myapplication1.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myapplication1.model.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert
    suspend fun insertNote(note: Note)

    @Update
    suspend fun updateNote(note: Note)

    @Query("SELECT * FROM note WHERE noteId = :noteId")
    fun getNoteById(noteId: Int): Flow<Note?>

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM note WHERE noteId = :noteId")
    suspend fun deleteNoteById(noteId: Int)

    @Query("SELECT * FROM note WHERE user_id = :userId ORDER BY created_at DESC")
    suspend fun getNotesByUser(userId: Int): List<Note>

    @Query("SELECT * FROM note ORDER BY created_at DESC")
    suspend fun getAllNotes(): List<Note>


    @Query("SELECT * FROM note WHERE title LIKE :query ORDER BY created_at DESC")
    suspend fun searchNotesByTitle(query: String): List<Note>

    @Query("DELETE FROM note")
    suspend fun deleteAllNotes()

    @Query("DELETE FROM note WHERE user_id = :userId")
    suspend fun deleteNotesByUser(userId: Int)

}

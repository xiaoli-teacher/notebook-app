package com.example.myapplication1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication1.AppDatabase
import com.example.myapplication1.dao.NoteDao
import com.example.myapplication1.dao.NoteTagDao
import com.example.myapplication1.dao.TagDao
import com.example.myapplication1.model.Note
import com.example.myapplication1.model.NoteTag
import com.example.myapplication1.model.Tag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val noteDao: NoteDao = AppDatabase.getDatabase(application).noteDao()
    private val tagDao: TagDao = AppDatabase.getDatabase(application).tagDao() // TagDao
    private val noteTagDao: NoteTagDao = AppDatabase.getDatabase(application).noteTagDao() // NoteTagDao

    // 删除笔记的逻辑
    fun deleteNote(noteId: Int, onRefreshNotes: () -> Unit) {
        // 在后台线程中删除笔记
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.deleteNoteById(noteId)  // 删除笔记
            withContext(Dispatchers.Main) {
                onRefreshNotes()  // 删除后刷新笔记列表
            }
        }
    }

    // 获取笔记的 Flow<Note?> 数据
    fun getNoteById(noteId: Int): Flow<Note?> {
        return noteDao.getNoteById(noteId)
    }

    // 获取所有标签
    fun getAllTags(): Flow<List<Tag>> {
        return tagDao.getAllTags()  // 获取所有标签
    }

    // 保存修改后的笔记
    fun updateNote(note: Note) {
        CoroutineScope(Dispatchers.IO).launch {
            noteDao.updateNote(note)
        }
    }

    // 获取所有的 NoteTag
    fun getAllNoteTags(): Flow<List<NoteTag>> {
        return noteTagDao.getAllNoteTags()  // 查询 NoteTag 表
    }

    // 获取特定笔记的标签（通过 NoteTag 和 Tag 映射）
    fun getTagsForNote(noteId: Int): Flow<List<Tag>> {
        return noteTagDao.getTagsForNote(noteId)
            .flatMapLatest { noteTags ->
                val tagIds = noteTags.map { it.tagId }
                tagDao.getTagsByIds(tagIds) // 获取与这些 tagId 相关的标签
            }
    }
}




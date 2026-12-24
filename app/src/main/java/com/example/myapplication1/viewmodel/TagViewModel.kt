package com.example.myapplication1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication1.AppDatabase
import com.example.myapplication1.dao.TagDao
import com.example.myapplication1.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TagViewModel(application: Application) : AndroidViewModel(application) {

    private val tagDao: TagDao = AppDatabase.getDatabase(application).tagDao()

    // 获取所有标签，返回 Flow
    fun getAllTags(): Flow<List<Tag>> {
        return tagDao.getAllTags() // 返回 Flow 类型
    }

    // 插入标签
    fun insertTag(tag: Tag, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            tagDao.insertTag(tag)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        }
    }

    // 删除标签
    fun deleteTag(tag: Tag, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            tagDao.deleteTag(tag)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        }
    }

    // 更新标签
    fun updateTag(tag: Tag, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            tagDao.updateTag(tag)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        }
    }
}

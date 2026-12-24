package com.example.myapplication1.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication1.model.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Insert
    suspend fun insertTag(tag: Tag)

    @Query("SELECT * FROM tag")
    fun getAllTags(): Flow<List<Tag>>


    @Delete
    suspend fun deleteTag(tag: Tag)

    @Update
    suspend fun updateTag(tag: Tag)

    @Query("SELECT * FROM tag WHERE tagId IN (:tagIds)")
    fun getTagsByIds(tagIds: List<Int>): Flow<List<Tag>>
}
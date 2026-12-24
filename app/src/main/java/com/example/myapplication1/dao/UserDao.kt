package com.example.myapplication1.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication1.model.User

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM user WHERE username = :username LIMIT 1")

    suspend fun getUserByUsername(username: String): User?

    @Update
    suspend fun updateUser(user: User)  // 更新用户的函数
}
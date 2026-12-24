package com.example.myapplication1.ui.theme.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication1.model.Note
import com.example.myapplication1.model.User



@Composable
fun NotesScreen(
    notes: List<Note>,  // 显示当前笔记列表
    onAddNote: (Note) -> Unit,  // 新笔记回调
    user: User,  // 当前用户
    navController: NavController  // NavController
) {
    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteContent by remember { mutableStateOf("") }
    var showMessage by remember { mutableStateOf(false) }  // 用于显示保存成功的消息

    Column(modifier = Modifier.padding(16.dp)) {
        Text("新建笔记", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // 输入标题
        TextField(
            value = newNoteTitle,
            onValueChange = { newNoteTitle = it },
            label = { Text("添加笔记标题") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 输入内容
        TextField(
            value = newNoteContent,
            onValueChange = { newNoteContent = it },
            label = { Text("添加笔记内容") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 保存笔记按钮
        Button(
            onClick = {
                val newNote = Note(
                    title = newNoteTitle,
                    content = newNoteContent,
                    userId = user.userId,  // 从当前用户获取 userId
                    createdAt = System.currentTimeMillis(),  // 当前时间作为创建时间
                    updatedAt = System.currentTimeMillis()   // 当前时间作为更新时间
                )
                onAddNote(newNote)  // 调用添加笔记的回调

                // 清空输入框
                newNoteTitle = ""
                newNoteContent = ""

                // 显示保存成功的消息
                showMessage = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存笔记")
        }

        // 显示保存成功的消息
        if (showMessage) {
            Text(
                "笔记保存成功!",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


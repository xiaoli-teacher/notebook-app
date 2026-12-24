package com.example.myapplication1.ui.theme.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication1.model.Note
import com.example.myapplication1.viewmodel.NoteViewModel

@Composable
fun EditNoteScreen(
    noteId: Int,
    onBack: () -> Unit,
    onSave: (Note) -> Unit
) {
    val noteViewModel: NoteViewModel = viewModel()

    // 使用 collectAsState 来观察 Flow<Note?>，获取 Note 对象
    val note by noteViewModel.getNoteById(noteId).collectAsState(initial = null)

    // 如果笔记为空且还在加载状态，显示加载中界面
    if (note == null) {
        // 可以在这里显示加载界面，避免空白白屏
        Text("加载中...", modifier = Modifier.fillMaxSize(), style = MaterialTheme.typography.bodyLarge)
        return
    }

    // 使用 note?.let 来确保只有在 note 不为空时才进行操作
    var title by remember { mutableStateOf(note?.title ?: "") }  // 如果 note 为 null，则初始化为空字符串
    var content by remember { mutableStateOf(note?.content ?: "") }  // 同上

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        // 标题输入框
        TextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("标题") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 内容输入框
        TextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("内容") },
            modifier = Modifier.fillMaxWidth().height(500.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 保存按钮
        Button(
            onClick = {
                // 使用安全调用来处理可能为 null 的情况
                note?.let {
                    val updatedNote = it.copy(title = title, content = content)  // 如果 note 不为 null，进行更新
                    noteViewModel.updateNote(updatedNote) // 更新数据库中的笔记
                    onSave(updatedNote)  // 调用父组件的回调函数刷新笔记列表
                    onBack()  // 返回到首页
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 返回按钮
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回")
        }
    }
}

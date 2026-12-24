package com.example.myapplication1.ui.theme.screen


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication1.model.Tag
import com.example.myapplication1.viewmodel.TagViewModel

@Composable
fun FavoritesScreen() {
    val tagViewModel: TagViewModel = viewModel()  // 获取 TagViewModel 实例

    // 状态管理
    var tags by remember { mutableStateOf<List<Tag>>(emptyList()) }
    var newTagName by remember { mutableStateOf("") }
    var editTagName by remember { mutableStateOf("") }

    // 弹窗的状态
    var showDialog by remember { mutableStateOf(false) }

    // 收集标签数据（使用 collectAsState 收集 Flow<List<Tag>>）
    val tagsFlow = tagViewModel.getAllTags().collectAsState(initial = emptyList())
    tags = tagsFlow.value  // 将 tags 设置为 Flow 收集到的数据

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // 添加标签按钮
        Button(
            onClick = {
                // 打开弹窗
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("添加标签")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 标签列表
        if (tags.isEmpty()) {
            Text("没有标签，点击下方按钮创建标签！")
        } else {
            LazyColumn {
                items(tags) { tag ->
                    TagItem(
                        tag = tag,
                        onDelete = {
                            tagViewModel.deleteTag(tag) {
                                // 删除成功后刷新标签列表
                                // 使用 collectAsState 自动刷新 UI
                            }
                        },
                        onEdit = {
                            // 打开编辑界面
                            editTagName = tag.name
                        }
                    )
                }
            }
        }

        // 编辑标签（如果有编辑输入）
        if (editTagName.isNotBlank()) {
            TextField(
                value = editTagName,
                onValueChange = { editTagName = it },
                label = { Text("编辑标签") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Button(
                onClick = {
                    val updatedTag = tags.find { it.name == editTagName }
                    updatedTag?.let {
                        tagViewModel.updateTag(it.copy(name = editTagName)) {
                            // UI 会自动刷新
                            editTagName = ""  // 清空编辑状态
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存修改")
            }
        }
    }

    // 添加标签的弹窗
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("添加标签") },
            text = {
                TextField(
                    value = newTagName,
                    onValueChange = { newTagName = it },
                    label = { Text("新标签") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTagName.isNotBlank()) {
                            val newTag = Tag(name = newTagName, createdAt = System.currentTimeMillis())
                            tagViewModel.insertTag(newTag) {
                                // 清空输入框并重新加载标签
                                newTagName = ""
                                // UI 会自动刷新
                            }
                            showDialog = false  // 关闭弹窗
                        }
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDialog = false }  // 关闭弹窗
                ) {
                    Text("取消")
                }
            }
        )
    }
}


@Composable
fun TagItem(tag: Tag, onDelete: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = tag.name)

        Row {
            IconButton(onClick = onEdit) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "编辑标签")
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "删除标签")
            }
        }
    }
}


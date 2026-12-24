package com.example.myapplication1.ui.theme.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication1.model.Note
import com.example.myapplication1.model.User
import com.example.myapplication1.viewmodel.HomeScreenViewModel
import com.example.myapplication1.viewmodel.NoteViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun HomeScreen(
    user: User,
    onLogout: () -> Unit,
    notes: List<Note>,  // 传递加载的笔记
    onSearch: (String) -> Unit = { /* TODO: 实现搜索逻辑 */ },
    onRefreshNotes: () -> Unit,  // 刷新笔记的回调
    navController: NavController,
    homeScreenViewModel: HomeScreenViewModel,
    noteViewModel: NoteViewModel,  // 传递 noteViewModel
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }  // 创建 SnackbarHostState
    val coroutineScope = rememberCoroutineScope()  // 创建协程作用域

    // 使用 rememberSaveable 保存布局状态，防止页面重组后丢失
    val isGridLayout = homeScreenViewModel.isGridLayout

    // 搜索框的状态
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // 根据搜索词过滤笔记列表
    val filteredNotes = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            notes  // 如果搜索框为空，显示所有笔记
        } else {
            notes.filter { note ->
                // 根据标题和内容进行模糊匹配
                note.title.contains(searchQuery, ignoreCase = true) ||
                        note.content.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 搜索框
            Row(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = searchQuery,
                    onValueChange = { query -> searchQuery = query },
                    placeholder = { Text("搜索") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(bottom = 16.dp)
                )

                // 切换布局按钮
                IconButton(onClick = {
                    // 使用 ViewModel 更新布局模式
                    homeScreenViewModel.toggleLayout()
                }) {
                    Icon(
                        imageVector = if (isGridLayout) Icons.Default.List else Icons.Default.Menu,
                        contentDescription = if (isGridLayout) "切换到列表布局" else "切换到网格布局"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 显示当前笔记列表（如果有的话）
            if (filteredNotes.isNotEmpty()) {
                Text("我的笔记", style = MaterialTheme.typography.bodyLarge)

                // 根据布局模式切换显示列表或网格
                if (isGridLayout) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2), // 每行显示2个项目
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filteredNotes) { note ->
                            NoteCard(
                                note = note,
                                onDelete = {
                                    // 删除笔记并刷新
                                    noteViewModel.deleteNote(note.noteId) {
                                        // 删除成功后，显示 Snackbar 弹窗
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("删除成功！")
                                        }
                                        onRefreshNotes()  // 删除后刷新列表
                                    }
                                },
                                onEdit = {
                                    navController.navigate("edit_note/${note.noteId}")
                                },
                                onClick = {
                                    navController.navigate("note_detail/${note.noteId}")
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(filteredNotes) { note ->
                            NoteCard(
                                note = note,
                                onDelete = {
                                    // 删除笔记并刷新
                                    noteViewModel.deleteNote(note.noteId) {
                                        // 删除成功后，显示 Snackbar 弹窗
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("删除成功！")
                                        }
                                        onRefreshNotes()  // 删除后刷新列表
                                    }
                                },
                                onEdit = {
                                    navController.navigate("edit_note/${note.noteId}")
                                },
                                onClick = {
                                    navController.navigate("note_detail/${note.noteId}")
                                }
                            )
                        }
                    }
                }
            } else {
                Text("没有笔记，点击下方按钮创建笔记！", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 刷新笔记按钮
            Button(
                onClick = onRefreshNotes,  // 调用刷新函数
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
            ) {
                Text("刷新笔记")
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        // 新建笔记按钮（浮动按钮）
        FloatingActionButton(
            onClick = { navController.navigate("notes") },  // 跳转到笔记页面
            modifier = Modifier
                .align(Alignment.BottomEnd)  // 放置在右下角
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Note")
        }

        // Snackbar 弹窗显示
        SnackbarHost(hostState = snackbarHostState)
    }
}






@Composable
fun NoteCard(
    note: Note,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick), // 点击卡片时跳转到详情页
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 显示创建时间（格式化时间戳）
            Text(
                text = "创建时间: ${formatDate(note.createdAt)}",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.End
            ) {
                // 修改按钮
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Note")
                }

                // 删除按钮
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Note")
                }
            }
        }
    }
}

// 时间格式化函数
fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}




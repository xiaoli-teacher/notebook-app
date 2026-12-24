package com.example.myapplication1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication1.ui.theme.screen.HomeScreen
import com.example.myapplication1.ui.theme.screen.LoginScreen
import com.example.myapplication1.ui.theme.screen.RegisterScreen
import com.example.myapplication1.ui.theme.screen.ProfileScreen
import com.example.myapplication1.model.User
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication1.ui.theme.screen.FavoritesScreen
import com.example.myapplication1.ui.theme.screen.NotesScreen
import com.example.myapplication1.model.Note
import com.example.myapplication1.ui.theme.screen.EditNoteScreen
import com.example.myapplication1.viewmodel.HomeScreenViewModel
import com.example.myapplication1.viewmodel.NoteViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val ROUTE_LOGIN = "login"
const val ROUTE_REGISTER = "register"
const val ROUTE_HOME = "home"
const val ROUTE_FAVORITE = "favorite"
const val ROUTE_PROFILE = "profile"
const val ROUTE_EDIT_NOTE = "edit_note/{noteId}"  // 编辑笔记页面的路由
const val ROUTE_SPLASH = "splash"  // 引导页路由


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MyApp()
                }
            }
        }
    }
}


@Composable
fun MyApp() {
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf<User?>(null) }
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val noteDao = db.noteDao()

    // 使用记忆化的状态变量来存储笔记列表
    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }

    // 加载笔记数据
    LaunchedEffect(Unit) {
        // 异步加载笔记
        CoroutineScope(Dispatchers.IO).launch {
            val fetchedNotes = noteDao.getAllNotes()  // 从数据库加载所有笔记
            withContext(Dispatchers.Main) {
                notes = fetchedNotes  // 更新笔记列表
            }
        }
    }
    // 获取 HomeScreenViewModel 实例
    val homeScreenViewModel:HomeScreenViewModel= viewModel()
    val noteViewModel: NoteViewModel = viewModel()
    // 根据用户登录状态来决定是否显示底部导航栏
    if (currentUser == null) {
        NavHost(navController, startDestination = ROUTE_SPLASH) {
            composable(ROUTE_SPLASH) {
                SplashScreen(navController=navController)
            }
            composable(ROUTE_LOGIN) {
                LoginScreen(
                    onLoginSuccess = { user ->
                        currentUser = user
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(ROUTE_REGISTER)
                    }
                )
            }
            composable(ROUTE_REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = { user ->
                        currentUser = user
                        navController.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_REGISTER) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
        }
    } else {
        ScaffoldWithBottomBar(navController = navController) {
            NavHost(navController, startDestination = ROUTE_HOME) {
                composable(ROUTE_HOME) {
                    currentUser?.let { user ->
                        HomeScreen(
                            user = user,
                            notes = notes,  // 传递加载的笔记
                            onLogout = {
                                currentUser = null
                                navController.navigate(ROUTE_LOGIN) {
                                    popUpTo(ROUTE_HOME) { inclusive = true }
                                }
                            },
                            onRefreshNotes = {
                                // 加载新笔记
                                CoroutineScope(Dispatchers.IO).launch {
                                    val fetchedNotes = noteDao.getAllNotes()  // 更新笔记列表
                                    withContext(Dispatchers.Main) {
                                        notes = fetchedNotes  // 更新 UI
                                    }
                                }
                            },
                            navController = navController,
                            homeScreenViewModel=homeScreenViewModel,
                            noteViewModel=noteViewModel
                        )
                    }
                }
                composable(ROUTE_FAVORITE) {
                    FavoritesScreen()
                }
                composable(ROUTE_PROFILE) {
                    currentUser?.let { user ->
                        ProfileScreen(
                            user = user,
                            onLogout = {
                                currentUser = null
                                navController.navigate(ROUTE_LOGIN) {
                                    popUpTo(ROUTE_PROFILE) { inclusive = true }
                                }
                            }, onChangePassword = {}
                        )
                    }
                }
                composable("notes") {
                    currentUser?.let { user ->
                        NotesScreen(
                            notes = notes,
                            onAddNote = { newNote ->
                                // 插入新笔记到数据库
                                CoroutineScope(Dispatchers.IO).launch {
                                    noteDao.insertNote(newNote)
                                    // 更新笔记列表
                                    val updatedNotes = noteDao.getAllNotes()
                                    withContext(Dispatchers.Main) {
                                        notes = updatedNotes
                                    }
                                }
                                navController.popBackStack()  // 返回首页
                            },
                            user = user,
                            navController = navController
                        )
                    }
                }
                composable(ROUTE_EDIT_NOTE) { backStackEntry ->
                    val noteId = backStackEntry.arguments?.getString("noteId")?.toInt() ?: return@composable
                    EditNoteScreen(
                        noteId = noteId,
                        onBack = { navController.popBackStack() },
                        onSave = { updatedNote ->
                            CoroutineScope(Dispatchers.IO).launch {
                                noteDao.updateNote(updatedNote)
                                val updatedNotes = noteDao.getAllNotes()
                                withContext(Dispatchers.Main) {
                                    notes = updatedNotes
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun ScaffoldWithBottomBar(navController: NavController, content: @Composable () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(), // 填充整个屏幕
        bottomBar = { BottomBar(navController) }, // 底部导航栏
        content = { paddingValues ->
            // 添加 padding 来避免底部导航栏遮挡
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                content() // 显示页面内容
            }
        }
    )
}


@Composable
fun BottomBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 首页按钮
        BottomNavItem(
            icon = Icons.Filled.Home,
            label = "主页",
            onClick = {
                navController.navigate(ROUTE_HOME) {
                    popUpTo(ROUTE_HOME) { inclusive = true }
                }
            }
        )

        // 收藏按钮
        BottomNavItem(
            icon = Icons.Filled.Favorite,
            label = "标签",
            onClick = {
                navController.navigate(ROUTE_FAVORITE)
            }
        )

        // 个人中心按钮
        BottomNavItem(
            icon = Icons.Filled.Person,
            label = "个人中心",
            onClick = {
                navController.navigate(ROUTE_PROFILE)
            }
        )
    }
}


@Composable
fun BottomNavItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp) // 图标大小
        )
        Spacer(modifier = Modifier.height(4.dp)) // 图标和文字之间的间距
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary // 文字颜色
        )
    }
}

@Composable
fun SplashScreen(navController: NavController) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter // 将文本对齐到顶部居中
    ) {
        // 使用图片作为背景
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "背景图片",
            modifier = Modifier.fillMaxSize()
        )
        // 在图片上方显示文字，放到中上部
        Text(
            text = "欢迎回来",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold, // 文字加粗
                letterSpacing = 2.sp, // 字母间距
                fontSize = 60.sp, // 字体大小
                lineHeight = 70.sp // 增加行高
            ),
            color = Color(0xFF1DE9B6), // 设置文字为浅青绿色
            modifier = Modifier
                .align(Alignment.TopCenter) // 将文字对齐到屏幕的中上部
                .padding(top = 100.dp) // 设置顶部与文本的间距
                .shadow(6.dp, shape = MaterialTheme.shapes.small) // 添加阴影
        )
    }
    // 延时2秒后跳转到登录界面
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(ROUTE_SPLASH) { inclusive = true }
        }
    }
}





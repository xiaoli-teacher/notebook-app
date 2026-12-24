package com.example.myapplication1.ui.theme.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myapplication1.AppDatabase
import com.example.myapplication1.model.User
import com.example.myapplication1.utils.checkPassword
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: (User) -> Unit, onNavigateToRegister: () -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val errorMessage: MutableState<String> = remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景渐变
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = listOf(Color(0xFF00C9FF), Color(0xFF92FE9D))))
        )
        // 欢迎文字
        Text(
            text = "欢迎使用雨声记事本", // 欢迎文字
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp), // 让文字距离顶部有点空隙
            color = Color.White
        )
        // 卡片对齐中心
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // 登录标题
                Text(
                    text = "登录",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(bottom = 16.dp),
                    color = MaterialTheme.colorScheme.primary
                )

                // 用户名输入框
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("用户名") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 密码输入框
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("密码") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            performLogin(
                                username = username,
                                password = password,
                                onLoginSuccess = onLoginSuccess,
                                onNavigateToRegister = onNavigateToRegister,
                                context = context,
                                coroutineScope = coroutineScope,
                                errorMessage = errorMessage
                            )
                        }
                    ),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )

                // 错误信息提示
                if (errorMessage.value.isNotEmpty()) {
                    Text(
                        text = errorMessage.value,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 登录按钮
                Button(
                    onClick = {
                        performLogin(
                            username = username,
                            password = password,
                            onLoginSuccess = onLoginSuccess,
                            onNavigateToRegister = onNavigateToRegister,
                            context = context,
                            coroutineScope = coroutineScope,
                            errorMessage = errorMessage
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors()
                ) {
                    Text("登录", color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 跳转到注册页面的按钮
                TextButton(
                    onClick = onNavigateToRegister,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("没用账户? 快来注册吧!")
                }
            }
        }
    }
}


private fun performLogin(
    username: String,
    password: String,
    onLoginSuccess: (User) -> Unit,
    onNavigateToRegister: () -> Unit,
    context: Context,
    coroutineScope: CoroutineScope,
    errorMessage: MutableState<String>
) {
    coroutineScope.launch {
        try {
            val userDao = AppDatabase.getDatabase(context).userDao()
            val user = userDao.getUserByUsername(username)
            if (user != null && checkPassword(password, user.passwordHash)) {
                onLoginSuccess(user)  // 登录成功，处理后续操作
            } else {
                withContext(Dispatchers.Main) {
                    errorMessage.value = "Invalid username or password"
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                errorMessage.value = "An error occurred during login."
            }
        }
    }
}

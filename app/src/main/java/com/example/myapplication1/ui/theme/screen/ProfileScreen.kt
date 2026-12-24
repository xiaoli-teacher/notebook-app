package com.example.myapplication1.ui.theme.screen

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.myapplication1.model.User
import androidx.compose.ui.graphics.Color
import com.example.myapplication1.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import coil.compose.rememberImagePainter
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import com.example.myapplication1.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mindrot.jbcrypt.BCrypt


@Composable
fun ProfileScreen(
    user: User,
    onLogout: () -> Unit,  // 在个人中心处理退出
    onChangePassword: (String) -> Unit,  // 修改密码
    modifier: Modifier = Modifier
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) } // 用于存储选中的图片
    var showChangePasswordDialog by remember { mutableStateOf(false) }  // 控制修改密码弹窗的显示
    var newPassword by remember { mutableStateOf("") }  // 新密码输入
    var confirmPassword by remember { mutableStateOf("") }  // 确认密码输入
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)  // 获取数据库实例
    val userDao = db.userDao()  // 获取 UserDao 实例

    // 选择图片
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> imageUri = uri }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 创建一个容器来包裹内容，居中显示
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(24.dp)  // 添加内边距，使内容不靠边
                .background(Color.White, shape = RoundedCornerShape(16.dp)) // 圆角背景
                .border(2.dp, Color.LightGray, shape = RoundedCornerShape(16.dp)) // 圆角边框
        ) {
            // 个人信息标题（外部加粗显示）
            Text(
                text = "个人信息",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                textAlign = TextAlign.Center
            )

            // 显示头像
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.Gray) // 背景颜色，可以自定义
                    .clickable {
                        // 弹出选择图片的操作
                        pickImageLauncher.launch("image/*")
                    }
                    .align(Alignment.CenterHorizontally) // 让头像居中
            ) {
                imageUri?.let {
                    Image(
                        painter = rememberImagePainter(it),
                        contentDescription = "Profile Image",
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: run {
                    Image(
                        painter = painterResource(id = R.drawable.images),
                        contentDescription = "Profile Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 显示个人信息（用户名、邮箱等）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)  // 内容与边缘保持一定间距
            ) {
                // 用户名
                Text(
                    text = "用户名: ${user.username}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Email
                Text(
                    text = "Email: ${user.email}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 性别
                Text(
                    text = "性别: 男",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 爱好
                Text(
                    text = "爱好: 打篮球",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 任务完成数
                Text(
                    text = "任务完成数: 10",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // 注册时间
                Text(
                    text = "注册时间: ${formatDate(user.createdAt)}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // 并排按钮 - 修改密码与退出
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp), // 增加外边距，避免按钮靠近边框
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 修改密码按钮
                Button(
                    onClick = { showChangePasswordDialog = true },
                    modifier = Modifier
                        .weight(1f)  // 按钮平分宽度
                        .height(50.dp)  // 按钮高度设置
                ) {
                    Text("修改密码")
                }

                // 退出按钮
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .weight(1f)  // 按钮平分宽度
                        .height(50.dp)  // 按钮高度设置
                ) {
                    Text("退出")
                }
            }
        }
    }

//    修改密码弹窗
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text("修改密码") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 输入新密码
                    TextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("新密码") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    // 输入确认密码
                    TextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("确认密码") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPassword == confirmPassword && newPassword.isNotBlank()) {
                            // 使用 BCrypt 对密码进行哈希处理
                            val hashedPassword = hashPassword(newPassword)

                            // 更新密码并保存到数据库
                            CoroutineScope(Dispatchers.IO).launch {
                                val updatedUser = user.copy(passwordHash = hashedPassword)
                                userDao.updateUser(updatedUser) // 更新数据库中的用户数据
                                withContext(Dispatchers.Main) {
                                    onChangePassword(hashedPassword) // 将新哈希密码传递给调用函数
                                }
                            }
                            showChangePasswordDialog = false  // 关闭弹窗
                        } else {
                            Toast.makeText(context, "密码不一致或为空", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                Button(onClick = { showChangePasswordDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}


fun hashPassword(password: String): String {
    return BCrypt.hashpw(password, BCrypt.gensalt())
}





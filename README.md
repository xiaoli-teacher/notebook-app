# Notebook App（Android 课程设计）

基于 Kotlin + Jetpack Compose 的本地笔记应用，包含完整的账户体系与笔记管理功能：注册登录、笔记增删改查、标签分类与收藏。

## 功能模块

- 注册 / 登录（BCrypt 密码哈希校验，不存明文）
- 笔记的创建、编辑、浏览（Home / Notes / EditNote 界面）
- 标签管理（Tag），笔记与标签关联（NoteTag）
- 收藏功能（Favorites）
- 个人资料与修改密码

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 语言 / UI | Kotlin 2.0 · Jetpack Compose · Material 3（BOM 2024.04.01） |
| 架构 | Room 本地数据库 + ViewModel + Navigation Compose |
| 构建 | Gradle 8.9 · Android Gradle Plugin 8.7.2 |

## 快速开始

1. 用 Android Studio 打开项目根目录；
2. 等待 Gradle 同步完成（首次会自动下载依赖）；
3. 连接设备或启动模拟器，点击 Run 运行。

## 项目结构

```
app/src/main/java/com/example/myapplication1/
├── model/      # Room 实体：User、Note、Tag、NoteTag
├── dao/        # Room DAO：UserDao、NoteDao、TagDao、NoteTagDao
├── viewmodel/  # NoteViewModel、TagViewModel、HomeScreenViewModel
├── ui/theme/
│   └── screen/ # Home、Notes、EditNote、Favorites、Login、Register、Profile
├── utils/      # PasswordUtils（BCrypt 哈希）
└── AppDatabase.kt
```

## 安全说明

用户密码仅以 BCrypt 哈希形式保存在本地 Room 数据库中，不存储明文，也不上传任何服务器。

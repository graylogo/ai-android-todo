# 开发指南

## 环境要求

- **Android Studio**: Hedgehog (2023.1.1) 或更高版本
- **JDK**: 17 或更高版本
- **Android SDK**: API 34
- **Gradle**: 8.2.0

## 项目设置

### 1. 克隆项目

```bash
git clone <repository-url>
cd ai-android-todo
```

### 2. 在 Android Studio 中打开项目

1. 打开 Android Studio
2. 选择 "Open an Existing Project"
3. 选择项目根目录
4. 等待 Gradle 同步完成

### 3. 构建项目

```bash
./gradlew build
```

### 4. 运行应用

- 连接 Android 设备或启动模拟器
- 点击 Android Studio 的 Run 按钮
- 或使用命令行：

```bash
./gradlew installDebug
```

## 项目架构

### MVVM + Clean Architecture

```
app/
├── data/                   # 数据层
│   ├── local/             # 本地数据库
│   │   ├── ExpenseDao.kt
│   │   ├── ExpenseDatabase.kt
│   │   └── Converters.kt
│   ├── model/             # 数据模型
│   │   └── Expense.kt
│   └── repository/        # 数据仓库
│       └── ExpenseRepository.kt
├── di/                    # 依赖注入
│   └── DatabaseModule.kt
├── ui/                    # UI 层
│   ├── screens/          # 各个页面
│   │   ├── home/
│   │   ├── addexpense/
│   │   ├── statistics/
│   │   └── settings/
│   └── theme/            # 主题配置
└── util/                 # 工具类
    ├── ExportManager.kt
    └── ReceiptScanner.kt
```

## 核心功能

### 1. 拍照识别小票

使用 **ML Kit Text Recognition** 实现：

```kotlin
// 在 AddExpenseScreen 中
val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicturePreview()
) { bitmap ->
    bitmap?.let { viewModel.scanReceipt(it) }
}
```

**识别流程**：
1. 用户点击相机图标
2. 调用系统相机拍照
3. ML Kit 识别小票文字
4. 智能提取金额信息
5. 自动填充到金额输入框

### 2. 数据导出

支持两种格式：

**Excel (.xlsx)**:
```kotlin
val exportManager = ExportManager(context)
val uri = exportManager.exportToExcel(expenses)
```

**CSV (.csv)**:
```kotlin
val uri = exportManager.exportToCsv(expenses)
```

### 3. 数据库设计

使用 **Room** 数据库：

```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: ExpenseCategory,
    val description: String,
    val date: LocalDateTime,
    val type: TransactionType
)
```

## 依赖库

| 库 | 用途 |
|---|---|
| Jetpack Compose | 声明式 UI |
| Room | 本地数据库 |
| Hilt | 依赖注入 |
| CameraX | 相机功能 |
| ML Kit | OCR 文字识别 |
| Apache POI | Excel 导出 |
| Coroutines & Flow | 异步处理 |

## 权限说明

### 相机权限
```xml
<uses-permission android:name="android.permission.CAMERA" />
```

### 存储权限（用于导出）
```xml
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

## 测试

### 运行单元测试
```bash
./gradlew test
```

### 运行 UI 测试
```bash
./gradlew connectedAndroidTest
```

## 构建发布版本

### 1. 生成签名密钥

```bash
keytool -genkey -v -keystore expense-tracker.keystore -alias expense_tracker -keyalg RSA -keysize 2048 -validity 10000
```

### 2. 配置签名

在 `app/build.gradle.kts` 中添加：

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("expense-tracker.keystore")
            storePassword = "your_password"
            keyAlias = "expense_tracker"
            keyPassword = "your_password"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

### 3. 构建 APK

```bash
./gradlew assembleRelease
```

生成的 APK 位于：`app/build/outputs/apk/release/`

## 常见问题

### Q: Gradle 同步失败
A: 检查网络连接，确保可以访问 Maven Central 和 Google Maven 仓库

### Q: ML Kit 识别不准确
A: 
- 确保小票清晰可见
- 光线充足
- 小票平整无折痕

### Q: 导出功能无法使用
A: 检查存储权限是否已授予

## 下一步开发计划

- [ ] 添加图表统计功能
- [ ] 支持多账户管理
- [ ] 添加预算提醒
- [ ] 支持云端同步
- [ ] 添加小组件支持
- [ ] 支持多语言

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 许可证

MIT License

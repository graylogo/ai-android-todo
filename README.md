# 智能记账 App

一个简洁现代的安卓记账应用，支持拍照识别小票、智能分类和数据导出。

## ✨ 功能特性

- 📸 **拍照识别小票** - 使用 ML Kit OCR 自动识别小票金额和商品信息
- 💰 **记账管理** - 快速添加、编辑、删除收支记录
- 📊 **分类统计** - 按类别、时间查看支出统计
- 📤 **数据导出** - 支持导出 CSV/Excel 格式
- 🎨 **Material Design 3** - 现代化的界面设计
- 🌙 **深色模式** - 支持系统主题切换

## 🛠 技术栈

- **Kotlin** - 开发语言
- **Jetpack Compose** - 声明式 UI
- **Room Database** - 本地数据库
- **CameraX** - 相机功能
- **ML Kit Text Recognition** - OCR 文字识别
- **Hilt** - 依赖注入
- **Coroutines & Flow** - 异步处理

## 📋 系统要求

- Android 7.0 (API 24) 及以上
- 相机权限
- 存储权限（用于导出数据）

## 🚀 开始使用

### 构建项目

```bash
./gradlew assembleDebug
```

### 安装到设备

```bash
./gradlew installDebug
```

### 运行测试

```bash
./gradlew test
```

## 📁 项目结构

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/expensetracker/
│   │   │   ├── data/          # 数据层（数据库、Repository）
│   │   │   ├── domain/        # 业务逻辑层（Use Cases）
│   │   │   ├── ui/            # UI 层（Compose 界面）
│   │   │   ├── di/            # 依赖注入模块
│   │   │   └── util/          # 工具类
│   │   ├── res/               # 资源文件
│   │   └── AndroidManifest.xml
│   └── test/                  # 单元测试
└── build.gradle.kts
```

## 📝 开发计划

- [x] 项目初始化
- [ ] 数据库设计与实现
- [ ] 基础 UI 界面
- [ ] 相机与 OCR 功能
- [ ] 数据导出功能
- [ ] 统计图表
- [ ] 单元测试

## 📄 许可证

MIT License

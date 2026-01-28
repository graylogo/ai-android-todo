# 快速开始指南

## 🚀 5分钟上手

### 前置要求

✅ 已安装 Android Studio (2023.1.1+)  
✅ 已安装 JDK 17+  
✅ 有 Android 设备或模拟器

### 步骤 1: 打开项目

1. 启动 Android Studio
2. 选择 **File → Open**
3. 选择项目目录 `ai-android-todo`
4. 等待 Gradle 同步完成（首次可能需要几分钟）

### 步骤 2: 运行应用

**方法 A: 使用 Android Studio**
1. 连接 Android 设备或启动模拟器
2. 点击工具栏的 ▶️ Run 按钮
3. 选择目标设备

**方法 B: 使用命令行**
```bash
# 构建并安装到设备
./gradlew installDebug

# 或者直接运行
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 步骤 3: 开始使用

1. **添加记账**: 点击首页的 ➕ 按钮
2. **拍照识别**: 在添加页面点击相机图标，拍摄小票
3. **查看统计**: 切换到统计标签页
4. **导出数据**: 在设置中选择导出格式

## 📱 功能演示

### 拍照识别小票

```
1. 点击 ➕ 添加记账
2. 点击 📷 相机图标
3. 拍摄小票
4. 自动识别金额 ✨
5. 补充分类和备注
6. 保存
```

### 导出数据

```
1. 进入设置页面
2. 点击"导出数据"
3. 选择格式 (Excel/CSV)
4. 分享或保存文件
```

## 🔧 故障排除

### Gradle 同步失败

```bash
# 清理并重新构建
./gradlew clean
./gradlew build
```

### 依赖下载慢

在 `gradle.properties` 中添加国内镜像：

```properties
# 使用阿里云镜像
systemProp.http.proxyHost=maven.aliyun.com
```

### 模拟器无法启动

1. 打开 AVD Manager
2. 创建新的虚拟设备
3. 推荐配置：
   - Device: Pixel 6
   - System Image: Android 13 (API 33)
   - RAM: 2048 MB

## 📚 更多资源

- [完整开发文档](DEVELOPMENT.md)
- [项目架构说明](README.md)
- [API 文档](docs/API.md)

## 💡 提示

- 首次运行需要授予相机和存储权限
- 建议使用真机测试相机功能
- 数据存储在本地 Room 数据库中

## 🆘 需要帮助？

遇到问题？请查看：
1. [常见问题](DEVELOPMENT.md#常见问题)
2. [Issue 列表](https://github.com/your-repo/issues)
3. 提交新的 Issue

---

**祝您使用愉快！** 🎉

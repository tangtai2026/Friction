# Friction（摩擦记录）

一个记录「摩擦」的 Android 应用：把反复浪费你时间的事情记下来，点一下记录一次发生，再用统计告诉你时间花在了哪里、哪些事值得交给脚本或 AI。

## 功能

- **记录**：一键记录一次发生，可撤销；点某条记录可以修改这次的实际耗时。
- **洞察**：今日和本周统计、近 7 天柱状图、近 30 天类别分布、最耗时的摩擦排行、与上周对比。
- **自动化**：把重复性的工作标记为「可自动化」，按本周浪费的时间排序，并按类别给出建议。
- 支持深色模式。

## 技术栈

- Kotlin、Jetpack Compose、Material 3
- 原生 SQLite（`SQLiteOpenHelper`），未使用 Room、Hilt 等框架
- 单模块 `app`，`minSdk 24`，`targetSdk 37`

## 项目结构

```
app/src/main/java/com/tt/friction/
├── MainActivity.kt        入口、底部导航，把各页面和 ViewModel 接起来
├── FrictionViewModel.kt   持有一份界面状态，每次写操作后刷新
├── data/
│   ├── Models.kt          数据模型：事项、记录、表单草稿
│   ├── FrictionDbHelper.kt 建表与升级
│   ├── FrictionRepository.kt 同步的数据库读写
│   └── Stats.kt           纯 Kotlin 的统计函数
└── ui/
    ├── screens/           记录、洞察、自动化三个页面和编辑表单
    ├── components/        卡片、图表等通用组件
    └── theme/             颜色与主题
```

数据模型是两张表：`friction_items`（一件烦心事）和 `friction_logs`（这件事的一次发生），删除事项会连带删除它的全部记录。

## 构建与运行

需要 Android Studio 和 Android SDK。

```bash
./gradlew assembleDebug          # 构建 debug 包
./gradlew installDebug           # 安装到已连接的设备
```

## 测试

```bash
./gradlew testDebugUnitTest            # 统计函数的单元测试
./gradlew connectedDebugAndroidTest    # 界面测试，需要连接设备
```

## 签名与发布

发布签名的信息不放在仓库里。在项目根目录新建 `keystore.properties`：

```properties
storeFile=keystore/你的签名文件.jks
storePassword=密码
keyAlias=别名
keyPassword=密码
```

`storeFile` 的路径相对于项目根目录。`keystore.properties` 和 `keystore/` 目录已在 `.gitignore` 中。

配置后构建 release 包：

```bash
./gradlew assembleRelease
```

产物在 `app/build/outputs/apk/release/app-release.apk`。如果没有 `keystore.properties`，生成的 release 包不签名。

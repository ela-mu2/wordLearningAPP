# 单词学习 APP (Word Learning APP)

一个基于 **Kotlin + XML Layout + Navigation Component + Room Database + Material Design 3** 构建的简洁高效 Android 单词学习管理应用。

![Android](https://img.shields.io/badge/Android-37-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-blue.svg)
![Material3](https://img.shields.io/badge/Material--Design-3-skyblue.svg)
![Room](https://img.shields.io/badge/Room--Database-2.6.1-orange.svg)

---

## 📖 项目简介

**Word Learning APP** 旨在为学生与 Android 初学者提供一个结构清晰、代码规范且易于维护的单词记诵与管理工具。应用采用轻量化架构与平铺包目录设计，完整实现了完整的 **Room 数据库四件套架构（Entity, DAO, Database, Repository）**，完美支持单词的本地持久化增删改查、关键字搜索、学习状态切换与安全页面导航。

---

## ✨ 核心特性

- 🎨 **Material Design 3 视觉风格**：采用清新天蓝主色调（`#2196F3`），内置圆角卡片、Chip 状态标签与精致提示弹窗。
- 🗺️ **Navigation Component 闭环导航**：使用 Jetpack Navigation 进行统一页面跳转管理，集成 **Safe Args** 实现强类型安全参数传递（如 `wordId: Int`）。
- ⚡ **ViewBinding 视图绑定**：全页面采用 ViewBinding 编译期类型安全绑定，消除传统 `findViewById` 空指针隐患。
- 🗄️ **Room 数据库四件套架构**：包含 `WordEntity` (表结构定义)、`WordDao` (数据访问接口)、`WordDatabase` (单例与建库回调预置演示数据) 和 `WordRepository` (数据仓库)。
- 🛠️ **通用扩展工具（DRY 原则）**：集成 `ViewExtensions.kt`，提供统一防重复点击（Debounce）、Material 确认弹窗与 Toast 提示。

---

## 🛠️ 技术栈

| 模块 / 组件 | 技术方案 |
| :--- | :--- |
| **开发语言** | Kotlin |
| **最低支持** | Android 7.0 (API Level 24) |
| **目标 SDK** | Android 15 (API Level 37) |
| **持久化存储** | Room Database 2.6.1 |
| **UI 方案** | XML Layouts + Material Design 3 Components |
| **页面导航** | Jetpack Navigation Component + Safe Args |
| **视图绑定** | Android ViewBinding |
| **构建工具** | Gradle (KTS) + Version Catalog (`libs.versions.toml`) |

---

## 📂 项目目录结构

项目遵循平铺简洁规范，所有 Kotlin 源码类统一存放在 `com.example.wordlearning` 根包下：

```text
com.example.wordlearning/
├── MainActivity.kt               # 主 Activity，挂载 NavHostFragment 并处理安全边距 (WindowInsets)
├── WordListFragment.kt           # 单词主列表 Fragment（搜索、筛选、RecyclerView 展示、FAB 导航）
├── WordDetailsFragment.kt         # 单词详情 Fragment（详细释义展示、切换完成状态、编辑/删除）
├── AddEditWordFragment.kt        # 新增/编辑单词 Fragment（表单输入、非空校验、数据保存）
├── WordAdapter.kt                # 单词列表 RecyclerView 适配器
├── WordEntity.kt                 # [Room 四件套 1] 单词数据表实体类 (Entity)
├── WordDao.kt                    # [Room 四件套 2] 单词数据访问接口 (DAO)
├── WordDatabase.kt               # [Room 四件套 3] 单词 Room 数据库单例 (Database)
├── WordRepository.kt             # [Room 四件套 4] 单词数据仓库中介类 (Repository)
└── ViewExtensions.kt             # View/Fragment/Context 扩展工具函数（防连击、确认弹窗、Toast）

res/
├── layout/
│   ├── activity_main.xml         # 主容器布局 (FragmentContainerView)
│   ├── fragment_word_list.xml    # 单词列表页布局（SearchBar + ChipGroup + RecyclerView + FAB）
│   ├── fragment_word_details.xml # 单词详情页布局（Toolbar + Detail Card + 操作按钮组）
│   ├── fragment_add_edit_word.xml# 新增/编辑页布局（Toolbar + TextInputLayout 独立输入框）
│   └── item_word.xml             # 列表单项卡片布局 (MaterialCardView)
├── navigation/
│   └── nav_graph.xml             # 全局导航图定义与 Safe Args 传参声明
└── values/
    ├── colors.xml                # 主主题配色（清新天蓝、辅助状态色）
    ├── strings.xml               # 字符串资源
    └── themes.xml                # Material3 轻量主主题样式
```

---

## 📱 核心功能模块

### 1. 单词主列表 (`WordListFragment`)
- **展示与卡片样式**：使用 `RecyclerView` + `MaterialCardView` 展示单词标题、中文释义、同义词及状态 Chip。
- **关键字搜索**：通过 Room DAO 中的 SQL `LIKE` 语句模糊查询单词标题或释义。
- **状态筛选**：通过 Filter Chip 快速切换“学习中 (`Learning`)”与“已掌握 (`Completed`)”列表。
- **悬浮新增按钮 (FAB)**：点击弹出新增页面，默认传递 `wordId = -1`。

### 2. 单词详情 (`WordDetailsFragment`)
- **信息全貌**：从 `WordRepository` 查出完整单词，展示标题、释义、同义词、例句与笔记。
- **状态一键切换**：点击“标记为已掌握 / 标记为学习中”，经由 `WordRepository` 同步更新 Room 数据库状态。
- **编辑与删除**：
  - 点击“编辑单词”携带当前 `wordId` 跳转至表单页。
  - 点击“删除单词”弹出 Material 确认对话框，确认后通过 Repository 从 Room 数据库中物理删除。

### 3. 新增 / 编辑单词 (`AddEditWordFragment`)
- **模式自动判断**：接收 `wordId` 参数，`wordId > 0` 为编辑模式自动回显数据；`wordId <= 0` 为新增模式。
- **表单校验与持久化**：保存时校验必填项，校验通过后调用 `repository.addWord()` 或 `repository.updateWord()` 存入 Room 数据库。
- **平滑回退**：数据库保存成功后通过 `findNavController().popBackStack()` 自动返回上一页并刷新列表。

---

## 🔄 页面导航流转图

```mermaid
graph TD
    A["WordListFragment (起始页)"] -->|点击列表项 / 传递 wordId| B["WordDetailsFragment (详情页)"]
    A -->|点击 FAB 按钮 / 传递 wordId=-1| C["AddEditWordFragment (新增页)"]
    B -->|点击编辑按钮 / 传递 wordId| C
    B -->|删除成功 / 点击返回| A
    C -->|保存成功 / 点击取消| A
```

---

## 🚀 编译与运行指南

### 环境要求
- **Android Studio**: Ladybug (2024.2.1) 或更高版本
- **JDK**: 17 或 21
- **Android SDK**: API 37 (Build Tools 35.0.0+)

### 步骤
1. 使用 Android Studio 打开项目根目录 `WordLearningAPP`。
2. 等待 Gradle 完成自动同步（Gradle Sync）。
3. 选定连接的 Android 真机或模拟器（建议 Android 8.0+）。
4. 点击 **Run 'app'** 按钮（或按 `Shift + F10`）进行编译部署。

### 命令行构建与测试
```bash
# 编译 Debug APK
./gradlew app:assembleDebug

# 运行本地单元测试
./gradlew app:testDebugUnitTest
```

---

## 📝 代码规范

1. **命名规范**：Kotlin 代码严格遵循 `camelCase` 驼峰命名；XML 资源 ID 使用 `camelCase`（如 `tvTitle`, `btnSave`）。
2. **显式引用**：在类成员方法与变量访问时显式保留 `this.` 作用域引用，保证代码逻辑清晰直观。
3. **DRY 原则**：避免重复代码，按钮防连击统一使用 `setOnSingleClickListener`，弹窗统一使用 `showConfirmDialog`。

---

## 📄 开源许可

本项目遵循 [MIT License](LICENSE) 开源协议。免费用于学习与二次开发。
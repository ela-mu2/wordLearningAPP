# 单词学习 APP (Word Learning APP)

一个基于 **Kotlin + XML Layout + Navigation Component + Room Database + Material Design 3** 构建的简洁高效 Android 单词学习管理应用。

![Android](https://img.shields.io/badge/Android-37-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-blue.svg)
![Material3](https://img.shields.io/badge/Material--Design-3-skyblue.svg)
![Room](https://img.shields.io/badge/Room--Database-2.6.1-orange.svg)

---

## 📖 项目简介

**Word Learning APP** 旨在为学生与 Android 初学者提供一个结构清晰、代码规范且易于维护的单词记诵与管理工具。应用采用轻量化分包架构，完整实现了 **Room 数据库四件套架构（Entity, DAO, Database, Repository）**，完美支持单词的本地持久化增删改查、关键字搜索、学习状态切换与安全页面导航。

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

应用按照团队分工职责划分包路径与模块结构：

```text
app/src/main/
├── java/com/example/wordlearning/
│   ├── data/                         # 【成员 A 负责】Room 数据库与数据源
│   │   ├── WordEntity.kt             # 数据表结构 (@Entity)
│   │   ├── WordDao.kt                # 数据库操作接口 (@Dao)
│   │   ├── WordDatabase.kt           # Room 数据库单例
│   │   └── WordRepository.kt         # 数据仓库（对外提供统一 CRUD 与查询）
│   ├── ui/
│   │   ├── list/                     # 【成员 B & C 负责】主列表页
│   │   │   ├── WordListFragment.kt   # 列表、Tab切换、搜索、排序逻辑
│   │   │   └── WordAdapter.kt        # RecyclerView 适配器 + DiffUtil
│   │   ├── details/                  # 【成员 D 负责】详情页
│   │   │   └── WordDetailsFragment.kt
│   │   └── form/                     # 【成员 D 负责】新增/编辑共用页
│   │       └── AddEditWordFragment.kt
│   ├── utils/                        # 【成员 A 负责】DRY 工具与高阶函数
│   │   └── ViewExtensions.kt         # 弹窗封装、高阶函数回调、防抖点击
│   └── MainActivity.kt               # 【成员 A 负责】承载 NavHostFragment
└── res/
    ├── layout/
    │   ├── activity_main.xml         # 【成员 A】导航容器
    │   ├── fragment_word_list.xml    # 【成员 B & C】搜索栏 + 列表 + 空状态 + 底部Tab + FAB
    │   ├── item_word.xml             # 【成员 B】单条单词卡片
    │   ├── fragment_word_details.xml # 【成员 D】单词详情界面
    │   └── fragment_add_edit_word.xml# 【成员 D】新增/编辑表单界面
    └── navigation/
        └── nav_graph.xml             # 【成员 A】全应用页面跳转与 Safe Args 传参
```

---

## 📱 核心功能分工与模块说明

### 1. 数据与基础底层 (成员 A)
- **Room 四件套 (`data/`)**：`WordEntity`, `WordDao`, `WordDatabase`, `WordRepository`，实现完整的数据库 CRUD 操作与线程安全访问。
- **界面承载 (`MainActivity.kt`)**：承载 `NavHostFragment`，处理边缘到边缘 (Edge-to-Edge) 安全边距。
- **工具函数 (`utils/ViewExtensions.kt`)**：防重复点击、Material 确认弹窗与 Toast 扩展。
- **导航路由定义 (`nav_graph.xml`)**：页面路由声明与 Safe Args 传参规则配置。

### 2. 主列表模块 (成员 B & C)
- **`WordListFragment.kt` & `fragment_word_list.xml`**：支持列表展示、搜索过滤、Tab 筛选与排序逻辑。
- **`WordAdapter.kt` & `item_word.xml`**：支持 RecyclerView 列表项适配与 DiffUtil 性能优化。

### 3. 详情与新增/编辑模块 (成员 D)
- **`WordDetailsFragment.kt` & `fragment_word_details.xml`**：单词详情展示、标记完成/学习中状态、编辑与删除弹窗交互。
- **`AddEditWordFragment.kt` & `fragment_add_edit_word.xml`**：新增与编辑复用表单、输入非空校验与保存逻辑。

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
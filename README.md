# 单词学习 APP (Word Learning APP)

一个基于 **Kotlin + XML Layout + Navigation Component + Room Database + Material Design 3** 构建的简洁高效 Android 单词学习管理应用。

![Android](https://img.shields.io/badge/Android-37-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-blue.svg)
![Material3](https://img.shields.io/badge/Material--Design-3-skyblue.svg)
![Room](https://img.shields.io/badge/Room--Database-2.6.1-orange.svg)

---

## 📖 项目简介

**Word Learning APP** 旨在为学生与 Android 初学者提供一个结构清晰、代码规范且易于维护的单词记诵与管理工具。应用采用轻量化分包架构，完整实现了 **Room 数据库四件套架构（Entity, DAO, Database, Repository）**，完美支持单词的本地持久化增删改查、关键字搜索、升降序排序、学习状态切换与安全页面导航。

---

## ✨ 核心特性

- 🎨 **Material Design 3 视觉风格**：采用清新天蓝主色调（`#2196F3`），内置圆角卡片、Chip 状态标签与精致提示弹窗。
- 🗺️ **Navigation Component 闭环导航**：使用 Jetpack Navigation 进行统一页面跳转管理，集成 **Safe Args** 实现强类型安全参数传递（如 `wordId: Int`）。
- 🗄️ **Room 数据库四件套架构**：包含 `WordEntity` (表结构)、`WordDao` (数据访问接口)、`WordDatabase` (单例与建库回调预置演示数据) 和 `WordRepository` (数据仓库)。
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
| **构建工具** | Gradle (KTS) + Version Catalog (`libs.versions.toml`) |

---

## 📂 项目目录结构与人员分工

根据团队四人分工，针对代码、布局、资源和配置文件进行归属标注：

```text
app/src/main/
├── AndroidManifest.xml               # 【PJ】全局清单配置与入口声明
├── java/com/example/wordlearning/
│   ├── data/                         # 【PJ】数据层与 Room 架构基础
│   │   ├── WordEntity.kt             # Room 实体 (@Entity)
│   │   ├── WordDao.kt                # 数据库访问接口 (@Dao)
│   │   ├── WordDatabase.kt           # Room 数据库单例与初始化预置数据
│   │   └── WordRepository.kt         # 数据仓库 (统一 CRUD 与条件查询)
│   ├── ui/
│   │   ├── list/                     # 主列表模块
│   │   │   ├── WordListFragment.kt   # 【PC / Sky】主列表逻辑 (PC: 基础布局/Tab切换/空状态/FAB跳转; Sky: 搜索栏/排序Dialog/联动查询)
│   │   │   └── WordAdapter.kt        # 【PC】RecyclerView 适配器 + DiffUtil + 单词卡片绑定
│   │   ├── details/                  # 详情模块
│   │   │   └── WordDetailsFragment.kt # 【SM】单词详情展示、Done/Update/Delete 操作与确认弹窗
│   │   └── form/                     # CRUD 表单模块
│   │       └── AddEditWordFragment.kt # 【SM】新增/编辑共用表单逻辑与非空校验
│   ├── utils/                        # 【PJ】DRY 工具与扩展函数
│   │   └── ViewExtensions.kt         # 防重复点击、Material 确认弹窗与 Toast 封装
│   └── MainActivity.kt               # 【PJ】主 Activity，Edge-to-Edge 边距与 NavHost 承载
└── res/
    ├── drawable/                     # 图标与 Drawable 样式
    │   ├── bg_btn_primary.xml        # 【PJ】主按钮圆角背景
    │   ├── bg_dialog_rounded.xml     # 【PJ】对话框圆角背景
    │   ├── bg_edit_text.xml          # 【PJ】输入框圆角背景
    │   ├── ic_arrow_back.xml         # 【SM】顶栏返回图标
    │   ├── ic_check_circle.xml       # 【PC】已完成/卡片勾选图标
    │   ├── ic_empty_agenda.xml       # 【PC】列表空状态提示图标
    │   ├── ic_search.xml             # 【Sky】实时搜索框图标
    │   └── ic_sort.xml               # 【Sky】排序按钮图标
    ├── layout/                       # 界面布局 XML
    │   ├── activity_main.xml         # 【PJ】根布局与 NavHostFragment 容器
    │   ├── fragment_word_list.xml    # 【PC / Sky】主列表布局 (PC: 列表/空状态/底部Tab/FAB; Sky: 顶部搜索栏/排序按钮)
    │   ├── item_word.xml             # 【PC】单条单词卡片布局
    │   ├── fragment_word_details.xml # 【SM】单词详情页布局
    │   ├── fragment_add_edit_word.xml# 【SM】新增/编辑共用表单布局
    │   ├── dialog_sort.xml           # 【Sky】排序选择对话框布局
    │   └── dialog_confirm.xml        # 【SM】通用的删除/状态操作确认弹窗布局
    ├── navigation/
    │   └── nav_graph.xml             # 【PJ】页面导航路由声明与 Safe Args 参数定义
    └── values/                       # 样式、主题与全局资源
        ├── colors.xml                # 【PJ】主色调与全局颜色规范
        ├── strings.xml               # 【PJ】全局字符串资源
        ├── themes.xml                # 【PJ】Material Design 3 全局主题样式
        └── values-night/             # 【PJ】深色模式适配 (colors.xml, themes.xml)
```

---

## 👥 团队分工与协作规范

### 1. 详细分工说明

- **PJ (Member A) — 数据层与架构基础**
  - **负责内容**：Room 的 `WordEntity`、`WordDao`、`WordDatabase`、`WordRepository`；页面承载 `MainActivity`；路由管理 `nav_graph.xml`；全局颜色/主题样式与 DRY 工具类 `ViewExtensions.kt`。
- **PC (Member B) — 主列表展示与空状态**
  - **负责内容**：主列表基础布局、`item_word.xml` 单词卡片、`WordAdapter` (ListAdapter + DiffUtil)、底部 Tab 切换 (New Word / Completed Word)、无单词时的空状态提示以及 `+ Add New` FAB 按钮导航。
- **Sky (Member C) — 主列表搜索与排序**
  - **负责内容**：顶部实时搜索栏（无匹配状态处理）、排序按钮与 Sort Dialog 弹窗 (`dialog_sort.xml`)，以及升降序/按标题/按日期排序与搜索框的联动查询逻辑。
- **SM (Member D) — 详情页与 CRUD 表单**
  - **负责内容**：单词详情页 (`WordDetailsFragment`)、复用同一表单逻辑的新增/编辑页 (`AddEditWordFragment`) 及输入校验， Done/Update/Delete 顶栏与底部按钮交互及确认弹窗 (`dialog_confirm.xml`)。

### 2. 协作与文档规范

- **Day 1 基础对齐**：Day 1 团队共同定义完成数据实体 (`WordEntity`) 与导航路由接口/参数规则 (`nav_graph.xml`)，确保后续并行开发解耦。
- **模块自治与测试**：每位成员独立负责所承担模块的 UI 截图、使用说明更新以及对应的单元测试 / UI 测试用例编写。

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
1. 打开项目根目录 `WordLearningAPP`。
2. 等待 Gradle 完成 Sync。
3. 点击 **Run 'app'** (`Shift + F10`) 部署到模拟器或真机。

---

## 📄 开源许可

本项目遵循 [MIT License](LICENSE) 开源协议。

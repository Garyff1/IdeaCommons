# 灵感公地 (Idea Commons)

> 一个开放的创意共享社区 — 提交、浏览、讨论各种奇思妙想，找到志同道合的伙伴一起实现。

灵感公地是一个开源的 Android 应用，让用户能够分享创意想法并以 Creative Commons 协议保护自己的作品。平台鼓励开放共享、尊重授权、友善交流。

## 项目架构

```
IdeaCommons/
├── app/                          # Android 应用模块
│   ├── src/main/
│   │   ├── java/com/ideacommons/app/
│   │   │   ├── data/
│   │   │   │   ├── model/        # 数据模型（Idea, Comment, AppUser, CreativeCommonsLicense）
│   │   │   │   ├── remote/       # Firebase 数据源封装
│   │   │   │   └── repository/   # 仓库层（IdeaRepository, CommentRepository, AuthRepository）
│   │   │   ├── navigation/       # 导航图（NavGraph, Routes）
│   │   │   ├── ui/
│   │   │   │   ├── auth/         # 登录/注册
│   │   │   │   ├── components/   # 可复用组件（IdeaCard, TagChip, Loading, Error, EmptyState）
│   │   │   │   ├── ideas/        # 创意列表、详情、提交、导出
│   │   │   │   ├── profile/      # 个人主页
│   │   │   │   ├── theme/        # Material 3 主题（Color, Type, Theme）
│   │   │   │   └── welcome/      # 欢迎页（首次启动）
│   │   │   └── util/             # 工具类与常量
│   │   ├── res/                  # 资源文件
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
│   └── libs.versions.toml        # 版本目录（Version Catalog）
├── build.gradle.kts              # 项目级构建文件
├── settings.gradle.kts
├── gradle.properties
├── firestore.rules               # Firestore 安全规则
└── README.md
```

### 技术栈

| 层 | 技术 |
|---|---|
| 语言 | Kotlin 2.1 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM (ViewModel + Repository + DataSource) |
| 异步 | Kotlin Coroutines + Flow |
| 导航 | Navigation Compose |
| 后端 | Firebase Authentication + Firestore + Storage(预留) |
| 图片 | Coil (预留) |
| 构建 | Gradle Version Catalog |
| 最低 SDK | Android 8.0 (API 26) |
| 目标 SDK | Android 15 (API 35) |

## 核心功能

### ✅ 创意提交与展示
- 标题、分类标签（多选）、核心概述、授权协议
- 详细的执行设想（选填）、联系方式/群组链接（选填）
- Creative Commons 授权选择（CC BY-SA 4.0、CC BY-NC-SA 4.0、CC BY-ND 4.0、CC0）
- 卡片列表展示，支持按分类标签和授权协议筛选
- 详情页展示完整的 Creative Commons 许可信息

### ✅ 评论互动
- 登录用户可发表评论
- 支持一层嵌套回复
- 按时间排序

### ✅ 组队沟通
- 作者可提供 Discord/Telegram/微信群链接
- "对此感兴趣？加入群组"按钮
- 无联系方式时提示评论区留言

### ✅ 用户系统
- Firebase Auth 邮箱注册/登录
- 匿名登录
- 个人主页展示提交的创意列表

### ✅ 数据共享与开源
- 创意数据公开可读
- JSON 格式导出所有公开创意
- 应用代码 MIT 协议，创意内容受 CC 协议保护

### ✅ 授权保护
- 提交时强制选择授权协议
- 显示每种协议的简要说明
- 可点击查看完整 CC 协议链接
- 详情页授权保护提示

## 如何配置 Firebase

### 前置条件

1. 在 [Firebase Console](https://console.firebase.google.com/) 创建一个新项目
2. 添加一个 Android 应用到你的 Firebase 项目
3. 下载 `google-services.json` 文件

### 配置步骤

1. **下载 google-services.json**：
   - 在 Firebase Console → 项目设置 → 你的 Android 应用
   - 下载 `google-services.json`
   - 将其放在 `app/google-services.json` 目录下

2. **启用 Authentication**：
   - Firebase Console → Authentication → Sign-in method
   - 启用"电子邮件/密码"登录
   - 启用"匿名登录"

3. **创建 Firestore 数据库**：
   - Firebase Console → Firestore Database → 创建数据库
   - 选择测试模式或使用本项目提供的安全规则
   - 建议先使用测试模式，然后部署 `firestore.rules`

4. **部署安全规则**：
   ```bash
   # 安装 Firebase CLI
   npm install -g firebase-tools
   
   # 登录 Firebase
   firebase login
   
   # 初始化 Firebase 项目
   firebase init
   
   # 部署规则
   firebase deploy --only firestore:rules
   ```

### Firestore 数据结构

```
ideas (collection)
├── {ideaId} (document)
│   ├── id: string
│   ├── title: string
│   ├── tags: array<string>
│   ├── summary: string
│   ├── license: string          // "CC-BY-SA-4.0" | "CC-BY-NC-SA-4.0" | "CC-BY-ND-4.0" | "CC0"
│   ├── detailedDescription: string
│   ├── contactLink: string
│   ├── authorId: string
│   ├── authorName: string
│   ├── createdAt: timestamp
│   └── updatedAt: timestamp
│   └── comments (sub-collection)
│       └── {commentId}
│           ├── id: string
│           ├── content: string
│           ├── authorId: string
│           ├── authorName: string
│           ├── parentId: string?  // 用于嵌套回复
│           └── createdAt: timestamp

users (collection)
└── {userId}
    ├── id: string
    ├── displayName: string
    ├── email: string
    ├── photoUrl: string
    └── createdAt: timestamp
```

## 构建项目

```bash
# 克隆仓库
git clone https://github.com/your-username/idea-commons.git

# 进入目录
cd idea-commons

# 确保 google-services.json 已就位
# （从 Firebase Console 下载）

# 使用 Gradle 构建
./gradlew assembleDebug

# 运行测试
./gradlew test
./gradlew connectedAndroidTest
```

## 授权说明

### 应用代码
本项目代码采用 **MIT 许可证** 授权：
```
MIT License

Copyright (c) 2025 Idea Commons

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files...
```
详见 [LICENSE](LICENSE) 文件。

### 用户创意内容
用户在灵感公地平台上提交的创意核心概述受其本人选择的 **Creative Commons** 协议保护：
- **CC BY-SA 4.0**：署名-相同方式共享
- **CC BY-NC-SA 4.0**：署名-非商业-相同方式共享
- **CC BY-ND 4.0**：署名-禁止演绎
- **CC0 1.0**：公共领域

使用他人创意前请务必遵守相应协议条款。

## 贡献指南

我们欢迎各种形式的贡献！请遵循以下步骤：

1. Fork 本项目
2. 创建你的特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交你的改动 (`git commit -m 'Add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建一个 Pull Request

### 开发规范

- 代码风格遵循 Kotlin 官方规范
- 所有 UI 使用 Jetpack Compose + Material 3
- 遵循 MVVM 架构模式
- 公共函数和复杂逻辑需要有 KDoc 注释
- 提交信息使用英文或中文均可

## 隐私声明

- 本应用仅收集必要的用户信息（邮箱、显示名称）
- 创意数据在 Firestore 中公开存储
- 用户可随时删除自己的账号和内容
- 详见应用内的完整隐私政策

---

**灵感公地 — 让每一个奇思妙想都有处安放。**

# 财务官 💰

**本地优先的 AI 隐私记账 App**

一款 Android 端自动记账应用，通过读取支付通知实现零手动记账。账单数据默认仅存储在本地；AI 功能为可选能力，启用后会将必要数据发送至你配置的 DeepSeek API。

## ✨ 核心功能

| 功能 | 说明 |
|------|------|
| 📱 自动记账 | 监听微信/支付宝/银行 App 支付通知，自动记录账单 |
| 🤖 AI 助手 | 自然语言记账、智能问答、消费洞察、个性化建议 |
| 📊 数据分析 | 月度统计、年度报告、消费热力图、分类趋势 |
| ⚡ 快捷模板 | 常用账单一键记录，省时省力 |
| 🔒 隐私优先 | 账单纯本地 Room 存储，API Key 加密；AI 云端分析需主动启用 |
| 🎨 Material3 | 现代 UI 设计，支持深色模式与无障碍语义 |

## 📸 截图

|  |  |  |
|---|---|---|
| [![引导页](assets/store/01-onboarding.png)](assets/store/01-onboarding.png) | [![首页](assets/store/02-home.png)](assets/store/02-home.png) | [![统计页](assets/store/03-stats.png)](assets/store/03-stats.png) |
| [![设置页](assets/store/04-settings.png)](assets/store/04-settings.png) | [![AI 助手](assets/store/05-ai-chat.png)](assets/store/05-ai-chat.png) | |

## 🚀 快速开始

### 环境要求

- JDK 17+
- Android SDK：`compileSdk 37`、`targetSdk 35`、`minSdk 26`
- Gradle 8.14.3（使用仓库内 Wrapper）
- AGP 8.13.2 / Kotlin 2.2.21 / KSP 2.2.21-2.0.5

### 构建

```bash
# 配置 Android SDK
echo "sdk.dir=<你的 SDK 路径>" > local.properties

# 编译 Debug APK
./gradlew assembleDebug

# 安装到已连接的设备或模拟器
./gradlew installDebug
```

### 测试与检查

```bash
# JVM 单元测试
./gradlew testDebugUnitTest

# 仪器测试（需要连接设备或启动模拟器）
./gradlew connectedDebugAndroidTest

# Lint + Debug 构建
./gradlew lintDebug assembleDebug
```

最近一次验证：180 个单元测试通过、37 个仪器测试通过、Lint 0 errors（78 warnings）。

### Release 构建与签名

Release 默认开启 R8 与资源压缩。签名信息从仓库根目录的 `keystore.properties` 或同名环境变量读取，keystore 与密码不要提交到 Git：

```properties
KEYSTORE_FILE=release.jks
KEYSTORE_PASSWORD=你的 keystore 密码
KEY_ALIAS=你的 key alias
KEY_PASSWORD=你的 key 密码
```

```bash
# 已配置签名时生成已签名 Release APK
./gradlew assembleRelease

# 未配置签名时生成 app-release-unsigned.apk，仅用于验证 R8/资源压缩
```

### 首次使用

1. 授予**通知监听权限**（设置 → 通知监听 → 开启“财务官”）
2. 按需授予**通知权限**（Android 13+）
3. 关闭**电池优化**（设置 → 电池 → 不限制“财务官”）
4. 开始自动记账！

## 🏗️ 技术栈

| 层级 | 技术 |
|------|------|
| UI | Jetpack Compose + Material3（BOM 2026.06.00） |
| 架构 | MVVM + Clean Architecture |
| 数据库 | Room 2.7.1（SQLite，KSP，当前 schema v9） |
| DI | Hilt 2.57.2 |
| AI | DeepSeek API（OkHttp + kotlinx.serialization，可选开启） |
| 图表 | Vico 3.2.3 + 消费热力图 Canvas |
| 动效 | Compose Animation / Material Motion |
| 后台 | Foreground Service + WorkManager |
| 小组件 | Glance AppWidget |

## 📦 功能模块

```
app/src/main/java/com/caiwuguan/
├── ai/           # AI 模块（自然语言记账、智能问答、洞察生成、记忆管理）
├── data/         # 数据层（Room 数据库、解析器、仓库、CSV 导入导出）
├── domain/       # 领域层（模型、用例）
├── ui/           # UI 层（页面、组件、主题）
├── service/      # 后台服务（通知监听、保活）
├── widget/       # 桌面小组件
└── worker/       # 后台任务
```

## 📝 支持的支付渠道

- ✅ 微信支付（付款/收款/红包/转账/退款）
- ✅ 支付宝（消费/转账/还款/退款）
- ✅ 工商银行 / 建设银行 / 农业银行 / 中国银行 / 交通银行 / 招商银行

## 📄 隐私与数据

- 账单、预算、模板、聊天记录与偏好默认存储在本地 Room/DataStore。
- API Key 使用 Android Keystore + AES-GCM 加密保存。
- 仅在你主动使用 AI 记账、AI 问答、年度 AI 评语或开启每周自动洞察时，必要数据才会通过 HTTPS 发送至 DeepSeek。
- 系统云备份与设备迁移备份已关闭，避免财务数据被系统备份。
- 应用商店发布材料见 [STORE_LISTING.md](STORE_LISTING.md)，完整隐私政策见 [PRIVACY_POLICY.md](PRIVACY_POLICY.md)。

## 📄 开源协议

[MIT License](LICENSE)

## 🔗 相关链接

- [问题反馈](https://github.com/Miasakiii/caiwuguan/issues)

# 财务官 💰

**AI 最强的隐私记账 App**

一款 Android 端自动记账应用，通过读取支付通知实现零手动记账。纯本地存储，零云端依赖。

## ✨ 核心功能

| 功能 | 说明 |
|------|------|
| 📱 自动记账 | 监听微信/支付宝/银行 App 支付通知，自动记录账单 |
| 🤖 AI 助手 | 自然语言记账、智能问答、消费洞察、个性化建议 |
| 📊 数据分析 | 月度统计、年度报告、消费热力图、分类趋势 |
| ⚡ 快捷模板 | 常用账单一键记录，省时省力 |
| 🔒 隐私优先 | 纯本地 Room 数据库，数据永不离开你的手机 |
| 🎨 Material3 | 现代 UI 设计，支持深色模式 |

## 📸 截图

> 待补充

## 🚀 快速开始

### 环境要求

- JDK 17+
- Android SDK 35
- Gradle 8.12

### 构建

```bash
# 配置 Android SDK
echo "sdk.dir=<你的 SDK 路径>" > local.properties

# 编译
./gradlew assembleDebug

# 安装
./gradlew installDebug
```

### 首次使用

1. 授予**通知监听权限**（设置 → 通知监听 → 开启"财务官"）
2. 关闭**电池优化**（设置 → 电池 → 不限制"财务官"）
3. 开始自动记账！

## 🏗️ 技术栈

| 层级 | 技术 |
|------|------|
| UI | Jetpack Compose + Material3 |
| 架构 | MVVM + Clean Architecture |
| 数据库 | Room (SQLite, KSP) |
| DI | Hilt |
| AI | DeepSeek API (OkHttp + kotlinx.serialization) |
| 后台 | Foreground Service + WorkManager |
| 小组件 | Glance AppWidget |

## 📦 功能模块

```
app/src/main/java/com/caiwuguan/
├── ai/           # AI 模块（自然语言记账、智能问答、洞察生成、记忆管理）
├── data/         # 数据层（Room 数据库、解析器、仓库）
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

## 📄 开源协议

MIT License

## 🔗 相关链接

- [问题反馈](https://github.com/Miasakiii/caiwuguan/issues)

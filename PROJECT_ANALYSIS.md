# 财务官（caiwuguan）项目总结分析报告

> 分析日期：2026-06-11
> 分析范围：`master` 分支全部源码（主源码 152 个 Kotlin 文件 / 约 15,200 行，测试 8 个文件 / 约 975 行）

## 一、项目概览

**财务官**是一款面向中国用户的 Android 自动记账 App，核心卖点是「**通知监听自动记账 + AI 助手 + 纯本地隐私存储**」。通过读取微信/支付宝/银行 App 的支付通知实现零手动记账，数据全部存于本地 Room 数据库，AI 能力由 DeepSeek API 提供。

| 项 | 内容 |
|------|------|
| 应用 ID / 版本 | `com.caiwuguan` / 1.0.0（`versionCode 1`） |
| SDK | compileSdk/targetSdk 35，minSdk 26（Android 8.0+），JDK 17 |
| 技术栈 | Kotlin + Jetpack Compose (Material3) + Room (KSP) + Hilt + WorkManager + Glance Widget + OkHttp + kotlinx.serialization |
| 工程结构 | 单模块（仅 `:app`），Gradle Kotlin DSL |
| 代码规模 | 主源码 152 个 Kotlin 文件、约 15,200 行；测试 8 个文件、约 975 行 |

## 二、架构设计

采用 **MVVM + 类 Clean Architecture** 分层（`app/src/main/java/com/caiwuguan/`）：

| 包 | 职责 |
|----|------|
| `data/` | Room 数据库、通知解析器、Repository 实现、CSV 导入导出、DataStore 偏好 |
| `domain/` | 17 个领域模型、7 个 Repository 接口、UseCase（`AddBillUseCase`） |
| `ui/` | 19 个 Compose 页面 + 18 个 ViewModel、导航、iOS 风格主题 |
| `ai/` | DeepSeek 客户端、自然语言记账、洞察生成、记忆管理、RAG 上下文 |
| `service/` `receiver/` `worker/` | 通知监听、前台保活、开机自启、周期任务 |
| `widget/` | Glance 桌面小组件 |
| `di/` | Hilt 依赖注入（单一 `AppModule`，提供 Database、11 个 DAO、7 个 Repository） |

**核心数据流**：

```text
NotificationListenerServiceImpl
    → ParserRegistry（微信 / 支付宝 / 银行解析器）
    → AddBillUseCase（三级去重 + 商户分类学习）
    → BillRepository → Room → Flow → Compose UI
```

### 与 Clean Architecture 的偏差

- 仅 1 个 UseCase（`AddBillUseCase`），其余业务逻辑分散在 ViewModel 与 Repository 中。
- `Deduplicator` 位于 `domain/model/` 但直接依赖数据层的 `BillDao`，分层有泄漏。
- 单模块结构，未做 `core/data/domain/feature` 模块化拆分。

## 三、核心功能模块

### 1. 通知解析自动记账（核心差异化）

- 3 个解析器支持 8 个渠道：`WechatParser`、`AlipayParser`、`BankAppParser`（工/建/农/中/交/招六大行），统一实现 `NotificationParser` 接口，由 `ParserRegistry` 按包名路由（`data/parser/`）。
- 金额提取靠正则（`util/AmountExtractor.kt`），收支类型靠关键词分支判断。
- 分类由 `CategoryClassifier` 基于商户关键词推断，并随用户修正持续学习（`merchant_categories` 表）。
- **三级去重**（`domain/model/Deduplicator.kt`）：
  1. 精确匹配：`source + transactionId`
  2. 模糊匹配：同来源 + 同金额 + 同商户 + 时间 ±5 分钟
  3. 宽松匹配：跨来源 + 同金额 + 同商户 + 同一天
- 数据库层另有 v9 引入的 `[source, transactionId]` 唯一索引 + `OnConflictStrategy.IGNORE` 双重保障。

### 2. 数据层

- Room 数据库 **v9、11 张表**：账单（金额以「分」存储）、预算、账本、商户分类、月度统计、AI 对话/消息/洞察、用户偏好、模板、自定义分类。
- 7 步 Migration（v2→v9）全部保留，`fallbackToDestructiveMigration(false)` 禁用破坏性迁移，schema 导出到 `app/schemas/`。
- CSV 导入导出：`AlipayCsvImporter`（GBK 编码）、`WechatCsvImporter`、`CsvExporter`（FileProvider 分享）。
- 偏好存储：`UserPrefs`（DataStore，主题/开关/首启标记）。

### 3. AI 模块（`ai/`）

| 组件 | 功能 |
|------|------|
| `NlBillParser` | 自然语言 → 结构化账单 JSON，用户确认后入库 |
| `ChatContextBuilder` + `AiChatScreen` | RAG 式将账单摘要注入 system prompt，流式输出（50ms 节流），对话持久化到 Room |
| `AiInsightGenerator` + `InsightGenerationWorker` | 每 7 天生成月度消费洞察（6 种类型） |
| `AiMemoryManager` | 从对话学习用户偏好、构建消费画像 |
| `ApiKeyManager` | `EncryptedSharedPreferences`（AES256-GCM）加密存储 API Key，做法规范 |

### 4. 保活体系

前台服务 `KeepAliveService`（specialUse 类型 + `START_STICKY` + `onTaskRemoved` 后 AlarmManager 3 秒重启）+ `KeepAliveWorker` 30 分钟心跳 + `BootReceiver` 开机自启 + 电池优化白名单请求；`util/PhoneManufacturer.kt` 提供华为/小米/OPPO 等厂商自启动引导。功能合理但**合规敏感**，需在隐私政策中说明。

### 5. UI 层

- 19 个页面：首页、账单列表/新增/编辑、统计（概览/分类/趋势/热力图）、预算、搜索、账本、导入/导出、AI 聊天、洞察、模板、年度报告、引导页、设置、API Key 配置。
- 底部 4 Tab（首页/账单/统计/设置）+ FAB 记账，二级页面无 Tab。
- `ui/theme/` 含完整 iOS/Trace 风格设计 token 体系（iOS 系统色、8px 间距节奏、20dp 圆角）。
- 桌面小组件 `FinanceWidget`（Glance）展示今日/本月收支。

## 四、质量评估

### 亮点

1. 通知 → 解析 → 去重 → 分类学习 → 入库的闭环完整，解析器有策略模式抽象，可扩展性好。
2. Room Migration 规范、API Key 加密、Release 开启 ProGuard、`usesCleartextTraffic="false"`。
3. AI 能力栈完整（记账/问答/洞察/记忆四层），在同类开源记账 App 中少见。
4. 厂商保活适配与首启引导（通知监听权限、电池优化）体验考虑周到。

### 主要问题

| 严重度 | 问题 |
|--------|------|
| 高 | **自定义分类功能半成品**：表/DAO/迁移已就绪，但 `NavRoutes.CATEGORY_MANAGE` 路由无对应页面（IMPROVEMENTS.md 列为 P0 发布阻塞项） |
| 中 | **`CaiwuguanTheme` 定义后从未被调用**：`MainActivity` 使用裸 `MaterialTheme {}`，主题系统只「半接入」 |
| 中 | `AmountExtractor` 正则仅匹配两位小数金额（如 `¥25.00`），整数金额（如 `35元`）解析失败 |
| 中 | 解析器未从通知文本提取 `transactionId`，一级精确去重难以生效 |
| 中 | AI 完全依赖 DeepSeek API，无离线降级 |
| 中 | **`QUERY_ALL_PACKAGES` 权限声明了但代码中未使用**，Google Play 审核高风险，建议移除 |
| 中 | `Deduplicator` 在 domain 层却直接依赖 `BillDao`，分层泄漏 |
| 低 | Vico 图表库已引入依赖但代码仍用 Canvas 手绘（冗余依赖） |
| 低 | `BudgetScreen` 存在未完成 TODO（分类选择器、金额输入框） |

### 安全与合规

- `QUERY_ALL_PACKAGES`：未使用，建议移除或改用 `<queries>` 精确声明。
- 保活策略（前台服务 + AlarmManager 重启 + 心跳 + 开机广播）需在隐私政策中披露，且需关注 Android 新版本限制。
- AI 功能会将账单摘要、消费画像发送至 DeepSeek API，与「数据永不离开手机」的宣传存在张力，需在隐私政策中明确披露。
- `allowBackup="true"`：需验证 EncryptedSharedPreferences 在备份场景下的行为。

### 测试覆盖（约 5%）

| 状态 | 范围 |
|------|------|
| 已覆盖 | 3 个解析器、金额提取、分类器（5 个单测）；Room CRUD/去重、解析集成、CSV 导入（3 个仪器测试） |
| 空白 | 全部 18 个 ViewModel、AI 模块、Compose UI、Room Migration 路径、后台服务 |

## 五、项目状态与路线图

`IMPROVEMENTS.md`（2026-06-05）显示项目已完成 Phase 1–12 全部功能开发，目前处于**发布准备阶段**：

| 优先级 | 关键项 |
|--------|--------|
| P0（发布阻塞） | 自定义分类 UI、商店截图、隐私政策、用户协议 |
| P1 | 离线 AI 降级、加密备份、冷启动优化、AI 单测、空状态设计、Vico 图表升级 |
| P2 | 周期账单识别、模块化拆分、DB 索引/分页优化、CI、ktlint/detekt |
| P3 | 多账户、净资产追踪、年度报告分享、语音输入、无障碍、iOS 版本 |

## 六、总体评价

完成度较高（核心功能约 95%+）、工程化意识良好的项目，差异化定位清晰（自动记账 + AI + 隐私）。发布前需重点解决：

1. 自定义分类 UI（P0）
2. `CaiwuguanTheme` 接入根 Activity
3. 移除 `QUERY_ALL_PACKAGES` 权限
4. 隐私政策（含 AI 数据外传至 DeepSeek 的披露）
5. 补齐 ViewModel 与 AI 模块测试、金额正则支持整数金额

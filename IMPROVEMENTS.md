# 财务官 - 改进建议文档

> **文档版本**：v1.0  
> **最后更新**：2026-06-05  
> **适用范围**：Phase 1-12 已完成后的优化与发布准备阶段

---

## 一、当前状态评估

### 1.1 已完成成果（Phase 1-12）

| 维度 | 完成度 | 评价 |
|------|--------|------|
| 核心记账流程 | 100% | 自动/手动/模板记账完整闭环 |
| 通知解析引擎 | 95% | 7 个解析器覆盖主流支付渠道，样本验证待加强 |
| AI 功能栈 | 100% | 自然语言记账 → 智能问答 → 洞察生成 → 记忆学习，四层完整 |
| 后台保活 | 95% | 多层策略完备，需持续跟进厂商政策变化 |
| 数据可视化 | 90% | 热力图 + 年度报告 + 统计图表，图表库可升级 |
| UI/UX | 95% | Material3 + 深色模式 + 动画，细节可继续打磨 |
| 测试覆盖 | 60% | 8 个测试文件，核心模块有测试，UI 层和 AI 模块测试缺失 |

### 1.2 核心优势

1. **AI + 隐私双轮驱动**：市场唯一同时具备深度 AI 集成和纯本地存储的记账应用
2. **零手动记账体验**：通知监听 + 自然语言补录，覆盖 99% 记账场景
3. **工程化程度高**：11 周单人开发完成 14 个 Phase，架构清晰、代码规范

### 1.3 主要短板

1. **测试覆盖不足**：~110 个 Kotlin 文件仅 8 个测试文件，AI 模块和 UI 层零测试
2. **图表实现原始**：Canvas 手绘图表，交互能力弱于专业图表库
3. **自定义分类 UI 缺失**：数据层（CustomCategoryEntity + DAO + Migration 7→8）已就绪，UI 未实现
4. **离线降级缺失**：AI 功能完全依赖 DeepSeek API，无网络时核心体验降级明显
5. **性能基准未建立**：无冷启动时间、内存占用、电量消耗的量化指标

---

## 二、技术架构改进

### 2.1 模块拆分（优先级：P2）

**现状**：单模块 `app/` 结构，所有代码集中在 app 模块内。  
**问题**：随着功能增长（资产管理、社交分享等），编译时间增加，模块间耦合风险上升。

**建议方案**：

```text
当前: app/ (单模块，~110 个 Kotlin 文件)

目标:
├── core/                 # 基础模块（主题、工具类、通用组件）
│   ├── common/           # 通用 Composable、工具函数
│   ├── theme/            # Material3 主题、颜色、字体
│   └── model/            # 跨模块共享的基础数据类型
├── data/                 # 数据模块（独立编译，可被测试模块依赖）
│   ├── db/               # Room Entity + DAO + Database
│   ├── parser/           # 通知解析器
│   ├── importer/         # CSV 导入引擎
│   └── repository/       # Repository 实现
├── domain/               # 领域模块（纯 Kotlin，零 Android 依赖）
│   ├── model/            # Bill, Category 等纯数据类
│   ├── repository/       # Repository 接口
│   └── usecase/          # UseCase 纯逻辑
├── feature/              # 功能模块（按功能拆分）
│   ├── home/             # 首页
│   ├── bill/             # 账单管理
│   ├── stats/            # 统计图表
│   ├── ai/               # AI 聊天 + 洞察
│   └── settings/         # 设置
└── app/                  # 应用壳模块
    ├── di/               # Hilt 模块聚合
    ├── navigation/       # 导航图
    ├── service/          # 后台服务
    └── widget/           # 桌面小组件
```

**实施步骤**：
1. 先提取 `core/` 和 `domain/`（零 Android 依赖，最容易拆分）
2. 再提取 `data/`（需处理 Hilt 跨模块注入）
3. 最后按功能拆分 `feature/`（工作量最大，可逐步进行）

**预期收益**：
- 编译时间减少 30-50%（增量编译粒度更细）
- 单元测试可独立运行 `domain/` 和 `data/` 模块，无需 Android 模拟器
- 新功能开发可独立模块进行，降低回归风险

---

### 2.2 图表库升级（优先级：P1）

**现状**：所有图表使用 Canvas 手绘（`StatsScreen` 饼图/柱状图、`AnnualReportScreen` 卡片）。  
**问题**：
- 无手势交互（缩放、拖拽、点击详情）
- 动画实现复杂（当前用 `animateFloatAsState` 手动控制）
- 多维度切换（日/周/月/年）需大量自定义代码

**建议方案**：引入 [Vico](https://github.com/patrykandpatrick/vico) 图表库

```kotlin
// build.gradle.kts 添加依赖
dependencies {
    implementation("com.patrykandpatrick.vico:compose:2.0.0")
    implementation("com.patrykandpatrick.vico:core:2.0.0")
}
```

**替换范围**：
| 当前实现 | 文件 | 建议替换为 |
|---------|------|-----------|
| Canvas 饼图 | `StatsScreen.kt` | Vico `PieChart` |
| Canvas 柱状图 | `StatsScreen.kt` | Vico `ColumnChart` |
| 手绘趋势图 | `AnnualReportScreen.kt` | Vico `LineChart` |

**保留 Canvas 的场景**：
- 消费热力图（日历网格布局，非标准图表，Canvas 更合适）
- 年度报告的 AI 评语卡片（非图表，纯 UI）

**预期收益**：
- 减少 ~500 行 Canvas 绘制代码
- 获得内置动画、手势、图例、Tooltip
- 多维度切换只需改变 `ChartEntryModel` 数据源

---

### 2.3 数据库查询优化（优先级：P2）

**现状**：`BillDao` 已优化部分查询（如 `getMonthlyTrendForYear` 单条 SQL 替代 12 次查询）。  
**待优化项**：

#### 2.3.1 缺失索引

```kotlin
// BillDao.kt 中高频查询对应的索引
@Entity(
    tableName = "bills",
    indices = [
        Index(value = ["timestamp"]),           // 已存在 ✅
        Index(value = ["category"]),              // 已存在 ✅
        Index(value = ["source", "transactionId"]), // 已存在 ✅
        // 建议新增：
        Index(value = ["timestamp", "category"]),   // 统计页按月份+分类筛选
        Index(value = ["timestamp", "is_expense"]), // 月度收支汇总
        Index(value = ["merchant_name"]),           // 商户搜索/Top 商户查询
    ]
)
```

#### 2.3.2 分页加载

```kotlin
// BillDao.kt 建议添加分页查询
@Query("""
    SELECT * FROM bills 
    WHERE timestamp BETWEEN :start AND :end 
    ORDER BY timestamp DESC 
    LIMIT :limit OFFSET :offset
""")
suspend fun getBillsPaged(
    start: Long, 
    end: Long, 
    limit: Int, 
    offset: Int
): List<BillEntity>
```

**适用场景**：账单列表页用户快速滑动时，避免一次性加载数千条记录。

---

### 2.4 依赖注入优化（优先级：P3）

**现状**：`AppModule.kt` 单文件承载所有 DI 配置，已修复双重绑定问题。  
**问题**：随着 Repository/Parser/Worker 增加，单文件将超过 300 行，维护困难。

**建议方案**：按层拆分 Hilt Module

```kotlin
// di/module/DatabaseModule.kt
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase = ...
    
    @Provides
    fun provideBillDao(db: AppDatabase) = db.billDao()
    // ... 其他 DAO
}

// di/module/RepositoryModule.kt
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindBillRepository(impl: BillRepositoryImpl): BillRepository
    // ... 其他 Repository
}

// di/module/ParserModule.kt
@Module
@InstallIn(SingletonComponent::class)
object ParserModule {
    @Provides
    fun provideParserRegistry(...): ParserRegistry = ...
    // ... 解析器注册
}

// di/module/AiModule.kt
@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    fun provideDeepSeekApiClient(): DeepSeekApiClient = ...
    // ... AI 相关依赖
}
```

---

## 三、功能增强建议

### 3.1 自定义分类 UI（优先级：P0）

**现状**：数据层 100% 就绪（`CustomCategoryEntity` + `CustomCategoryDao` + Migration 7→8 + `CategoryColors`），但无 UI 页面。  
**影响**：用户无法创建/编辑/删除自定义分类，只能使用预置 12 个分类。

**建议实现**：

```text
新增页面：
├── CustomCategoryScreen       # 分类列表（拖拽排序、编辑、删除）
├── CustomCategoryEditScreen   # 新建/编辑分类（名称、图标、颜色、收支类型）
└── CustomCategoryViewModel    # 状态管理

集成点：
├── AddBillScreen              # 分类选择网格改为动态加载（预置 + 自定义）
├── BillEditScreen             # 同上
├── TemplateEditScreen         # 同上
├── StatsScreen                # 分类统计需兼容自定义分类颜色
└── SettingsScreen             # 添加"管理分类"入口
```

**技术注意**：
- `Category` 枚举与 `CustomCategoryEntity` 的兼容：统计查询时统一按 `name` 聚合
- 图标选择器：使用 Material Icons 全集，Grid 布局展示
- 颜色选择器：预设 12 色 + 自定义色盘（`androidx.compose.material3:material3` 内置颜色选择器或第三方库）

---

### 3.2 离线 AI 降级（优先级：P1）

**现状**：AI 功能（自然语言记账、智能问答、洞察生成）完全依赖 DeepSeek API。  
**风险**：无网络或 API 不可用时，AI 功能完全不可用，用户体验断层。

**建议方案**：三层降级策略

```kotlin
// ai/LocalAiEngine.kt — 本地规则引擎
class LocalAiEngine(
    private val categoryClassifier: CategoryClassifier,
    private val billRepository: BillRepository
) {
    // 自然语言记账降级：关键词匹配
    fun parseNaturalLanguageLocal(input: String): ParseResult {
        // 1. 金额提取（复用 AmountExtractor）
        val amount = AmountExtractor.extract(input)
        // 2. 分类推断（复用 CategoryClassifier）
        val category = categoryClassifier.classify(input)
        // 3. 收支判断（关键词：收入/工资/奖金/报销 → 收入，其他 → 支出）
        val isExpense = !input.containsAny(listOf("收入", "工资", "奖金", "报销", "到账"))
        return ParseResult.Success(...)
    }
    
    // 问答降级：基于数据库查询的直接回答
    fun answerLocal(query: String): String {
        // "本月花了多少" → 查询本月支出总和
        // "餐饮花了多少" → 按分类聚合
        // 无法回答时 → "请检查网络连接以获取更详细的分析"
    }
}
```

**降级触发条件**：

| 场景 | 触发条件 | 降级行为 |
|------|----------|----------|
| 自然语言记账 | API 请求超时/失败 | 使用 `LocalAiEngine.parseNaturalLanguageLocal()`，UI 显示"离线模式"标签 |
| 智能问答 | API 不可用 | 使用 `LocalAiEngine.answerLocal()`，复杂问题提示需联网 |
| 洞察生成 | API 不可用 | 跳过 AI 评语，仅展示基础统计数据 |

**UI 提示**：
- 离线模式下，AI 输入栏显示灰色提示文字："当前处于离线模式，仅支持基础识别"
- 设置页增加"离线模式测试"按钮，让用户验证本地引擎效果

---

### 3.3 周期性账单识别（优先级：P2）

**现状**：用户需手动记录每月固定支出（房租、订阅、保险）。  
**价值**：自动识别并提醒周期性账单，是钱迹等竞品未充分挖掘的差异化功能。

**建议方案**：

```kotlin
// domain/usecase/PeriodicBillDetector.kt
class PeriodicBillDetector(private val billRepository: BillRepository) {
    
    data class PeriodicPattern(
        val merchantName: String,
        val amount: Long,
        val intervalDays: Int,      // 平均间隔天数
        val confidence: Float,       // 置信度（0-1）
        val nextExpectedDate: Long   // 预计下次扣费日期
    )
    
    suspend fun detectPatterns(): List<PeriodicPattern> {
        // 1. 按商户名分组，筛选出现 3+ 次的商户
        // 2. 计算相邻两次消费的时间间隔
        // 3. 间隔方差小的（如 28-32 天）判定为周期性
        // 4. 预测下次扣费日期
    }
}
```

**UI 实现**：
- 新增 `PeriodicBillsScreen`：展示检测到的周期性账单列表
- 每个周期账单卡片：商户名、金额、周期（每月/每季度）、下次预计日期、置信度
- 用户可确认/忽略/修改周期设置
- 提前 3 天推送通知提醒（"预计明天扣房租 ¥3000"）

---

### 3.4 数据备份与恢复（优先级：P1）

**现状**：纯本地存储是核心卖点，但数据丢失风险（手机损坏、误删 App）无应对方案。  
**矛盾**：上传云端违背隐私定位，完全无备份用户不敢深度使用。

**建议方案**：用户自主选择的加密备份

```kotlin
// data/backup/EncryptedBackupManager.kt
class EncryptedBackupManager(
    private val database: AppDatabase,
    private val context: Context
) {
    // 1. 导出：SQLite 数据库 → AES-256 加密 ZIP
    // 2. 存储位置：用户自选（本地文件系统 / Google Drive / 微信文件传输）
    // 3. 恢复：选择备份文件 → 输入密码 → 解密 → 验证 schema 版本 → 合并或替换
    
    suspend fun createBackup(password: String): File {
        // 使用 SQLCipher 导出加密数据库
        // 或：Room 数据库文件 + AES 加密 ZIP
    }
    
    suspend fun restoreBackup(file: File, password: String): Boolean {
        // 解密 → 校验 checksum → 临时数据库验证 → 合并策略
    }
}
```

**UI 实现**：
- `SettingsScreen` 新增"数据备份"卡片
- `BackupScreen`：创建备份（设置密码、选择存储位置）、恢复备份、自动备份设置（每周/每月）
- 首次启动引导增加"建议设置自动备份"提示（非强制）

---

## 四、性能优化

### 4.1 冷启动优化（优先级：P1）

**目标**：冷启动时间 < 1s（当前未测量，需先建立基准）

**测量方法**：
```bash
# 使用 adb 测量冷启动时间
adb shell am start -W -n com.caiwuguan/.MainActivity
# 关注 TotalTime 指标
```

**优化方向**：

| 优化项 | 当前状态 | 建议 | 预期收益 |
|--------|----------|------|----------|
| Hilt 初始化 | Application 中初始化所有依赖 | 延迟初始化非关键依赖（如 AI 模块） | -100~200ms |
| Room 数据库 | 主线程创建（`Room.databaseBuilder`） | 确认已在后台线程创建 | 避免 ANR |
| WorkManager 注册 | Application `onCreate` 中注册 | 延迟到首次需要时注册 | -50~100ms |
| Compose 首屏 | 首页加载大量数据（今日/本月/最近5笔） | 首屏仅加载今日数据，其他延迟加载 | -100ms |

---

### 4.2 后台资源占用（优先级：P2）

**目标**：后台内存 < 50MB，电量消耗可忽略

**测量方法**：
```bash
# 内存监控
adb shell dumpsys meminfo com.caiwuguan | grep "TOTAL"

# 电量监控（Android Studio Profiler 或 Battery Historian）
```

**优化项**：

```kotlin
// KeepAliveService.kt — 当前每 15 分钟刷新通知，可优化为按需刷新
class KeepAliveService : Service() {
    
    // 当前：定时刷新（即使无新账单也刷新）
    // 建议：仅在账单变化时刷新通知
    
    private fun updateNotificationIfNeeded() {
        // 对比上次通知显示的数据与当前数据
        // 无变化则跳过通知更新（减少电量消耗）
    }
}

// KeepAliveWorker.kt — 心跳间隔动态调整
class KeepAliveWorker(context: Context, params: WorkerParameters) : CoroutineWorker(...) {
    override suspend fun doWork(): Result {
        val isServiceRunning = isServiceRunning()
        if (!isServiceRunning) {
            restartService()
            // 服务频繁被杀 → 缩短心跳间隔（15分钟）
            // 服务稳定运行 → 延长心跳间隔（60分钟）
            adjustHeartbeatInterval()
        }
        return Result.success()
    }
}
```

---

### 4.3 大数据量场景（优先级：P3）

**现状**：未测试过 10000+ 条账单时的性能表现。  
**潜在问题**：
- 账单列表页一次性加载全部记录，RecyclerView（LazyColumn）可能卡顿
- 年度统计查询涉及全表扫描，数据量大时变慢
- 数据库文件体积增长（含聊天记录、洞察记录）

**建议**：

```kotlin
// BillDao.kt — 年度统计增加日期范围索引利用
@Query("""
    SELECT * FROM bills 
    WHERE timestamp BETWEEN :yearStart AND :yearEnd
    /* 确保 timestamp 索引被使用 */
""")

// HomeViewModel.kt — 首屏数据延迟加载
class HomeViewModel(...) : ViewModel() {
    // 当前：一次性加载今日 + 本月 + 最近5笔
    // 建议：
    val todayStats = MutableStateFlow(...)  // 立即加载
    val monthStats = MutableStateFlow(...)  // 延迟 200ms 加载
    val recentBills = MutableStateFlow(...) // 延迟 400ms 加载
}
```

---

## 五、测试与质量提升

### 5.1 测试覆盖目标（优先级：P0）

**现状**：8 个测试文件（5 单元 + 3 集成），覆盖解析器、分类器、金额提取、CRUD、CSV 导入。  
**缺口**：

| 模块 | 当前测试 | 建议补充 | 测试类型 |
|------|----------|----------|----------|
| AI 模块 | 0 | `NlBillParserTest`, `AiInsightGeneratorTest`, `ChatContextBuilderTest` | 单元测试 |
| ViewModel | 0 | `HomeViewModelTest`, `StatsViewModelTest`, `AiChatViewModelTest` | 单元测试（Mockk） |
| UI 层 | 0 | `AddBillScreenTest`, `StatsScreenTest` | Compose UI 测试 |
| 后台服务 | 0 | `KeepAliveServiceTest`, `NotificationListenerServiceTest` | 集成测试 |
| 数据库迁移 | 0 | `MigrationTest`（Room 内置测试框架） | 迁移测试 |

**示例：AI 模块单元测试**

```kotlin
// test/ai/NlBillParserTest.kt
class NlBillParserTest {
    @Test
    fun `parse lunch expense`() = runTest {
        val result = parser.parse("中午吃饭花了35块")
        assertTrue(result is ParseResult.Success)
        assertEquals(3500L, (result as ParseResult.Success).bill.amount)
        assertEquals(Category.FOOD, result.bill.category)
        assertTrue(result.bill.isExpense)
    }
    
    @Test
    fun `parse salary income`() = runTest {
        val result = parser.parse("本月工资到账15000")
        assertEquals(1500000L, result.amount)
        assertFalse(result.bill.isExpense)
    }
    
    @Test
    fun `parse ambiguous input returns failure`() = runTest {
        val result = parser.parse("随便说句话")
        assertTrue(result is ParseResult.Failure)
    }
}
```

**示例：ViewModel 单元测试**

```kotlin
// test/ui/home/HomeViewModelTest.kt
class HomeViewModelTest {
    @MockK
    private lateinit var billRepository: BillRepository
    
    private lateinit var viewModel: HomeViewModel
    
    @Before
    fun setup() {
        MockKAnnotations.init(this)
        viewModel = HomeViewModel(billRepository, ...)
    }
    
    @Test
    fun `load home data emits today stats`() = runTest {
        // Given
        coEvery { billRepository.getTodayBills() } returns flowOf(listOf(mockBill))
        
        // When
        viewModel.loadHomeData()
        
        // Then
        viewModel.uiState.test {
            assertEquals(1, awaitItem().todayBills.size)
        }
    }
}
```

---

### 5.2 静态代码分析（优先级：P2）

**建议引入工具**：

| 工具 | 用途 | 配置方式 |
|------|------|----------|
| **ktlint** | Kotlin 代码风格统一 | Gradle 插件，CI 中强制执行 |
| **detekt** | 代码复杂度/异味检测 | 配置阈值（如函数长度 > 50 行告警） |
| **Android Lint** | Android 特定问题检测 | 已有，需清理现有警告 |

**当前需关注的代码异味**（基于 ARCHITECTURE.md 分析）：
- `AppModule.kt` 单文件过长（建议拆分为多个 Module 文件）
- 部分 Composable 函数超过 100 行（如 `StatsScreen`、`AnnualReportScreen`）
- 硬编码字符串已大部分提取，需确认 100% 覆盖

---

### 5.3 持续集成（优先级：P2）

**建议配置 GitHub Actions**：

```yaml
# .github/workflows/ci.yml
name: CI
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run unit tests
        run: ./gradlew testDebugUnitTest
      - name: Run ktlint check
        run: ./gradlew ktlintCheck
      - name: Run detekt
        run: ./gradlew detekt
      - name: Build debug APK
        run: ./gradlew assembleDebug
```

---

## 六、用户体验改进

### 6.1 空状态设计（优先级：P1）

**现状**：部分页面空状态仅有简单文字（"暂无账单"），缺乏引导性。  
**建议**：为所有列表页设计插画 + 引导文案 + 操作按钮的空状态。

| 页面 | 空状态内容 | 引导操作 |
|------|-----------|----------|
| 首页最近账单 | "还没有账单记录" + 插画 | "去记一笔" / "开启自动记账" |
| 账单列表 | "本月还没有消费" | "手动记账" / "导入账单" |
| 统计页 | "数据不足，无法生成统计" | "记几笔再来查看" |
| AI 洞察 | "AI 需要更多数据来了解你" | "使用一周后再来" |
| 模板列表 | "没有快捷模板" | "创建常用模板" |
| 搜索页 | "没有找到匹配结果" | "调整筛选条件" |

---

### 6.2 微交互增强（优先级：P2）

**现状**：已添加基础触觉反馈（HapticFeedback）和动画（数字动画、图表入场动画）。  
**可补充**：

| 交互点 | 当前状态 | 建议增强 |
|--------|----------|----------|
| 记账成功 | 无反馈 | 显示 Toast + 轻微震动 + 金额数字弹跳动画 |
| 删除账单 | Snackbar 撤销 | 增加被删除项的缩出动画 |
| 切换月份 | 直接刷新 | 添加水平滑动切换手势 + 页面过渡动画 |
| 下拉刷新 | 未实现 | 账单列表页支持下拉刷新（虽然本地数据无需网络刷新，但提供心理安慰） |
| 长按快捷操作 | 未实现 | 首页账单列表长按 → 快速编辑/删除/复制 |

---

### 6.3 无障碍支持（优先级：P3）

**现状**：未明确针对无障碍优化。  
**建议**：

```kotlin
// 为所有 Icon 添加 contentDescription
Icon(
    imageVector = Icons.Default.Add,
    contentDescription = "记一笔"  // 当前可能为 null
)

// 为图表添加语义标签
Canvas(
    modifier = Modifier.semantics {
        contentDescription = "本月消费分类饼图，餐饮占比 35%，交通占比 20%..."
    }
)

// 确保颜色对比度符合 WCAG 2.1 AA 标准（4.5:1）
// CategoryColors 中部分浅色背景 + 白色文字可能对比度不足
```

---

## 七、发布与运营准备

### 7.1 应用商店素材（优先级：P0）

**必需素材清单**：

| 素材 | 规格 | 状态 | 建议 |
|------|------|------|------|
| 应用图标 | 512×512 PNG | ✅ 已完成 | 绿色渐变 + ¥ 符号，已支持 monochrome |
| 截图 | 5 张，1080×1920 | ❌ 待补充 | 首页、账单列表、统计图表、AI 聊天、年度报告 |
| 宣传图 | 1024×500 | ❌ 待补充 | 突出"AI 自动记账" + "隐私本地存储" |
| 应用视频 | 30s，1080p | ❌ 待补充 | 演示通知自动记账 + 自然语言记账 + AI 洞察 |
| 应用描述 | 4000 字符内 | ❌ 待补充 | 强调差异化卖点，关键词优化 |

---

### 7.2 隐私政策与合规（优先级：P0）

**必需文档**：
- **隐私政策**：明确说明数据纯本地存储、不上传云端、AI API 调用时的数据脱敏措施
- **权限说明**：解释通知监听权限的用途（仅用于读取支付通知，不读取其他通知内容）
- **用户协议**：MIT 开源协议已具备，应用商店需单独提供用户服务协议

**合规检查项**：
- [ ] 首次启动明确请求通知监听权限（已有引导流程 ✅）
- [ ] 权限拒绝后提供降级方案（手动记账仍可用）
- [ ] 应用商店隐私标签填写（数据收集：无）

---

### 7.3 崩溃监控与分析（优先级：P1）

**建议引入**：Firebase Crashlytics（免费，轻量）

```kotlin
// build.gradle.kts
dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
    implementation("com.google.firebase:firebase-crashlytics")
}
```

**注意**：Crashlytics 会上传崩溃日志到 Firebase，需在隐私政策中说明。  
**替代方案**：本地崩溃日志 + 用户主动反馈（更符合隐私定位）。

---

### 7.4 版本管理与更新策略（优先级：P2）

**建议**：
- 采用语义化版本（当前未发布，首个版本建议 `1.0.0`）
- 应用内检查更新（GitHub Releases API 或自建更新服务器）
- 更新日志维护（`CHANGELOG.md`）

---

## 八、优先级与实施路线图

### 8.1 优先级定义

| 优先级 | 定义 | 时间窗口 |
|--------|------|----------|
| **P0** | 发布前必须完成，阻塞上线 | 1-2 周 |
| **P1** | 发布前强烈建议完成，影响核心体验 | 2-4 周 |
| **P2** | 发布后迭代，提升竞争力 | 1-2 个月 |
| **P3** | 长期规划，锦上添花 | 3-6 个月 |

### 8.2 发布前必须完成（P0）

| # | 改进项 | 工作量 | 文件/模块 |
|---|--------|--------|-----------|
| 1 | 自定义分类 UI | 3-4 天 | `CustomCategoryScreen`, `CustomCategoryEditScreen`, `CustomCategoryViewModel` |
| 2 | 应用商店截图 | 1 天 | 设计工具/真机截图 |
| 3 | 隐私政策文档 | 0.5 天 | `PRIVACY_POLICY.md` |
| 4 | 用户服务协议 | 0.5 天 | `TERMS_OF_SERVICE.md` |
| 5 | 应用描述与关键词 | 0.5 天 | 应用商店后台 |

### 8.3 发布前强烈建议（P1）

| # | 改进项 | 工作量 | 预期收益 |
|---|--------|--------|----------|
| 1 | 离线 AI 降级 | 3-5 天 | 无网络时核心功能可用，用户体验不断层 |
| 2 | 数据备份与恢复 | 2-3 天 | 消除用户数据丢失顾虑，提升信任度 |
| 3 | 冷启动优化 + 性能基准 | 2-3 天 | 建立性能监控体系，发布前确保流畅 |
| 4 | AI 模块单元测试 | 2-3 天 | 核心差异化功能的稳定性保障 |
| 5 | 空状态设计完善 | 1-2 天 | 新用户引导更友好，降低流失率 |
| 6 | 图表库升级（Vico） | 3-5 天 | 减少维护成本，提升图表交互体验 |

### 8.4 发布后迭代（P2）

| # | 改进项 | 预期收益 |
|---|--------|----------|
| 1 | 周期性账单识别 | 差异化功能，提升用户粘性 |
| 2 | 模块拆分（core/data/domain/feature） | 编译提速，长期可维护性 |
| 3 | 数据库索引优化 + 分页加载 | 大数据量场景性能保障 |
| 4 | 后台资源占用优化 | 减少用户"耗电"投诉 |
| 5 | 静态代码分析（ktlint + detekt） | 代码质量持续保障 |
| 6 | 持续集成（GitHub Actions） | 自动化测试与构建 |
| 7 | 成就系统 + 记账打卡 | 提升留存率 |
| 8 | 主题系统（自定义主题色） | 个性化体验 |

### 8.5 长期规划（P3）

| # | 改进项 | 预期收益 |
|---|--------|----------|
| 1 | 多账户管理（现金/银行卡/信用卡） | 从记账工具升级为财务助手 |
| 2 | 净资产追踪 | 对标 Copilot Money |
| 3 | 年度报告分享（生成图片） | 社交传播，自然增长 |
| 4 | 语音输入集成 | 补全不方便打字的场景 |
| 5 | 无障碍支持全面优化 | 扩大用户群体 |
| 6 | iOS 版本探索 | 跨平台增长 |

---

## 九、风险与应对

| 风险 | 概率 | 影响 | 应对策略 |
|------|------|------|----------|
| 自定义分类 UI 开发延期 | 中 | 高（阻塞发布） | 如时间不足，可先实现基础 CRUD，排序/图标选择器延后 |
| 微信/支付宝通知格式变更 | 高 | 中 | 建立通知样本收集机制，发布后持续监控 |
| Android 新版本后台限制 | 高 | 高 | 关注 Android 16 Beta，提前测试适配 |
| DeepSeek API 价格调整 | 中 | 中 | 离线降级方案降低 API 调用频率，控制成本 |
| 竞品快速跟进 AI 功能 | 中 | 中 | 持续深耕记忆系统 + 个性化，建立数据壁垒 |
| 用户隐私法规变化 | 低 | 中 | 纯本地存储合规风险低，保持关注即可 |

---

## 十、总结

财务官项目已完成从 0 到 1 的全部功能建设，当前处于**发布准备阶段**。建议按以下节奏推进：

1. **第 1-2 周**：完成 P0 项（自定义分类 UI + 应用商店素材 + 合规文档），具备上架条件
2. **第 3-4 周**：完成 P1 项（离线降级 + 数据备份 + 性能基准 + 核心测试），提升发布质量
3. **发布后 1-2 个月**：按 P2 项迭代，持续优化体验并收集用户反馈
4. **长期**：按 P3 项规划，从"记账工具"向"个人财务助手"演进

**核心原则**：
- **隐私底线不动摇**：任何新功能不得以牺牲本地存储原则为代价
- **AI 差异化持续深化**：记忆系统 + 个性化是竞品难以快速复制的壁垒
- **质量优先于功能**：测试覆盖和性能基准建立后，再扩展新功能

---

> 本文档为动态文档，建议每 2 周根据开发进度和用户反馈更新一次优先级和进度。

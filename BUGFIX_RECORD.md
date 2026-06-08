# Bug 修复记录

**项目**: MALL 电商平台  
**最后更新**: 2026-06-08

---

## 2026-06-08 Agent 商品 ID 持久绑定

### Enhancement: 客服 Agent 会话级商品绑定

**问题**: 从商品详情页进入客服后，只有明确提到商品名时 Agent 才正确回答。追问"还有别的颜色吗""能退货吗"等不带商品名的消息时，Agent 丢失上下文。

**文件**:
- `super-biz-agent/.../dto/ConversationState.java` — 新增 `boundProductId`/`boundProductName` 字段 + `bindProduct()` 方法（首次写入胜出）+ `hasBoundProduct()` + `toPromptContext()` 输出绑定信息
- `super-biz-agent/.../controller/ChatController.java` — `chat()` 请求解析后调用 `session.bindProduct()`；`ChatRequest` 新增 `productId` 字段；流式端点同步支持
- `super-biz-agent/.../service/ChatService.java` — 新增 `resolveProductName()`（会话绑定>请求传入）+ `buildProductContext()`（统一的商品上下文模板）；`createSupervisorAgent` + 4 个 buildXxxAgent + `buildSupervisorPrompt` 全部使用解析后的有效商品名
- `prompts/chat/escalation.md`, `chitchat.md` — 添加 `{productContext}` 占位符
- `prompts/chat/supervisor.md` — 路由规则第3条改为"绑定商品时直接路由，不追问澄清"

**效果**: 第1轮绑定后，后续所有追问（无论是否提商品名）Agent 都自动关联绑定商品。验证结果：问"有什么颜色"→"还有别的颜色吗"→"支持5G吗"，三轮回答均正确关联 OPPO Reno8。

---

### Feature: PC端商品详情页新增客服入口

**文件**: `mall-web-desktop/src/views/product/Index.vue`, `src/components/ChatWidget.vue`, `src/api/chat.js`  
**需求**: 商品详情页没有客服入口，用户无法在购买前咨询商品问题  
**实现**:
1. 新建 `src/api/chat.js` — 封装 `/chat/*` 全部 API（createChatSession / getChatMessages / sendChatMessage / closeChatSession / recallChatMessage）
2. 重写 `ChatWidget.vue`：支持产品上下文（productId/productName/productPic）、快捷问题、轮询等待 Agent 回复（最多15秒）、消息格式化、撤回状态显示
3. 商品详情页底部操作栏新增"客服"圆形按钮（通过 ref 触发 ChatWidget 抽屉），客服组件始终挂载，首次打开自动创建会话
4. **商家端打通**：`ChatServiceImpl` 在创建会话时通过 WebSocket `/topic/chat/newSession` 广播，商家在 mall-admin-web 接管会话后回复写入 DB 并推送到 `/topic/chat/{sessionId}`

### Bug 6: PC端"立即购买"功能不可用

**文件**: `mall-web-desktop/src/views/product/Index.vue`  
**现象**: 点击"立即购买"后下单失败或使用错误的地址/SKU  
**根因**:
1. 加购时 `skuId: null` — 未传递商品 SKU，后端无法正确计算价格
2. `memberReceiveAddressId: 1` — 硬编码地址，忽略了用户实际默认地址
3. 先 `dispatch('cart/addItem')` 再 `get('/cart/list')` 取最后一项 — 存在竞态风险
**修复**:
1. 商品详情加载时存储 `skuStockList`，加购/购买时取第一个可用 SKU 的 ID
2. 下单前调用 `/member/address/list` 获取默认地址（`defaultStatus=1` 优先，其次取列表第一项）
3. 改成直接用 `request.post('/cart/add', ...)` 加购 + 同链路下单，减少 store 中间层竞态
4. 无地址时提示用户先添加地址

### 附带修复: 购物车"加入购物车"也使用 SKU

同上文件，`addToCart()` 方法也改为从 `getActiveSku()` 获取 SKU ID，不再传 null。

---

### Bug 3: PC端购物车价格显示错误 — 商品基础价覆盖SKU价

**文件**: `mall-web-desktop/src/store/modules/cart.js`  
**现象**: 购物车中显示的价格与后端下单实际计算的价格不一致（前端显示 ¥2299，实际扣款 ¥2499）  
**根因**: `fetchCart` 中并行获取商品详情后，用 `product.price`（商品基础价 2299）覆盖了购物车 API 返回的 `item.price`（SKU 价格 2499）。购物车 API 已返回正确 SKU 价格，无需从商品详情重取  
**修复**: 价格、名称、图片均优先使用购物车 API 已有的字段（`item.price` / `item.productName` / `item.productPic`），商品详情 API 仅作为兜底

### Bug 4: PC端下单地址硬编码为ID=1

**文件**: `mall-web-desktop/src/views/cart/Index.vue`  
**现象**: 无论用户设置哪个默认地址，下单时始终使用地址 ID=1  
**根因**: `checkout()` 方法中 `memberReceiveAddressId: 1` 硬编码，没有获取用户真实地址  
**修复**: 下单前调用 `/member/address/list` 获取地址列表，优先使用 `defaultStatus=1` 的默认地址，其次取列表第一个。无地址时提示用户添加。下单成功后刷新购物车

### Bug 5: PC端 order.js API 函数缺失

**文件**: `mall-web-desktop/src/api/order.js`  
**现象**: `generateConfirmOrder` 和 `generateOrder` 未定义，购物车直接通过 `request.post()` 裸调 API  
**修复**: 新增 `generateConfirmOrder(cartIds)` 和 `generateOrder(data)` 两个导出函数

### 附带修复: 支付页金额显示格式

**文件**: `mall-web-desktop/src/views/pay/Index.vue`  
**现象**: Java BigDecimal `2399.0000` 在 JS 中丢失小数位显示  
**修复**: 所有金额展示统一使用 `Number(...).toFixed(2)` 格式化

---

## 2026-05-27 修复汇总

### Bug 1: 智能客服 Agent 不可用 → "Agent服务暂不可用"

**文件**: `super-biz-agent` 服务（独立进程，端口 9900）、`mall-portal/.../ChatServiceImpl.java`  
**现象**: 用户发送消息后返回 "NEED_HUMAN: Agent服务暂不可用"  
**根因**: super-biz-agent 是独立 Spring Boot 服务，不会随 mall-admin(8080) 或 mall-portal(8085) 自动启动。AgentClient 请求 `http://localhost:9900/api/chat` 时连接被拒绝  
**排查**: `netstat -ano | findstr :9900` 无监听 → 确认 agent 未启动  
**修复**: `java -jar super-biz-agent-1.0-SNAPSHOT.jar` 手动启动 agent，端口 9900 恢复监听

**复盘**: 
- docker-compose.yml 不包含 super-biz-agent 容器，IDE 也不自动启动它
- 建议：在 docker-compose 中添加 agent 服务，或编写启动脚本统一管理

---

### Bug 2: return 包编译报错 → package 关键字冲突 + 文件残留

**文件**: `super-biz-agent/.../agent/tool/return/*.java`（4 个 tool 类 + service + controller）  
**现象**: IDE 中 `org.example.agent.tool.return` 包下全部文件报红，编译失败 `需要<标识符>`  
**根因**:  
1. **`return` 是 Java 关键字**：包名 `tool.return` 中 `return` 在部分 javac 版本下被误判为语句关键字，编译失败  
2. **源文件残留**：`tool/ReturnAuditTools.java`（旧位置，package 声明不匹配）与新位置 `tool/audit/ReturnAuditTools.java` 同时存在，Spring `@ComponentScan` 发现同名 Bean → `ConflictingBeanDefinitionException`  
3. **文件意外丢失**：`ReturnAuditTools.java` 创建后又消失，`ReturnAgentService` 中 `@Autowired` 找不到依赖类

**修复**:
- 包名 `tool.return` → `tool.audit`（避免 Java 关键字）
- 删除残留旧文件 `tool/ReturnAuditTools.java`
- 补全丢失文件 `ReturnAuditTools.java`
- 更新 `ReturnAgentService.java` 中 import 引用

**复盘**:
- 命名包/类时避免 Java 保留字（`return`、`class`、`new` 等）
- 移动/重命名包时应确保旧路径文件完全删除
- 运行中的 JAR 会锁定 target 目录，需先 `taskkill` 再 `mvn clean`

---

### Bug 3: Milvus FAQ 集合加载失败 → 65535 collection not found

**文件**: `super-biz-agent/.../service/FaqInitializer.java`  
**现象**: 启动日志 `LoadCollectionRequest collectionName:faq failed, error code: 65535, collection not found`  
**根因**: `FaqInitializer.init()` 每次启动都 `dropCollection("faq")` + 立即重建。Milvus 的 `dropCollection` 是**异步操作**，删除尚未完全生效时 `loadCollection` 已执行，导致 65535  
**连锁影响**: 每次启动 150 条 FAQ 重新向量化 → 启动耗时 ~100 秒  
**修复**: 已存在集合跳过删除/重建，只调用 `loadCollection` 确保加载到内存。启动时间从 ~100 秒降至 **~5 秒**

**复盘**:
- 分布式/异步系统（如 Milvus）中，删除操作后不能假设结果立即可见
- 初始化逻辑应设计为幂等：已存在的资源直接复用，避免 destroy + recreate
- 每次启动重新向量化 150 条数据是对 DashScope API 配额和启动时间的浪费

---

## 2026-05-27 功能增强：会话上下文绑定

### 改动背景

Agent 对话链中缺失关键上下文：agent 不知道**哪个用户**在问**哪个商品**。
- 只有 `productName` 字符串，无 `productId`
- 无 `userId`/`memberId`，agent 无法个性化
- 客服会话历史仅存 agent 内存，重启即丢失
- 商家端回复完全绕过 agent

### 改动清单

**super-biz-agent（新增 3，修改 2）**

| 文件 | 改动 |
|------|------|
| `dto/ContextEnvelope.java` | **新增**：统一上下文对象（UserInfo + ProductInfo + MessageInfo + HistoryMessage），替代零散 Map 传参 |
| `controller/ChatController.java` | **修改**：`/api/chat` 同时兼容旧 ChatRequest 和新 ContextEnvelope；新增 `/api/chat/context/sync` 端点供商家端同步；`SessionInfo` 新增 `replaceHistory`/`appendSingle` |
| `service/ChatService.java` | **修改**：`createSupervisorAgent` 新增 `contextSummary` 参数；4 个子 Agent（售前/售后/升级/闲聊）+ Supervisor 的 system prompt 全部注入 `userId/productId/conversationId` |

**mall-portal（修改 3）**

| 文件 | 改动 |
|------|------|
| `dao/ChatDao.java` + `ChatDao.xml` | **修改**：新增 `getRecentMessages(sessionId, limit)` 查询 DB 中最近消息 |
| `component/AgentClient.java` | **重写**：`ask()` 方法改为构建完整 ContextEnvelope（userId/productId/productPic/history），同时保留旧字段兼容 |
| `service/impl/ChatServiceImpl.java` | **修改**：`sendMessage()` 从 session 提取 memberId/productId/productPic；新增 `buildHistory()` 从 DB 加载消息历史传给 AgentClient |

**mall-admin（修改 1）**

| 文件 | 改动 |
|------|------|
| `controller/ChatAdminController.java` | **修改**：商家回复后异步 `POST /api/chat/context/sync` 通知 agent 同步上下文 |
| `application.yml` | **修改**：新增 `agent.url` 配置项 |

### 核心设计决策

| 决策 | 理由 |
|------|------|
| 用一个 ContextEnvelope 替代零散字段 | 扩展性好，新增字段不破坏现有接口；一次传递全部所需信息 |
| 历史从 DB 传入而非依赖 agent 内存 | agent 重启不丢上下文；商家端回复不会导致 agent 视图不同步 |
| 所有子 Agent 统一注入 userId+productId | 修复了 post_sales/escalation/chitchat 缺少产品上下文的问题 |
| 商家端异步通知而非同步阻塞 | 不增加商家回复延迟，agent 上下文最终一致即可 |
| 兼容旧格式 | 旧 ChatRequest 仍可正常工作，平滑迁移 |

### 经验总结

1. **上下文传递要"一次给够"**：不要在调用链的每个环节逐个补字段，设计一个统一上下文对象，所有调用方都使用同一结构。零散的 Map 传参维护成本高，字段容易遗漏。

2. **前端传 ID，后端补上下文**：前端只传 productId 即可，后端从 DB 查商品详情、从 session 查用户信息，然后构建完整 ContextEnvelope 发给 agent。前端不应该承担构造上下文的职责。

3. **agent 内存状态不可信**：会话历史必须从 DB（source of truth）加载，agent 内存只是缓存。商家端的回复必须同步回 agent，否则 agent 的对话视图与用户实际体验脱节。

4. **子 Agent 要平等对待**：SupervisorAgent 的每个子 Agent 都应该收到完整的上下文信息。如果只给 pre_sales 注入 productName 而 post_sales 没有，当 supervisor 路由到 post_sales 时会导致上下文丢失。

5. **向后兼容很重要**：ContextEnvelope 是新格式，但旧 ChatRequest 格式的调用方（如 `/chat_stream` SSE 端点）仍需保持工作。采用 `@RequestBody String` + 手动解析的方案，根据请求体是否包含 `user`/`message` 字段自动判断格式。

---

## 2026-05-26 修复汇总

### Bug 1: 登录 Content-Type 不匹配 → "request ok"

**文件**: `mall-app-web-master/.../api/member.js`  
**现象**: 输入账号密码后显示"request ok"，实际未登录  
**根因**: 前端 `content-type: application/x-www-form-urlencoded`，后端 `@RequestBody` 只接受 JSON。Spring 415 → uni-app 封装为 `errMsg: "request ok"`  
**修复**: 移除 `memberLogin()` 的 form-urlencoded header，使用默认 JSON

---

### Bug 2: 密码哈希 BCrypt vs MD5 不匹配

**文件**: `mall-portal/.../UmsMemberServiceImpl.java`  
**现象**: 修复 Bug1 后登录返回"密码错误"  
**根因**: DB 存 BCrypt(`$2a$10$...`)，`login()` 用 `DigestUtils.md5DigestAsHex()` 比对  
**修复**: 注入 `PasswordEncoder`，BCrypt 优先 + MD5 兜底；注册同步改 `passwordEncoder.encode()`

---

### Bug 3: 下单接口强制要求 X-Member-Id 头

**文件**: `mall-portal/.../OmsPortalOrderController.java`  
**现象**: 已登录用户下单返回"用户未登录"  
**根因**: `generateOrder()` 从自定义头 `X-Member-Id` 取用户ID，前端只发 JWT token  
**修复**: `X-Member-Id` 为空时兜底 `request.getAttribute("memberId")`；sign/timestamp 改为仅提供时验证

---

### Bug 4: 支付接口 Content-Type 不匹配

**文件**: `mall-app-web-master/.../api/order.js`  
**现象**: 点击"确认支付"返回"request ok"  
**根因**: 同 Bug1 — `payOrderSuccess` 等 4 个函数设置 form-urlencoded header  
**修复**: 全部改用 `params`（URL 查询参数），后端 `@RequestParam` 直接读取

---

### Bug 5: Druid WallFilter 误拦截 SQL

**文件**: `mall-portal/.../application.yml`  
**现象**: 下单 500，`sql injection violation ... insert into oms_order_item`  
**根因**: Druid WallFilter 对 `PortalOrderItemDao.insertList` 多行插入解析报错  
**修复**: filters `stat,wall,slf4j` → `stat,slf4j`

---

### Bug 6: RateLimiter Lua 脚本为空 → NPE

**文件**: `mall-portal/.../RedisRateLimiter.java`  
**现象**: `@RateLimit` 切面拦截 `generateOrder` 时 NPE: `script is null`  
**根因**: `@PostConstruct init()` 加载 Lua 脚本失败（mvn spring-boot:run classpath 不包含）  
**修复**: `tryFixedWindow`/`trySlidingWindow`/`tryTokenBucket` 首行加 null 检查降级放行

---

### Bug 7: RocketMQ sender null → 事务回滚

**文件**: `mall-portal/.../OmsPortalOrderServiceImpl.java`  
**现象**: 下单 500，`rocketMQCancelOrderSender is null`  
**根因**: `@Autowired(required = false)` MQ 未启动时为 null，NPE 导致事务回滚  
**修复**: null 检查 + try-catch，MQ 不可用时优雅跳过延迟取消消息

---

### Bug 8: 商家端订单列表无序

**文件**: `mall-admin/.../OmsOrderDao.xml`  
**现象**: 商家端订单列表未按时间倒序  
**修复**: 添加 `ORDER BY create_time DESC`

---

### Bug 9: Agent 返回 NEED_HUMAN 时用户无反馈

**文件**: `mall-portal/.../ChatServiceImpl.java`  
**现象**: FAQ 未匹配时用户提问后看不到任何回复  
**根因**: `sendMessage()` 只处理 `!answer.startsWith("NEED_HUMAN")`，转人工和异常分支不创建消息  
**修复**: 增加 NEED_HUMAN 分支（创建"已转人工"提示）+ catch 降级兜底（创建"系统繁忙"提示）

---

### Bug 10: 商家端聊天界面显示 JSON 格式字符

**文件**: `super-biz-agent/.../ChatService.java`  
**现象**: 商家端客服聊天窗口的 AI 自动回复显示 `[AssistantMessage [...], ToolResponseMessage [{"status":"success"...}]]` 或 `{"query":"...","results":[...]}` 等 JSON/Java 对象转储字符  
**根因**: `extractAnswer()` 第 218 行 `val.get().toString()` 对 `AssistantMessage`、`List<Message>`、`Map` 等复杂类型暴力调用 `.toString()`，产生 Java 默认序列化文本（含嵌套 JSON）。`"messages"` key 降级时取出包含工具调用结果的整个消息列表，`isRawDump` 检测逻辑仅处理 `"AssistantMessage ["` 前缀，漏掉 `[AssistantMessage`（数组）和纯 JSON  
**修复**: 
- 类型安全提取：`AssistantMessage` → `.getText()`，`Collection` → 遍历找最后一条 `AssistantMessage`，`String` → 直接用
- 新增 `isRawDump()` 过滤：以 `{`、`[`、`AssistantMessage`、`ToolResponse`、`Message [` 开头的字符串视为对象转储，跳过
- 参考 `AiOpsService.extractFinalReport()` 的正确做法（类型转换 + `.getText()`）

**影响范围**: 所有 AI 客服自动回复消息（售前/售后/升级/闲聊 4 个子 Agent 输出均经过 `extractAnswer()` 提取）

---

## 功能记录

### AI 客服商品 FAQ 知识库（2026-05-26）

**新建文件**:
- `super-biz-agent/faq/product_faq.json` — 150 条中文商品 FAQ
- `super-biz-agent/scripts/generate_faq.py` — Python 自动生成脚本

**修改文件**:
- `FaqInitializer.java` — 启动时从 JSON 加载 FAQ → Milvus
- `ChatService.java` — 工具精简(FaqTools+DateTimeTools)、Prompt 重写为纯电商客服、商品上下文注入
- `ChatController.java` — ChatRequest 增加 productName 字段
- `AgentClient.java` — ask() 增加 productName 参数
- `ChatServiceImpl.java` — 上下文传递 + NEED_HUMAN/异常降级处理

**用户端聊天页面**:
- `pages/chat/chat.vue` — AI 客服聊天 UI
- `api/chat.js` — 聊天 API 封装
- `pages/product/product.vue` — 底部导航增加"客服"按钮
- `pages.json` — 添加 chat 路由

**Agent 对话与商品绑定**: 用户说"这个""它""该商品"等指代词时，Agent 根据会话绑定的 productName 自动关联到当前商品

### 项目中的 Agent（共 7 个）

| # | 名称 | 类型 | 用途 |
|---|------|------|------|
| 1 | agent_router | SupervisorAgent | 客服路由控制器 `/api/chat` |
| 2 | pre_sales_agent | ReactAgent | 售前咨询（商品/价格/对比/推荐） |
| 3 | post_sales_agent | ReactAgent | 售后支持（退货/退款/物流/保修） |
| 4 | escalation_agent | ReactAgent | 人工升级（投诉/复杂纠纷） |
| 5 | chitchat_agent | ReactAgent | 闲聊处理（问候/感谢） |
| 6 | return_audit_agent | ReactAgent | 退货审核 `/api/return/audit` |
| 7 | rule_judge_agent | ReactAgent | 规则判定专家（语义消歧） |

> **架构演进**: 退货审核已从 Plan-Execute (Planner+Executor+Supervisor) 回退为单 ReAct Agent。设计经验保存在 `super-biz-agent/rag-test/docs/plan_execute_patterns.md`。

---

## 架构教训

1. **form-urlencoded vs JSON**: uni-app `luch-request` 默认 JSON，手动设 form-urlencoded 导致 Spring `@RequestBody` 解析失败。用 `params` 或 JSON
2. **@Autowired(required = false)**: 可选 Bean 必须判空，否则 NPE 级联故障
3. **Druid WallFilter**: 开发环境易误判复杂 SQL，建议关闭
4. **消息队列解耦**: 下单不应因取消消息发送失败而回滚整个订单
5. **HBuilderX 项目**: uni-app HBuilderX 格式项目无需 package.json/node_modules，内置编译器处理
6. **Agent 降级**: 转人工和异常分支必须有用户可见的提示消息，不能静默丢弃
7. **OverAllState 值提取**: `state.value(key)` 返回类型不确定（可能是 `AssistantMessage`/`List`/`String`/`Map`），禁止直接 `.toString()`。必须类型判断后用专用方法（如 `.getText()`），否则前端收到 Java 序列化/JSON 转储文本

---

## 2026-05-27 功能更新

### 接入退货审核规则到客服对话

**修改文件**: `ChatService.java`  
**内容**: post_sales_agent 新增 `ReturnRuleKnowledgeTools` + `DateTimeCalculateTools`，用户问"能不能退"时可实时查询：
- `queryStrictRejectRules` — 检查商品是否属于不可退货品类（生鲜/数字商品/内衣等）
- `queryAutoApproveRules` — 查询自动通过退货的条件
- `queryReceiptThresholds` — 7天/15天/30天退货窗口
- `calculateReceiveDays` — 根据收货时间计算处于哪个窗口
- `checkEscalationKeywords` — 检测投诉/12315/律师等敏感词自动升级

**退货审核Agent架构**（`ReturnAgentService`）: 单 ReAct Agent + 7 工具 + 判定框架 prompt，短路逻辑内置，支持独立 `POST /api/return/audit` API 和客服对话内嵌两种调用方式。已从 Plan-Execute 三 Agent 模式回退为 ReAct。

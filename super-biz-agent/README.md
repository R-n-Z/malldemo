# SuperBizAgent

> 基于 Spring AI Alibaba + DashScope + Milvus 的企业级智能业务 Agent 系统

## 📖 项目简介

MALL 电商平台的 AI 智能层，包含两大核心业务模块：

### 1. 智能客服 Agent（ChatService）
采用 **1 SupervisorAgent + 4 ReactAgent** 的编排架构，覆盖售前咨询/售后支持/人工升级/闲聊四大场景。集成 Milvus FAQ 知识库（150 条商品 Q&A）和退货规则库，支持多轮对话、指代消解和结构化对话状态管理。

### 2. 退货审核 Agent（ReturnAgentService）
基于 **单 ReactAgent + 7 工具 + 判定框架 prompt** 的架构，自主完成退货申请的品类限制/退货条件/时间窗口/升级风险四维度审核。集成混合检索（HNSW 向量 + 三层漏斗精确匹配），支持短路逻辑和 LRU 缓存加速。

## 🚀 核心特性

- ✅ **多 Agent 编排**: SupervisorAgent 智能路由 + 4 技能子 Agent
- ✅ **ReAct 推理**: 退货审核/售后支持自主 Observe→Decide→Act→Observe 循环
- ✅ **混合检索**: 向量语义(HNSW) + 精确关键词(三层漏斗: exact→synonym→fuzzy)
- ✅ **多轮对话**: ConversationState 结构化状态 + 分层记忆(近期原文+远期摘要)
- ✅ **性能优化**: LRU 缓存(184x 加速) + 工具输出精简(~70% token 节省)
- ✅ **流式输出**: SSE 实时推送，支持前端流式渲染
- ✅ **会话管理**: 线程安全的内存会话 + DB 同步恢复

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 3.2.0 | 应用框架 |
| Spring AI Alibaba | 1.1.0-RC2 | AI Agent 框架 (ReactAgent + SupervisorAgent) |
| DashScope | 2.17.0 | 阿里云 AI 服务 (qwen3-max + text-embedding-v4) |
| Milvus | 2.6.10 | 向量数据库 (HNSW 索引, L2 度量) |

## 📦 项目结构

```
super-biz-agent/
├── src/main/java/org/example/
│   ├── agent/tool/                    # Agent 工具集
│   │   ├── FaqTools.java              # FAQ 向量检索工具 (searchFaq)
│   │   ├── DateTimeTools.java         # 时间工具 (闲聊用)
│   │   └── audit/                     # 退货审核工具集
│   │       ├── ReturnAuditTools.java  # 退货订单查询
│   │       ├── ReturnOrderTools.java  # 订单详情/拒绝计数
│   │       ├── ReturnRuleKnowledgeTools.java  # 规则知识库查询
│   │       ├── DateTimeCalculateTools.java    # 收货天数计算
│   │       ├── HybridSearchTools.java         # 混合检索 (向量+精确)
│   │       └── ExactMatchTools.java           # 精确匹配 (三层漏斗)
│   ├── service/
│   │   ├── ChatService.java           # 客服 SuperviorAgent 构建服务 ⭐
│   │   ├── ReturnAgentService.java    # 退货审核 ReAct Agent 服务 ⭐
│   │   ├── ReturnRuleAgentService.java # 规则判定 Agent (含 analyzeReturnText 工具)
│   │   ├── RagService.java            # RAG 检索服务
│   │   ├── VectorEmbeddingService.java # 向量嵌入服务
│   │   ├── VectorSearchService.java   # 向量搜索服务
│   │   ├── VectorIndexService.java    # 向量索引管理
│   │   ├── DocumentChunkService.java  # 文档分片服务
│   │   ├── FaqInitializer.java        # FAQ 初始化 (Milvus 加载)
│   │   └── RuleKeywordInitializer.java # 规则关键词初始化
│   ├── controller/
│   │   ├── ChatController.java        # 客服对话 API ⭐
│   │   ├── ReturnAuditController.java # 退货审核 API
│   │   └── RagTestController.java     # RAG 测试端点
│   ├── config/                        # 配置类
│   ├── dto/                           # DTO 对象
│   │   ├── ConversationState.java     # 结构化对话状态
│   │   ├── ContextEnvelope.java       # 统一上下文对象
│   │   ├── AIOpsRequest.java          # AIOps 请求
│   │   └── ReturnAuditRequest/Response.java
│   ├── client/                        # 客户端工厂
│   └── constant/                      # 常量定义
├── src/main/resources/
│   ├── prompts/                       # Agent System Prompt 模板
│   │   ├── chat/
│   │   │   ├── supervisor.md          # Supervisor 路由 prompt
│   │   │   ├── pre_sales.md           # 售前 Agent prompt
│   │   │   ├── post_sales.md          # 售后 Agent prompt (ReAct)
│   │   │   ├── escalation.md          # 升级 Agent prompt
│   │   │   └── chitchat.md            # 闲聊 Agent prompt
│   │   └── audit/
│   │       ├── return_audit.md        # 退货审核 Agent prompt (ReAct)
│   │       └── rule_judge.md          # 规则判定 Agent prompt
│   ├── audit/
│   │   └── rules.json                 # 退货规则定义 (4 条自动通过 + 20+ 升级词 + 6 类拒绝)
│   ├── faq/
│   │   └── product_faq.json           # 商品 FAQ 知识库 (150 条)
│   ├── static/                        # Web 测试界面
│   └── application.yml                # 应用配置
├── rag-test/                          # RAG 检索测试 + 性能评估
│   ├── scripts/                       # Python 评估脚本
│   │   ├── evaluate.py                # 检索评估器
│   │   ├── scan_weights.py            # 权重实时扫描
│   │   ├── test_consistency.py        # 一致性测试
│   │   └── analyze_agent_metrics.py   # Agent 指标分析
│   ├── docs/
│   │   └── plan_execute_patterns.md   # Plan-Execute 设计模式总结
│   ├── README.md                      # RAG 测试文档
│   └── PERFORMANCE_REPORT.md          # 性能报告
├── scripts/
│   └── generate_faq.py                # FAQ 自动生成脚本
├── faq/                               # FAQ JSON 文件
├── vector-database.yml                # Milvus Docker 编排
└── pom.xml
```

## 🏗️ Agent 架构详解

### 客服 Agent — SupervisorAgent 编排

```
SupervisorAgent "agent_router" (recursionLimit=3)
  │
  ├── pre_sales_agent  (ReactAgent)
  │   └── FaqTools.searchFaq()
  │   职责: 商品信息、价格、优惠、库存、型号对比、品牌推荐
  │
  ├── post_sales_agent (ReactAgent)
  │   └── FaqTools + ReturnRuleKnowledgeTools + DateTimeCalculateTools
  │   职责: 退货/退款/换货资格判断、物流、保修（ReAct 推理循环）
  │
  ├── escalation_agent (ReactAgent, 零工具)
  │   职责: 投诉、复杂纠纷、法律合规 → 转人工
  │
  └── chitchat_agent   (ReactAgent)
      └── DateTimeTools.getCurrentDateTime()
      职责: 问候、感谢、告别、无关话题
```

**路由策略**:
- 商品/价格/对比/推荐 → `pre_sales_agent`
- 退货/退款/物流/保修 → `post_sales_agent`
- 投诉/律师/法律/不确定 → `escalation_agent`
- 问候/感谢/无关话题 → `chitchat_agent`

**多轮对话管理**:
- 状态管理: `ConversationState` (意图/实体/待澄清问题/轮次)
- 分层记忆: 近期 3 轮原文 (~200 tokens) + 老轮次压缩摘要 (~50 tokens)
- 指代消解: 用户说"这个"时从 entities 推断指代对象
- 会话绑定: conversationId ↔ userId ↔ productId ↔ productName

### 退货审核 Agent — ReAct 单 Agent

```
return_audit_agent (ReactAgent, 7 tools)
  │
  ├── 信息收集阶段
  │   ├── getApplyDetail       — 查询退货申请详情
  │   ├── getRejectCount       — 查询用户连续拒绝次数
  │   └── analyzeReturnText    — 语义分析 (混合检索+精确匹配封装)
  │
  └── 规则检查阶段 (选择性调用)
      ├── queryStrictRejectRules   — 不可退品类检查
      ├── queryAutoApproveRules    — 自动通过条件检查
      ├── queryReceiptThresholds   — 天数阈值查询
      ├── getOrderTime             — 订单发货时间查询
      └── calculateReceiveDays     — 收货天数计算
```

**判定框架** (4 维度, 按优先级):
1. **发货状态** (最高): 未发货 → AA-000 无条件通过, 跳过所有后续检查
2. **用户历史**: rejectCount ≥ 3 → 直接转人工
3. **品类限制**: strict_reject 命中 → 拒绝, 跳过 auto_approve
4. **退货条件**: auto_approve + 时间窗口匹配

**短路规则**:
```
deliveryTime=null → 直接 FINISH (AA-000)
rejectCount ≥ 3  → 直接 FINISH (转人工)
strict_reject 命中 → 跳过 auto_approve + 时间检查
信息足够 → 立即 FINISH, 不调多余工具
```

## 📡 核心 API

### 1. 智能客服对话

**普通对话**
```bash
POST /api/chat
Content-Type: application/json

# 新格式 (ContextEnvelope, 推荐)
{
  "sessionId": "session-123",
  "user": {"userId": 1, "username": "test"},
  "product": {"productId": 100, "productName": "iPhone 14"},
  "message": {"content": "这个手机支持5G吗？"}
}

# 旧格式 (兼容)
{
  "Id": "session-123",
  "Question": "这个手机支持5G吗？",
  "productName": "iPhone 14"
}
```

**流式对话** (SSE)
```bash
POST /api/chat_stream
Content-Type: application/json

{
  "Id": "session-123",
  "Question": "什么是向量数据库？"
}
```

### 2. 退货审核

```bash
POST /api/return/audit
Content-Type: application/json

{
  "applyId": 12345
}
```

返回 Markdown 格式审核报告，包含四维度分析和最终决策。

### 3. 会话管理

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/chat/session/{sessionId}` | GET | 查询会话信息 |
| `/api/chat/clear` | POST | 清空会话历史 |
| `/api/chat/context/sync` | POST | 商家端回复后同步上下文 |

### 4. 文件上传

```bash
POST /api/upload -F "file=@document.txt"
GET /milvus/health  # Milvus 健康检查
```

## ⚙️ 核心配置

### application.yml 关键配置

```yaml
server:
  port: 9900

# Milvus 向量数据库
milvus:
  host: localhost
  port: 19530

# DashScope AI 服务
spring:
  ai:
    dashscope:
      api-key: ${DASHSCOPE_API_KEY}

# RAG 检索
rag:
  top-k: 3
  model: "qwen3-max"

# 混合检索权重 (差分进化优化)
rule:
  rag:
    hybrid:
      vector-top-k: 6
      vector-threshold: 0.26
      vector-weight: 0.65
      keyword-weight: 0.30
    fuzzy:
      max-relative-distance: 0.35
      max-keyword-length: 10

# 退货审核
return:
  audit:
    rejection:
      max-consecutive: 3
    receipt:
      unconditional-days: 7
      conditional-days: 15

# 文档分片
document:
  chunk:
    max-size: 800
    overlap: 100
```

## 🚀 快速开始

### 1. 启动 Milvus 向量数据库

```bash
docker compose -f vector-database.yml up -d
```

### 2. 启动 Agent 服务

```bash
# 设置 API Key
export DASHSCOPE_API_KEY=your-api-key

# 构建
mvn clean package -DskipTests

# 启动
java -jar target/super-biz-agent-1.0-SNAPSHOT.jar
```

### 3. 验证

```bash
# 健康检查
curl http://localhost:9900/milvus/health

# 智能客服对话
curl -X POST http://localhost:9900/api/chat \
  -H "Content-Type: application/json" \
  -d '{"Id":"test","Question":"iPhone 14支持5G吗？","productName":"iPhone 14"}'
```

## 🧠 知识库体系

### FAQ 知识库
- **数据**: 150 条商品 Q&A, Python 脚本从 MySQL 自动生成
- **向量模型**: DashScope text-embedding-v4 (1024 维)
- **检索**: Milvus HNSW 纯向量语义检索 (L2)
- **覆盖品类**: 手机通讯(56)、T恤(20)、电视(14)、男鞋(14)、厨卫/平板/硬盘/笔记本(各7)、品牌(8)

### 退货规则知识库 (rules.json)
- **自动通过规则**: 4 条 (AA-000 未发货, AA-001 7天无理由, AA-002 质量问题, AA-003 描述不符, AA-004 物流损坏)
- **严格拒绝品类**: 6 类 (生鲜易腐/数字商品/个人卫生/定制/消耗品/限时抢购)
- **升级关键词**: 20+ 条 (投诉/12315/律师/工商/媒体/假货/欺诈/过敏等), 含同义词
- **检索方式**: 混合检索 = 向量路(HNSW) + 精确路(三层漏斗: exact→synonym→fuzzy)

## 📊 性能数据

| 优化项 | 效果 | 说明 |
|--------|------|------|
| IVF_FLAT → HNSW | 冷启动退化 0 | 全图在内存, 无需预热 |
| LRU 缓存 | 184x 加速 | analyzeReturnText 缓存 100 条 |
| 工具输出精简 | ~70% token 节省 | 600→180 chars |
| 三层漏斗精确匹配 | Recall@1 59.5% | 同义词层贡献最大(+17pp) |
| 混合检索 | Hit@3 84.5%, MRR@3 0.75 | 向量+精确双路并行 |
| 差分进化权重优化 | Hit@3 71.9%→83.9% | scan_weights.py 实时扫描 |

## 🔑 关键设计决策

### 为什么用 Agent 而非传统规则引擎
传统智能客服基于意图分类 + 规则引擎（if-else + API 调用），对口语化、歧义、复杂语义理解不足。Agent 让 LLM 自主推理 + 工具调用，可消歧、可模糊匹配、可动态短路。

### 为什么退货审核用 ReAct 而非 Plan-Execute
工具数 ≤7、短路逻辑可 prompt 内置的场景下，Plan-Execute 的 3 Agent 编排层是过度设计：
- Plan-Execute 固定 token 开销 ~2000 tokens/轮，ReAct ~800 tokens/轮
- 维护复杂度: 3 个 prompt 需协同 vs 1 个 prompt
- 可调试性: Supervisor 调度链 vs Agent 直接工具调用链
- 详细分析见 `rag-test/docs/plan_execute_patterns.md`

### 为什么 FAQ 不用混合检索
FAQ 是长文本语义匹配（"能用微信付吗"→"支持哪些支付方式"），没有"漏掉就出事"的专有名词。精确路在 FAQ 场景几乎零命中，纯向量足够。

### 为什么保留 JSON 规则读取
检索回答"匹配了什么关键词"，规则读取回答"规则具体是什么"（完整条件/天数/凭证要求）。Agent 做决策需要规则全文，两者互补不可替代。

## 🧪 RAG 测试

```bash
# 评估检索性能
cd rag-test
python scripts/evaluate.py

# 扫描最优权重 (无需重启, 3分钟9组)
python scripts/scan_weights.py

# 一致性测试
python scripts/test_consistency.py

# Agent 指标分析
python scripts/analyze_agent_metrics.py
```

**版本**: v2.0.0  
**作者**: chief  
**许可证**: MIT

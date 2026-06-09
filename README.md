# MALL 电商平台

## 项目简介

MALL 是一套完整的电商系统，包含商家管理后台、用户移动端商城、PC 桌面商城、AI 客服系统。

- **后端**：Spring Boot 2.7.5 + MyBatis + MySQL 8.0 + Redis 7
- **商家端前端**：Vue 2.x + Element UI
- **用户移动端**：Uni-app（H5 / 微信小程序 / App）
- **用户 PC 端**：Vue 2.x + Element UI（桌面浏览器）
- **AI 客服**：Python FastAPI + LangChain + LangGraph + DashScope（通义千问）
- **数据库**：MySQL 8.0，MyBatis ORM
- **缓存**：Redis 7
- **文件存储**：MinIO（S3 兼容）

---

## 服务地址

### 基础设施（Docker）

| 服务 | 端口 | 账号/密码 |
|------|------|-----------|
| MySQL | `3306` | `root` / `root` |
| Redis | `6379` | 无密码 |
| MinIO Console | `9003` | `minioadmin` / `minioadmin` |
| Milvus | `19530` | 无 |
| Milvus Attu（管理UI） | `8000` | 无 |

### 后端服务

| 模块 | 端口 | 说明 |
|------|------|------|
| **mall-admin** | `8080` | 商家管理后台 API |
| **mall-portal** | `8085` | 用户端商城 API（含客服） |
| **super-biz-agent (Python)** | `9900` | AI 客服 Agent（FastAPI + LangGraph） |

### 前端应用

| 应用 | 端口 | 说明 |
|------|------|------|
| 商家管理后台 | `8888` | Vue 2.x 商家端 |
| 用户移动端 H5 | `8060` | Uni-app 商城 |
| 用户 PC 端 | `8090` | Vue 2.x 桌面商城 |

---

## 账号信息

| 端 | 账号 | 密码 |
|----|------|------|
| 商家端 | `admin` | `123456` |
| 用户端 | `test` | `123456` |

---

## 项目结构

```
malldemo-python/
├── mall-master/                             # 后端（Spring Boot 2.7.5 多模块）
│   ├── mall-common/                         # 公共模块
│   ├── mall-mbg/                            # MyBatis 生成的 DAO/实体
│   ├── mall-security/                       # JWT + Spring Security
│   ├── mall-admin/                          # 商家端 API (8080)
│   └── mall-portal/                         # 用户端 API (8085，含客服)
├── mall-admin-web-master/                   # 商家端前端（Vue 2.x + Element UI）
│   └── mall-admin-web-master/
├── mall-web-desktop/                        # 用户 PC 端前端（Vue 2.x + Element UI）
├── mall-app-web-master/                     # 用户移动端前端（Uni-app）
│   └── mall-app-web-master/
├── super_biz_agent_py/                      # AI 客服 Agent（Python FastAPI + LangGraph）
│   │                                        #   Git Submodule → mallagent-python
│   ├── app/api/chat.py                      #   客服对话 API（SupervisorAgent 路由）
│   ├── app/services/chat_service.py         #   LangGraph SupervisorAgent + 4子Agent
│   ├── app/tools/faq_tools.py               #   FAQ 向量检索 + 查询增强
│   ├── prompts/chat/                        #   Agent Prompt 模板（5个）
│   ├── data/faq/product_faq.json            #   商品FAQ知识库（100条）
│   └── vector-database.yml                  #   Docker 编排（Milvus 向量库）
├── docker-compose.yml                       # Docker 编排（MySQL/Redis/MinIO）
├── README.md
└── BUGFIX_RECORD.md                         # Bug修复记录
```

---

## 启动命令

### 方式一：一键启动

**Windows**：
```powershell
# 1. 启动所有基础服务
docker-compose up -d
cd super_biz_agent_py
docker-compose -f vector-database.yml up -d
cd ..

# 2. 启动后端
cd mall-master
start "Admin API" mvnw.cmd spring-boot:run -pl mall-admin
start "Portal API" mvnw.cmd spring-boot:run -pl mall-portal
cd ..

# 3. 启动 AI 客服 Agent（Python）
cd super_biz_agent_py
python -m uvicorn app.main:app --host 0.0.0.0 --port 9900
cd ..

# 4. 启动前端
cd mall-admin-web-master\mall-admin-web-master
start "Admin Web" cmd /c "npm run dev"
cd ..\..

cd mall-web-desktop
start "PC Web" cmd /c "npm run dev"
cd ..

cd mall-app-web-master\mall-app-web-master
start "Mobile H5" cmd /c "npm run dev:h5"
cd ..\..
```

### 方式二：分步启动

#### 1. 基础服务（Docker）
```bash
# MySQL + Redis + MinIO
docker-compose up -d

# Milvus 向量数据库（AI 客服需要）
cd super_biz_agent_py
docker-compose -f vector-database.yml up -d
cd ..
```

#### 2. 商家端后端（8080）
```bash
cd mall-master
./mvnw spring-boot:run -pl mall-admin
```
- Swagger: http://localhost:8080/swagger-ui/index.html

#### 3. 用户端后端（8085）
```bash
cd mall-master
./mvnw spring-boot:run -pl mall-portal
```
- Swagger: http://localhost:8085/swagger-ui/index.html

#### 4. 商家端前端（8888）
```bash
cd mall-admin-web-master\mall-admin-web-master
npm install   # 首次运行
npm run dev
```
- 地址: http://localhost:8888

#### 5. 用户 PC 端（8090）
```bash
cd mall-web-desktop
npm install   # 首次运行
npm run dev
```
- 地址: http://localhost:8090

#### 6. 用户移动端 H5（8060）
```bash
cd mall-app-web-master\mall-app-web-master
npm run dev:h5
```
- 地址: http://localhost:8060

#### 7. AI 客服 Agent（9900）
```bash
cd super_biz_agent_py
pip install -r requirements.txt   # 首次运行
python -m uvicorn app.main:app --host 0.0.0.0 --port 9900
```
- API: `POST http://localhost:9900/api/chat`
- Swagger: http://localhost:9900/docs
- 需要 Milvus（19530）和 DashScope API Key（`.env` 中配置）

---

## AI 客服模块

### 架构

```
用户端（PC / 移动端 / 商家端）
  │
  │  POST /chat/send（REST）         STOMP WebSocket 实时推送
  ▼                                   ▲
Portal API (8085)                      │  /topic/chat/{sessionId}
  │  ChatServiceImpl                   │  /topic/chat/newSession
  │  AgentClient.ask()                │
  ▼                                   │
Agent Python (9900) ──────────────────┘
  │  FastAPI + LangGraph
  │  SupervisorAgent 路由
  ├── pre_sales_agent  (售前) → FaqTools.search_faq() → Milvus FAQ
  ├── post_sales_agent (售后) → 规则库 + 时间计算
  ├── escalation_agent (升级) → 转人工
  └── chitchat_agent   (闲聊) → 问候/感谢
```

### 核心特性

- **多 Agent 编排**：SupervisorAgent 智能路由 + 4 技能子 Agent
- **商品 ID 持久绑定**：从商品详情页进入客服后，跨轮次自动关联商品
- **FAQ 查询增强**：产品上下文注入 + 同义词扩展 + 短查询意图映射
- **WebSocket 实时推送**：用户端和商家端通过 STOMP 订阅消息，无需轮询
- **ContextEnvelope 协议**：Portal 和 Agent 之间通过统一 JSON 格式传递用户/商品/消息上下文

### 客服 API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/chat/session/create` | POST | 创建/获取会话（需登录，绑定 productId） |
| `/chat/send` | POST | 用户发送消息（触发 AI 自动回复） |
| `/chat/messages/{sessionId}` | GET | 获取消息历史 |
| `/chat/sessions` | GET | 商家端查看所有会话 |
| `/chat/session/take/{sessionId}` | POST | 商家接管会话 |
| `/chat/session/close/{sessionId}` | POST | 关闭会话 |

### Agent API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/chat` | POST | 对话（ContextEnvelope 格式） |
| `/api/chat_stream` | POST | 流式对话（SSE） |
| `/api/chat/rag` | POST | RAG 知识库问答 |
| `/api/return/audit` | POST | 退货审核 |

---

## 订单状态

| Status | 含义 | 说明 |
|--------|------|------|
| 0 | 待付款 | 订单已创建，等待支付 |
| 1 | 待发货 | 已支付，等待商家发货 |
| 2 | 已发货 | 商家已发货，等待用户确认收货 |
| 3 | 已完成 | 用户已确认收货 |
| 4 | 已关闭 | 订单已取消/超时关闭 |
| 5 | 无效订单 | 无效交易 |
| 6 | 已退货 | 退货流程完成，订单已退款 |

## 数据库

- **Schema**：`mall`
- **初始化脚本**：`mall-master/document/sql/mall.sql`
- **客服表**：`chat_session`、`chat_message`

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7.5 |
| 安全认证 | Spring Security + JWT |
| ORM | MyBatis + PageHelper |
| 数据库 | MySQL 8.0 + Druid 连接池 |
| 缓存 | Redis 7（Lettuce） |
| 对象存储 | MinIO |
| 商家端前端 | Vue 2.x + Element UI |
| 用户 PC 端 | Vue 2.x + Element UI + Vue Router |
| 用户移动端 | Uni-app（Vue 2.x） |
| 实时通信 | STOMP over WebSocket (SockJS) |
| AI Agent | Python 3.11+ FastAPI + LangChain + LangGraph |
| LLM | 阿里云 DashScope (通义千问 qwen3-max) |
| 向量数据库 | Milvus 2.5.10 (HNSW 索引) |
| Embedding | DashScope text-embedding-v4 (1024维) |
| API 文档 | Springfox Swagger 2 / FastAPI Swagger |
| 构建工具 | Maven 3.9 / npm |

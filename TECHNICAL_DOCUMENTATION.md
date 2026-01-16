# SmartCampus 技术文档

**版本**: 1.0.0
**日期**: 2026-01-08

## 1. 项目概述

SmartCampus 是一个基于 **Spring Boot** 和 **Vue 3** 的现代化智慧校园综合服务平台。其核心特色是深度集成了 **本地大模型 (Ollama + Qwen)**，通过 AI 智能助手实现了自然语言交互式的校园服务办理（如请假、场地预约）。

---

## 2. 技术架构

### 2.1 后端 (Backend)
- **核心框架**: Spring Boot 3.2.x
- **ORM**: MyBatis-Plus (MySQL 8.0)
- **AI 框架**: **Spring AI 1.0.0-M1**
  - **模型服务**: Ollama (本地部署)
  - **模型**: DeepSeek-R1 (8b) (支持中文与工具调用)
- **工具库**: Lombok, Hutool, FastJson2

### 2.2 前端 (Frontend)
- **框架**: Vue 3 (Composition API)
- **构建工具**: Vite
- **UI 组件库**: Element Plus
- **网络请求**: Axios

---

## 3. 核心功能与实现细节

### 3.1 AI 智能助手 (核心亮点)

AI 助手不仅仅是一个聊天机器人，更是一个具备**执行能力**的 Agent。

#### A. 架构设计
1.  **Spring AI ChatClient**: 负责与本地运行的 Ollama 服务通信。
2.  **上下文记忆 (Memory)**:
    - 系统自动从数据库 (`ai_chat_message` 表) 加载最近 **50条** 对话记录。
    - 在发送给 LLM 之前，会将这些历史记录作为 Context 注入，赋予 AI 短期记忆能力。
3.  **动态 System Prompt**:
    - 系统会根据服务器当前时间，动态构建 System Prompt。
    - **作用**: 让 AI 知道“今天”的具体日期，从而能正确推算“明天”或“下周三”的具体时间，防止时空错乱。

#### B. "核弹级" 工具调用策略 (Nuclear Option)
针对 8B 等小参数模型在 Function Calling 上不稳定的问题（如光说不练、参数幻觉），本项目采用了一套**强制指令解析机制**：

1.  **System Prompt 强制指令**:
    - 提示词中明确要求 AI：当意图明确且参数齐全时，**必须**输出特殊格式指令 `[COMMAND:APPLY_LEAVE|type|time|days|reason]`。
    - **新增指令**: 如用户要求“取消所有申请”，AI 输出 `[COMMAND:CANCEL_ALL]`。
    - **新增指令**: 如用户要求“报修”，AI 输出 `[COMMAND:APPLY_REPAIR|地点|故障描述]`。
    - 禁止 AI 输出 JSON，防止格式错误。
2.  **后端正则拦截**:
    - `AiService` 监听 AI 的文本回复。
    - 一旦检测到 `[COMMAND:...]` 模式，立即拦截。
    - **手动解析**指令参数，并直接调用 Java Service (`WorkflowRequestService`) 写入数据库。
4.  **二次确认安全锁 (Two-Step Verification)**:
    - 为了防止 AI 误触发或幻觉参数，实行“两步走”策略：
        - **Step 1**: AI 必须先反问用户：“您确认要申请X假...吗？”（此时不触发指令）。
        - **Step 2**: 只有用户回复“确认”后，AI 才会输出 `[COMMAND...]` 指令进行提交。
5.  **用户反馈**:
    - 执行成功后，系统会自动将 AI 的原始回复替换或追加为 `[系统提示：申请已成功提交！ID: xxx]`，给用户明确的反馈。

### 3.2 业务工作流 (Workflow)

- **通用请求表 (`workflow_request`)**:
  - 统一存储请假 (`leave`) 和 预约 (`booking`) 请求。
  - 字段包括：`user_id`, `type`, `status` (pending/approved), `start_time`, `reason` 等。
- **审批流程**:
  - 目前实现为简化的状态变更（Pending -> Approved/Rejected）。

---

## 4. 关键配置说明

### 4.1 AI模型配置 (`application.yml`)
```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434    # 本地 Ollama 地址
      connection-timeout: 15s             # 连接超时
      read-timeout: 600s                  # 读取超时 (给本地显卡足够推理时间)
      chat:
        model: deepseek-r1:8b
        options:
          temperature: 0.1                # 极低温度，确保指令遵循严格，不瞎编
```

### 4.2 前端超时设置
为了适应本地大模型较慢的推理速度，全链路超时时间均已调优：
- **Axios**: 5分钟 (`timeout: 300000`)
- **Vite Proxy**: 5分钟
- **Tomcat**: 5分钟

---

## 5. 数据库设计

### 5.1 `ai_chat_message` (AI 对话记录)
| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `id` | BIGINT | 主键 |
| `session_id` | BIGINT | 会话ID (目前固定为1) |
| `role` | VARCHAR | `user` 或 `assistant` |
| `content` | TEXT | 聊天内容 |
| `type` | VARCHAR | `text` 或 `tool_call` |
| `create_time` | DATETIME | 创建时间 |

### 5.2 `workflow_request` (业务申请单)
| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `id` | BIGINT | 申请单号 |
| `user_id` | BIGINT | 申请人ID |
| `type` | VARCHAR | `leave` (请假) 或 `booking` (预约) |
| `title` | VARCHAR | 标题 (如 "AI代申请: 病假") |
| `start_time` | DATETIME | 开始时间 |
| `status` | VARCHAR | `pending` (待审批) |

---

## 6. 特别注意

1.  **环境要求**: 必须安装 Ollama 并拉取 `qwen3:8b` (或兼容模型)。
2.  **显卡性能**: 推荐 RTX 3060 及以上显卡以获得流畅对话体验。如使用 CPU 推理，响应时间可能会较长（需依赖我们设置的长超时机制）。
3.  **Lombok**: IDE 需安装 Lombok 插件以支持 `@Data` 注解（部分 Entity 已手动展开 Getter/Setter 以通过编译）。

# 本地 AI 部署与智能体(Agent)集成指南

本文档将指导你如何从零开始部署通过本地大模型，对其进行"训练"（知识库增强），并将其集成到 SmartCampus 系统中，实现"一句话请假"等智能操作。

## 1. 核心架构设计

为了实现你的需求，我们采用 **RAG (检索增强生成) + Function Calling (函数调用)** 的架构：

*   **大脑 (LLM)**: 本地运行的大模型 (如 Qwen2.5, Llama3)，负责理解用户意图。
*   **知识库 (RAG)**: 存储学校的规章制度、操作手册等，让 AI "懂" 学校的规则。
*   **手 (Tools/Functions)**: 预定义的代码接口（如 `submit_leave`），让 AI 能"做"事情。

## 2. 第一步：本地部署大模型 (Ollama)

最简单、最高效的本地部署方式是使用 **Ollama**。

### 2.1 安装与运行
1.  **下载 Ollama**: 访问 [ollama.com](https://ollama.com) 下载 Windows 版本并安装。
2.  **拉取模型**: 打开 CMD 命令行，**Qwen3 (通义千问3.0)** 已经发布，效果更强。请根据你的电脑配置选择版本：

    | 版本 (参数量) | 显存/内存要求 | 推荐场景 | 命令 |
    | :--- | :--- | :--- | :--- |
    | **Qwen3:3b** | 4GB+ | 老旧电脑、纯CPU、追求极速 | `ollama run qwen3:3b` |
    | **Qwen3:8b** (推荐) | 8GB+ | 游戏本 (RTX 3060/4060)、日常开发 | `ollama run qwen3:8b` |
    | **Qwen3:14b** | 16GB+ | 高端显卡 (4080/4090)、追求更好逻辑 | `ollama run qwen3:14b` |

    **推荐命令** (大部分用户):
    ```bash
    ollama run qwen3:8b
    ```

3.  **验证**: 在命令行输入 "你好"，如果回复正常，说明模型已在本地运行 (默认端口 11434)。

## 3. 第二步："训练" AI (RAG 知识库)

通常所说的"训练 AI 懂业务"，在应用开发中实际上是指 **RAG (Retrieval-Augmented Generation)**。你不需要昂贵的显卡去微调模型权重，只需挂载一个知识库。

### 3.1 原理
用户提问 -> 系统在数据库搜索相关文档 -> 将文档片段 + 用户问题一起发给 AI -> AI 结合文档回答。

### 3.2 实现方式
SmartCampus 项目已预留了 `ai_knowledge_base` 表。
1.  **解析文档**: 编写代码读取 PDF/Word 文档。
2.  **向量化 (Embedding)**: 使用文本嵌入模型（如 `text-embedding-v3` 或本地 Ollama 的 `nomic-embed-text`）将文字转为数字向量。
3.  **存储**: 存入支持向量检索的数据库（推荐 PgVector, Milvus 或简单的基于内存的计算）。

*在本项目中，Spring AI 提供了现成的 `VectorStore` 实现，可以直接接入。*

## 4. 第三步：赋予 AI 权限 (Function Calling)

这是实现 "用户说我想请假，AI 自动操作" 的关键。

### 4.1 定义工具 (Tool)
我们需要告诉 AI，我们有哪些能力。并在 Java 后端提供对应的回调函数。

**示例：定义请假工具 (JSON Schema)**
```json
{
  "name": "apply_leave",
  "description": "当用户想要请假时调用此函数",
  "parameters": {
    "type": "object",
    "properties": {
      "type": { "type": "string", "enum": ["sick", "personal"], "description": "请假类型：sick(病假), personal(事假)" },
      "startTime": { "type": "string", "description": "开始时间，格式 YYYY-MM-DD HH:mm:ss" },
      "days": { "type": "integer", "description": "请假天数" },
      "reason": { "type": "string", "description": "请假原因" }
    },
    "required": ["type", "startTime", "days", "reason"]
  }
}
```

### 4.2 后端集成 (Spring AI)
在 `AiService.java` 中，我们需要升级调用逻辑。如果你使用 **Spring AI** (推荐)，代码如下：

```java
// 1. 定义 Java 里的 Function Bean
@Bean
@Description("提交请假申请")
public Function<LeaveRequest, String> applyLeave() {
    return request -> {
        // 调用 Service 层实际写入数据库
        workflowService.submitLeave(request);
        return "请假申请已提交，等待审批。";
    };
}

// 2. 调用 AI 时开启 Function Calling
public String chat(String userMessage) {
    return chatClient.prompt()
        .user(userMessage)
        .functions("applyLeave") // 告诉 AI 有这个工具
        .call()
        .content();
}
```

## 5. 完整交互流程示例

**场景**：用户说 "我明天感冒了，想请假3天"

1.  **前端**: 发送消息到后端。
2.  **后端 (Spring AI)**: 将消息 + 工具定义 ("apply_leave") 发给 Ollama。
3.  **Ollama (AI)**: 分析发现用户意图匹配 "apply_leave"，但缺少 "开始时间" 和 "具体日期"。
4.  **AI 回复**: "请问具体的开始日期是哪一天？" (AI 也会反问以补全信息)。
5.  **用户**: "2026年1月9号"。
6.  **Ollama (AI)**: 参数齐全。返回 **FunctionCall Request**: `apply_leave(type="sick", startTime="2026-01-09", days=3, reason="感冒")`。
7.  **后端**: 
    *   拦截到这个 FunctionCall。
    *   **自动执行 Java 代码** (插入 `workflow_request` 表)。
    *   获取执行结果 "Success"。
    *   再次告诉 AI "执行成功"。
8.  **AI**: 生成最终回复 "您的病假申请已提交成功。"

## 6. 如何在本项目落地

目前你的后端 `AiAgentClient` 是一个简化的 HTTP 调用。要落地上述功能，建议升级为 **Spring AI 框架**：

1.  **引入依赖**:
    ```xml
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-ollama-spring-boot-starter</artifactId>
    </dependency>
    ```
2.  **配置 Config**:
    ```yaml
    spring:
      ai:
        ollama:
          base-url: http://localhost:11434
          chat:
            model: qwen2.5:7b
    ```
3.  **编写 Tools**: 创建 `AiToolsConfig.java` 注册 beans。

---

**总结**: 
1. 下载 Ollama 运行 `qwen2.5`。
2. 在 Java 后端引入 `spring-ai`。
3. 将你的 Service 方法（如 `submitRequest`）包装成 `@Bean` Function。
4. AI 就能自动帮你操作了！

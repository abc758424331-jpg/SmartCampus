# SmartCampus - 基于多模态大模型的智慧校园综合服务平台

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green) ![Vue](https://img.shields.io/badge/Vue-3.0-brightgreen) ![DeepSeek](https://img.shields.io/badge/AI-DeepSeek%20R1-blue)

## 📖 项目简介

**SmartCampus** 是一个融合了生成式人工智能（AIGC）的现代化智慧校园管理系统。与传统系统不同，本项目引入了 **AI Agent（智能体）** 技术，将复杂的校园业务（如请假、报修、场馆预约）封装为自然语言接口。师生只需与 AI 助手对话，即可完成查询与办理，彻底告别繁琐的菜单点击。

本项目核心旨在探索 **本地大模型 (DeepSeek-R1 8b)** 在垂直领域的工程化落地，特别是如何解决小参数模型的幻觉问题与指令遵循难题。

---

## ✨ 核心亮点

### 1. 🤖 AI 智能导办 (LUI + GUI)
*   **一语即办**：支持 "帮我请明天病假"、"预约图书馆A01座位" 等自然语言指令。
*   **智能反问**：AI 具备 Slot Filling（槽位填充）能力。若信息缺失（如未指定座位），AI 会主动追问："您需要预约哪个座位？目前可选：A01, B02..."。
*   **核弹级指令解析 (Nuclear Option)**：自主研发的强制指令解析策略，确保 8B 小模型也能 100% 准确执行业务操作。

### 2. 🛋️ 沉浸式资源预约
*   **可视化选座**：不仅能预约房间，还能精确到**座位**。
*   **实时状态感知**：AI 在对话时会实时读取数据库，告知用户当前哪些座位空闲。

### 3. ✅ 智能工作流
*   **自动查重**：系统自动检测请假/预约的时间冲突，防止资源撞车。
*   **多角色审批**：支持 学生 -> 教师/这管理员 的完整审批链路。

### 4. 🧠 记忆增强 (Context Memory)
*   **上下文记忆**：AI 记得你刚才说了什么（基于数据库的历史记录回填）。
*   **时间感知**：AI 知道"明天"具体是几月几号。

---

## 🛠️ 技术栈

### 后端 (Backend)
*   **Core**: Spring Boot 3.2.x
*   **Database**: MySQL 8.0, MyBatis-Plus
*   **AI Framework**: **Spring AI** (对接 Ollama)
*   **Tools**: Lombok, Hutool, FastJson2

### 前端 (Frontend)
*   **Framework**: Vue 3 (Composition API)
*   **Build**: Vite
*   **UI**: Element Plus
*   **Visualization**: ECharts, Markdown-It (流式对话渲染)
*   **Network**: Axios (配置了 5分钟 超时以适配本地模型推理)

### AI 环境 (Local LLM)
*   **Runtime**: Ollama
*   **Model**: DeepSeek-R1:8b (或 Qwen2.5)

---

## 🚀 快速开始

### 1. 环境准备
*   JDK 17+
*   Node.js 18+
*   MySQL 8.0
*   [Ollama](https://ollama.com/) (需安装并拉取模型)

```bash
# 拉取推荐模型
ollama run deepseek-r1:8b
# 或
ollama run qwen2.5:7b
```

### 2. 数据库配置
1.  创建数据库 `smart_campus`。
2.  执行 `sql/init.sql` 脚本初始化表结构与数据。
3.  修改 `smart-campus-backend/src/main/resources/application.yml` 中的数据库账号密码。

### 3. 启动后端
```bash
cd smart-campus-backend
mvn spring-boot:run
```
*   后端服务将启动在 `http://localhost:8080`

### 4. 启动前端
```bash
cd smart-campus-frontend
npm install
npm run dev
```
*   访问前端页面：`http://localhost:3000`

---

## 📂 项目文档

更多详细文档请参考：
*   **[技术白皮书 (Technical Docs)](./TECHNICAL_DOCUMENTATION.md)**: 详细架构设计、指令解析原理、数据库字典。
*   **[AI 部署指南 (Deployment Guide)](./AI_DEPLOYMENT_GUIDE_CN.md)**: Ollama 安装与 Spring AI 配置教程。

---

## 📞 联系与维护

*   **开发者**: [您的姓名/学号]
*   **版本**: 1.0.0 (Alpha)

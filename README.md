# 智教未来 EduCopilot

> AI 教学辅助智能体 · Code Nova 小组 · 服创小组项目（省三等奖）

## 项目简介

智教未来 EduCopilot 面向教师备课与课堂设计场景，把零散的教学设想、参考资料与学科知识组织成可直接使用的教学成果。项目围绕教师真实备课流程，提供从需求表达、内容生成、圈选修改到导出交付的完整支持：教师提出课程需求后，助手会追问课时、教学取向、重难点等信息，生成课件大纲与逐页草稿；教师可圈选任意内容块提出局部修改要求，确认后导出可编辑的 PPTX。

## 已实现能力

以下能力均可在本仓库代码中对应到实现：

- **多轮需求澄清**：对话式收集课时、教学取向、教学目标、难点等信息，逐步收敛为课程简报（LessonBrief）。
- **大纲与逐页草稿**：生成大纲（标题、概要、时长、基调）与逐页内容（标题、学习目标、要点、讲述提示、视觉提示），支持继续追问改稿。
- **圈选局部改写**：在大纲、单页目标、要点、讲述提示、视觉提示上圈选内容块，可逐项填写修改要求随消息提交；发送失败时保留草稿与选区。
- **模板主题**：内置 4 套课件模板（雅墨课堂、晨雾实验室、星图启发、暖杏复盘），影响强调色与预览风格。
- **可编辑 PPTX 导出**：
  - 预览画布与 PptxGenJS 导出共用同一份布局定义（`前端/src/utils/deckLayout.ts`，单位英寸），预览用百分比定位、导出用英寸坐标，所见即所得；
  - 课堂进度条等图形以 PptxGenJS 原生形状（roundRect）导出，可在 PowerPoint 中直接编辑；
  - 讲述提示同步写入**演讲者备注**（Speaker Notes）；
  - 导出前按共享布局做**文本溢出检测**，若溢出会抛出带页码与字段的错误，前端定位到对应页并提示具体字段（如“第 02 页「页面要点」超出可排版范围”）。
- **账号与教师档案**：注册登录（JWT）、教师档案（学科、学段、模板偏好、协作风格）会拼入模型提示词。
- **附件上传与解析**：支持上传文档（Apache Tika 提取文本后截断注入提示词）与图片；课件历史、消息、导出记录持久化到数据库（本地 H2 / MySQL）。

## 模型接入与演示模式

- 默认走**真实模型**：使用 OpenAI 兼容的 `/chat/completions` 接口，要求返回 JSON，解析失败时再调用一次模型修复 JSON。
- 未配置可用模型（`AI_ENABLED=false` 或缺少 `AI_API_KEY`）时退回**本地兜底**：只在已有草稿上追加固定句式，**不是 AI 生成**，仅用于本地跑通流程。
- **演示剧本默认关闭**：代码中的《虎门销烟》分阶段剧本仅在 `AI_DEMO_SCRIPT_ENABLED=true` 时生效，且返回结果的 `meta` 会标注“演示模式”，不会与真实模型结果混淆。

```dotenv
AI_ENABLED=true
AI_API_KEY=你的密钥
AI_BASE_URL=https://api.openai.com/v1
AI_MODEL=gpt-4.1-mini
AI_DEMO_SCRIPT_ENABLED=false
```

## 规划中（尚未实现）

以下内容属于项目规划，**当前仓库没有对应实现**：

- 基于 BM25 / 向量检索的 RAG 知识库与引用溯源；
- Function Calling 多工具编排与服务端校验重试循环；
- 多模态（图片 / 复杂版式文档）资料深度解析；
- 请求幂等、流式输出与端到端自动评测。

## 技术栈

- **前端**：Vue 3、Vite、TypeScript、Pinia、Vue Router、Tailwind CSS、PptxGenJS、Vitest
- **后端**：Spring Boot、MyBatis-Plus、Flyway、Spring Security（JWT）、Apache Tika、H2 / MySQL

## 项目结构

- `前端/`：Vue 3 工作台（对话、预览、圈选修改、PPTX 导出与布局/溢出检测）
- `后端/`：Spring Boot 服务（鉴权、教师档案、课件会话、文件上传、模型调用、导出记录）

## 本地运行

在 `后端/` 中执行以下命令。需要 JDK 17 或更高版本，Maven Wrapper 会下载依赖。

```powershell
.\start-backend.ps1 -Profile local
```

在 `前端/` 中执行以下命令。

```powershell
npm ci
npm run dev
```

打开 [工作台](http://localhost:5173/)。后端启动脚本会显示本地演示账号。已有逐页草稿时，可从工作台顶部导出 PPTX。

本地默认不调用外部模型，也不启用演示剧本；需要真实模型时在 `后端/` 目录设置 `AI_ENABLED=true`、`AI_API_KEY`、`AI_BASE_URL`、`AI_MODEL` 环境变量，需要演示剧本时再设置 `AI_DEMO_SCRIPT_ENABLED=true`。启动脚本的 MySQL 模式从 `DB_PASSWORD` 读取数据库密码，非本地配置需要提供独立的 `JWT_SECRET`。

## 测试

```powershell
# 前端：共享布局换算、进度条宽度、溢出检测与导出拦截/成功路径（Vitest）
cd 前端
npm test

# 后端：非法 JSON 修复、演示剧本默认关闭与演示模式标注、圈选改稿只影响选中页
cd 后端
.\mvnw.cmd test
```
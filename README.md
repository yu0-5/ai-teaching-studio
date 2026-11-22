# 智能课件工作台

服创小组项目。教师可提出课程需求、查看大纲和逐页草稿、圈选内容提出修改，并将当前草稿导出为 PPTX。

- `前端/` 使用 Vue 3、TypeScript、Pinia 和 Vite。
- `后端/` 使用 Spring Boot、MyBatis Plus 和 Flyway。本地配置使用 H2。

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

默认本地配置使用内置演示流程和本地兜底。启动脚本的 MySQL 模式从 `DB_PASSWORD` 读取数据库密码，非本地配置需要提供独立的 `JWT_SECRET`。启用外部模型时可配置 `AI_API_KEY`、`AI_BASE_URL` 和 `AI_MODEL`。

AIComic｜AI 漫剧生成平台（Vue 3 + Spring Boot + MySQL）

概述
- 前端：Vue 3、Vue Router、TailwindCSS、Webpack（dev server 8080）
- 后端：Spring Boot 2.7、JDK 8+、Maven、JPA、MySQL 8（服务端口 8081）
- AI/多媒体：DeepSeek（文案扩写、角色提取、分镜拆解），火山引擎 Ark（图片、视频）
- 鉴权：基于 JWT 的 Cookie 登录（HttpOnly，SameSite=Lax）

目录结构
- backend：Java 后端服务（Spring Boot、Maven Wrapper、SQL 脚本）
- frontend-vue：Vue 前端工程（webpack、tailwind）
- 当前数据库结构.md：初始化数据库与表结构 SQL

快速开始
1. 环境准备
- Node.js 18+、npm
- JDK 8+（建议 11）、MySQL 8.x
- Windows PowerShell（命令示例基于 PowerShell）

2. 初始化数据库
- 在 MySQL 中执行根目录下“当前数据库结构.md”的 SQL，创建库与表：

```sql
-- 使用合适的客户端执行（Workbench / CLI 等）
-- 该文件位于：./当前数据库结构.md
```

- 如需补充字段，按需执行 backend/sql/patches 下的补丁脚本（顺序执行）。

3. 配置后端环境变量（推荐）
- 后端所有敏感配置均支持通过环境变量覆盖 application.properties 中的默认值。
- 开发机临时设置（PowerShell 当前会话生效）：

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/aicomic?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"

$env:JWT_SECRET = "YOUR_LONG_RANDOM_JWT_SECRET"
$env:JWT_EXP_SECONDS = "604800"  # 7 天

# DeepSeek（可选，未配置将走内置回退文案）
$env:DEEPSEEK_API_KEY = "sk-xxxxxxxxxxxxxxxx"
$env:DEEPSEEK_MODEL   = "deepseek-chat"
# 如需自定义接口地址：
# $env:DEEPSEEK_ENDPOINT = "https://api.deepseek.com/chat/completions"

# 火山引擎 Ark（图片/视频，未配置将使用占位图/回退逻辑）
$env:ARK_TOKEN = "your_volc_ark_token"
# 可选：图片与视频接口、模型、尺寸等
# $env:ARK_ENDPOINT = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
# $env:ARK_MODEL    = "doubao-seedream-4-5-251128"
# $env:ARK_SIZE     = "2K"
# $env:ARK_WATERMARK = "true"
# 若需覆盖视频接口或模型（对应 aicomic.volc.ark.video.*）：
# $env:AICOMIC_VOLC_ARK_VIDEO_ENDPOINT = "https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks"
# $env:AICOMIC_VOLC_ARK_VIDEO_MODEL    = "doubao-seedance-1-5-pro-251215"
```

环境变量说明（重点 API Key/Token）
- JWT_SECRET：服务端签发 JWT 的密钥，必须足够随机且长度足够
- DEEPSEEK_API_KEY：DeepSeek 文本能力密钥
- ARK_TOKEN：火山引擎 Ark 文生图/图生视频 Token（推荐）
- VOLCENGINE_ACCESS_KEY / VOLCENGINE_SECRET_KEY：火山引擎 AK/SK（可选，部分接口会读取）
- VOLCENGINE_SESSION_TOKEN：火山引擎临时会话 Token（可选）
- AICOMIC_PUBLIC_BASE_URL：对外可访问的 /upload 公网基地址

配置方式要点
- 仅在服务端设置环境变量，前端不需要也不应保存密钥
- PowerShell 临时设置：$env:变量名 = "值"，仅当前窗口有效
- 持久化设置可用系统环境变量或写入部署平台的环境配置

4.1 公网基地址 aicomic.publicBaseUrl（重要）

用途
- 当需要把本地 /upload 下的图片作为“参考图”传给云端（例如 Ark 图生视频或多图参考）时，云端必须能从公网拉取该图片。
- 设置 aicomic.publicBaseUrl 后，后端会：
  - 返回给前端的 /upload 链接改写为 {aicomic.publicBaseUrl}/upload/…；
  - 在调用 Ark 前，如果检测到本地 /upload 地址，会自动重写为 {aicomic.publicBaseUrl}/upload/… 再发给 Ark。

本地快速方式（Cloudflare Tunnel）
1) 下载 cloudflared 并放到本机，例如 d:\LearnProject\AIComic\cloudflared.exe  
2) 启动隧道：
```powershell
.\cloudflared.exe tunnel --url http://localhost:8081
```
终端会输出一个临时域名，形如：https://xxxxx.trycloudflare.com
3) 写入配置（或临时环境变量），并重启后端：
- 配置文件（推荐）：
  - backend/src/main/resources/application.properties：
```
aicomic.publicBaseUrl=https://xxxxx.trycloudflare.com
```
- 或临时环境变量：
```powershell
$env:AICOMIC_PUBLIC_BASE_URL = "https://xxxxx.trycloudflare.com"
```
4) 验证：
  - 访问 https://xxxxx.trycloudflare.com/upload/images/... 能打开图片；
  - 前端生成视频或多图参考时，不再出现“任务ID缺失/下载失败”。

替代方式（ngrok）
```powershell
ngrok http 8081
$env:AICOMIC_PUBLIC_BASE_URL = "https://你的-ngrok-域名"
```

生产稳定方式（推荐）
- 将 /upload 文件同步到对象存储（S3/OSS/COS/R2/TOS 等），返回稳定公网 URL。
- aicomic.publicBaseUrl 配置成你的 CDN/存储域名，避免临时隧道域名变化导致失败。

重要安全提示
- 请勿在 application.properties 中保留真实密钥；一律通过环境变量注入。
- JWT_SECRET 必须使用足够长度与随机度的密钥，生产环境务必更换。
- 任何云服务 Token 仅用于本地开发或安全的服务端环境，切勿暴露到前端。

4. 启动后端（端口 8081）

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

- 默认监听 http://localhost:8081
- CORS 已允许 http://localhost:8080 源（见 CorsConfig）

5. 启动前端（端口 8080）

```powershell
cd frontend-vue
npm install
npm start
```

- 访问 http://localhost:8080 即可打开页面
- 前端代码已将接口基址写死为 http://localhost:8081（开发环境保持后端端口为 8081 即可）

生产构建与部署
- 前端：

```powershell
cd frontend-vue
npm run build
# 产物在 frontend-vue/dist，可由任意静态服务器（Nginx 等）托管
```

- 后端：
  - 可打包成 JAR 或直接以 spring-boot:run 方式运行（需配置生产环境变量与数据库）
  - 如需反向代理与同域部署，请自行在 Nginx 层做转发与静态资源托管

Docker 部署
- 文件
  - docker-compose.yml（根目录）
  - backend/Dockerfile
  - frontend-vue/Dockerfile、frontend-vue/nginx.conf
- 前置
  - 请准备环境变量：JWT_SECRET、可选 ARK_TOKEN/DEEPSEEK_API_KEY 等
  - 初次运行会用根目录“当前数据库结构.md”初始化库表
- 启动

```powershell
$env:JWT_SECRET = "YOUR_LONG_RANDOM_JWT_SECRET"
$env:MYSQL_ROOT_PASSWORD = "your_mysql_root_password"
# 可选：
# $env:DEEPSEEK_API_KEY = "sk-xxxxxxxxxxxxxxxx"
# $env:ARK_TOKEN = "your_volc_ark_token"
docker compose up -d --build
```

- 访问
  - 前端： http://localhost:8080
  - 后端： http://localhost:8081
- 说明
  - 前端容器使用 Nginx 监听 8080，已配置 SPA 路由回退（见 frontend-vue/nginx.conf）
  - 后端容器暴露 8081；CORS 已允许 http://localhost:8080 源
  - MySQL 首次启动会加载“当前数据库结构.md”作为初始化 SQL
  - 数据卷：db_data

核心能力
- 登录/注册：/api/auth/register、/api/auth/login，设置 HttpOnly Cookie token
- 项目管理：创建、更新、列表、封面保存、详情/分镜查询
- 剧本扩写：调用 DeepSeek 扩展故事（未配置密钥时走回退文案）
- 分镜生成：基于故事拆解 8–12 个分镜（DeepSeek 或回退逻辑）
- 图片生成：调用火山 Ark 生成封面/角色/场景图（未配置返回示例图）
- 视频生成：图生视频创建任务与任务查询（Ark）

主要 API（简要）
- 健康检查
  - GET /api/health
- 鉴权
  - POST /api/auth/register
  - POST /api/auth/login
  - GET  /api/auth/me
  - POST /api/auth/logout
- 项目
  - GET  /api/projects（列表，需登录）
  - POST /api/projects（创建，需登录）
  - PUT  /api/projects/{projectId}（更新，需登录）
  - GET  /api/projects/{projectId}/detail（详情，需登录）
  - GET  /api/projects/{projectId}/scenes（查询分镜，需登录）
  - POST /api/projects/{projectId}/cover（保存封面，需登录）
  - POST /api/projects/{projectId}/stories（保存剧本，需登录）
  - POST /api/projects/{projectId}/scenes/replace（替换场景与首个镜头，需登录）
  - POST /api/projects/{projectId}/scenes/content（更新场景内容，需登录）
  - POST /api/projects/{projectId}/scenes/media（保存场景图片/视频，需登录）
- AI 能力
  - POST /api/story/expand（剧本扩写）
  - POST /api/story/characters（角色提取）
  - POST /api/storyboard/generate（分镜生成）
  - POST /api/image/generate（图片生成）
  - POST /api/video/generate（图生视频任务）
  - GET  /api/video/tasks/{taskId}（视频任务查询）

常见问题
- 端口占用
  - 前端默认 8080：可在 frontend-vue/webpack.config.js 的 devServer.port 修改
  - 后端默认 8081：可在 backend/src/main/resources/application.properties 修改 server.port
- 网络代理
  - 后端已支持读取 HTTPS_PROXY/HTTP_PROXY 环境变量用于访问外部接口
- DeepSeek/Ark 未配置
  - 未配置密钥时，会走回退内容或占位图逻辑，便于本地开发演示

开发者须知
- 前后端默认分离运行，前端请求 http://localhost:8081
- 如需同源部署与统一域名，请在网关或反向代理层进行转发
- 数据库结构参考根目录“当前数据库结构.md”，并根据 backend/sql/patches 补充变更

License
- 本项目仅供学习与演示使用，请根据自身需求调整与扩展
